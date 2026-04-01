package com.chat.app.data.local.entity

import androidx.room.Entity
import androidx.room.PrimaryKey

/**
 * 用户实体 - 本地缓存
 */
@Entity(tableName = "t_user")
data class UserEntity(
    @PrimaryKey
    val id: Long,
    val username: String,
    val nickname: String,
    val avatar: String?,
    val gender: Int = 0,
    val signature: String?,
    val status: Int = 0,
    val updateTime: Long = System.currentTimeMillis()
)
