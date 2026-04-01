package com.chat.app.ui.auth

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.viewModelScope
import com.chat.app.common.network.NetworkClient
import com.chat.app.common.network.NetworkResult
import com.chat.app.common.network.UserApi
import com.chat.app.common.network.safeApiCall
import com.chat.app.common.utils.SPUtils
import com.chat.app.data.model.UserInfo
import com.google.gson.Gson
import kotlinx.coroutines.launch

/**
 * 登录状态
 */
sealed class LoginState {
    object Loading : LoginState()
    data class Success(val user: UserInfo) : LoginState()
    data class Error(val message: String) : LoginState()
}

/**
 * 登录ViewModel
 */
class LoginViewModel(application: Application) : AndroidViewModel(application) {

    private val userApi: UserApi by lazy {
        NetworkClient.createService(UserApi::class.java)
    }

    private val _loginState = MutableLiveData<LoginState>()
    val loginState: LiveData<LoginState> = _loginState

    /**
     * 登录
     */
    fun login(username: String, password: String) {
        viewModelScope.launch {
            _loginState.value = LoginState.Loading

            val result = safeApiCall {
                userApi.login(
                    com.chat.app.common.network.LoginRequest(username, password)
                )
            }

            when (result) {
                is NetworkResult.Success -> {
                    val data = result.data
                    // 保存Token
                    SPUtils.put(SPUtils.Keys.TOKEN, data.token)
                    // 保存用户信息
                    SPUtils.put(SPUtils.Keys.USER_ID, data.user.id)
                    SPUtils.put(SPUtils.Keys.USER_INFO, Gson().toJson(data.user))
                    SPUtils.put(SPUtils.Keys.IS_LOGIN, true)
                    
                    _loginState.value = LoginState.Success(data.user)
                }
                is NetworkResult.Error -> {
                    _loginState.value = LoginState.Error(result.message)
                }
                is NetworkResult.Exception -> {
                    _loginState.value = LoginState.Error(result.throwable.message ?: "网络错误")
                }
            }
        }
    }

    /**
     * 检查是否已登录
     */
    fun isLoggedIn(): Boolean {
        return SPUtils.getBoolean(SPUtils.Keys.IS_LOGIN, false)
    }
}
