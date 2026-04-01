package com.chat.app.ui.components

import androidx.compose.animation.*
import androidx.compose.animation.core.*
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.Popup
import com.chat.app.ui.theme.ComponentStyles
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.SharedFlow
import kotlinx.coroutines.flow.asSharedFlow
import javax.inject.Inject
import javax.inject.Singleton

/**
 * Toast类型
 */
enum class ToastType {
    NORMAL,     // 普通提示
    SUCCESS,    // 成功
    ERROR,      // 错误
    WARNING,    // 警告
    INFO        // 信息
}

/**
 * Toast配置
 */
data class ToastConfig(
    val message: String,
    val type: ToastType = ToastType.NORMAL,
    val duration: Long = ComponentStyles.Toast.durationShort,
    val icon: ImageVector? = null,
    val actionText: String? = null,
    val onActionClick: (() -> Unit)? = null
)

/**
 * Toast管理器
 */
@Singleton
class ToastManager @Inject constructor() {
    
    private val _toastState = MutableSharedFlow<ToastConfig?>(replay = 1)
    val toastState: SharedFlow<ToastConfig?> = _toastState.asSharedFlow()
    
    /**
     * 显示Toast
     */
    fun show(
        message: String,
        type: ToastType = ToastType.NORMAL,
        duration: Long = ComponentStyles.Toast.durationShort
    ) {
        _toastState.tryEmit(ToastConfig(
            message = message,
            type = type,
            duration = duration
        ))
    }
    
    /**
     * 显示成功Toast
     */
    fun success(message: String) {
        show(message, ToastType.SUCCESS)
    }
    
    /**
     * 显示错误Toast
     */
    fun error(message: String) {
        show(message, ToastType.ERROR)
    }
    
    /**
     * 显示警告Toast
     */
    fun warning(message: String) {
        show(message, ToastType.WARNING)
    }
    
    /**
     * 显示信息Toast
     */
    fun info(message: String) {
        show(message, ToastType.INFO)
    }
    
    /**
     * 显示带操作的Toast
     */
    fun showWithAction(
        message: String,
        actionText: String,
        onActionClick: () -> Unit
    ) {
        _toastState.tryEmit(ToastConfig(
            message = message,
            actionText = actionText,
            onActionClick = onActionClick
        ))
    }
    
    /**
     * 隐藏Toast
     */
    fun dismiss() {
        _toastState.tryEmit(null)
    }
}

/**
 * Toast宿主
 */
@Composable
fun ToastHost(
    toastManager: ToastManager
) {
    val toastConfig by toastManager.toastState.collectAsState(initial = null)
    
    toastConfig?.let { config ->
        CommonToast(
            config = config,
            onDismiss = { toastManager.dismiss() }
        )
    }
}

/**
 * 统一Toast组件
 */
@Composable
fun CommonToast(
    config: ToastConfig,
    onDismiss: () -> Unit
) {
    var visible by remember { mutableStateOf(false) }
    
    LaunchedEffect(config) {
        visible = true
        delay(config.duration)
        visible = false
        delay(300) // 等待动画完成
        onDismiss()
    }
    
    // 获取图标和颜色
    val (icon, iconColor, bgColor) = when (config.type) {
        ToastType.SUCCESS -> Triple(
            Icons.Default.CheckCircle,
            ComponentStyles.Colors.Success,
            Color(0xE6F0F9F0)
        )
        ToastType.ERROR -> Triple(
            Icons.Default.Error,
            ComponentStyles.Colors.Error,
            Color(0xE6FDF0F0)
        )
        ToastType.WARNING -> Triple(
            Icons.Default.Warning,
            ComponentStyles.Colors.Warning,
            Color(0xE6FFF8E1)
        )
        ToastType.INFO -> Triple(
            Icons.Default.Info,
            ComponentStyles.Colors.Info,
            Color(0xE6E3F2FD)
        )
        ToastType.NORMAL -> Triple(
            config.icon,
            Color.White,
            ComponentStyles.Toast.backgroundColor
        )
    }
    
    Popup(
        alignment = Alignment.BottomCenter
    ) {
        AnimatedVisibility(
            visible = visible,
            enter = slideInVertically(
                initialOffsetY = { it },
                animationSpec = tween(300)
            ) + fadeIn(animationSpec = tween(300)),
            exit = slideOutVertically(
                targetOffsetY = { it },
                animationSpec = tween(300)
            ) + fadeOut(animationSpec = tween(300))
        ) {
            Surface(
                modifier = Modifier
                    .padding(bottom = 80.dp)
                    .shadow(8.dp, RoundedCornerShape(ComponentStyles.Toast.cornerRadius))
                    .clip(RoundedCornerShape(ComponentStyles.Toast.cornerRadius)),
                color = bgColor,
                shape = RoundedCornerShape(ComponentStyles.Toast.cornerRadius)
            ) {
                Row(
                    modifier = Modifier
                        .padding(
                            horizontal = ComponentStyles.Toast.paddingHorizontal,
                            vertical = ComponentStyles.Toast.paddingVertical
                        ),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    // 图标
                    icon?.let {
                        Icon(
                            imageVector = it,
                            contentDescription = null,
                            tint = iconColor,
                            modifier = Modifier.size(20.dp)
                        )
                        Spacer(Modifier.width(8.dp))
                    }
                    
                    // 消息
                    Text(
                        text = config.message,
                        style = ComponentStyles.Toast.textStyle,
                        color = if (config.type == ToastType.NORMAL) Color.White 
                               else Color(0xFF333333),
                        maxLines = 2,
                        overflow = TextOverflow.Ellipsis
                    )
                    
                    // 操作按钮
                    config.actionText?.let { action ->
                        Spacer(Modifier.width(12.dp))
                        TextButton(
                            onClick = {
                                config.onActionClick?.invoke()
                                onDismiss()
                            },
                            contentPadding = PaddingValues(0.dp)
                        ) {
                            Text(
                                text = action,
                                color = MaterialTheme.colorScheme.primary,
                                style = MaterialTheme.typography.labelLarge
                            )
                        }
                    }
                }
            }
        }
    }
}

