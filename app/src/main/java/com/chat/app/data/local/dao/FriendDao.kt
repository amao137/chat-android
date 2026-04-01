package com.chat.app.data.local.dao

import androidx.room.*
import com.chat.app.data.local.entity.FriendEntity
import com.chat.app.data.local.entity.FriendGroupEntity
import com.chat.app.data.local.entity.FriendRequestEntity
import kotlinx.coroutines.flow.Flow

/**
 * 好友数据访问对象
 */
@Dao
interface FriendDao {

    // ========== 好友列表 ==========

    @Query("SELECT * FROM t_friend WHERE userId = :userId AND isBlacklist = 0 ORDER BY isStar DESC, nickname ASC")
    suspend fun getFriends(userId: Long): List<FriendEntity>

    @Query("SELECT * FROM t_friend WHERE userId = :userId AND isBlacklist = 0 ORDER BY isStar DESC, nickname ASC")
    fun observeFriends(userId: Long): Flow<List<FriendEntity>>

    @Query("SELECT * FROM t_friend WHERE id = :id")
    suspend fun getById(id: Long): FriendEntity?

    @Query("SELECT * FROM t_friend WHERE userId = :userId AND friendId = :friendId LIMIT 1")
    suspend fun getByFriendId(userId: Long, friendId: Long): FriendEntity?

    @Query("SELECT * FROM t_friend WHERE userId = :userId AND friendId = :friendId LIMIT 1")
    fun observeByFriendId(userId: Long, friendId: Long): Flow<FriendEntity?>

    @Query("SELECT * FROM t_friend WHERE id IN (:ids)")
    suspend fun getByIds(ids: List<Long>): List<FriendEntity>

    // ========== 分组查询 ==========

    @Query("SELECT * FROM t_friend WHERE userId = :userId AND groupId = :groupId AND isBlacklist = 0 ORDER BY isStar DESC, nickname ASC")
    suspend fun getFriendsByGroup(userId: Long, groupId: Long): List<FriendEntity>

    @Query("SELECT * FROM t_friend WHERE userId = :userId AND groupId = :groupId AND isBlacklist = 0 ORDER BY isStar DESC, nickname ASC")
    fun observeFriendsByGroup(userId: Long, groupId: Long): Flow<List<FriendEntity>>

    @Query("SELECT * FROM t_friend WHERE userId = :userId AND isStar = 1 AND isBlacklist = 0 ORDER BY nickname ASC")
    suspend fun getStarFriends(userId: Long): List<FriendEntity>

    @Query("SELECT * FROM t_friend WHERE userId = :userId AND isStar = 1 AND isBlacklist = 0 ORDER BY nickname ASC")
    fun observeStarFriends(userId: Long): Flow<List<FriendEntity>>

    // ========== 黑名单 ==========

    @Query("SELECT * FROM t_friend WHERE userId = :userId AND isBlacklist = 1 ORDER BY nickname ASC")
    suspend fun getBlacklist(userId: Long): List<FriendEntity>

    @Query("SELECT * FROM t_friend WHERE userId = :userId AND isBlacklist = 1 ORDER BY nickname ASC")
    fun observeBlacklist(userId: Long): Flow<List<FriendEntity>>

    // ========== 搜索 ==========

    @Query("SELECT * FROM t_friend WHERE userId = :userId AND isBlacklist = 0 AND (nickname LIKE '%' || :keyword || '%' OR friendName LIKE '%' || :keyword || '%') ORDER BY isStar DESC, nickname ASC")
    suspend fun searchFriends(userId: Long, keyword: String): List<FriendEntity>

    // ========== 插入操作 ==========

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insert(friend: FriendEntity): Long

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertAll(friends: List<FriendEntity>)

    @Update
    suspend fun update(friend: FriendEntity)

    // ========== 更新操作 ==========

    @Query("UPDATE t_friend SET nickname = :nickname WHERE id = :id")
    suspend fun setNickname(id: Long, nickname: String?)

    @Query("UPDATE t_friend SET isStar = :isStar WHERE id = :id")
    suspend fun setStar(id: Long, isStar: Boolean)

    @Query("UPDATE t_friend SET isBlacklist = :isBlacklist WHERE id = :id")
    suspend fun setBlacklist(id: Long, isBlacklist: Boolean)

    @Query("UPDATE t_friend SET groupId = :groupId, groupName = :groupName WHERE id = :id")
    suspend fun setGroup(id: Long, groupId: Long?, groupName: String?)

    @Query("UPDATE t_friend SET friendStatus = :status WHERE id = :id")
    suspend fun updateFriendStatus(id: Long, status: Int)

    // ========== 删除操作 ==========

    @Delete
    suspend fun delete(friend: FriendEntity)

    @Query("DELETE FROM t_friend WHERE id = :id")
    suspend fun deleteById(id: Long)

    @Query("DELETE FROM t_friend WHERE userId = :userId AND friendId = :friendId")
    suspend fun deleteByFriendId(userId: Long, friendId: Long)

    @Query("DELETE FROM t_friend WHERE userId = :userId")
    suspend fun deleteByUserId(userId: Long)

    // ========== 好友申请 ==========

    @Query("SELECT * FROM t_friend_request WHERE toId = :userId ORDER BY createTime DESC")
    suspend fun getReceivedRequests(userId: Long): List<FriendRequestEntity>

    @Query("SELECT * FROM t_friend_request WHERE toId = :userId ORDER BY createTime DESC")
    fun observeReceivedRequests(userId: Long): Flow<List<FriendRequestEntity>>

    @Query("SELECT * FROM t_friend_request WHERE toId = :userId AND status = 0 ORDER BY createTime DESC")
    suspend fun getPendingRequests(userId: Long): List<FriendRequestEntity>

    @Query("SELECT * FROM t_friend_request WHERE toId = :userId AND status = 0 ORDER BY createTime DESC")
    fun observePendingRequests(userId: Long): Flow<List<FriendRequestEntity>>

    @Query("SELECT COUNT(*) FROM t_friend_request WHERE toId = :userId AND status = 0")
    suspend fun getPendingRequestCount(userId: Long): Int

    @Query("SELECT COUNT(*) FROM t_friend_request WHERE toId = :userId AND status = 0")
    fun observePendingRequestCount(userId: Long): Flow<Int>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertRequest(request: FriendRequestEntity)

    @Query("UPDATE t_friend_request SET status = :status, handleTime = :handleTime WHERE id = :id")
    suspend fun updateRequestStatus(id: Long, status: Int, handleTime: Long)

    @Query("DELETE FROM t_friend_request WHERE id = :id")
    suspend fun deleteRequest(id: Long)

    // ========== 好友分组 ==========

    @Query("SELECT * FROM t_friend_group WHERE userId = :userId ORDER BY sort ASC")
    suspend fun getGroups(userId: Long): List<FriendGroupEntity>

    @Query("SELECT * FROM t_friend_group WHERE userId = :userId ORDER BY sort ASC")
    fun observeGroups(userId: Long): Flow<List<FriendGroupEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertGroup(group: FriendGroupEntity): Long

    @Update
    suspend fun updateGroup(group: FriendGroupEntity)

    @Query("DELETE FROM t_friend_group WHERE id = :id")
    suspend fun deleteGroup(id: Long)
}
