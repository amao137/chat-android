package com.chat.app.data.model

import kotlinx.serialization.Serializable

/**
 * 群组数据模型
 */
@Serializable
data class Group(
    val id: Long,
    val groupId: Long,            // 服务器群组ID
    val name: String,
    val avatar: String?,
    val ownerId: Long,            // 群主ID
    val notice: String?,          // 群公告
    val memberCount: Int,         // 成员数量
    val maxMembers: Int,          // 最大成员数
    val status: Int = 0,          // 0正常 1解散
    val joinType: Int = 0,        // 加群方式 0自由 1需审批 2禁止加群
    val muteAll: Boolean = false, // 全员禁言
    val createTime: Long,
    // 关联信息
    val ownerInfo: UserInfo? = null
) {
    companion object {
        const val STATUS_NORMAL = 0
        const val STATUS_DISBANDED = 1
        
        const val JOIN_TYPE_FREE = 0
        const val JOIN_TYPE_APPROVAL = 1
        const val JOIN_TYPE_FORBIDDEN = 2
    }
    
    fun isNormal(): Boolean = status == STATUS_NORMAL
    fun isDisbanded(): Boolean = status == STATUS_DISBANDED
}

/**
 * 群成员
 */
@Serializable
data class GroupMember(
    val id: Long,
    val groupId: Long,
    val userId: Long,
    val nickname: String?,        // 群内昵称
    val role: Int,                // 0普通成员 1管理员 2群主
    val joinTime: Long,
    val lastSpeakTime: Long?,     // 最后发言时间
    val isMuted: Boolean = false, // 是否禁言
    // 关联信息
    val userInfo: UserInfo? = null
) {
    companion object {
        const val ROLE_MEMBER = 0
        const val ROLE_ADMIN = 1
        const val ROLE_OWNER = 2
    }
    
    fun isOwner(): Boolean = role == ROLE_OWNER
    fun isAdmin(): Boolean = role == ROLE_ADMIN
    fun isMember(): Boolean = role == ROLE_MEMBER
    
    fun getDisplayName(): String = nickname?.takeIf { it.isNotBlank() } 
        ?: userInfo?.getDisplayName() 
        ?: "用户"
}

/**
 * 群申请
 */
@Serializable
data class GroupRequest(
    val id: Long,
    val groupId: Long,
    val fromId: Long,
    val toId: Long?,              // 邀请人ID（邀请入群时）
    val message: String?,
    val status: Int,              // 0待处理 1已同意 2已拒绝
    val createTime: Long,
    val handleTime: Long?,
    // 关联信息
    val groupInfo: Group? = null,
    val fromInfo: UserInfo? = null
) {
    companion object {
        const val STATUS_PENDING = 0
        const val STATUS_ACCEPTED = 1
        const val STATUS_REJECTED = 2
    }
    
    fun isPending(): Boolean = status == STATUS_PENDING
}
