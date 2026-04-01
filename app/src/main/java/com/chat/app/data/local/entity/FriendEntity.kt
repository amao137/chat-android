package com.chat.app.data.local.entity

import androidx.room.Entity
import androidx.room.PrimaryKey

/**
 * 好友实体
 */
@Entity(tableName = "t_friend")
data class FriendEntity(
    @PrimaryKey
    val id: Long,
    val userId: Long,             // 当前用户ID
    val friendId: Long,           // 好友ID
    val nickname: String?,        // 好友备注名
    val remark: String?,          // 备注信息
    val groupId: Long?,           // 分组ID
    val groupName: String?,       // 分组名称
    val isStar: Boolean = false,  // 是否星标好友
    val isBlacklist: Boolean = false, // 是否黑名单
    val createTime: Long,
    // 冗余字段
    val friendName: String?,      // 好友昵称
    val friendAvatar: String?,    // 好友头像
    val friendStatus: Int = 0,    // 好友在线状态
    val updateTime: Long = System.currentTimeMillis()
) {
    fun getDisplayName(): String = nickname?.takeIf { it.isNotBlank() } 
        ?: friendName 
        ?: "用户"
}

/**
 * 好友申请实体
 */
@Entity(tableName = "t_friend_request")
data class FriendRequestEntity(
    @PrimaryKey
    val id: Long,
    val fromId: Long,
    val toId: Long,
    val message: String?,
    val status: Int,
    val createTime: Long,
    val handleTime: Long?,
    // 冗余字段
    val fromName: String?,
    val fromAvatar: String?,
    val updateTime: Long = System.currentTimeMillis()
) {
    companion object {
        const val STATUS_PENDING = 0
        const val STATUS_ACCEPTED = 1
        const val STATUS_REJECTED = 2
    }
    
    fun isPending(): Boolean = status == STATUS_PENDING
}

/**
 * 好友分组实体
 */
@Entity(tableName = "t_friend_group")
data class FriendGroupEntity(
    @PrimaryKey
    val id: Long,
    val userId: Long,
    val name: String,
    val sort: Int = 0,
    val createTime: Long = System.currentTimeMillis()
)
