package com.chat.app.ui.discover

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Toast
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowRight
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowRight
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.ViewCompositionStrategy
import androidx.compose.ui.unit.dp
import androidx.fragment.app.Fragment
import androidx.fragment.app.viewModels
import com.chat.app.ui.theme.ChatAppTheme
import dagger.hilt.android.AndroidEntryPoint

@AndroidEntryPoint
class DiscoverFragment : Fragment() {

    private val viewModel: DiscoverViewModel by viewModels()

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        return androidx.compose.ui.platform.ComposeView(requireContext()).apply {
            setViewCompositionStrategy(ViewCompositionStrategy.DisposeOnViewTreeLifecycleDestroyed)
            setContent {
                ChatAppTheme {
                    val toastMessage by viewModel.toastMessage.collectAsState()
                    
                    LaunchedEffect(toastMessage) {
                        toastMessage?.let {
                            Toast.makeText(requireContext(), it, Toast.LENGTH_SHORT).show()
                            viewModel.clearToast()
                        }
                    }
                    
                    DiscoverScreen(
                        onItemClick = { item -> viewModel.onItemClick(item) }
                    )
                }
            }
        }
    }
}

/**
 * 发现页功能项
 */
enum class DiscoverItem(
    val title: String,
    val icon: androidx.compose.ui.graphics.vector.ImageVector
) {
    MOMENTS("朋友圈", Icons.Default.PhotoLibrary),
    SCAN("扫一扫", Icons.Default.QrCodeScanner),
    SHAKE("摇一摇", Icons.Default.Vibration),
    LOOK("看一看", Icons.Default.Visibility),
    SEARCH("搜一搜", Icons.Default.Search),
    NEARBY("附近的人", Icons.Default.LocationOn),
    GAME("游戏", Icons.Default.SportsEsports),
    MINI_PROGRAM("小程序", Icons.Default.Apps)
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun DiscoverScreen(
    onItemClick: (DiscoverItem) -> Unit = {}
) {
    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("发现") }
            )
        }
    ) { padding ->
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
        ) {
            // 朋友圈
            item {
                DiscoverGroup {
                    DiscoverItemView(
                        item = DiscoverItem.MOMENTS,
                        onClick = { onItemClick(DiscoverItem.MOMENTS) }
                    )
                }
            }

            // 扫一扫、摇一摇
            item {
                Spacer(Modifier.height(8.dp))
                DiscoverGroup {
                    DiscoverItemView(
                        item = DiscoverItem.SCAN,
                        onClick = { onItemClick(DiscoverItem.SCAN) }
                    )
                    HorizontalDivider()
                    DiscoverItemView(
                        item = DiscoverItem.SHAKE,
                        onClick = { onItemClick(DiscoverItem.SHAKE) }
                    )
                }
            }

            // 看一看、搜一搜
            item {
                Spacer(Modifier.height(8.dp))
                DiscoverGroup {
                    DiscoverItemView(
                        item = DiscoverItem.LOOK,
                        onClick = { onItemClick(DiscoverItem.LOOK) }
                    )
                    HorizontalDivider()
                    DiscoverItemView(
                        item = DiscoverItem.SEARCH,
                        onClick = { onItemClick(DiscoverItem.SEARCH) }
                    )
                }
            }

            // 附近的人、游戏
            item {
                Spacer(Modifier.height(8.dp))
                DiscoverGroup {
                    DiscoverItemView(
                        item = DiscoverItem.NEARBY,
                        onClick = { onItemClick(DiscoverItem.NEARBY) }
                    )
                    HorizontalDivider()
                    DiscoverItemView(
                        item = DiscoverItem.GAME,
                        onClick = { onItemClick(DiscoverItem.GAME) }
                    )
                }
            }

            // 小程序
            item {
                Spacer(Modifier.height(8.dp))
                DiscoverGroup {
                    DiscoverItemView(
                        item = DiscoverItem.MINI_PROGRAM,
                        onClick = { onItemClick(DiscoverItem.MINI_PROGRAM) }
                    )
                }
            }

            // 底部间距
            item {
                Spacer(Modifier.height(16.dp))
            }
        }
    }
}

@Composable
fun DiscoverGroup(
    content: @Composable ColumnScope.() -> Unit
) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 0.dp),
        shape = MaterialTheme.shapes.small
    ) {
        Column(content = content)
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun DiscoverItemView(
    item: DiscoverItem,
    badge: String? = null,
    onClick: () -> Unit
) {
    ListItem(
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onClick),
        leadingContent = {
            Box(
                modifier = Modifier
                    .size(40.dp)
                    .padding(4.dp),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = item.icon,
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.primary
                )
            }
        },
        headlineContent = {
            Text(item.title)
        },
        trailingContent = {
            Row(verticalAlignment = Alignment.CenterVertically) {
                badge?.let {
                    Text(
                        text = it,
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    Spacer(Modifier.width(8.dp))
                }
                Icon(
                    imageVector = Icons.AutoMirrored.Filled.KeyboardArrowRight,
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }
    )
}