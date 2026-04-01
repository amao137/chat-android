package com.chat.app.ui.message

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.combinedClickable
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
import androidx.compose.ui.platform.ViewCompositionStrategy
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.fragment.app.Fragment
import androidx.fragment.app.viewModels
import com.chat.app.data.local.entity.ConversationEntity
import com.chat.app.ui.components.AppAvatar
import com.chat.app.ui.theme.ChatAppTheme
import dagger.hilt.android.AndroidEntryPoint

@AndroidEntryPoint
class MessageFragment : Fragment() {

    private val viewModel: MessageViewModel by viewModels()

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        return androidx.compose.ui.platform.ComposeView(requireContext()).apply {
            setViewCompositionStrategy(ViewCompositionStrategy.DisposeOnViewTreeLifecycleDestroyed)
            setContent {
                ChatAppTheme {
                    var selectedConversation by remember { mutableStateOf<ConversationEntity?>(null) }
                    var showBottomSheet by remember { mutableStateOf(false) }
                    
                    MessageScreen(
                        viewModel = viewModel,
                        onItemClick = { conversation ->
                            ChatActivity.start(
                                requireContext(),
                                conversation.targetId,
                                conversation.targetName ?: "用户",
                                conversation.targetAvatar,
                                conversation.chatType
                            )
                        },
                        onItemLongClick = { conversation ->
                            selectedConversation = conversation
                            showBottomSheet = true
                        }
                    )
                    
                    // 长按菜单
                    if (showBottomSheet && selectedConversation != null) {
                        ConversationActionSheet(
                            conversation = selectedConversation!!,
                            onDismiss = { showBottomSheet = false },
                            onSetTop = { isTop ->
                                viewModel.setTop(selectedConversation!!.id, isTop)
                                showBottomSheet = false
                            },
                            onSetMute = { isMute ->
                                viewModel.setMute(selectedConversation!!.id, isMute)
                                showBottomSheet = false
                            },
                            onDelete = {
                                viewModel.deleteConversation(selectedConversation!!.id)
                                showBottomSheet = false
                            },
                            onClearUnread = {
                                viewModel.clearUnread(selectedConversation!!.id)
                                showBottomSheet = false
                            }
                        )
                    }
                }
            }
        }
    }
}

/**
 * 会话操作菜单
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ConversationActionSheet(
    conversation: ConversationEntity,
    onDismiss: () -> Unit,
    onSetTop: (Boolean) -> Unit,
    onSetMute: (Boolean) -> Unit,
    onDelete: () -> Unit,
    onClearUnread: () -> Unit
) {
    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(vertical = 8.dp)
        ) {
            // 标题
            Text(
                text = conversation.targetName ?: "会话操作",
                style = MaterialTheme.typography.titleMedium,
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 24.dp, vertical = 8.dp)
            )
            
            HorizontalDivider(modifier = Modifier.padding(horizontal = 16.dp))
            
            // 置顶
            ActionItem(
                icon = if (conversation.isTop) Icons.Default.PushPin else Icons.Default.PushPin,
                title = if (conversation.isTop) "取消置顶" else "置顶",
                tint = if (conversation.isTop) MaterialTheme.colorScheme.primary 
                       else MaterialTheme.colorScheme.onSurface,
                onClick = { onSetTop(!conversation.isTop) }
            )
            
            // 免打扰
            ActionItem(
                icon = if (conversation.isMute) Icons.Default.NotificationsActive 
                       else Icons.Default.NotificationsOff,
                title = if (conversation.isMute) "开启通知" else "消息免打扰",
                onClick = { onSetMute(!conversation.isMute) }
            )
            
            // 标记已读
            if (conversation.unreadCount > 0) {
                ActionItem(
                    icon = Icons.Default.CheckCircle,
                    title = "标记为已读",
                    onClick = onClearUnread
                )
            }
            
            HorizontalDivider(modifier = Modifier.padding(horizontal = 16.dp, vertical = 8.dp))
            
            // 删除
            ActionItem(
                icon = Icons.Default.Delete,
                title = "删除会话",
                tint = MaterialTheme.colorScheme.error,
                onClick = onDelete
            )
            
            Spacer(Modifier.height(24.dp))
        }
    }
}

@Composable
private fun ActionItem(
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    title: String,
    tint: androidx.compose.ui.graphics.Color = MaterialTheme.colorScheme.onSurface,
    onClick: () -> Unit
) {
    ListItem(
        modifier = Modifier
            .fillMaxWidth()
            .combinedClickable(onClick = onClick),
        leadingContent = {
            Icon(
                imageVector = icon,
                contentDescription = null,
                tint = tint
            )
        },
        headlineContent = {
            Text(
                text = title,
                color = tint
            )
        }
    )
}

/**
 * 消息页面状态
 */
