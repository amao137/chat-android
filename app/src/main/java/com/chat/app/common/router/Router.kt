package com.chat.app.common.router

import android.app.Activity
import android.content.Context
import android.content.Intent
import android.net.Uri
import androidx.fragment.app.Fragment

/**
 * 路由管理器
 */
object Router {

    // Activity映射表
    private val activityMap = mutableMapOf<String, Class<out Activity>>()

    // Fragment映射表
    private val fragmentMap = mutableMapOf<String, Class<out Fragment>>()

    // 拦截器列表
    private val interceptors = mutableListOf<RouteInterceptor>()

    /**
     * 注册Activity
     */
    fun registerActivity(path: String, clazz: Class<out Activity>) {
        activityMap[path] = clazz
    }

    /**
     * 注册Fragment
     */
    fun registerFragment(path: String, clazz: Class<out Fragment>) {
        fragmentMap[path] = clazz
    }

    /**
     * 添加拦截器
     */
    fun addInterceptor(interceptor: RouteInterceptor) {
        interceptors.add(interceptor)
    }

    /**
     * 移除拦截器
     */
    fun removeInterceptor(interceptor: RouteInterceptor) {
        interceptors.remove(interceptor)
    }

    /**
     * 导航到指定路径
     */
    fun navigation(context: Context, path: String): Boolean {
        return navigation(context, RouteBuilder.create(path))
    }

    /**
     * 导航到指定路径 (带参数)
     */
    fun navigation(context: Context, builder: RouteBuilder): Boolean {
        val path = builder.getPath()

        // 执行拦截器
        for (interceptor in interceptors) {
            if (!interceptor.intercept(context, path, builder)) {
                return false
            }
        }

        // 查找Activity
        val activityClass = activityMap[path]
        if (activityClass != null) {
            val intent = Intent(context, activityClass)
            builder.getBundle()?.let { intent.putExtras(it) }
            if (builder.getFlags() != 0) {
                intent.addFlags(builder.getFlags())
            }
            context.startActivity(intent)
            return true
        }

        // 尝试隐式Intent
        try {
            val intent = Intent(Intent.ACTION_VIEW, Uri.parse(path))
            builder.getBundle()?.let { intent.putExtras(it) }
            if (builder.getFlags() != 0) {
                intent.addFlags(builder.getFlags())
            }
            context.startActivity(intent)
            return true
        } catch (e: Exception) {
            e.printStackTrace()
        }

        return false
    }

    /**
     * 导航并等待结果
     */
    fun navigationForResult(
        activity: Activity,
        path: String,
        requestCode: Int
    ): Boolean {
        return navigationForResult(activity, RouteBuilder.create(path), requestCode)
    }

    /**
     * 导航并等待结果 (带参数)
     */
    fun navigationForResult(
        activity: Activity,
        builder: RouteBuilder,
        requestCode: Int
    ): Boolean {
        val path = builder.getPath()

        // 执行拦截器
        for (interceptor in interceptors) {
            if (!interceptor.intercept(activity, path, builder)) {
                return false
            }
        }

        val activityClass = activityMap[path]
        if (activityClass != null) {
            val intent = Intent(activity, activityClass)
            builder.getBundle()?.let { intent.putExtras(it) }
            if (builder.getFlags() != 0) {
                intent.addFlags(builder.getFlags())
            }
            activity.startActivityForResult(intent, requestCode)
            return true
        }
        return false
    }

    /**
     * 获取Fragment
     */
    fun getFragment(path: String): Fragment? {
        val fragmentClass = fragmentMap[path] ?: return null
        return try {
            fragmentClass.newInstance()
        } catch (e: Exception) {
            null
        }
    }

    /**
     * 获取Fragment (带参数)
     */
    fun getFragment(builder: RouteBuilder): Fragment? {
        val fragment = getFragment(builder.getPath()) ?: return null
        builder.getBundle()?.let {
            fragment.arguments = it
        }
        return fragment
    }

    /**
     * 检查路径是否存在
     */
    fun hasPath(path: String): Boolean {
        return activityMap.containsKey(path) || fragmentMap.containsKey(path)
    }
}

/**
 * 路由拦截器接口
 */
interface RouteInterceptor {
    /**
     * 拦截路由
     * @return true-继续路由, false-中断路由
     */
    fun intercept(context: Context, path: String, builder: RouteBuilder): Boolean
}

// ========== 扩展函数 ==========

/**
 * 快速导航
 */
fun Context.route(path: String): Boolean {
    return Router.navigation(this, path)
}

/**
 * 快速导航 (带参数)
 */
fun Context.route(builder: RouteBuilder.() -> Unit): Boolean {
    return Router.navigation(this, RouteBuilder.create("").apply(builder))
}

/**
 * 构建路由
 */
fun buildRoute(path: String, block: RouteBuilder.() -> Unit): RouteBuilder {
    return RouteBuilder.create(path).apply(block)
}
