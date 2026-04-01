package com.chat.app.data.local.dao

import androidx.room.*
import com.chat.app.data.local.entity.GroupEntity
import com.chat.app.data.local.entity.GroupMemberEntity
import com.chat.app.data.local.entity.GroupRequestEntity
import kotlinx.coroutines.flow.Flow

/**
 * 群组数据访问对象
 */
@Dao
interface GroupDao {

    // ========== 群组列表 ==========

    @Query("SELECT * FROM t_group WHERE status = 0 ORDER BY createTime DESC")
    suspend fun getGroups(): List<GroupEntity>

    @Query("SELECT * FROM t_group WHERE status = 0 ORDER BY createTime DESC")
    fun observeGroups(): Flow<List<GroupEntity>>

    @Query("SELECT * FROM t_group WHERE id = :id")
    suspend fun getById(id: Long): GroupEntity?

    @Query("SELECT * FROM t_group WHERE groupId = :groupId LIMIT 1")
    suspend fun getByServerId(groupId: Long): GroupEntity?

    @Query("SELECT * FROM t_group WHERE groupId = :groupId LIMIT 1")
    fun observeByServerId(groupId: Long): Flow<GroupEntity?>

    @Query("SELECT * FROM t_group WHERE id IN (:ids)")
    suspend fun getByIds(ids: List<Long>): List<GroupEntity>

    // ========== 搜索 ==========

    @Query("SELECT * FROM t_group WHERE status = 0 AND name LIKE '%' || :keyword || '%' ORDER BY createTime DESC")
    suspend fun searchGroups(keyword: String): List<GroupEntity>

    // ========== 插入操作 ==========

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insert(group: GroupEntity): Long

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertAll(groups: List<GroupEntity>)

    @Update
    suspend fun update(group: GroupEntity)

    // ========== 更新操作 ==========

    @Query("UPDATE t_group SET name = :name WHERE id = :id")
    suspend fun setName(id: Long, name: String)

    @Query("UPDATE t_group SET avatar = :avatar WHERE id = :id")
    suspend fun setAvatar(id: Long, avatar: String?)

    @Query("UPDATE t_group SET notice = :notice WHERE id = :id")
    suspend fun setNotice(id: Long, notice: String?)

    @Query("UPDATE t_group SET memberCount = :count WHERE id = :id")
    suspend fun setMemberCount(id: Long, count: Int)

    @Query("UPDATE t_group SET muteAll = :muteAll WHERE id = :id")
    suspend fun setMuteAll(id: Long, muteAll: Boolean)

    @Query("UPDATE t_group SET status = :status WHERE id = :id")
    suspend fun setStatus(id: Long, status: Int)

    // ========== 删除操作 ==========

    @Delete
    suspend fun delete(group: GroupEntity)

    @Query("DELETE FROM t_group WHERE id = :id")
    suspend fun deleteById(id: Long)

    @Query("DELETE FROM t_group")
    suspend fun deleteAll()

    // ========== 群成员 ==========

    @Query("SELECT * FROM t_group_member WHERE groupId = :groupId ORDER BY role DESC, joinTime ASC")
    suspend fun getMembers(groupId: Long): List<GroupMemberEntity>

    @Query("SELECT * FROM t_group_member WHERE groupId = :groupId ORDER BY role DESC, joinTime ASC")
    fun observeMembers(groupId: Long): Flow<List<GroupMemberEntity>>

    @Query("SELECT * FROM t_group_member WHERE groupId = :groupId AND role >= :minRole ORDER BY role DESC")
    suspend fun getMembersByRole(groupId: Long, minRole: Int): List<GroupMemberEntity>

    @Query("SELECT * FROM t_group_member WHERE groupId = :groupId AND userId = :userId LIMIT 1")
    suspend fun getMember(groupId: Long, userId: Long): GroupMemberEntity?

    @Query("SELECT COUNT(*) FROM t_group_member WHERE groupId = :groupId")
    suspend fun getMemberCount(groupId: Long): Int

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertMember(member: GroupMemberEntity)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertMembers(members: List<GroupMemberEntity>)

    @Query("UPDATE t_group_member SET nickname = :nickname WHERE id = :id")
    suspend fun setMemberNickname(id: Long, nickname: String?)

    @Query("UPDATE t_group_member SET role = :role WHERE id = :id")
    suspend fun setMemberRole(id: Long, role: Int)

    @Query("UPDATE t_group_member SET isMuted = :isMuted WHERE id = :id")
    suspend fun setMemberMuted(id: Long, isMuted: Boolean)

    @Query("DELETE FROM t_group_member WHERE id = :id")
    suspend fun deleteMember(id: Long)

    @Query("DELETE FROM t_group_member WHERE groupId = :groupId AND userId = :userId")
    suspend fun deleteMemberByUserId(groupId: Long, userId: Long)

    @Query("DELETE FROM t_group_member WHERE groupId = :groupId")
    suspend fun deleteMembersByGroup(groupId: Long)

    // ========== 群申请 ==========

    @Query("SELECT * FROM t_group_request WHERE groupId = :groupId ORDER BY createTime DESC")
    suspend fun getRequests(groupId: Long): List<GroupRequestEntity>

    @Query("SELECT * FROM t_group_request WHERE groupId = :groupId AND status = 0 ORDER BY createTime DESC")
    suspend fun getPendingRequests(groupId: Long): List<GroupRequestEntity>

    @Query("SELECT * FROM t_group_request WHERE groupId = :groupId AND status = 0 ORDER BY createTime DESC")
    fun observePendingRequests(groupId: Long): Flow<List<GroupRequestEntity>>

    @Query("SELECT COUNT(*) FROM t_group_request WHERE groupId = :groupId AND status = 0")
    fun observePendingRequestCount(groupId: Long): Flow<Int>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertRequest(request: GroupRequestEntity)

    @Query("UPDATE t_group_request SET status = :status, handleTime = :handleTime WHERE id = :id")
    suspend fun updateRequestStatus(id: Long, status: Int, handleTime: Long)

    @Query("DELETE FROM t_group_request WHERE id = :id")
    suspend fun deleteRequest(id: Long)

    // ========== 事务操作 ==========

    @Transaction
    suspend fun insertGroupWithMembers(
        group: GroupEntity,
        members: List<GroupMemberEntity>
    ) {
        insert(group)
        insertMembers(members)
    }

    @Transaction
    suspend fun deleteGroupWithMembers(groupId: Long) {
        deleteMembersByGroup(groupId)
        deleteById(groupId)
    }
}
