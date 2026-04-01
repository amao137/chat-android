package com.chat.app.ui.components

import androidx.compose.runtime.*
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.SharedFlow
import kotlinx.coroutines.flow.asSharedFlow
import javax.inject.Inject
import javax.inject.Singleton

/**
 * 弹窗类型
 */
enum class DialogType {
    COMMON,         // 普通提示弹窗
    LOADING,        // 加载弹窗
    BOTTOM_SHEET,   // 底部弹窗
    DATE_PICKER,    // 日期选择器
    TIME_PICKER,    // 时间选择器
    DATE_TIME_PICKER, // 日期时间选择器
    CASCADER,       // 级联选择器
    CUSTOM          // 自定义弹窗
}

/**
 * 弹窗配置基类
 */
sealed class DialogConfig {
    abstract val id: String
    abstract val type: DialogType
    abstract val dismissOnBackPress: Boolean
    abstract val dismissOnClickOutside: Boolean
}

/**
 * 普通弹窗配置
 */
data class CommonDialogConfig(
    override val id: String = java.util.UUID.randomUUID().toString(),
    override val type: DialogType = DialogType.COMMON,
    override val dismissOnBackPress: Boolean = true,
    override val dismissOnClickOutside: Boolean = true,
    val title: String? = null,
    val message: String? = null,
    val positiveText: String = "确定",
    val negativeText: String? = null,
    val neutralText: String? = null,
    val icon: Int? = null,          // 图标资源ID
    val isCancelable: Boolean = true,
    val onPositiveClick: (() -> Unit)? = null,
    val onNegativeClick: (() -> Unit)? = null,
    val onNeutralClick: (() -> Unit)? = null,
    val onDismiss: (() -> Unit)? = null
) : DialogConfig()

/**
 * 加载弹窗配置
 */
data class LoadingDialogConfig(
    override val id: String = java.util.UUID.randomUUID().toString(),
    override val type: DialogType = DialogType.LOADING,
    override val dismissOnBackPress: Boolean = false,
    override val dismissOnClickOutside: Boolean = false,
    val message: String = "加载中...",
    val showProgress: Boolean = false,
    val progress: Float = 0f
) : DialogConfig()

/**
 * 底部弹窗配置
 */
data class BottomSheetConfig(
    override val id: String = java.util.UUID.randomUUID().toString(),
    override val type: DialogType = DialogType.BOTTOM_SHEET,
    override val dismissOnBackPress: Boolean = true,
    override val dismissOnClickOutside: Boolean = true,
    val title: String? = null,
    val showDragHandle: Boolean = true,
    val skipPartiallyExpanded: Boolean = false,
    val content: @Composable () -> Unit = {}
) : DialogConfig()

/**
 * 日期选择器配置
 */
data class DatePickerConfig(
    override val id: String = java.util.UUID.randomUUID().toString(),
    override val type: DialogType = DialogType.DATE_PICKER,
    override val dismissOnBackPress: Boolean = true,
    override val dismissOnClickOutside: Boolean = true,
    val title: String = "选择日期",
    val initialDate: Long = System.currentTimeMillis(),
    val minDate: Long? = null,
    val maxDate: Long? = null,
    val format: String = "yyyy-MM-dd",
    val onDateSelected: (Long) -> Unit = {}
) : DialogConfig()

/**
 * 时间选择器配置
 */
data class TimePickerConfig(
    override val id: String = java.util.UUID.randomUUID().toString(),
    override val type: DialogType = DialogType.TIME_PICKER,
    override val dismissOnBackPress: Boolean = true,
    override val dismissOnClickOutside: Boolean = true,
    val title: String = "选择时间",
    val initialHour: Int = 0,
    val initialMinute: Int = 0,
    val is24Hour: Boolean = true,
    val onTimeSelected: (hour: Int, minute: Int) -> Unit = { _, _ -> }
) : DialogConfig()

/**
 * 级联选择器配置
 */
data class CascaderConfig<T>(
    override val id: String = java.util.UUID.randomUUID().toString(),
    override val type: DialogType = DialogType.CASCADER,
    override val dismissOnBackPress: Boolean = true,
    override val dismissOnClickOutside: Boolean = true,
    val title: String = "请选择",
    val options: List<CascaderOption<T>> = emptyList(),
    val selectedValues: List<T> = emptyList(),
    val onSelected: (List<CascaderOption<T>>) -> Unit = {}
) : DialogConfig()

/**
 * 级联选项
 */
data class CascaderOption<T>(
    val value: T,
    val label: String,
    val children: List<CascaderOption<T>>? = null
)

/**
 * 弹窗状态
 */
data class DialogState(
    val config: DialogConfig,
    val isVisible: Boolean = true
)

/**
 * 统一弹窗管理器
 * 
 * 使用方法：
 * 1. 在Application中注入单例
 * 2. 在根Composable中使用DialogHost监听弹窗状态
 * 3. 通过showXxx方法显示弹窗
 * 4. 通过dismiss方法关闭弹窗
 */
@Singleton
class DialogManager @Inject constructor() {
    