/**
 * Snackbar配置
 */
data class SnackbarConfig(
    val message: String,
    val actionText: String? = null,
    val onActionClick: (() -> Unit)? = null,
    val duration: Long = ComponentStyles.Toast.durationLong,
    val type: ToastType = ToastType.NORMAL
)

/**
 * Snackbar管理器
 */
@Singleton
class SnackbarManager @Inject constructor() {
    
    private val _snackbarState = MutableSharedFlow<SnackbarConfig?>(replay = 1)
    val snackbarState: SharedFlow<SnackbarConfig?> = _snackbarState.asSharedFlow()
    
    /**
     * 显示Snackbar
     */
    fun show(
        message: String,
        actionText: String? = null,
        onActionClick: (() -> Unit)? = null
    ) {
        _snackbarState.tryEmit(SnackbarConfig(
            message = message,
            actionText = actionText,
            onActionClick = onActionClick
        ))
    }
    
    /**
     * 隐藏Snackbar
     */
    fun dismiss() {
        _snackbarState.tryEmit(null)
    }
}

/**
 * Snackbar宿主
 */
@Composable
fun SnackbarHost(
    snackbarManager: SnackbarManager
) {
    val snackbarConfig by snackbarManager.snackbarState.collectAsState(initial = null)
    
    snackbarConfig?.let { config ->
        CommonSnackbar(
            config = config,
            onDismiss = { snackbarManager.dismiss() }
        )
    }
}

/**
 * 统一Snackbar组件
 */
@Composable
fun CommonSnackbar(
    config: SnackbarConfig,
    onDismiss: () -> Unit
) {
    var visible by remember { mutableStateOf(false) }
    
    LaunchedEffect(config) {
        visible = true
        delay(config.duration)
        visible = false
        delay(300)
        onDismiss()
    }
    
    Box(
        modifier = Modifier.fillMaxSize(),
        contentAlignment = Alignment.BottomCenter
    ) {
        AnimatedVisibility(
            visible = visible,
            enter = slideInVertically(
                initialOffsetY = { it },
                animationSpec = tween(300)
            ) + fadeIn(animationSpec = tween(300)),
            exit = slideOutVertically(
                targetOffsetY = { it },
                animationSpec = tween(300)
            ) + fadeOut(animationSpec = tween(300))
        ) {
            Surface(
                modifier = Modifier
                    .padding(16.dp)
                    .shadow(4.dp, RoundedCornerShape(8.dp))
                    .clip(RoundedCornerShape(8.dp)),
                color = Color(0xFF323232),
                shape = RoundedCornerShape(8.dp)
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp, vertical = 14.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Text(
                        text = config.message,
                        color = Color.White,
                        style = MaterialTheme.typography.bodyMedium,
                        modifier = Modifier.weight(1f)
                    )
                    
                    config.actionText?.let { action ->
                        TextButton(
                            onClick = {
                                config.onActionClick?.invoke()
                                onDismiss()
                            },
                            contentPadding = PaddingValues(0.dp)
                        ) {
                            Text(
                                text = action,
                                color = MaterialTheme.colorScheme.primary,
                                style = MaterialTheme.typography.labelLarge
                            )
                        }
                    }
                }
            }
        }
    }
}

// ==================== 便捷函数 ====================

/**
 * 在Composable中显示Toast
 */
@Composable
fun showToast(
    message: String,
    type: ToastType = ToastType.NORMAL
) {
    val context = LocalContext.current
    val toastManager = remember { ToastManager() }
    
    LaunchedEffect(message) {
        toastManager.show(message, type)
    }
}

/**
 * 扩展函数：快速显示成功Toast
 */
fun ToastManager.showSuccess(message: String) = success(message)

/**
 * 扩展函数：快速显示错误Toast
 */
fun ToastManager.showError(message: String) = error(message)
