package com.chat.app.data.repository

import com.chat.app.common.network.LoginRequest
import com.chat.app.common.network.NetworkResult
import com.chat.app.common.network.RegisterRequest
import com.chat.app.common.network.LoginResponse
import com.chat.app.common.network.UserApi
import com.chat.app.common.network.safeApiCall
import com.chat.app.data.local.dao.UserDao
import com.chat.app.data.local.entity.UserEntity
import com.chat.app.data.model.UserInfo
import kotlinx.coroutines.flow.Flow
import javax.inject.Inject
import javax.inject.Singleton

/**
 * 用户仓库实现
 */
@Singleton
class UserRepositoryImpl @Inject constructor(
    private val userApi: UserApi,
    private val userDao: UserDao
) : UserRepository {

    // ========== 网络请求 ==========

    override suspend fun login(request: LoginRequest): NetworkResult<LoginResponse> {
        return safeApiCall { userApi.login(request) }
    }

    override suspend fun register(request: RegisterRequest): NetworkResult<UserInfo> {
        return safeApiCall { userApi.register(request) }
    }

    override suspend fun logout(): NetworkResult<Unit> {
        return safeApiCall { userApi.logout() }
    }

    override suspend fun getUserInfo(): NetworkResult<UserInfo> {
        return safeApiCall { userApi.getUserInfo() }
    }

    override suspend fun checkUsername(username: String): NetworkResult<Boolean> {
        return safeApiCall { userApi.checkUsername(username) }
    }

    // ========== 本地缓存 ==========

    override suspend fun saveUser(user: UserEntity) {
        userDao.insert(user)
    }

    override suspend fun getUser(userId: Long): UserEntity? {
        return userDao.getById(userId)
    }

    override suspend fun getUsers(userIds: List<Long>): List<UserEntity> {
        return userDao.getByIds(userIds)
    }

    override fun observeUser(userId: Long): Flow<UserEntity?> {
        return userDao.observeById(userId)
    }

    override suspend fun deleteUser(userId: Long) {
        userDao.delete(userId)
    }

    override suspend fun clearAllUsers() {
        userDao.deleteAll()
    }
}
