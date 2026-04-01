package com.chat.app.ui.contacts

import android.app.Application
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.viewModelScope
import com.chat.app.common.base.BaseViewModel
import com.chat.app.common.network.NetworkResult
import com.chat.app.data.local.entity.FriendEntity
import com.chat.app.data.local.entity.FriendRequestEntity
import com.chat.app.data.local.entity.GroupEntity
import com.chat.app.data.repository.FriendRepository
import com.chat.app.data.repository.GroupRepository
import com.chat.app.manager.UserManager
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch
import javax.inject.Inject

/**
 * 通讯录状态
 */
data class ContactsUiState(
    val isLoading: Boolean = false,
    val friends: List<FriendEntity> = emptyList(),
    val groups: List<GroupEntity> = emptyList(),
    val pendingRequests: List<FriendRequestEntity> = emptyList(),
    val pendingRequestCount: Int = 0,
    val searchKeyword: String = "",
    val searchResults: List<FriendEntity> = emptyList(),
    val isSearching: Boolean = false,
    val selectedTab: ContactsTab = ContactsTab.FRIENDS,
    val error: String? = null
)

/**
 * 通讯录Tab
 */
enum class ContactsTab {
    FRIENDS,    // 好友
    GROUPS      // 群组
}

/**
 * 通讯录ViewModel
 */
