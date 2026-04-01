package com.chat.app.common.image

import android.content.Context
import android.graphics.drawable.Drawable
import android.widget.ImageView
import coil.ImageLoader
import coil.decode.SvgDecoder
import coil.request.ImageRequest
import coil.transform.CircleCropTransformation
import coil.transform.RoundedCornersTransformation
import com.chat.app.R

/**
 * 图片加载工具类 - 基于Coil封装
 * Coil: https://coil-kt.github.io/coil/
 */
object ImageLoader {

    /**
     * 加载图片
     */
    fun load(
        imageView: ImageView,
        url: String?,
        placeholder: Int = R.drawable.ic_image_default,
        error: Int = R.drawable.ic_image_default
    ) {
        val request = ImageRequest.Builder(imageView.context)
            .data(url)
            .placeholder(placeholder)
            .error(error)
            .target(imageView)
            .build()
        
        imageView.context.imageLoader.enqueue(request)
    }

    /**
     * 加载头像 - 圆形裁剪
     */
    fun loadAvatar(
        imageView: ImageView,
        url: String?
    ) {
        val request = ImageRequest.Builder(imageView.context)
            .data(url)
            .placeholder(R.drawable.ic_avatar_default)
            .error(R.drawable.ic_avatar_default)
            .transformations(CircleCropTransformation())
            .target(imageView)
            .build()
        
        imageView.context.imageLoader.enqueue(request)
    }

    /**
     * 加载头像 - 带自定义默认图
     */
    fun loadAvatar(
        imageView: ImageView,
        url: String?,
        placeholderRes: Int
    ) {
        val request = ImageRequest.Builder(imageView.context)
            .data(url)
            .placeholder(placeholderRes)
            .error(placeholderRes)
            .transformations(CircleCropTransformation())
            .target(imageView)
            .build()
        
        imageView.context.imageLoader.enqueue(request)
    }

    /**
     * 加载图片 - 圆角
     */
    fun loadRounded(
        imageView: ImageView,
        url: String?,
        radius: Int = 8
    ) {
        // dp转px
        val radiusPx = (radius * imageView.context.resources.displayMetrics.density).toInt()
        
        val request = ImageRequest.Builder(imageView.context)
            .data(url)
            .placeholder(R.drawable.ic_image_default)
            .error(R.drawable.ic_image_default)
            .transformations(RoundedCornersTransformation(radiusPx.toFloat()))
            .target(imageView)
            .build()
        
        imageView.context.imageLoader.enqueue(request)
    }

    /**
     * 加载图片 - 带回调
     */
    fun loadWithCallback(
        imageView: ImageView,
        url: String?,
        onSuccess: (() -> Unit)? = null,
        onError: (() -> Unit)? = null
    ) {
        val request = ImageRequest.Builder(imageView.context)
            .data(url)
            .placeholder(R.drawable.ic_image_default)
            .error(R.drawable.ic_image_default)
            .target(
                onStart = { /* 开始加载 */ },
                onSuccess = { 
                    imageView.setImageDrawable(it as? Drawable)
                    onSuccess?.invoke() 
                },
                onError = { 
                    imageView.setImageResource(R.drawable.ic_image_default)
                    onError?.invoke() 
                }
            )
            .build()
        
        imageView.context.imageLoader.enqueue(request)
    }

    /**
     * 加载本地资源图片
     */
    fun loadResource(
        imageView: ImageView,
        resId: Int
    ) {
        val request = ImageRequest.Builder(imageView.context)
            .data(resId)
            .target(imageView)
            .build()
        
        imageView.context.imageLoader.enqueue(request)
    }

    /**
     * 加载SVG图片
     */
    fun loadSvg(
        imageView: ImageView,
        url: String?
    ) {
        val imageLoader = ImageLoader.Builder(imageView.context)
            .components {
                add(SvgDecoder.Factory())
            }
            .build()
        
        val request = ImageRequest.Builder(imageView.context)
            .data(url)
            .target(imageView)
            .build()
        
        imageLoader.enqueue(request)
    }

    /**
     * 清除图片缓存
     */
    fun clearCache(context: Context) {
        context.imageLoader.memoryCache?.clear()
    }

    /**
     * 清除磁盘缓存
     */
    suspend fun clearDiskCache(context: Context) {
        context.imageLoader.diskCache?.clear()
    }

    /**
     * 预加载图片
     */
    fun preload(
        context: Context,
        url: String?,
        width: Int = -1,
        height: Int = -1
    ) {
        val request = ImageRequest.Builder(context)
            .data(url)
            .size(width, height)
            .build()
        
        context.imageLoader.enqueue(request)
    }
}

/**
 * ImageView扩展函数
 */
fun ImageView.loadImage(
    url: String?,
    placeholder: Int = R.drawable.ic_image_default
) {
    ImageLoader.load(this, url, placeholder)
}

fun ImageView.loadAvatar(
    url: String?
) {
    ImageLoader.loadAvatar(this, url)
}

fun ImageView.loadRounded(
    url: String?,
    radius: Int = 8
) {
    ImageLoader.loadRounded(this, url, radius)
}