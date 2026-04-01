package com.chat.app.common.event

import androidx.lifecycle.LifecycleOwner
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.Observer
import java.util.concurrent.ConcurrentHashMap

/**
 * 全局事件总线
 * 基于LiveData实现，支持生命周期感知
 */
object EventBus {

    // 事件存储
    private val events = ConcurrentHashMap<Class<*>, MutableLiveEvent<*>>()

    /**
     * 发送事件
     */
    fun <T : Any> post(event: T) {
        @Suppress("UNCHECKED_CAST")
        val liveEvent = events.getOrPut(event::class.java) {
            MutableLiveEvent<T>()
        } as MutableLiveEvent<T>
        liveEvent.postValue(event)
    }

    /**
     * 订阅事件
     */
    fun <T : Any> observe(
        owner: LifecycleOwner,
        clazz: Class<T>,
        observer: (T) -> Unit
    ) {
        @Suppress("UNCHECKED_CAST")
        val liveEvent = events.getOrPut(clazz) {
            MutableLiveEvent<T>()
        } as MutableLiveEvent<T>
        liveEvent.observe(owner) {
            it?.getContentIfNotHandled()?.let(observer)
        }
    }

    /**
     * 订阅事件 (粘性)
     */
    fun <T : Any> observeSticky(
        owner: LifecycleOwner,
        clazz: Class<T>,
        observer: (T) -> Unit
    ) {
        @Suppress("UNCHECKED_CAST")
        val liveEvent = events.getOrPut(clazz) {
            MutableLiveEvent<T>()
        } as MutableLiveEvent<T>
        liveEvent.observe(owner) {
            it?.peekContent()?.let(observer)
        }
    }

    /**
     * 移除事件观察者
     */
    fun <T : Any> removeObservers(owner: LifecycleOwner, clazz: Class<T>) {
        events[clazz]?.removeObservers(owner)
    }

    /**
     * 清除所有事件
     */
    fun clear() {
        events.clear()
    }
}

/**
 * 事件包装类，确保事件只被处理一次
 */
class Event<out T>(private val content: T) {

    private var hasBeenHandled = false

    /**
     * 获取内容，如果已处理则返回null
     */
    fun getContentIfNotHandled(): T? {
        return if (hasBeenHandled) {
            null
        } else {
            hasBeenHandled = true
            content
        }
    }

    /**
     * 获取内容（不管是否已处理）
     */
    fun peekContent(): T = content
}

/**
 * 支持事件的MutableLiveData
 */
class MutableLiveEvent<T> : MutableLiveData<Event<T>>() {

    fun postValue(value: T) {
        super.postValue(Event(value))
    }

    fun setValue(value: T) {
        super.setValue(Event(value))
    }
}

// ========== 扩展函数，简化使用 ==========

/**
 * 发送事件
 */
inline fun <reified T : Any> postEvent(event: T) {
    EventBus.post(event)
}

/**
 * 订阅事件
 */
inline fun <reified T : Any> LifecycleOwner.observeEvent(noinline observer: (T) -> Unit) {
    EventBus.observe(this, T::class.java, observer)
}

/**
 * 订阅事件 (粘性)
 */
inline fun <reified T : Any> LifecycleOwner.observeEventSticky(noinline observer: (T) -> Unit) {
    EventBus.observeSticky(this, T::class.java, observer)
}
