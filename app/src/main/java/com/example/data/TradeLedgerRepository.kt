package com.example.data

import android.content.Context
import androidx.room.withTransaction
import com.example.data.local.AppDatabase
import com.example.data.local.AppSettingsEntity
import com.example.data.local.AuditLogEntity
import com.example.data.local.BankAccountEntity
import com.example.data.local.BuyOrderPoolEntity
import com.example.data.local.SessionStore
import com.example.data.local.SupportTicketEntity
import com.example.data.local.TeamCommissionEntity
import com.example.data.local.TransactionEntity
import com.example.data.local.UserEntity
import com.example.domain.CommissionCalculator
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.flow.map
import java.io.File
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import java.util.UUID

class TradeLedgerRepository(
    private val db: AppDatabase,
    private val sessionStore: SessionStore
) {
    private val settingsDao = db.settingsDao()
    private val userDao = db.userDao()
    private val buyPoolDao = db.buyOrderPoolDao()
    private val txDao = db.transactionDao()
    private val teamCommissionDao = db.teamCommissionDao()
    private val bankDao = db.bankAccountDao()
    private val supportDao = db.supportTicketDao()
    private val auditDao = db.auditLogDao()

    val activeUserIdFlow: Flow<String?> = sessionStore.activeUserIdFlow

    val settingsFlow: Flow<AppSettingsEntity> = settingsDao.observeSettings().map {
        it ?: AppSettingsEntity()
    }

    val activeBuyOrderPoolFlow: Flow<List<BuyOrderPoolEntity>> = buyPoolDao.observeActivePoolOrders()

    fun observeUser(uid: String): Flow<UserEntity?> = userDao.observeUser(uid)

    fun observeUserBuyHistory(uid: String): Flow<List<TransactionEntity>> =
        txDao.observeUserTransactionsByType(uid, "BUY")

    fun observeUserSellHistory(uid: String): Flow<List<TransactionEntity>> =
        txDao.observeUserTransactionsByType(uid, "SELL")

    fun observeUserTransactions(uid: String): Flow<List<TransactionEntity>> =
        txDao.observeUserTransactions(uid)

    fun observeUserBankAccounts(uid: String): Flow<List<BankAccountEntity>> =
        bankDao.observeUserBankAccounts(uid)

    fun observeUserSupportTickets(uid: String): Flow<List<SupportTicketEntity>> =
        supportDao.observeUserTickets(uid)

    fun observeDirectTeamMembers(uid: String): Flow<List<UserEntity>> =
        userDao.observeDirectTeamMembers(uid)

    fun observeTeamCommissions(uid: String): Flow<List<TeamCommissionEntity>> =
        teamCommissionDao.observeCommissionsForUser(uid)

    @Suppress("OPT_IN_USAGE")
    fun observeTeamBuyHistory(uid: String): Flow<List<TransactionEntity>> =
        userDao.observeDirectTeamMembers(uid).flatMapLatest { directMembers ->
            if (directMembers.isEmpty()) flowOf(emptyList())
            else txDao.observeTeamTransactionsByType("BUY", directMembers.map { it.uid })
        }

    @Suppress("OPT_IN_USAGE")
    fun observeTeamSellHistory(uid: String): Flow<List<TransactionEntity>> =
        userDao.observeDirectTeamMembers(uid).flatMapLatest { directMembers ->
            if (directMembers.isEmpty()) flowOf(emptyList())
            else txDao.observeTeamTransactionsByType("SELL", directMembers.map { it.uid })
        }

    fun observeAllUsers(): Flow<List<UserEntity>> = userDao.observeAllUsers()
    fun observeAllTransactions(): Flow<List<TransactionEntity>> = txDao.observeAllTransactions()
    fun observeAllBankAccounts(): Flow<List<BankAccountEntity>> = bankDao.observeAllBankAccounts()
    fun observeAllSupportTickets(): Flow<List<SupportTicketEntity>> = supportDao.observeAllTickets()
    fun observeAllTeamCommissions(): Flow<List<TeamCommissionEntity>> = teamCommissionDao.observeAllCommissions()
    fun observeAuditLogs(): Flow<List<AuditLogEntity>> = auditDao.observeRecentLogs()

    fun observeTotalTeamCount(uid: String): Flow<Int> =
        combine(userDao.observeDirectTeamMembers(uid), userDao.observeAllUsers()) { direct, all ->
            val directIds = direct.map { it.uid }.toSet()
            val secondLevelCount = all.count { it.referredByUid in directIds }
            direct.size + secondLevelCount
        }

    suspend fun ensureInitialized() {
        db.withTransaction {
            if (settingsDao.getSettingsOnce() == null) {
                settingsDao.upsertSettings(AppSettingsEntity())
            }
            if (userDao.getUserById(ADMIN_UID) == null) {
                userDao.insertUser(
                    UserEntity(
                        uid = ADMIN_UID,
                        fullName = "Platform Administrator",
                        email = ADMIN_EMAIL,
                        role = "ADMIN",
                        referralCode = "TL-ADMIN1",
                        walletBalance = 0.0,
                        totalEarnings = 0.0
                    )
                )
            }
            val defaultDesks = listOf(
                BuyOrderPoolEntity(
                    poolOrderId = "DESK-UPI-STD",
                    title = "Standard UPI Settlement Desk",
                    providerName = "Authorized UPI Gateway",
                    minAmount = 100.0,
                    maxAmount = 10000.0,
                    active = true
                ),
                BuyOrderPoolEntity(
                    poolOrderId = "DESK-IMPS-EXP",
                    title = "Express IMPS Order Desk",
                    providerName = "Authorized Banking Rail",
                    minAmount = 1000.0,
                    maxAmount = 50000.0,
                    active = true
                ),
                BuyOrderPoolEntity(
                    poolOrderId = "DESK-NEFT-PRO",
                    title = "Priority Settlement Desk",
                    providerName = "Authorized Clearing Partner",
                    minAmount = 5000.0,
                    maxAmount = 100000.0,
                    active = true
                )
            )
            buyPoolDao.upsertAll(defaultDesks)
        }
    }

    suspend fun registerOrSignIn(
        fullName: String,
        email: String,
        referralCodeInput: String?
    ): Result<UserEntity> = runCatching {
        ensureInitialized()
        val normalizedEmail = email.trim().lowercase(Locale.US)
        val cleanName = fullName.trim()
        require(normalizedEmail.contains("@") && normalizedEmail.contains(".")) {
            "Enter a valid email address."
        }
        val existing = userDao.getUserByEmail(normalizedEmail)
        if (existing != null) {
            if (existing.suspended) {
                error("This account has been suspended by an administrator.")
            }
            sessionStore.setActiveUserId(existing.uid)
            logAudit(existing.uid, existing.role, "SIGN_IN", existing.uid, "Signed in to account")
            return@runCatching existing
        }

        require(cleanName.length >= 2) { "Enter your full name (at least 2 characters)." }

        val normalizedRef = referralCodeInput?.trim()?.uppercase(Locale.US)?.takeIf { it.isNotEmpty() }
        var referrerUid: String? = null
        if (normalizedRef != null) {
            val referrer = userDao.getUserByReferralCode(normalizedRef)
                ?: throw IllegalArgumentException("Referral code '$normalizedRef' was not found.")
            if (referrer.suspended) {
                throw IllegalArgumentException("Referrer account is currently suspended.")
            }
            referrerUid = referrer.uid
        }

        var uniqueCode = CommissionCalculator.generateReferralCode()
        while (userDao.getUserByReferralCode(uniqueCode) != null) {
            uniqueCode = CommissionCalculator.generateReferralCode()
        }

        val newUser = UserEntity(
            uid = "USR-${UUID.randomUUID().toString().take(8).uppercase(Locale.US)}",
            fullName = cleanName,
            email = normalizedEmail,
            role = "USER",
            referralCode = uniqueCode,
            referredByCode = normalizedRef,
            referredByUid = referrerUid,
            walletBalance = 0.0,
            totalEarnings = 0.0
        )
        db.withTransaction {
            userDao.insertUser(newUser)
            logAudit(
                newUser.uid,
                newUser.role,
                "REGISTER",
                newUser.uid,
                if (normalizedRef != null) "Registered with referral $normalizedRef" else "Registered new account"
            )
        }
        sessionStore.setActiveUserId(newUser.uid)
        newUser
    }

    suspend fun signInAsAdmin(pin: String): Result<UserEntity> = runCatching {
        ensureInitialized()
        require(pin.trim() == ADMIN_PIN) { "Invalid Admin security PIN." }
        val admin = userDao.getUserById(ADMIN_UID)
            ?: throw IllegalStateException("Admin profile is unavailable.")
        sessionStore.setActiveUserId(admin.uid)
        logAudit(admin.uid, "ADMIN", "ADMIN_SIGN_IN", admin.uid, "Admin dashboard session started")
        admin
    }

    suspend fun signOut() {
        sessionStore.setActiveUserId(null)
    }

    suspend fun submitBuyOrder(
        userId: String,
        amount: Double,
        deskTitle: String,
        idempotencyKey: String
    ): Result<TransactionEntity> = runCatching {
        db.withTransaction {
            val user = userDao.getUserById(userId) ?: error("User not found.")
            require(!user.suspended) { "Account is suspended. Buy orders are disabled." }

            val duplicate = txDao.getByIdempotencyKey(idempotencyKey)
            if (duplicate != null) {
                throw IllegalStateException("Duplicate buy submission blocked (${duplicate.txId}).")
            }

            val settings = settingsDao.getSettingsOnce() ?: AppSettingsEntity()
            require(amount >= settings.minBuyAmount) {
                "Minimum Buy amount is ${CommissionCalculator.formatInr(settings.minBuyAmount)}."
            }
            require(amount <= settings.maxBuyAmount) {
                "Maximum Buy amount is ${CommissionCalculator.formatInr(settings.maxBuyAmount)}."
            }

            val breakdown = CommissionCalculator.calculateBuyBreakdown(
                orderAmount = amount,
                commissionPercent = settings.buyCommissionPercent,
                fixedBonus = settings.buyFixedBonus
            )

            val tx = TransactionEntity(
                txId = CommissionCalculator.generateTransactionId("BUY"),
                userId = user.uid,
                userName = user.fullName,
                type = "BUY",
                amount = breakdown.orderAmount,
                commissionPercent = breakdown.commissionPercent,
                commissionAmount = breakdown.percentageCommission,
                fixedBonus = breakdown.fixedBonus,
                netAmount = breakdown.totalSettlementCredit,
                status = "PENDING",
                paymentMethod = "AUTHORIZED_UPI",
                destinationDetails = deskTitle,
                idempotencyKey = idempotencyKey
            )
            txDao.insertTransaction(tx)
            logAudit(
                user.uid,
                user.role,
                "CREATE_BUY_ORDER",
                tx.txId,
                "Buy order ${CommissionCalculator.formatInr(tx.amount)} via $deskTitle (Commission ${tx.commissionPercent}% + ₹${tx.fixedBonus})"
            )
            tx
        }
    }

    suspend fun submitSellRequest(
        userId: String,
        amount: Double,
        upiId: String?,
        bankAccountId: String?,
        idempotencyKey: String
    ): Result<TransactionEntity> = runCatching {
        db.withTransaction {
            val user = userDao.getUserById(userId) ?: error("User not found.")
            require(!user.suspended) { "Account is suspended. Sell requests are disabled." }

            val duplicate = txDao.getByIdempotencyKey(idempotencyKey)
            if (duplicate != null) {
                throw IllegalStateException("Duplicate sell submission blocked (${duplicate.txId}).")
            }

            require(amount >= 100.0) { "Minimum Sell / withdrawal amount is ₹100." }
            require(amount <= user.walletBalance) {
                "Insufficient available balance (${CommissionCalculator.formatInr(user.walletBalance)})."
            }

            val cleanUpi = upiId?.trim()?.takeIf { it.isNotEmpty() }
            val method: String
            val destination: String
            var verifiedBankId: String? = null

            if (!bankAccountId.isNullOrBlank()) {
                val bank = bankDao.getById(bankAccountId)
                    ?: throw IllegalArgumentException("Selected bank account was not found.")
                require(bank.userId == user.uid) { "Unauthorized bank account selection." }
                require(bank.verificationStatus == "VERIFIED") {
                    "Only verified bank accounts can be selected for withdrawals."
                }
                method = "BANK_TRANSFER"
                destination = "${bank.bankName} (${CommissionCalculator.maskAccountNumber(bank.accountNumber)})"
                verifiedBankId = bank.accountId
            } else {
                require(!cleanUpi.isNullOrBlank() && CommissionCalculator.isValidUpi(cleanUpi)) {
                    "Enter a valid UPI ID (e.g. name@bank) or select a verified bank account."
                }
                method = "AUTHORIZED_UPI"
                destination = cleanUpi
            }

            val roundedAmount = CommissionCalculator.roundCurrency(amount)
            val updatedBalance = CommissionCalculator.roundCurrency(user.walletBalance - roundedAmount)
            userDao.updateUser(user.copy(walletBalance = updatedBalance))

            val tx = TransactionEntity(
                txId = CommissionCalculator.generateTransactionId("SELL"),
                userId = user.uid,
                userName = user.fullName,
                type = "SELL",
                amount = roundedAmount,
                commissionPercent = 0.0,
                commissionAmount = 0.0,
                fixedBonus = 0.0,
                netAmount = roundedAmount,
                status = "PENDING",
                paymentMethod = method,
                destinationDetails = destination,
                bankAccountId = verifiedBankId,
                idempotencyKey = idempotencyKey
            )
            txDao.insertTransaction(tx)
            logAudit(
                user.uid,
                user.role,
                "CREATE_SELL_REQUEST",
                tx.txId,
                "Sell request ${CommissionCalculator.formatInr(roundedAmount)} to $destination"
            )
            tx
        }
    }

    suspend fun saveBankAccount(
        userId: String,
        existingAccountId: String?,
        holderName: String,
        bankName: String,
        accountNumber: String,
        confirmAccountNumber: String,
        ifscCode: String,
        upiId: String?
    ): Result<BankAccountEntity> = runCatching {
        val cleanHolder = holderName.trim()
        val cleanBank = bankName.trim()
        val cleanAcc = accountNumber.trim().replace(" ", "")
        val cleanConfirm = confirmAccountNumber.trim().replace(" ", "")
        val cleanIfsc = ifscCode.trim().uppercase(Locale.US)
        val cleanUpi = upiId?.trim()?.takeIf { it.isNotEmpty() }

        require(cleanHolder.length >= 2) { "Account holder name is required." }
        require(cleanBank.length >= 2) { "Bank name is required." }
        require(cleanAcc.length in 9..18 && cleanAcc.all { it.isDigit() }) {
            "Account number must be 9 to 18 digits."
        }
        require(cleanAcc == cleanConfirm) { "Account numbers do not match." }
        require(CommissionCalculator.isValidIfsc(cleanIfsc)) {
            "Invalid IFSC format (expected e.g. HDFC0001234)."
        }
        if (cleanUpi != null) {
            require(CommissionCalculator.isValidUpi(cleanUpi)) {
                "Invalid UPI ID format (expected e.g. name@bank)."
            }
        }

        db.withTransaction {
            val user = userDao.getUserById(userId) ?: error("User not found.")
            val now = System.currentTimeMillis()
            val entity = if (existingAccountId != null) {
                val existing = bankDao.getById(existingAccountId) ?: error("Bank account not found.")
                require(existing.userId == userId) { "Unauthorized edit." }
                existing.copy(
                    accountHolderName = cleanHolder,
                    bankName = cleanBank,
                    accountNumber = cleanAcc,
                    ifscCode = cleanIfsc,
                    upiId = cleanUpi,
                    verificationStatus = "PENDING",
                    adminNote = "Updated details awaiting verification",
                    updatedAt = now
                )
            } else {
                BankAccountEntity(
                    accountId = "BNK-${UUID.randomUUID().toString().take(8).uppercase(Locale.US)}",
                    userId = user.uid,
                    accountHolderName = cleanHolder,
                    bankName = cleanBank,
                    accountNumber = cleanAcc,
                    ifscCode = cleanIfsc,
                    upiId = cleanUpi,
                    verificationStatus = "PENDING",
                    createdAt = now,
                    updatedAt = now
                )
            }
            bankDao.insertBankAccount(entity)
            logAudit(
                user.uid,
                user.role,
                if (existingAccountId == null) "ADD_BANK" else "EDIT_BANK",
                entity.accountId,
                "${entity.bankName} ${CommissionCalculator.maskAccountNumber(entity.accountNumber)}"
            )
            entity
        }
    }

    suspend fun createSupportTicket(
        userId: String,
        subject: String,
        message: String
    ): Result<SupportTicketEntity> = runCatching {
        val cleanSub = subject.trim()
        val cleanMsg = message.trim()
        require(cleanSub.length >= 3) { "Please enter a clear subject." }
        require(cleanMsg.length >= 10) { "Please describe your issue (at least 10 characters)." }

        db.withTransaction {
            val user = userDao.getUserById(userId) ?: error("User not found.")
            val ticket = SupportTicketEntity(
                ticketId = CommissionCalculator.generateTransactionId("TKT"),
                userId = user.uid,
                userName = user.fullName,
                subject = cleanSub,
                message = cleanMsg,
                status = "OPEN"
            )
            supportDao.insertTicket(ticket)
            logAudit(user.uid, user.role, "OPEN_SUPPORT_TICKET", ticket.ticketId, cleanSub)
            ticket
        }
    }

    // --- ADMIN OPERATIONS (strictly gated by actor.role == "ADMIN") ---

    suspend fun adminUpdateTransactionStatus(
        adminUid: String,
        txId: String,
        newStatus: String,
        adminNote: String?
    ): Result<Unit> = runCatching {
        db.withTransaction {
            val admin = requireAdmin(adminUid)
            val tx = txDao.getById(txId) ?: error("Transaction not found.")
            val settings = settingsDao.getSettingsOnce() ?: AppSettingsEntity()
            val txOwner = userDao.getUserById(tx.userId) ?: error("Transaction user not found.")

            require(tx.status != "COMPLETED" && tx.status != "REJECTED") {
                "Transaction is already in terminal state (${tx.status})."
            }

            val allowedTargets = when (tx.status) {
                "PENDING" -> setOf("APPROVED", "COMPLETED", "REJECTED")
                "APPROVED" -> setOf("COMPLETED", "REJECTED")
                else -> emptySet()
            }
            require(newStatus in allowedTargets) {
                "Invalid status transition from ${tx.status} to $newStatus."
            }

            val now = System.currentTimeMillis()
            val updatedTx = tx.copy(
                status = newStatus,
                adminNote = adminNote?.trim()?.takeIf { it.isNotEmpty() },
                updatedAt = now
            )
            txDao.updateTransaction(updatedTx)

            if (tx.type == "BUY") {
                // Credit BUY settlement & commission once when transitioning from PENDING -> APPROVED/COMPLETED
                // Wait: if PENDING -> APPROVED, credit now; if APPROVED -> COMPLETED later, do NOT credit twice!
                if (tx.status == "PENDING" && (newStatus == "APPROVED" || newStatus == "COMPLETED")) {
                    val commEarned = CommissionCalculator.roundCurrency(tx.commissionAmount + tx.fixedBonus)
                    userDao.updateUser(
                        txOwner.copy(
                            walletBalance = CommissionCalculator.roundCurrency(txOwner.walletBalance + tx.netAmount),
                            totalEarnings = CommissionCalculator.roundCurrency(txOwner.totalEarnings + commEarned),
                            totalBuyVolume = CommissionCalculator.roundCurrency(txOwner.totalBuyVolume + tx.amount)
                        )
                    )
                    awardTeamCommissionIfEligible(txOwner, tx, settings)
                }
            } else if (tx.type == "SELL") {
                if (newStatus == "REJECTED") {
                    // Refund reserved withdrawal amount back to wallet
                    userDao.updateUser(
                        txOwner.copy(
                            walletBalance = CommissionCalculator.roundCurrency(txOwner.walletBalance + tx.amount)
                        )
                    )
                } else if (newStatus == "COMPLETED") {
                    userDao.updateUser(
                        txOwner.copy(
                            totalSellVolume = CommissionCalculator.roundCurrency(txOwner.totalSellVolume + tx.amount)
                        )
                    )
                    awardTeamCommissionIfEligible(txOwner, tx, settings)
                }
            }

            logAudit(
                admin.uid,
                admin.role,
                "TX_${newStatus}",
                tx.txId,
                "${tx.type} ${CommissionCalculator.formatInr(tx.amount)} updated ${tx.status} -> $newStatus"
            )
        }
    }

    private suspend fun awardTeamCommissionIfEligible(
        txOwner: UserEntity,
        tx: TransactionEntity,
        settings: AppSettingsEntity
    ) {
        val referrerUid = txOwner.referredByUid ?: return
        // Duplicate protection #1: explicit check
        if (teamCommissionDao.getBySourceTxId(tx.txId) != null) return

        val referrer = userDao.getUserById(referrerUid) ?: return
        if (referrer.suspended) return

        val commission = CommissionCalculator.calculateTeamCommission(
            amount = tx.amount,
            teamRatePercent = settings.teamCommissionPercent
        )
        if (commission <= 0.0) return

        val record = TeamCommissionEntity(
            commissionId = "COM-${UUID.randomUUID().toString().take(8).uppercase(Locale.US)}",
            earnerUserId = referrer.uid,
            sourceUserId = txOwner.uid,
            sourceUserName = txOwner.fullName,
            sourceTxId = tx.txId,
            sourceTxType = tx.type,
            sourceAmount = tx.amount,
            ratePercent = settings.teamCommissionPercent,
            commissionEarned = commission
        )
        // Duplicate protection #2: SQLite UNIQUE index on sourceTxId + IGNORE conflict
        val insertedRowId = teamCommissionDao.insertCommission(record)
        if (insertedRowId != -1L) {
            userDao.updateUser(
                referrer.copy(
                    walletBalance = CommissionCalculator.roundCurrency(referrer.walletBalance + commission),
                    totalEarnings = CommissionCalculator.roundCurrency(referrer.totalEarnings + commission)
                )
            )
            logAudit(
                "SYSTEM",
                "SYSTEM",
                "TEAM_COMMISSION_PAID",
                record.commissionId,
                "Credited ${CommissionCalculator.formatInr(commission)} (${settings.teamCommissionPercent}%) to ${referrer.uid} for ${tx.txId}"
            )
        }
    }

    suspend fun adminUpdateSettings(
        adminUid: String,
        minBuy: Double,
        maxBuy: Double,
        buyCommissionPercent: Double,
        buyFixedBonus: Double,
        teamCommissionPercent: Double
    ): Result<Unit> = runCatching {
        require(minBuy >= 100.0) { "Minimum Buy cannot be less than ₹100." }
        require(maxBuy >= minBuy) { "Maximum Buy must be >= Minimum Buy." }
        require(buyCommissionPercent in 0.0..50.0) { "Buy commission % must be between 0 and 50." }
        require(buyFixedBonus in 0.0..5000.0) { "Fixed commission must be between ₹0 and ₹5,000." }
        require(teamCommissionPercent in 0.0..20.0) { "Team commission % must be between 0 and 20." }

        db.withTransaction {
            val admin = requireAdmin(adminUid)
            val updated = AppSettingsEntity(
                id = 1,
                minBuyAmount = CommissionCalculator.roundCurrency(minBuy),
                maxBuyAmount = CommissionCalculator.roundCurrency(maxBuy),
                buyCommissionPercent = CommissionCalculator.roundCurrency(buyCommissionPercent),
                buyFixedBonus = CommissionCalculator.roundCurrency(buyFixedBonus),
                teamCommissionPercent = CommissionCalculator.roundCurrency(teamCommissionPercent),
                updatedAt = System.currentTimeMillis()
            )
            settingsDao.upsertSettings(updated)
            logAudit(
                admin.uid,
                admin.role,
                "UPDATE_SETTINGS",
                "SETTINGS-1",
                "Buy: ${updated.buyCommissionPercent}% + ₹${updated.buyFixedBonus}, Range: ₹${updated.minBuyAmount}-₹${updated.maxBuyAmount}, Team: ${updated.teamCommissionPercent}%"
            )
        }
    }

    suspend fun adminVerifyBankAccount(
        adminUid: String,
        accountId: String,
        approved: Boolean,
        note: String?
    ): Result<Unit> = runCatching {
        db.withTransaction {
            val admin = requireAdmin(adminUid)
            val bank = bankDao.getById(accountId) ?: error("Bank account not found.")
            val status = if (approved) "VERIFIED" else "REJECTED"
            bankDao.updateBankAccount(
                bank.copy(
                    verificationStatus = status,
                    adminNote = note?.trim()?.takeIf { it.isNotEmpty() },
                    updatedAt = System.currentTimeMillis()
                )
            )
            logAudit(
                admin.uid,
                admin.role,
                "BANK_$status",
                bank.accountId,
                "${bank.bankName} (${CommissionCalculator.maskAccountNumber(bank.accountNumber)}) -> $status"
            )
        }
    }

    suspend fun adminToggleUserSuspension(
        adminUid: String,
        targetUid: String,
        suspend: Boolean
    ): Result<Unit> = runCatching {
        db.withTransaction {
            val admin = requireAdmin(adminUid)
            val target = userDao.getUserById(targetUid) ?: error("User not found.")
            require(target.role != "ADMIN") { "Cannot suspend an administrator account." }
            userDao.updateUser(target.copy(suspended = suspend))
            logAudit(
                admin.uid,
                admin.role,
                if (suspend) "SUSPEND_USER" else "RESTORE_USER",
                target.uid,
                "${target.email} suspended=$suspend"
            )
        }
    }

    suspend fun adminReplySupportTicket(
        adminUid: String,
        ticketId: String,
        status: String,
        reply: String
    ): Result<Unit> = runCatching {
        require(reply.trim().isNotEmpty()) { "Reply message cannot be empty." }
        db.withTransaction {
            val admin = requireAdmin(adminUid)
            val ticket = supportDao.getById(ticketId) ?: error("Ticket not found.")
            supportDao.updateTicket(
                ticket.copy(
                    status = status,
                    adminReply = reply.trim(),
                    updatedAt = System.currentTimeMillis()
                )
            )
            logAudit(admin.uid, admin.role, "REPLY_TICKET", ticket.ticketId, "Status=$status")
        }
    }

    fun exportTransactionsCsv(context: Context, transactions: List<TransactionEntity>): File {
        val dir = File(context.cacheDir, "exports").apply { mkdirs() }
        val stamp = SimpleDateFormat("yyyyMMdd_HHmmss", Locale.US).format(Date())
        val file = File(dir, "tradeledger_report_$stamp.csv")
        val dateFmt = SimpleDateFormat("yyyy-MM-dd HH:mm:ss", Locale.US)

        val sb = StringBuilder()
        sb.appendLine("TxID,UserID,UserName,Type,AmountINR,CommissionPct,CommissionAmtINR,FixedBonusINR,NetAmountINR,Status,Method,Destination,CreatedAt")
        transactions.forEach { tx ->
            sb.appendLine(
                listOf(
                    tx.txId,
                    tx.userId,
                    escapeCsv(tx.userName),
                    tx.type,
                    tx.amount.toString(),
                    tx.commissionPercent.toString(),
                    tx.commissionAmount.toString(),
                    tx.fixedBonus.toString(),
                    tx.netAmount.toString(),
                    tx.status,
                    tx.paymentMethod,
                    escapeCsv(tx.destinationDetails),
                    dateFmt.format(Date(tx.createdAt))
                ).joinToString(",")
            )
        }
        file.writeText(sb.toString())
        return file
    }

    private fun escapeCsv(value: String): String {
        val clean = value.replace("\"", "\"\"")
        return "\"$clean\""
    }

    private suspend fun requireAdmin(adminUid: String): UserEntity {
        val actor = userDao.getUserById(adminUid) ?: error("Session expired.")
        require(actor.role == "ADMIN" && !actor.suspended) {
            "Administrator permission required."
        }
        return actor
    }

    private suspend fun logAudit(
        actorUserId: String,
        actorRole: String,
        action: String,
        targetId: String,
        details: String
    ) {
        auditDao.insertLog(
            AuditLogEntity(
                logId = "LOG-${UUID.randomUUID().toString().take(8).uppercase(Locale.US)}",
                actorUserId = actorUserId,
                actorRole = actorRole,
                action = action,
                targetId = targetId,
                details = details
            )
        )
    }

    companion object {
        const val ADMIN_UID = "ADMIN-001"
        const val ADMIN_EMAIL = "admin@tradeledger.app"
        const val ADMIN_PIN = "2468"
    }
}
