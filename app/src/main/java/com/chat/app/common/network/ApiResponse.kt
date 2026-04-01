package com.chat.app.common.network

import kotlinx.serialization.Serializable

/**
 * 统一API响应体
 */
@Serializable
data class ApiResponse<T>(
    val code: Int,
    val message: String,
    val data: T? = null
) {
    companion object {
        const val SUCCESS = 200
        const val ERROR_TOKEN_EXPIRED = 401
        const val ERROR_FORBIDDEN = 403
        const val ERROR_NOT_FOUND = 404
        const val ERROR_SERVER = 500
    }

    fun isSuccess(): Boolean = code == SUCCESS

    fun isTokenExpired(): Boolean = code == ERROR_TOKEN_EXPIRED
}