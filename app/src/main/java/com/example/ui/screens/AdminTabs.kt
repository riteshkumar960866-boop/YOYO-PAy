package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AccountBalance
import androidx.compose.material.icons.filled.Block
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Download
import androidx.compose.material.icons.filled.Save
import androidx.compose.material.icons.filled.Verified
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.SegmentedButton
import androidx.compose.material3.SegmentedButtonDefaults
import androidx.compose.material3.SingleChoiceSegmentedButtonRow
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import com.example.data.local.AppSettingsEntity
import com.example.data.local.BankAccountEntity
import com.example.data.local.SupportTicketEntity
import com.example.data.local.TransactionEntity
import com.example.data.local.UserEntity
import com.example.domain.CommissionCalculator
import com.example.ui.AdminDashboardState
import com.example.ui.components.StatusPill
import com.example.ui.components.formatTimestamp
import com.example.ui.theme.CrimsonError
import com.example.ui.theme.EmeraldSuccess
import com.example.ui.theme.IceBlueSurface
import com.example.ui.theme.JetBrainsMonoFamily
import com.example.ui.theme.PureWhite
import com.example.ui.theme.SoftBlueBorder
import com.example.ui.theme.TrustBlue

@Composable
fun AdminTransactionCard(
    tx: TransactionEntity,
    isBusy: Boolean,
    onUpdateStatus: (txId: String, status: String, note: String?) -> Unit
) {
    var note by remember(tx.txId) { mutableStateOf(tx.adminNote ?: "") }
    Card(
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = PureWhite),
        border = BorderStroke(1.dp, SoftBlueBorder)
    ) {
        Column(
            modifier = Modifier.padding(14.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = "${tx.type} • ${tx.userName}",
                        style = MaterialTheme.typography.titleSmall,
                        fontWeight = FontWeight.Bold
                    )
                    Text(
                        text = "${tx.txId} • ${formatTimestamp(tx.createdAt)}",
                        style = MaterialTheme.typography.labelSmall.copy(fontFamily = JetBrainsMonoFamily),
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
                StatusPill(status = tx.status)
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Text(
                    text = "Amount: ${CommissionCalculator.formatInr(tx.amount)}",
                    style = MaterialTheme.typography.titleSmall.copy(fontFamily = JetBrainsMonoFamily),
                    fontWeight = FontWeight.Bold,
                    color = TrustBlue
                )
                Text(
                    text = tx.destinationDetails,
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }

            if (tx.type == "BUY") {
                Text(
                    text = "Comm: ${tx.commissionPercent}% (${CommissionCalculator.formatInr(tx.commissionAmount)}) + ${CommissionCalculator.formatInr(tx.fixedBonus)} • Credit: ${CommissionCalculator.formatInr(tx.netAmount)}",
                    style = MaterialTheme.typography.labelSmall,
                    color = EmeraldSuccess
                )
            }

            if (tx.status == "PENDING" || tx.status == "APPROVED") {
                OutlinedTextField(
                    value = note,
                    onValueChange = { note = it },
                    label = { Text("Admin Note (optional)") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    if (tx.status == "PENDING") {
                        Button(
                            onClick = { onUpdateStatus(tx.txId, "APPROVED", note) },
                            enabled = !isBusy,
                            colors = ButtonDefaults.buttonColors(containerColor = TrustBlue),
                            modifier = Modifier.weight(1f)
                        ) {
                            Icon(Icons.Default.Check, contentDescription = null, modifier = Modifier.size(16.dp))
                            Spacer(Modifier.width(4.dp))
                            Text("Approve")
                        }
                    }
                    Button(
                        onClick = { onUpdateStatus(tx.txId, "COMPLETED", note) },
                        enabled = !isBusy,
                        colors = ButtonDefaults.buttonColors(containerColor = EmeraldSuccess),
                        modifier = Modifier.weight(1f)
                    ) {
                        Icon(Icons.Default.Verified, contentDescription = null, modifier = Modifier.size(16.dp))
                        Spacer(Modifier.width(4.dp))
                        Text("Complete")
                    }
                    OutlinedButton(
                        onClick = { onUpdateStatus(tx.txId, "REJECTED", note) },
                        enabled = !isBusy,
                        border = BorderStroke(1.dp, CrimsonError),
                        modifier = Modifier.weight(1f)
                    ) {
                        Icon(Icons.Default.Close, contentDescription = null, tint = CrimsonError, modifier = Modifier.size(16.dp))
                        Spacer(Modifier.width(4.dp))
                        Text("Reject", color = CrimsonError)
                    }
                }
            }
        }
    }
}

@Composable
fun AdminUserCard(
    user: UserEntity,
    isBusy: Boolean,
    onToggleSuspend: (uid: String, suspend: Boolean) -> Unit
) {
    Card(
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = PureWhite),
        border = BorderStroke(1.dp, SoftBlueBorder)
    ) {
        Column(
            modifier = Modifier.padding(14.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(user.fullName, style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold)
                    Text(user.email, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    Text(
                        text = "ID: ${user.uid} • Ref: ${user.referralCode}",
                        style = MaterialTheme.typography.labelSmall.copy(fontFamily = JetBrainsMonoFamily),
                        color = TrustBlue
                    )
                }
                StatusPill(status = if (user.suspended) "SUSPENDED" else user.role)
            }
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Text(
                    text = "Bal: ${CommissionCalculator.formatInr(user.walletBalance)}",
                    style = MaterialTheme.typography.bodySmall.copy(fontFamily = JetBrainsMonoFamily),
                    fontWeight = FontWeight.SemiBold
                )
                Text(
                    text = "Buy: ${CommissionCalculator.formatInr(user.totalBuyVolume)} • Sell: ${CommissionCalculator.formatInr(user.totalSellVolume)}",
                    style = MaterialTheme.typography.bodySmall
                )
            }
            if (user.role != "ADMIN") {
                OutlinedButton(
                    onClick = { onToggleSuspend(user.uid, !user.suspended) },
                    enabled = !isBusy,
                    border = BorderStroke(1.dp, if (user.suspended) EmeraldSuccess else CrimsonError),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Icon(
                        imageVector = if (user.suspended) Icons.Default.Check else Icons.Default.Block,
                        contentDescription = null,
                        tint = if (user.suspended) EmeraldSuccess else CrimsonError,
                        modifier = Modifier.size(16.dp)
                    )
                    Spacer(Modifier.width(6.dp))
                    Text(
                        text = if (user.suspended) "Restore Account" else "Suspend Suspicious Account",
                        color = if (user.suspended) EmeraldSuccess else CrimsonError
                    )
                }
            }
        }
    }
}

