package com.chat.app.common.call

import android.app.Notification
import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.app.Service
import android.content.Context
import android.content.Intent
import android.content.pm.ServiceInfo
import android.os.Binder
import android.os.Build
import android.os.IBinder
import android.os.PowerManager
import androidx.core.app.NotificationCompat
import androidx.core.app.ServiceCompat
import com.chat.app.R
import com.chat.app.data.model.CallState
import com.chat.app.data.model.CallType
import com.chat.app.ui.call.CallActivity
import dagger.hilt.android.AndroidEntryPoint
import kotlinx.coroutines.*
import kotlinx.coroutines.flow.collectLatest
import javax.inject.Inject

/**
 * 通话前台服务
 * 
 * 职责：
 * - 保持通话期间应用前台运行
 * - 显示通话通知
 * - 管理唤醒锁
 * - 处理通话生命周期
 */
@AndroidEntryPoint
class CallService : Service() {

    @Inject
    lateinit var callManager: CallManager
    
    @Inject
    lateinit var callAudioManager: CallAudioManager
    
    private val binder = CallBinder()
    private val scope = CoroutineScope(Dispatchers.Main + SupervisorJob())
    
    private var wakeLock: PowerManager.WakeLock? = null
    private var notificationManager: NotificationManager? = null
    
    private var currentCallId: String? = null
    
    companion object {
        const val CHANNEL_ID = "call_channel"
        const val CHANNEL_NAME = "通话"
        const val NOTIFICATION_ID = 1001
        
        // Intent Actions
        const val ACTION_START_CALL = "com.chat.app.action.START_CALL"
        const val ACTION_END_CALL = "com.chat.app.action.END_CALL"
        const val ACTION_ANSWER_CALL = "com.chat.app.action.ANSWER_CALL"
        
        // Intent Extras
        const val EXTRA_CALL_ID = "call_id"
        const val EXTRA_CALL_TYPE = "call_type"
        const val EXTRA_USER_ID = "user_id"
        const val EXTRA_USER_NAME = "user_name"
        const val EXTRA_USER_AVATAR = "user_avatar"
        
        /**
         * 启动通话服务（发起呼叫）
         */
        fun startCall(
            context: Context,
            callId: String,
            callType: CallType,
            userId: Long,
            userName: String,
            userAvatar: String?
        ) {
            val intent = Intent(context, CallService::class.java).apply {
                action = ACTION_START_CALL
                putExtra(EXTRA_CALL_ID, callId)
                putExtra(EXTRA_CALL_TYPE, callType.value)
                putExtra(EXTRA_USER_ID, userId)
                putExtra(EXTRA_USER_NAME, userName)
                putExtra(EXTRA_USER_AVATAR, userAvatar)
            }
            context.startForegroundService(intent)
        }
        
        /**
         * 启动通话服务（接听来电）
         */
        fun startForIncoming(context: Context, callId: String) {
            val intent = Intent(context, CallService::class.java).apply {
                action = ACTION_ANSWER_CALL
                putExtra(EXTRA_CALL_ID, callId)
            }
            context.startForegroundService(intent)
        }
        
        /**
         * 结束通话服务
         */
        fun endCall(context: Context) {
            val intent = Intent(context, CallService::class.java).apply {
                action = ACTION_END_CALL
            }
            context.startService(intent)
        }
    }
    
    override fun onCreate() {
        super.onCreate()
        notificationManager = getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager
        createNotificationChannel()
        acquireWakeLock()
        observeCallState()
    }
    
    override fun onStartCommand(intent: Intent?, flags: Int, startId: Int): Int {
        when (intent?.action) {
            ACTION_START_CALL -> {
                val callId = intent.getStringExtra(EXTRA_CALL_ID) ?: return START_NOT_STICKY
                val callTypeValue = intent.getIntExtra(EXTRA_CALL_TYPE, CallType.AUDIO.value)
                val userId = intent.getLongExtra(EXTRA_USER_ID, 0)
                val userName = intent.getStringExtra(EXTRA_USER_NAME) ?: ""
                val userAvatar = intent.getStringExtra(EXTRA_USER_AVATAR)
                
                currentCallId = callId
                
                // 启动前台服务
                startForegroundWithNotification(
                    callId = callId,
                    callType = CallType.fromValue(callTypeValue),
                    userName = userName,
                    isOutgoing = true
                )
                
                // 发起呼叫
                callManager.startCall(
                    callId = callId,
                    targetUserId = userId,
                    targetUserName = userName,
                    targetUserAvatar = userAvatar,
                    callType = CallType.fromValue(callTypeValue)
                )
            }
            ACTION_ANSWER_CALL -> {
                val callId = intent.getStringExtra(EXTRA_CALL_ID) ?: return START_NOT_STICKY
                currentCallId = callId
                
                callManager.currentCall.value?.let { call ->
                    // 启动前台服务
                    startForegroundWithNotification(
                        callId = callId,
                        callType = call.getCallType(),
                        userName = call.caller.nickname,
                        isOutgoing = false
                    )
                }
                
                callManager.acceptCall()
            }
            ACTION_END_CALL -> {
                callManager.hangup()
                stopForeground(STOP_FOREGROUND_REMOVE)
                stopSelf()
            }
        }
        
        return START_NOT_STICKY
    }
    
    override fun onBind(intent: Intent?): IBinder = binder
    
