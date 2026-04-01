package com.chat.app.ui.profile

import android.content.Context
import android.content.Intent
import android.os.Bundle
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import com.chat.app.common.event.postEvent
import com.chat.app.common.image.ImageLoader
import com.chat.app.common.utils.SPUtils
import com.chat.app.databinding.ActivitySettingsBinding
import com.chat.app.ui.auth.LoginActivity

class SettingsActivity : AppCompatActivity() {

    private lateinit var binding: ActivitySettingsBinding

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivitySettingsBinding.inflate(layoutInflater)
        setContentView(binding.root)

        initViews()
        loadSettings()
    }

    private fun initViews() {
        binding.toolbar.setNavigationOnClickListener {
            finish()
        }

        // 账号与安全
        binding.llAccountSecurity.setOnClickListener {
            // TODO: 账号安全页面
        }

        // 消息通知开关
        binding.switchNotification.setOnCheckedChangeListener { _, isChecked ->
            SPUtils.put(SPUtils.Keys.NOTIFICATION_ENABLED, isChecked)
        }

        // 声音开关
        binding.switchVoice.setOnCheckedChangeListener { _, isChecked ->
            SPUtils.put(SPUtils.Keys.VOICE_ENABLED, isChecked)
        }

        // 震动开关
        binding.switchVibration.setOnCheckedChangeListener { _, isChecked ->
            SPUtils.put(SPUtils.Keys.VIBRATION_ENABLED, isChecked)
        }

        // 清除缓存
        binding.llClearCache.setOnClickListener {
            clearCache()
        }

        // 关于
        binding.llAbout.setOnClickListener {
            AboutActivity.start(this)
        }

        // 退出登录
        binding.tvLogout.setOnClickListener {
            logout()
        }
    }

    private fun loadSettings() {
        binding.switchNotification.isChecked = SPUtils.getBoolean(SPUtils.Keys.NOTIFICATION_ENABLED, true)
        binding.switchVoice.isChecked = SPUtils.getBoolean(SPUtils.Keys.VOICE_ENABLED, true)
        binding.switchVibration.isChecked = SPUtils.getBoolean(SPUtils.Keys.VIBRATION_ENABLED, true)

        // 计算缓存大小
        calculateCacheSize()
    }

    private fun calculateCacheSize() {
        // TODO: 计算实际缓存大小
        binding.tvCacheSize.text = "0KB"
    }

    private fun clearCache() {
        // 清除图片缓存
        ImageLoader.clearCache(this)
        binding.tvCacheSize.text = "0KB"
        Toast.makeText(this, "缓存已清除", Toast.LENGTH_SHORT).show()
    }

    private fun logout() {
        // 清除登录状态
        SPUtils.remove(SPUtils.Keys.TOKEN)
        SPUtils.remove(SPUtils.Keys.USER_INFO)
        SPUtils.remove(SPUtils.Keys.USER_ID)
        SPUtils.put(SPUtils.Keys.IS_LOGIN, false)

        // 发送登出事件
        postEvent(com.chat.app.common.event.UserEvent.Logout)

        // 跳转到登录页
        val intent = Intent(this, LoginActivity::class.java)
        intent.flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TASK
        startActivity(intent)
        finish()
    }

    companion object {
        fun start(context: Context) {
            context.startActivity(Intent(context, SettingsActivity::class.java))
        }
    }
}
