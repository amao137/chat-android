package com.chat.app.common.network

import com.chat.app.data.model.UserInfo
import kotlinx.serialization.Serializable
import retrofit2.http.*

/**
 * 用户相关API接口
 */
interface UserApi {

    @POST("user/register")
    suspend fun register(
        @Body request: RegisterRequest
    ): ApiResponse<UserInfo>

    @POST("user/login")
    suspend fun login(
        @Body request: LoginRequest
    ): ApiResponse<LoginResponse>

    @POST("user/logout")
    suspend fun logout(): ApiResponse<Unit>

    @GET("user/info")
    suspend fun getUserInfo(): ApiResponse<UserInfo>

    @GET("user/check/{username}")
    suspend fun checkUsername(
        @Path("username") username: String
    ): ApiResponse<Boolean>
}

/**
 * 登录请求
 */
@Serializable
data class LoginRequest(
    val username: String,
    val password: String
)

/**
 * 注册请求
 */
@Serializable
data class RegisterRequest(
    val username: String,
    val password: String,
    val nickname: String
)

/**
 * 登录响应
 */
@Serializable
data class LoginResponse(
    val token: String,
    val user: UserInfo
)