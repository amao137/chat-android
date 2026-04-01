package com.chat.app.data.repository

import com.chat.app.common.network.NetworkResult
import com.chat.app.common.network.LoginRequest
import com.chat.app.common.network.RegisterRequest
import com.chat.app.common.network.LoginResponse
import com.chat.app.data.local.entity.UserEntity
import com.chat.app.data.model.UserInfo
import kotlinx.coroutines.flow.Flow

/**
 * 用户仓库接口
 */
interface UserRepository {
    
    // ========== 网络请求 ==========
    
    suspend fun login(request: LoginRequest): NetworkResult<LoginResponse>
    
    suspend fun register(request: RegisterRequest): NetworkResult<UserInfo>
    
    suspend fun logout(): NetworkResult<Unit>
    
    suspend fun getUserInfo(): NetworkResult<UserInfo>
    
    suspend fun checkUsername(username: String): NetworkResult<Boolean>
    
    // ========== 本地缓存 ==========
    
    suspend fun saveUser(user: UserEntity)
    
    suspend fun getUser(userId: Long): UserEntity?
    
    suspend fun getUsers(userIds: List<Long>): List<UserEntity>
    
    fun observeUser(userId: Long): Flow<UserEntity?>
    
    suspend fun deleteUser(userId: Long)
    
    suspend fun clearAllUsers()
}
