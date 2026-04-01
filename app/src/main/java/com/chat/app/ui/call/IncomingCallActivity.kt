package com.chat.app.ui.call

import android.content.Context
import android.content.Intent
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.animation.core.*
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Call
import androidx.compose.material.icons.filled.CallEnd
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.scale
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.chat.app.common.call.CallAudioManager
import com.chat.app.common.call.CallManager
import com.chat.app.common.call.CallService
import com.chat.app.data.model.CallEndReason
import com.chat.app.data.model.CallState
import com.chat.app.data.model.CallType
import com.chat.app.data.model.CallInvite
import com.chat.app.ui.components.AppAvatar
import com.chat.app.ui.theme.ChatAppTheme
import dagger.hilt.android.AndroidEntryPoint
import kotlinx.coroutines.delay
import javax.inject.Inject

/**
 * 来电界面
 * 
 * 显示来电信息，用户可选择接听或拒绝
 */
@AndroidEntryPoint
class IncomingCallActivity : ComponentActivity() {

    @Inject
    lateinit var callManager: CallManager
    
    @Inject
    lateinit var callAudioManager: CallAudioManager
    
    private var callInvite: CallInvite? = null

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        
        // 解析来电信息
        callInvite = parseCallInvite(intent)
        
        // 播放来电铃声和振动
        callAudioManager.playRingtone()
        callAudioManager.startVibration()
        
        // 设置来电监听
        callManager.onIncomingCall = { invite ->
            // 已在来电界面，忽略
        }
        
        setContent {
            ChatAppTheme {
                callInvite?.let { invite ->
                    IncomingCallScreen(
                        invite = invite,
                        callManager = callManager,
                        callAudioManager = callAudioManager,
                        onAccept = {
                            // 停止铃声和振动
                            callAudioManager.stopCurrentSound()
                            callAudioManager.stopVibration()
                            
                            // 接听来电
                            callManager.acceptCall()
                            
                            // 启动通话服务
                            CallService.startForIncoming(this, invite.callId)
                            
                            // 跳转到通话界面
                            CallActivity.startForIncoming(this, invite.callId)
                            finish()
                        },
                        onReject = {
                            callAudioManager.stopCurrentSound()
                            callAudioManager.stopVibration()
                            callManager.rejectCall()
                            finish()
                        },
                        onFinish = { finish() }
                    )
                } ?: run {
                    // 无效来电，关闭
                    finish()
                }
            }
        }
    }
    
    override fun onDestroy() {
        super.onDestroy()
        // 确保停止铃声和振动
        callAudioManager.stopCurrentSound()
        callAudioManager.stopVibration()
    }
    
    private fun parseCallInvite(intent: Intent): CallInvite? {
        return CallInvite(
            callId = intent.getStringExtra(EXTRA_CALL_ID) ?: return null,
            callerId = intent.getLongExtra(EXTRA_CALLER_ID, 0),
            callerName = intent.getStringExtra(EXTRA_CALLER_NAME) ?: "",
            callerAvatar = intent.getStringExtra(EXTRA_CALLER_AVATAR),
            type = intent.getIntExtra(EXTRA_CALL_TYPE, 1),
            groupId = intent.getLongExtra(EXTRA_GROUP_ID, 0).takeIf { it > 0 }
        )
    }

    companion object {
        private const val EXTRA_CALL_ID = "call_id"
        private const val EXTRA_CALLER_ID = "caller_id"
        private const val EXTRA_CALLER_NAME = "caller_name"
        private const val EXTRA_CALLER_AVATAR = "caller_avatar"
        private const val EXTRA_CALL_TYPE = "call_type"
        private const val EXTRA_GROUP_ID = "group_id"
        
        fun start(
            context: Context,
            invite: CallInvite
        ) {
            context.startActivity(
                Intent(context, IncomingCallActivity::class.java).apply {
                    putExtra(EXTRA_CALL_ID, invite.callId)
                    putExtra(EXTRA_CALLER_ID, invite.callerId)
                    putExtra(EXTRA_CALLER_NAME, invite.callerName)
                    putExtra(EXTRA_CALLER_AVATAR, invite.callerAvatar)
                    putExtra(EXTRA_CALL_TYPE, invite.type)
                    invite.groupId?.let { putExtra(EXTRA_GROUP_ID, it) }
                    addFlags(Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TOP)
                }
            )
        }
    }
}

