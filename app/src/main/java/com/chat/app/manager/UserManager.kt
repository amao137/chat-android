package com.chat.app.manager

import com.chat.app.common.utils.JsonUtils
import com.chat.app.common.utils.SPUtils
import com.chat.app.data.model.UserInfo
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import javax.inject.Inject
import javax.inject.Singleton

/**
 * 用户状态管理器
 * 全局单例，管理用户登录状态和用户信息
 */
@Singleton
class UserManager @Inject constructor() {

    // 登录状态
    private val _isLoggedIn = MutableStateFlow(false)
    val isLoggedIn: StateFlow<Boolean> = _isLoggedIn.asStateFlow()

    // 当前用户信息
    private val _currentUser = MutableStateFlow<UserInfo?>(null)
    val currentUser: StateFlow<UserInfo?> = _currentUser.asStateFlow()

    // Token
    private val _token = MutableStateFlow<String?>(null)
    val token: StateFlow<String?> = _token.asStateFlow()

    init {
        // 初始化时从本地读取状态
        loadFromLocal()
    }

    /**
     * 从本地加载用户状态
     */
    private fun loadFromLocal() {
        val isLoggedIn = SPUtils.getBoolean(SPUtils.Keys.IS_LOGIN, false)
        val token = SPUtils.getString(SPUtils.Keys.TOKEN)
        val userJson = SPUtils.getString(SPUtils.Keys.USER_INFO)

        _isLoggedIn.value = isLoggedIn
        _token.value = token.ifBlank { null }

        if (userJson.isNotBlank()) {
            _currentUser.value = JsonUtils.fromJsonSafely<UserInfo>(userJson)
        }
    }

    /**
     * 获取当前用户ID
     */
    val userId: Long?
        get() = _currentUser.value?.id

    /**
     * 用户登录成功
     */
    fun onLoginSuccess(token: String, user: UserInfo) {
        // 保存到本地
        SPUtils.put(SPUtils.Keys.TOKEN, token)
        SPUtils.put(SPUtils.Keys.USER_ID, user.id)
        SPUtils.put(SPUtils.Keys.USER_INFO, JsonUtils.toJson(user))
        SPUtils.put(SPUtils.Keys.IS_LOGIN, true)

        // 更新状态
        _token.value = token
        _currentUser.value = user
        _isLoggedIn.value = true
    }

    /**
     * 更新用户信息
     */
    fun updateUserInfo(user: UserInfo) {
        SPUtils.put(SPUtils.Keys.USER_INFO, JsonUtils.toJson(user))
        SPUtils.put(SPUtils.Keys.USER_ID, user.id)
        _currentUser.value = user
    }

    /**
     * 退出登录
     */
    fun logout() {
        // 清除本地
        SPUtils.remove(SPUtils.Keys.TOKEN)
        SPUtils.remove(SPUtils.Keys.USER_INFO)
        SPUtils.remove(SPUtils.Keys.USER_ID)
        SPUtils.put(SPUtils.Keys.IS_LOGIN, false)

        // 更新状态
        _token.value = null
        _currentUser.value = null
        _isLoggedIn.value = false
    }

    /**
     * 是否已登录
     */
    fun checkLogin(): Boolean {
        return _isLoggedIn.value && !_token.value.isNullOrBlank()
    }

    /**
     * 获取Token
     */
    fun getToken(): String? = _token.value

    /**
     * 获取用户信息
     */
    fun getUserInfo(): UserInfo? = _currentUser.value
}