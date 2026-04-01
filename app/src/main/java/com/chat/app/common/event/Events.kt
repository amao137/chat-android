package com.chat.app.common.event

/**
 * 消息事件
 */
sealed class MessageEvent {
    // 新消息
    data class NewMessage(val message: Any) : MessageEvent()

    // 消息已读
    data class MessageRead(val conversationId: Long, val msgId: Long) : MessageEvent()

    // 消息撤回
    data class MessageRecalled(val msgId: Long) : MessageEvent()
}

/**
 * 用户事件
 */
sealed class UserEvent {
    // 登录成功
    data class LoginSuccess(val userId: Long) : UserEvent()

    // 登出
    object Logout : UserEvent()

    // 用户信息更新
    data class UserInfoUpdated(val userInfo: Any) : UserEvent()
}

/**
 * 会话事件
 */
sealed class ConversationEvent {
    // 会话更新
    data class Updated(val conversationId: Long) : ConversationEvent()

    // 未读数变化
    data class UnreadCountChanged(val conversationId: Long, val count: Int) : ConversationEvent()
}

/**
 * 好友事件
 */
sealed class FriendEvent {
    // 好友申请
    data class RequestReceived(val fromUserId: Long) : FriendEvent()

    // 好友添加成功
    data class Added(val friendId: Long) : FriendEvent()

    // 好友删除
    data class Removed(val friendId: Long) : FriendEvent()
}

/**
 * 群组事件
 */
sealed class GroupEvent {
    // 加入群组
    data class Joined(val groupId: Long) : GroupEvent()

    // 退出群组
    data class Left(val groupId: Long) : GroupEvent()

    // 被踢出群组
    data class Kicked(val groupId: Long) : GroupEvent()

    // 群信息更新
    data class Updated(val groupId: Long) : GroupEvent()
}
