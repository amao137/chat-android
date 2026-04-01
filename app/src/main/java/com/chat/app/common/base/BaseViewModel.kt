package com.chat.app.common.base

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch
import com.chat.app.common.utils.retry

/**
 * ViewModel基类 - 提供协程和Flow支持
 */
abstract class BaseViewModel(application: Application) : AndroidViewModel(application) {

    // 加载状态
    private val _loading = MutableLiveData<Boolean>()
    val loading: LiveData<Boolean> = _loading

    // 错误信息
    private val _error = MutableLiveData<String>()
    val error: LiveData<String> = _error

    // Toast消息
    private val _toast = MutableLiveData<String>()
    val toast: LiveData<String> = _toast

    // 协程Job集合，用于统一取消
    private val jobs = mutableListOf<Job>()

    /**
     * 显示加载
     */
    protected fun showLoading() {
        _loading.value = true
    }

    /**
     * 隐藏加载
     */
    protected fun hideLoading() {
        _loading.value = false
    }

    /**
     * 发送错误信息
     */
    protected fun showError(message: String) {
        _error.value = message
    }

    /**
     * 发送Toast消息
     */
    protected fun showToast(message: String) {
        _toast.value = message
    }

    // ========== 协程启动方法 ==========

    /**
     * 启动协程（自动管理生命周期）
     */
    protected fun launch(
        block: suspend CoroutineScope.() -> Unit,
        onError: ((Throwable) -> Unit)? = null
    ): Job {
        val job = viewModelScope.launch(Dispatchers.IO) {
            try {
                block()
            } catch (e: Exception) {
                if (onError != null) {
                    onError(e)
                } else {
                    _error.postValue(e.message ?: "未知错误")
                }
            }
        }
        jobs.add(job)
        job.invokeOnCompletion {
            jobs.remove(job)
        }
        return job
    }

    /**
     * 启动协程并显示加载状态
     */
    protected fun launchWithLoading(
        block: suspend CoroutineScope.() -> Unit,
        onError: ((Throwable) -> Unit)? = null
    ): Job {
        _loading.value = true
        return launch({
            try {
                block()
            } finally {
                _loading.postValue(false)
            }
        }, onError)
    }

    /**
     * 带重试的协程启动
     */
    protected fun launchWithRetry(
        times: Int = 3,
        block: suspend CoroutineScope.() -> Unit,
        onError: ((Throwable) -> Unit)? = null
    ): Job = launch({
        retry(times) { block() }
    }, onError)

    // ========== Flow 收集方法 ==========

    /**
     * 收集 Flow 到 LiveData
     */
    protected fun <T> Flow<T>.collectTo(
        liveData: MutableLiveData<T>,
        onError: ((Throwable) -> Unit)? = null
    ): Job = viewModelScope.launch {
        catch { e ->
            onError?.invoke(e) ?: _error.postValue(e.message ?: "未知错误")
        }.collect { value ->
            liveData.postValue(value)
        }
    }

    /**
     * 收集 Flow（自动管理生命周期）
     */
    protected fun <T> Flow<T>.collectIn(
        collector: (T) -> Unit,
        onError: ((Throwable) -> Unit)? = null
    ): Job = viewModelScope.launch {
        catch { e ->
            onError?.invoke(e) ?: _error.postValue(e.message ?: "未知错误")
        }.collect { collector(it) }
    }

    /**
     * 收集 Flow 并显示加载状态
     */
    protected fun <T> Flow<T>.collectWithLoading(
        collector: (T) -> Unit,
        onError: ((Throwable) -> Unit)? = null
    ): Job {
        _loading.value = true
        return viewModelScope.launch {
            onCompletion { _loading.postValue(false) }
                .catch { e ->
                    onError?.invoke(e) ?: _error.postValue(e.message ?: "未知错误")
                }
                .collect { collector(it) }
        }
    }

    /**
     * 收集 StateFlow（用于 UI 状态）
     */
    protected fun <T> StateFlow<T>.collectAsState(
        collector: (T) -> Unit
    ): Job = viewModelScope.launch {
        collect { collector(it) }
    }

    /**
     * 收集 SharedFlow（用于一次性事件）
     */
    protected fun <T> SharedFlow<T>.collectEvent(
        collector: (T) -> Unit
    ): Job = viewModelScope.launch {
        collect { collector(it) }
    }

    // ========== Flow 创建辅助方法 ==========

    /**
     * 创建带状态的 Flow 结果
     */
    protected fun <T> flowWithState(
        block: suspend () -> T
    ): Flow<FlowState<T>> = flow {
        emit(FlowState.Loading)
        try {
            emit(FlowState.Success(block()))
        } catch (e: Exception) {
            emit(FlowState.Error(e.message ?: "未知错误"))
        }
    }

    /**
     * 创建带加载状态的 Flow
     */
    protected fun <T> flowWithLoading(
        block: suspend () -> T
    ): Flow<T> = flow {
        _loading.postValue(true)
        try {
            emit(block())
        } finally {
            _loading.postValue(false)
        }
    }

    // ========== 生命周期管理 ==========

    override fun onCleared() {
        super.onCleared()
        // 取消所有协程
        jobs.forEach { it.cancel() }
        jobs.clear()
    }
}

/**
 * Flow 状态密封类
 */
sealed class FlowState<out T> {
    object Loading : FlowState<Nothing>()
    data class Success<T>(val data: T) : FlowState<T>()
    data class Error(val message: String) : FlowState<Nothing>()

    fun isLoading(): Boolean = this is Loading
    fun isSuccess(): Boolean = this is Success
    fun isError(): Boolean = this is Error

    fun getOrNull(): T? = (this as? Success)?.data
    fun getOrThrow(): T = (this as? Success)?.data ?: throw IllegalStateException("Not success state")
}