    override fun onDestroy() {
        super.onDestroy()
        scope.cancel()
        releaseWakeLock()
        callAudioManager.release()
    }
    
    /**
     * 创建通知渠道
     */
    private fun createNotificationChannel() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            val channel = NotificationChannel(
                CHANNEL_ID,
                CHANNEL_NAME,
                NotificationManager.IMPORTANCE_HIGH
            ).apply {
                description = "通话状态通知"
                setShowBadge(false)
                lockscreenVisibility = Notification.VISIBILITY_PUBLIC
            }
            notificationManager?.createNotificationChannel(channel)
        }
    }
    
    /**
     * 启动前台服务并显示通知
     */
    private fun startForegroundWithNotification(
        callId: String,
        callType: CallType,
        userName: String,
        isOutgoing: Boolean
    ) {
        val notification = createCallNotification(
            callId = callId,
            callType = callType,
            userName = userName,
            isOutgoing = isOutgoing
        )
        
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.UPSIDE_DOWN_CAKE) {
            ServiceCompat.startForeground(
                this,
                NOTIFICATION_ID,
                notification,
                ServiceInfo.FOREGROUND_SERVICE_TYPE_CAMERA or
                    ServiceInfo.FOREGROUND_SERVICE_TYPE_MICROPHONE or
                    ServiceInfo.FOREGROUND_SERVICE_TYPE_PHONE_CALL
            )
        } else {
            startForeground(NOTIFICATION_ID, notification)
        }
    }
    
    /**
     * 创建通话通知
     */
    private fun createCallNotification(
        callId: String,
        callType: CallType,
        userName: String,
        isOutgoing: Boolean
    ): Notification {
        // 点击通知打开通话界面
        val contentIntent = CallActivity.createIntent(
            context = this,
            callId = callId,
            isOutgoing = isOutgoing
        ).apply {
            flags = Intent.FLAG_ACTIVITY_SINGLE_TOP or Intent.FLAG_ACTIVITY_NEW_TASK
        }
        val contentPendingIntent = PendingIntent.getActivity(
            this,
            0,
            contentIntent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )
        
        // 挂断按钮
        val hangupIntent = Intent(this, CallService::class.java).apply {
            action = ACTION_END_CALL
        }
        val hangupPendingIntent = PendingIntent.getService(
            this,
            1,
            hangupIntent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )
        
        val callTypeText = if (callType == CallType.VIDEO) "视频通话" else "语音通话"
        val statusText = if (isOutgoing) "正在呼叫..." else "通话中"
        
        return NotificationCompat.Builder(this, CHANNEL_ID)
            .setSmallIcon(R.drawable.ic_call_notification)
            .setContentTitle(userName)
            .setContentText("$callTypeText · $statusText")
            .setPriority(NotificationCompat.PRIORITY_HIGH)
            .setCategory(NotificationCompat.CATEGORY_CALL)
            .setOngoing(true)
            .setVisibility(NotificationCompat.VISIBILITY_PUBLIC)
            .setFullScreenIntent(contentPendingIntent, true)
            .setContentIntent(contentPendingIntent)
            .addAction(
                R.drawable.ic_call_end,
                "挂断",
                hangupPendingIntent
            )
            .build()
    }
    
    /**
     * 更新通话通知
     */
    private fun updateNotification(
        callType: CallType,
        userName: String,
        duration: Long,
        isTalking: Boolean
    ) {
        currentCallId?.let { callId ->
            val notification = createCallNotification(
                callId = callId,
                callType = callType,
                userName = userName,
                isOutgoing = false
            )
            notificationManager?.notify(NOTIFICATION_ID, notification)
        }
    }
    
    /**
     * 观察通话状态
     */
    private fun observeCallState() {
        scope.launch {
            callManager.callState.collectLatest { state ->
                when (state) {
                    CallState.TALKING -> {
                        // 通话开始，进入通话模式
                        callAudioManager.enterCallMode()
                        callAudioManager.stopCurrentSound()
                    }
                    CallState.ENDED -> {
                        // 通话结束，停止服务
                        callAudioManager.playCallEnd()
                        delay(500)
                        callAudioManager.release()
                        stopForeground(STOP_FOREGROUND_REMOVE)
                        stopSelf()
                    }
                    else -> {}
                }
            }
        }
        
        // 监听通话时长
        scope.launch {
            callManager.callDuration.collectLatest { duration ->
                callManager.currentCall.value?.let { call ->
                    updateNotification(
                        callType = call.getCallType(),
                        userName = call.caller.nickname,
                        duration = duration,
                        isTalking = callManager.callState.value == CallState.TALKING
                    )
                }
            }
        }
    }
    
    /**
     * 获取唤醒锁
     */
    private fun acquireWakeLock() {
        val powerManager = getSystemService(Context.POWER_SERVICE) as PowerManager
        wakeLock = powerManager.newWakeLock(
            PowerManager.PARTIAL_WAKE_LOCK,
            "CallService:WakeLock"
        ).apply {
            acquire(30 * 60 * 1000L) // 30分钟
        }
    }
    
    /**
     * 释放唤醒锁
     */
    private fun releaseWakeLock() {
        wakeLock?.let {
            if (it.isHeld) it.release()
        }
    }
    
    /**
     * Binder
     */
    inner class CallBinder : Binder() {
        fun getService(): CallService = this@CallService
    }
}
