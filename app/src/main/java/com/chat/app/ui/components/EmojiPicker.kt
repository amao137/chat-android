package com.chat.app.ui.components

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.withStyle
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

/**
 * 表情数据类
 */
data class Emoji(
    val emoji: String,
    val name: String
)

/**
 * 常用表情列表
 */
object EmojiData {
    val emojis = listOf(
        // 笑脸类
        Emoji("😀", "大笑"),
        Emoji("😃", "开心"),
        Emoji("😄", "快乐"),
        Emoji("😁", "咧嘴笑"),
        Emoji("😅", "苦笑"),
        Emoji("😂", "笑哭"),
        Emoji("🤣", "笑滚"),
        Emoji("😊", "微笑"),
        Emoji("😇", "天使"),
        
        // 爱心类
        Emoji("😍", "喜爱"),
        Emoji("🥰", "爱心脸"),
        Emoji("😘", "飞吻"),
        Emoji("😗", "亲亲"),
        Emoji("❤️", "红心"),
        Emoji("💕", "双心"),
        Emoji("💖", "闪心"),
        Emoji("💗", "心跳"),
        Emoji("💘", "丘比特"),
        
        // 难过类
        Emoji("😢", "哭泣"),
        Emoji("😥", "失望"),
        Emoji("😭", "大哭"),
        Emoji("😓", "汗颜"),
        Emoji("😞", "沮丧"),
        Emoji("😔", "沉思"),
        Emoji("💔", "心碎"),
        
        // 生气类
        Emoji("😠", "生气"),
        Emoji("😡", "愤怒"),
        Emoji("🤬", "骂人"),
        Emoji("😤", "恼火"),
        Emoji("💢", "怒符号"),
        
        // 惊讶类
        Emoji("😮", "惊讶"),
        Emoji("😯", "张嘴"),
        Emoji("😲", "震惊"),
        Emoji("😱", "尖叫"),
        Emoji("😨", "害怕"),
        Emoji("😰", "焦虑"),
        
        // 思考类
        Emoji("🤔", "思考"),
        Emoji("🤨", "质疑"),
        Emoji("😐", "冷漠"),
        Emoji("😑", "无语"),
        Emoji("😶", "沉默"),
        
        // 其他表情
        Emoji("😴", "睡觉"),
        Emoji("🤮", "呕吐"),
        Emoji("🤧", "打喷嚏"),
        Emoji("🥵", "热"),
        Emoji("🥶", "冷"),
        Emoji("🥴", "晕"),
        Emoji("😵", "晕倒"),
        Emoji("🤯", "爆炸"),
        
        // 手势类
        Emoji("👍", "点赞"),
        Emoji("👎", "踩"),
        Emoji("👌", "OK"),
        Emoji("✌️", "胜利"),
        Emoji("🤞", "祈祷"),
        Emoji("🤟", "爱你"),
        Emoji("🤘", "摇滚"),
        Emoji("🤙", "打电话"),
        Emoji("👋", "挥手"),
        Emoji("👏", "鼓掌"),
        Emoji("🙌", "欢呼"),
        Emoji("👐", "张开手"),
        Emoji("🤲", "祈求"),
        Emoji("🙏", "拜托"),
        
        // 特殊类
        Emoji("🎉", "庆祝"),
        Emoji("🎊", "彩带"),
        Emoji("🎁", "礼物"),
        Emoji("🎈", "气球"),
        Emoji("✨", "闪光"),
        Emoji("🌟", "星星"),
        Emoji("⭐", "星"),
        Emoji("🔥", "火"),
        Emoji("💪", "强壮"),
        Emoji("🤝", "握手"),
        Emoji("💯", "满分"),
        Emoji("⚽", "足球"),
        Emoji("🏀", "篮球")
    )
    
    // 分类
    val categories = mapOf(
        "常用" to emojis.subList(0, 18),
        "表情" to emojis.subList(18, 35),
        "手势" to emojis.subList(35, 50),
        "特殊" to emojis.subList(50, emojis.size)
    )
}

/**
 * 表情选择器组件
 */
@Composable
fun EmojiPicker(
    onEmojiSelected: (Emoji) -> Unit,
    modifier: Modifier = Modifier
) {
    var selectedCategory by remember { mutableStateOf("常用") }
    
    Column(
        modifier = modifier
            .fillMaxWidth()
            .height(260.dp)
    ) {
        // 表情网格
        LazyVerticalGrid(
            columns = GridCells.Fixed(8),
            modifier = Modifier
                .fillMaxWidth()
                .weight(1f)
                .padding(horizontal = 8.dp, vertical = 4.dp),
            horizontalArrangement = Arrangement.spacedBy(4.dp),
            verticalArrangement = Arrangement.spacedBy(4.dp)
        ) {
            items(EmojiData.categories[selectedCategory] ?: emptyList()) { emoji ->
                EmojiItem(
                    emoji = emoji,
                    onClick = { onEmojiSelected(emoji) }
                )
            }
        }
        
        HorizontalDivider()
        
        // 分类标签
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 8.dp, vertical = 8.dp),
            horizontalArrangement = Arrangement.SpaceEvenly
        ) {
            EmojiData.categories.keys.forEach { category ->
                FilterChip(
                    selected = selectedCategory == category,
                    onClick = { selectedCategory = category },
                    label = { Text(category, fontSize = 12.sp) }
                )
            }
        }
    }
}

/**
 * 表情项
 */
@Composable
private fun EmojiItem(
    emoji: Emoji,
    onClick: () -> Unit
) {
    Box(
        modifier = Modifier
            .size(40.dp)
            .clickable(onClick = onClick),
        contentAlignment = Alignment.Center
    ) {
        Text(
            text = emoji.emoji,
            fontSize = 24.sp
        )
    }
}

/**
 * 将表情插入到文本中
 */
fun insertEmoji(text: String, emoji: String, cursorPosition: Int): String {
    return buildString {
        append(text.substring(0, cursorPosition))
        append(emoji)
        append(text.substring(cursorPosition))
    }
}

/**
 * 检测文本中的表情并转换为带样式的文本
 */
fun annotateEmojis(text: String): AnnotatedString {
    return buildAnnotatedString {
        append(text)
        // 这里可以添加表情替换逻辑
    }
}
