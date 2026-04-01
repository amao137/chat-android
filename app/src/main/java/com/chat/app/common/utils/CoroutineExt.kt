package com.chat.app.common.utils

import kotlinx.coroutines.*
import kotlinx.coroutines.flow.*
import kotlin.coroutines.cancellation.CancellationException

/**
 * 协程工具扩展类
 */

// ========== 重试机制 ==========

/**
 * 带重试的执行块
 * @param times 重试次数
 * @param initialDelay 初始延迟时间（毫秒）
 * @param maxDelay 最大延迟时间（毫秒）
 * @param factor 延迟增长因子
 * @param predicate 判断是否需要重试的条件
 */
suspend fun <T> retry(
    times: Int = 3,
    initialDelay: Long = 1000,
    maxDelay: Long = 10000,
    factor: Double = 2.0,
    predicate: (Throwable) -> Boolean = { true },
    block: suspend () -> T
): T {
    var currentDelay = initialDelay
    repeat(times - 1) { attempt ->
        try {
            return block()
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            if (!predicate(e)) throw e
            delay(currentDelay)
            currentDelay = (currentDelay * factor).toLong().coerceAtMost(maxDelay)
        }
    }
    return block()
}

/**
 * 带指数退避的重试
 */
suspend fun <T> retryWithExponentialBackoff(
    times: Int = 3,
    initialDelay: Long = 1000,
    maxDelay: Long = 30000,
    factor: Double = 2.0,
    block: suspend () -> T
): T = retry(times, initialDelay, maxDelay, factor, { true }, block)

// ========== 超时控制 ==========

/**
 * 带超时结果包装
 */
suspend fun <T> withTimeoutOrNullResult(
    timeMillis: Long,
    block: suspend () -> T
): TimeoutResult<T> {
    return try {
        withTimeout(timeMillis) {
            TimeoutResult.Success(block())
        }
    } catch (e: TimeoutCancellationException) {
        TimeoutResult.Timeout
    } catch (e: CancellationException) {
        throw e
    } catch (e: Exception) {
        TimeoutResult.Error(e)
    }
}

/**
 * 超时结果密封类
 */
sealed class TimeoutResult<out T> {
    data class Success<T>(val data: T) : TimeoutResult<T>()
    object Timeout : TimeoutResult<Nothing>()
    data class Error(val throwable: Throwable) : TimeoutResult<Nothing>()

    fun isSuccess(): Boolean = this is Success
    fun isTimeout(): Boolean = this is Timeout
    fun isError(): Boolean = this is Error

    fun getOrNull(): T? = (this as? Success)?.data
    fun getOrThrow(): T = when (this) {
        is Success -> data
        is Timeout -> throw TimeoutCancellationException("Operation timed out")
        is Error -> throw throwable
    }
}

// ========== 并行处理 ==========

/**
 * 并行执行多个任务，返回所有结果
 */
suspend fun <T> parallel(
    vararg blocks: suspend () -> T
): List<T> = coroutineScope {
    blocks.map { async { it() } }.awaitAll()
}

/**
 * 并行执行两个任务
 */
suspend fun <T1, T2, R> parallel(
    block1: suspend () -> T1,
    block2: suspend () -> T2,
    transform: (T1, T2) -> R
): R = coroutineScope {
    val deferred1 = async { block1() }
    val deferred2 = async { block2() }
    transform(deferred1.await(), deferred2.await())
}

/**
 * 并行执行，返回第一个成功的结果
 */
suspend fun <T> race(
    vararg blocks: suspend () -> T
): T = coroutineScope {
    blocks.map { async { it() } }.awaitFirst()
}

/**
 * 并行执行，返回第一个完成的结果（无论成功或失败）
 */
suspend fun <T> raceAny(
    varall blocks: suspend () -> T
): Result<T> = coroutineScope {
    blocks.map { async { runCatching { it() } } }.awaitFirst()
}

// ========== Flow 扩展 ==========

/**
 * Flow 重试扩展
 */
fun <T> Flow<T>.retryWithExponentialBackoff(
    times: Int = 3,
    initialDelay: Long = 1000,
    factor: Double = 2.0,
    maxDelay: Long = 30000
): Flow<T> = retryWhen { cause, attempt ->
    if (attempt < times && cause !is CancellationException) {
        val delay = (initialDelay * factor.pow(attempt.toDouble())).toLong().coerceAtMost(maxDelay)
        delay(delay)
        true
    } else {
        false
    }
}

