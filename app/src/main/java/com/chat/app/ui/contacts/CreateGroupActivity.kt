package com.chat.app.ui.contacts

import android.content.Context
import android.content.Intent
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.viewModels
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.chat.app.data.local.entity.FriendEntity
import com.chat.app.ui.components.AppAvatar
import com.chat.app.ui.components.PrimaryButton
import com.chat.app.ui.theme.ChatAppTheme
import dagger.hilt.android.AndroidEntryPoint

@AndroidEntryPoint
class CreateGroupActivity : ComponentActivity() {

    private val viewModel: CreateGroupViewModel by viewModels()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent {
            ChatAppTheme {
                CreateGroupScreen(
                    viewModel = viewModel,
                    onBackClick = { finish() },
                    onSuccess = { finish() }
                )
            }
        }
    }

    companion object {
        fun start(context: Context) {
            context.startActivity(Intent(context, CreateGroupActivity::class.java))
        }
    }
}

/**
 * 创建群组状态
 */
data class CreateGroupUiState(
    val groupName: String = "",
    val friends: List<FriendEntity> = emptyList(),
    val selectedIds: Set<Long> = emptySet(),
    val isCreating: Boolean = false,
    val error: String? = null
)

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun CreateGroupScreen(
    viewModel: CreateGroupViewModel,
    onBackClick: () -> Unit,
    onSuccess: () -> Unit
) {
    val uiState = viewModel.uiState

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("创建群聊") },
                navigationIcon = {
                    IconButton(onClick = onBackClick) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "返回")
                    }
                },
                actions = {
                    TextButton(
                        onClick = { viewModel.createGroup(onSuccess) },
                        enabled = uiState.groupName.isNotBlank() && uiState.selectedIds.isNotEmpty() && !uiState.isCreating
                    ) {
                        if (uiState.isCreating) {
                            CircularProgressIndicator(
                                modifier = Modifier.size(16.dp),
                                strokeWidth = 2.dp
                            )
                        } else {
                            Text("创建")
                        }
                    }
                }
            )
        }
    ) { padding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
        ) {
            // 群名称输入
            OutlinedTextField(
                value = uiState.groupName,
                onValueChange = { viewModel.updateGroupName(it) },
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(16.dp),
                placeholder = { Text("请输入群名称") },
                singleLine = true,
                leadingIcon = {
                    Icon(Icons.Default.Group, contentDescription = null)
                }
            )

            // 已选择成员
            if (uiState.selectedIds.isNotEmpty()) {
                Card(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp)
                ) {
                    Column(
                        modifier = Modifier.padding(12.dp)
                    ) {
                        Text(
                            text = "已选择 ${uiState.selectedIds.size} 人",
                            style = MaterialTheme.typography.labelMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                        Spacer(Modifier.height(8.dp))
                        Row(
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            uiState.friends
                                .filter { it.friendId in uiState.selectedIds }
                                .take(5)
                                .forEach { friend ->
                                    AppAvatar(
                                        url = friend.friendAvatar,
                                        size = 36.dp
                                    )
                                }
                            if (uiState.selectedIds.size > 5) {
                                Box(
                                    modifier = Modifier.size(36.dp),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Text(
                                        "+${uiState.selectedIds.size - 5}",
                                        style = MaterialTheme.typography.labelSmall
                                    )
                                }
                            }
                        }
                    }
                }
                Spacer(Modifier.height(8.dp))
            }

            // 好友列表
            Text(
                text = "选择群成员",
                style = MaterialTheme.typography.labelMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                modifier = Modifier.padding(horizontal = 16.dp, vertical = 8.dp)
            )

            LazyColumn {
                items(uiState.friends) { friend ->
                    FriendSelectItem(
                        friend = friend,
                        isSelected = friend.friendId in uiState.selectedIds,
                        onClick = { viewModel.toggleSelect(friend.friendId) }
                    )
                }
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun FriendSelectItem(
    friend: FriendEntity,
    isSelected: Boolean,
    onClick: () -> Unit
) {
    ListItem(
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onClick),
        leadingContent = {
            AppAvatar(
                url = friend.friendAvatar,
                size = 40.dp
            )
        },
        headlineContent = {
            Text(friend.getDisplayName())
        },
        trailingContent = {
            Checkbox(
                checked = isSelected,
                onCheckedChange = { onClick() }
            )
        }
    )
}
