package com.chat.app.ui.message

import android.content.Context
import android.content.Intent
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.viewModels
import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.background
import androidx.compose.foundation.combinedClickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.Send
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.unit.dp
import coil.compose.AsyncImage
import com.chat.app.data.local.entity.MessageEntity
import com.chat.app.ui.components.AppAvatar
import com.chat.app.ui.components.EmojiPicker
import com.chat.app.ui.components.Emoji
import com.chat.app.ui.components.insertEmoji
import com.chat.app.ui.theme.ChatAppTheme
import dagger.hilt.android.AndroidEntryPoint

@AndroidEntryPoint
class ChatActivity : ComponentActivity() {

    private val viewModel: ChatViewModel by viewModels()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        val targetId = intent.getLongExtra(EXTRA_TARGET_ID, 0)
        val targetName = intent.getStringExtra(EXTRA_TARGET_NAME) ?: ""
        val targetAvatar = intent.getStringExtra(EXTRA_TARGET_AVATAR)
        val chatType = intent.getIntExtra(EXTRA_CHAT_TYPE, 1)

        viewModel.init(targetId, targetName, targetAvatar, chatType)

        setContent {
            ChatAppTheme {
                ChatScreen(
                    viewModel = viewModel,
                    onBackClick = { finish() },
                    onProfileClick = { /* TODO: 跳转到用户/群组详情 */ }
                )
            }
        }
    }

    companion object {
        private const val EXTRA_TARGET_ID = "target_id"
        private const val EXTRA_TARGET_NAME = "target_name"
        private const val EXTRA_TARGET_AVATAR = "target_avatar"
        private const val EXTRA_CHAT_TYPE = "chat_type"

        fun start(context: Context, targetId: Long, name: String, avatar: String?, chatType: Int = 1) {
            context.startActivity(
                Intent(context, ChatActivity::class.java).apply {
                    putExtra(EXTRA_TARGET_ID, targetId)
                    putExtra(EXTRA_TARGET_NAME, name)
                    putExtra(EXTRA_TARGET_AVATAR, avatar)
                    putExtra(EXTRA_CHAT_TYPE, chatType)
                }
            )
        }
    }
}

/**
 * 聊天页面状态
 */
data class ChatUiState(
    val targetId: Long = 0,
    val targetName: String = "",
    val targetAvatar: String? = null,
    val chatType: Int = 1,
    val messages: List<MessageEntity> = emptyList(),
    val inputText: String = "",
    val isLoading: Boolean = false,
    val isSending: Boolean = false,
    val error: String? = null,
    val showMorePanel: Boolean = false, // 显示更多面板
    val showEmojiPanel: Boolean = false // 显示表情面板
)

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ChatScreen(
    viewModel: ChatViewModel,
    onBackClick: () -> Unit,
    onProfileClick: () -> Unit
) {
    val uiState = viewModel.uiState
    
    // 红包弹窗状态
    var showRedPacketDialog by remember { mutableStateOf(false) }

    Scaffold(
        topBar = {
            TopAppBar(
                title = {
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        Text(uiState.targetName)
                        // 可以显示在线状态
                    }
                },
                navigationIcon = {
                    IconButton(onClick = onBackClick) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "返回")
                    }
                },
                actions = {
                    IconButton(onClick = onProfileClick) {
                        Icon(Icons.Default.MoreVert, contentDescription = "更多")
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
            // 消息列表
            MessageList(
                messages = uiState.messages,
                currentUserId = viewModel.currentUserId,
                targetAvatar = uiState.targetAvatar,
                selfAvatar = viewModel.selfAvatar,
                modifier = Modifier.weight(1f)
            )

            // 输入栏
            MessageInputBar(
                text = uiState.inputText,
                onTextChange = { viewModel.updateInputText(it) },
                onSend = { viewModel.sendMessage() },
                isSending = uiState.isSending,
                showEmojiPanel = uiState.showEmojiPanel,
                onEmojiClick = { viewModel.toggleEmojiPanel() },
                onMoreClick = { viewModel.toggleMorePanel() }
            )
            
            // 表情面板
            if (uiState.showEmojiPanel) {
                EmojiPicker(
                    onEmojiSelected = { emoji ->
                        viewModel.insertEmoji(emoji)
                    }
                )
            }
            
            // 更多功能面板
            if (uiState.showMorePanel) {
                MoreActionPanel(
                    onPhotoClick = { 
                        // TODO: 打开相册
                        viewModel.toggleMorePanel()
                    },
                    onCameraClick = { 
                        // TODO: 打开相机
                        viewModel.toggleMorePanel()
                    },
                    onFileClick = { 
                        // TODO: 选择文件
                        viewModel.toggleMorePanel()
                    },
                    onLocationClick = { 
                        // TODO: 发送位置
                        viewModel.toggleMorePanel()
                    },
                    onRedPacketClick = {
                        showRedPacketDialog = true
                        viewModel.toggleMorePanel()
                    }
                )
            }
        }
        
        // 红包发送弹窗
        if (showRedPacketDialog) {
            RedPacketSendDialog(
                onDismiss = { showRedPacketDialog = false },
                onSend = { amount, message ->
                    viewModel.sendRedPacket(amount, message)
                    showRedPacketDialog = false
                }
            )
        }
    }
}

