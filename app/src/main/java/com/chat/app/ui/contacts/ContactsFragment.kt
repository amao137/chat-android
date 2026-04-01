package com.chat.app.ui.contacts

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.PersonAdd
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.Star
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.ViewCompositionStrategy
import androidx.compose.ui.unit.dp
import androidx.fragment.app.Fragment
import androidx.fragment.app.viewModels
import com.chat.app.data.local.entity.FriendEntity
import com.chat.app.data.local.entity.GroupEntity
import com.chat.app.ui.components.AppAvatar
import com.chat.app.ui.theme.ChatAppTheme
import dagger.hilt.android.AndroidEntryPoint

@AndroidEntryPoint
class ContactsFragment : Fragment() {

    private val viewModel: ContactsViewModel by viewModels()

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        return androidx.compose.ui.platform.ComposeView(requireContext()).apply {
            setViewCompositionStrategy(ViewCompositionStrategy.DisposeOnViewTreeLifecycleDestroyed)
            setContent {
                ChatAppTheme {
                    ContactsScreen(viewModel = viewModel)
                }
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ContactsScreen(
    viewModel: ContactsViewModel
) {
    val uiState = viewModel.uiState

    Scaffold(
        topBar = {
            ContactsTopBar(
                pendingRequestCount = uiState.pendingRequestCount,
                onSearchClick = { /* TODO: 搜索 */ },
                onAddClick = { /* TODO: 添加好友 */ }
            )
        }
    ) { padding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
        ) {
            // Tab栏
            ContactsTabRow(
                selectedTab = uiState.selectedTab,
                onTabSelected = { viewModel.selectTab(it) }
            )

            // 内容区域
            when (uiState.selectedTab) {
                ContactsTab.FRIENDS -> {
                    if (uiState.isSearching) {
                        FriendList(
                            friends = uiState.searchResults,
                            onItemClick = { /* TODO */ },
                            onItemLongClick = { /* TODO */ }
                        )
                    } else {
                        FriendList(
                            friends = uiState.friends,
                            onItemClick = { /* TODO */ },
                            onItemLongClick = { /* TODO */ }
                        )
                    }
                }
                ContactsTab.GROUPS -> {
                    GroupList(
                        groups = uiState.groups,
                        onItemClick = { /* TODO */ }
                    )
                }
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ContactsTopBar(
    pendingRequestCount: Int,
    onSearchClick: () -> Unit,
    onAddClick: () -> Unit
) {
    TopAppBar(
        title = { Text("通讯录") },
        actions = {
            BadgedBox(
                badge = {
                    if (pendingRequestCount > 0) {
                        Badge { Text(pendingRequestCount.toString()) }
                    }
                }
            ) {
                IconButton(onClick = onAddClick) {
                    Icon(
                        imageVector = Icons.Default.PersonAdd,
                        contentDescription = "新的朋友"
                    )
                }
            }
            IconButton(onClick = onSearchClick) {
                Icon(
                    imageVector = Icons.Default.Search,
                    contentDescription = "搜索"
                )
            }
        }
    )
}

@Composable
fun ContactsTabRow(
    selectedTab: ContactsTab,
    onTabSelected: (ContactsTab) -> Unit
) {
    TabRow(selectedTabIndex = selectedTab.ordinal) {
        Tab(
            selected = selectedTab == ContactsTab.FRIENDS,
            onClick = { onTabSelected(ContactsTab.FRIENDS) },
            text = { Text("好友") }
        )
        Tab(
            selected = selectedTab == ContactsTab.GROUPS,
            onClick = { onTabSelected(ContactsTab.GROUPS) },
            text = { Text("群组") }
        )
    }
}

@Composable
fun FriendList(
    friends: List<FriendEntity>,
    onItemClick: (FriendEntity) -> Unit,
    onItemLongClick: (FriendEntity) -> Unit
) {
    if (friends.isEmpty()) {
        EmptyContent(message = "暂无好友")
    } else {
        LazyColumn {
            items(friends) { friend ->
                FriendItem(
                    friend = friend,
                    onClick = { onItemClick(friend) },
                    onLongClick = { onItemLongClick(friend) }
                )
            }
        }
    }
}

@OptIn(ExperimentalFoundationApi::class, ExperimentalMaterial3Api::class)
@Composable
fun FriendItem(
    friend: FriendEntity,
    onClick: () -> Unit,
    onLongClick: () -> Unit
) {
    ListItem(
        modifier = Modifier
            .fillMaxWidth()
            .combinedClickable(
                onClick = onClick,
                onLongClick = onLongClick
            ),
        leadingContent = {
            AppAvatar(
                url = friend.friendAvatar,
                size = 48.dp
            )
        },
        headlineContent = {
            Text(
                text = friend.getDisplayName(),
                style = MaterialTheme.typography.bodyLarge
            )
        },
        supportingContent = {
            friend.remark?.let {
                Text(
                    text = it,
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        },
        trailingContent = {
            if (friend.isStar) {
                Icon(
                    imageVector = Icons.Default.Star,
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.primary,
                    modifier = Modifier.size(16.dp)
                )
            }
        }
    )
}

@Composable
fun GroupList(
    groups: List<GroupEntity>,
    onItemClick: (GroupEntity) -> Unit
) {
    if (groups.isEmpty()) {
        EmptyContent(message = "暂无群组")
    } else {
        LazyColumn {
            items(groups) { group ->
                GroupItem(
                    group = group,
                    onClick = { onItemClick(group) }
                )
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun GroupItem(
    group: GroupEntity,
    onClick: () -> Unit
) {
    ListItem(
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onClick),
        leadingContent = {
            AppAvatar(
                url = group.avatar,
                size = 48.dp
            )
        },
        headlineContent = {
            Text(
                text = group.name,
                style = MaterialTheme.typography.bodyLarge
            )
        },
        supportingContent = {
            Text(
                text = "${group.memberCount}人",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
    )
}

@Composable
fun EmptyContent(message: String) {
    Box(
        modifier = Modifier.fillMaxSize(),
        contentAlignment = Alignment.Center
    ) {
        Text(
            text = message,
            style = MaterialTheme.typography.bodyLarge,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
    }
}