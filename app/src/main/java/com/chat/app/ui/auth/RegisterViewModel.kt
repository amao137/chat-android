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
import kotlinx.coroutines.launch

/**
 * 注册状态
 */
sealed class RegisterState {
    object Loading : RegisterState()
    data class Success(val userId: Long) : RegisterState()
    data class Error(val message: String) : RegisterState()
}

/**
 * 注册ViewModel
 */
class RegisterViewModel(application: Application) : AndroidViewModel(application) {

    private val userApi: UserApi by lazy {
        NetworkClient.createService(UserApi::class.java)
    }

    private val _registerState = MutableLiveData<RegisterState>()
    val registerState: LiveData<RegisterState> = _registerState

    /**
     * 注册
     */
    fun register(username: String, password: String, nickname: String) {
        viewModelScope.launch {
            _registerState.value = RegisterState.Loading

            val result = safeApiCall {
                userApi.register(
                    com.chat.app.common.network.RegisterRequest(username, password, nickname)
                )
            }

            when (result) {
                is NetworkResult.Success -> {
                    _registerState.value = RegisterState.Success(result.data.id)
                }
                is NetworkResult.Error -> {
                    _registerState.value = RegisterState.Error(result.message)
                }
                is NetworkResult.Exception -> {
                    _registerState.value = RegisterState.Error(result.throwable.message ?: "网络错误")
                }
            }
        }
    }

    /**
     * 检查用户名是否存在
     */
    suspend fun checkUsername(username: String): Boolean {
        return try {
            val result = safeApiCall { userApi.checkUsername(username) }
            result.getOrNull() == true
        } catch (e: Exception) {
            false
        }
    }
}
