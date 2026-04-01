package com.chat.app.common.base

import android.os.Bundle
import android.view.LayoutInflater
import androidx.appcompat.app.AppCompatActivity
import androidx.viewbinding.ViewBinding

/**
 * Activity基类
 */
abstract class BaseActivity<VB : ViewBinding> : AppCompatActivity() {

    protected lateinit var binding: VB

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = createBinding(layoutInflater)
        setContentView(binding.root)
        
        initViews()
        initData()
        initListeners()
        observeData()
    }

    /**
     * 创建ViewBinding
     */
    protected abstract fun createBinding(inflater: LayoutInflater): VB

    /**
     * 初始化视图
     */
    protected open fun initViews() {}

    /**
     * 初始化数据
     */
    protected open fun initData() {}

    /**
     * 设置监听器
     */
    protected open fun initListeners() {}

    /**
     * 观察数据变化
     */
    protected open fun observeData() {}
}
