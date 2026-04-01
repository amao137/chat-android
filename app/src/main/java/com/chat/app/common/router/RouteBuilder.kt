package com.chat.app.common.router

import android.app.Activity
import android.content.Context
import android.content.Intent
import android.net.Uri
import android.os.Bundle
import android.os.Parcelable
import java.io.Serializable

/**
 * 路由参数构建器
 */
class RouteBuilder private constructor(
    private val path: String
) {
    private var bundle: Bundle? = null
    private var flags: Int = 0
    private var action: String? = null
    private var uri: Uri? = null

    companion object {
        fun create(path: String): RouteBuilder {
            return RouteBuilder(path)
        }
    }

    /**
     * 添加参数
     */
    fun withString(key: String, value: String?): RouteBuilder {
        if (value != null) {
            getOrCreateBundle().putString(key, value)
        }
        return this
    }

    fun withInt(key: String, value: Int): RouteBuilder {
        getOrCreateBundle().putInt(key, value)
        return this
    }

    fun withLong(key: String, value: Long): RouteBuilder {
        getOrCreateBundle().putLong(key, value)
        return this
    }

    fun withBoolean(key: String, value: Boolean): RouteBuilder {
        getOrCreateBundle().putBoolean(key, value)
        return this
    }

    fun withFloat(key: String, value: Float): RouteBuilder {
        getOrCreateBundle().putFloat(key, value)
        return this
    }

    fun withDouble(key: String, value: Double): RouteBuilder {
        getOrCreateBundle().putDouble(key, value)
        return this
    }

    fun withSerializable(key: String, value: Serializable?): RouteBuilder {
        if (value != null) {
            getOrCreateBundle().putSerializable(key, value)
        }
        return this
    }

    fun withParcelable(key: String, value: Parcelable?): RouteBuilder {
        if (value != null) {
            getOrCreateBundle().putParcelable(key, value)
        }
        return this
    }

    fun withBundle(bundle: Bundle): RouteBuilder {
        this.bundle = bundle
        return this
    }

    /**
     * 添加Flags
     */
    fun withFlags(flags: Int): RouteBuilder {
        this.flags = flags
        return this
    }

    /**
     * 清除任务栈
     */
    fun withClearTask(): RouteBuilder {
        this.flags = this.flags or Intent.FLAG_ACTIVITY_CLEAR_TASK
        return this
    }

    /**
     * 新任务
     */
    fun withNewTask(): RouteBuilder {
        this.flags = this.flags or Intent.FLAG_ACTIVITY_NEW_TASK
        return this
    }

    /**
     * 清除Top
     */
    fun withClearTop(): RouteBuilder {
        this.flags = this.flags or Intent.FLAG_ACTIVITY_CLEAR_TOP
        return this
    }

    /**
     * 单例模式
     */
    fun withSingleTop(): RouteBuilder {
        this.flags = this.flags or Intent.FLAG_ACTIVITY_SINGLE_TOP
        return this
    }

    /**
     * 设置Action
     */
    fun withAction(action: String): RouteBuilder {
        this.action = action
        return this
    }

    /**
     * 设置URI
     */
    fun withUri(uri: Uri): RouteBuilder {
        this.uri = uri
        return this
    }

    /**
     * 获取Bundle
     */
    fun getBundle(): Bundle? = bundle

    /**
     * 获取Flags
     */
    fun getFlags(): Int = flags

    /**
     * 获取Path
     */
    fun getPath(): String = path

    private fun getOrCreateBundle(): Bundle {
        if (bundle == null) {
            bundle = Bundle()
        }
        return bundle!!
    }
}
