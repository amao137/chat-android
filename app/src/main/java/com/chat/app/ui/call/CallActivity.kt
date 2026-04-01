package com.chat.app.ui.call

import android.content.Context
import android.content.Intent
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.animation.*
import androidx.compose.animation.core.*
import androidx.compose.foundation.background
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.viewinterop.AndroidView
import com.chat.app.common.call.CallAudioManager
import com.chat.app.common.call.CallManager
import com.chat.app.common.call.CallService
import com.chat.app.data.model.CallEndReason
import com.chat.app.data.model.CallInfo
import com.chat.app.data.model.CallState
import com.chat.app.data.model.CallType
import com.chat.app.ui.components.AppAvatar
import com.chat.app.ui.theme.ChatAppTheme
import dagger.hilt.android.AndroidEntryPoint
import kotlinx.coroutines.delay
import org.webrtc.SurfaceViewRenderer
import javax.inject.Inject

@AndroidEntryPoint
class CallActivity : ComponentActivity() {

    @Inject
    lateinit var callManager: CallManager
    
    @Inject
    lateinit var callAudioManager: CallAudioManager
    
    private var isOutgoing: Boolean = false
    
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        
        isOutgoing = intent.getBooleanExtra(EXTRA_IS_OUTGOING, false)
        
        setContent {
            ChatAppTheme {
                CallScreen(
                    callManager = callManager,
                    callAudioManager = callAudioManager,
                    isOutgoing = isOutgoing,
                    onFinish = { finish() }
                )
            }
        }
    }
    
    companion object {
        private const val EXTRA_CALL_ID = "call_id"
        private const val EXTRA_IS_OUTGOING = "is_outgoing"
        
        fun createIntent(
            context: Context,
            callId: String,
            isOutgoing: Boolean
        ): Intent {
            return Intent(context, CallActivity::class.java).apply {
                putExtra(EXTRA_CALL_ID, callId)
                putExtra(EXTRA_IS_OUTGOING, isOutgoing)
                flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_SINGLE_TOP
            }
        }
        
        fun startForOutgoing(
            context: Context,
            callId: String
        ) {
            context.startActivity(createIntent(context, callId, true))
        }
        
        fun startForIncoming(
            context: Context,
            callId: String
        ) {
            context.startActivity(createIntent(context, callId, false))
        }
    }
}

