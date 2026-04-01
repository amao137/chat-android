package com.chat.app.data.local.entity

import androidx.room.Entity
import androidx.room.PrimaryKey

/**
 * 群组实体
 */
@Entity(tableName = "t_group")
data class GroupEntity(
    @PrimaryKey
    val id: Long,
    val groupId: Long,            // 服务器群组ID
    val name: String,
    val avatar: String?,
    val ownerId: Long,
    val notice: String?,
    val memberCount: Int,
    val maxMembers: Int,
    val status: Int = 0,
    val joinType: Int = 0,
    val muteAll: Boolean = false,
    val createTime: Long,
    // 冗余字段
    val ownerName: String?,
    val ownerAvatar: String?,
    val updateTime: Long = System.currentTimeMillis()
) {
    companion object {
        const val STATUS_NORMAL = 0
        const val STATUS_DISBANDED = 1
    }
    
    fun isNormal(): Boolean = status == STATUS_NORMAL
}

/**
 * 群成员实体
 */
@Entity(tableName = "t_group_member")
data class GroupMemberEntity(
    @PrimaryKey
    val id: Long,
    val groupId: Long,
    val userId: Long,
    val nickname: String?,
    val role: Int,
    val joinTime: Long,
    val lastSpeakTime: Long?,
    val isMuted: Boolean = false,
    // 冗余字段
    val userName: String?,
    val userAvatar: String?,
    val userStatus: Int = 0,
    val updateTime: Long = System.currentTimeMillis()
) {
    companion object {
        const val ROLE_MEMBER = 0
        const val ROLE_ADMIN = 1
        const val ROLE_OWNER = 2
    }
    
    fun isOwner(): Boolean = role == ROLE_OWNER
    fun isAdmin(): Boolean = role == ROLE_ADMIN
    
    fun getDisplayName(): String = nickname?.takeIf { it.isNotBlank() } 
        ?: userName 
        ?: "用户"
}

/**
 * 群申请实体
 */
@Entity(tableName = "t_group_request")
data class GroupRequestEntity(
    @PrimaryKey
    val id: Long,
    val groupId: Long,
    val fromId: Long,
    val toId: Long?,
    val message: String?,
    val status: Int,
    val createTime: Long,
    val handleTime: Long?,
    // 冗余字段
    val groupName: String?,
    val groupAvatar: String?,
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
