package com.chat.app.ui.theme

import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp

/**
 * 间距常量
 */
object Dimens {
    // 通用间距
    val paddingExtraSmall: Dp = 4.dp
    val paddingSmall: Dp = 8.dp
    val paddingMedium: Dp = 12.dp
    val paddingLarge: Dp = 16.dp
    val paddingExtraLarge: Dp = 24.dp
    val paddingHuge: Dp = 32.dp

    // 列表间距
    val listItemPadding: PaddingValues = PaddingValues(horizontal = 16.dp, vertical = 12.dp)
    val listItemPaddingSmall: PaddingValues = PaddingValues(horizontal = 12.dp, vertical = 8.dp)

    // 卡片圆角
    val cardCornerRadius: Dp = 12.dp

    // 头像大小
    val avatarSmall: Dp = 32.dp
    val avatarMedium: Dp = 48.dp
    val avatarLarge: Dp = 64.dp
    val avatarExtraLarge: Dp = 80.dp

    // 图标大小
    val iconSmall: Dp = 16.dp
    val iconMedium: Dp = 24.dp
    val iconLarge: Dp = 32.dp
    val iconExtraLarge: Dp = 48.dp

    // 分割线
    val dividerHeight: Dp = 0.5.dp

    // Toolbar高度
    val toolbarHeight: Dp = 56.dp

    // 底部导航高度
    val bottomNavHeight: Dp = 56.dp

    // 输入框高度
    val inputHeight: Dp = 48.dp

    // 按钮高度
    val buttonHeight: Dp = 48.dp
    val buttonHeightSmall: Dp = 36.dp
}
