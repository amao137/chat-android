package com.chat.app.data.repository

import com.chat.app.common.network.*
import com.chat.app.data.local.dao.GroupDao
import com.chat.app.data.local.entity.GroupEntity
import com.chat.app.data.local.entity.GroupMemberEntity
import com.chat.app.data.local.entity.GroupRequestEntity
import com.chat.app.data.model.Group
import com.chat.app.data.model.GroupMember
import com.chat.app.data.model.GroupRequest
import kotlinx.coroutines.flow.Flow
import javax.inject.Inject
import javax.inject.Singleton

/**
 * 群组仓库接口
 */
interface GroupRepository {

    // ========== 群组列表 ==========

    suspend fun getGroups(): List<GroupEntity>
    fun observeGroups(): Flow<List<GroupEntity>>
    suspend fun getGroup(id: Long): GroupEntity?
    suspend fun getGroupByServerId(groupId: Long): GroupEntity?
    fun observeGroupByServerId(groupId: Long): Flow<GroupEntity?>

    // ========== 搜索 ==========

    suspend fun searchGroups(keyword: String): List<GroupEntity>

    // ========== 群组操作 ==========

    suspend fun saveGroup(group: GroupEntity): Long
    suspend fun saveGroups(groups: List<GroupEntity>)
    suspend fun deleteGroup(id: Long)
    suspend fun updateGroupName(id: Long, name: String)
    suspend fun updateGroupAvatar(id: Long, avatar: String?)
    suspend fun updateGroupNotice(id: Long, notice: String?)
    suspend fun updateMemberCount(id: Long, count: Int)
    suspend fun updateMuteAll(id: Long, muteAll: Boolean)
    suspend fun updateGroupStatus(id: Long, status: Int)

    // ========== 群成员 ==========

    suspend fun getMembers(groupId: Long): List<GroupMemberEntity>
    fun observeMembers(groupId: Long): Flow<List<GroupMemberEntity>>
    suspend fun getMember(groupId: Long, userId: Long): GroupMemberEntity?
    suspend fun getMemberCount(groupId: Long): Int
    suspend fun saveMember(member: GroupMemberEntity)
    suspend fun saveMembers(members: List<GroupMemberEntity>)
    suspend fun updateMemberNickname(id: Long, nickname: String?)
    suspend fun updateMemberRole(id: Long, role: Int)
    suspend fun updateMemberMuted(id: Long, isMuted: Boolean)
    suspend fun deleteMember(groupId: Long, userId: Long)
    suspend fun deleteMembersByGroup(groupId: Long)

    // ========== 群申请 ==========

    suspend fun getRequests(groupId: Long): List<GroupRequestEntity>
    suspend fun getPendingRequests(groupId: Long): List<GroupRequestEntity>
    fun observePendingRequests(groupId: Long): Flow<List<GroupRequestEntity>>
    fun observePendingRequestCount(groupId: Long): Flow<Int>
    suspend fun saveRequest(request: GroupRequestEntity)
    suspend fun updateRequestStatus(id: Long, status: Int, handleTime: Long)

    // ========== 网络请求 ==========

    suspend fun fetchGroupList(): NetworkResult<List<Group>>
    suspend fun fetchGroupInfo(groupId: Long): NetworkResult<Group>
    suspend fun createGroup(name: String, memberIds: List<Long>?): NetworkResult<Group>
    suspend fun dismissGroup(groupId: Long): NetworkResult<Unit>
    suspend fun quitGroup(groupId: Long): NetworkResult<Unit>
    suspend fun fetchGroupMembers(groupId: Long): NetworkResult<List<GroupMember>>
    suspend fun inviteMembers(groupId: Long, userIds: List<Long>): NetworkResult<Unit>
    suspend fun removeMembers(groupId: Long, userIds: List<Long>): NetworkResult<Unit>
    suspend fun joinGroup(groupId: Long, message: String?): NetworkResult<Unit>
    suspend fun handleGroupRequest(requestId: Long, accept: Boolean): NetworkResult<Unit>
}

/**
 * 群组仓库实现
 */
