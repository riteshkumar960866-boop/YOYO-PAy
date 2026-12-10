package com.example.ui.screens

import android.content.Intent
import androidx.activity.compose.BackHandler
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.ScrollableTabRow
import androidx.compose.material3.Tab
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.core.content.FileProvider
import com.example.domain.CommissionCalculator
import com.example.ui.AdminDashboardState
import com.example.ui.components.EmptyLedgerState
import com.example.ui.components.formatTimestamp
import com.example.ui.theme.EmeraldSuccess
import com.example.ui.theme.JetBrainsMonoFamily
import com.example.ui.theme.PureWhite
import com.example.ui.theme.SlateBackground
import com.example.ui.theme.SoftBlueBorder
import com.example.ui.theme.TrustBlue
import java.io.File

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AdminScreen(
    adminState: AdminDashboardState,
    adminUid: String,
    isBusy: Boolean,
    onBack: () -> Unit,
    onUpdateTxStatus: (txId: String, status: String, note: String?) -> Unit,
    onSaveSettings: (minBuy: Double, maxBuy: Double, buyPct: Double, buyFixed: Double, teamPct: Double) -> Unit,
    onVerifyBank: (accountId: String, approved: Boolean, note: String?) -> Unit,
    onToggleSuspension: (uid: String, suspend: Boolean) -> Unit,
    onReplyTicket: (ticketId: String, status: String, reply: String) -> Unit,
    onExportCsv: (List<com.example.data.local.TransactionEntity>) -> File
) {
    BackHandler { onBack() }

    val context = LocalContext.current
    var selectedTab by remember { mutableIntStateOf(0) }
    var txFilter by remember { mutableStateOf("ALL") }
    val tabs = listOf("Orders", "Users", "Banks", "Reports", "Rules", "Support", "Audit")

    Scaffold(
        containerColor = SlateBackground,
        topBar = {
            TopAppBar(
                title = {
                    Column {
                        Text("Admin Control Center", fontWeight = FontWeight.Bold)
                        Text(
                            text = "Pending Orders: ${adminState.transactions.count { it.status == "PENDING" }} • Pending Banks: ${adminState.bankAccounts.count { it.verificationStatus == "PENDING" }}",
                            style = MaterialTheme.typography.labelSmall,
                            color = TrustBlue
                        )
                    }
                },
                navigationIcon = {
                    IconButton(onClick = onBack) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back")
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(containerColor = PureWhite)
            )
        }
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            ScrollableTabRow(
                selectedTabIndex = selectedTab,
                containerColor = PureWhite,
                edgePadding = 12.dp
            ) {
                tabs.forEachIndexed { idx, label ->
                    Tab(
                        selected = selectedTab == idx,
                        onClick = { selectedTab = idx },
                        text = { Text(label, fontWeight = FontWeight.SemiBold) }
                    )
                }
            }

            Box(
                modifier = Modifier.fillMaxSize(),
                contentAlignment = Alignment.TopCenter
            ) {
                LazyColumn(
                    modifier = Modifier
                        .widthIn(max = 680.dp)
                        .fillMaxSize(),
                    contentPadding = PaddingValues(16.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    when (selectedTab) {
                        0 -> {
                            item {
                                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                    listOf("ALL", "PENDING", "BUY", "SELL").forEach { f ->
                                        FilterChip(
                                            selected = txFilter == f,
                                            onClick = { txFilter = f },
                                            label = { Text(f) }
                                        )
                                    }
                                }
                            }
                            val filtered = adminState.transactions.filter { tx ->
                                when (txFilter) {
                                    "PENDING" -> tx.status == "PENDING"
                                    "BUY" -> tx.type == "BUY"
                                    "SELL" -> tx.type == "SELL"
                                    else -> true
                                }
                            }
                            if (filtered.isEmpty()) {
                                item {
                                    EmptyLedgerState(
                                        title = "No matching orders",
                                        subtitle = "User Buy and Sell transactions appear here for verification and settlement."
                                    )
                                }
                            } else {
                                items(filtered, key = { it.txId }) { tx ->
                                    AdminTransactionCard(
                                        tx = tx,
                                        isBusy = isBusy,
                                        onUpdateStatus = onUpdateTxStatus
                                    )
                                }
                            }
                        }

                        1 -> {
                            items(adminState.users, key = { it.uid }) { user ->
                                AdminUserCard(
                                    user = user,
                                    isBusy = isBusy,
                                    onToggleSuspend = onToggleSuspension
                                )
                            }
                        }

                        2 -> {
                            if (adminState.bankAccounts.isEmpty()) {
                                item {
                                    EmptyLedgerState(
                                        title = "No bank accounts submitted",
                                        subtitle = "User bank accounts awaiting verification will appear here."
                                    )
                                }
                            } else {
                                items(adminState.bankAccounts, key = { it.accountId }) { bank ->
                                    AdminBankCard(
                                        bank = bank,
                                        isBusy = isBusy,
                                        onVerify = onVerifyBank
                                    )
                                }
                            }
                        }

                        3 -> {
                            item {
                                AdminReportsCard(
                                    adminState = adminState,
                                    onExportCsv = {
                                        val file = onExportCsv(adminState.transactions)
                                        val uri = FileProvider.getUriForFile(
                                            context,
                                            "${context.packageName}.fileprovider",
                                            file
                                        )
                                        val intent = Intent(Intent.ACTION_SEND).apply {
                                            type = "text/csv"
                                            putExtra(Intent.EXTRA_STREAM, uri)
                                            addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
                                        }
                                        context.startActivity(Intent.createChooser(intent, "Export Transaction Report"))
                                    }
                                )
                            }
                            if (adminState.teamCommissions.isNotEmpty()) {
                                item {
                                    Text(
                                        text = "Team Commission Payout Ledger (${adminState.teamCommissions.size})",
                                        style = MaterialTheme.typography.titleMedium,
                                        fontWeight = FontWeight.Bold
                                    )
                                }
                                items(adminState.teamCommissions, key = { it.commissionId }) { com ->
                                    Card(
                                        shape = RoundedCornerShape(14.dp),
                                        colors = CardDefaults.cardColors(containerColor = PureWhite),
                                        border = BorderStroke(1.dp, SoftBlueBorder)
                                    ) {
                                        Row(
                                            modifier = Modifier.fillMaxWidth().padding(12.dp),
                                            horizontalArrangement = Arrangement.SpaceBetween
                                        ) {
                                            Column(modifier = Modifier.weight(1f)) {
                                                Text("Earner: ${com.earnerUserId} <- ${com.sourceUserName}", style = MaterialTheme.typography.titleSmall)
                                                Text("Source: ${com.sourceTxId} (${com.ratePercent}%)", style = MaterialTheme.typography.bodySmall)
                                            }
                                            Text(
                                                text = "+ ${CommissionCalculator.formatInr(com.commissionEarned)}",
                                                style = MaterialTheme.typography.titleSmall.copy(fontFamily = JetBrainsMonoFamily),
                                                color = EmeraldSuccess,
                                                fontWeight = FontWeight.Bold
                                            )
                                        }
                                    }
                                }
                            }
                        }

                        4 -> {
                            item {
                                AdminSettingsEditorCard(
                                    settings = adminState.settings,
                                    isBusy = isBusy,
                                    onSaveSettings = onSaveSettings
                                )
                            }
                        }

                        5 -> {
                            if (adminState.supportTickets.isEmpty()) {
                                item {
                                    EmptyLedgerState(
                                        title = "No support tickets",
                                        subtitle = "Customer support requests will appear here."
                                    )
                                }
                            } else {
                                items(adminState.supportTickets, key = { it.ticketId }) { ticket ->
                                    AdminSupportTicketCard(
                                        ticket = ticket,
                                        isBusy = isBusy,
                                        onReply = onReplyTicket
                                    )
                                }
                            }
                        }

                        else -> {
                            if (adminState.auditLogs.isEmpty()) {
                                item {
                                    EmptyLedgerState(
                                        title = "No audit logs yet",
                                        subtitle = "All critical actions are logged here."
                                    )
                                }
                            } else {
                                items(adminState.auditLogs, key = { it.logId }) { log ->
                                    Card(
                                        shape = RoundedCornerShape(14.dp),
                                        colors = CardDefaults.cardColors(containerColor = PureWhite),
                                        border = BorderStroke(1.dp, SoftBlueBorder)
                                    ) {
                                        Column(modifier = Modifier.padding(12.dp)) {
                                            Row(
                                                modifier = Modifier.fillMaxWidth(),
                                                horizontalArrangement = Arrangement.SpaceBetween
                                            ) {
                                                Text(log.action, style = MaterialTheme.typography.labelLarge, color = TrustBlue, fontWeight = FontWeight.Bold)
                                                Text(formatTimestamp(log.createdAt), style = MaterialTheme.typography.labelSmall)
                                            }
                                            Text("Actor: ${log.actorUserId} (${log.actorRole}) • Target: ${log.targetId}", style = MaterialTheme.typography.bodySmall)
                                            Text(log.details, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                                        }
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}
