package com.chat.app.ui.components

import androidx.compose.animation.*
import androidx.compose.animation.core.*
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.material.ripple.rememberRipple
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import com.chat.app.ui.theme.ComponentStyles

/**
 * 弹窗宿主 - 在根Composable中使用
 */
@Composable
fun DialogHost(
    dialogManager: DialogManager
) {
    val dialogState by dialogManager.dialogState.collectAsState(initial = null)
    
    dialogState?.let { state ->
        if (state.isVisible) {
            when (val config = state.config) {
                is CommonDialogConfig -> CommonDialog(config = config, onDismiss = { dialogManager.dismiss() })
                is LoadingDialogConfig -> LoadingDialog(config = config, onDismiss = { dialogManager.dismiss() })
                is BottomSheetConfig -> CommonBottomSheet(config = config, onDismiss = { dialogManager.dismiss() })
                is DatePickerConfig -> DatePickerDialog(config = config, onDismiss = { dialogManager.dismiss() })
                is TimePickerConfig -> TimePickerDialog(config = config, onDismiss = { dialogManager.dismiss() })
                is CascaderConfig<*> -> CascaderDialog(config = config, onDismiss = { dialogManager.dismiss() })
            }
        }
    }
}

// ==================== 普通弹窗 ====================

/**
 * 统一提示弹窗
 */
@Composable
fun CommonDialog(
    config: CommonDialogConfig,
    onDismiss: () -> Unit
) {
    Dialog(
        onDismissRequest = {
            if (config.isCancelable) {
                config.onDismiss?.invoke()
                onDismiss()
            }
        },
        properties = DialogProperties(
            dismissOnBackPress = config.dismissOnBackPress,
            dismissOnClickOutside = config.dismissOnClickOutside
        )
    ) {
        CommonDialogContent(
            config = config,
            onDismiss = onDismiss
        )
    }
}

@Composable
private fun CommonDialogContent(
    config: CommonDialogConfig,
    onDismiss: () -> Unit
) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 24.dp),
        shape = RoundedCornerShape(ComponentStyles.Dialog.cornerRadius),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(ComponentStyles.Dialog.paddingVertical)
        ) {
            // 标题
            config.title?.let { title ->
                Text(
                    text = title,
                    style = ComponentStyles.Dialog.titleStyle,
                    color = MaterialTheme.colorScheme.onSurface,
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = ComponentStyles.Dialog.paddingHorizontal)
                )
                Spacer(Modifier.height(12.dp))
            }
            
            // 消息内容
            config.message?.let { message ->
                Text(
                    text = message,
                    style = ComponentStyles.Dialog.contentStyle,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = ComponentStyles.Dialog.paddingHorizontal)
                )
                Spacer(Modifier.height(20.dp))
            }
            
            // 按钮区域
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = ComponentStyles.Dialog.paddingHorizontal),
                horizontalArrangement = Arrangement.End
            ) {
                // 中性按钮
                config.neutralText?.let { text ->
                    TextButton(
                        onClick = {
                            config.onNeutralClick?.invoke()
                            onDismiss()
                        }
                    ) {
                        Text(text, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    }
                    Spacer(Modifier.width(8.dp))
                }
                
                // 取消按钮
                config.negativeText?.let { text ->
                    TextButton(
                        onClick = {
                            config.onNegativeClick?.invoke()
                            onDismiss()
                        }
                    ) {
                        Text(text)
                    }
                    Spacer(Modifier.width(8.dp))
                }
                
                // 确定按钮
                Button(
                    onClick = {
                        config.onPositiveClick?.invoke()
                        onDismiss()
                    },
                    colors = ButtonDefaults.buttonColors(
                        containerColor = MaterialTheme.colorScheme.primary
                    )
                ) {
                    Text(config.positiveText)
                }
            }
        }
    }
}

// ==================== 加载弹窗 ====================

/**
 * 加载弹窗
 */
