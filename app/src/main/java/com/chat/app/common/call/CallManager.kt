package com.chat.app.common.call

import android.content.Context
import android.os.PowerManager
import android.util.Log
import com.chat.app.common.push.WsMessage
import com.chat.app.common.push.WebSocketManager
import com.chat.app.data.model.*
import com.google.gson.Gson
import dagger.hilt.android.qualifiers.ApplicationContext
import kotlinx.coroutines.*
import kotlinx.coroutines.flow.*
import org.webrtc.IceCandidate
import org.webrtc.PeerConnection
import org.webrtc.SessionDescription
import java.util.*
import javax.inject.Inject
import javax.inject.Singleton

/**
 * 通话管理器
 * 
 * 职责：
 * - 管理通话生命周期
 * - 协调WebRTC客户端
 * - 处理信令消息
 * - 管理通话状态
 */
@Singleton
class CallManager @Inject constructor(
    @ApplicationContext private val context: Context
) {
    companion object {
        private const val TAG = "CallManager"
    }
    
    // 通话状态
    private val _callState = MutableStateFlow<CallState>(CallState.IDLE)
    val callState: StateFlow<CallState> = _callState.asStateFlow()
    
    // 当前通话信息
    private val _currentCall = MutableStateFlow<CallInfo?>(null)
    val currentCall: StateFlow<CallInfo?> = _currentCall.asStateFlow()
    
    // 通话时长
    private val _callDuration = MutableStateFlow(0L)
    val callDuration: StateFlow<Long> = _callDuration.asStateFlow()
    
    // 本地音频状态
    private val _isLocalAudioMuted = MutableStateFlow(false)
    val isLocalAudioMuted: StateFlow<Boolean> = _isLocalAudioMuted.asStateFlow()
    
    // 本地视频状态
    private val _isLocalVideoEnabled = MutableStateFlow(true)
    val isLocalVideoEnabled: StateFlow<Boolean> = _isLocalVideoEnabled.asStateFlow()
    
    // 是否是主叫方
    private val _isCaller = MutableStateFlow(false)
    val isCaller: StateFlow<Boolean> = _isCaller.asStateFlow()
    
    // WebRTC客户端
    private var webRTCClient: WebRTCClient? = null
    
    // 通话配置
    private val callConfig = CallConfig()
    
    // 协程作用域
    private val scope = CoroutineScope(Dispatchers.Default + SupervisorJob())
    
    // 通话计时器
    private var durationJob: Job? = null
    
    // 唤醒锁（保持通话时屏幕常亮）
    private var wakeLock: PowerManager.WakeLock? = null
    
    // 结束原因
    private val _endReason = MutableStateFlow<CallEndReason>(CallEndReason.NORMAL)
    val endReason: StateFlow<CallEndReason> = _endReason.asStateFlow()
    
    // 来电回调
    var onIncomingCall: ((CallInvite) -> Unit)? = null
    
    // 通话结束回调
    var onCallEnded: ((CallInfo, CallEndReason) -> Unit)? = null
    
    // 远程视频回调
    var onRemoteVideoTrack: (() -> Unit)? = null
    
    init {
        // 注册信令监听
        registerSignalListener()
        
        // 获取唤醒锁
        val powerManager = context.getSystemService(Context.POWER_SERVICE) as PowerManager
        wakeLock = powerManager.newWakeLock(
            PowerManager.SCREEN_BRIGHT_WAKE_LOCK or PowerManager.ACQUIRE_CAUSES_WAKEUP,
            "CallManager:WakeLock"
        )
    }
    
    /**
     * 注册信令监听
     */
    private fun registerSignalListener() {
        WebSocketManager.getInstance().addMessageListener { message ->
            // 只处理信令消息 (type >= 100)
            if (message.type >= 100) {
                handleSignalMessage(message)
            }
        }
    }
    
    /**
     * 处理信令消息
     */
    private fun handleSignalMessage(message: WsMessage) {
        Log.d(TAG, "handleSignalMessage: type=${message.type}, fromId=${message.fromId}, content=${message.content}")
        
        when (message.type) {
            // 来电邀请
            WsMessage.TYPE_CALL_INVITE -> handleIncomingCall(message)
            // 响铃确认
            WsMessage.TYPE_CALL_RINGING -> Log.d(TAG, "Remote ringing")
            // 接听
            WsMessage.TYPE_CALL_ACCEPT -> handleCallAccepted(message)
            // 拒绝
            WsMessage.TYPE_CALL_REJECT -> handleCallRejected(message)
            // 取消
            WsMessage.TYPE_CALL_CANCEL -> handleCallCancelled(message)
            // 挂断
            WsMessage.TYPE_CALL_HANGUP -> handleRemoteHangup(message)
            // 忙线
            WsMessage.TYPE_CALL_BUSY -> handleCallBusy(message)
            // 超时
            WsMessage.TYPE_CALL_TIMEOUT -> handleCallTimeout(message)
            // SDP Offer
            WsMessage.TYPE_CALL_SDP_OFFER -> handleSdpOffer(message)
            // SDP Answer
            WsMessage.TYPE_CALL_SDP_ANSWER -> handleSdpAnswer(message)
            // ICE Candidate
            WsMessage.TYPE_CALL_ICE_CANDIDATE -> handleIceCandidate(message)
        }
    }
    
    /**
     * 发起呼叫
     */
    fun startCall(
        callId: String = UUID.randomUUID().toString(),
        targetUserId: Long,
        targetUserName: String,
        targetUserAvatar: String?,
        callType: CallType,
        groupId: Long? = null
    ) {
        if (_callState.value.isActive()) {
            Log.w(TAG, "Already has active call")
            return
        }
        
        Log.d(TAG, "startCall: callId=$callId, targetUserId=$targetUserId, callType=$callType")
        
        _isCaller.value = true
        _currentCall.value = CallInfo(
            callId = callId,
            type = callType.value,
            caller = CallUser(0, "我", null), // TODO: 获取当前用户信息
            callee = CallUser(targetUserId, targetUserName, targetUserAvatar),
            groupId = groupId
        )
        
        _callState.value = CallState.CALLING
        
        // 发送呼叫邀请（使用新协议格式）
        WebSocketManager.getInstance().sendMessage(
            WsMessage.createCallInvite(
                callId = callId,
                toId = targetUserId,
                callType = if (callType == CallType.VIDEO) WsMessage.CALL_TYPE_VIDEO else WsMessage.CALL_TYPE_AUDIO
            )
        )
        
        // 初始化WebRTC
        initWebRTC(callType == CallType.VIDEO)
    }
    
    /**
     * 处理来电
     */
    private fun handleIncomingCall(message: WsMessage) {
        val callId = message.content ?: return
        val callerId = message.fromId ?: return
        val extraMap = parseExtra(message.extra)
        val callType = (extraMap["callType"] as? Number)?.toInt() ?: WsMessage.CALL_TYPE_AUDIO
        
        Log.d(TAG, "handleIncomingCall: callId=$callId, callerId=$callerId, callType=$callType")
        
        if (_callState.value.isActive()) {
            // 当前有通话，返回忙线
            WebSocketManager.getInstance().sendMessage(
                WsMessage(
                    type = WsMessage.TYPE_CALL_BUSY,
                    toId = callerId,
                    content = callId,
                    timestamp = System.currentTimeMillis()
                )
            )
            return
        }
        
        // 保存来电信息
        _currentCall.value = CallInfo(
            callId = callId,
            type = callType,
            caller = CallUser(callerId, "", null),
            groupId = null
        )
        _isCaller.value = false
        _callState.value = CallState.RINGING
        
        // 发送响铃确认
        WebSocketManager.getInstance().sendMessage(
            WsMessage(
                type = WsMessage.TYPE_CALL_RINGING,
                toId = callerId,
                content = callId,
                timestamp = System.currentTimeMillis()
            )
        )
        
        // 通知上层显示来电界面
        val invite = CallInvite(
            callId = callId,
            callerId = callerId,
            callerName = "",
            callerAvatar = null,
            type = callType
        )
        onIncomingCall?.invoke(invite)
    }
    
    /**
     * 接听来电
     */
    fun acceptCall() {
        val call = _currentCall.value ?: return
        val targetId = call.caller.userId
        
        Log.d(TAG, "acceptCall: callId=${call.callId}, targetId=$targetId")
        
        // 发送接听消息
        WebSocketManager.getInstance().sendMessage(
            WsMessage.createCallAccept(call.callId, targetId)
        )
        
        _callState.value = CallState.CONNECTING
        
        // 初始化WebRTC
        initWebRTC(call.getCallType() == CallType.VIDEO)
    }
    
    /**
     * 拒绝来电
     */
    fun rejectCall() {
        val call = _currentCall.value ?: return
        val targetId = call.caller.userId
        
        Log.d(TAG, "rejectCall: callId=${call.callId}")
        
        WebSocketManager.getInstance().sendMessage(
            WsMessage.createCallReject(call.callId, targetId)
        )
        
        endCall(CallEndReason.REJECTED)
    }
    
    /**
     * 取消呼叫
     */
    fun cancelCall() {
        val call = _currentCall.value ?: return
        val targetId = call.callee?.userId ?: return
        
        Log.d(TAG, "cancelCall: callId=${call.callId}")
        
        WebSocketManager.getInstance().sendMessage(
            WsMessage.createCallCancel(call.callId, targetId)
        )
        
        endCall(CallEndReason.CANCELLED)
    }
    
    /**
     * 挂断通话
     */
    fun hangup() {
        val call = _currentCall.value ?: return
        val targetId = if (_isCaller.value) {
            call.callee?.userId ?: return
        } else {
            call.caller.userId
        }
        
        Log.d(TAG, "hangup: callId=${call.callId}")
        
        WebSocketManager.getInstance().sendMessage(
            WsMessage.createCallHangup(call.callId, targetId)
        )
        
        endCall(CallEndReason.NORMAL)
    }
    
    /**
     * 处理对方接听
     */
    private fun handleCallAccepted(message: WsMessage) {
        Log.d(TAG, "handleCallAccepted")
        
        _callState.value = CallState.CONNECTING
        
        val targetId = message.fromId ?: return
        
        // 创建并发送Offer
        webRTCClient?.createOffer { sdp ->
            sdp?.let {
                WebSocketManager.getInstance().sendMessage(
                    WsMessage.createSdpOffer(
                        callId = _currentCall.value?.callId ?: "",
                        toId = targetId,
                        sdp = it.description
                    )
                )
            }
        }
    }
    
    /**
     * 处理对方拒绝
     */
    private fun handleCallRejected(message: WsMessage) {
        Log.d(TAG, "handleCallRejected")
        endCall(CallEndReason.REJECTED)
    }
    
    /**
     * 处理呼叫取消
     */
    private fun handleCallCancelled(message: WsMessage) {
        Log.d(TAG, "handleCallCancelled")
        endCall(CallEndReason.CANCELLED)
    }
    
    /**
     * 处理对方挂断
     */
    private fun handleRemoteHangup(message: WsMessage) {
        Log.d(TAG, "handleRemoteHangup")
        endCall(CallEndReason.REMOTE_HANGUP)
    }
    
    /**
     * 处理忙线
     */
    private fun handleCallBusy(message: WsMessage) {
        Log.d(TAG, "handleCallBusy")
        endCall(CallEndReason.BUSY)
    }
    
    /**
     * 处理超时
     */
    private fun handleCallTimeout(message: WsMessage) {
        Log.d(TAG, "handleCallTimeout")
        endCall(CallEndReason.TIMEOUT)
    }
    
    /**
     * 处理SDP Offer
     */
    private fun handleSdpOffer(message: WsMessage) {
        val sdp = message.content ?: return
        val targetId = message.fromId ?: return
        
        Log.d(TAG, "handleSdpOffer: fromId=$targetId")
        
        val sessionDescription = SessionDescription(
            SessionDescription.Type.OFFER,
            sdp
        )
        
        webRTCClient?.setRemoteDescription(sessionDescription) { success ->
            if (success) {
                // 创建并发送Answer
                webRTCClient?.createAnswer { answer ->
                    answer?.let {
                        WebSocketManager.getInstance().sendMessage(
                            WsMessage.createSdpAnswer(
                                callId = _currentCall.value?.callId ?: "",
                                toId = targetId,
                                sdp = it.description
                            )
                        )
                    }
                }
            }
        }
    }
    
    /**
     * 处理SDP Answer
     */
    private fun handleSdpAnswer(message: WsMessage) {
        val sdp = message.content ?: return
        
        Log.d(TAG, "handleSdpAnswer")
        
        val sessionDescription = SessionDescription(
            SessionDescription.Type.ANSWER,
            sdp
        )
        
        webRTCClient?.setRemoteDescription(sessionDescription) { success ->
            if (success) {
                // 连接成功，开始通话
                onCallConnected()
            }
        }
    }
    
    /**
     * 处理ICE候选
     */
    private fun handleIceCandidate(message: WsMessage) {
        val candidate = message.content ?: return
        val extraMap = parseExtra(message.extra)
        val sdpMid = extraMap["sdpMid"] as? String
        val sdpMLineIndex = (extraMap["sdpMLineIndex"] as? Number)?.toInt() ?: 0
        
        Log.d(TAG, "handleIceCandidate: sdpMid=$sdpMid, index=$sdpMLineIndex")
        
        val iceCandidate = IceCandidate(sdpMid, sdpMLineIndex, candidate)
        webRTCClient?.addIceCandidate(iceCandidate)
    }
    
    /**
     * 解析extra JSON
     */
    private fun parseExtra(extra: String?): Map<String, Any?> {
        if (extra.isNullOrEmpty()) return emptyMap()
        return try {
            val map = Gson().fromJson(extra, Map::class.java)
            @Suppress("UNCHECKED_CAST")
            map as Map<String, Any?>
        } catch (e: Exception) {
            emptyMap()
        }
    }
    
    /**
     * 初始化WebRTC
     */
    private fun initWebRTC(enableVideo: Boolean) {
        webRTCClient = WebRTCClient(context, callConfig).apply {
            initialize()
            createPeerConnection()
            createLocalMediaStream(enableVideo, true)
            
            onIceCandidate = { candidate ->
                val call = _currentCall.value
                val targetId = if (_isCaller.value) {
                    call?.callee?.userId
                } else {
                    call?.caller?.userId
                }
                
                if (targetId != null) {
                    WebSocketManager.getInstance().sendMessage(
                        WsMessage.createIceCandidate(
                            callId = call?.callId ?: "",
                            toId = targetId,
                            candidate = candidate.sdp,
                            sdpMid = candidate.sdpMid,
                            sdpMLineIndex = candidate.sdpMLineIndex
                        )
                    )
                }
            }
            
            onRemoteVideoTrack = {
                onRemoteVideoTrack?.invoke()
            }
            
            onConnectionStateChange = { state ->
                when (state) {
                    PeerConnection.PeerConnectionState.CONNECTED -> {
                        onCallConnected()
                    }
                    PeerConnection.PeerConnectionState.DISCONNECTED,
                    PeerConnection.PeerConnectionState.FAILED -> {
                        endCall(CallEndReason.NETWORK_ERROR)
                    }
                    else -> {}
                }
            }
        }
    }
    
    /**
     * 通话接通
     */
    private fun onCallConnected() {
        Log.d(TAG, "onCallConnected")
        
        _callState.value = CallState.TALKING
        
        // 更新通话开始时间
        _currentCall.value = _currentCall.value?.copy(
            startTime = System.currentTimeMillis()
        )
        
        // 开始计时
        startDurationTimer()
        
        // 获取唤醒锁
        wakeLock?.acquire(30 * 60 * 1000L) // 30分钟
    }
    
    /**
     * 开始通话计时
     */
    private fun startDurationTimer() {
        durationJob?.cancel()
        durationJob = scope.launch {
            while (isActive) {
                delay(1000)
                _callDuration.value++
            }
        }
    }
    
    /**
     * 结束通话
     */
    private fun endCall(reason: CallEndReason) {
        Log.d(TAG, "endCall: reason=$reason")
        
        // 停止计时
        durationJob?.cancel()
        durationJob = null
        
        // 释放唤醒锁
        wakeLock?.let {
            if (it.isHeld) it.release()
        }
        
        // 关闭WebRTC
        webRTCClient?.close()
        webRTCClient = null
        
        // 更新通话信息
        _currentCall.value = _currentCall.value?.copy(
            endTime = System.currentTimeMillis()
        )
        
        // 通知上层
        _currentCall.value?.let { call ->
            onCallEnded?.invoke(call, reason)
        }
        
        // 重置状态
        _endReason.value = reason
        _callState.value = CallState.ENDED
        _callDuration.value = 0L
        _isLocalAudioMuted.value = false
        _isLocalVideoEnabled.value = true
    }
    
    /**
     * 切换静音
     */
    fun toggleMute(): Boolean {
        val muted = webRTCClient?.toggleLocalAudio() ?: false
        _isLocalAudioMuted.value = !muted
        return !muted
    }
    
    /**
     * 切换视频
     */
    fun toggleVideo(): Boolean {
        val enabled = webRTCClient?.toggleLocalVideo() ?: false
        _isLocalVideoEnabled.value = enabled
        return enabled
    }
    
    /**
     * 切换摄像头
     */
    fun switchCamera() {
        webRTCClient?.switchCamera()
    }
    
    /**
     * 设置视频渲染器
     */
    fun setVideoViews(localView: org.webrtc.SurfaceViewRenderer, remoteView: org.webrtc.SurfaceViewRenderer) {
        webRTCClient?.setLocalVideoView(localView)
        webRTCClient?.setRemoteVideoView(remoteView)
    }
    
    /**
     * 是否有活跃通话
     */
    fun hasActiveCall(): Boolean = _callState.value.isActive()
    
    /**
     * 清理资源
     */
    fun release() {
        scope.cancel()
        webRTCClient?.close()
        wakeLock?.let {
            if (it.isHeld) it.release()
        }
    }
}
