package com.chat.app.ui.theme

import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

/**
 * 组件统一样式定义
 * 
 * 包含：
 * - 按钮样式
 * - 输入框样式
 * - 卡片样式
 * - 列表项样式
 * - 弹窗样式
 */
object ComponentStyles {

    // ==================== 颜色扩展 ====================
    
    /**
     * 功能色
     */
    object Colors {
        // 主色系
        val Primary = Color(0xFF07C160)
        val PrimaryDark = Color(0xFF06AD56)
        val PrimaryLight = Color(0xFFE8F8EE)
        
        // 功能色
        val Success = Color(0xFF07C160)
        val Warning = Color(0xFFFF9800)
        val Error = Color(0xFFF44336)
        val Info = Color(0xFF2196F3)
        
        // 文字色
        val TextPrimary = Color(0xFF1A1A1A)
        val TextSecondary = Color(0xFF666666)
        val TextHint = Color(0xFF999999)
        val TextDisabled = Color(0xFFCCCCCC)
        
        // 背景色
        val BgPage = Color(0xFFF5F5F5)
        val BgWhite = Color(0xFFFFFFFF)
        val BgMask = Color(0x80000000)
        
        // 分割线
        val Divider = Color(0xFFEEEEEE)
        val DividerDark = Color(0xFFCCCCCC)
        
        // 红包色
        val RedPacket = Color(0xFFE53935)
        val RedPacketGold = Color(0xFFFFD700)
        
        // 深色模式颜色
        object Dark {
            val Background = Color(0xFF121212)
            val Surface = Color(0xFF1E1E1E)
            val TextPrimary = Color(0xFFFFFFFF)
            val TextSecondary = Color(0xFFB0B0B0)
            val Divider = Color(0xFF333333)
        }
    }

    // ==================== 按钮样式 ====================
    
    /**
     * 按钮样式
     */
    object Button {
        // 高度
        val heightLarge: Dp = 56.dp
        val heightMedium: Dp = 48.dp
        val heightSmall: Dp = 36.dp
        
        // 圆角
        val cornerRadius: Dp = 24.dp
        val cornerRadiusSmall: Dp = 8.dp
        
        // 内边距
        val paddingHorizontal: Dp = 24.dp
        val paddingVertical: Dp = 12.dp
        
        // 文字样式
        val textStyleLarge = TextStyle(
            fontSize = 18.sp,
            fontWeight = FontWeight.Medium
        )
        val textStyleMedium = TextStyle(
            fontSize = 16.sp,
            fontWeight = FontWeight.Medium
        )
        val textStyleSmall = TextStyle(
            fontSize = 14.sp,
            fontWeight = FontWeight.Medium
        )
        
        // 主按钮颜色
        val primaryBackgroundColor = Primary
        val primaryContentColor = Color.White
        
        // 次按钮颜色
        val secondaryBackgroundColor = PrimaryLight
        val secondaryContentColor = Primary
        
        // 文本按钮颜色
        val textContentColor = Primary
        
        // 禁用颜色
        val disabledBackgroundColor = Color(0xFFCCCCCC)
        val disabledContentColor = Color(0xFFFFFFFF)
    }

    // ==================== 输入框样式 ====================
    
    /**
     * 输入框样式
     */
    object TextField {
        // 高度
        val height: Dp = 48.dp
        val heightSmall: Dp = 40.dp
        
        // 圆角
        val cornerRadius: Dp = 8.dp
        val cornerRadiusRound: Dp = 24.dp
        
        // 内边距
        val paddingHorizontal: Dp = 16.dp
        val paddingVertical: Dp = 12.dp
        
        // 文字样式
        val textStyle = TextStyle(
            fontSize = 16.sp
        )
        val hintStyle = TextStyle(
            fontSize = 16.sp,
            color = TextHint
        )
        val labelStyle = TextStyle(
            fontSize = 14.sp,
            color = TextSecondary
        )
        val errorStyle = TextStyle(
            fontSize = 12.sp,
            color = Error
        )
        
        // 边框
        val borderWidth: Dp = 1.dp
        val borderColor = Color(0xFFE0E0E0)
        val focusedBorderColor = Primary
        val errorBorderColor = Error
    }

    // ==================== 卡片样式 ====================
    
    /**
     * 卡片样式
     */
    object Card {
        // 圆角
        val cornerRadiusSmall: Dp = 4.dp
        val cornerRadiusMedium: Dp = 8.dp
        val cornerRadiusLarge: Dp = 12.dp
        val cornerRadiusExtraLarge: Dp = 16.dp
        