@Composable
fun LoadingDialog(
    config: LoadingDialogConfig,
    onDismiss: () -> Unit
) {
    Dialog(
        onDismissRequest = { },
        properties = DialogProperties(
            dismissOnBackPress = config.dismissOnBackPress,
            dismissOnClickOutside = config.dismissOnClickOutside
        )
    ) {
        Card(
            shape = RoundedCornerShape(12.dp),
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
        ) {
            Column(
                modifier = Modifier.padding(32.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                if (config.showProgress) {
                    // 带进度
                    LinearProgressIndicator(
                        progress = { config.progress },
                        modifier = Modifier.width(120.dp),
                        color = MaterialTheme.colorScheme.primary
                    )
                } else {
                    // 不确定进度
                    CircularProgressIndicator(
                        modifier = Modifier.size(48.dp),
                        color = MaterialTheme.colorScheme.primary
                    )
                }
                
                Spacer(Modifier.height(16.dp))
                
                Text(
                    text = config.message,
                    style = ComponentStyles.Dialog.contentStyle,
                    color = MaterialTheme.colorScheme.onSurface
                )
            }
        }
    }
}

// ==================== 底部弹窗 ====================

/**
 * 底部弹窗
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun CommonBottomSheet(
    config: BottomSheetConfig,
    onDismiss: () -> Unit
) {
    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = rememberModalBottomSheetState(
            skipPartiallyExpanded = config.skipPartiallyExpanded
        ),
        dragHandle = if (config.showDragHandle) {
            { BottomSheetDragHandle() }
        } else null,
        shape = RoundedCornerShape(
            topStart = ComponentStyles.BottomSheet.cornerRadius,
            topEnd = ComponentStyles.BottomSheet.cornerRadius
        ),
        containerColor = MaterialTheme.colorScheme.surface
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(bottom = 24.dp)
        ) {
            // 标题
            config.title?.let { title ->
                Text(
                    text = title,
                    style = ComponentStyles.Dialog.titleStyle,
                    color = MaterialTheme.colorScheme.onSurface,
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = ComponentStyles.BottomSheet.paddingHorizontal)
                        .padding(bottom = 8.dp)
                )
            }
            
            // 内容
            config.content()
        }
    }
}

/**
 * 底部弹窗拖拽条
 */
@Composable
fun BottomSheetDragHandle(
    modifier: Modifier = Modifier
) {
    Box(
        modifier = modifier
            .padding(vertical = 12.dp)
            .width(ComponentStyles.BottomSheet.dragHandleWidth)
            .height(ComponentStyles.BottomSheet.dragHandleHeight)
            .clip(RoundedCornerShape(2.dp))
            .background(ComponentStyles.BottomSheet.dragHandleColor)
    )
}

// ==================== 日期选择器 ====================

/**
 * 日期选择弹窗
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun DatePickerDialog(
    config: DatePickerConfig,
    onDismiss: () -> Unit
) {
    val datePickerState = rememberDatePickerState(
        initialSelectedDateMillis = config.initialDate,
        yearRange = IntRange(1900, 2100)
    )
    
    DatePickerDialog(
        onDismissRequest = onDismiss,
        confirmButton = {
            TextButton(
                onClick = {
                    datePickerState.selectedDateMillis?.let {
                        config.onDateSelected(it)
                    }
                    onDismiss()
                }
            ) {
                Text("确定")
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text("取消")
            }
        }
    ) {
        DatePicker(
            state = datePickerState,
            title = {
                Text(
                    text = config.title,
                    style = ComponentStyles.Dialog.titleStyle,
                    modifier = Modifier.padding(16.dp)
                )
            }
        )
    }
}

// ==================== 时间选择器 ====================

/**
 * 时间选择弹窗
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun TimePickerDialog(
    config: TimePickerConfig,
    onDismiss: () -> Unit
) {
    val timePickerState = rememberTimePickerState(
        initialHour = config.initialHour,
        initialMinute = config.initialMinute,
        is24Hour = config.is24Hour
    )
    
    Dialog(onDismissRequest = onDismiss) {
        Card(
            shape = RoundedCornerShape(16.dp),
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
        ) {
            Column(
                modifier = Modifier.padding(24.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Text(
                    text = config.title,
                    style = ComponentStyles.Dialog.titleStyle,
                    color = MaterialTheme.colorScheme.onSurface
                )
                
                Spacer(Modifier.height(16.dp))
                
                TimePicker(
                    state = timePickerState,
                    modifier = Modifier.padding(16.dp)
                )
                
                Spacer(Modifier.height(16.dp))
                
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.End
                ) {
                    TextButton(onClick = onDismiss) {
                        Text("取消")
                    }
                    Spacer(Modifier.width(8.dp))
                    Button(
                        onClick = {
                            config.onTimeSelected(timePickerState.hour, timePickerState.minute)
                            onDismiss()
                        }
                    ) {
                        Text("确定")
                    }
                }
            }
        }
    }
}

// ==================== 级联选择器 ====================

/**
 * 级联选择弹窗
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun <T> CascaderDialog(
    config: CascaderConfig<T>,
    onDismiss: () -> Unit
) {
    var selectedPath by remember { mutableStateOf<List<CascaderOption<T>>>(emptyList()) }
    var currentLevel by remember { mutableStateOf(0) }
    var currentOptions by remember { mutableStateOf(config.options) }
    
    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = rememberModalBottomSheetState()
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .heightIn(max = 400.dp)
        ) {
            // 标题栏
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 12.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                TextButton(onClick = onDismiss) {
                    Text("取消")
                }
                
                Text(
                    text = config.title,
                    style = ComponentStyles.Dialog.titleStyle
                )
                
                TextButton(
                    onClick = {
                        config.onSelected(selectedPath)
                        onDismiss()
                    },
                    enabled = selectedPath.isNotEmpty()
                ) {
                    Text("确定")
                }
            }
            
            HorizontalDivider()
            
            // 已选择的路径
            if (selectedPath.isNotEmpty()) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp, vertical = 8.dp),
                    horizontalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    selectedPath.forEachIndexed { index, option ->
                        Text(
                            text = option.label,
                            style = MaterialTheme.typography.bodyMedium,
                            color = if (index == selectedPath.lastIndex) 
                                MaterialTheme.colorScheme.primary 
                            else 
                                MaterialTheme.colorScheme.onSurfaceVariant
                        )
                        if (index < selectedPath.lastIndex) {
                            Text(
                                text = ">",
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }
                }
                HorizontalDivider()
            }
            
            // 选项列表
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .weight(1f)
            ) {
                currentOptions.forEach { option ->
                    val isSelected = selectedPath.getOrNull(currentLevel)?.value == option.value
                    
                    ListItem(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clickable {
                                // 更新选中路径
                                selectedPath = if (currentLevel < selectedPath.size) {
                                    selectedPath.subList(0, currentLevel) + option
                                } else {
                                    selectedPath + option
                                }
                                
                                // 如果有子选项，进入下一级
                                if (!option.children.isNullOrEmpty()) {
                                    currentOptions = option.children
                                    currentLevel++
                                } else {
                                    // 没有子选项，可以选择确定
                                    selectedPath = selectedPath
                                }
                            },
                        headlineContent = {
                            Text(
                                text = option.label,
                                color = if (isSelected) 
                                    MaterialTheme.colorScheme.primary 
                                else 
                                    MaterialTheme.colorScheme.onSurface
                            )
                        },
                        trailingContent = {
                            if (isSelected) {
                                Icon(
                                    imageVector = androidx.compose.material.icons.Icons.Default.Check,
                                    contentDescription = null,
                                    tint = MaterialTheme.colorScheme.primary
                                )
                            } else if (!option.children.isNullOrEmpty()) {
                                Icon(
                                    imageVector = androidx.compose.material.icons.Icons.Default.ArrowForward,
                                    contentDescription = null,
                                    tint = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                        }
                    )
                }
            }
        }
    }
}

// ==================== 扩展函数 ====================

/**
 * 快速显示确认弹窗
 */
@Composable
fun rememberDialogState(): DialogManager {
    return remember { DialogManager() }
}