@Composable
fun AdminBankCard(
    bank: BankAccountEntity,
    isBusy: Boolean,
    onVerify: (accountId: String, approved: Boolean, note: String?) -> Unit
) {
    var note by remember(bank.accountId) { mutableStateOf(bank.adminNote ?: "") }
    Card(
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = PureWhite),
        border = BorderStroke(1.dp, SoftBlueBorder)
    ) {
        Column(
            modifier = Modifier.padding(14.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(Icons.Default.AccountBalance, contentDescription = null, tint = TrustBlue)
                    Spacer(Modifier.width(8.dp))
                    Column {
                        Text(bank.bankName, style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold)
                        Text("${bank.accountHolderName} • User: ${bank.userId}", style = MaterialTheme.typography.bodySmall)
                    }
                }
                StatusPill(status = bank.verificationStatus)
            }
            Text(
                text = "Account: ${CommissionCalculator.maskAccountNumber(bank.accountNumber)} • IFSC: ${bank.ifscCode}" +
                    (bank.upiId?.let { " • UPI: $it" } ?: ""),
                style = MaterialTheme.typography.bodySmall.copy(fontFamily = JetBrainsMonoFamily),
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
            if (bank.verificationStatus == "PENDING") {
                OutlinedTextField(
                    value = note,
                    onValueChange = { note = it },
                    label = { Text("Verification Note") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Button(
                        onClick = { onVerify(bank.accountId, true, note) },
                        enabled = !isBusy,
                        colors = ButtonDefaults.buttonColors(containerColor = EmeraldSuccess),
                        modifier = Modifier.weight(1f)
                    ) {
                        Text("Verify Bank")
                    }
                    OutlinedButton(
                        onClick = { onVerify(bank.accountId, false, note) },
                        enabled = !isBusy,
                        border = BorderStroke(1.dp, CrimsonError),
                        modifier = Modifier.weight(1f)
                    ) {
                        Text("Reject", color = CrimsonError)
                    }
                }
            }
        }
    }
}