@Composable
fun CallScreen(
    callManager: CallManager,
    callAudioManager: CallAudioManager,
    isOutgoing: Boolean,
    onFinish: () -> Unit
) {
    val context = LocalContext.current
    
    // 状态
    val callState by callManager.callState.collectAsState()
    val callInfo by callManager.currentCall.collectAsState()
    val callDuration by callManager.callDuration.collectAsState()
    val isAudioMuted by callManager.isLocalAudioMuted.collectAsState()
    val isVideoEnabled by callManager.isLocalVideoEnabled.collectAsState()
    val isSpeakerOn by callAudioManager.isSpeakerOn.collectAsState()
    val isCaller by callManager.isCaller.collectAsState()
    val endReason by callManager.endReason.collectAsState()
    
    // 控制面板可见性
    var isControlPanelVisible by remember { mutableStateOf(true) }
    
    // 本地和远程视频视图
    var localVideoView by remember { mutableStateOf<SurfaceViewRenderer?>(null) }
    var remoteVideoView by remember { mutableStateOf<SurfaceViewRenderer?>(null) }
    
    // 是否是视频通话
    val isVideoCall = callInfo?.getCallType() == CallType.VIDEO
    
    // 监听通话状态变化
    LaunchedEffect(callState) {
        when (callState) {
            CallState.ENDED -> {
                delay(500)
                onFinish()
            }
            else -> {}
        }
    }
    
    // 初始化视频渲染器
    LaunchedEffect(Unit) {
        // 等待视频视图创建完成
        delay(100)
        if (localVideoView != null && remoteVideoView != null) {
            callManager.setVideoViews(localVideoView!!, remoteVideoView!!)
        }
    }
    
    // 自动隐藏控制面板
    LaunchedEffect(isControlPanelVisible) {
        if (isControlPanelVisible && callState == CallState.TALKING) {
            delay(5000)
            isControlPanelVisible = false
        }
    }
    
    Box(
        modifier = Modifier
            .fillMaxSize()
            .pointerInput(Unit) {
                detectTapGestures {
                    isControlPanelVisible = !isControlPanelVisible
                }
            }
    ) {
        // 背景
        if (isVideoCall && callState == CallState.TALKING) {
            // 视频通话显示远程视频
            AndroidView(
                factory = { ctx ->
                    SurfaceViewRenderer(ctx).apply {
                        init(org.webrtc.EglBase.create().eglBaseContext, null)
                        setEnableHardwareScaler(true)
                        setMirror(false)
                        remoteVideoView = this
                    }
                },
                modifier = Modifier.fillMaxSize()
            )
            
            // 小窗本地视频
            Box(
                modifier = Modifier
                    .align(Alignment.TopEnd)
                    .padding(16.dp)
                    .size(120.dp, 160.dp)
                    .clip(RoundedCornerShape(12.dp))
            ) {
                AndroidView(
                    factory = { ctx ->
                        SurfaceViewRenderer(ctx).apply {
                            init(org.webrtc.EglBase.create().eglBaseContext, null)
                            setEnableHardwareScaler(true)
                            setMirror(true)
                            localVideoView = this
                        }
                    },
                    modifier = Modifier.fillMaxSize()
                )
            }
        } else {
            // 非视频通话显示背景渐变
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(
                        Brush.verticalGradient(
                            colors = listOf(
                                Color(0xFF1A1A2E),
                                Color(0xFF16213E),
                                Color(0xFF0F3460)
                            )
                        )
                    )
            )
        }
        
        // 顶部信息栏
        AnimatedVisibility(
            visible = isControlPanelVisible || callState != CallState.TALKING,
            enter = fadeIn() + slideInVertically(),
            exit = fadeOut() + slideOutVertically(),
            modifier = Modifier.align(Alignment.TopCenter)
        ) {
            CallHeader(
                callInfo = callInfo,
                callState = callState,
                callDuration = callDuration,
                endReason = endReason,
                isVideoCall = isVideoCall
            )
        }
        
        // 呼叫中显示用户头像
        if (callState == CallState.CALLING || callState == CallState.CONNECTING) {
            CallRingAnimation(
                userName = callInfo?.callee?.nickname ?: callInfo?.caller?.nickname ?: "",
                userAvatar = callInfo?.callee?.avatar ?: callInfo?.caller?.avatar,
                statusText = if (callState == CallState.CALLING) "正在呼叫..." else "正在连接..."
            )
        }
        
        // 底部控制面板
        AnimatedVisibility(
            visible = isControlPanelVisible || callState != CallState.TALKING,
            enter = fadeIn() + slideInVertically(initialOffsetY = { it }),
            exit = fadeOut() + slideOutVertically(targetOffsetY = { it }),
            modifier = Modifier.align(Alignment.BottomCenter)
        ) {
            CallControlPanel(
                isVideoCall = isVideoCall,
                callState = callState,
                isAudioMuted = isAudioMuted,
                isVideoEnabled = isVideoEnabled,
                isSpeakerOn = isSpeakerOn,
                isCaller = isCaller,
                onToggleMute = { callManager.toggleMute() },
                onToggleVideo = { callManager.toggleVideo() },
                onToggleSpeaker = { callAudioManager.toggleSpeaker() },
                onSwitchCamera = { callManager.switchCamera() },
                onHangup = {
                    if (callState == CallState.CALLING || callState == CallState.CONNECTING) {
                        callManager.cancelCall()
                    } else {
                        callManager.hangup()
                    }
                    onFinish()
                },
                onCancel = {
                    callManager.cancelCall()
                    onFinish()
                }
            )
        }
    }
}

