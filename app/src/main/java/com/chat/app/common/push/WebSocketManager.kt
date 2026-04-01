package com.chat.app.common.push

import android.util.Log
import com.chat.app.common.event.EventBus
import com.chat.app.common.event.WsEvent
import com.chat.app.common.utils.SPUtils
import com.google.gson.Gson
import kotlinx.coroutines.*
import okhttp3.*
import java.util.concurrent.atomic.AtomicBoolean
import java.util.concurrent.atomic.AtomicInteger

/**
 * WebSocket管理器
 */
class WebSocketManager private constructor() {

    companion object {
        private const val TAG = "WebSocketManager"

        @Volatile
        private var instance: WebSocketManager? = null

        fun getInstance(): WebSocketManager {
            return instance ?: synchronized(this) {
                instance ?: WebSocketManager().also { instance = it }
            }
        }
    }

    private var webSocket: WebSocket? = null
    private var client: OkHttpClient? = null

    private val config = WsConfig()
    private val gson = Gson()

    // 连接状态
    private var connectState = WsConnectState.DISCONNECTED

    // 重连计数器
    private val reconnectCount = AtomicInteger(0)

    // 是否手动断开
    private val isManualDisconnect = AtomicBoolean(false)

    // 心跳Job
    private var heartbeatJob: Job? = null

    // 最后心跳响应时间
    private var lastHeartbeatTime = 0L

    // 协程作用域
    private val scope = CoroutineScope(Dispatchers.IO + SupervisorJob())

    // 消息监听器列表
    private val messageListeners = mutableListOf<(WsMessage) -> Unit>()

    /**
     * 初始化WebSocket
     */
    fun init() {
        client = OkHttpClient.Builder()
            .pingInterval(0) // 禁用OkHttp自动ping，使用自定义心跳
            .build()
    }

    /**
     * 连接
     */
    fun connect() {
        if (connectState == WsConnectState.CONNECTED ||
            connectState == WsConnectState.CONNECTING) {
            return
        }

        isManualDisconnect.set(false)
        connectState = WsConnectState.CONNECTING

        val token = SPUtils.getString(SPUtils.Keys.TOKEN)
        if (token.isBlank()) {
            Log.w(TAG, "Token is empty, skip connect")
            return
        }

        val request = Request.Builder()
            .url(config.serverUrl)
            .build()

        webSocket = client?.newWebSocket(request, object : WebSocketListener() {
            override fun onOpen(webSocket: WebSocket, response: Response) {
                Log.d(TAG, "WebSocket opened")
                connectState = WsConnectState.CONNECTED
                reconnectCount.set(0)
                
                // 发送登录消息
                sendLoginMessage(token)
                
                // 登录成功后再开始心跳
                startHeartbeat()
                EventBus.post(WsEvent.Connected)
            }

            override fun onMessage(webSocket: WebSocket, text: String) {
                Log.d(TAG, "Received message: $text")
                handleMessage(text)
            }

            override fun onClosing(webSocket: WebSocket, code: Int, reason: String) {
                Log.d(TAG, "WebSocket closing: code=$code, reason=$reason")
                webSocket.close(1000, null)
            }

            override fun onClosed(webSocket: WebSocket, code: Int, reason: String) {
                Log.d(TAG, "WebSocket closed: code=$code, reason=$reason")
                onDisconnected()
            }

            override fun onFailure(webSocket: WebSocket, t: Throwable, response: Response?) {
                Log.e(TAG, "WebSocket failure: ${t.message}")
                onDisconnected()
                if (!isManualDisconnect.get()) {
                    reconnect()
                }
            }
        })
    }

    /**
     * 断开连接
     */
    fun disconnect() {
        isManualDisconnect.set(true)
        stopHeartbeat()
        webSocket?.close(1000, "User disconnect")
        webSocket = null
        connectState = WsConnectState.DISCONNECTED
        EventBus.post(WsEvent.Disconnected)
    }

    /**
     * 获取连接状态
     */
    fun getConnectState(): WsConnectState = connectState

    /**
     * 是否已连接
     */
    fun isConnected(): Boolean = connectState == WsConnectState.CONNECTED

    /**
     * 发送消息
     */
    fun sendMessage(message: WsMessage): Boolean {
        if (!isConnected()) {
            Log.w(TAG, "WebSocket not connected")
            return false
        }

        val json = message.toJson()
        Log.d(TAG, "Send message: $json")
        return webSocket?.send(json) ?: false
    }

