package com.chat.app.common.call

import android.content.Context
import com.chat.app.data.model.*
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import org.webrtc.*

/**
 * WebRTC客户端封装
 * 
 * 封装PeerConnectionFactory、PeerConnection等核心对象
 * 提供简化的音视频通话API
 */
class WebRTCClient(
    private val context: Context,
    private val config: CallConfig = CallConfig()
) {
    // WebRTC核心对象
    private var peerConnectionFactory: PeerConnectionFactory? = null
    private var peerConnection: PeerConnection? = null
    private var localVideoTrack: VideoTrack? = null
    private var localAudioTrack: AudioTrack? = null
    private var videoCapturer: VideoCapturer? = null
    private var surfaceTextureHelper: SurfaceTextureHelper? = null
    
    // 本地媒体流
    private var localMediaStream: MediaStream? = null
    
    // 远程视频渲染器
    private var remoteSurfaceView: SurfaceViewRenderer? = null
    private var localSurfaceView: SurfaceViewRenderer? = null
    
    // 状态流
    private val _connectionState = MutableStateFlow(PeerConnection.PeerConnectionState.NEW)
    val connectionState: Flow<PeerConnection.PeerConnectionState> = _connectionState.asStateFlow()
    
    private val _localAudioEnabled = MutableStateFlow(true)
    val localAudioEnabled: Flow<Boolean> = _localAudioEnabled.asStateFlow()
    
    private val _localVideoEnabled = MutableStateFlow(true)
    val localVideoEnabled: Flow<Boolean> = _localVideoEnabled.asStateFlow()
    
    // 回调
    var onIceCandidate: ((IceCandidate) -> Unit)? = null
    var onRemoteVideoTrack: ((VideoTrack) -> Unit)? = null
    var onRemoteAudioTrack: ((AudioTrack) -> Unit)? = null
    var onConnectionStateChange: ((PeerConnection.PeerConnectionState) -> Unit)? = null
    var onStatsUpdate: ((CallStats) -> Unit)? = null
    
    private val observer = object : PeerConnection.Observer {
        override fun onSignalingChange(state: PeerConnection.SignalingState?) {}
        
        override fun onIceConnectionChange(state: PeerConnection.IceConnectionState?) {
            state?.let {
                when (it) {
                    PeerConnection.IceConnectionState.CONNECTED -> {
                        _connectionState.value = PeerConnection.PeerConnectionState.CONNECTED
                    }
                    PeerConnection.IceConnectionState.DISCONNECTED,
                    PeerConnection.IceConnectionState.CLOSED -> {
                        _connectionState.value = PeerConnection.PeerConnectionState.CLOSED
                    }
                    PeerConnection.IceConnectionState.FAILED -> {
                        _connectionState.value = PeerConnection.PeerConnectionState.FAILED
                    }
                    else -> {}
                }
            }
        }
        
        override fun onIceConnectionReceivingChange(receiving: Boolean) {}
        
        override fun onIceGatheringChange(state: PeerConnection.IceGatheringState?) {}
        
        override fun onIceCandidate(candidate: IceCandidate?) {
            candidate?.let {
                onIceCandidate?.invoke(it)
            }
        }
        
        override fun onIceCandidatesRemoved(candidates: Array<out IceCandidate>?) {}
        
        override fun onAddStream(stream: MediaStream?) {
            stream?.let {
                it.videoTracks?.firstOrNull()?.let { track ->
                    onRemoteVideoTrack?.invoke(track)
                }
                it.audioTracks?.firstOrNull()?.let { track ->
                    onRemoteAudioTrack?.invoke(track)
                }
            }
        }
        
        override fun onRemoveStream(stream: MediaStream?) {}
        
        override fun onDataChannel(channel: DataChannel?) {}
        
        override fun onRenegotiationNeeded() {}
        
        override fun onAddTrack(receiver: RtpReceiver?, streams: Array<out MediaStream>?) {
            streams?.firstOrNull()?.let { stream ->
                stream.videoTracks?.firstOrNull()?.let { track ->
                    onRemoteVideoTrack?.invoke(track)
                }
                stream.audioTracks?.firstOrNull()?.let { track ->
                    onRemoteAudioTrack?.invoke(track)
                }
            }
        }
    }
    
    /**
     * 初始化WebRTC
     */
    fun initialize() {
        // 初始化PeerConnectionFactory
        val options = PeerConnectionFactory.InitializationOptions.builder(context)
            .setEnableInternalTracer(true)
            .createInitializationOptions()
        PeerConnectionFactory.initialize(options)
        
        // 创建PeerConnectionFactory
        val encoderFactory = DefaultVideoEncoderFactory(
            EglBase.create().eglBaseContext,
            true,
            true
        )
        val decoderFactory = DefaultVideoDecoderFactory(EglBase.create().eglBaseContext)
        
        peerConnectionFactory = PeerConnectionFactory.builder()
            .setVideoEncoderFactory(encoderFactory)
            .setVideoDecoderFactory(decoderFactory)
            .createPeerConnectionFactory()
    }
    
    /**
     * 创建PeerConnection
     */
    fun createPeerConnection() {
        val iceServers = config.iceServers.map {
            PeerConnection.IceServer.builder(it.url)
                .setUsername(it.username)
                .setPassword(it.password)
                .createIceServer()
        }
        
        val rtcConfig = PeerConnection.RTCConfiguration(iceServers).apply {
            sdpSemantics = PeerConnection.SdpSemantics.UNIFIED_PLAN
            continualGatheringPolicy = PeerConnection.ContinualGatheringPolicy.GATHER_CONTINUALLY
        }
        
        peerConnection = peerConnectionFactory?.createPeerConnection(rtcConfig, observer)
    }
    
    /**
     * 创建本地媒体流（音视频）
     */
    fun createLocalMediaStream(
        enableVideo: Boolean = true,
        enableAudio: Boolean = true
    ) {
        val factory = peerConnectionFactory ?: return
        
        localMediaStream = factory.createLocalMediaStream("localStream")
        
        // 创建音频轨
        if (enableAudio) {
            val audioSource = factory.createAudioSource(MediaConstraints())
            localAudioTrack = factory.createAudioTrack("audioTrack", audioSource)
            localAudioTrack?.setEnabled(true)
            localMediaStream?.addTrack(localAudioTrack)
        }
        
        // 创建视频轨
        if (enableVideo) {
            createVideoTrack()
            localVideoTrack?.let { localMediaStream?.addTrack(it) }
        }
        
        // 添加到PeerConnection
        localMediaStream?.let { peerConnection?.addTrack(it) }
    }
    
    /**
     * 创建视频轨
     */
    private fun createVideoTrack() {
        val factory = peerConnectionFactory ?: return
        
        // 创建视频源
        surfaceTextureHelper = SurfaceTextureHelper.create(
            "VideoCaptureThread",
            EglBase.create().eglBaseContext
        )
        
        videoCapturer = createCameraCapturer()
        
        val videoSource = factory.createVideoSource(videoCapturer?.isScreencast ?: false)
        videoCapturer?.initialize(surfaceTextureHelper, context, videoSource.capturerObserver)
        videoCapturer?.startCapture(config.videoWidth, config.videoHeight, config.videoFps)
        
        localVideoTrack = factory.createVideoTrack("videoTrack", videoSource)
        localVideoTrack?.setEnabled(true)
    }
    
    /**
     * 创建摄像头采集器
     */
    private fun createCameraCapturer(): VideoCapturer? {
        val enumerator = Camera2Enumerator(context)
        val deviceNames = enumerator.deviceNames
        
        // 优先使用前置摄像头
        for (deviceName in deviceNames) {
            if (enumerator.isFrontFacing(deviceName)) {
                return enumerator.createCapturer(deviceName, null)
            }
        }
        
        // 回退到后置摄像头
        for (deviceName in deviceNames) {
            if (enumerator.isBackFacing(deviceName)) {
                return enumerator.createCapturer(deviceName, null)
            }
        }
        
        return null
    }
    
    /**
     * 创建Offer
     */
    fun createOffer(callback: (SessionDescription?) -> Unit) {
        val constraints = MediaConstraints().apply {
            mandatory.add(MediaConstraints.KeyValuePair("OfferToReceiveAudio", "true"))
            mandatory.add(MediaConstraints.KeyValuePair("OfferToReceiveVideo", "true"))
        }
        
        peerConnection?.createOffer(object : SdpObserver {
            override fun onCreateSuccess(sdp: SessionDescription?) {
                peerConnection?.setLocalDescription(object : SdpObserver {
                    override fun onCreateSuccess(p0: SessionDescription?) {}
                    override fun onSetSuccess() {
                        callback(sdp)
                    }
                    override fun onCreateFailure(p0: String?) {}
                    override fun onSetFailure(p0: String?) {
                        callback(null)
                    }
                }, sdp)
            }
            override fun onSetSuccess() {}
            override fun onCreateFailure(error: String?) {
                callback(null)
            }
            override fun onSetFailure(error: String?) {}
        }, constraints)
    }
    
    /**
     * 创建Answer
     */
    fun createAnswer(callback: (SessionDescription?) -> Unit) {
        val constraints = MediaConstraints().apply {
            mandatory.add(MediaConstraints.KeyValuePair("OfferToReceiveAudio", "true"))
            mandatory.add(MediaConstraints.KeyValuePair("OfferToReceiveVideo", "true"))
        }
        
        peerConnection?.createAnswer(object : SdpObserver {
            override fun onCreateSuccess(sdp: SessionDescription?) {
                peerConnection?.setLocalDescription(object : SdpObserver {
                    override fun onCreateSuccess(p0: SessionDescription?) {}
                    override fun onSetSuccess() {
                        callback(sdp)
                    }
                    override fun onCreateFailure(p0: String?) {}
                    override fun onSetFailure(p0: String?) {
                        callback(null)
                    }
                }, sdp)
            }
            override fun onSetSuccess() {}
            override fun onCreateFailure(error: String?) {
                callback(null)
            }
            override fun onSetFailure(error: String?) {}
        }, constraints)
    }
    
    /**
     * 设置远程SDP
     */
    fun setRemoteDescription(sdp: SessionDescription, callback: (Boolean) -> Unit) {
        peerConnection?.setRemoteDescription(object : SdpObserver {
            override fun onCreateSuccess(p0: SessionDescription?) {}
            override fun onSetSuccess() {
                callback(true)
            }
            override fun onCreateFailure(p0: String?) {}
            override fun onSetFailure(error: String?) {
                callback(false)
            }
        }, sdp)
    }
    
    /**
     * 添加ICE候选
     */
    fun addIceCandidate(candidate: IceCandidate) {
        peerConnection?.addIceCandidate(candidate)
    }
    
    /**
     * 切换本地音频
     */
    fun toggleLocalAudio(): Boolean {
        val enabled = !_localAudioEnabled.value
        _localAudioEnabled.value = enabled
        localAudioTrack?.setEnabled(enabled)
        return enabled
    }
    
    /**
     * 切换本地视频
     */
    fun toggleLocalVideo(): Boolean {
        val enabled = !_localVideoEnabled.value
        _localVideoEnabled.value = enabled
        localVideoTrack?.setEnabled(enabled)
        return enabled
    }
    
    /**
     * 切换摄像头
     */
    fun switchCamera() {
        videoCapturer?.let { capturer ->
            if (capturer is CameraVideoCapturer) {
                capturer.switchCamera(null)
            }
        }
    }
    
    /**
     * 设置本地视频渲染器
     */
    fun setLocalVideoView(surfaceView: SurfaceViewRenderer) {
        localSurfaceView = surfaceView
        localVideoTrack?.addSink(surfaceView)
    }
    
    /**
     * 设置远程视频渲染器
     */
    fun setRemoteVideoView(surfaceView: SurfaceViewRenderer) {
        remoteSurfaceView = surfaceView
    }
    
    /**
     * 开始渲染远程视频
     */
    fun startRemoteVideo(track: VideoTrack) {
        remoteSurfaceView?.let { track.addSink(it) }
    }
    
    /**
     * 获取通话统计信息
     */
    fun getStats() {
        peerConnection?.getStats { report ->
            var stats = CallStats()
            report.statsMap.forEach { (_, value) ->
                when (value.type) {
                    "outbound-rtp" -> {
                        stats = stats.copy(
                            bytesSent = value.members["bytesSent"] as? Long ?: 0L
                        )
                    }
                    "inbound-rtp" -> {
                        stats = stats.copy(
                            bytesReceived = value.members["bytesReceived"] as? Long ?: 0L,
                            packetsLost = value.members["packetsLost"] as? Int ?: 0,
                            jitter = (value.members["jitter"] as? Double) ?: 0.0
                        )
                    }
                    "candidate-pair" -> {
                        stats = stats.copy(
                            roundTripTime = (value.members["currentRoundTripTime"] as? Double) ?: 0.0,
                            availableOutgoingBitrate = (value.members["availableOutgoingBitrate"] as? Double) ?: 0.0
                        )
                    }
                    "track" -> {
                        stats = stats.copy(
                            frameWidth = value.members["frameWidth"] as? Int ?: 0,
                            frameHeight = value.members["frameHeight"] as? Int ?: 0,
                            framesPerSecond = value.members["framesPerSecond"] as? Int ?: 0
                        )
                    }
                }
            }
            onStatsUpdate?.invoke(stats)
        }
    }
    
    /**
     * 关闭连接
     */
    fun close() {
        videoCapturer?.stopCapture()
        videoCapturer?.dispose()
        videoCapturer = null
        
        localVideoTrack?.dispose()
        localVideoTrack = null
        
        localAudioTrack?.dispose()
        localAudioTrack = null
        
        localMediaStream?.dispose()
        localMediaStream = null
        
        peerConnection?.close()
        peerConnection = null
        
        peerConnectionFactory?.dispose()
        peerConnectionFactory = null
        
        surfaceTextureHelper?.dispose()
        surfaceTextureHelper = null
        
        _connectionState.value = PeerConnection.PeerConnectionState.CLOSED
    }
}