@Composable
fun CallHeader(
    callInfo: CallInfo?,
    callState: CallState,
    callDuration: Long,
    endReason: CallEndReason,
    isVideoCall: Boolean
) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(top = 48.dp, start = 24.dp, end = 24.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        // 用户名
        Text(
            text = callInfo?.callee?.nickname ?: callInfo?.caller?.nickname ?: "未知",
            fontSize = 24.sp,
            fontWeight = FontWeight.Bold,
            color = Color.White
        )
        
        Spacer(Modifier.height(8.dp))
        
        // 状态文本
        val statusText = when (callState) {
            CallState.CALLING -> "正在呼叫..."
            CallState.RINGING -> "正在响铃..."
            CallState.CONNECTING -> "正在连接..."
            CallState.TALKING -> formatDuration(callDuration)
            CallState.ENDED -> getEndReasonText(endReason)
            else -> ""
        }
        
        Text(
            text = statusText,
            fontSize = 16.sp,
            color = Color.White.copy(alpha = 0.7f)
        )
        
        // 通话类型标签
        if (callState == CallState.TALKING) {
            Spacer(Modifier.height(8.dp))
            Surface(
                shape = RoundedCornerShape(16.dp),
                color = Color.White.copy(alpha = 0.1f)
            ) {
                Text(
                    text = if (isVideoCall) "视频通话" else "语音通话",
                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 4.dp),
                    fontSize = 12.sp,
                    color = Color.White.copy(alpha = 0.8f)
                )
            }
        }
    }
}

@Composable
fun CallRingAnimation(
    userName: String,
    userAvatar: String?,
    statusText: String
) {
    // 呼叫动画
    val infiniteTransition = rememberInfiniteTransition(label = "ringing")
    val scale by infiniteTransition.animateFloat(
        initialValue = 1f,
        targetValue = 1.1f,
        animationSpec = infiniteRepeatable(
            animation = tween(1000, easing = EaseInOutCubic),
            repeatMode = RepeatMode.Reverse
        ),
        label = "scale"
    )
    
    // 波纹动画
    val rippleAlpha by infiniteTransition.animateFloat(
        initialValue = 0.5f,
        targetValue = 0f,
        animationSpec = infiniteRepeatable(
            animation = tween(1500, easing = LinearEasing),
            repeatMode = RepeatMode.Restart
        ),
        label = "ripple"
    )
    
    Box(
        modifier = Modifier.fillMaxSize(),
        contentAlignment = Alignment.Center
    ) {
        // 波纹效果
        repeat(3) { index ->
            val delayMs = index * 500
            val animatedScale by infiniteTransition.animateFloat(
                initialValue = 1f,
                targetValue = 1.8f,
                animationSpec = infiniteRepeatable(
                    animation = tween(2000, delayMs, easing = LinearEasing),
                    repeatMode = RepeatMode.Restart
                ),
                label = "ripple_$index"
            )
            
            Box(
                modifier = Modifier
                    .size(160.dp)
                    .scale(animatedScale)
                    .alpha(rippleAlpha)
                    .background(
                        Color.White.copy(alpha = 0.1f),
                        CircleShape
                    )
            )
        }
        
        // 头像
        Column(
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Box(
                modifier = Modifier.scale(scale)
            ) {
                AppAvatar(
                    url = userAvatar,
                    size = 120.dp
                )
            }
            
            Spacer(Modifier.height(24.dp))
            
            Text(
                text = userName,
                fontSize = 28.sp,
                fontWeight = FontWeight.Bold,
                color = Color.White
            )
            
            Spacer(Modifier.height(12.dp))
            
            Text(
                text = statusText,
                fontSize = 16.sp,
                color = Color.White.copy(alpha = 0.7f)
            )
        }
    }
}

