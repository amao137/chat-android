package com.chat.app.common.network

import com.chat.app.data.model.Group
import com.chat.app.data.model.GroupMember
import com.chat.app.data.model.GroupRequest
import kotlinx.serialization.Serializable
import retrofit2.http.*

/**
 * 群组相关API接口
 */
interface GroupApi {

    // ========== 群组列表 ==========

    /**
     * 获取群组列表
     */
    @GET("group/list")
    suspend fun getGroupList(): ApiResponse<List<Group>>

    /**
     * 获取群组详情
     */
    @GET("group/info/{groupId}")
    suspend fun getGroupInfo(
        @Path("groupId") groupId: Long
    ): ApiResponse<Group>

    // ========== 群组管理 ==========

    /**
     * 创建群组
     */
    @POST("group/create")
    suspend fun createGroup(
        @Body request: CreateGroupRequest
    ): ApiResponse<Group>

    /**
     * 解散群组
     */
    @DELETE("group/{groupId}")
    suspend fun dismissGroup(
        @Path("groupId") groupId: Long
    ): ApiResponse<Unit>

    /**
     * 退出群组
     */
    @POST("group/quit/{groupId}")
    suspend fun quitGroup(
        @Path("groupId") groupId: Long
    ): ApiResponse<Unit>

    /**
     * 修改群信息
     */
    @PUT("group/info")
    suspend fun updateGroupInfo(
        @Body request: UpdateGroupInfoRequest
    ): ApiResponse<Unit>

    /**
     * 转让群主
     */
    @POST("group/transfer")
    suspend fun transferGroup(
        @Body request: TransferGroupRequest
    ): ApiResponse<Unit>

    // ========== 群成员 ==========

    /**
     * 获取群成员列表
     */
    @GET("group/member/list/{groupId}")
    suspend fun getGroupMembers(
        @Path("groupId") groupId: Long
    ): ApiResponse<List<GroupMember>>

    /**
     * 邀请成员
     */
    @POST("group/member/invite")
    suspend fun inviteMembers(
        @Body request: InviteMembersRequest
    ): ApiResponse<Unit>

    /**
     * 移除成员
     */
    @POST("group/member/remove")
    suspend fun removeMembers(
        @Body request: RemoveMembersRequest
    ): ApiResponse<Unit>

    /**
     * 设置群内昵称
     */
    @PUT("group/member/nickname")
    suspend fun setGroupNickname(
        @Body request: SetGroupNicknameRequest
    ): ApiResponse<Unit>

    /**
     * 设置管理员
     */
    @POST("group/member/admin")
    suspend fun setGroupAdmin(
        @Body request: SetGroupAdminRequest
    ): ApiResponse<Unit>

    /**
     * 禁言成员
     */
    @POST("group/member/mute")
    suspend fun muteMember(
        @Body request: MuteMemberRequest
    ): ApiResponse<Unit>

    // ========== 加群申请 ==========

    /**
     * 申请加群
     */
    @POST("group/request/join")
    suspend fun joinGroupRequest(
        @Body request: JoinGroupRequest
    ): ApiResponse<Unit>

    /**
     * 获取群申请列表
     */
    @GET("group/request/list/{groupId}")
    suspend fun getGroupRequests(
        @Path("groupId") groupId: Long
    ): ApiResponse<List<GroupRequest>>

    /**
     * 处理加群申请
     */
    @POST("group/request/handle")
    suspend fun handleGroupRequest(
        @Body request: HandleGroupRequest
    ): ApiResponse<Unit>

    // ========== 群设置 ==========

    /**
     * 设置群公告
     */
    @PUT("group/notice")
    suspend fun setGroupNotice(
        @Body request: SetGroupNoticeRequest
    ): ApiResponse<Unit>

    /**
     * 全员禁言
     */
    @POST("group/mute-all")
    suspend fun setMuteAll(
        @Body request: SetMuteAllRequest
    ): ApiResponse<Unit>
}

// ========== 请求体定义 ==========

@Serializable
data class CreateGroupRequest(
    val name: String,
    val memberIds: List<Long>? = null
)

@Serializable
data class UpdateGroupInfoRequest(
    val groupId: Long,
    val name: String? = null,
    val avatar: String? = null,
    val joinType: Int? = null
)

@Serializable
data class TransferGroupRequest(
    val groupId: Long,
    val newOwnerId: Long
)

@Serializable
data class InviteMembersRequest(
    val groupId: Long,
    val userIds: List<Long>
)

@Serializable
data class RemoveMembersRequest(
    val groupId: Long,
    val userIds: List<Long>
)

@Serializable
data class SetGroupNicknameRequest(
    val groupId: Long,
    val nickname: String
)

@Serializable
data class SetGroupAdminRequest(
    val groupId: Long,
    val userId: Long,
    val isAdmin: Boolean
)

@Serializable
data class MuteMemberRequest(
    val groupId: Long,
    val userId: Long,
    val isMuted: Boolean,
    val duration: Long? = null  // 禁言时长(秒)，null表示永久
)

@Serializable
data class JoinGroupRequest(
    val groupId: Long,
    val message: String? = null
)

@Serializable
data class HandleGroupRequest(
    val requestId: Long,
    val accept: Boolean
)

@Serializable
data class SetGroupNoticeRequest(
    val groupId: Long,
    val notice: String
)

@Serializable
data class SetMuteAllRequest(
    val groupId: Long,
    val muteAll: Boolean
)
