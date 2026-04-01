package com.chat.app.common.network

/**
 * 网络请求结果封装
 */
sealed class NetworkResult<out T> {
    data class Success<T>(val data: T) : NetworkResult<T>()
    data class Error(val code: Int, val message: String) : NetworkResult<Nothing>()
    data class Exception(val throwable: Throwable) : NetworkResult<Nothing>()

    val isSuccess: Boolean
        get() = this is Success

    val isFailure: Boolean
        get() = this is Error || this is Exception

    fun getOrNull(): T? = when (this) {
        is Success -> data
        else -> null
    }

    fun getErrorMessage(): String = when (this) {
        is Error -> message
        is Exception -> throwable.message ?: "未知错误"
        else -> ""
    }

    inline fun <R> map(transform: (T) -> R): NetworkResult<R> = when (this) {
        is Success -> Success(transform(data))
        is Error -> Error(code, message)
        is Exception -> Exception(throwable)
    }

    inline fun onSuccess(action: (T) -> Unit): NetworkResult<T> {
        if (this is Success) action(data)
        return this
    }

    inline fun onError(action: (Int, String) -> Unit): NetworkResult<T> {
        if (this is Error) action(code, message)
        return this
    }

    inline fun onException(action: (Throwable) -> Unit): NetworkResult<T> {
        if (this is Exception) action(throwable)
        return this
    }
}
