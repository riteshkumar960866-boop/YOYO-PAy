package com.example.ui

import android.content.Context
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.data.TradeLedgerRepository
import com.example.data.local.AppSettingsEntity
import com.example.data.local.AuditLogEntity
import com.example.data.local.BankAccountEntity
import com.example.data.local.BuyOrderPoolEntity
import com.example.data.local.SupportTicketEntity
import com.example.data.local.TeamCommissionEntity
import com.example.data.local.TransactionEntity
import com.example.data.local.UserEntity
import com.example.domain.CommissionCalculator
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import java.io.File
import java.util.Calendar
import java.util.UUID

sealed interface AuthSessionState {
    data object Loading : AuthSessionState
    data object SignedOut : AuthSessionState
    data class SignedIn(val user: UserEntity) : AuthSessionState
}

data class UserDashboardState(
    val user: UserEntity,
    val settings: AppSettingsEntity,
    val todaysProfit: Double,
    val dailyTeamCommission: Double,
    val totalTeamCommission: Double,
    val directTeamMembers: List<UserEntity>,
    val totalTeamCount: Int,
    val buyOrderPool: List<BuyOrderPoolEntity>,
    val buyHistory: List<TransactionEntity>,
    val sellHistory: List<TransactionEntity>,
    val allUserTransactions: List<TransactionEntity>,
    val teamBuyHistory: List<TransactionEntity>,
    val teamSellHistory: List<TransactionEntity>,
    val teamCommissions: List<TeamCommissionEntity>,
    val bankAccounts: List<BankAccountEntity>,
    val supportTickets: List<SupportTicketEntity>
)

data class AdminDashboardState(
    val users: List<UserEntity> = emptyList(),
    val transactions: List<TransactionEntity> = emptyList(),
    val bankAccounts: List<BankAccountEntity> = emptyList(),
    val supportTickets: List<SupportTicketEntity> = emptyList(),
    val teamCommissions: List<TeamCommissionEntity> = emptyList(),
    val auditLogs: List<AuditLogEntity> = emptyList(),
    val settings: AppSettingsEntity = AppSettingsEntity()
)