@Composable
fun AdminSettingsEditorCard(
    settings: AppSettingsEntity,
    isBusy: Boolean,
    onSaveSettings: (minBuy: Double, maxBuy: Double, buyPct: Double, buyFixed: Double, teamPct: Double) -> Unit
) {
    var minBuy by remember(settings) { mutableStateOf(settings.minBuyAmount.toString()) }
    var maxBuy by remember(settings) { mutableStateOf(settings.maxBuyAmount.toString()) }
    var buyPct by remember(settings) { mutableStateOf(settings.buyCommissionPercent.toString()) }
    var buyFixed by remember(settings) { mutableStateOf(settings.buyFixedBonus.toString()) }
    var teamPct by remember(settings) { mutableStateOf(settings.teamCommissionPercent.toString()) }

    Card(
        shape = RoundedCornerShape(18.dp),
        colors = CardDefaults.cardColors(containerColor = PureWhite),
        border = BorderStroke(1.dp, SoftBlueBorder)
    ) {
        Column(
            modifier = Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Text("Buy & Team Commission Rules", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                OutlinedTextField(
                    value = minBuy,
                    onValueChange = { minBuy = it },
                    label = { Text("Min Buy (₹)") },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                    singleLine = true,
                    modifier = Modifier.weight(1f)
                )
                OutlinedTextField(
                    value = maxBuy,
                    onValueChange = { maxBuy = it },
                    label = { Text("Max Buy (₹)") },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                    singleLine = true,
                    modifier = Modifier.weight(1f)
                )
            }
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                OutlinedTextField(
                    value = buyPct,
                    onValueChange = { buyPct = it },
                    label = { Text("Buy Comm (%)") },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                    singleLine = true,
                    modifier = Modifier.weight(1f)
                )
                OutlinedTextField(
                    value = buyFixed,
                    onValueChange = { buyFixed = it },
                    label = { Text("Fixed Bonus (₹)") },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                    singleLine = true,
                    modifier = Modifier.weight(1f)
                )
            }
            OutlinedTextField(
                value = teamPct,
                onValueChange = { teamPct = it },
                label = { Text("Team Commission (%)") },
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                singleLine = true,
                modifier = Modifier.fillMaxWidth()
            )
            Button(
                onClick = {
                    val mn = minBuy.toDoubleOrNull() ?: 100.0
                    val mx = maxBuy.toDoubleOrNull() ?: 50000.0
                    val bp = buyPct.toDoubleOrNull() ?: 4.0
                    val bf = buyFixed.toDoubleOrNull() ?: 6.0
                    val tp = teamPct.toDoubleOrNull() ?: 0.5
                    onSaveSettings(mn, mx, bp, bf, tp)
                },
                enabled = !isBusy,
                colors = ButtonDefaults.buttonColors(containerColor = TrustBlue),
                shape = RoundedCornerShape(12.dp),
                modifier = Modifier.fillMaxWidth().height(48.dp).testTag("admin_save_settings")
            ) {
                Icon(Icons.Default.Save, contentDescription = null, modifier = Modifier.size(18.dp))
                Spacer(Modifier.width(8.dp))
                Text("Save Commission & Limit Rules")
            }
        }
    }
}

@Composable
fun AdminSupportTicketCard(
    ticket: SupportTicketEntity,
    isBusy: Boolean,
    onReply: (ticketId: String, status: String, reply: String) -> Unit
) {
    var reply by remember(ticket.ticketId) { mutableStateOf(ticket.adminReply ?: "") }
    Card(
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = PureWhite),
        border = BorderStroke(1.dp, SoftBlueBorder)
    ) {
        Column(
            modifier = Modifier.padding(14.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(ticket.subject, style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold)
                    Text("${ticket.userName} • ${ticket.ticketId}", style = MaterialTheme.typography.labelSmall)
                }
                StatusPill(status = ticket.status)
            }
            Text(ticket.message, style = MaterialTheme.typography.bodySmall)
            OutlinedTextField(
                value = reply,
                onValueChange = { reply = it },
                label = { Text("Admin Response") },
                modifier = Modifier.fillMaxWidth()
            )
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                OutlinedButton(
                    onClick = { onReply(ticket.ticketId, "IN_PROGRESS", reply) },
                    enabled = !isBusy && reply.isNotBlank(),
                    modifier = Modifier.weight(1f)
                ) {
                    Text("Mark In Progress")
                }
                Button(
                    onClick = { onReply(ticket.ticketId, "RESOLVED", reply) },
                    enabled = !isBusy && reply.isNotBlank(),
                    colors = ButtonDefaults.buttonColors(containerColor = EmeraldSuccess),
                    modifier = Modifier.weight(1f)
                ) {
                    Text("Resolve")
                }
            }
        }
    }
}