/**
 * 更多功能面板
 */
@Composable
fun MoreActionPanel(
    onPhotoClick: () -> Unit,
    onCameraClick: () -> Unit,
    onFileClick: () -> Unit,
    onLocationClick: () -> Unit,
    onRedPacketClick: () -> Unit = {},
    modifier: Modifier = Modifier
) {
    Surface(
        modifier = modifier
            .fillMaxWidth()
            .height(120.dp),
        tonalElevation = 1.dp
    ) {
        Row(
            modifier = Modifier
                .fillMaxSize()
                .padding(16.dp),
            horizontalArrangement = Arrangement.SpaceEvenly,
            verticalAlignment = Alignment.CenterVertically
        ) {
            MoreActionItem(
                icon = Icons.Default.Photo,
                title = "相册",
                onClick = onPhotoClick
            )
            MoreActionItem(
                icon = Icons.Default.CameraAlt,
                title = "拍摄",
                onClick = onCameraClick
            )
            MoreActionItem(
                icon = Icons.Default.CardGiftcard,
                title = "红包",
                onClick = onRedPacketClick,
                iconTint = Color(0xFFE53935)
            )
            MoreActionItem(
                icon = Icons.Default.LocationOn,
                title = "位置",
                onClick = onLocationClick
            )
        }
    }
}

/**
 * 更多功能项
 */
@Composable
fun MoreActionItem(
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    title: String,
    onClick: () -> Unit,
    iconTint: Color = MaterialTheme.colorScheme.onSurfaceVariant
) {
    Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        modifier = Modifier
            .clip(RoundedCornerShape(8.dp))
            .combinedClickable(onClick = onClick)
            .padding(8.dp)
    ) {
        Box(
            modifier = Modifier
                .size(48.dp)
                .clip(RoundedCornerShape(8.dp))
                .background(MaterialTheme.colorScheme.surfaceVariant),
            contentAlignment = Alignment.Center
        ) {
            Icon(
                imageVector = icon,
                contentDescription = title,
                tint = iconTint,
                modifier = Modifier.size(28.dp)
            )
        }
        Spacer(Modifier.height(4.dp))
        Text(
            text = title,
            style = MaterialTheme.typography.labelSmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
    }
}

@Composable
fun MessageList(
    messages: List<MessageEntity>,
    currentUserId: Long?,
    targetAvatar: String?,
    selfAvatar: String?,
    modifier: Modifier = Modifier
) {
    LazyColumn(
        modifier = modifier
            .fillMaxWidth()
            .padding(horizontal = 8.dp),
        reverseLayout = true
    ) {
        items(messages, key = { it.id }) { message ->
            MessageBubble(
                message = message,
                isSelf = message.fromId == currentUserId,
                targetAvatar = targetAvatar,
                selfAvatar = selfAvatar,
                modifier = Modifier.fillMaxWidth()
            )
            Spacer(Modifier.height(8.dp))
        }
    }
}

