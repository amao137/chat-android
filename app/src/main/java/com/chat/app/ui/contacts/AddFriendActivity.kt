package com.chat.app.ui.contacts

import android.content.Context
import android.content.Intent
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.viewModels
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.PersonAdd
import androidx.compose.material.icons.filled.Search
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import com.chat.app.data.model.UserInfo
import com.chat.app.ui.components.AppAvatar
import com.chat.app.ui.components.PrimaryButton
import com.chat.app.ui.theme.ChatAppTheme
import dagger.hilt.android.AndroidEntryPoint

@AndroidEntryPoint
class AddFriendActivity : ComponentActivity() {

    private val viewModel: AddFriendViewModel by viewModels()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent {
            ChatAppTheme {
                AddFriendScreen(
                    viewModel = viewModel,
                    onBackClick = { finish() }
                )
            }
        }
    }

    companion object {
        fun start(context: Context) {
            context.startActivity(Intent(context, AddFriendActivity::class.java))
        }
    }
}

/**
 * 添加好友状态
 */
data class AddFriendUiState(
    val keyword: String = "",
    val isSearching: Boolean = false,
    val searchResults: List<UserInfo> = emptyList(),
    val error: String? = null,
    val sendingRequestId: Long? = null
)

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AddFriendScreen(
    viewModel: AddFriendViewModel,
    onBackClick: () -> Unit
) {
    val uiState = viewModel.uiState
    var keyword by remember { mutableStateOf("") }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("添加好友") },
                navigationIcon = {
                    IconButton(onClick = onBackClick) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "返回")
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
            // 搜索框
            SearchBar(
                keyword = keyword,
                onKeywordChange = { keyword = it },
                onSearch = { viewModel.search(keyword) },
                isSearching = uiState.isSearching
            )

            // 搜索结果
            if (uiState.searchResults.isNotEmpty()) {
                LazyColumn {
                    items(uiState.searchResults) { user ->
                        SearchUserItem(
                            user = user,
                            isSending = uiState.sendingRequestId == user.id,
                            onAddClick = { viewModel.sendFriendRequest(user.id) }
                        )
                    }
                }
            } else if (keyword.isNotEmpty() && !uiState.isSearching) {
                EmptyContent(message = "未找到用户")
            }

            // 错误提示
            uiState.error?.let { error ->
                Snackbar(
                    modifier = Modifier.padding(16.dp)
                ) {
                    Text(error)
                }
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SearchBar(
    keyword: String,
    onKeywordChange: (String) -> Unit,
    onSearch: () -> Unit,
    isSearching: Boolean
) {
    OutlinedTextField(
        value = keyword,
        onValueChange = onKeywordChange,
        modifier = Modifier
            .fillMaxWidth()
            .padding(16.dp),
        placeholder = { Text("搜索用户名或ID") },
        leadingIcon = {
            if (isSearching) {
                CircularProgressIndicator(
                    modifier = Modifier.size(24.dp),
                    strokeWidth = 2.dp
                )
            } else {
                Icon(Icons.Default.Search, contentDescription = null)
            }
        },
        trailingIcon = {
            if (keyword.isNotEmpty()) {
                TextButton(onClick = onSearch) {
                    Text("搜索")
                }
            }
        },
        singleLine = true
    )
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SearchUserItem(
    user: UserInfo,
    isSending: Boolean,
    onAddClick: () -> Unit
) {
    ListItem(
        modifier = Modifier.fillMaxWidth(),
        leadingContent = {
            AppAvatar(
                url = user.avatar,
                size = 48.dp
            )
        },
        headlineContent = {
            Text(user.getDisplayName())
        },
        supportingContent = {
            Text(
                user.signature ?: "暂无签名",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        },
        trailingContent = {
            if (isSending) {
                CircularProgressIndicator(
                    modifier = Modifier.size(24.dp),
                    strokeWidth = 2.dp
                )
            } else {
                FilledTonalButton(onClick = onAddClick) {
                    Icon(
                        Icons.Default.PersonAdd,
                        contentDescription = null,
                        modifier = Modifier.size(18.dp)
                    )
                    Spacer(Modifier.width(4.dp))
                    Text("添加")
                }
            }
        }
    )
    HorizontalDivider()
}
