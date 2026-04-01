package com.chat.app.ui.contacts

import android.app.Application
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import com.chat.app.common.base.BaseViewModel
import com.chat.app.common.network.NetworkResult
import com.chat.app.data.local.entity.GroupEntity
import com.chat.app.data.local.entity.GroupMemberEntity
import com.chat.app.data.repository.FriendRepository
import com.chat.app.data.repository.GroupRepository
import com.chat.app.manager.UserManager
import dagger.hilt.android.lifecycle.HiltViewModel
import javax.inject.Inject

/**
 * 创建群组ViewModel
 */
@HiltViewModel
class CreateGroupViewModel @Inject constructor(
    application: Application,
    private val friendRepository: FriendRepository,
    private val groupRepository: GroupRepository,
    private val userManager: UserManager
) : BaseViewModel(application) {

    var uiState by mutableStateOf(CreateGroupUiState())
        private set

    private val currentUserId: Long?
        get() = userManager.userId

    init {
        loadFriends()
    }

    /**
     * 加载好友列表
     */
    private fun loadFriends() {
        currentUserId?.let { userId ->
            launch {
                val friends = friendRepository.getFriends(userId)
                uiState = uiState.copy(friends = friends)
            }
        }
    }

    /**
     * 更新群名称
     */
    fun updateGroupName(name: String) {
        uiState = uiState.copy(groupName = name)
    }

    /**
     * 切换选择状态
     */
    fun toggleSelect(friendId: Long) {
        val selectedIds = uiState.selectedIds.toMutableSet()
        if (friendId in selectedIds) {
            selectedIds.remove(friendId)
        } else {
            selectedIds.add(friendId)
        }
        uiState = uiState.copy(selectedIds = selectedIds)
    }

    /**
     * 创建群组
     */
    fun createGroup(onSuccess: () -> Unit) {
        if (uiState.groupName.isBlank() || uiState.selectedIds.isEmpty()) {
            return
        }

        launchWithLoading {
            when (val result = groupRepository.createGroup(
                name = uiState.groupName,
                memberIds = uiState.selectedIds.toList()
            )) {
                is NetworkResult.Success -> {
                    val group = result.data
                    // 保存群组到本地
                    groupRepository.saveGroup(
                        GroupEntity(
                            id = group.id,
                            groupId = group.groupId,
                            name = group.name,
                            avatar = group.avatar,
                            ownerId = group.ownerId,
                            notice = group.notice,
                            memberCount = group.memberCount,
                            maxMembers = group.maxMembers,
                            status = group.status,
                            joinType = group.joinType,
                            muteAll = group.muteAll,
                            createTime = group.createTime,
                            ownerName = group.ownerInfo?.nickname,
                            ownerAvatar = group.ownerInfo?.avatar
                        )
                    )
                    showToast("群聊创建成功")
                    onSuccess()
                }
                is NetworkResult.Error -> {
                    uiState = uiState.copy(error = result.message)
                }
                is NetworkResult.Exception -> {
                    uiState = uiState.copy(error = result.throwable.message ?: "网络错误")
                }
            }
        }
    }

    /**
     * 清除错误
     */
    fun clearError() {
        uiState = uiState.copy(error = null)
    }
}