    /**
     * 添加消息监听器
     */
    fun addMessageListener(listener: (WsMessage) -> Unit) {
        messageListeners.add(listener)
    }

    /**
     * 移除消息监听器
     */
    fun removeMessageListener(listener: (WsMessage) -> Unit) {
        messageListeners.remove(listener)
    }

    /**
     * 断开处理
     */
    private fun onDisconnected() {
        stopHeartbeat()
        connectState = WsConnectState.DISCONNECTED
        EventBus.post(WsEvent.Disconnected)
    }

    /**
     * 重连
     */
    private fun reconnect() {
        if (isManualDisconnect.get()) return

        val count = reconnectCount.incrementAndGet()
        if (count > config.maxReconnectCount) {
            Log.w(TAG, "Max reconnect count reached")
            connectState = WsConnectState.DISCONNECTED
            EventBus.post(WsEvent.ReconnectFailed)
            return
        }

        connectState = WsConnectState.RECONNECTING
        EventBus.post(WsEvent.Reconnecting(count))

        scope.launch {
            delay(config.reconnectInterval * count)
            if (!isManualDisconnect.get()) {
                Log.d(TAG, "Reconnecting... count=$count")
                connect()
            }
        }
    }

    /**
     * 开始心跳
     */
    private fun startHeartbeat() {
        stopHeartbeat()
        lastHeartbeatTime = System.currentTimeMillis()

        heartbeatJob = scope.launch {
            while (isActive) {
                delay(config.heartbeatInterval)
                if (isConnected()) {
                    // 检查心跳超时
                    if (System.currentTimeMillis() - lastHeartbeatTime > config.heartbeatTimeout) {
                        Log.w(TAG, "Heartbeat timeout")
                        webSocket?.close(1000, "Heartbeat timeout")
                        reconnect()
                        break
                    }

                    // 发送心跳
                    sendMessage(WsMessage.createHeartbeat())
                }
            }
        }
    }

    /**
     * 停止心跳
     */
    private fun stopHeartbeat() {
        heartbeatJob?.cancel()
        heartbeatJob = null
    }

    /**
     * 发送登录消息
     */
    private fun sendLoginMessage(token: String) {
        sendMessage(WsMessage.createLogin(token))
    }

    /**
     * 处理接收到的消息
     */
    private fun handleMessage(text: String) {
        try {
            val message = WsMessage.fromJson(text)

            when (message.type) {
                // 心跳响应
                WsMessage.TYPE_HEARTBEAT -> {
                    lastHeartbeatTime = System.currentTimeMillis()
                    Log.d(TAG, "Heartbeat response received")
                }
                
                // 登录响应
                WsMessage.TYPE_LOGIN -> {
                    Log.d(TAG, "Login response: ${message.content}")
                    if (message.content == "success") {
                        EventBus.post(WsEvent.LoginSuccess)
                    }
                }
                
                // ACK确认
                WsMessage.TYPE_ACK -> {
                    Log.d(TAG, "ACK received: msgId=${message.msgId}")
                    EventBus.post(WsEvent.MessageAck(message.msgId))
                }
                
                // 离线消息通知
                WsMessage.TYPE_OFFLINE_MSG -> {
                    Log.d(TAG, "Offline message notice: ${message.content}")
                    EventBus.post(WsEvent.OfflineMessage(message.content))
                }
                
                // 系统消息/错误
                WsMessage.TYPE_SYSTEM -> {
                    Log.d(TAG, "System message: ${message.content}")
                    EventBus.post(WsEvent.SystemMessage(message.content ?: ""))
                }
                
                // 通话信令消息
                in 100..199 -> {
                    Log.d(TAG, "Call signaling: type=${message.type}")
                    messageListeners.forEach { it(message) }
                    EventBus.post(WsEvent.CallSignaling(message))
                }
                
                // 普通业务消息
                else -> {
                    Log.d(TAG, "Business message: type=${message.type}")
                    // 通知消息监听器
                    messageListeners.forEach { it(message) }
                    // 发送事件
                    EventBus.post(WsEvent.MessageReceived(message))
                }
            }
        } catch (e: Exception) {
            Log.e(TAG, "Parse message error: ${e.message}")
        }
    }
}