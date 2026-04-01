package com.chat.app.data.repository

import com.chat.app.common.network.*
import com.chat.app.data.local.dao.FriendDao
import com.chat.app.data.local.entity.FriendEntity
import com.chat.app.data.local.entity.FriendGroupEntity
import com.chat.app.data.local.entity.FriendRequestEntity
import com.chat.app.data.model.Friend
import com.chat.app.data.model.FriendGroup
import com.chat.app.data.model.FriendRequest
import com.chat.app.data.model.UserInfo
import kotlinx.coroutines.flow.Flow
import javax.inject.Inject
import javax.inject.Singleton

/**
 * 好友仓库接口
 */
interface FriendRepository {

    // ========== 好友列表 ==========

    suspend fun getFriends(userId: Long): List<FriendEntity>
    fun observeFriends(userId: Long): Flow<List<FriendEntity>>
    suspend fun getFriend(id: Long): FriendEntity?
    suspend fun getFriendByFriendId(userId: Long, friendId: Long): FriendEntity?
    fun observeFriendByFriendId(userId: Long, friendId: Long): Flow<FriendEntity?>

    // ========== 分组查询 ==========

    suspend fun getFriendsByGroup(userId: Long, groupId: Long): List<FriendEntity>
    fun observeFriendsByGroup(userId: Long, groupId: Long): Flow<List<FriendEntity>>
    suspend fun getStarFriends(userId: Long): List<FriendEntity>
    fun observeStarFriends(userId: Long): Flow<List<FriendEntity>>

    // ========== 黑名单 ==========

    suspend fun getBlacklist(userId: Long): List<FriendEntity>
    fun observeBlacklist(userId: Long): Flow<List<FriendEntity>>

    // ========== 搜索 ==========

    suspend fun searchFriends(userId: Long, keyword: String): List<FriendEntity>

    // ========== 好友操作 ==========

    suspend fun saveFriend(friend: FriendEntity): Long
    suspend fun saveFriends(friends: List<FriendEntity>)
    suspend fun deleteFriend(userId: Long, friendId: Long)
    suspend fun setFriendNickname(id: Long, nickname: String?)
    suspend fun setFriendStar(id: Long, isStar: Boolean)
    suspend fun setFriendBlacklist(id: Long, isBlacklist: Boolean)
    suspend fun setFriendGroup(id: Long, groupId: Long?, groupName: String?)

    // ========== 好友申请 ==========

    suspend fun getReceivedRequests(userId: Long): List<FriendRequestEntity>
    fun observeReceivedRequests(userId: Long): Flow<List<FriendRequestEntity>>
    suspend fun getPendingRequests(userId: Long): List<FriendRequestEntity>
    fun observePendingRequests(userId: Long): Flow<List<FriendRequestEntity>>
    suspend fun getPendingRequestCount(userId: Long): Int
    fun observePendingRequestCount(userId: Long): Flow<Int>
    suspend fun saveFriendRequest(request: FriendRequestEntity)
    suspend fun updateRequestStatus(id: Long, status: Int, handleTime: Long)

    // ========== 好友分组 ==========

    suspend fun getFriendGroups(userId: Long): List<FriendGroupEntity>
    fun observeFriendGroups(userId: Long): Flow<List<FriendGroupEntity>>
    suspend fun saveFriendGroup(group: FriendGroupEntity): Long
    suspend fun deleteFriendGroup(id: Long)

    // ========== 网络请求 ==========

    suspend fun fetchFriendList(): NetworkResult<List<Friend>>
    suspend fun searchUser(keyword: String): NetworkResult<List<UserInfo>>
    suspend fun sendFriendRequest(toId: Long, message: String?): NetworkResult<Unit>
    suspend fun handleFriendRequest(requestId: Long, accept: Boolean): NetworkResult<Unit>
    suspend fun deleteFriendFromServer(friendId: Long): NetworkResult<Unit>
    suspend fun setFriendRemark(friendId: Long, nickname: String?): NetworkResult<Unit>
}

/**
 * 好友仓库实现
 */
