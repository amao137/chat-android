package com.chat.app.ui.profile

import android.content.Context
import android.content.Intent
import android.os.Bundle
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import com.chat.app.R
import com.chat.app.common.image.ImageLoader
import com.chat.app.common.utils.SPUtils
import com.chat.app.data.model.UserInfo
import com.chat.app.databinding.ActivityEditProfileBinding
import com.google.gson.Gson

class EditProfileActivity : AppCompatActivity() {

    private lateinit var binding: ActivityEditProfileBinding
    private var userInfo: UserInfo? = null

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityEditProfileBinding.inflate(layoutInflater)
        setContentView(binding.root)

        initViews()
        loadData()
    }

    private fun initViews() {
        binding.toolbar.setNavigationOnClickListener {
            finish()
        }

        // 更换头像
        binding.cvAvatar.setOnClickListener {
            // TODO: 选择头像
            Toast.makeText(this, "选择头像功能开发中", Toast.LENGTH_SHORT).show()
        }

        // 昵称
        binding.llNickname.setOnClickListener {
            // TODO: 编辑昵称
        }

        // 性别
        binding.llGender.setOnClickListener {
            // TODO: 选择性别
        }

        // 签名
        binding.llSignature.setOnClickListener {
            // TODO: 编辑签名
        }
    }

    private fun loadData() {
        val userJson = SPUtils.getString(SPUtils.Keys.USER_INFO)
        if (userJson.isNotBlank()) {
            userInfo = Gson().fromJson(userJson, UserInfo::class.java)
            bindData(userInfo!!)
        }
    }

    private fun bindData(user: UserInfo) {
        binding.tvNickname.text = user.nickname

        // 性别
        val genderText = when (user.gender) {
            UserInfo.GENDER_MALE -> "男"
            UserInfo.GENDER_FEMALE -> "女"
            else -> "未设置"
        }
        binding.tvGender.text = genderText

        // 签名
        binding.tvSignature.text = user.signature ?: "未设置"

        // 头像
        if (!user.avatar.isNullOrBlank()) {
            ImageLoader.loadAvatar(binding.ivAvatar, user.avatar)
        }
    }

    companion object {
        fun start(context: Context) {
            context.startActivity(Intent(context, EditProfileActivity::class.java))
        }
    }
}
