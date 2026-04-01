package com.chat.app.common.event

import com.chat.app.common.push.WsMessage

/**
 * WebSocket事件
 */
sealed class WsEvent {
    // 连接成功
    object Connected : WsEvent()

    // 连接断开
    object Disconnected : WsEvent()

    // 重连中
    data class Reconnecting(val count: Int) : WsEvent()

    // 重连失败
    object ReconnectFailed : WsEvent()

    // 登录成功
    object LoginSuccess : WsEvent()

    // 收到消息
    data class MessageReceived(val message: WsMessage) : WsEvent()

    // 消息ACK
    data class MessageAck(val msgId: Long?) : WsEvent()

    // 离线消息通知
    data class OfflineMessage(val content: String?) : WsEvent()

    // 系统消息
    data class SystemMessage(val content: String) : WsEvent()

    // 通话信令
    data class CallSignaling(val message: WsMessage) : WsEvent()
}
