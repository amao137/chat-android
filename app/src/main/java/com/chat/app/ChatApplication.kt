package com.chat.app

import android.app.Application
import com.chat.app.common.network.NetworkClient
import com.chat.app.common.push.WebSocketManager
import com.chat.app.common.router.Router
import com.chat.app.common.utils.SPUtils
import dagger.hilt.android.HiltAndroidApp

/**
 * Application类
 */
@HiltAndroidApp
class ChatApplication : Application() {

    override fun onCreate() {
        super.onCreate()
        initModules()
    }

    /**
     * 初始化各模块
     */
    private fun initModules() {
        // 初始化SP工具
        SPUtils.init(this)

        // 初始化网络客户端
        initNetworkClient()

        // 初始化WebSocket
        WebSocketManager.getInstance().init()

        // 注册路由
        registerRoutes()
    }

    /**
     * 初始化网络客户端
     */
    private fun initNetworkClient() {
        // 设置Token提供者
        NetworkClient.setTokenProvider {
            SPUtils.getString(SPUtils.Keys.TOKEN)
        }

        // 设置Token过期处理器
        NetworkClient.setTokenExpiredHandler {
            // TODO: 跳转到登录页面
        }
    }

    /**
     * 注册路由
     */
    private fun registerRoutes() {
        // 后续添加Activity后在这里注册
    }
}