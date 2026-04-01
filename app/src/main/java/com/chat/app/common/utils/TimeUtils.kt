package com.chat.app.common.utils

import java.text.SimpleDateFormat
import java.util.*

/**
 * 时间处理工具类
 */
object TimeUtils {

    private const val FORMAT_DATE = "yyyy-MM-dd"
    private const val FORMAT_TIME = "HH:mm"
    private const val FORMAT_DATE_TIME = "yyyy-MM-dd HH:mm:ss"
    private const val FORMAT_DATE_TIME_NO_SECOND = "yyyy-MM-dd HH:mm"

    // 一分钟
    private const val MINUTE = 60 * 1000L
    // 一小时
    private const val HOUR = 60 * MINUTE
    // 一天
    private const val DAY = 24 * HOUR

    /**
     * 时间戳转字符串
     */
    fun format(timestamp: Long, pattern: String = FORMAT_DATE_TIME): String {
        val sdf = SimpleDateFormat(pattern, Locale.getDefault())
        return sdf.format(Date(timestamp))
    }

    /**
     * 字符串转时间戳
     */
    fun parse(dateStr: String, pattern: String = FORMAT_DATE_TIME): Long {
        val sdf = SimpleDateFormat(pattern, Locale.getDefault())
        return sdf.parse(dateStr)?.time ?: 0
    }

    /**
     * 获取当前时间戳
     */
    fun now(): Long = System.currentTimeMillis()

    /**
     * 获取今天开始时间 (00:00:00)
     */
    fun getTodayStart(): Long {
        val calendar = Calendar.getInstance()
        calendar.set(Calendar.HOUR_OF_DAY, 0)
        calendar.set(Calendar.MINUTE, 0)
        calendar.set(Calendar.SECOND, 0)
        calendar.set(Calendar.MILLISECOND, 0)
        return calendar.timeInMillis
    }

    /**
     * 获取今天结束时间 (23:59:59)
     */
    fun getTodayEnd(): Long {
        val calendar = Calendar.getInstance()
        calendar.set(Calendar.HOUR_OF_DAY, 23)
        calendar.set(Calendar.MINUTE, 59)
        calendar.set(Calendar.SECOND, 59)
        calendar.set(Calendar.MILLISECOND, 999)
        return calendar.timeInMillis
    }

    /**
     * 判断是否是今天
     */
    fun isToday(timestamp: Long): Boolean {
        return timestamp >= getTodayStart() && timestamp <= getTodayEnd()
    }

    /**
     * 判断是否是昨天
     */
    fun isYesterday(timestamp: Long): Boolean {
        val yesterdayStart = getTodayStart() - DAY
        val yesterdayEnd = getTodayEnd() - DAY
        return timestamp >= yesterdayStart && timestamp <= yesterdayEnd
    }

    /**
     * 判断是否是同一年
     */
    fun isSameYear(timestamp: Long): Boolean {
        val calendar1 = Calendar.getInstance()
        calendar1.timeInMillis = timestamp
        val calendar2 = Calendar.getInstance()
        return calendar1.get(Calendar.YEAR) == calendar2.get(Calendar.YEAR)
    }

    /**
     * 聊天时间显示格式
     * - 今天: HH:mm
     * - 昨天: 昨天 HH:mm
     * - 今年: MM-dd HH:mm
     * - 往年: yyyy-MM-dd HH:mm
     */
    fun formatChatTime(timestamp: Long): String {
        return when {
            isToday(timestamp) -> format(timestamp, FORMAT_TIME)
            isYesterday(timestamp) -> "昨天 ${format(timestamp, FORMAT_TIME)}"
            isSameYear(timestamp) -> format(timestamp, "MM-dd HH:mm")
            else -> format(timestamp, FORMAT_DATE_TIME_NO_SECOND)
        }
    }

    /**
     * 会话列表时间显示格式
     * - 今天: HH:mm
     * - 昨天: 昨天
     * - 本周: 周x
     * - 其他: MM-dd
     */
    fun formatConversationTime(timestamp: Long): String {
        return when {
            isToday(timestamp) -> format(timestamp, FORMAT_TIME)
            isYesterday(timestamp) -> "昨天"
            isThisWeek(timestamp) -> getWeekDay(timestamp)
            else -> format(timestamp, "MM-dd")
        }
    }

    /**
     * 判断是否是本周
     */
    private fun isThisWeek(timestamp: Long): Boolean {
        val calendar = Calendar.getInstance()
        calendar.firstDayOfWeek = Calendar.MONDAY
        calendar.set(Calendar.DAY_OF_WEEK, Calendar.MONDAY)
        val weekStart = calendar.timeInMillis
        val weekEnd = weekStart + 7 * DAY
        return timestamp >= weekStart && timestamp < weekEnd
    }

    /**
     * 获取星期几
     */
    private fun getWeekDay(timestamp: Long): String {
        val days = arrayOf("周日", "周一", "周二", "周三", "周四", "周五", "周六")
        val calendar = Calendar.getInstance()
        calendar.timeInMillis = timestamp
        return days[calendar.get(Calendar.DAY_OF_WEEK) - 1]
    }

    /**
     * 相对时间显示 (刚刚、x分钟前、x小时前、x天前)
     */
    fun formatRelativeTime(timestamp: Long): String {
        val diff = now() - timestamp
        return when {
            diff < MINUTE -> "刚刚"
            diff < HOUR -> "${diff / MINUTE}分钟前"
            diff < DAY -> "${diff / HOUR}小时前"
            diff < 7 * DAY -> "${diff / DAY}天前"
            else -> format(timestamp, FORMAT_DATE)
        }
    }

    /**
     * 计算两个时间戳之间的天数差
     */
    fun daysBetween(start: Long, end: Long): Int {
        return ((end - start) / DAY).toInt()
    }

    /**
     * 获取年龄 (根据生日时间戳)
     */
    fun getAge(birthday: Long): Int {
        val calendar = Calendar.getInstance()
        val currentYear = calendar.get(Calendar.YEAR)
        calendar.timeInMillis = birthday
        return currentYear - calendar.get(Calendar.YEAR)
    }
}
