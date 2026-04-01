package com.chat.app.data.local.dao

import androidx.room.*
import com.chat.app.data.local.entity.UserEntity
import kotlinx.coroutines.flow.Flow

/**
 * 用户数据访问对象
 */
@Dao
interface UserDao {

    @Query("SELECT * FROM t_user WHERE id = :userId")
    suspend fun getById(userId: Long): UserEntity?

    @Query("SELECT * FROM t_user WHERE id IN (:userIds)")
    suspend fun getByIds(userIds: List<Long>): List<UserEntity>

    @Query("SELECT * FROM t_user WHERE id = :userId")
    fun observeById(userId: Long): Flow<UserEntity?>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insert(user: UserEntity)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertAll(users: List<UserEntity>)

    @Update
    suspend fun update(user: UserEntity)

    @Query("DELETE FROM t_user WHERE id = :userId")
    suspend fun delete(userId: Long)

    @Query("DELETE FROM t_user")
    suspend fun deleteAll()
}
