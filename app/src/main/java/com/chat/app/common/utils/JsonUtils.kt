package com.chat.app.common.utils

import kotlinx.serialization.ExperimentalSerializationApi
import kotlinx.serialization.json.Json
import kotlinx.serialization.encodeToString
import kotlinx.serialization.decodeFromString

/**
 * JSON序列化工具类
 * 基于 Kotlin Serialization
 */
object JsonUtils {

    val json: Json = Json {
        // 忽略未知字段
        ignoreUnknownKeys = true
        // 允许结构化Map键
        allowStructuredMapKeys = true
        // 编码默认值
        encodeDefaults = true
        // 宽松解析
        isLenient = true
        // 允许特殊浮点数值
        allowSpecialFloatingPointValues = true
        // 显式null
        explicitNulls = false
    }

    /**
     * 对象转JSON字符串
     */
    inline fun <reified T> toJson(obj: T): String {
        return json.encodeToString(obj)
    }

    /**
     * JSON字符串转对象
     */
    inline fun <reified T> fromJson(jsonString: String): T {
        return json.decodeFromString(jsonString)
    }

    /**
     * JSON字符串转对象（安全，失败返回null）
     */
    inline fun <reified T> fromJsonSafely(jsonString: String): T? {
        return try {
            json.decodeFromString(jsonString)
        } catch (e: Exception) {
            null
        }
    }

    /**
     * 格式化JSON字符串（美化输出）
     */
    @OptIn(ExperimentalSerializationApi::class)
    inline fun <reified T> toJsonPretty(obj: T): String {
        val prettyJson = Json { 
            prettyPrint = true
            prettyPrintIndent = "  "
        }
        return prettyJson.encodeToString(obj)
    }
}