@Composable
fun IncomingCallScreen(
    invite: CallInvite,
    callManager: CallManager,
    callAudioManager: CallAudioManager,
    onAccept: () -> Unit,
    onReject: () -> Unit,
    onFinish: () -> Unit
) {
    val callType = if (invite.type == CallType.VIDEO.value) "视频通话" else "语音通话"
    val context = LocalContext.current
    
    // 通话状态
    val callState by callManager.callState.collectAsState()
    val endReason by callManager.endReason.collectAsState()
    
    // 超时计时（45秒无人接听自动拒绝）
    var timeoutSeconds by remember { mutableStateOf(0) }
    
    // 监听通话状态变化
    LaunchedEffect(callState) {
        when (callState) {
            CallState.ENDED -> {
                callAudioManager.stopCurrentSound()
                callAudioManager.stopVibration()
                delay(500)
                onFinish()
            }
            CallState.CONNECTING, CallState.TALKING -> {
                // 已被其他地方处理
            }
            else -> {}
        }
    }
    
    // 超时计时
    LaunchedEffect(callState) {
        if (callState == CallState.RINGING) {
            while (timeoutSeconds < 45 && callState == CallState.RINGING) {
                delay(1000)
                timeoutSeconds++
            }
            // 超时拒绝
            if (callState == CallState.RINGING) {
                callManager.rejectCall()
            }
        }
    }
    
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
    val rippleScale by infiniteTransition.animateFloat(
        initialValue = 0.8f,
        targetValue = 1.8f,
        animationSpec = infiniteRepeatable(
            animation = tween(1500, easing = LinearEasing),
            repeatMode = RepeatMode.Restart
        ),
        label = "ripple"
    )
    
    val rippleAlpha by infiniteTransition.animateFloat(
        initialValue = 0.5f,
        targetValue = 0f,
        animationSpec = infiniteRepeatable(
            animation = tween(1500, easing = LinearEasing),
            repeatMode = RepeatMode.Restart
        ),
        label = "rippleAlpha"
    )
    
    // 状态文本
    val statusText = when (callState) {
        CallState.RINGING -> "邀请你进行$callType"
        CallState.ENDED -> getEndReasonText(endReason)
        else -> ""
    }
    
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
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .align(Alignment.Center),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            // 波纹效果和头像
            Box(
                contentAlignment = Alignment.Center
            ) {
                // 波纹
                if (callState == CallState.RINGING) {
                    repeat(3) { index ->
                        Box(
                            modifier = Modifier
                                .size(160.dp)
                                .scale(rippleScale)
                                .alpha(rippleAlpha)
                                .background(
                                    Color.White.copy(alpha = 0.1f),
                                    CircleShape
                                )
                        )
                    }
                }
                
                // 头像
                Box(
                    modifier = Modifier.scale(scale)
                ) {
                    AppAvatar(
                        url = invite.callerAvatar,
                        size = 120.dp
                    )
                }
            }
            
            Spacer(Modifier.height(24.dp))
            
            // 来电者名称
            Text(
                text = invite.callerName,
                fontSize = 28.sp,
                fontWeight = FontWeight.Bold,
                color = Color.White
            )
            
            Spacer(Modifier.height(12.dp))
            
            // 来电类型
            Text(
                text = statusText,
                fontSize = 18.sp,
                color = Color.White.copy(alpha = 0.7f)
            )
            
            // 超时倒计时
            if (callState == CallState.RINGING) {
                Spacer(Modifier.height(16.dp))
                Text(
                    text = "${45 - timeoutSeconds}秒后自动拒绝",
                    fontSize = 14.sp,
                    color = Color.White.copy(alpha = 0.5f)
                )
            }
        }
        
        // 底部按钮
        if (callState == CallState.RINGING) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .align(Alignment.BottomCenter)
                    .padding(bottom = 80.dp),
                horizontalArrangement = Arrangement.SpaceEvenly
            ) {
                // 拒绝按钮
                Column(
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    FloatingActionButton(
                        onClick = onReject,
                        modifier = Modifier.size(72.dp),
                        shape = CircleShape,
                        containerColor = Color(0xFFE53935),
                        contentColor = Color.White
                    ) {
                        Icon(
                            imageVector = Icons.Default.CallEnd,
                            contentDescription = "拒绝",
                            modifier = Modifier.size(32.dp)
                        )
                    }
                    Spacer(Modifier.height(8.dp))
                    Text(
                        text = "拒绝",
                        color = Color.White.copy(alpha = 0.8f),
                        fontSize = 14.sp
                    )
                }
                
                // 接听按钮
                Column(
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    FloatingActionButton(
                        onClick = onAccept,
                        modifier = Modifier.size(72.dp),
                        shape = CircleShape,
                        containerColor = Color(0xFF07C160),
                        contentColor = Color.White
                    ) {
                        Icon(
                            imageVector = Icons.Default.Call,
                            contentDescription = "接听",
                            modifier = Modifier.size(32.dp)
                        )
                    }
                    Spacer(Modifier.height(8.dp))
                    Text(
                        text = "接听",
                        color = Color.White.copy(alpha = 0.8f),
                        fontSize = 14.sp
                    )
                }
            }
        }
    }
}

// 获取结束原因文本
private fun getEndReasonText(reason: CallEndReason): String {
    return when (reason) {
        CallEndReason.NORMAL -> "通话已结束"
        CallEndReason.REJECTED -> "已拒绝"
        CallEndReason.CANCELLED -> "对方已取消"
        CallEndReason.TIMEOUT -> "无人接听"
        CallEndReason.BUSY -> "对方忙线中"
        CallEndReason.NETWORK_ERROR -> "网络异常"
        CallEndReason.REMOTE_HANGUP -> "对方已挂断"
        CallEndReason.UNKNOWN -> "通话已结束"
    }
}