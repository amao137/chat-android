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
import androidx.compose.material.icons.automirrored.filled.ChevronRight
import androidx.compose.material.icons.automirrored.filled.ExitToApp
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.compose.ui.graphics.vector.ImageVector
import com.chat.app.data.local.entity.GroupEntity
import com.chat.app.data.local.entity.GroupMemberEntity
import com.chat.app.ui.components.AppAvatar
import com.chat.app.ui.components.PrimaryButton
import com.chat.app.ui.theme.ChatAppTheme
import dagger.hilt.android.AndroidEntryPoint

@AndroidEntryPoint
class GroupProfileActivity : ComponentActivity() {

    private val viewModel: GroupProfileViewModel by viewModels()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        
        val groupId = intent.getLongExtra(EXTRA_GROUP_ID, 0)
        val groupName = intent.getStringExtra(EXTRA_GROUP_NAME) ?: ""
        val groupAvatar = intent.getStringExtra(EXTRA_GROUP_AVATAR)
        
        viewModel.init(groupId, groupName, groupAvatar)
        
        setContent {
            ChatAppTheme {
                GroupProfileScreen(
                    viewModel = viewModel,
                    onBackClick = { finish() },
                    onSendMessage = { /* TODO: 跳转到群聊 */ }
                )
            }
        }
    }

    companion object {
        private const val EXTRA_GROUP_ID = "group_id"
        private const val EXTRA_GROUP_NAME = "group_name"
        private const val EXTRA_GROUP_AVATAR = "group_avatar"

        fun start(context: Context, groupId: Long, name: String, avatar: String?) {
            context.startActivity(
                Intent(context, GroupProfileActivity::class.java).apply {
                    putExtra(EXTRA_GROUP_ID, groupId)
                    putExtra(EXTRA_GROUP_NAME, name)
                    putExtra(EXTRA_GROUP_AVATAR, avatar)
                }
            )
        }
    }
}

/**
 * 群组详情状态
 */
data class GroupProfileUiState(
    val groupId: Long = 0,
    val name: String = "",
    val avatar: String? = null,
    val notice: String? = null,
    val memberCount: Int = 0,
    val members: List<GroupMemberEntity> = emptyList(),
    val myRole: Int = 0,  // 0普通成员 1管理员 2群主
    val isLoading: Boolean = false,
    val showQuitDialog: Boolean = false,
    val showDismissDialog: Boolean = false,
    val error: String? = null
)

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun GroupProfileScreen(
    viewModel: GroupProfileViewModel,
    onBackClick: () -> Unit,
    onSendMessage: () -> Unit
) {
    val uiState = viewModel.uiState

    // 退出群聊对话框
    if (uiState.showQuitDialog) {
        AlertDialog(
            onDismissRequest = { viewModel.hideQuitDialog() },
            title = { Text("退出群聊") },
            text = { Text("确定要退出群聊 ${uiState.name} 吗？") },
            confirmButton = {
                TextButton(onClick = { viewModel.quitGroup(); onBackClick() }) {
                    Text("退出", color = MaterialTheme.colorScheme.error)
                }
            },
            dismissButton = {
                TextButton(onClick = { viewModel.hideQuitDialog() }) {
                    Text("取消")
                }
            }
        )
    }

    // 解散群聊对话框
    if (uiState.showDismissDialog) {
        AlertDialog(
            onDismissRequest = { viewModel.hideDismissDialog() },
            title = { Text("解散群聊") },
            text = { Text("确定要解散群聊 ${uiState.name} 吗？此操作不可撤销。") },
            confirmButton = {
                TextButton(onClick = { viewModel.dismissGroup(); onBackClick() }) {
                    Text("解散", color = MaterialTheme.colorScheme.error)
                }
            },
            dismissButton = {
                TextButton(onClick = { viewModel.hideDismissDialog() }) {
                    Text("取消")
                }
            }
        )
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("群聊详情") },
                navigationIcon = {
                    IconButton(onClick = onBackClick) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "返回")
                    }
                }
            )
        }
    ) { padding ->
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
        ) {
            // 群信息卡片
            item {
                GroupInfoCard(
                    name = uiState.name,
                    avatar = uiState.avatar,
                    notice = uiState.notice,
                    memberCount = uiState.memberCount
                )
            }

            // 群成员
            item {
                Spacer(Modifier.height(8.dp))
                Card(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp)
                ) {
                    Column {
                        ListItem(
                            headlineContent = { Text("群成员 (${uiState.memberCount})") },
                            trailingContent = {
                                Icon(
                                    Icons.AutoMirrored.Filled.ChevronRight,
                                    contentDescription = "查看成员"
                                )
                            }
                        )
                    }
                }
            }

            // 成员列表
            items(uiState.members.take(10)) { member ->
                GroupMemberItem(member = member)
            }

            if (uiState.members.size > 10) {
                item {
                    TextButton(
                        onClick = { /* TODO: 查看全部成员 */ },
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Text("查看全部 ${uiState.memberCount} 位成员")
                    }
                }
            }

            // 操作菜单
            item {
                Spacer(Modifier.height(8.dp))
                GroupMenuItems(
                    myRole = uiState.myRole,
                    onQuit = { viewModel.showQuitDialog() },
                    onDismiss = { viewModel.showDismissDialog() }
                )
            }

            // 底部按钮
            item {
                Spacer(Modifier.height(16.dp))
                PrimaryButton(
                    text = "发送消息",
                    onClick = onSendMessage,
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp)
                )
                Spacer(Modifier.height(16.dp))
            }
        }
    }
}

