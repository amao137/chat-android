package com.chat.app.ui.discover

import android.app.Application
import androidx.lifecycle.viewModelScope
import com.chat.app.common.base.BaseViewModel
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import javax.inject.Inject

/**
 * 发现页面ViewModel
 */
@HiltViewModel
class DiscoverViewModel @Inject constructor(
    application: Application
) : BaseViewModel(application) {

    private val _toastMessage = MutableStateFlow<String?>(null)
    val toastMessage: StateFlow<String?> = _toastMessage.asStateFlow()

    /**
     * 处理功能项点击
     */
    fun onItemClick(item: DiscoverItem) {
        when (item) {
            DiscoverItem.MOMENTS -> {
                // TODO: 跳转朋友圈页面
                showToast("朋友圈功能开发中")
            }
            DiscoverItem.SCAN -> {
                // TODO: 跳转扫码页面
                showToast("扫一扫功能开发中")
            }
            DiscoverItem.SHAKE -> {
                // TODO: 跳转摇一摇页面
                showToast("摇一摇功能开发中")
            }
            DiscoverItem.LOOK -> {
                // TODO: 跳转看一看页面
                showToast("看一看功能开发中")
            }
            DiscoverItem.SEARCH -> {
                // TODO: 跳转搜索页面
                showToast("搜一搜功能开发中")
            }
            DiscoverItem.NEARBY -> {
                // TODO: 跳转附近的人页面
                showToast("附近的人功能开发中")
            }
            DiscoverItem.GAME -> {
                // TODO: 跳转游戏页面
                showToast("游戏功能开发中")
            }
            DiscoverItem.MINI_PROGRAM -> {
                // TODO: 跳转小程序页面
                showToast("小程序功能开发中")
            }
        }
    }

    private fun showToast(message: String) {
        viewModelScope.launch {
            _toastMessage.value = message
        }
    }

    fun clearToast() {
        _toastMessage.value = null
    }
}