/**
 * Flow 带缓存，避免重复计算
 */
fun <T> Flow<T>.cache(capacity: Int = 1): Flow<T> {
    val cache = mutableListOf<T>()
    return onEach { 
        if (cache.size >= capacity) cache.removeAt(0)
        cache.add(it)
    }.onStart {
        cache.forEach { emit(it) }
    }
}

/**
 * Flow 防抖
 */
fun <T> Flow<T>.debounce(timeoutMillis: Long = 300): Flow<T> = debounce(timeoutMillis)

/**
 * Flow 节流
 */
fun <T> Flow<T>.throttleFirst(windowDuration: Long = 1000): Flow<T> = flow {
    var lastEmitTime = 0L
    collect { value ->
        val currentTime = System.currentTimeMillis()
        if (currentTime - lastEmitTime >= windowDuration) {
            lastEmitTime = currentTime
            emit(value)
        }
    }
}

/**
 * Flow 网络请求 + 本地缓存策略
 */
fun <T> flowFromNetworkAndCache(
    networkCall: suspend () -> T,
    cacheCall: suspend () -> T?,
    saveToCache: suspend (T) -> Unit
): Flow<Result<T>> = flow {
    // 先发射缓存数据
    val cached = runCatching { cacheCall() }.getOrNull()
    if (cached != null) {
        emit(Result.success(cached))
    }
    
    // 网络请求
    val result = runCatching { networkCall() }
    if (result.isSuccess) {
        // 保存到缓存
        runCatching { saveToCache(result.getOrThrow()) }
    }
    emit(result)
}

// ========== 协程作用域扩展 ==========

/**
 * 安全启动协程，自动捕获异常
 */
fun CoroutineScope.launchSafely(
    context: CoroutineContext = Dispatchers.IO,
    onError: (Throwable) -> Unit = {},
    block: suspend CoroutineScope.() -> Unit
): Job = launch(context) {
    try {
        block()
    } catch (e: CancellationException) {
        throw e
    } catch (e: Exception) {
        onError(e)
    }
}

/**
 * 带重试的安全启动
 */
fun CoroutineScope.launchWithRetry(
    times: Int = 3,
    context: CoroutineContext = Dispatchers.IO,
    onError: (Throwable) -> Unit = {},
    block: suspend CoroutineScope.() -> Unit
): Job = launch(context) {
    retry(times = times) {
        try {
            block()
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            onError(e)
            throw e
        }
    }
}

// ========== 线程切换便捷方法 ==========

/**
 * 切换到 IO 线程
 */
suspend fun <T> withIO(block: suspend () -> T): T = withContext(Dispatchers.IO, block)

/**
 * 切换到主线程
 */
suspend fun <T> withMain(block: suspend () -> T): T = withContext(Dispatchers.Main, block)

/**
 * 切换到默认计算线程
 */
suspend fun <T> withDefault(block: suspend () -> T): T = withContext(Dispatchers.Default, block)

// ========== 批量处理 ==========

/**
 * 批量处理数据
 * @param batchSize 每批处理数量
 * @param delayBetweenBatches 批次间延迟
 */
suspend fun <T, R> List<T>.processInBatches(
    batchSize: Int = 10,
    delayBetweenBatches: Long = 0,
    processor: suspend (List<T>) -> List<R>
): List<R> = coroutineScope {
    if (isEmpty()) return@coroutineScope emptyList()
    
    val results = mutableListOf<R>()
    chunks(batchSize).forEach { batch ->
        results.addAll(processor(batch))
        if (delayBetweenBatches > 0) {
            delay(delayBetweenBatches)
        }
    }
    results
}

/**
 * 并行批量处理
 */
suspend fun <T, R> List<T>.processInParallel(
    concurrency: Int = 10,
    transformer: suspend (T) -> R
): List<R> = coroutineScope {
    map { async(Dispatchers.IO) { transformer(it) } }.awaitAll()
}

// ========== 私有辅助函数 ==========

private fun Double.pow(exponent: Double): Double = kotlin.math.pow(exponent)

private fun <T> List<T>.chunks(size: Int): List<List<T>> {
    val result = mutableListOf<List<T>>()
    var fromIndex = 0
    while (fromIndex < this.size) {
        val toIndex = minOf(fromIndex + size, this.size)
        result.add(subList(fromIndex, toIndex))
        fromIndex = toIndex
    }
    return result
}