class MainViewModel(
    private val repository: TradeLedgerRepository
) : ViewModel() {

    private val _feedbackMessage = MutableStateFlow<String?>(null)
    val feedbackMessage: StateFlow<String?> = _feedbackMessage.asStateFlow()

    private val _errorMessage = MutableStateFlow<String?>(null)
    val errorMessage: StateFlow<String?> = _errorMessage.asStateFlow()

    private val _isBusy = MutableStateFlow(false)
    val isBusy: StateFlow<Boolean> = _isBusy.asStateFlow()

    init {
        viewModelScope.launch {
            repository.ensureInitialized()
        }
    }

    @OptIn(ExperimentalCoroutinesApi::class)
    val authState: StateFlow<AuthSessionState> = repository.activeUserIdFlow
        .flatMapLatest { uid ->
            if (uid.isNullOrBlank()) {
                flowOf(AuthSessionState.SignedOut)
            } else {
                repository.observeUser(uid).map { user ->
                    if (user == null) AuthSessionState.SignedOut
                    else AuthSessionState.SignedIn(user)
                }
            }
        }
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000L),
            initialValue = AuthSessionState.Loading
        )

    @OptIn(ExperimentalCoroutinesApi::class)
    val dashboardState: StateFlow<UserDashboardState?> = repository.activeUserIdFlow
        .flatMapLatest { uid ->
            if (uid.isNullOrBlank()) {
                flowOf(null)
            } else {
                combine(
                    repository.observeUser(uid),
                    repository.settingsFlow,
                    repository.observeDirectTeamMembers(uid),
                    repository.observeTotalTeamCount(uid),
                    repository.activeBuyOrderPoolFlow,
                    repository.observeUserBuyHistory(uid),
                    repository.observeUserSellHistory(uid),
                    repository.observeUserTransactions(uid),
                    repository.observeTeamBuyHistory(uid),
                    repository.observeTeamSellHistory(uid),
                    repository.observeTeamCommissions(uid),
                    repository.observeUserBankAccounts(uid),
                    repository.observeUserSupportTickets(uid)
                ) { values ->
                    val user = values[0] as UserEntity? ?: return@combine null
                    val settings = values[1] as AppSettingsEntity
                    @Suppress("UNCHECKED_CAST")
                    val directMembers = values[2] as List<UserEntity>
                    val totalTeamCount = values[3] as Int
                    @Suppress("UNCHECKED_CAST")
                    val pool = values[4] as List<BuyOrderPoolEntity>
                    @Suppress("UNCHECKED_CAST")
                    val buys = values[5] as List<TransactionEntity>
                    @Suppress("UNCHECKED_CAST")
                    val sells = values[6] as List<TransactionEntity>
                    @Suppress("UNCHECKED_CAST")
                    val allTx = values[7] as List<TransactionEntity>
                    @Suppress("UNCHECKED_CAST")
                    val teamBuys = values[8] as List<TransactionEntity>
                    @Suppress("UNCHECKED_CAST")
                    val teamSells = values[9] as List<TransactionEntity>
                    @Suppress("UNCHECKED_CAST")
                    val teamComms = values[10] as List<TeamCommissionEntity>
                    @Suppress("UNCHECKED_CAST")
                    val banks = values[11] as List<BankAccountEntity>
                    @Suppress("UNCHECKED_CAST")
                    val tickets = values[12] as List<SupportTicketEntity>

                    val startOfDay = startOfTodayMillis()
                    val todayBuyProfit = buys
                        .filter { (it.status == "APPROVED" || it.status == "COMPLETED") && it.updatedAt >= startOfDay }
                        .sumOf { it.commissionAmount + it.fixedBonus }
                    val dailyTeamComm = teamComms
                        .filter { it.createdAt >= startOfDay }
                        .sumOf { it.commissionEarned }
                    val totalTeamComm = teamComms.sumOf { it.commissionEarned }

                    UserDashboardState(
                        user = user,
                        settings = settings,
                        todaysProfit = CommissionCalculator.roundCurrency(todayBuyProfit + dailyTeamComm),
                        dailyTeamCommission = CommissionCalculator.roundCurrency(dailyTeamComm),
                        totalTeamCommission = CommissionCalculator.roundCurrency(totalTeamComm),
                        directTeamMembers = directMembers,
                        totalTeamCount = totalTeamCount,
                        buyOrderPool = pool,
                        buyHistory = buys,
                        sellHistory = sells,
                        allUserTransactions = allTx,
                        teamBuyHistory = teamBuys,
                        teamSellHistory = teamSells,
                        teamCommissions = teamComms,
                        bankAccounts = banks,
                        supportTickets = tickets
                    )
                }
            }
        }
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000L),
            initialValue = null
        )

    val adminState: StateFlow<AdminDashboardState> = combine(
        repository.observeAllUsers(),
        repository.observeAllTransactions(),
        repository.observeAllBankAccounts(),
        repository.observeAllSupportTickets(),
        repository.observeAllTeamCommissions(),
        repository.observeAuditLogs(),
        repository.settingsFlow
    ) { values ->
        @Suppress("UNCHECKED_CAST")
        AdminDashboardState(
            users = values[0] as List<UserEntity>,
            transactions = values[1] as List<TransactionEntity>,
            bankAccounts = values[2] as List<BankAccountEntity>,
            supportTickets = values[3] as List<SupportTicketEntity>,
            teamCommissions = values[4] as List<TeamCommissionEntity>,
            auditLogs = values[5] as List<AuditLogEntity>,
            settings = values[6] as AppSettingsEntity
        )
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5000L),
        initialValue = AdminDashboardState()
    )

    fun clearMessages() {
        _feedbackMessage.value = null
        _errorMessage.value = null
    }

    fun registerOrSignIn(fullName: String, email: String, referralCode: String?) {
        runAction {
            val user = repository.registerOrSignIn(fullName, email, referralCode).getOrThrow()
            "Welcome, ${user.fullName}"
        }
    }

    fun signInAsAdmin(pin: String) {
        runAction {
            repository.signInAsAdmin(pin).getOrThrow()
            "Signed in to Admin Console"
        }
    }

    fun signOut() {
        viewModelScope.launch {
            repository.signOut()
            clearMessages()
        }
    }

    fun placeBuyOrder(userId: String, amount: Double, deskTitle: String, idempotencyKey: String = UUID.randomUUID().toString()) {
        runAction {
            val tx = repository.submitBuyOrder(userId, amount, deskTitle, idempotencyKey).getOrThrow()
            "Buy order ${tx.txId} submitted for verification."
        }
    }

    fun submitSellRequest(
        userId: String,
        amount: Double,
        upiId: String?,
        bankAccountId: String?,
        idempotencyKey: String = UUID.randomUUID().toString()
    ) {
        runAction {
            val tx = repository.submitSellRequest(userId, amount, upiId, bankAccountId, idempotencyKey).getOrThrow()
            "Sell request ${tx.txId} submitted."
        }
    }

    fun saveBankAccount(
        userId: String,
        existingAccountId: String?,
        holderName: String,
        bankName: String,
        accountNumber: String,
        confirmAccountNumber: String,
        ifscCode: String,
        upiId: String?,
        onSuccess: () -> Unit = {}
    ) {
        runAction(onSuccess = onSuccess) {
            repository.saveBankAccount(
                userId,
                existingAccountId,
                holderName,
                bankName,
                accountNumber,
                confirmAccountNumber,
                ifscCode,
                upiId
            ).getOrThrow()
            if (existingAccountId == null) "Bank account added and pending verification."
            else "Bank details updated and submitted for verification."
        }
    }

    fun submitSupportTicket(userId: String, subject: String, message: String, onSuccess: () -> Unit = {}) {
        runAction(onSuccess = onSuccess) {
            val ticket = repository.createSupportTicket(userId, subject, message).getOrThrow()
            "Support ticket ${ticket.ticketId} created."
        }
    }

    fun adminUpdateTransactionStatus(adminUid: String, txId: String, newStatus: String, note: String?) {
        runAction {
            repository.adminUpdateTransactionStatus(adminUid, txId, newStatus, note).getOrThrow()
            "Transaction $txId marked $newStatus."
        }
    }

    fun adminUpdateSettings(
        adminUid: String,
        minBuy: Double,
        maxBuy: Double,
        buyCommissionPercent: Double,
        buyFixedBonus: Double,
        teamCommissionPercent: Double
    ) {
        runAction {
            repository.adminUpdateSettings(
                adminUid, minBuy, maxBuy, buyCommissionPercent, buyFixedBonus, teamCommissionPercent
            ).getOrThrow()
            "Commission and limit settings saved."
        }
    }

    fun adminVerifyBankAccount(adminUid: String, accountId: String, approved: Boolean, note: String?) {
        runAction {
            repository.adminVerifyBankAccount(adminUid, accountId, approved, note).getOrThrow()
            if (approved) "Bank account verified." else "Bank account rejected."
        }
    }

    fun adminToggleSuspension(adminUid: String, targetUid: String, suspend: Boolean) {
        runAction {
            repository.adminToggleUserSuspension(adminUid, targetUid, suspend).getOrThrow()
            if (suspend) "Account suspended." else "Account restored."
        }
    }

    fun adminReplyTicket(adminUid: String, ticketId: String, status: String, reply: String) {
        runAction {
            repository.adminReplySupportTicket(adminUid, ticketId, status, reply).getOrThrow()
            "Support ticket $ticketId updated."
        }
    }

    fun exportCsvReport(context: Context, transactions: List<TransactionEntity>): File {
        return repository.exportTransactionsCsv(context, transactions)
    }

    private fun runAction(onSuccess: () -> Unit = {}, block: suspend () -> String) {
        viewModelScope.launch {
            _isBusy.value = true
            _errorMessage.value = null
            _feedbackMessage.value = null
            try {
                val msg = block()
                _feedbackMessage.value = msg
                onSuccess()
            } catch (e: Exception) {
                _errorMessage.value = e.message ?: "Operation failed."
            } finally {
                _isBusy.value = false
            }
        }
    }

    private fun startOfTodayMillis(): Long {
        val cal = Calendar.getInstance()
        cal.set(Calendar.HOUR_OF_DAY, 0)
        cal.set(Calendar.MINUTE, 0)
        cal.set(Calendar.SECOND, 0)
        cal.set(Calendar.MILLISECOND, 0)
        return cal.timeInMillis
    }
}
