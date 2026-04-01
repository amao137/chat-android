package com.chat.app.common.call

import android.content.Context
import android.media.AudioAttributes
import android.media.AudioFocusRequest
import android.media.AudioManager
import android.media.SoundPool
import android.os.Build
import android.os.VibrationEffect
import android.os.Vibrator
import androidx.core.content.getSystemService
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import javax.inject.Singleton

/**
 * 通话音频管理器
 * 
 * 职责：
 * - 管理音频模式（通话模式、扬声器、蓝牙等）
 * - 播放通话提示音（呼叫、响铃、挂断等）
 * - 控制振动反馈
 * - 管理音频焦点
 */
@Singleton
class CallAudioManager(
    private val context: Context
) {
    private val audioManager: AudioManager = context.getSystemService()!!
    private val vibrator: Vibrator = context.getSystemService()!!
    
    // 音频焦点请求
    private var audioFocusRequest: AudioFocusRequest? = null
    
    // 音效播放器
    private var soundPool: SoundPool? = null
    private var ringtoneSoundId: Int = 0
    private var callEndSoundId: Int = 0
    private var busySoundId: Int = 0
    private var dialingSoundId: Int = 0
    
    // 当前播放的音效流
    private var currentStreamId: Int = 0
    
    // 是否已初始化
    private var isInitialized = false
    
    // 原始音量设置
    private var originalVolume: Int = 0
    private var originalMode: Int = AudioManager.MODE_NORMAL
    
    // 扬声器状态
    private val _isSpeakerOn = MutableStateFlow(false)
    val isSpeakerOn: StateFlow<Boolean> get() = _isSpeakerOn.asStateFlow()
    
    // 蓝牙状态
    private val _isBluetoothOn = MutableStateFlow(false)
    val isBluetoothOn: StateFlow<Boolean> get() = _isBluetoothOn.asStateFlow()
    
    init {
        initSoundPool()
    }
    
    /**
     * 初始化音效播放器
     */
    private fun initSoundPool() {
        try {
            val audioAttributes = AudioAttributes.Builder()
                .setUsage(AudioAttributes.USAGE_VOICE_COMMUNICATION)
                .setContentType(AudioAttributes.CONTENT_TYPE_SPEECH)
                .build()
            
            soundPool = SoundPool.Builder()
                .setMaxStreams(3)
                .setAudioAttributes(audioAttributes)
                .build()
            
            // 加载音效资源（如果存在）
            // 注意：请将音频文件放入 res/raw 目录：
            // - call_ringtone.mp3 (来电铃声)
            // - call_dialing.mp3 (呼叫等待音)
            // - call_end.mp3 (通话结束提示音)
            // - call_busy.mp3 (忙线提示音)
            
            ringtoneSoundId = loadSoundByName("call_ringtone")
            callEndSoundId = loadSoundByName("call_end")
            busySoundId = loadSoundByName("call_busy")
            dialingSoundId = loadSoundByName("call_dialing")
            
            isInitialized = true
        } catch (e: Exception) {
            // 初始化失败，但不影响通话功能
            isInitialized = false
        }
    }
    
    /**
     * 通过资源名称加载音频
     */
    private fun loadSoundByName(name: String): Int {
        return try {
            val resId = context.resources.getIdentifier(name, "raw", context.packageName)
            if (resId != 0) {
                soundPool?.load(context, resId, 1) ?: 0
            } else {
                0
            }
        } catch (e: Exception) {
            0
        }
    }
    
    /**
     * 进入通话模式
     */
    fun enterCallMode() {
        // 保存原始设置
        originalVolume = audioManager.getStreamVolume(AudioManager.STREAM_VOICE_CALL)
        originalMode = audioManager.mode
        
        // 请求音频焦点
        requestAudioFocus()
        
        // 设置通话模式
        audioManager.mode = AudioManager.MODE_IN_COMMUNICATION
        
        // 设置音量
        val maxVolume = audioManager.getStreamMaxVolume(AudioManager.STREAM_VOICE_CALL)
        if (originalVolume < maxVolume * 0.3) {
            audioManager.setStreamVolume(
                AudioManager.STREAM_VOICE_CALL,
                (maxVolume * 0.7).toInt(),
                0
            )
        }
        
        // 默认使用听筒
        setSpeakerphoneOn(false)
    }
    
    /**
     * 退出通话模式
     */
    fun exitCallMode() {
        // 恢复音频模式
        audioManager.mode = originalMode
        
        // 放弃音频焦点
        abandonAudioFocus()
        
        // 关闭扬声器
        setSpeakerphoneOn(false)
        
        // 关闭蓝牙
        setBluetoothScoOn(false)
    }
    
    /**
     * 请求音频焦点
     */
    private fun requestAudioFocus() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            audioFocusRequest = AudioFocusRequest.Builder(AudioManager.AUDIOFOCUS_GAIN_TRANSIENT)
                .setOnAudioFocusChangeListener { _ -> }
                .build()
            audioManager.requestAudioFocus(audioFocusRequest!!)
        } else {
            @Suppress("DEPRECATION")
            audioManager.requestAudioFocus(
                { _ -> },
                AudioManager.STREAM_VOICE_CALL,
                AudioManager.AUDIOFOCUS_GAIN_TRANSIENT
            )
        }
    }
    
    /**
     * 放弃音频焦点
     */
    private fun abandonAudioFocus() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            audioFocusRequest?.let { audioManager.abandonAudioFocusRequest(it) }
        } else {
            @Suppress("DEPRECATION")
            audioManager.abandonAudioFocus { _ -> }
        }
    }
    
    /**
     * 设置扬声器
     */
    fun setSpeakerphoneOn(on: Boolean) {
        if (_isBluetoothOn.value && on) {
            // 如果蓝牙已开启，先关闭蓝牙
            setBluetoothScoOn(false)
        }
        audioManager.isSpeakerphoneOn = on
        _isSpeakerOn.value = on
    }
    
    /**
     * 切换扬声器
     */
    fun toggleSpeaker(): Boolean {
        setSpeakerphoneOn(!_isSpeakerOn.value)
        return _isSpeakerOn.value
    }
    
    /**
     * 设置蓝牙耳机
     */
    fun setBluetoothScoOn(on: Boolean) {
        if (on) {
            audioManager.startBluetoothSco()
            audioManager.isBluetoothScoOn = true
            _isSpeakerOn.value = false
            audioManager.isSpeakerphoneOn = false
        } else {
            audioManager.stopBluetoothSco()
            audioManager.isBluetoothScoOn = false
        }
        _isBluetoothOn.value = on
    }
    
    /**
     * 切换蓝牙
     */
    fun toggleBluetooth(): Boolean {
        setBluetoothScoOn(!_isBluetoothOn.value)
        return _isBluetoothOn.value
    }
    
    /**
     * 播放响铃音（来电）
     */
    fun playRingtone() {
        stopCurrentSound()
        if (ringtoneSoundId != 0) {
            audioManager.mode = AudioManager.MODE_RINGTONE
            currentStreamId = soundPool?.play(
                ringtoneSoundId,
                1.0f,
                1.0f,
                1,
                -1,  // 循环播放
                1.0f
            ) ?: 0
        }
    }
    
    /**
     * 播放拨号音（呼叫中）
     */
    fun playDialing() {
        stopCurrentSound()
        if (dialingSoundId != 0) {
            currentStreamId = soundPool?.play(
                dialingSoundId,
                1.0f,
                1.0f,
                1,
                -1,  // 循环播放
                1.0f
            ) ?: 0
        }
    }
    
    /**
     * 播放通话结束音
     */
    fun playCallEnd() {
        stopCurrentSound()
        if (callEndSoundId != 0) {
            soundPool?.play(
                callEndSoundId,
                1.0f,
                1.0f,
                1,
                0,
                1.0f
            )
        }
    }
    
    /**
     * 播放忙线音
     */
    fun playBusy() {
        stopCurrentSound()
        if (busySoundId != 0) {
            soundPool?.play(
                busySoundId,
                1.0f,
                1.0f,
                1,
                0,
                1.0f
            )
        }
    }
    
    /**
     * 停止当前音效
     */
    fun stopCurrentSound() {
        if (currentStreamId != 0) {
            soundPool?.stop(currentStreamId)
            currentStreamId = 0
        }
    }
    
    /**
     * 开始振动（来电）
     */
    fun startVibration() {
        val pattern = longArrayOf(0, 1000, 1000) // 等待0ms，振动1s，静音1s，循环
        
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            val effect = VibrationEffect.createWaveform(pattern, 0)
            vibrator.vibrate(effect)
        } else {
            @Suppress("DEPRECATION")
            vibrator.vibrate(pattern, 0)
        }
    }
    
    /**
     * 停止振动
     */
    fun stopVibration() {
        vibrator.cancel()
    }
    
    /**
     * 触感反馈（短振动）
     */
    fun vibrateShort() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            val effect = VibrationEffect.createOneShot(50, VibrationEffect.DEFAULT_AMPLITUDE)
            vibrator.vibrate(effect)
        } else {
            @Suppress("DEPRECATION")
            vibrator.vibrate(50)
        }
    }
    
    /**
     * 设置麦克风静音
     */
    fun setMicrophoneMute(mute: Boolean) {
        audioManager.isMicrophoneMute = mute
    }
    
    /**
     * 释放资源
     */
    fun release() {
        stopCurrentSound()
        stopVibration()
        exitCallMode()
        
        soundPool?.release()
        soundPool = null
        isInitialized = false
    }
}