@Singleton
class GroupRepositoryImpl @Inject constructor(
    private val groupApi: GroupApi,
    private val groupDao: GroupDao
) : GroupRepository {

    // ========== 群组列表 ==========

    override suspend fun getGroups(): List<GroupEntity> {
        return groupDao.getGroups()
    }

    override fun observeGroups(): Flow<List<GroupEntity>> {
        return groupDao.observeGroups()
    }

    override suspend fun getGroup(id: Long): GroupEntity? {
        return groupDao.getById(id)
    }

    override suspend fun getGroupByServerId(groupId: Long): GroupEntity? {
        return groupDao.getByServerId(groupId)
    }

    override fun observeGroupByServerId(groupId: Long): Flow<GroupEntity?> {
        return groupDao.observeByServerId(groupId)
    }

    // ========== 搜索 ==========

    override suspend fun searchGroups(keyword: String): List<GroupEntity> {
        return groupDao.searchGroups(keyword)
    }

    // ========== 群组操作 ==========

    override suspend fun saveGroup(group: GroupEntity): Long {
        return groupDao.insert(group)
    }

    override suspend fun saveGroups(groups: List<GroupEntity>) {
        groupDao.insertAll(groups)
    }

    override suspend fun deleteGroup(id: Long) {
        groupDao.deleteGroupWithMembers(id)
    }

    override suspend fun updateGroupName(id: Long, name: String) {
        groupDao.setName(id, name)
    }

    override suspend fun updateGroupAvatar(id: Long, avatar: String?) {
        groupDao.setAvatar(id, avatar)
    }

    override suspend fun updateGroupNotice(id: Long, notice: String?) {
        groupDao.setNotice(id, notice)
    }

    override suspend fun updateMemberCount(id: Long, count: Int) {
        groupDao.setMemberCount(id, count)
    }

    override suspend fun updateMuteAll(id: Long, muteAll: Boolean) {
        groupDao.setMuteAll(id, muteAll)
    }

    override suspend fun updateGroupStatus(id: Long, status: Int) {
        groupDao.setStatus(id, status)
    }

    // ========== 群成员 ==========

    override suspend fun getMembers(groupId: Long): List<GroupMemberEntity> {
        return groupDao.getMembers(groupId)
    }

    override fun observeMembers(groupId: Long): Flow<List<GroupMemberEntity>> {
        return groupDao.observeMembers(groupId)
    }

    override suspend fun getMember(groupId: Long, userId: Long): GroupMemberEntity? {
        return groupDao.getMember(groupId, userId)
    }

    override suspend fun getMemberCount(groupId: Long): Int {
        return groupDao.getMemberCount(groupId)
    }

    override suspend fun saveMember(member: GroupMemberEntity) {
        groupDao.insertMember(member)
    }

    override suspend fun saveMembers(members: List<GroupMemberEntity>) {
        groupDao.insertMembers(members)
    }

    override suspend fun updateMemberNickname(id: Long, nickname: String?) {
        groupDao.setMemberNickname(id, nickname)
    }

    override suspend fun updateMemberRole(id: Long, role: Int) {
        groupDao.setMemberRole(id, role)
    }

    override suspend fun updateMemberMuted(id: Long, isMuted: Boolean) {
        groupDao.setMemberMuted(id, isMuted)
    }

    override suspend fun deleteMember(groupId: Long, userId: Long) {
        groupDao.deleteMemberByUserId(groupId, userId)
    }

    override suspend fun deleteMembersByGroup(groupId: Long) {
        groupDao.deleteMembersByGroup(groupId)
    }

    // ========== 群申请 ==========

    override suspend fun getRequests(groupId: Long): List<GroupRequestEntity> {
        return groupDao.getRequests(groupId)
    }

    override suspend fun getPendingRequests(groupId: Long): List<GroupRequestEntity> {
        return groupDao.getPendingRequests(groupId)
    }

    override fun observePendingRequests(groupId: Long): Flow<List<GroupRequestEntity>> {
        return groupDao.observePendingRequests(groupId)
    }

    override fun observePendingRequestCount(groupId: Long): Flow<Int> {
        return groupDao.observePendingRequestCount(groupId)
    }

    override suspend fun saveRequest(request: GroupRequestEntity) {
        groupDao.insertRequest(request)
    }

    override suspend fun updateRequestStatus(id: Long, status: Int, handleTime: Long) {
        groupDao.updateRequestStatus(id, status, handleTime)
    }

    // ========== 网络请求 ==========

    override suspend fun fetchGroupList(): NetworkResult<List<Group>> {
        return safeApiCall { groupApi.getGroupList() }
    }

    override suspend fun fetchGroupInfo(groupId: Long): NetworkResult<Group> {
        return safeApiCall { groupApi.getGroupInfo(groupId) }
    }

    override suspend fun createGroup(name: String, memberIds: List<Long>?): NetworkResult<Group> {
        return safeApiCall { groupApi.createGroup(CreateGroupRequest(name, memberIds)) }
    }

    override suspend fun dismissGroup(groupId: Long): NetworkResult<Unit> {
        return safeApiCall { groupApi.dismissGroup(groupId) }
    }

    override suspend fun quitGroup(groupId: Long): NetworkResult<Unit> {
        return safeApiCall { groupApi.quitGroup(groupId) }
    }

    override suspend fun fetchGroupMembers(groupId: Long): NetworkResult<List<GroupMember>> {
        return safeApiCall { groupApi.getGroupMembers(groupId) }
    }

    override suspend fun inviteMembers(groupId: Long, userIds: List<Long>): NetworkResult<Unit> {
        return safeApiCall { groupApi.inviteMembers(InviteMembersRequest(groupId, userIds)) }
    }

    override suspend fun removeMembers(groupId: Long, userIds: List<Long>): NetworkResult<Unit> {
        return safeApiCall { groupApi.removeMembers(RemoveMembersRequest(groupId, userIds)) }
    }

    override suspend fun joinGroup(groupId: Long, message: String?): NetworkResult<Unit> {
        return safeApiCall { groupApi.joinGroupRequest(JoinGroupRequest(groupId, message)) }
    }

    override suspend fun handleGroupRequest(requestId: Long, accept: Boolean): NetworkResult<Unit> {
        return safeApiCall { groupApi.handleGroupRequest(HandleGroupRequest(requestId, accept)) }
    }
}
