package com.chat.app.data.model

import kotlinx.serialization.Serializable

/**
 * 用户信息数据模型
 */
@Serializable
data class UserInfo(
    val id: Long,
    val username: String,
    val nickname: String,
    val avatar: String? = null,
    val gender: Int = 0,
    val signature: String? = null,
    val status: Int = 0
) {
    companion object {
        const val GENDER_UNKNOWN = 0
        const val GENDER_MALE = 1
        const val GENDER_FEMALE = 2

        const val STATUS_OFFLINE = 0
        const val STATUS_ONLINE = 1
    }

    fun getAvatarUrl(): String? = avatar

    fun getDisplayName(): String = if (nickname.isNotBlank()) nickname else username
}