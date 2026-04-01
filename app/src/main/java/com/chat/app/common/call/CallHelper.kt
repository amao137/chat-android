package com.chat.app.common.call

import android.Manifest
import android.content.Context
import android.content.pm.PackageManager
import android.os.Build
import androidx.core.content.ContextCompat
import com.chat.app.data.model.CallType
import com.chat.app.ui.call.IncomingCallActivity
import com.chat.app.ui.call.OutgoingCallActivity
import javax.inject.Inject
import javax.inject.Singleton

/**
 * 通话帮助类
 * 
 * 提供简化的通话API调用
 */
@Singleton
class CallHelper @Inject constructor(
    private val callManager: CallManager
) {
    /**
     * 发起语音通话
     */
    fun startVoiceCall(
        context: Context,
        targetUserId: Long,
        targetUserName: String,
        targetUserAvatar: String?
    ): Boolean {
        if (!checkCallPermissions(context)) {
            return false
        }
        
        if (callManager.hasActiveCall()) {
            return false
        }
        
        // 启动通话服务
        val callId = java.util.UUID.randomUUID().toString()
        CallService.startCall(
            context = context,
            callId = callId,
            callType = CallType.AUDIO,
            userId = targetUserId,
            userName = targetUserName,
            userAvatar = targetUserAvatar
        )
        
        // 打开呼叫等待界面
        OutgoingCallActivity.start(
            context = context,
            targetUserId = targetUserId,
            targetUserName = targetUserName,
            targetUserAvatar = targetUserAvatar,
            callType = CallType.AUDIO
        )
        
        return true
    }
    
    /**
     * 发起视频通话
     */
    fun startVideoCall(
        context: Context,
        targetUserId: Long,
        targetUserName: String,
        targetUserAvatar: String?
    ): Boolean {
        if (!checkCallPermissions(context)) {
            return false
        }
        
        if (callManager.hasActiveCall()) {
            return false
        }
        
        // 启动通话服务
        val callId = java.util.UUID.randomUUID().toString()
        CallService.startCall(
            context = context,
            callId = callId,
            callType = CallType.VIDEO,
            userId = targetUserId,
            userName = targetUserName,
            userAvatar = targetUserAvatar
        )
        
        // 打开呼叫等待界面
        OutgoingCallActivity.start(
            context = context,
            targetUserId = targetUserId,
            targetUserName = targetUserName,
            targetUserAvatar = targetUserAvatar,
            callType = CallType.VIDEO
        )
        
        return true
    }
    
    /**
     * 处理来电
     */
    fun handleIncomingCall(
        context: Context,
        invite: com.chat.app.data.model.CallInvite
    ) {
        if (callManager.hasActiveCall()) {
            // 已有通话，返回忙线
            callManager.rejectCall()
            return
        }
        
        // 显示来电界面
        IncomingCallActivity.start(context, invite)
    }
    
    /**
     * 检查通话权限
     */
    fun checkCallPermissions(context: Context): Boolean {
        val permissions = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            arrayOf(
                Manifest.permission.CAMERA,
                Manifest.permission.RECORD_AUDIO,
                Manifest.permission.POST_NOTIFICATIONS
            )
        } else {
            arrayOf(
                Manifest.permission.CAMERA,
                Manifest.permission.RECORD_AUDIO
            )
        }
        
        return permissions.all {
            ContextCompat.checkSelfPermission(context, it) == PackageManager.PERMISSION_GRANTED
        }
    }
    
    /**
     * 获取需要的通话权限列表
     */
    fun getRequiredPermissions(): Array<String> {
        return if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            arrayOf(
                Manifest.permission.CAMERA,
                Manifest.permission.RECORD_AUDIO,
                Manifest.permission.POST_NOTIFICATIONS
            )
        } else {
            arrayOf(
                Manifest.permission.CAMERA,
                Manifest.permission.RECORD_AUDIO
            )
        }
    }
    
    /**
     * 检查是否有活跃通话
     */
    fun hasActiveCall(): Boolean = callManager.hasActiveCall()
}