        // 内边距
        val paddingSmall: Dp = 8.dp
        val paddingMedium: Dp = 12.dp
        val paddingLarge: Dp = 16.dp
        
        // 阴影
        val elevationSmall: Dp = 1.dp
        val elevationMedium: Dp = 4.dp
        val elevationLarge: Dp = 8.dp
        
        // 背景
        val backgroundColor = Color.White
    }

    // ==================== 列表项样式 ====================
    
    /**
     * 列表项样式
     */
    object ListItem {
        // 高度
        val heightSmall: Dp = 48.dp
        val heightMedium: Dp = 56.dp
        val heightLarge: Dp = 64.dp
        val heightExtraLarge: Dp = 72.dp
        
        // 内边距
        val paddingHorizontal: Dp = 16.dp
        val paddingVertical: Dp = 12.dp
        
        // 图标大小
        val iconSizeSmall: Dp = 20.dp
        val iconSizeMedium: Dp = 24.dp
        val iconSizeLarge: Dp = 32.dp
        
        // 头像大小
        val avatarSizeSmall: Dp = 36.dp
        val avatarSizeMedium: Dp = 44.dp
        val avatarSizeLarge: Dp = 56.dp
        
        // 文字样式
        val titleStyle = TextStyle(
            fontSize = 16.sp,
            fontWeight = FontWeight.Normal
        )
        val subtitleStyle = TextStyle(
            fontSize = 14.sp,
            color = TextSecondary
        )
        val captionStyle = TextStyle(
            fontSize = 12.sp,
            color = TextHint
        )
    }

    // ==================== 弹窗样式 ====================
    
    /**
     * 弹窗样式
     */
    object Dialog {
        // 宽度
        val widthSmall: Dp = 280.dp
        val widthMedium: Dp = 320.dp
        val widthLarge: Dp = 360.dp
        
        // 圆角
        val cornerRadius: Dp = 16.dp
        
        // 内边距
        val paddingHorizontal: Dp = 24.dp
        val paddingVertical: Dp = 20.dp
        
        // 标题样式
        val titleStyle = TextStyle(
            fontSize = 18.sp,
            fontWeight = FontWeight.Medium
        )
        // 内容样式
        val contentStyle = TextStyle(
            fontSize = 16.sp,
            color = TextSecondary
        )
        
        // 按钮高度
        val buttonHeight: Dp = 44.dp
    }
    
    /**
     * 底部弹窗样式
     */
    object BottomSheet {
        // 圆角
        val cornerRadius: Dp = 16.dp
        
        // 拖拽条
        val dragHandleWidth: Dp = 32.dp
        val dragHandleHeight: Dp = 4.dp
        val dragHandleColor = Color(0xFFDDDDDD)
        
        // 内边距
        val paddingHorizontal: Dp = 16.dp
        val paddingVertical: Dp = 8.dp
    }

    // ==================== Toast样式 ====================
    
    /**
     * Toast样式
     */
    object Toast {
        // 圆角
        val cornerRadius: Dp = 8.dp
        
        // 内边距
        val paddingHorizontal: Dp = 16.dp
        val paddingVertical: Dp = 10.dp
        
        // 背景
        val backgroundColor = Color(0xE6333333)
        
        // 文字样式
        val textStyle = TextStyle(
            fontSize = 14.sp,
            color = Color.White
        )
        
        // 持续时间
        const val durationShort = 2000
        const val durationLong = 3500
    }

    // ==================== 图标样式 ====================
    
    /**
     * 图标样式
     */
    object Icon {
        // 大小
        val tiny: Dp = 12.dp
        val extraSmall: Dp = 16.dp
        val small: Dp = 20.dp
        val medium: Dp = 24.dp
        val large: Dp = 32.dp
        val extraLarge: Dp = 48.dp
        val huge: Dp = 64.dp
    }

    // ==================== 分割线样式 ====================
    
    /**
     * 分割线样式
     */
    object Divider {
        // 高度
        val height: Dp = 0.5.dp
        val heightMedium: Dp = 1.dp
        val heightLarge: Dp = 8.dp
        
        // 颜色
        val color = Color(0xFFEEEEEE)
        
        // 间距
        val indentSmall: Dp = 16.dp
        val indentMedium: Dp = 32.dp
        val indentLarge: Dp = 48.dp
    }
}