data class MessageUiState(
    val conversations: List<ConversationEntity> = emptyList(),
    val isLoading: Boolean = false,
    val totalUnread: Int = 0
)

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun MessageScreen(
    viewModel: MessageViewModel,
    onItemClick: (ConversationEntity) -> Unit,
    onItemLongClick: (ConversationEntity) -> Unit
) {
    val uiState = viewModel.uiState

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("消息") },
                actions = {
                    IconButton(onClick = { /* TODO: 搜索 */ }) {
                        Icon(Icons.Default.Search, contentDescription = "搜索")
                    }
                    IconButton(onClick = { /* TODO: 添加 */ }) {
                        Icon(Icons.Default.AddCircleOutline, contentDescription = "添加")
                    }
                }
            )
        }
    ) { padding ->
        if (uiState.isLoading) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(padding),
                contentAlignment = Alignment.Center
            ) {
                CircularProgressIndicator()
            }
        } else if (uiState.conversations.isEmpty()) {
            EmptyMessageContent()
        } else {
            LazyColumn(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(padding)
            ) {
                items(uiState.conversations, key = { it.id }) { conversation ->
                    ConversationItem(
                        conversation = conversation,
                        onClick = { onItemClick(conversation) },
                        onLongClick = { onItemLongClick(conversation) }
                    )
                    HorizontalDivider()
                }
            }
        }
    }
}

@Composable
fun EmptyMessageContent() {
    Box(
        modifier = Modifier.fillMaxSize(),
        contentAlignment = Alignment.Center
    ) {
        Column(horizontalAlignment = Alignment.CenterHorizontally) {
            Icon(
                imageVector = Icons.Default.ChatBubbleOutline,
                contentDescription = null,
                modifier = Modifier.size(64.dp),
                tint = MaterialTheme.colorScheme.onSurfaceVariant
            )
            Spacer(Modifier.height(16.dp))
            Text(
                text = "暂无消息",
                style = MaterialTheme.typography.bodyLarge,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class, ExperimentalFoundationApi::class)
@Composable
fun ConversationItem(
    conversation: ConversationEntity,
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
            Box {
                AppAvatar(
                    url = conversation.targetAvatar,
                    size = 48.dp
                )
                // 未读角标
                if (conversation.unreadCount > 0) {
                    Badge(
                        modifier = Modifier.align(Alignment.TopEnd)
                    ) {
                        Text(
                            text = if (conversation.unreadCount > 99) "99+" 
                                   else conversation.unreadCount.toString()
                        )
                    }
                }
            }
        },
        headlineContent = {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = conversation.targetName ?: "用户",
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                    modifier = Modifier.weight(1f)
                )
                // 时间
                conversation.lastMsgTime?.let { time ->
                    Text(
                        text = formatTime(time),
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }
        },
        supportingContent = {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically
            ) {
                // 置顶图标
                if (conversation.isTop) {
                    Icon(
                        imageVector = Icons.Default.PushPin,
                        contentDescription = "置顶",
                        modifier = Modifier.size(14.dp),
                        tint = MaterialTheme.colorScheme.primary
                    )
                    Spacer(Modifier.width(4.dp))
                }
                // 免打扰图标
                if (conversation.isMute) {
                    Icon(
                        imageVector = Icons.Default.NotificationsOff,
                        contentDescription = "免打扰",
                        modifier = Modifier.size(14.dp),
                        tint = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    Spacer(Modifier.width(4.dp))
                }
                // 最后一条消息
                Text(
                    text = conversation.lastMsgContent ?: "",
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier.weight(1f)
                )
            }
        }
    )
}

/**
 * 格式化时间
 */
private fun formatTime(timestamp: Long): String {
    val now = System.currentTimeMillis()
    val diff = now - timestamp
    
    return when {
        diff < 60_000 -> "刚刚"
        diff < 3600_000 -> "${diff / 60_000}分钟前"
        diff < 86400_000 -> "${diff / 3600_000}小时前"
        diff < 172800_000 -> "昨天"
        else -> {
            val java.time.Instant = java.time.Instant.ofEpochMilli(timestamp)
            val localDate = java.time.LocalDateTime.ofInstant(
                java.time.Instant.ofEpochMilli(timestamp),
                java.time.ZoneId.systemDefault()
            )
            localDate.format(java.time.format.DateTimeFormatter.ofPattern("MM-dd"))
        }
    }
}