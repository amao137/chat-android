package com.chat.app.common.utils

import android.text.TextUtils
import android.util.Base64
import java.security.MessageDigest
import java.util.regex.Pattern

/**
 * 字符串处理工具类
 */
object StringUtils {

    /**
     * 判断字符串是否为空
     */
    fun isEmpty(str: String?): Boolean {
        return str.isNullOrEmpty() || str.trim().isEmpty()
    }

    /**
     * 判断字符串是否不为空
     */
    fun isNotEmpty(str: String?): Boolean {
        return !isEmpty(str)
    }

    /**
     * 安全获取字符串，避免空指针
     */
    fun safeString(str: String?, default: String = ""): String {
        return if (isEmpty(str)) default else str!!.trim()
    }

    /**
     * 手机号验证
     */
    fun isMobile(phone: String?): Boolean {
        if (isEmpty(phone)) return false
        val pattern = Pattern.compile("^1[3-9]\\d{9}$")
        return pattern.matcher(phone).matches()
    }

    /**
     * 邮箱验证
     */
    fun isEmail(email: String?): Boolean {
        if (isEmpty(email)) return false
        val pattern = Pattern.compile("^[A-Za-z0-9+_.-]+@[A-Za-z0-9.-]+\\.[A-Za-z]{2,}$")
        return pattern.matcher(email).matches()
    }

    /**
     * 用户名验证 (4-20字符，字母数字下划线)
     */
    fun isUsername(username: String?): Boolean {
        if (isEmpty(username)) return false
        val pattern = Pattern.compile("^[a-zA-Z][a-zA-Z0-9_]{3,19}$")
        return pattern.matcher(username).matches()
    }

    /**
     * 密码验证 (6-20字符)
     */
    fun isPassword(password: String?): Boolean {
        if (isEmpty(password)) return false
        return password!!.length in 6..20
    }

    /**
     * 昵称验证 (2-20字符)
     */
    fun isNickname(nickname: String?): Boolean {
        if (isEmpty(nickname)) return false
        return nickname!!.length in 2..20
    }

    /**
     * MD5加密
     */
    fun md5(input: String): String {
        val md = MessageDigest.getInstance("MD5")
        val digest = md.digest(input.toByteArray())
        return digest.joinToString("") { "%02x".format(it) }
    }

    /**
     * SHA256加密
     */
    fun sha256(input: String): String {
        val md = MessageDigest.getInstance("SHA-256")
        val digest = md.digest(input.toByteArray())
        return digest.joinToString("") { "%02x".format(it) }
    }

    /**
     * Base64编码
     */
    fun base64Encode(input: String): String {
        return Base64.encodeToString(input.toByteArray(), Base64.NO_WRAP)
    }

    /**
     * Base64解码
     */
    fun base64Decode(input: String): String {
        return String(Base64.decode(input, Base64.NO_WRAP))
    }

    /**
     * 截取字符串
     */
    fun truncate(str: String?, maxLength: Int): String {
        if (isEmpty(str)) return ""
        return if (str!!.length <= maxLength) str else str.substring(0, maxLength) + "..."
    }

    /**
     * 隐藏手机号中间4位
     */
    fun hideMobile(phone: String?): String {
        if (isEmpty(phone) || phone!!.length != 11) return safeString(phone)
        return phone.replaceRange(3, 7, "****")
    }

    /**
     * 隐藏邮箱部分字符
     */
    fun hideEmail(email: String?): String {
        if (isEmpty(email)) return ""
        val parts = email!!.split("@")
        if (parts.size != 2) return email
        val name = parts[0]
        val domain = parts[1]
        val hiddenName = if (name.length > 2) {
            name.substring(0, 2) + "***"
        } else {
            name + "***"
        }
        return "$hiddenName@$domain"
    }

    /**
     * 判断是否为数字
     */
    fun isNumeric(str: String?): Boolean {
        if (isEmpty(str)) return false
        return str!!.all { it.isDigit() }
    }

    /**
     * 判断是否为字母
     */
    fun isAlpha(str: String?): Boolean {
        if (isEmpty(str)) return false
        return str!!.all { it.isLetter() }
    }

    /**
     * 判断是否为中文
     */
    fun isChinese(str: String?): Boolean {
        if (isEmpty(str)) return false
        val pattern = Pattern.compile("^[\\u4e00-\\u9fa5]+$")
        return pattern.matcher(str).matches()
    }

    /**
     * 字符串首字母大写
     */
    fun capitalize(str: String?): String {
        if (isEmpty(str)) return ""
        return str!!.substring(0, 1).uppercase() + str.substring(1)
    }

    /**
     * 随机生成字符串
     */
    fun randomString(length: Int): String {
        val chars = "ABCDEFGHIJKLMNOPQRSTUVWXYZabcdefghijklmnopqrstuvwxyz0123456789"
        return (1..length)
            .map { chars.random() }
            .joinToString("")
    }

    /**
     * 判断字符串是否包含中文
     */
    fun containsChinese(str: String?): Boolean {
        if (isEmpty(str)) return false
        val pattern = Pattern.compile("[\\u4e00-\\u9fa5]")
        return pattern.matcher(str).find()
    }
}
