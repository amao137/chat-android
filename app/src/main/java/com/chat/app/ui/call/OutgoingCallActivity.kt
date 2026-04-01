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
import com.chat.app.common.call.CallManager
import com.chat.app.data.model.CallEndReason
import com.chat.app.data.model.CallState
import com.chat.app.data.model.CallType
import com.chat.app.ui.components.AppAvatar
import com.chat.app.ui.theme.ChatAppTheme
import dagger.hilt.android.AndroidEntryPoint
import kotlinx.coroutines.delay
import javax.inject.Inject

/**
 * 呼出通话等待界面
 * 
 * 显示呼叫中状态，等待对方接听
 */
@AndroidEntryPoint
class OutgoingCallActivity : ComponentActivity() {

    @Inject
    lateinit var callManager: CallManager
    
    companion object {
        private const val EXTRA_TARGET_USER_ID = "target_user_id"
        private const val EXTRA_TARGET_USER_NAME = "target_user_name"
        private const val EXTRA_TARGET_USER_AVATAR = "target_user_avatar"
        private const val EXTRA_CALL_TYPE = "call_type"
        
        fun start(
            context: Context,
            targetUserId: Long,
            targetUserName: String,
            targetUserAvatar: String?,
            callType: CallType
        ) {
            context.startActivity(
                Intent(context, OutgoingCallActivity::class.java).apply {
                    putExtra(EXTRA_TARGET_USER_ID, targetUserId)
                    putExtra(EXTRA_TARGET_USER_NAME, targetUserName)
                    putExtra(EXTRA_TARGET_USER_AVATAR, targetUserAvatar)
                    putExtra(EXTRA_CALL_TYPE, callType.value)
                    addFlags(Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TOP)
                }
            )
        }
    }
    
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        
        val targetUserId = intent.getLongExtra(EXTRA_TARGET_USER_ID, 0)
        val targetUserName = intent.getStringExtra(EXTRA_TARGET_USER_NAME) ?: ""
        val targetUserAvatar = intent.getStringExtra(EXTRA_TARGET_USER_AVATAR)
        val callTypeValue = intent.getIntExtra(EXTRA_CALL_TYPE, CallType.AUDIO.value)
        val callType = CallType.fromValue(callTypeValue)
        
        setContent {
            ChatAppTheme {
                OutgoingCallScreen(
                    callManager = callManager,
                    targetUserId = targetUserId,
                    targetUserName = targetUserName,
                    targetUserAvatar = targetUserAvatar,
                    callType = callType,
                    onFinish = { finish() }
                )
            }
        }
    }
}

@Composable
fun OutgoingCallScreen(
    callManager: CallManager,
    targetUserId: Long,
    targetUserName: String,
    targetUserAvatar: String?,
    callType: CallType,
    onFinish: () -> Unit
) {
    val context = LocalContext.current
    
    val callState by callManager.callState.collectAsState()
    val callInfo by callManager.currentCall.collectAsState()
    val endReason by callManager.endReason.collectAsState()
    
    // 超时计时
    var timeoutSeconds by remember { mutableStateOf(0) }
    
    // 监听通话状态
    LaunchedEffect(callState) {
        when (callState) {
            CallState.TALKING -> {
                // 对方接听，跳转到通话界面
                callInfo?.let { call ->
                    CallActivity.startForOutgoing(context, call.callId)
                }
                onFinish()
            }
            CallState.ENDED -> {
                // 通话结束（对方拒绝、忙线等）
                delay(1000)
                onFinish()
            }
            else -> {}
        }
    }
    
    // 超时计时（60秒无人接听自动取消）
    LaunchedEffect(callState) {
        if (callState == CallState.CALLING) {
            while (timeoutSeconds < 60) {
                delay(1000)
                timeoutSeconds++
            }
            // 超时取消
            callManager.cancelCall()
        }
    }
    
    // 呼叫动画
    val infiniteTransition = rememberInfiniteTransition(label = "calling")
    val scale by infiniteTransition.animateFloat(
        initialValue = 1f,
        targetValue = 1.1f,
        animationSpec = infiniteRepeatable(
            animation = tween(800, easing = EaseInOutCubic),
            repeatMode = RepeatMode.Reverse
        ),
        label = "scale"
    )
    
    // 波纹动画
    val rippleScale by infiniteTransition.animateFloat(
        initialValue = 0.8f,
        targetValue = 2f,
        animationSpec = infiniteRepeatable(
            animation = tween(1500, easing = LinearEasing),
            repeatMode = RepeatMode.Restart
        ),
        label = "ripple"
    )
    
    val rippleAlpha by infiniteTransition.animateFloat(
        initialValue = 0.6f,
        targetValue = 0f,
        animationSpec = infiniteRepeatable(
            animation = tween(1500, easing = LinearEasing),
            repeatMode = RepeatMode.Restart
        ),
        label = "rippleAlpha"
    )
    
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
                
                // 头像
                Box(
                    modifier = Modifier.scale(scale)
                ) {
                    AppAvatar(
                        url = targetUserAvatar,
                        size = 120.dp
                    )
                }
            }
            
            Spacer(Modifier.height(32.dp))
            
            // 用户名
            Text(
                text = targetUserName,
                fontSize = 28.sp,
                fontWeight = FontWeight.Bold,
                color = Color.White
            )
            
            Spacer(Modifier.height(16.dp))
            
            // 状态文本
            val statusText = when (callState) {
                CallState.CALLING -> if (callType == CallType.VIDEO) "正在发起视频通话..." else "正在发起语音通话..."
                CallState.CONNECTING -> "正在连接..."
                CallState.ENDED -> getEndReasonText(endReason)
                else -> ""
            }
            
            Text(
                text = statusText,
                fontSize = 16.sp,
                color = Color.White.copy(alpha = 0.7f)
            )
            
            // 超时倒计时
            if (callState == CallState.CALLING) {
                Spacer(Modifier.height(8.dp))
                Text(
                    text = "${60 - timeoutSeconds}秒后自动取消",
                    fontSize = 14.sp,
                    color = Color.White.copy(alpha = 0.5f)
                )
            }
        }
        
        // 底部取消按钮
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .align(Alignment.BottomCenter)
                .padding(bottom = 80.dp),
            horizontalArrangement = Arrangement.Center
        ) {
            FloatingActionButton(
                onClick = {
                    callManager.cancelCall()
                    onFinish()
                },
                modifier = Modifier.size(72.dp),
                shape = CircleShape,
                containerColor = Color(0xFFE53935),
                contentColor = Color.White
            ) {
                Icon(
                    imageVector = Icons.Default.CallEnd,
                    contentDescription = "取消",
                    modifier = Modifier.size(32.dp)
                )
            }
        }
    }
}
