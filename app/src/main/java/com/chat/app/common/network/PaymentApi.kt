package com.chat.app.common.network

import com.chat.app.data.model.*
import retrofit2.Response
import retrofit2.http.*

/**
 * 支付API接口
 */
interface PaymentApi {

    // ========== 钱包 ==========
    
    /**
     * 获取钱包信息
     */
    @GET("payment/wallet")
    suspend fun getWallet(): Response<ApiResponse<Wallet>>
    
    /**
     * 充值
     */
    @POST("payment/recharge")
    suspend fun recharge(@Body request: RechargeRequest): Response<ApiResponse<PaymentResult>>
    
    /**
     * 提现
     */
    @POST("payment/withdraw")
    suspend fun withdraw(@Body request: WithdrawRequest): Response<ApiResponse<PaymentResult>>

    // ========== 红包 ==========
    
    /**
     * 发送红包
     */
    @POST("payment/redpacket/send")
    suspend fun sendRedPacket(@Body request: SendRedPacketRequest): Response<ApiResponse<RedPacket>>
    
    /**
     * 领取红包
     */
    @POST("payment/redpacket/receive")
    suspend fun receiveRedPacket(@Body request: ReceiveRedPacketRequest): Response<ApiResponse<ReceiveRedPacketResponse>>
    
    /**
     * 获取红包详情
     */
    @GET("payment/redpacket/{id}")
    suspend fun getRedPacketDetail(@Path("id") redPacketId: Long): Response<ApiResponse<RedPacketDetail>>
    
    /**
     * 检查红包是否已领取
     */
    @GET("payment/redpacket/{id}/check")
    suspend fun checkRedPacketReceived(@Path("id") redPacketId: Long): Response<ApiResponse<Boolean>>

    // ========== 交易记录 ==========
    
    /**
     * 获取交易记录
     */
    @GET("payment/transactions")
    suspend fun getTransactions(
        @Query("page") page: Int = 1,
        @Query("size") size: Int = 20,
        @Query("type") type: Int? = null
    ): Response<ApiResponse<List<Transaction>>>
    
    /**
     * 获取交易详情
     */
    @GET("payment/transaction/{orderId}")
    suspend fun getTransactionDetail(@Path("orderId") orderId: String): Response<ApiResponse<Transaction>>

    // ========== 转账 ==========
    
    /**
     * 转账
     */
    @POST("payment/transfer")
    suspend fun transfer(
        @Query("toUserId") toUserId: Long,
        @Query("amount") amount: Double,
        @Query("remark") remark: String? = null
    ): Response<ApiResponse<Transaction>>
    
    /**
     * 确认收款
     */
    @POST("payment/transfer/confirm/{transactionId}")
    suspend fun confirmTransfer(@Path("transactionId") transactionId: Long): Response<ApiResponse<Transaction>>
}
