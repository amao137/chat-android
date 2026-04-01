package com.chat.app.common.network

import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import retrofit2.Response

/**
 * 网络请求扩展函数
 */
suspend inline fun <reified T> safeApiCall(
    crossinline apiCall: suspend () -> Response<ApiResponse<T>>
): NetworkResult<T> {
    return withContext(Dispatchers.IO) {
        try {
            val response = apiCall()
            if (response.isSuccessful) {
                val body = response.body()
                if (body != null && body.isSuccess()) {
                    NetworkResult.Success(body.data ?: Unit as T)
                } else if (body?.isTokenExpired() == true) {
                    NetworkClient.onTokenExpired()
                    NetworkResult.Error(body.code, body.message)
                } else {
                    NetworkResult.Error(body?.code ?: -1, body?.message ?: "请求失败")
                }
            } else {
                NetworkResult.Error(response.code(), response.message())
            }
        } catch (e: Exception) {
            NetworkResult.Exception(e)
        }
    }
}

/**
 * 简化版API调用
 */
suspend inline fun <T> apiCall(
    crossinline block: suspend () -> T
): NetworkResult<T> {
    return withContext(Dispatchers.IO) {
        try {
            NetworkResult.Success(block())
        } catch (e: Exception) {
            NetworkResult.Exception(e)
        }
    }
}
