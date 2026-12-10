package com.example.data.local

import androidx.room.Entity
import androidx.room.Index
import androidx.room.PrimaryKey

@Entity(tableName = "app_settings")
data class AppSettingsEntity(
    @PrimaryKey val id: Int = 1,
    val minBuyAmount: Double = 100.0,
    val maxBuyAmount: Double = 50000.0,
    val buyCommissionPercent: Double = 4.0,
    val buyFixedBonus: Double = 6.0,
    val teamCommissionPercent: Double = 0.5,
    val updatedAt: Long = System.currentTimeMillis()
)

@Entity(
    tableName = "users",
    indices = [
        Index(value = ["email"], unique = true),
        Index(value = ["referralCode"], unique = true)
    ]
)
data class UserEntity(
    @PrimaryKey val uid: String,
    val fullName: String,
    val email: String,
    val role: String = "USER", // "USER" | "ADMIN"
    val referralCode: String,
    val referredByCode: String? = null,
    val referredByUid: String? = null,
    val walletBalance: Double = 0.0,
    val totalEarnings: Double = 0.0,
    val totalBuyVolume: Double = 0.0,
    val totalSellVolume: Double = 0.0,
    val suspended: Boolean = false,
    val createdAt: Long = System.currentTimeMillis()
)

@Entity(tableName = "buy_order_pool")
data class BuyOrderPoolEntity(
    @PrimaryKey val poolOrderId: String,
    val title: String,
    val providerName: String,
    val minAmount: Double,
    val maxAmount: Double,
    val active: Boolean = true,
    val createdAt: Long = System.currentTimeMillis()
)

@Entity(
    tableName = "transactions",
    indices = [
        Index(value = ["userId"]),
        Index(value = ["idempotencyKey"], unique = true)
    ]
)
data class TransactionEntity(
    @PrimaryKey val txId: String,
    val userId: String,
    val userName: String,
    val type: String, // "BUY" | "SELL"
    val amount: Double,
    val commissionPercent: Double,
    val commissionAmount: Double,
    val fixedBonus: Double,
    val netAmount: Double,
    val status: String, // "PENDING" | "APPROVED" | "REJECTED" | "COMPLETED"
    val paymentMethod: String,
    val destinationDetails: String,
    val bankAccountId: String? = null,
    val idempotencyKey: String,
    val adminNote: String? = null,
    val createdAt: Long = System.currentTimeMillis(),
    val updatedAt: Long = System.currentTimeMillis()
)

@Entity(
    tableName = "team_commissions",
    indices = [
        Index(value = ["earnerUserId"]),
        Index(value = ["sourceTxId"], unique = true)
    ]
)
data class TeamCommissionEntity(
    @PrimaryKey val commissionId: String,
    val earnerUserId: String,
    val sourceUserId: String,
    val sourceUserName: String,
    val sourceTxId: String,
    val sourceTxType: String,
    val sourceAmount: Double,
    val ratePercent: Double,
    val commissionEarned: Double,
    val createdAt: Long = System.currentTimeMillis()
)

@Entity(
    tableName = "bank_accounts",
    indices = [Index(value = ["userId"])]
)
data class BankAccountEntity(
    @PrimaryKey val accountId: String,
    val userId: String,
    val accountHolderName: String,
    val bankName: String,
    val accountNumber: String,
    val ifscCode: String,
    val upiId: String? = null,
    val verificationStatus: String = "PENDING", // "PENDING" | "VERIFIED" | "REJECTED"
    val adminNote: String? = null,
    val createdAt: Long = System.currentTimeMillis(),
    val updatedAt: Long = System.currentTimeMillis()
)

@Entity(
    tableName = "support_tickets",
    indices = [Index(value = ["userId"])]
)
data class SupportTicketEntity(
    @PrimaryKey val ticketId: String,
    val userId: String,
    val userName: String,
    val subject: String,
    val message: String,
    val status: String = "OPEN", // "OPEN" | "IN_PROGRESS" | "RESOLVED"
    val adminReply: String? = null,
    val createdAt: Long = System.currentTimeMillis(),
    val updatedAt: Long = System.currentTimeMillis()
)

@Entity(tableName = "audit_logs")
data class AuditLogEntity(
    @PrimaryKey val logId: String,
    val actorUserId: String,
    val actorRole: String,
    val action: String,
    val targetId: String,
    val details: String,
    val createdAt: Long = System.currentTimeMillis()
)
