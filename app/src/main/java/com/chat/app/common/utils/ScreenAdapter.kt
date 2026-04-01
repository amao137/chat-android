package com.chat.app.common.utils

import android.app.Activity
import android.content.Context
import android.content.res.Configuration
import android.util.DisplayMetrics
import android.view.WindowManager
import androidx.compose.runtime.Composable
import androidx.compose.runtime.ReadOnlyComposable
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp

/**
 * 设备类型
 */
enum class DeviceType {
    PHONE,          // 普通手机
    PHONE_LARGE,    // 大屏手机
    TABLET_SMALL,   // 小平板
    TABLET,         // 标准平板
    TABLET_LARGE,   // 大平板
    FOLDABLE        // 折叠屏
}

/**
 * 屏幕方向
 */
enum class ScreenOrientation {
    PORTRAIT,       // 竖屏
    LANDSCAPE       // 横屏
}

/**
 * 屏幕尺寸分类（Google推荐）
 */
enum class WindowSizeClass(val widthDp: IntRange) {
    COMPACT(0..599),        // 手机竖屏
    MEDIUM(600..839),       // 手机横屏/小平板
    EXPANDED(840..Int.MAX_VALUE) // 平板/折叠屏
}

/**
 * 设备屏幕信息
 */
data class ScreenInfo(
    val widthPx: Int,
    val heightPx: Int,
    val widthDp: Int,
    val heightDp: Int,
    val density: Float,
    val scaledDensity: Float,
    val densityDpi: Int,
    val deviceType: DeviceType,
    val orientation: ScreenOrientation,
    val windowSizeClass: WindowSizeClass,
    val aspectRatio: Float  // 宽高比
) {
    // 是否是手机
    fun isPhone(): Boolean = deviceType == DeviceType.PHONE || deviceType == DeviceType.PHONE_LARGE
    
    // 是否是平板
    fun isTablet(): Boolean = deviceType in listOf(DeviceType.TABLET_SMALL, DeviceType.TABLET, DeviceType.TABLET_LARGE)
    
    // 是否是折叠屏
    fun isFoldable(): Boolean = deviceType == DeviceType.FOLDABLE
    
    // 是否是特殊比例屏幕（长宽比超过16:9或低于4:3）
    fun isSpecialAspectRatio(): Boolean {
        return aspectRatio > 16f/9f || aspectRatio < 4f/3f
    }
}

/**
 * 屏幕适配工具类
 */
object ScreenAdapter {
    
    // 常见手机屏幕尺寸参考（dp）
    private val PHONE_SIZES = mapOf(
        // iPhone
        "iPhone 14/15" to Pair(393, 852),
        "iPhone 14/15 Plus" to Pair(428, 926),
        "iPhone 14/15 Pro Max" to Pair(430, 932),
        // 华为
        "Huawei P60/Mate 60" to Pair(396, 864),
        "Huawei Mate 60 Pro" to Pair(440, 956),
        // 小米
        "Xiaomi 14" to Pair(393, 873),
        "Xiaomi 14 Pro" to Pair(412, 892),
        "Xiaomi 14 Ultra" to Pair(412, 892),
        // OPPO
        "OPPO Find X7" to Pair(393, 873),
        "OPPO Reno 11" to Pair(393, 843),
        // vivo
        "vivo X100" to Pair(393, 873),
        "vivo X100 Pro" to Pair(396, 864),
        // 一加
        "OnePlus 12" to Pair(412, 892),
        "OnePlus 12R" to Pair(393, 873)
    )
    
    // 标准设计稿尺寸（以iPhone 14为基准）
    const val DESIGN_WIDTH = 393f
    const val DESIGN_HEIGHT = 852f
    
    // 特殊平板尺寸参考
    private val TABLET_SIZES = mapOf(
        "iPad Pro 12.9" to Pair(1024, 1366),
        "iPad Pro 11" to Pair(834, 1194),
        "iPad Air" to Pair(820, 1180),
        "iPad mini" to Pair(744, 1133),
        "Huawei MatePad Pro 13.2" to Pair(1008, 1464),
        "Huawei MatePad Pro 11" to Pair(820, 1180),
        "Xiaomi Pad 6" to Pair(820, 1180),
        "OPPO Pad 2" to Pair(820, 1180),
        "vivo Pad 3" to Pair(820, 1180)
    )
    
    private var screenInfo: ScreenInfo? = null
    
    /**
     * 初始化屏幕适配
     */
    fun init(context: Context) {
        screenInfo = getScreenInfo(context)
    }
    