@Singleton
class FriendRepositoryImpl @Inject constructor(
    private val friendApi: FriendApi,
    private val friendDao: FriendDao
) : FriendRepository {

    // ========== 好友列表 ==========

    override suspend fun getFriends(userId: Long): List<FriendEntity> {
        return friendDao.getFriends(userId)
    }

    override fun observeFriends(userId: Long): Flow<List<FriendEntity>> {
        return friendDao.observeFriends(userId)
    }

    override suspend fun getFriend(id: Long): FriendEntity? {
        return friendDao.getById(id)
    }

    override suspend fun getFriendByFriendId(userId: Long, friendId: Long): FriendEntity? {
        return friendDao.getByFriendId(userId, friendId)
    }

    override fun observeFriendByFriendId(userId: Long, friendId: Long): Flow<FriendEntity?> {
        return friendDao.observeByFriendId(userId, friendId)
    }

    // ========== 分组查询 ==========

    override suspend fun getFriendsByGroup(userId: Long, groupId: Long): List<FriendEntity> {
        return friendDao.getFriendsByGroup(userId, groupId)
    }

    override fun observeFriendsByGroup(userId: Long, groupId: Long): Flow<List<FriendEntity>> {
        return friendDao.observeFriendsByGroup(userId, groupId)
    }

    override suspend fun getStarFriends(userId: Long): List<FriendEntity> {
        return friendDao.getStarFriends(userId)
    }

    override fun observeStarFriends(userId: Long): Flow<List<FriendEntity>> {
        return friendDao.observeStarFriends(userId)
    }

    // ========== 黑名单 ==========

    override suspend fun getBlacklist(userId: Long): List<FriendEntity> {
        return friendDao.getBlacklist(userId)
    }

    override fun observeBlacklist(userId: Long): Flow<List<FriendEntity>> {
        return friendDao.observeBlacklist(userId)
    }

    // ========== 搜索 ==========

    override suspend fun searchFriends(userId: Long, keyword: String): List<FriendEntity> {
        return friendDao.searchFriends(userId, keyword)
    }

    // ========== 好友操作 ==========

    override suspend fun saveFriend(friend: FriendEntity): Long {
        return friendDao.insert(friend)
    }

    override suspend fun saveFriends(friends: List<FriendEntity>) {
        friendDao.insertAll(friends)
    }

    override suspend fun deleteFriend(userId: Long, friendId: Long) {
        friendDao.deleteByFriendId(userId, friendId)
    }

    override suspend fun setFriendNickname(id: Long, nickname: String?) {
        friendDao.setNickname(id, nickname)
    }

    override suspend fun setFriendStar(id: Long, isStar: Boolean) {
        friendDao.setStar(id, isStar)
    }

    override suspend fun setFriendBlacklist(id: Long, isBlacklist: Boolean) {
        friendDao.setBlacklist(id, isBlacklist)
    }

    override suspend fun setFriendGroup(id: Long, groupId: Long?, groupName: String?) {
        friendDao.setGroup(id, groupId, groupName)
    }

    // ========== 好友申请 ==========

    override suspend fun getReceivedRequests(userId: Long): List<FriendRequestEntity> {
        return friendDao.getReceivedRequests(userId)
    }

    override fun observeReceivedRequests(userId: Long): Flow<List<FriendRequestEntity>> {
        return friendDao.observeReceivedRequests(userId)
    }

    override suspend fun getPendingRequests(userId: Long): List<FriendRequestEntity> {
        return friendDao.getPendingRequests(userId)
    }

    override fun observePendingRequests(userId: Long): Flow<List<FriendRequestEntity>> {
        return friendDao.observePendingRequests(userId)
    }

    override suspend fun getPendingRequestCount(userId: Long): Int {
        return friendDao.getPendingRequestCount(userId)
    }

    override fun observePendingRequestCount(userId: Long): Flow<Int> {
        return friendDao.observePendingRequestCount(userId)
    }

    override suspend fun saveFriendRequest(request: FriendRequestEntity) {
        friendDao.insertRequest(request)
    }

    override suspend fun updateRequestStatus(id: Long, status: Int, handleTime: Long) {
        friendDao.updateRequestStatus(id, status, handleTime)
    }

    // ========== 好友分组 ==========

    override suspend fun getFriendGroups(userId: Long): List<FriendGroupEntity> {
        return friendDao.getGroups(userId)
    }

    override fun observeFriendGroups(userId: Long): Flow<List<FriendGroupEntity>> {
        return friendDao.observeGroups(userId)
    }

    override suspend fun saveFriendGroup(group: FriendGroupEntity): Long {
        return friendDao.insertGroup(group)
    }

    override suspend fun deleteFriendGroup(id: Long) {
        friendDao.deleteGroup(id)
    }

    // ========== 网络请求 ==========

    override suspend fun fetchFriendList(): NetworkResult<List<Friend>> {
        return safeApiCall { friendApi.getFriendList() }
    }

    override suspend fun searchUser(keyword: String): NetworkResult<List<UserInfo>> {
        return safeApiCall { friendApi.searchUser(keyword) }
    }

    override suspend fun sendFriendRequest(toId: Long, message: String?): NetworkResult<Unit> {
        return safeApiCall { friendApi.sendFriendRequest(SendFriendRequest(toId, message)) }
    }

    override suspend fun handleFriendRequest(requestId: Long, accept: Boolean): NetworkResult<Unit> {
        return safeApiCall { friendApi.handleFriendRequest(HandleFriendRequest(requestId, accept)) }
    }

    override suspend fun deleteFriendFromServer(friendId: Long): NetworkResult<Unit> {
        return safeApiCall { friendApi.deleteFriend(friendId) }
    }

    override suspend fun setFriendRemark(friendId: Long, nickname: String?): NetworkResult<Unit> {
        return safeApiCall { friendApi.setFriendRemark(SetFriendRemarkRequest(friendId, nickname)) }
    }
}