@Composable
fun GroupInfoCard(
    name: String,
    avatar: String?,
    notice: String?,
    memberCount: Int
) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .padding(16.dp)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            AppAvatar(
                url = avatar,
                size = 80.dp
            )

            Spacer(Modifier.height(12.dp))

            Text(
                text = name,
                style = MaterialTheme.typography.titleLarge
            )

            Spacer(Modifier.height(4.dp))

            Text(
                text = "$memberCount 人",
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )

            notice?.let {
                Spacer(Modifier.height(12.dp))
                HorizontalDivider()
                Spacer(Modifier.height(12.dp))
                Text(
                    text = "群公告",
                    style = MaterialTheme.typography.labelMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                Spacer(Modifier.height(4.dp))
                Text(
                    text = it,
                    style = MaterialTheme.typography.bodySmall
                )
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun GroupMemberItem(member: GroupMemberEntity) {
    ListItem(
        modifier = Modifier.fillMaxWidth(),
        leadingContent = {
            AppAvatar(
                url = member.userAvatar,
                size = 40.dp
            )
        },
        headlineContent = {
            Text(member.getDisplayName())
        },
        trailingContent = {
            when (member.role) {
                2 -> Text(
                    "群主",
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.primary
                )
                1 -> Text(
                    "管理员",
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.secondary
                )
            }
        }
    )
}

@Composable
fun GroupMenuItems(
    myRole: Int,
    onQuit: () -> Unit,
    onDismiss: () -> Unit
) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp)
    ) {
        Column {
            MenuItem(
                icon = Icons.Default.Notifications,
                title = "消息免打扰",
                onClick = { /* TODO */ }
            )
            HorizontalDivider()
            MenuItem(
                icon = Icons.Default.PushPin,
                title = "置顶聊天",
                onClick = { /* TODO */ }
            )
            HorizontalDivider()
            MenuItem(
                icon = Icons.Default.Save,
                title = "保存到通讯录",
                onClick = { /* TODO */ }
            )
            HorizontalDivider()
            if (myRole == 2) {
                MenuItem(
                    icon = Icons.Default.Delete,
                    title = "解散群聊",
                    onClick = onDismiss,
                    isDestructive = true
                )
            } else {
                MenuItem(
                    icon = Icons.AutoMirrored.Filled.ExitToApp,
                    title = "退出群聊",
                    onClick = onQuit,
                    isDestructive = true
                )
            }
        }
    }
}

/**
 * 菜单项组件
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun MenuItem(
    icon: ImageVector,
    title: String,
    onClick: () -> Unit,
    isDestructive: Boolean = false
) {
    ListItem(
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onClick),
        leadingContent = {
            Icon(
                imageVector = icon,
                contentDescription = null,
                tint = if (isDestructive) MaterialTheme.colorScheme.error else MaterialTheme.colorScheme.onSurfaceVariant
            )
        },
        headlineContent = {
            Text(
                text = title,
                color = if (isDestructive) MaterialTheme.colorScheme.error else MaterialTheme.colorScheme.onSurface
            )
        }
    )
}