    /**
     * 获取屏幕信息
     */
    fun getScreenInfo(context: Context): ScreenInfo {
        screenInfo?.let { return it }
        
        val windowManager = context.getSystemService(Context.WINDOW_SERVICE) as WindowManager
        val displayMetrics = DisplayMetrics()
        
        @Suppress("DEPRECATION")
        windowManager.defaultDisplay.getRealMetrics(displayMetrics)
        
        val widthPx = displayMetrics.widthPixels
        val heightPx = displayMetrics.heightPixels
        val density = displayMetrics.density
        val scaledDensity = displayMetrics.scaledDensity
        val densityDpi = displayMetrics.densityDpi
        
        val widthDp = (widthPx / density).toInt()
        val heightDp = (heightPx / density).toInt()
        
        val orientation = if (widthPx < heightPx) ScreenOrientation.PORTRAIT else ScreenOrientation.LANDSCAPE
        val windowSizeClass = when {
            widthDp < 600 -> WindowSizeClass.COMPACT
            widthDp < 840 -> WindowSizeClass.MEDIUM
            else -> WindowSizeClass.EXPANDED
        }
        
        val deviceType = determineDeviceType(widthDp, heightDp, densityDpi)
        val aspectRatio = if (widthPx > heightPx) widthPx.toFloat() / heightPx else heightPx.toFloat() / widthPx
        
        return ScreenInfo(
            widthPx = widthPx,
            heightPx = heightPx,
            widthDp = widthDp,
            heightDp = heightDp,
            density = density,
            scaledDensity = scaledDensity,
            densityDpi = densityDpi,
            deviceType = deviceType,
            orientation = orientation,
            windowSizeClass = windowSizeClass,
            aspectRatio = aspectRatio
        )
    }
    
    /**
     * 判断设备类型
     */
    private fun determineDeviceType(widthDp: Int, heightDp: Int, densityDpi: Int): DeviceType {
        val screenWidth = if (widthDp < heightDp) widthDp else heightDp
        val screenHeight = if (widthDp < heightDp) heightDp else widthDp
        
        return when {
            // 折叠屏判断：屏幕宽度在600-900之间展开
            screenWidth in 600..900 && screenHeight > 1000 -> DeviceType.FOLDABLE
            // 大屏手机：宽度400+
            screenWidth >= 400 && screenWidth < 600 -> DeviceType.PHONE_LARGE
            // 普通手机：宽度<400
            screenWidth < 400 -> DeviceType.PHONE
            // 小平板：600-700
            screenWidth in 600..700 -> DeviceType.TABLET_SMALL
            // 标准平板：700-900
            screenWidth in 700..900 -> DeviceType.TABLET
            // 大平板：900+
            screenWidth > 900 -> DeviceType.TABLET_LARGE
            else -> DeviceType.PHONE
        }
    }
    
    /**
     * dp转px（带适配）
     * 根据设计稿宽度进行等比缩放
     */
    fun dp2px(context: Context, dp: Float): Float {
        val info = getScreenInfo(context)
        val scale = info.widthPx / DESIGN_WIDTH
        return dp * scale
    }
    
    /**
     * px转dp
     */
    fun px2dp(context: Context, px: Float): Float {
        val info = getScreenInfo(context)
        return px / info.density
    }
    
    /**
     * sp转px（字体适配）
     */
    fun sp2px(context: Context, sp: Float): Float {
        val info = getScreenInfo(context)
        return sp * info.scaledDensity
    }
    
    /**
     * px转sp
     */
    fun px2sp(context: Context, px: Float): Float {
        val info = getScreenInfo(context)
        return px / info.scaledDensity
    }
    
    /**
     * 获取宽度缩放比例
     */
    fun getWidthScale(context: Context): Float {
        val info = getScreenInfo(context)
        return info.widthPx / DESIGN_WIDTH
    }
    
    /**
     * 获取高度缩放比例
     */
    fun getHeightScale(context: Context): Float {
        val info = getScreenInfo(context)
        return info.heightPx / DESIGN_HEIGHT
    }
    
    /**
     * 获取适配后的尺寸
     * 用于特殊屏幕的适配
     */
    fun getAdaptedSize(context: Context, designSize: Float, isWidth: Boolean = true): Float {
        val info = getScreenInfo(context)
        val scale = if (isWidth) getWidthScale(context) else getHeightScale(context)
        
        // 特殊比例屏幕使用较小缩放比例
        return if (info.isSpecialAspectRatio()) {
            designSize * minOf(getWidthScale(context), getHeightScale(context))
        } else {
            designSize * scale
        }
    }
}

/**
 * Composable扩展：获取屏幕信息
 */
@Composable
@ReadOnlyComposable
fun rememberScreenInfo(): ScreenInfo {
    val context = LocalContext.current
    return ScreenAdapter.getScreenInfo(context)
}

/**
 * Composable扩展：获取设备类型
 */
@Composable
@ReadOnlyComposable
fun rememberDeviceType(): DeviceType {
    return rememberScreenInfo().deviceType
}

/**
 * Composable扩展：获取窗口尺寸类
 */
@Composable
@ReadOnlyComposable
fun rememberWindowSizeClass(): WindowSizeClass {
    return rememberScreenInfo().windowSizeClass
}

/**
 * Composable扩展：判断是否是平板
 */
@Composable
@ReadOnlyComposable
fun isTablet(): Boolean {
    return rememberScreenInfo().isTablet()
}

/**
 * Composable扩展：判断是否是手机
 */
@Composable
@ReadOnlyComposable
fun isPhone(): Boolean {
    return rememberScreenInfo().isPhone()
}

/**
 * 适配尺寸扩展函数
 */
@Composable
fun Dp.adapted(): Dp {
    val context = LocalContext.current
    val scale = ScreenAdapter.getWidthScale(context)
    return (value * scale).dp
}
