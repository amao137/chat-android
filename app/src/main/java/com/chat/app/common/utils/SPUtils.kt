package com.chat.app.common.utils

import android.content.Context
import android.content.SharedPreferences
import androidx.preference.PreferenceManager

/**
 * SharedPreferences工具类
 */
object SPUtils {

    private const val SP_NAME = "chat_app_sp"
    private var sp: SharedPreferences? = null

    /**
     * 初始化
     */
    fun init(context: Context) {
        sp = context.getSharedPreferences(SP_NAME, Context.MODE_PRIVATE)
    }

    /**
     * 保存数据
     */
    fun put(key: String, value: Any?) {
        when (value) {
            is String -> sp?.edit()?.putString(key, value)?.apply()
            is Int -> sp?.edit()?.putInt(key, value)?.apply()
            is Long -> sp?.edit()?.putLong(key, value)?.apply()
            is Boolean -> sp?.edit()?.putBoolean(key, value)?.apply()
            is Float -> sp?.edit()?.putFloat(key, value)?.apply()
            else -> sp?.edit()?.putString(key, value?.toString())?.apply()
        }
    }

    /**
     * 获取String
     */
    fun getString(key: String, defaultValue: String = ""): String {
        return sp?.getString(key, defaultValue) ?: defaultValue
    }

    /**
     * 获取Int
     */
    fun getInt(key: String, defaultValue: Int = 0): Int {
        return sp?.getInt(key, defaultValue) ?: defaultValue
    }

    /**
     * 获取Long
     */
    fun getLong(key: String, defaultValue: Long = 0L): Long {
        return sp?.getLong(key, defaultValue) ?: defaultValue
    }

    /**
     * 获取Boolean
     */
    fun getBoolean(key: String, defaultValue: Boolean = false): Boolean {
        return sp?.getBoolean(key, defaultValue) ?: defaultValue
    }

    /**
     * 获取Float
     */
    fun getFloat(key: String, defaultValue: Float = 0f): Float {
        return sp?.getFloat(key, defaultValue) ?: defaultValue
    }

    /**
     * 是否包含某个key
     */
    fun contains(key: String): Boolean {
        return sp?.contains(key) ?: false
    }

    /**
     * 移除某个key
     */
    fun remove(key: String) {
        sp?.edit()?.remove(key)?.apply()
    }

    /**
     * 清除所有数据
     */
    fun clear() {
        sp?.edit()?.clear()?.apply()
    }

    // ========== 常用Key常量 ==========
    object Keys {
        const val TOKEN = "token"
        const val USER_ID = "user_id"
        const val USER_INFO = "user_info"
        const val IS_LOGIN = "is_login"
        const val THEME_MODE = "theme_mode"
        const val NOTIFICATION_ENABLED = "notification_enabled"
        const val VOICE_ENABLED = "voice_enabled"
        const val VIBRATION_ENABLED = "vibration_enabled"
    }
}
