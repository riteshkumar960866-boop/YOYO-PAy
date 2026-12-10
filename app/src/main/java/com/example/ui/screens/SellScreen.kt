package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AccountBalance
import androidx.compose.material.icons.filled.AccountBalanceWallet
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.QrCode2
import androidx.compose.material.icons.filled.Send
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.SegmentedButton
import androidx.compose.material3.SegmentedButtonDefaults
import androidx.compose.material3.SingleChoiceSegmentedButtonRow
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import com.example.domain.CommissionCalculator
import com.example.ui.UserDashboardState
import com.example.ui.components.EmptyLedgerState
import com.example.ui.components.SectionHeader
import com.example.ui.components.StatusPill
import com.example.ui.components.TransactionRowCard
import com.example.ui.components.TransparencyBanner
import com.example.ui.theme.EmeraldSuccess
import com.example.ui.theme.EmeraldSuccessLight
import com.example.ui.theme.IceBlueSurface
import com.example.ui.theme.JetBrainsMonoFamily
import com.example.ui.theme.PureWhite
import com.example.ui.theme.SkyBlueLight
import com.example.ui.theme.SoftBlueBorder
import com.example.ui.theme.TrustBlue
import java.util.UUID

@Composable
fun SellScreen(
    state: UserDashboardState,
    isBusy: Boolean,
    onOpenBankAccounts: () -> Unit,
    onSubmitSellRequest: (amount: Double, upiId: String?, bankAccountId: String?, idempotencyKey: String) -> Unit
) {
    val verifiedBanks = state.bankAccounts.filter { it.verificationStatus == "VERIFIED" }
    var methodIndex by remember { mutableIntStateOf(0) } // 0 = UPI ID, 1 = Verified Bank
    var amountText by remember { mutableStateOf("") }
    var upiText by remember { mutableStateOf(verifiedBanks.firstOrNull()?.upiId ?: "") }
    var selectedBankId by remember(verifiedBanks) {
        mutableStateOf(verifiedBanks.firstOrNull()?.accountId)
    }
    var showConfirmDialog by remember { mutableStateOf(false) }
    var pendingIdempotencyKey by remember { mutableStateOf(UUID.randomUUID().toString()) }

    val parsedAmount = amountText.toDoubleOrNull() ?: 0.0
    val isAmountValid = parsedAmount >= 100.0 && parsedAmount <= state.user.walletBalance
    val isDestinationValid = if (methodIndex == 0) {
        CommissionCalculator.isValidUpi(upiText)
    } else {
        !selectedBankId.isNullOrBlank() && verifiedBanks.any { it.accountId == selectedBankId }
    }

    Box(
        modifier = Modifier.fillMaxSize(),
        contentAlignment = Alignment.TopCenter
    ) {
        LazyColumn(
            modifier = Modifier
                .widthIn(max = 640.dp)
                .fillMaxSize(),
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            item {
                Text(
                    text = "Sell / UPI Withdrawal",
                    style = MaterialTheme.typography.headlineMedium,
                    fontWeight = FontWeight.Bold
                )
            }

            // Available Balance Card
            item {
                Surface(
                    color = SkyBlueLight,
                    shape = RoundedCornerShape(18.dp),
                    border = BorderStroke(1.dp, SoftBlueBorder),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Row(
                        modifier = Modifier.padding(16.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(
                                Icons.Default.AccountBalanceWallet,
                                contentDescription = "Available Balance",
                                tint = TrustBlue,
                                modifier = Modifier.size(28.dp)
                            )
                            Spacer(Modifier.width(12.dp))
                            Column {
                                Text(
                                    text = "Available Balance",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                                Text(
                                    text = CommissionCalculator.formatInr(state.user.walletBalance),
                                    style = MaterialTheme.typography.headlineSmall.copy(fontFamily = JetBrainsMonoFamily),
                                    fontWeight = FontWeight.Bold,
                                    color = TrustBlue
                                )
                            }
                        }
                        if (state.user.walletBalance >= 100.0) {
                            TextButton(onClick = { amountText = state.user.walletBalance.toString() }) {
                                Text("Use Max", fontWeight = FontWeight.Bold, color = TrustBlue)
                            }
                        }
                    }
                }
            }

            // Sell Form Card
            item {
                Card(
                    shape = RoundedCornerShape(20.dp),
                    colors = CardDefaults.cardColors(containerColor = PureWhite),
                    border = BorderStroke(1.dp, SoftBlueBorder)
                ) {
                    Column(
                        modifier = Modifier.padding(16.dp),
                        verticalArrangement = Arrangement.spacedBy(14.dp)
                    ) {
                        Text(
                            text = "Payout Method",
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold
                        )

                        SingleChoiceSegmentedButtonRow(modifier = Modifier.fillMaxWidth()) {
                            SegmentedButton(
                                selected = methodIndex == 0,
                                onClick = { methodIndex = 0 },
                                shape = SegmentedButtonDefaults.itemShape(index = 0, count = 2),
                                icon = { Icon(Icons.Default.QrCode2, contentDescription = null) }
                            ) {
                                Text("UPI ID")
                            }
                            SegmentedButton(
                                selected = methodIndex == 1,
                                onClick = { methodIndex = 1 },
                                shape = SegmentedButtonDefaults.itemShape(index = 1, count = 2),
                                icon = { Icon(Icons.Default.AccountBalance, contentDescription = null) }
                            ) {
                                Text("Verified Bank")
                            }
                        }

                        OutlinedTextField(
                            value = amountText,
                            onValueChange = { input ->
                                if (input.all { it.isDigit() || it == '.' }) {
                                    amountText = input
                                }
                            },
                            label = { Text("Sell Amount (Min ₹100)") },
                            prefix = { Text("₹ ") },
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                            singleLine = true,
                            isError = amountText.isNotBlank() && !isAmountValid,
                            supportingText = {
                                if (amountText.isNotBlank() && !isAmountValid) {
                                    Text(
                                        if (parsedAmount < 100.0) "Minimum Sell request is ₹100"
                                        else "Exceeds available balance (${CommissionCalculator.formatInr(state.user.walletBalance)})"
                                    )
                                }
                            },
                            modifier = Modifier
                                .fillMaxWidth()
                                .testTag("sell_amount_input")
                        )

                        if (methodIndex == 0) {
                            OutlinedTextField(
                                value = upiText,
                                onValueChange = { upiText = it },
                                label = { Text("UPI ID (e.g. yourname@okicici)") },
                                singleLine = true,
                                isError = upiText.isNotBlank() && !CommissionCalculator.isValidUpi(upiText),
                                supportingText = {
                                    if (upiText.isNotBlank() && !CommissionCalculator.isValidUpi(upiText)) {
                                        Text("Enter a valid UPI ID such as name@bank")
                                    }
                                },
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .testTag("sell_upi_input")
                            )
                        } else {
                            if (verifiedBanks.isEmpty()) {
                                Surface(
                                    color = IceBlueSurface,
                                    shape = RoundedCornerShape(14.dp),
                                    border = BorderStroke(1.dp, SoftBlueBorder),
                                    modifier = Modifier.fillMaxWidth()
                                ) {
                                    Column(
                                        modifier = Modifier.padding(14.dp),
                                        verticalArrangement = Arrangement.spacedBy(8.dp)
                                    ) {
                                        Text(
                                            text = "No verified bank account available",
                                            style = MaterialTheme.typography.titleSmall,
                                            fontWeight = FontWeight.SemiBold
                                        )
                                        Text(
                                            text = "Add a bank account and wait for administrator verification before withdrawing via Bank Transfer.",
                                            style = MaterialTheme.typography.bodySmall,
                                            color = MaterialTheme.colorScheme.onSurfaceVariant
                                        )
                                        OutlinedButton(onClick = onOpenBankAccounts) {
                                            Text("Manage Bank Accounts", color = TrustBlue)
                                        }
                                    }
                                }
                            } else {
                                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                                    verifiedBanks.forEach { bank ->
                                        val selected = bank.accountId == selectedBankId
                                        Card(
                                            onClick = { selectedBankId = bank.accountId },
                                            shape = RoundedCornerShape(14.dp),
                                            colors = CardDefaults.cardColors(
                                                containerColor = if (selected) EmeraldSuccessLight else PureWhite
                                            ),
                                            border = BorderStroke(
                                                width = if (selected) 2.dp else 1.dp,
                                                color = if (selected) EmeraldSuccess else SoftBlueBorder
                                            )
                                        ) {
                                            Row(
                                                modifier = Modifier
                                                    .fillMaxWidth()
                                                    .padding(12.dp),
                                                horizontalArrangement = Arrangement.SpaceBetween,
                                                verticalAlignment = Alignment.CenterVertically
                                            ) {
                                                Column {
                                                    Text(
                                                        text = bank.bankName,
                                                        style = MaterialTheme.typography.titleSmall,
                                                        fontWeight = FontWeight.Bold
                                                    )
                                                    Text(
                                                        text = "${CommissionCalculator.maskAccountNumber(bank.accountNumber)} • ${bank.ifscCode}",
                                                        style = MaterialTheme.typography.bodySmall.copy(fontFamily = JetBrainsMonoFamily),
                                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                                    )
                                                }
                                                if (selected) {
                                                    Icon(
                                                        Icons.Default.CheckCircle,
                                                        contentDescription = "Selected bank",
                                                        tint = EmeraldSuccess
                                                    )
                                                } else {
                                                    StatusPill(status = bank.verificationStatus)
                                                }
                                            }
                                        }
                                    }
                                }
                            }
                        }

                        Button(
                            onClick = {
                                pendingIdempotencyKey = UUID.randomUUID().toString()
                                showConfirmDialog = true
                            },
                            enabled = !isBusy && isAmountValid && isDestinationValid,
                            colors = ButtonDefaults.buttonColors(containerColor = TrustBlue),
                            shape = RoundedCornerShape(14.dp),
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(52.dp)
                                .testTag("sell_submit_button")
                        ) {
                            Icon(Icons.Default.Send, contentDescription = null, modifier = Modifier.size(18.dp))
                            Spacer(Modifier.width(8.dp))
                            Text("Submit Sell Request", style = MaterialTheme.typography.labelLarge)
                        }
                    }
                }
            }

            item { TransparencyBanner() }

            item {
                SectionHeader(title = "Sell Transaction History (${state.sellHistory.size})")
            }

            if (state.sellHistory.isEmpty()) {
                item {
                    EmptyLedgerState(
                        title = "No Sell requests yet",
                        subtitle = "Submitted Sell / UPI requests and status updates (Pending, Approved, Rejected, Completed) appear here."
                    )
                }
            } else {
                items(state.sellHistory, key = { it.txId }) { tx ->
                    TransactionRowCard(tx = tx)
                }
            }
        }
    }

    if (showConfirmDialog) {
        val destLabel = if (methodIndex == 0) "UPI: $upiText"
        else verifiedBanks.firstOrNull { it.accountId == selectedBankId }?.let {
            "${it.bankName} (${CommissionCalculator.maskAccountNumber(it.accountNumber)})"
        } ?: "Verified Bank"

        AlertDialog(
            onDismissRequest = { showConfirmDialog = false },
            containerColor = PureWhite,
            title = { Text("Confirm Sell Request") },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text(
                        text = "Amount: ${CommissionCalculator.formatInr(parsedAmount)}",
                        style = MaterialTheme.typography.titleMedium.copy(fontFamily = JetBrainsMonoFamily),
                        fontWeight = FontWeight.Bold
                    )
                    Text("Destination: $destLabel", style = MaterialTheme.typography.bodyMedium)
                    Text(
                        text = "Funds will be reserved immediately and processed through an authorized payment provider upon administrator approval. If rejected, the reserved amount returns to your balance.",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            },
            confirmButton = {
                Button(
                    onClick = {
                        showConfirmDialog = false
                        onSubmitSellRequest(
                            parsedAmount,
                            if (methodIndex == 0) upiText else null,
                            if (methodIndex == 1) selectedBankId else null,
                            pendingIdempotencyKey
                        )
                        amountText = ""
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = TrustBlue),
                    modifier = Modifier.testTag("sell_confirm_submit")
                ) {
                    Text("Confirm Sell")
                }
            },
            dismissButton = {
                TextButton(onClick = { showConfirmDialog = false }) {
                    Text("Cancel")
                }
            }
        )
    }
}
