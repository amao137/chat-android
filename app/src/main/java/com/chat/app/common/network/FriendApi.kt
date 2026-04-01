package com.chat.app.common.network

import com.chat.app.data.model.Friend
import com.chat.app.data.model.FriendGroup
import com.chat.app.data.model.FriendRequest
import com.chat.app.data.model.UserInfo
import kotlinx.serialization.Serializable
import retrofit2.http.*

/**
 * 好友相关API接口
 */
interface FriendApi {

    // ========== 好友列表 ==========

    /**
     * 获取好友列表
     */
    @GET("friend/list")
    suspend fun getFriendList(): ApiResponse<List<Friend>>

    /**
     * 获取好友详情
     */
    @GET("friend/info/{friendId}")
    suspend fun getFriendInfo(
        @Path("friendId") friendId: Long
    ): ApiResponse<Friend>

    // ========== 好友申请 ==========

    /**
     * 搜索用户
     */
    @GET("friend/search")
    suspend fun searchUser(
        @Query("keyword") keyword: String
    ): ApiResponse<List<UserInfo>>

    /**
     * 发送好友申请
     */
    @POST("friend/request")
    suspend fun sendFriendRequest(
        @Body request: SendFriendRequest
    ): ApiResponse<Unit>

    /**
     * 获取好友申请列表
     */
    @GET("friend/request/list")
    suspend fun getFriendRequests(): ApiResponse<List<FriendRequest>>

    /**
     * 处理好友申请
     */
    @POST("friend/request/handle")
    suspend fun handleFriendRequest(
        @Body request: HandleFriendRequest
    ): ApiResponse<Unit>

    // ========== 好友管理 ==========

    /**
     * 删除好友
     */
    @DELETE("friend/{friendId}")
    suspend fun deleteFriend(
        @Path("friendId") friendId: Long
    ): ApiResponse<Unit>

    /**
     * 设置好友备注
     */
    @PUT("friend/remark")
    suspend fun setFriendRemark(
        @Body request: SetFriendRemarkRequest
    ): ApiResponse<Unit>

    /**
     * 移动好友到分组
     */
    @PUT("friend/group")
    suspend fun moveFriendToGroup(
        @Body request: MoveFriendGroupRequest
    ): ApiResponse<Unit>

    /**
     * 设置星标好友
     */
    @PUT("friend/star")
    suspend fun setFriendStar(
        @Body request: SetFriendStarRequest
    ): ApiResponse<Unit>

    /**
     * 加入/移出黑名单
     */
    @PUT("friend/blacklist")
    suspend fun setFriendBlacklist(
        @Body request: SetFriendBlacklistRequest
    ): ApiResponse<Unit>

    // ========== 好友分组 ==========

    /**
     * 获取好友分组列表
     */
    @GET("friend/group/list")
    suspend fun getFriendGroups(): ApiResponse<List<FriendGroup>>

    /**
     * 创建好友分组
     */
    @POST("friend/group")
    suspend fun createFriendGroup(
        @Body request: CreateFriendGroupRequest
    ): ApiResponse<FriendGroup>

    /**
     * 修改好友分组
     */
    @PUT("friend/group")
    suspend fun updateFriendGroup(
        @Body request: UpdateFriendGroupRequest
    ): ApiResponse<Unit>

    /**
     * 删除好友分组
     */
    @DELETE("friend/group/{groupId}")
    suspend fun deleteFriendGroup(
        @Path("groupId") groupId: Long
    ): ApiResponse<Unit>
}

// ========== 请求体定义 ==========

@Serializable
data class SendFriendRequest(
    val toId: Long,
    val message: String? = null,
    val groupId: Long? = null
)

@Serializable
data class HandleFriendRequest(
    val requestId: Long,
    val accept: Boolean
)

@Serializable
data class SetFriendRemarkRequest(
    val friendId: Long,
    val nickname: String?
)

@Serializable
data class MoveFriendGroupRequest(
    val friendId: Long,
    val groupId: Long
)

@Serializable
data class SetFriendStarRequest(
    val friendId: Long,
    val isStar: Boolean
)

@Serializable
data class SetFriendBlacklistRequest(
    val friendId: Long,
    val isBlacklist: Boolean
)

@Serializable
data class CreateFriendGroupRequest(
    val name: String
)

@Serializable
data class UpdateFriendGroupRequest(
    val groupId: Long,
    val name: String
)
