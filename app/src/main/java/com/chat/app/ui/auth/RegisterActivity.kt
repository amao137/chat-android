package com.chat.app.ui.auth

import android.content.Context
import android.content.Intent
import android.os.Bundle
import android.view.View
import android.widget.Toast
import androidx.activity.viewModels
import androidx.appcompat.app.AppCompatActivity
import com.chat.app.R
import com.chat.app.common.utils.StringUtils
import com.chat.app.databinding.ActivityRegisterBinding

class RegisterActivity : AppCompatActivity() {

    private lateinit var binding: ActivityRegisterBinding
    private val viewModel: RegisterViewModel by viewModels()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityRegisterBinding.inflate(layoutInflater)
        setContentView(binding.root)

        initViews()
        observeData()
    }

    private fun initViews() {
        // 返回
        binding.toolbar.setNavigationOnClickListener {
            finish()
        }

        // 注册按钮
        binding.btnRegister.setOnClickListener {
            doRegister()
        }

        // 已有账号，去登录
        binding.tvLogin.setOnClickListener {
            finish()
        }

        // 协议点击
        binding.tvUserAgreement.setOnClickListener {
            // TODO: 打开用户协议
        }
        binding.tvPrivacyPolicy.setOnClickListener {
            // TODO: 打开隐私政策
        }
    }

    private fun observeData() {
        viewModel.registerState.observe(this) { state ->
            when (state) {
                is RegisterState.Loading -> showLoading(true)
                is RegisterState.Success -> {
                    showLoading(false)
                    Toast.makeText(this, "注册成功", Toast.LENGTH_SHORT).show()
                    finish()
                }
                is RegisterState.Error -> {
                    showLoading(false)
                    Toast.makeText(this, state.message, Toast.LENGTH_SHORT).show()
                }
            }
        }
    }

    private fun doRegister() {
        val username = binding.etUsername.text.toString().trim()
        val nickname = binding.etNickname.text.toString().trim()
        val password = binding.etPassword.text.toString().trim()
        val confirmPassword = binding.etConfirmPassword.text.toString().trim()

        // 验证用户名
        if (!StringUtils.isUsername(username)) {
            binding.tilUsername.error = "用户名格式不正确"
            return
        }
        binding.tilUsername.error = null

        // 验证昵称
        if (!StringUtils.isNickname(nickname)) {
            binding.tilNickname.error = "昵称2-20个字符"
            return
        }
        binding.tilNickname.error = null

        // 验证密码
        if (!StringUtils.isPassword(password)) {
            binding.tilPassword.error = "密码6-20位"
            return
        }
        binding.tilPassword.error = null

        // 确认密码
        if (password != confirmPassword) {
            binding.tilConfirmPassword.error = "两次密码不一致"
            return
        }
        binding.tilConfirmPassword.error = null

        // 同意协议
        if (!binding.cbAgreement.isChecked) {
            Toast.makeText(this, "请阅读并同意用户协议", Toast.LENGTH_SHORT).show()
            return
        }

        // 执行注册
        viewModel.register(username, password, nickname)
    }

    private fun showLoading(show: Boolean) {
        binding.progressBar.visibility = if (show) View.VISIBLE else View.GONE
        binding.btnRegister.isEnabled = !show
    }

    companion object {
        fun start(context: Context) {
            context.startActivity(Intent(context, RegisterActivity::class.java))
        }
    }
}