@OptIn(ExperimentalFoundationApi::class)
@Composable
fun MessageBubble(
    message: MessageEntity,
    isSelf: Boolean,
    targetAvatar: String?,
    selfAvatar: String?,
    modifier: Modifier = Modifier
) {
    // 检查是否已撤回
    if (message.isRecalled()) {
        RecalledMessageItem(
            isSelf = isSelf,
            modifier = modifier
        )
        return
    }
    
    var showTime by remember { mutableStateOf(false) }
    
    Column(
        modifier = modifier,
        horizontalAlignment = if (isSelf) Alignment.End else Alignment.Start
    ) {
        // 时间戳（可选显示）
        if (showTime) {
            Text(
                text = formatMessageTime(message.createTime),
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                modifier = Modifier.padding(bottom = 4.dp)
            )
        }
        
        Row(
            horizontalArrangement = if (isSelf) Arrangement.End else Arrangement.Start
        ) {
            if (!isSelf) {
                // 对方头像
                AppAvatar(
                    url = targetAvatar,
                    size = 36.dp
                )
                Spacer(Modifier.width(8.dp))
            }

            Column(
                horizontalAlignment = if (isSelf) Alignment.End else Alignment.Start
            ) {
                // 消息内容
                Box(
                    modifier = Modifier
                        .clip(
                            RoundedCornerShape(
                                topStart = 12.dp,
                                topEnd = 12.dp,
                                bottomStart = if (isSelf) 12.dp else 4.dp,
                                bottomEnd = if (isSelf) 4.dp else 12.dp
                            )
                        )
                        .background(
                            if (isSelf) MaterialTheme.colorScheme.primary
                            else MaterialTheme.colorScheme.surfaceVariant
                        )
                        .combinedClickable(
                            onClick = { showTime = !showTime },
                            onLongClick = { /* TODO: 显示消息操作菜单 */ }
                        )
                        .padding(horizontal = 12.dp, vertical = 8.dp)
                ) {
                    when (message.msgType) {
                        MessageEntity.MSG_TYPE_TEXT -> {
                            Text(
                                text = message.content,
                                color = if (isSelf) Color.White
                                       else MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                        MessageEntity.MSG_TYPE_IMAGE -> {
                            // 图片消息
                            AsyncImage(
                                model = message.content,
                                contentDescription = "图片",
                                modifier = Modifier
                                    .sizeIn(maxWidth = 200.dp, maxHeight = 200.dp)
                                    .clip(RoundedCornerShape(8.dp)),
                                contentScale = ContentScale.Crop
                            )
                        }
                        MessageEntity.MSG_TYPE_VOICE -> {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Icon(
                                    imageVector = Icons.Default.Mic,
                                    contentDescription = "语音",
                                    tint = if (isSelf) Color.White
                                           else MaterialTheme.colorScheme.onSurfaceVariant,
                                    modifier = Modifier.size(20.dp)
                                )
                                Spacer(Modifier.width(4.dp))
                                Text(
                                    text = "${message.extra ?: 0}\"",
                                    color = if (isSelf) Color.White
                                           else MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                        }
                        MessageEntity.MSG_TYPE_VIDEO -> {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Icon(
                                    imageVector = Icons.Default.Videocam,
                                    contentDescription = "视频",
                                    tint = if (isSelf) Color.White
                                           else MaterialTheme.colorScheme.onSurfaceVariant
                                )
                                Spacer(Modifier.width(4.dp))
                                Text(
                                    text = "[视频]",
                                    color = if (isSelf) Color.White
                                           else MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                        }
                        MessageEntity.MSG_TYPE_RED_PACKET -> {
                            // 红包消息
                            RedPacketBubble(
                                message = message.content,
                                isSelf = isSelf
                            )
                        }
                        else -> {
                            Text(
                                text = "[未知消息]",
                                color = if (isSelf) Color.White
                                       else MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }
                }

                // 消息状态
                if (isSelf) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        modifier = Modifier.padding(top = 2.dp)
                    ) {
                        when (message.sendStatus) {
                            MessageEntity.SEND_STATUS_SENDING -> {
                                CircularProgressIndicator(
                                    modifier = Modifier.size(12.dp),
                                    strokeWidth = 1.dp
                                )
                                Spacer(Modifier.width(4.dp))
                                Text(
                                    text = "发送中",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                            MessageEntity.SEND_STATUS_FAILED -> {
                                Icon(
                                    imageVector = Icons.Default.Error,
                                    contentDescription = "发送失败",
                                    tint = MaterialTheme.colorScheme.error,
                                    modifier = Modifier.size(12.dp)
                                )
                                Spacer(Modifier.width(4.dp))
                                Text(
                                    text = "发送失败",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = MaterialTheme.colorScheme.error
                                )
                            }
                        }
                    }
                }
            }

            if (isSelf) {
                Spacer(Modifier.width(8.dp))
                // 自己的头像
                AppAvatar(
                    url = selfAvatar,
                    size = 36.dp
                )
            }
        }
    }
}

/**
 * 撤回消息显示
 */
@Composable
fun RecalledMessageItem(
    isSelf: Boolean,
    modifier: Modifier = Modifier
) {
    Row(
        modifier = modifier,
        horizontalArrangement = Arrangement.Center
    ) {
        Text(
            text = if (isSelf) "你撤回了一条消息" else "对方撤回了一条消息",
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            modifier = Modifier
                .background(
                    MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f),
                    RoundedCornerShape(4.dp)
                )
                .padding(horizontal = 8.dp, vertical = 4.dp)
        )
    }
}

/**
 * 格式化消息时间
 */
private fun formatMessageTime(timestamp: Long): String {
    val now = System.currentTimeMillis()
    val calendar = java.util.Calendar.getInstance()
    calendar.timeInMillis = timestamp
    
    val messageDate = java.time.LocalDateTime.ofInstant(
        java.time.Instant.ofEpochMilli(timestamp),
        java.time.ZoneId.systemDefault()
    )
    
    val today = java.time.LocalDate.now()
    val messageLocalDate = messageDate.toLocalDate()
    
    return when {
        messageLocalDate == today -> {
            messageDate.format(java.time.format.DateTimeFormatter.ofPattern("HH:mm"))
        }
        messageLocalDate == today.minusDays(1) -> {
            "昨天 ${messageDate.format(java.time.format.DateTimeFormatter.ofPattern("HH:mm"))}"
        }
        messageLocalDate.year == today.year -> {
            messageDate.format(java.time.format.DateTimeFormatter.ofPattern("MM-dd HH:mm"))
        }
        else -> {
            messageDate.format(java.time.format.DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm"))
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun MessageInputBar(
    text: String,
    onTextChange: (String) -> Unit,
    onSend: () -> Unit,
    isSending: Boolean,
    showEmojiPanel: Boolean = false,
    onEmojiClick: () -> Unit,
    onMoreClick: () -> Unit
) {
    Surface(
        modifier = Modifier.fillMaxWidth(),
        tonalElevation = 2.dp
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(8.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            // 语音按钮
            IconButton(onClick = { /* TODO */ }) {
                Icon(Icons.Default.Mic, contentDescription = "语音")
            }

            // 输入框
            OutlinedTextField(
                value = text,
                onValueChange = onTextChange,
                modifier = Modifier.weight(1f),
                placeholder = { Text("输入消息...") },
                maxLines = 4,
                shape = RoundedCornerShape(20.dp)
            )

            Spacer(Modifier.width(8.dp))

            // 表情按钮
            IconButton(onClick = onEmojiClick) {
                Icon(
                    imageVector = if (showEmojiPanel) Icons.Default.Keyboard else Icons.Default.EmojiEmotions,
                    contentDescription = "表情"
                )
            }

            // 发送/更多按钮
            if (text.isNotBlank()) {
                FilledIconButton(
                    onClick = onSend,
                    enabled = !isSending
                ) {
                    if (isSending) {
                        CircularProgressIndicator(
                            modifier = Modifier.size(20.dp),
                            strokeWidth = 2.dp,
                            color = MaterialTheme.colorScheme.onPrimary
                        )
                    } else {
                        Icon(Icons.AutoMirrored.Filled.Send, contentDescription = "发送")
                    }
                }
            } else {
                IconButton(onClick = onMoreClick) {
                    Icon(Icons.Default.AddCircle, contentDescription = "更多")
                }
            }
        }
    }
}

/**
 * 红包发送弹窗
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun RedPacketSendDialog(
    onDismiss: () -> Unit,
    onSend: (amount: Double, message: String) -> Unit
) {
    var amount by remember { mutableStateOf("") }
    var message by remember { mutableStateOf("恭喜发财，大吉大利") }
    var amountError by remember { mutableStateOf<String?>(null) }
    
    AlertDialog(
        onDismissRequest = onDismiss,
        title = {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.Center,
                modifier = Modifier.fillMaxWidth()
            ) {
                Icon(
                    imageVector = Icons.Default.CardGiftcard,
                    contentDescription = null,
                    tint = Color(0xFFE53935),
                    modifier = Modifier.size(28.dp)
                )
                Spacer(Modifier.width(8.dp))
                Text("发红包")
            }
        },
        text = {
            Column(
                modifier = Modifier.fillMaxWidth(),
                verticalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                // 金额输入
                OutlinedTextField(
                    value = amount,
                    onValueChange = { 
                        amount = it
                        amountError = null
                    },
                    label = { Text("金额") },
                    placeholder = { Text("0.01 - 200.00") },
                    prefix = { Text("¥") },
                    isError = amountError != null,
                    supportingText = amountError?.let { { Text(it) } },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
                
                // 祝福语输入
                OutlinedTextField(
                    value = message,
                    onValueChange = { message = it },
                    label = { Text("祝福语") },
                    placeholder = { Text("恭喜发财，大吉大利") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
                
                // 快捷金额
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    listOf("0.01", "1.00", "5.00", "10.00", "50.00", "100.00").forEach { value ->
                        FilterChip(
                            selected = amount == value,
                            onClick = { amount = value },
                            label = { Text("¥$value") }
                        )
                    }
                }
            }
        },
        confirmButton = {
            Button(
                onClick = {
                    val amountValue = amount.toDoubleOrNull()
                    when {
                        amountValue == null -> amountError = "请输入有效金额"
                        amountValue < 0.01 -> amountError = "金额不能小于0.01元"
                        amountValue > 200.00 -> amountError = "单次红包不能超过200元"
                        else -> onSend(amountValue, message)
                    }
                },
                colors = ButtonDefaults.buttonColors(
                    containerColor = Color(0xFFE53935)
                )
            ) {
                Text("塞钱进红包")
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text("取消")
            }
        }
    )
}

/**
 * 红包消息气泡
 */
@Composable
fun RedPacketBubble(
    message: String,
    isSelf: Boolean,
    modifier: Modifier = Modifier
) {
    val redColor = Color(0xFFE53935)
    val goldColor = Color(0xFFFFD700)
    
    Column(
        modifier = modifier
            .width(180.dp)
            .clip(RoundedCornerShape(8.dp))
            .background(redColor)
            .clickable { /* TODO: 打开红包详情 */ }
            .padding(12.dp)
    ) {
        // 红包图标和祝福语
        Row(
            verticalAlignment = Alignment.CenterVertically
        ) {
            Icon(
                imageVector = Icons.Default.CardGiftcard,
                contentDescription = "红包",
                tint = goldColor,
                modifier = Modifier.size(28.dp)
            )
            Spacer(Modifier.width(8.dp))
            Text(
                text = message,
                color = Color.White,
                maxLines = 2,
                style = MaterialTheme.typography.bodyMedium
            )
        }
        
        Spacer(Modifier.height(8.dp))
        
        HorizontalDivider(color = Color.White.copy(alpha = 0.3f))
        
        Spacer(Modifier.height(8.dp))
        
        // 红包状态
        Row(
            verticalAlignment = Alignment.CenterVertically
        ) {
            Icon(
                imageVector = Icons.Default.AccountBalanceWallet,
                contentDescription = null,
                tint = Color.White.copy(alpha = 0.7f),
                modifier = Modifier.size(14.dp)
            )
            Spacer(Modifier.width(4.dp))
            Text(
                text = "红包",
                color = Color.White.copy(alpha = 0.7f),
                style = MaterialTheme.typography.labelSmall
            )
        }
    }
}
