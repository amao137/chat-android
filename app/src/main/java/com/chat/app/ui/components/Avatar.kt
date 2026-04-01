package com.chat.app.ui.components

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Person
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.unit.Dp
import coil.compose.AsyncImage
import com.chat.app.R
import com.chat.app.ui.theme.*

/**
 * 头像组件
 */
@Composable
fun AppAvatar(
    url: String?,
    modifier: Modifier = Modifier,
    size: Dp = Dimens.avatarMedium,
    onClick: (() -> Unit)? = null
) {
    val avatarModifier = modifier
        .size(size)
        .clip(CircleShape)

    AsyncImage(
        model = url,
        contentDescription = "Avatar",
        modifier = avatarModifier,
        contentScale = ContentScale.Crop,
        placeholder = painterResource(R.drawable.ic_avatar_default),
        error = painterResource(R.drawable.ic_avatar_default)
    )
}

/**
 * 带状态的头像（在线/离线）
 */
@Composable
fun AppAvatarWithStatus(
    url: String?,
    isOnline: Boolean,
    modifier: Modifier = Modifier,
    size: Dp = Dimens.avatarMedium,
    onClick: (() -> Unit)? = null
) {
    Box(modifier = modifier) {
        AppAvatar(
            url = url,
            size = size,
            onClick = onClick
        )
        
        // 在线状态点
        if (isOnline) {
            Box(
                modifier = Modifier
                    .align(androidx.compose.ui.Alignment.BottomEnd)
                    .size(size * 0.25f)
                    .clip(CircleShape)
            )
        }
    }
}

/**
 * 群组头像（显示多个成员头像）
 */
@Composable
fun GroupAvatar(
    urls: List<String?>,
    modifier: Modifier = Modifier,
    size: Dp = Dimens.avatarMedium
) {
    val itemSize = size * 0.45f
    
    Box(modifier = modifier.size(size)) {
        when (urls.size) {
            1 -> AppAvatar(url = urls[0], size = size)
            2 -> {
                AppAvatar(
                    url = urls.getOrNull(0),
                    size = itemSize,
                    modifier = Modifier.align(androidx.compose.ui.Alignment.TopStart)
                )
                AppAvatar(
                    url = urls.getOrNull(1),
                    size = itemSize,
                    modifier = Modifier.align(androidx.compose.ui.Alignment.BottomEnd)
                )
            }
            else -> {
                AppAvatar(
                    url = urls.getOrNull(0),
                    size = itemSize,
                    modifier = Modifier.align(androidx.compose.ui.Alignment.TopStart)
                )
                AppAvatar(
                    url = urls.getOrNull(1),
                    size = itemSize,
                    modifier = Modifier.align(androidx.compose.ui.Alignment.TopEnd)
                )
                AppAvatar(
                    url = urls.getOrNull(2),
                    size = itemSize,
                    modifier = Modifier.align(androidx.compose.ui.Alignment.BottomCenter)
                )
            }
        }
    }
}
