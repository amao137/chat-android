package com.chat.app.common.router

/**
 * 路由路径常量
 */
object RoutePath {
    // 主页面
    const val MAIN = "/main"
    
    // 消息模块
    const val MESSAGE = "/message"
    const val CHAT = "/message/chat"
    
    // 通讯录模块
    const val CONTACTS = "/contacts"
    const val FRIEND_DETAIL = "/contacts/friend_detail"
    const val GROUP_DETAIL = "/contacts/group_detail"
    const val ADD_FRIEND = "/contacts/add_friend"
    const val CREATE_GROUP = "/contacts/create_group"
    
    // 发现模块
    const val DISCOVER = "/discover"
    
    // 个人中心模块
    const val PROFILE = "/profile"
    const val EDIT_PROFILE = "/profile/edit"
    const val SETTINGS = "/profile/settings"
    
    // 登录注册
    const val LOGIN = "/auth/login"
    const val REGISTER = "/auth/register"
    const val FORGOT_PASSWORD = "/auth/forgot_password"
    
    // 其他
    const val IMAGE_PREVIEW = "/common/image_preview"
    const val VIDEO_PLAYER = "/common/video_player"
    const val WEB_VIEW = "/common/web_view"
    const val ABOUT = "/common/about"
}