@Composable
fun CallControlPanel(
    isVideoCall: Boolean,
    callState: CallState,
    isAudioMuted: Boolean,
    isVideoEnabled: Boolean,
    isSpeakerOn: Boolean,
    isCaller: Boolean,
    onToggleMute: () -> Unit,
    onToggleVideo: () -> Unit,
    onToggleSpeaker: () -> Unit,
    onSwitchCamera: () -> Unit,
    onHangup: () -> Unit,
    onCancel: () -> Unit
) {
    val isTalking = callState == CallState.TALKING
    
    Surface(
        modifier = Modifier.fillMaxWidth(),
        color = Color.Black.copy(alpha = 0.3f)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(vertical = 32.dp, horizontal = 24.dp),
            horizontalArrangement = Arrangement.SpaceEvenly,
            verticalAlignment = Alignment.CenterVertically
        ) {
            // 静音按钮
            ControlButton(
                icon = if (isAudioMuted) Icons.Default.MicOff else Icons.Default.Mic,
                backgroundColor = if (isAudioMuted) Color.White else Color.White.copy(alpha = 0.2f),
                iconTint = if (isAudioMuted) Color(0xFF1A1A2E) else Color.White,
                contentDescription = "静音",
                onClick = onToggleMute
            )
            
            // 扬声器按钮（仅语音通话显示）
            if (!isVideoCall) {
                ControlButton(
                    icon = if (isSpeakerOn) Icons.Default.VolumeUp else Icons.Default.VolumeDown,
                    backgroundColor = if (isSpeakerOn) Color.White else Color.White.copy(alpha = 0.2f),
                    iconTint = if (isSpeakerOn) Color(0xFF1A1A2E) else Color.White,
                    contentDescription = "扬声器",
                    onClick = onToggleSpeaker
                )
            }
            
            // 视频开关按钮（仅视频通话显示）
            if (isVideoCall) {
                ControlButton(
                    icon = if (isVideoEnabled) Icons.Default.Videocam else Icons.Default.VideocamOff,
                    backgroundColor = if (isVideoEnabled) Color.White else Color.White.copy(alpha = 0.2f),
                    iconTint = if (isVideoEnabled) Color(0xFF1A1A2E) else Color.White,
                    contentDescription = "视频",
                    onClick = onToggleVideo
                )
            }
            
            // 切换摄像头（仅视频通话且开启时显示）
            if (isVideoCall && isVideoEnabled) {
                ControlButton(
                    icon = Icons.Default.Cameraswitch,
                    backgroundColor = Color.White.copy(alpha = 0.2f),
                    iconTint = Color.White,
                    contentDescription = "切换摄像头",
                    onClick = onSwitchCamera
                )
            }
            
            // 挂断按钮
            ControlButton(
                icon = Icons.Default.CallEnd,
                backgroundColor = Color(0xFFE53935),
                iconTint = Color.White,
                contentDescription = "挂断",
                onClick = onHangup
            )
        }
    }
}

@Composable
fun ControlButton(
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    backgroundColor: Color,
    iconTint: Color,
    contentDescription: String,
    onClick: () -> Unit
) {
    FloatingActionButton(
        onClick = onClick,
        modifier = Modifier.size(56.dp),
        shape = CircleShape,
        containerColor = backgroundColor,
        contentColor = iconTint
    ) {
        Icon(
            imageVector = icon,
            contentDescription = contentDescription,
            modifier = Modifier.size(24.dp)
        )
    }
}

// 格式化通话时长
fun formatDuration(seconds: Long): String {
    val minutes = seconds / 60
    val secs = seconds % 60
    return String.format("%02d:%02d", minutes, secs)
}

// 获取结束原因文本
fun getEndReasonText(reason: CallEndReason): String {
    return when (reason) {
        CallEndReason.NORMAL -> "通话结束"
        CallEndReason.REJECTED -> "对方已拒绝"
        CallEndReason.CANCELLED -> "已取消"
        CallEndReason.TIMEOUT -> "无人接听"
        CallEndReason.BUSY -> "对方忙线中"
        CallEndReason.NETWORK_ERROR -> "网络异常"
        CallEndReason.REMOTE_HANGUP -> "对方已挂断"
        CallEndReason.UNKNOWN -> "通话结束"
    }
}