    private val _dialogState = MutableSharedFlow<DialogState?>(replay = 1)
    val dialogState: SharedFlow<DialogState?> = _dialogState.asSharedFlow()
    
    // 当前显示的弹窗
    private var currentDialog: DialogState? = null
    
    /**
     * 显示普通弹窗
     */
    fun show(
        title: String? = null,
        message: String? = null,
        positiveText: String = "确定",
        negativeText: String? = null,
        neutralText: String? = null,
        onPositiveClick: (() -> Unit)? = null,
        onNegativeClick: (() -> Unit)? = null,
        onNeutralClick: (() -> Unit)? = null,
        onDismiss: (() -> Unit)? = null
    ) {
        show(CommonDialogConfig(
            title = title,
            message = message,
            positiveText = positiveText,
            negativeText = negativeText,
            neutralText = neutralText,
            onPositiveClick = onPositiveClick,
            onNegativeClick = onNegativeClick,
            onNeutralClick = onNeutralClick,
            onDismiss = onDismiss
        ))
    }
    
    /**
     * 显示确认弹窗
     */
    fun showConfirm(
        message: String,
        title: String? = "提示",
        confirmText: String = "确定",
        cancelText: String = "取消",
        onConfirm: () -> Unit,
        onCancel: (() -> Unit)? = null
    ) {
        show(CommonDialogConfig(
            title = title,
            message = message,
            positiveText = confirmText,
            negativeText = cancelText,
            onPositiveClick = onConfirm,
            onNegativeClick = onCancel
        ))
    }
    
    /**
     * 显示警告弹窗
     */
    fun showWarning(
        message: String,
        title: String = "警告",
        onConfirm: (() -> Unit)? = null
    ) {
        show(CommonDialogConfig(
            title = title,
            message = message,
            positiveText = "我知道了",
            onPositiveClick = onConfirm
        ))
    }
    
    /**
     * 显示错误弹窗
     */
    fun showError(
        message: String,
        title: String = "错误",
        onConfirm: (() -> Unit)? = null
    ) {
        show(CommonDialogConfig(
            title = title,
            message = message,
            positiveText = "确定",
            onPositiveClick = onConfirm
        ))
    }
    
    /**
     * 显示加载弹窗
     */
    fun showLoading(message: String = "加载中...") {
        show(LoadingDialogConfig(message = message))
    }
    
    /**
     * 显示带进度的加载弹窗
     */
    fun showLoadingWithProgress(message: String = "加载中...", progress: Float = 0f) {
        show(LoadingDialogConfig(
            message = message,
            showProgress = true,
            progress = progress
        ))
    }
    
    /**
     * 更新加载进度
     */
    fun updateProgress(progress: Float, message: String? = null) {
        currentDialog?.let { state ->
            if (state.config is LoadingDialogConfig) {
                val config = state.config as LoadingDialogConfig
                show(config.copy(
                    progress = progress,
                    message = message ?: config.message
                ))
            }
        }
    }
    
    /**
     * 显示底部弹窗
     */
    fun showBottomSheet(
        title: String? = null,
        content: @Composable () -> Unit
    ) {
        show(BottomSheetConfig(
            title = title,
            content = content
        ))
    }
    
    /**
     * 显示日期选择器
     */
    fun showDatePicker(
        title: String = "选择日期",
        initialDate: Long = System.currentTimeMillis(),
        minDate: Long? = null,
        maxDate: Long? = null,
        onDateSelected: (Long) -> Unit
    ) {
        show(DatePickerConfig(
            title = title,
            initialDate = initialDate,
            minDate = minDate,
            maxDate = maxDate,
            onDateSelected = onDateSelected
        ))
    }
    
    /**
     * 显示时间选择器
     */
    fun showTimePicker(
        title: String = "选择时间",
        initialHour: Int = 0,
        initialMinute: Int = 0,
        is24Hour: Boolean = true,
        onTimeSelected: (hour: Int, minute: Int) -> Unit
    ) {
        show(TimePickerConfig(
            title = title,
            initialHour = initialHour,
            initialMinute = initialMinute,
            is24Hour = is24Hour,
            onTimeSelected = onTimeSelected
        ))
    }
    
    /**
     * 显示级联选择器
     */
    fun <T> showCascader(
        title: String = "请选择",
        options: List<CascaderOption<T>>,
        selectedValues: List<T> = emptyList(),
        onSelected: (List<CascaderOption<T>>) -> Unit
    ) {
        show(CascaderConfig(
            title = title,
            options = options,
            selectedValues = selectedValues,
            onSelected = onSelected
        ))
    }
    
    /**
     * 显示弹窗
     */
    fun show(config: DialogConfig) {
        currentDialog = DialogState(config, true)
        _dialogState.tryEmit(currentDialog)
    }
    
    /**
     * 关闭弹窗
     */
    fun dismiss() {
        currentDialog?.config?.let { config ->
            when (config) {
                is CommonDialogConfig -> config.onDismiss?.invoke()
            }
        }
        currentDialog = null
        _dialogState.tryEmit(null)
    }
    
    /**
     * 是否有弹窗显示
     */
    fun isShowing(): Boolean = currentDialog != null
}
