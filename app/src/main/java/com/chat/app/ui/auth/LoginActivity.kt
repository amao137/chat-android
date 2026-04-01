package com.chat.app.ui.auth

import android.content.Context
import android.content.Intent
import android.os.Bundle
import android.text.Editable
import android.text.TextWatcher
import android.view.View
import android.widget.Toast
import androidx.activity.viewModels
import androidx.appcompat.app.AppCompatActivity
import androidx.core.widget.addTextChangedListener
import com.chat.app.MainActivity
import com.chat.app.R
import com.chat.app.common.utils.StringUtils
import com.chat.app.common.utils.UIUtils
import com.chat.app.databinding.ActivityLoginBinding

class LoginActivity : AppCompatActivity() {

    private lateinit var binding: ActivityLoginBinding
    private val viewModel: LoginViewModel by viewModels()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityLoginBinding.inflate(layoutInflater)
        setContentView(binding.root)

        initViews()
        observeData()
    }

    private fun initViews() {
        // 登录按钮
        binding.btnLogin.setOnClickListener {
            doLogin()
        }

        // 注册
        binding.tvRegister.setOnClickListener {
            RegisterActivity.start(this)
        }

        // 忘记密码
        binding.tvForgotPassword.setOnClickListener {
            // TODO: 忘记密码页面
            Toast.makeText(this, "忘记密码功能开发中", Toast.LENGTH_SHORT).show()
        }

        // 输入监听
        binding.etUsername.addTextChangedListener { 
            checkInput() 
        }
        binding.etPassword.addTextChangedListener { 
            checkInput() 
        }
    }

    private fun observeData() {
        // 登录状态
        viewModel.loginState.observe(this) { state ->
            when (state) {
                is LoginState.Loading -> showLoading(true)
                is LoginState.Success -> {
                    showLoading(false)
                    Toast.makeText(this, "登录成功", Toast.LENGTH_SHORT).show()
                    startActivity(Intent(this, MainActivity::class.java))
                    finish()
                }
                is LoginState.Error -> {
                    showLoading(false)
                    Toast.makeText(this, state.message, Toast.LENGTH_SHORT).show()
                }
            }
        }
    }

    private fun doLogin() {
        val username = binding.etUsername.text.toString().trim()
        val password = binding.etPassword.text.toString().trim()

        // 验证
        if (!StringUtils.isUsername(username)) {
            binding.tilUsername.error = "用户名格式不正确"
            return
        }
        binding.tilUsername.error = null

        if (!StringUtils.isPassword(password)) {
            binding.tilPassword.error = "密码长度6-20位"
            return
        }
        binding.tilPassword.error = null

        // 执行登录
        viewModel.login(username, password)
    }

    private fun checkInput() {
        val username = binding.etUsername.text.toString().trim()
        val password = binding.etPassword.text.toString().trim()
        binding.btnLogin.isEnabled = username.isNotEmpty() && password.isNotEmpty()
    }

    private fun showLoading(show: Boolean) {
        binding.progressBar.visibility = if (show) View.VISIBLE else View.GONE
        binding.btnLogin.isEnabled = !show
    }

    companion object {
        fun start(context: Context) {
            context.startActivity(Intent(context, LoginActivity::class.java))
        }
    }
}
