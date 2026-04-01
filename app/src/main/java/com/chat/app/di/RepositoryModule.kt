package com.chat.app.di

import com.chat.app.data.local.dao.*
import com.chat.app.data.repository.*
import com.chat.app.common.network.*
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent
import javax.inject.Singleton

/**
 * Repository模块 - 提供数据仓库依赖
 */
@Module
@InstallIn(SingletonComponent::class)
object RepositoryModule {

    @Provides
    @Singleton
    fun provideUserRepository(
        userApi: UserApi,
        userDao: UserDao
    ): UserRepository {
        return UserRepositoryImpl(userApi, userDao)
    }

    @Provides
    @Singleton
    fun provideConversationRepository(
        conversationDao: ConversationDao
    ): ConversationRepository {
        return ConversationRepositoryImpl(conversationDao)
    }

    @Provides
    @Singleton
    fun provideMessageRepository(
        messageDao: MessageDao
    ): MessageRepository {
        return MessageRepositoryImpl(messageDao)
    }

    @Provides
    @Singleton
    fun provideFriendRepository(
        friendApi: FriendApi,
        friendDao: FriendDao
    ): FriendRepository {
        return FriendRepositoryImpl(friendApi, friendDao)
    }

    @Provides
    @Singleton
    fun provideGroupRepository(
        groupApi: GroupApi,
        groupDao: GroupDao
    ): GroupRepository {
        return GroupRepositoryImpl(groupApi, groupDao)
    }
}
