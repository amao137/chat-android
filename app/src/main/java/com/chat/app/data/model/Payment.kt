package com.chat.app.data.model

import kotlinx.serialization.Serializable

/**
 * 支付方式
 */
enum class PaymentMethod {
    BALANCE,        // 余额支付
    WECHAT,         // 微信支付
    ALIPAY,         // 支付宝
    BANK_CARD       // 银行卡
}

/**
 * 支付状态
 */
enum class PaymentStatus {
    PENDING,        // 待支付
    PROCESSING,     // 处理中
    SUCCESS,        // 成功
    FAILED,         // 失败
    CANCELLED,      // 已取消
    REFUNDED        // 已退款
}

/**
 * 红包类型
 */
enum class RedPacketType {
    SINGLE,         // 单聊红包
    LUCKY,          // 拼手气红包
    GROUP_AVERAGE   // 群普通红包（平分）
}

/**
 * 红包信息
 */
@Serializable
data class RedPacket(
    val id: Long,
    val fromUserId: Long,
    val toUserId: Long? = null,       // 单聊红包接收者
    val groupId: Long? = null,        // 群红包
    val amount: Double,
    val message: String = "恭喜发财，大吉大利",
    val type: Int = RedPacketType.SINGLE.ordinal,
    val totalCount: Int = 1,          // 红包个数
    val receivedCount: Int = 0,       // 已领取个数
    val receivedAmount: Double = 0.0, // 已领取金额
    val status: Int = PaymentStatus.PENDING.ordinal,
    val createTime: Long,
    val expireTime: Long              // 过期时间（24小时）
) {
    fun isExpired(): Boolean = System.currentTimeMillis() > expireTime
    fun isReceived(): Boolean = status == PaymentStatus.SUCCESS.ordinal
    fun canReceive(): Boolean = !isExpired() && receivedCount < totalCount
    fun remainingCount(): Int = totalCount - receivedCount
    fun remainingAmount(): Double = amount - receivedAmount
}

/**
 * 红包领取记录
 */
@Serializable
data class RedPacketReceive(
    val id: Long,
    val redPacketId: Long,
    val userId: Long,
    val amount: Double,
    val receiveTime: Long,
    val avatar: String? = null,
    val nickname: String? = null
)

/**
 * 钱包信息
 */
@Serializable
data class Wallet(
    val userId: Long,
    val balance: Double,           // 余额
    val frozenAmount: Double = 0.0, // 冻结金额
    val currency: String = "CNY"
) {
    val availableBalance: Double
        get() = balance - frozenAmount
}

/**
 * 支付请求
 */
@Serializable
data class PaymentRequest(
    val orderId: String,
    val amount: Double,
    val subject: String,
    val body: String? = null,
    val method: Int = PaymentMethod.BALANCE.ordinal,
    val extra: String? = null
)

/**
 * 支付结果
 */
@Serializable
data class PaymentResult(
    val orderId: String,
    val transactionId: String? = null,
    val amount: Double,
    val status: Int,
    val message: String? = null,
    val payTime: Long? = null
)

/**
 * 交易类型
 */
enum class TransactionType {
    RECHARGE,       // 充值
    WITHDRAW,       // 提现
    RED_PACKET,     // 发红包
    RECEIVE_PACKET, // 领红包
    TRANSFER,       // 转账
    RECEIVE_TRANSFER // 收到转账
}

/**
 * 交易记录
 */
@Serializable
data class Transaction(
    val id: Long,
    val orderId: String,
    val userId: Long,
    val targetId: Long? = null,     // 对方ID
    val type: Int,                  // 交易类型
    val amount: Double,
    val balance: Double,            // 交易后余额
    val status: Int,
    val remark: String? = null,
    val createTime: Long
)

/**
 * 发送红包请求
 */
@Serializable
data class SendRedPacketRequest(
    val toUserId: Long? = null,
    val groupId: Long? = null,
    val amount: Double,
    val message: String = "恭喜发财，大吉大利",
    val type: Int = RedPacketType.SINGLE.ordinal,
    val count: Int = 1
)

/**
 * 领取红包请求
 */
@Serializable
data class ReceiveRedPacketRequest(
    val redPacketId: Long
)

/**
 * 领取红包响应
 */
@Serializable
data class ReceiveRedPacketResponse(
    val amount: Double,
    val message: String,
    val redPacket: RedPacket
)

/**
 * 红包详情
 */
@Serializable
data class RedPacketDetail(
    val redPacket: RedPacket,
    val receiveList: List<RedPacketReceive>,
    val fromUserInfo: UserInfo? = null
)

/**
 * 充值请求
 */
@Serializable
data class RechargeRequest(
    val amount: Double,
    val method: Int = PaymentMethod.WECHAT.ordinal
)

/**
 * 提现请求
 */
@Serializable
data class WithdrawRequest(
    val amount: Double,
    val method: Int = PaymentMethod.WECHAT.ordinal,
    val account: String      // 提现账号
)