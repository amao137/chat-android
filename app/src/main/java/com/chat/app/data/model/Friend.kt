package com.chat.app.data.model

import kotlinx.serialization.Serializable

/**
 * 好友数据模型
 */
@Serializable
data class Friend(
    val id: Long,
    val userId: Long,
    val friendId: Long,
    val nickname: String?,         // 好友备注名
    val remark: String?,           // 备注信息
    val groupId: Long?,            // 分组ID
    val groupName: String?,        // 分组名称
    val isStar: Boolean = false,   // 是否星标好友
    val isBlacklist: Boolean = false, // 是否黑名单
    val createTime: Long,
    // 关联信息
    val friendInfo: UserInfo? = null
) {
    fun getDisplayName(): String = nickname?.takeIf { it.isNotBlank() } 
        ?: friendInfo?.getDisplayName() 
        ?: "用户"
}

/**
 * 好友申请
 */
@Serializable
data class FriendRequest(
    val id: Long,
    val fromId: Long,
    val toId: Long,
    val message: String?,          // 申请附言
    val status: Int,               // 0待处理 1已同意 2已拒绝
    val createTime: Long,
    val handleTime: Long?,         // 处理时间
    // 关联信息
    val fromInfo: UserInfo? = null
) {
    companion object {
        const val STATUS_PENDING = 0
        const val STATUS_ACCEPTED = 1
        const val STATUS_REJECTED = 2
    }
    
    fun isPending(): Boolean = status == STATUS_PENDING
    fun isAccepted(): Boolean = status == STATUS_ACCEPTED
    fun isRejected(): Boolean = status == STATUS_REJECTED
}

/**
 * 好友分组
 */
@Serializable
data class FriendGroup(
    val id: Long,
    val userId: Long,
    val name: String,
    val sort: Int = 0,
    val count: Int = 0            // 分组内好友数量
)
