package com.chat.app.common.push

import com.chat.app.BuildConfig
import com.google.gson.Gson
import com.google.gson.annotations.SerializedName

/**
 * WebSocket消息协议
 * 
 * 与服务端 Message.java 协议对应
 */
data class WsMessage(
    @SerializedName("msgId")
    val msgId: Long? = null,        // 消息ID
    
    @SerializedName("type")
    val type: Int,                  // 消息类型
    
    @SerializedName("chatType")
    val chatType: Int? = null,      // 聊天类型(1单聊/2群聊)
    
    @SerializedName("fromId")
    val fromId: Long? = null,       // 发送者ID
    
    @SerializedName("toId")
    val toId: Long? = null,         // 接收者ID(单聊)或群组ID(群聊)
    
    @SerializedName("content")
    val content: String? = null,    // 消息内容
    
    @SerializedName("extra")
    val extra: String? = null,      // 扩展数据(JSON格式)
    
    @SerializedName("atUserIds")
    val atUserIds: List<Long>? = null,  // @成员ID列表
    
    @SerializedName("timestamp")
    val timestamp: Long? = null     // 时间戳
) {
    /**
     * 转换为JSON字符串
     */
    fun toJson(): String = Gson().toJson(this)

    companion object {
        // ==================== 基础消息类型 ====================
        /** 心跳 */
        const val TYPE_HEARTBEAT = 0
        /** 登录 */
        const val TYPE_LOGIN = -1
        /** 登出 */
        const val TYPE_LOGOUT = -2
        /** ACK确认 */
        const val TYPE_ACK = -3
        /** 离线消息通知 */
        const val TYPE_OFFLINE_MSG = -4
        /** 系统消息 */
        const val TYPE_SYSTEM = 6

        // ==================== 业务消息类型 ====================
        /** 文本消息 */
        const val TYPE_TEXT = 1
        /** 图片消息 */
        const val TYPE_IMAGE = 2
        /** 文件消息 */
        const val TYPE_FILE = 3
        /** 语音消息 */
        const val TYPE_VOICE = 4
        /** 视频消息 */
        const val TYPE_VIDEO = 5
        /** @提醒消息 */
        const val TYPE_AT = 7
        /** 位置消息 */
        const val TYPE_LOCATION = 8
        /** 自定义消息 */
        const val TYPE_CUSTOM = 99

        // ==================== 通话信令类型 (type >= 100) ====================
        /** 呼叫邀请 */
        const val TYPE_CALL_INVITE = 100
        /** 响铃（被叫已收到） */
        const val TYPE_CALL_RINGING = 101
        /** 接听 */
        const val TYPE_CALL_ACCEPT = 102
        /** 拒绝 */
        const val TYPE_CALL_REJECT = 103
        /** 取消呼叫 */
        const val TYPE_CALL_CANCEL = 104
        /** 挂断 */
        const val TYPE_CALL_HANGUP = 105
        /** 忙线 */
        const val TYPE_CALL_BUSY = 106
        /** 呼叫超时 */
        const val TYPE_CALL_TIMEOUT = 107
        
        /** SDP Offer */
        const val TYPE_CALL_SDP_OFFER = 110
        /** SDP Answer */
        const val TYPE_CALL_SDP_ANSWER = 111
        /** ICE Candidate */
        const val TYPE_CALL_ICE_CANDIDATE = 112
        
        // ==================== 聊天类型 ====================
        /** 单聊 */
        const val CHAT_TYPE_PRIVATE = 1
        /** 群聊 */
        const val CHAT_TYPE_GROUP = 2

        // ==================== 通话类型 ====================
        /** 语音通话 */
        const val CALL_TYPE_AUDIO = 1
        /** 视频通话 */
        const val CALL_TYPE_VIDEO = 2

        /**
         * 从JSON字符串解析
         */
        fun fromJson(json: String): WsMessage = Gson().fromJson(json, WsMessage::class.java)

        /**
         * 创建登录消息
         */
        fun createLogin(token: String): WsMessage {
            return WsMessage(
                type = TYPE_LOGIN,
                content = token,
                timestamp = System.currentTimeMillis()
            )
        }

        /**
         * 创建心跳消息
         */
        fun createHeartbeat(): WsMessage {
            return WsMessage(
                type = TYPE_HEARTBEAT,
                timestamp = System.currentTimeMillis()
            )
        }

        /**
         * 创建文本消息
         */
        fun createTextMessage(
            toId: Long,
            chatType: Int,
            content: String
        ): WsMessage {
            return WsMessage(
                type = TYPE_TEXT,
                chatType = chatType,
                toId = toId,
                content = content,
                timestamp = System.currentTimeMillis()
            )
        }

        /**
         * 创建图片消息
         */
        fun createImageMessage(
            toId: Long,
            chatType: Int,
            imageUrl: String,
            width: Int,
            height: Int
        ): WsMessage {
            return WsMessage(
                type = TYPE_IMAGE,
                chatType = chatType,
                toId = toId,
                content = imageUrl,
                extra = Gson().toJson(mapOf("width" to width, "height" to height)),
                timestamp = System.currentTimeMillis()
            )
        }

        /**
         * 创建语音消息
         */
        fun createVoiceMessage(
            toId: Long,
            chatType: Int,
            voiceUrl: String,
            duration: Int
        ): WsMessage {
            return WsMessage(
                type = TYPE_VOICE,
                chatType = chatType,
                toId = toId,
                content = voiceUrl,
                extra = Gson().toJson(mapOf("duration" to duration)),
                timestamp = System.currentTimeMillis()
            )
        }

        /**
         * 创建消息已读
         */
        fun createMsgRead(toId: Long, chatType: Int, lastMsgId: Long): WsMessage {
            return WsMessage(
                type = TYPE_ACK,
                chatType = chatType,
                toId = toId,
                msgId = lastMsgId,
                timestamp = System.currentTimeMillis()
            )
        }

        /**
         * 创建呼叫邀请
         */
        fun createCallInvite(
            callId: String,
            toId: Long,
            callType: Int
        ): WsMessage {
            return WsMessage(
                type = TYPE_CALL_INVITE,
                chatType = CALL_TYPE_PRIVATE,
                toId = toId,
                content = callId,
                extra = Gson().toJson(mapOf("callType" to callType)),
                timestamp = System.currentTimeMillis()
            )
        }

        /**
         * 创建响铃消息
         */
        fun createCallRinging(callId: String, toId: Long): WsMessage {
            return WsMessage(
                type = TYPE_CALL_RINGING,
                toId = toId,
                content = callId,
                timestamp = System.currentTimeMillis()
            )
        }

        /**
         * 创建接听消息
         */
        fun createCallAccept(callId: String, toId: Long): WsMessage {
            return WsMessage(
                type = TYPE_CALL_ACCEPT,
                toId = toId,
                content = callId,
                timestamp = System.currentTimeMillis()
            )
        }

        /**
         * 创建拒绝消息
         */
        fun createCallReject(callId: String, toId: Long): WsMessage {
            return WsMessage(
                type = TYPE_CALL_REJECT,
                toId = toId,
                content = callId,
                timestamp = System.currentTimeMillis()
            )
        }

        /**
         * 创建取消呼叫消息
         */
        fun createCallCancel(callId: String, toId: Long): WsMessage {
            return WsMessage(
                type = TYPE_CALL_CANCEL,
                toId = toId,
                content = callId,
                timestamp = System.currentTimeMillis()
            )
        }

        /**
         * 创建挂断消息
         */
        fun createCallHangup(callId: String, toId: Long): WsMessage {
            return WsMessage(
                type = TYPE_CALL_HANGUP,
                toId = toId,
                content = callId,
                timestamp = System.currentTimeMillis()
            )
        }

        /**
         * 创建SDP Offer
         */
        fun createSdpOffer(
            callId: String,
            toId: Long,
            sdp: String
        ): WsMessage {
            return WsMessage(
                type = TYPE_CALL_SDP_OFFER,
                msgId = callId.toLongOrNull(),
                toId = toId,
                content = sdp,
                timestamp = System.currentTimeMillis()
            )
        }

        /**
         * 创建SDP Answer
         */
        fun createSdpAnswer(
            callId: String,
            toId: Long,
            sdp: String
        ): WsMessage {
            return WsMessage(
                type = TYPE_CALL_SDP_ANSWER,
                msgId = callId.toLongOrNull(),
                toId = toId,
                content = sdp,
                timestamp = System.currentTimeMillis()
            )
        }

        /**
         * 创建ICE Candidate
         */
        fun createIceCandidate(
            callId: String,
            toId: Long,
            candidate: String,
            sdpMid: String?,
            sdpMLineIndex: Int
        ): WsMessage {
            return WsMessage(
                type = TYPE_CALL_ICE_CANDIDATE,
                msgId = callId.toLongOrNull(),
                toId = toId,
                content = candidate,
                extra = Gson().toJson(mapOf(
                    "sdpMid" to sdpMid,
                    "sdpMLineIndex" to sdpMLineIndex
                )),
                timestamp = System.currentTimeMillis()
            )
        }
    }
}

/**
 * WebSocket连接状态
 */
enum class WsConnectState {
    DISCONNECTED,   // 断开
    CONNECTING,     // 连接中
    CONNECTED,      // 已连接
    RECONNECTING    // 重连中
}

/**
 * WebSocket配置
 */
data class WsConfig(
    val serverUrl: String = if (BuildConfig.DEBUG) {
        "ws://10.0.2.2:9000/ws"
    } else {
        "wss://your-server.com/ws"
    },
    val heartbeatInterval: Long = 30_000L,      // 心跳间隔 30秒
    val heartbeatTimeout: Long = 90_000L,       // 心跳超时 90秒
    val reconnectInterval: Long = 5_000L,       // 重连间隔 5秒
    val maxReconnectCount: Int = 5              // 最大重连次数
)