package com.chat.app.di

import android.content.Context
import com.chat.app.common.call.CallAudioManager
import com.chat.app.common.call.CallHelper
import com.chat.app.common.call.CallManager
import com.chat.app.manager.UserManager
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.android.qualifiers.ApplicationContext
import dagger.hilt.components.SingletonComponent
import javax.inject.Singleton

/**
 * 管理器模块
 */
@Module
@InstallIn(SingletonComponent::class)
object ManagerModule {

    @Provides
    @Singleton
    fun provideUserManager(): UserManager {
        return UserManager()
    }
    
    @Provides
    @Singleton
    fun provideCallAudioManager(
        @ApplicationContext context: Context
    ): CallAudioManager {
        return CallAudioManager(context)
    }
    
    @Provides
    @Singleton
    fun provideCallHelper(
        callManager: CallManager
    ): CallHelper {
        return CallHelper(callManager)
    }
}