@HiltViewModel
class ContactsViewModel @Inject constructor(
    application: Application,
    private val friendRepository: FriendRepository,
    private val groupRepository: GroupRepository,
    private val userManager: UserManager
) : BaseViewModel(application) {

    // UI状态
    var uiState by mutableStateOf(ContactsUiState())
        private set

    // 当前用户ID
    private val currentUserId: Long?
        get() = userManager.userId

    init {
        loadData()
    }

    /**
     * 加载数据
     */
    private fun loadData() {
        loadFriends()
        loadGroups()
        loadPendingRequests()
    }

    /**
     * 加载好友列表
     */
    private fun loadFriends() {
        currentUserId?.let { userId ->
            friendRepository.observeFriends(userId)
                .catch { e -> 
                    uiState = uiState.copy(error = e.message)
                }
                .collectIn { friends ->
                    uiState = uiState.copy(friends = friends)
                }
        }
    }

    /**
     * 加载群组列表
     */
    private fun loadGroups() {
        groupRepository.observeGroups()
            .catch { e ->
                uiState = uiState.copy(error = e.message)
            }
            .collectIn { groups ->
                uiState = uiState.copy(groups = groups)
            }
    }

    /**
     * 加载待处理的好友申请
     */
    private fun loadPendingRequests() {
        currentUserId?.let { userId ->
            friendRepository.observePendingRequestCount(userId)
                .catch { e -> 
                    // 忽略错误
                }
                .collectIn { count ->
                    uiState = uiState.copy(pendingRequestCount = count)
                }

            friendRepository.observePendingRequests(userId)
                .catch { e -> 
                    // 忽略错误
                }
                .collectIn { requests ->
                    uiState = uiState.copy(pendingRequests = requests)
                }
        }
    }

    /**
     * 刷新数据
     */
    fun refresh() {
        launchWithLoading {
            refreshFriends()
            refreshGroups()
        }
    }

    /**
     * 刷新好友列表
     */
    private suspend fun refreshFriends() {
        when (val result = friendRepository.fetchFriendList()) {
            is NetworkResult.Success -> {
                val friends = result.data.map { it.toEntity() }
                friendRepository.saveFriends(friends)
            }
            is NetworkResult.Error -> {
                uiState = uiState.copy(error = result.message)
            }
            else -> {}
        }
    }

    /**
     * 刷新群组列表
     */
    private suspend fun refreshGroups() {
        when (val result = groupRepository.fetchGroupList()) {
            is NetworkResult.Success -> {
                val groups = result.data.map { it.toEntity() }
                groupRepository.saveGroups(groups)
            }
            is NetworkResult.Error -> {
                uiState = uiState.copy(error = result.message)
            }
            else -> {}
        }
    }

    /**
     * 切换Tab
     */
    fun selectTab(tab: ContactsTab) {
        uiState = uiState.copy(selectedTab = tab)
    }

    /**
     * 搜索
     */
    fun search(keyword: String) {
        uiState = uiState.copy(searchKeyword = keyword)
        
        if (keyword.isBlank()) {
            uiState = uiState.copy(searchResults = emptyList(), isSearching = false)
            return
        }

        currentUserId?.let { userId ->
            launch {
                uiState = uiState.copy(isSearching = true)
                val results = when (uiState.selectedTab) {
                    ContactsTab.FRIENDS -> friendRepository.searchFriends(userId, keyword)
                    ContactsTab.GROUPS -> groupRepository.searchGroups(keyword)
                }
                uiState = uiState.copy(
                    searchResults = results as List<FriendEntity>,
                    isSearching = false
                )
            }
        }
    }

    /**
     * 清除搜索
     */
    fun clearSearch() {
        uiState = uiState.copy(
            searchKeyword = "",
            searchResults = emptyList(),
            isSearching = false
        )
    }

    /**
     * 接受好友申请
     */
    fun acceptFriendRequest(requestId: Long) {
        launch {
            when (val result = friendRepository.handleFriendRequest(requestId, true)) {
                is NetworkResult.Success -> {
                    friendRepository.updateRequestStatus(requestId, 1, System.currentTimeMillis())
                }
                is NetworkResult.Error -> {
                    uiState = uiState.copy(error = result.message)
                }
                else -> {}
            }
        }
    }

    /**
     * 拒绝好友申请
     */
    fun rejectFriendRequest(requestId: Long) {
        launch {
            when (val result = friendRepository.handleFriendRequest(requestId, false)) {
                is NetworkResult.Success -> {
                    friendRepository.updateRequestStatus(requestId, 2, System.currentTimeMillis())
                }
                is NetworkResult.Error -> {
                    uiState = uiState.copy(error = result.message)
                }
                else -> {}
            }
        }
    }

    /**
     * 删除好友
     */
    fun deleteFriend(friendId: Long) {
        launchWithLoading {
            when (val result = friendRepository.deleteFriendFromServer(friendId)) {
                is NetworkResult.Success -> {
                    currentUserId?.let { userId ->
                        friendRepository.deleteFriend(userId, friendId)
                    }
                }
                is NetworkResult.Error -> {
                    uiState = uiState.copy(error = result.message)
                }
                else -> {}
            }
        }
    }

    /**
     * 设置星标好友
     */
    fun setFriendStar(id: Long, isStar: Boolean) {
        launch {
            friendRepository.setFriendStar(id, isStar)
        }
    }

    /**
     * 清除错误
     */
    fun clearError() {
        uiState = uiState.copy(error = null)
    }
}

// ========== 扩展函数 ==========

/**
 * Friend模型转Entity
 */
private fun com.chat.app.data.model.Friend.toEntity(): FriendEntity {
    return FriendEntity(
        id = id,
        userId = userId,
        friendId = friendId,
        nickname = nickname,
        remark = remark,
        groupId = groupId,
        groupName = groupName,
        isStar = isStar,
        isBlacklist = isBlacklist,
        createTime = createTime,
        friendName = friendInfo?.nickname,
        friendAvatar = friendInfo?.avatar,
        friendStatus = friendInfo?.status ?: 0
    )
}

/**
 * Group模型转Entity
 */
private fun com.chat.app.data.model.Group.toEntity(): GroupEntity {
    return GroupEntity(
        id = id,
        groupId = groupId,
        name = name,
        avatar = avatar,
        ownerId = ownerId,
        notice = notice,
        memberCount = memberCount,
        maxMembers = maxMembers,
        status = status,
        joinType = joinType,
        muteAll = muteAll,
        createTime = createTime,
        ownerName = ownerInfo?.nickname,
        ownerAvatar = ownerInfo?.avatar
    )
}
