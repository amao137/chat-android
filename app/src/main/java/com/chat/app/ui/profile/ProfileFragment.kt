package com.chat.app.ui.profile

import android.content.Intent
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.fragment.app.Fragment
import com.chat.app.R
import com.chat.app.common.event.UserEvent
import com.chat.app.common.image.ImageLoader
import com.chat.app.common.utils.SPUtils
import com.chat.app.common.utils.observeEvent
import com.chat.app.data.model.UserInfo
import com.chat.app.databinding.FragmentProfileBinding
import com.chat.app.ui.auth.LoginActivity
import com.google.gson.Gson

class ProfileFragment : Fragment() {

    private var _binding: FragmentProfileBinding? = null
    private val binding get() = _binding!!

    private var userInfo: UserInfo? = null

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        _binding = FragmentProfileBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        initView()
        loadData()
        observeEvents()
    }

    private fun initView() {
        // 头像区域点击 - 编辑个人信息
        binding.ivAvatar.setOnClickListener {
            if (isLoggedIn()) {
                // TODO: 打开个人信息编辑页面
            } else {
                LoginActivity.start(requireContext())
            }
        }

        // 二维码
        binding.ivQrcode.setOnClickListener {
            if (isLoggedIn()) {
                // TODO: 打开二维码页面
            }
        }

        // 收藏
        binding.llCollect.setOnClickListener {
            // TODO: 收藏页面
        }

        // 相册
        binding.llAlbum.setOnClickListener {
            // TODO: 相册页面
        }

        // 钱包
        binding.llWallet.setOnClickListener {
            // TODO: 钱包页面
        }

        // 表情
        binding.llEmoji.setOnClickListener {
            // TODO: 表情管理
        }

        // 设置
        binding.llSettings.setOnClickListener {
            SettingsActivity.start(requireContext())
        }

        // 关于
        binding.llAbout.setOnClickListener {
            AboutActivity.start(requireContext())
        }

        // 退出登录
        binding.tvLogout.setOnClickListener {
            logout()
        }
    }

    private fun loadData() {
        val isLoggedIn = isLoggedIn()
        updateLoginState(isLoggedIn)

        if (isLoggedIn) {
            loadUserInfo()
        }
    }

    private fun observeEvents() {
        // 监听登录成功事件
        observeEvent<UserEvent.LoginSuccess> {
            updateLoginState(true)
            loadUserInfo()
        }

        // 监听登出事件
        observeEvent<UserEvent.Logout> {
            updateLoginState(false)
        }

        // 监听用户信息更新
        observeEvent<UserEvent.UserInfoUpdated> {
            loadUserInfo()
        }
    }

    private fun loadUserInfo() {
        val userJson = SPUtils.getString(SPUtils.Keys.USER_INFO)
        if (userJson.isNotBlank()) {
            try {
                userInfo = Gson().fromJson(userJson, UserInfo::class.java)
                bindUserInfo(userInfo!!)
            } catch (e: Exception) {
                e.printStackTrace()
            }
        }
    }

    private fun bindUserInfo(user: UserInfo) {
        binding.tvNickname.text = user.nickname
        binding.tvAccount.text = "账号: ${user.username}"
        binding.tvSignature.text = user.signature ?: "这个人很懒，什么都没写~"

        // 加载头像
        if (!user.avatar.isNullOrBlank()) {
            ImageLoader.loadAvatar(binding.ivAvatar, user.avatar)
        }
    }

    private fun updateLoginState(isLoggedIn: Boolean) {
        if (isLoggedIn) {
            binding.cardLogout.visibility = View.VISIBLE
        } else {
            binding.cardLogout.visibility = View.GONE
            binding.tvNickname.text = "点击登录"
            binding.tvAccount.text = "账号: --"
            binding.tvSignature.text = "登录后查看更多信息"
            binding.ivAvatar.setImageResource(R.drawable.ic_avatar_default)
        }
    }

    private fun isLoggedIn(): Boolean {
        return SPUtils.getBoolean(SPUtils.Keys.IS_LOGIN, false)
    }

    private fun logout() {
        // 清除登录状态
        SPUtils.remove(SPUtils.Keys.TOKEN)
        SPUtils.remove(SPUtils.Keys.USER_INFO)
        SPUtils.remove(SPUtils.Keys.USER_ID)
        SPUtils.put(SPUtils.Keys.IS_LOGIN, false)

        // 更新UI
        updateLoginState(false)

        // 跳转到登录页
        LoginActivity.start(requireContext())
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}