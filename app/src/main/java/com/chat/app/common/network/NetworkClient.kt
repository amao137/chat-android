package com.chat.app.common.network

import com.chat.app.BuildConfig
import okhttp3.Interceptor
import okhttp3.OkHttpClient
import okhttp3.logging.HttpLoggingInterceptor
import retrofit2.Retrofit
import retrofit2.converter.gson.GsonConverterFactory
import java.util.concurrent.TimeUnit

/**
 * 网络客户端管理
 */
object NetworkClient {

    // API基础地址 - 根据环境配置
    private const val BASE_URL_DEBUG = "http://10.0.2.2:8080/api/"
    private const val BASE_URL_RELEASE = "https://your-server.com/api/"

    private var tokenProvider: (() -> String?)? = null
    private var tokenExpiredHandler: (() -> Unit)? = null

    private val okHttpClient: OkHttpClient by lazy {
        OkHttpClient.Builder()
            .connectTimeout(30, TimeUnit.SECONDS)
            .readTimeout(30, TimeUnit.SECONDS)
            .writeTimeout(30, TimeUnit.SECONDS)
            .addInterceptor(createLoggingInterceptor())
            .addInterceptor(createHeaderInterceptor())
            .addInterceptor(createTokenInterceptor())
            .retryOnConnectionFailure(true)
            .build()
    }

    private val retrofit: Retrofit by lazy {
        Retrofit.Builder()
            .baseUrl(if (BuildConfig.DEBUG) BASE_URL_DEBUG else BASE_URL_RELEASE)
            .client(okHttpClient)
            .addConverterFactory(GsonConverterFactory.create())
            .build()
    }

    /**
     * 创建日志拦截器
     */
    private fun createLoggingInterceptor(): Interceptor {
        return HttpLoggingInterceptor().apply {
            level = if (BuildConfig.DEBUG) {
                HttpLoggingInterceptor.Level.BODY
            } else {
                HttpLoggingInterceptor.Level.NONE
            }
        }
    }

    /**
     * 创建请求头拦截器
     */
    private fun createHeaderInterceptor(): Interceptor {
        return Interceptor { chain ->
            val request = chain.request().newBuilder()
                .addHeader("Content-Type", "application/json")
                .addHeader("Accept", "application/json")
                .addHeader("Platform", "Android")
                .addHeader("Version", BuildConfig.VERSION_NAME)
                .build()
            chain.proceed(request)
        }
    }

    /**
     * 创建Token拦截器
     */
    private fun createTokenInterceptor(): Interceptor {
        return Interceptor { chain ->
            val token = tokenProvider?.invoke()
            val request = if (!token.isNullOrEmpty()) {
                chain.request().newBuilder()
                    .addHeader("Authorization", "Bearer $token")
                    .build()
            } else {
                chain.request()
            }
            chain.proceed(request)
        }
    }

    /**
     * 设置Token提供者
     */
    fun setTokenProvider(provider: () -> String?) {
        tokenProvider = provider
    }

    /**
     * 设置Token过期处理器
     */
    fun setTokenExpiredHandler(handler: () -> Unit) {
        tokenExpiredHandler = handler
    }

    /**
     * Token过期处理
     */
    fun onTokenExpired() {
        tokenExpiredHandler?.invoke()
    }

    /**
     * 创建API服务
     */
    fun <T> createService(serviceClass: Class<T>): T {
        return retrofit.create(serviceClass)
    }

    /**
     * 获取OkHttpClient
     */
    fun getOkHttpClient(): OkHttpClient = okHttpClient

    /**
     * 获取Retrofit
     */
    fun getRetrofit(): Retrofit = retrofit
}
