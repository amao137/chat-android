package com.chat.app.ui.contacts

import android.content.Context
import android.content.Intent
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.viewModels
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.ChevronRight
import androidx.compose.material.icons.filled.Block
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.Female
import androidx.compose.material.icons.filled.Male
import androidx.compose.material.icons.filled.Star
import androidx.compose.material.icons.outlined.StarBorder
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.chat.app.ui.components.AppAvatar
import com.chat.app.ui.components.PrimaryButton
import com.chat.app.ui.theme.ChatAppTheme
import dagger.hilt.android.AndroidEntryPoint

@AndroidEntryPoint
class FriendProfileActivity : ComponentActivity() {

    private val viewModel: FriendProfileViewModel by viewModels()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        
        val friendId = intent.getLongExtra(EXTRA_FRIEND_ID, 0)
        val friendName = intent.getStringExtra(EXTRA_FRIEND_NAME) ?: ""
        val friendAvatar = intent.getStringExtra(EXTRA_FRIEND_AVATAR)
        
        viewModel.init(friendId, friendName, friendAvatar)
        
        setContent {
            ChatAppTheme {
                FriendProfileScreen(
                    viewModel = viewModel,
                    onBackClick = { finish() },
                    onSendMessage = { /* TODO: 跳转到聊天 */ },
                    onDeleteFriend = { viewModel.deleteFriend(); finish() }
                )
            }
        }
    }

    companion object {
        private const val EXTRA_FRIEND_ID = "friend_id"
        private const val EXTRA_FRIEND_NAME = "friend_name"
        private const val EXTRA_FRIEND_AVATAR = "friend_avatar"

        fun start(context: Context, friendId: Long, name: String, avatar: String?) {
            context.startActivity(
                Intent(context, FriendProfileActivity::class.java).apply {
                    putExtra(EXTRA_FRIEND_ID, friendId)
                    putExtra(EXTRA_FRIEND_NAME, name)
                    putExtra(EXTRA_FRIEND_AVATAR, avatar)
                }
            )
        }
    }
}

/**
 * 好友详情状态
 */
data class FriendProfileUiState(
    val friendId: Long = 0,
    val name: String = "",
    val avatar: String? = null,
    val nickname: String? = null,
    val signature: String? = null,
    val gender: Int = 0,
    val isStar: Boolean = false,
    val isBlacklist: Boolean = false,
    val isLoading: Boolean = false,
    val showDeleteDialog: Boolean = false,
    val error: String? = null
)

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun FriendProfileScreen(
    viewModel: FriendProfileViewModel,
    onBackClick: () -> Unit,
    onSendMessage: () -> Unit,
    onDeleteFriend: () -> Unit
) {
    val uiState = viewModel.uiState

    // 删除确认对话框
    if (uiState.showDeleteDialog) {
        AlertDialog(
            onDismissRequest = { viewModel.hideDeleteDialog() },
            title = { Text("删除好友") },
            text = { Text("确定要删除好友 ${uiState.name} 吗？") },
            confirmButton = {
                TextButton(onClick = onDeleteFriend) {
                    Text("删除", color = MaterialTheme.colorScheme.error)
                }
            },
            dismissButton = {
                TextButton(onClick = { viewModel.hideDeleteDialog() }) {
                    Text("取消")
                }
            }
        )
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("好友详情") },
                navigationIcon = {
                    IconButton(onClick = onBackClick) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "返回")
                    }
                },
                actions = {
                    IconButton(onClick = { viewModel.showDeleteDialog() }) {
                        Icon(Icons.Filled.Delete, contentDescription = "删除")
                    }
                }
            )
        }
    ) { padding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .verticalScroll(rememberScrollState())
        ) {
            // 用户信息卡片
            UserProfileCard(
                name = uiState.name,
                avatar = uiState.avatar,
                nickname = uiState.nickname,
                signature = uiState.signature,
                gender = uiState.gender
            )

            Spacer(Modifier.height(8.dp))

            // 操作菜单
            ProfileMenuItems(
                isStar = uiState.isStar,
                isBlacklist = uiState.isBlacklist,
                onSetRemark = { /* TODO: 设置备注 */ },
                onToggleStar = { viewModel.toggleStar() },
                onToggleBlacklist = { viewModel.toggleBlacklist() }
            )

            Spacer(Modifier.weight(1f))

            // 底部按钮
            BottomButtons(
                isBlacklist = uiState.isBlacklist,
                onSendMessage = onSendMessage
            )
        }
    }
}

@Composable
fun UserProfileCard(
    name: String,
    avatar: String?,
    nickname: String?,
    signature: String?,
    gender: Int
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
            // 头像
            AppAvatar(
                url = avatar,
                size = 80.dp
            )

            Spacer(Modifier.height(12.dp))

            // 昵称
            Text(
                text = nickname ?: name,
                style = MaterialTheme.typography.titleLarge
            )

            // 备注
            if (nickname != null && nickname != name) {
                Text(
                    text = name,
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }

            // 性别
            if (gender > 0) {
                Spacer(Modifier.height(4.dp))
                Icon(
                    imageVector = if (gender == 1) Icons.Filled.Male else Icons.Filled.Female,
                    contentDescription = null,
                    tint = if (gender == 1) 
                        MaterialTheme.colorScheme.primary 
                    else 
                        MaterialTheme.colorScheme.error,
                    modifier = Modifier.size(20.dp)
                )
            }

            // 个性签名
            signature?.let {
                Spacer(Modifier.height(8.dp))
                Text(
                    text = it,
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }
    }
}

@Composable
fun ProfileMenuItems(
    isStar: Boolean,
    isBlacklist: Boolean,
    onSetRemark: () -> Unit,
    onToggleStar: () -> Unit,
    onToggleBlacklist: () -> Unit
) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp)
    ) {
        Column {
            MenuItem(
                icon = Icons.Filled.Edit,
                title = "设置备注",
                onClick = onSetRemark
            )
            HorizontalDivider()
            MenuItem(
                icon = if (isStar) Icons.Filled.Star else Icons.Outlined.StarBorder,
                title = if (isStar) "取消星标" else "设为星标",
                onClick = onToggleStar
            )
            HorizontalDivider()
            MenuItem(
                icon = if (isBlacklist) Icons.Filled.Check else Icons.Filled.Block,
                title = if (isBlacklist) "移出黑名单" else "加入黑名单",
                onClick = onToggleBlacklist,
                isDestructive = !isBlacklist
            )
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun MenuItem(
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    title: String,
    onClick: () -> Unit,
    isDestructive: Boolean = false
) {
    ListItem(
        modifier = Modifier.fillMaxWidth(),
        leadingContent = {
            Icon(
                imageVector = icon,
                contentDescription = null,
                tint = if (isDestructive) 
                    MaterialTheme.colorScheme.error 
                else 
                    MaterialTheme.colorScheme.onSurfaceVariant
            )
        },
        headlineContent = {
            Text(
                text = title,
                color = if (isDestructive) 
                    MaterialTheme.colorScheme.error 
                else 
                    MaterialTheme.colorScheme.onSurface
            )
        },
        trailingContent = {
            Icon(
                imageVector = Icons.AutoMirrored.Filled.ChevronRight,
                contentDescription = null,
                tint = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
    )
}

@Composable
fun BottomButtons(
    isBlacklist: Boolean,
    onSendMessage: () -> Unit
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(16.dp),
        horizontalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        if (!isBlacklist) {
            PrimaryButton(
                text = "发消息",
                onClick = onSendMessage,
                modifier = Modifier.weight(1f)
            )
        }
    }
}
