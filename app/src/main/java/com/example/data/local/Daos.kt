package com.example.data.local

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Update
import kotlinx.coroutines.flow.Flow

@Dao
interface SettingsDao {
    @Query("SELECT * FROM app_settings WHERE id = 1")
    fun observeSettings(): Flow<AppSettingsEntity?>

    @Query("SELECT * FROM app_settings WHERE id = 1")
    suspend fun getSettingsOnce(): AppSettingsEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertSettings(settings: AppSettingsEntity)
}

@Dao
interface UserDao {
    @Query("SELECT * FROM users WHERE uid = :uid")
    fun observeUser(uid: String): Flow<UserEntity?>

    @Query("SELECT * FROM users WHERE uid = :uid")
    suspend fun getUserById(uid: String): UserEntity?

    @Query("SELECT * FROM users WHERE email = :email LIMIT 1")
    suspend fun getUserByEmail(email: String): UserEntity?

    @Query("SELECT * FROM users WHERE referralCode = :code LIMIT 1")
    suspend fun getUserByReferralCode(code: String): UserEntity?

    @Query("SELECT * FROM users ORDER BY createdAt DESC")
    fun observeAllUsers(): Flow<List<UserEntity>>

    @Query("SELECT * FROM users WHERE referredByUid = :uid ORDER BY createdAt DESC")
    fun observeDirectTeamMembers(uid: String): Flow<List<UserEntity>>

    @Query("SELECT * FROM users WHERE referredByUid = :uid")
    suspend fun getDirectTeamMembersOnce(uid: String): List<UserEntity>

    @Insert(onConflict = OnConflictStrategy.ABORT)
    suspend fun insertUser(user: UserEntity)

    @Update
    suspend fun updateUser(user: UserEntity)
}

@Dao
interface BuyOrderPoolDao {
    @Query("SELECT * FROM buy_order_pool WHERE active = 1 ORDER BY minAmount ASC")
    fun observeActivePoolOrders(): Flow<List<BuyOrderPoolEntity>>

    @Query("SELECT * FROM buy_order_pool ORDER BY minAmount ASC")
    fun observeAllPoolOrders(): Flow<List<BuyOrderPoolEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertAll(orders: List<BuyOrderPoolEntity>)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsert(order: BuyOrderPoolEntity)
}

@Dao
interface TransactionDao {
    @Query("SELECT * FROM transactions WHERE userId = :uid AND type = :type ORDER BY createdAt DESC")
    fun observeUserTransactionsByType(uid: String, type: String): Flow<List<TransactionEntity>>

    @Query("SELECT * FROM transactions WHERE userId = :uid ORDER BY createdAt DESC")
    fun observeUserTransactions(uid: String): Flow<List<TransactionEntity>>

    @Query("SELECT * FROM transactions ORDER BY createdAt DESC")
    fun observeAllTransactions(): Flow<List<TransactionEntity>>

    @Query("SELECT * FROM transactions WHERE type = :type AND userId IN (:memberIds) ORDER BY createdAt DESC")
    fun observeTeamTransactionsByType(type: String, memberIds: List<String>): Flow<List<TransactionEntity>>

    @Query("SELECT * FROM transactions WHERE txId = :txId")
    suspend fun getById(txId: String): TransactionEntity?

    @Query("SELECT * FROM transactions WHERE idempotencyKey = :key LIMIT 1")
    suspend fun getByIdempotencyKey(key: String): TransactionEntity?

    @Insert(onConflict = OnConflictStrategy.ABORT)
    suspend fun insertTransaction(tx: TransactionEntity)

    @Update
    suspend fun updateTransaction(tx: TransactionEntity)
}

@Dao
interface TeamCommissionDao {
    @Query("SELECT * FROM team_commissions WHERE earnerUserId = :uid ORDER BY createdAt DESC")
    fun observeCommissionsForUser(uid: String): Flow<List<TeamCommissionEntity>>

    @Query("SELECT * FROM team_commissions ORDER BY createdAt DESC")
    fun observeAllCommissions(): Flow<List<TeamCommissionEntity>>

    @Query("SELECT * FROM team_commissions WHERE sourceTxId = :txId LIMIT 1")
    suspend fun getBySourceTxId(txId: String): TeamCommissionEntity?

    @Insert(onConflict = OnConflictStrategy.IGNORE)
    suspend fun insertCommission(commission: TeamCommissionEntity): Long
}

@Dao
interface BankAccountDao {
    @Query("SELECT * FROM bank_accounts WHERE userId = :uid ORDER BY createdAt DESC")
    fun observeUserBankAccounts(uid: String): Flow<List<BankAccountEntity>>

    @Query("SELECT * FROM bank_accounts ORDER BY createdAt DESC")
    fun observeAllBankAccounts(): Flow<List<BankAccountEntity>>

    @Query("SELECT * FROM bank_accounts WHERE accountId = :accountId")
    suspend fun getById(accountId: String): BankAccountEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertBankAccount(account: BankAccountEntity)

    @Update
    suspend fun updateBankAccount(account: BankAccountEntity)
}

@Dao
interface SupportTicketDao {
    @Query("SELECT * FROM support_tickets WHERE userId = :uid ORDER BY createdAt DESC")
    fun observeUserTickets(uid: String): Flow<List<SupportTicketEntity>>

    @Query("SELECT * FROM support_tickets ORDER BY createdAt DESC")
    fun observeAllTickets(): Flow<List<SupportTicketEntity>>

    @Query("SELECT * FROM support_tickets WHERE ticketId = :ticketId")
    suspend fun getById(ticketId: String): SupportTicketEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertTicket(ticket: SupportTicketEntity)

    @Update
    suspend fun updateTicket(ticket: SupportTicketEntity)
}

@Dao
interface AuditLogDao {
    @Query("SELECT * FROM audit_logs ORDER BY createdAt DESC LIMIT 200")
    fun observeRecentLogs(): Flow<List<AuditLogEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertLog(log: AuditLogEntity)
}
