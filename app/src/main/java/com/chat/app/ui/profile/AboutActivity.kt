package com.chat.app.ui.profile

import android.content.Context
import android.content.Intent
import android.os.Bundle
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import com.chat.app.BuildConfig
import com.chat.app.databinding.ActivityAboutBinding

class AboutActivity : AppCompatActivity() {

    private lateinit var binding: ActivityAboutBinding

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityAboutBinding.inflate(layoutInflater)
        setContentView(binding.root)

        initViews()
    }

    private fun initViews() {
        binding.toolbar.setNavigationOnClickListener {
            finish()
        }

        // 版本号
        binding.tvVersion.text = "版本 ${BuildConfig.VERSION_NAME}"
        binding.tvCurrentVersion.text = "当前版本 v${BuildConfig.VERSION_NAME}"

        // 功能介绍
        binding.llFeatures.setOnClickListener {
            // TODO: 打开功能介绍页面
        }

        // 用户协议
        binding.llUserAgreement.setOnClickListener {
            // TODO: 打开用户协议页面
        }

        // 隐私政策
        binding.llPrivacyPolicy.setOnClickListener {
            // TODO: 打开隐私政策页面
        }

        // 检查更新
        binding.llCheckUpdate.setOnClickListener {
            checkUpdate()
        }
    }

    private fun checkUpdate() {
        Toast.makeText(this, "已是最新版本", Toast.LENGTH_SHORT).show()
    }

    companion object {
        fun start(context: Context) {
            context.startActivity(Intent(context, AboutActivity::class.java))
        }
    }
}