@Composable
fun AdminReportsCard(
    adminState: AdminDashboardState,
    onExportCsv: () -> Unit
) {
    var periodIndex by remember { mutableIntStateOf(0) } // 0 = Daily, 1 = Weekly, 2 = Monthly
    val now = System.currentTimeMillis()
    val windowMs = when (periodIndex) {
        0 -> 24L * 60 * 60 * 1000
        1 -> 7L * 24 * 60 * 60 * 1000
        else -> 30L * 24 * 60 * 60 * 1000
    }
    val filteredTx = adminState.transactions.filter { it.createdAt >= now - windowMs }
    val buyVolume = filteredTx.filter { it.type == "BUY" && (it.status == "APPROVED" || it.status == "COMPLETED") }.sumOf { it.amount }
    val sellVolume = filteredTx.filter { it.type == "SELL" && it.status == "COMPLETED" }.sumOf { it.amount }
    val buyCommPaid = filteredTx.filter { it.type == "BUY" && (it.status == "APPROVED" || it.status == "COMPLETED") }.sumOf { it.commissionAmount + it.fixedBonus }
    val teamCommPaid = adminState.teamCommissions.filter { it.createdAt >= now - windowMs }.sumOf { it.commissionEarned }

    Card(
        shape = RoundedCornerShape(18.dp),
        colors = CardDefaults.cardColors(containerColor = PureWhite),
        border = BorderStroke(1.dp, SoftBlueBorder)
    ) {
        Column(
            modifier = Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Text("Financial & Commission Reports", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)

            SingleChoiceSegmentedButtonRow(modifier = Modifier.fillMaxWidth()) {
                listOf("Daily", "Weekly", "Monthly").forEachIndexed { idx, label ->
                    SegmentedButton(
                        selected = periodIndex == idx,
                        onClick = { periodIndex = idx },
                        shape = SegmentedButtonDefaults.itemShape(index = idx, count = 3)
                    ) {
                        Text(label)
                    }
                }
            }

            // Simple responsive bar visualization comparing Buy vs Sell vs Commissions
            val maxVal = maxOf(buyVolume, sellVolume, buyCommPaid + teamCommPaid, 1.0).toFloat()
            Surface(
                color = IceBlueSurface,
                shape = RoundedCornerShape(14.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Canvas(modifier = Modifier.fillMaxWidth().height(90.dp)) {
                        val barWidth = size.width / 5f
                        val bars = listOf(
                            Triple(buyVolume.toFloat() / maxVal, TrustBlue, 0),
                            Triple(sellVolume.toFloat() / maxVal, EmeraldSuccess, 1),
                            Triple(((buyCommPaid + teamCommPaid).toFloat()) / maxVal, TrustBlue.copy(alpha = 0.65f), 2)
                        )
                        bars.forEach { (ratio, color, i) ->
                            val x = barWidth * (0.6f + i * 1.5f)
                            val h = (size.height - 12f) * ratio.coerceIn(0.05f, 1f)
                            drawRoundRect(
                                color = color,
                                topLeft = Offset(x, size.height - h),
                                size = Size(barWidth, h),
                                cornerRadius = CornerRadius(12f, 12f)
                            )
                        }
                    }
                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceAround) {
                        Text("Buy", style = MaterialTheme.typography.labelSmall, color = TrustBlue)
                        Text("Sell", style = MaterialTheme.typography.labelSmall, color = EmeraldSuccess)
                        Text("Commissions", style = MaterialTheme.typography.labelSmall, color = TrustBlue)
                    }
                }
            }

            ReportMetricRow("Total Orders in Period", "${filteredTx.size}")
            ReportMetricRow("Settled Buy Volume", CommissionCalculator.formatInr(buyVolume))
            ReportMetricRow("Completed Sell Volume", CommissionCalculator.formatInr(sellVolume))
            ReportMetricRow("Buy Commissions Credited", CommissionCalculator.formatInr(buyCommPaid))
            ReportMetricRow("Team Commissions Credited", CommissionCalculator.formatInr(teamCommPaid))
            HorizontalDivider(color = SoftBlueBorder)

            Button(
                onClick = onExportCsv,
                colors = ButtonDefaults.buttonColors(containerColor = TrustBlue),
                shape = RoundedCornerShape(12.dp),
                modifier = Modifier.fillMaxWidth().height(48.dp).testTag("admin_export_csv")
            ) {
                Icon(Icons.Default.Download, contentDescription = null, modifier = Modifier.size(18.dp))
                Spacer(Modifier.width(8.dp))
                Text("Export Transaction Report (CSV)")
            }
        }
    }
}

@Composable
private fun ReportMetricRow(label: String, value: String) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Text(label, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
        Text(
            text = value,
            style = MaterialTheme.typography.bodySmall.copy(fontFamily = JetBrainsMonoFamily),
            fontWeight = FontWeight.Bold
        )
    }
}
