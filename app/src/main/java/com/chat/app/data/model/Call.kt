package com.chat.app.data.model

import kotlinx.serialization.Serializable

/**
 * 通话类型
 */
enum class CallType(val value: Int) {
    AUDIO(1),       // 语音通话
    VIDEO(2);       // 视频通话
    
    companion object {
        fun fromValue(value: Int): CallType {
            return values().find { it.value == value } ?: AUDIO
        }
    }
}

/**
 * 通话状态
 */
enum class CallState {
    IDLE,           // 空闲
    CALLING,        // 呼叫中
    RINGING,        // 响铃中（被叫）
    CONNECTING,     // 连接中
    TALKING,        // 通话中
    ENDING,         // 结束中
    ENDED;          // 已结束
    
    fun isActive(): Boolean = this in listOf(CALLING, RINGING, CONNECTING, TALKING)
}

/**
 * 结束原因
 */
enum class CallEndReason {
    NORMAL,         // 正常挂断
    REJECTED,       // 被拒绝
    CANCELLED,      // 取消
    TIMEOUT,        // 超时
    BUSY,           // 忙线
    NETWORK_ERROR,  // 网络错误
    REMOTE_HANGUP,  // 对方挂断
    UNKNOWN         // 未知原因
}

/**
 * 通话参与者
 */
@Serializable
data class CallUser(
    val userId: Long,
    val nickname: String,
    val avatar: String? = null,
    val isMuted: Boolean = false,
    val isVideoEnabled: Boolean = true,
    val isScreenSharing: Boolean = false
)

/**
 * 通话信息
 */
@Serializable
data class CallInfo(
    val callId: String,
    val type: Int = CallType.AUDIO.value,
    val caller: CallUser,
    val callee: CallUser? = null,        // 被叫方（1v1）
    val callees: List<CallUser>? = null, // 被叫方列表（群聊）
    val groupId: Long? = null,           // 群组ID（群通话）
    val roomId: String? = null,          // 房间ID
    val createTime: Long = System.currentTimeMillis(),
    val startTime: Long? = null,         // 接通时间
    val endTime: Long? = null            // 结束时间
) {
    fun getDuration(): Long {
        return if (startTime != null && endTime != null) {
            endTime - startTime
        } else 0L
    }
    
    fun isGroupCall(): Boolean = groupId != null
    
    fun getCallType(): CallType = CallType.fromValue(type)
}

/**
 * 通话邀请
 */
@Serializable
data class CallInvite(
    val callId: String,
    val callerId: Long,
    val callerName: String,
    val callerAvatar: String?,
    val type: Int,
    val groupId: Long? = null,
    val timestamp: Long = System.currentTimeMillis()
)

/**
 * SDP信息
 */
@Serializable
data class SdpInfo(
    val callId: String,
    val userId: Long,
    val sdp: String,
    val type: String  // "offer" or "answer"
)

/**
 * ICE候选
 */
@Serializable
data class IceCandidate(
    val callId: String,
    val userId: Long,
    val candidate: String,
    val sdpMid: String?,
    val sdpMLineIndex: Int
)

/**
 * 通话房间信息
 */
@Serializable
data class CallRoom(
    val roomId: String,
    val callId: String,
    val hostId: Long,
    val type: Int,
    val users: List<CallUser>,
    val createTime: Long,
    val startTime: Long? = null
)

/**
 * 通话统计信息
 */
data class CallStats(
    val bytesSent: Long = 0,
    val bytesReceived: Long = 0,
    val packetsLost: Int = 0,
    val roundTripTime: Double = 0.0,
    val availableOutgoingBitrate: Double = 0.0,
    val jitter: Double = 0.0,
    val frameWidth: Int = 0,
    val frameHeight: Int = 0,
    val framesPerSecond: Int = 0
)

/**
 * 通话配置
 */
data class CallConfig(
    val iceServers: List<IceServer> = listOf(
        IceServer("stun:stun.l.google.com:19302"),
        IceServer("stun:stun1.l.google.com:19302")
    ),
    val videoWidth: Int = 640,
    val videoHeight: Int = 480,
    val videoFps: Int = 30,
    val audioCodec: String = "OPUS",
    val videoCodec: String = "VP8"
)

/**
 * ICE服务器
 */
data class IceServer(
    val url: String,
    val username: String? = null,
    val password: String? = null
)
