package com.example.ui.screens

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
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
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.ReceiptLong
import androidx.compose.material.icons.filled.ShoppingBag
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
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
import com.example.ui.theme.EmeraldSuccessText
import com.example.ui.theme.IceBlueSurface
import com.example.ui.theme.JetBrainsMonoFamily
import com.example.ui.theme.PureWhite
import com.example.ui.theme.SkyBlueLight
import com.example.ui.theme.SoftBlueBorder
import com.example.ui.theme.TrustBlue
import java.util.UUID

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun BuyScreen(
    state: UserDashboardState,
    isBusy: Boolean,
    onSubmitBuyOrder: (amount: Double, deskTitle: String, idempotencyKey: String) -> Unit
) {
    val settings = state.settings
    var selectedDeskId by remember(state.buyOrderPool) {
        mutableStateOf(state.buyOrderPool.firstOrNull()?.poolOrderId ?: "")
    }
    var amountText by remember { mutableStateOf("500") }
    var showConfirmDialog by remember { mutableStateOf(false) }
    var pendingIdempotencyKey by remember { mutableStateOf(UUID.randomUUID().toString()) }

    val selectedDesk = state.buyOrderPool.firstOrNull { it.poolOrderId == selectedDeskId }
        ?: state.buyOrderPool.firstOrNull()

    val parsedAmount = amountText.toDoubleOrNull() ?: 0.0
    val isAmountValid = parsedAmount >= settings.minBuyAmount && parsedAmount <= settings.maxBuyAmount
    val previewBreakdown = if (parsedAmount > 0.0) {
        CommissionCalculator.calculateBuyBreakdown(
            orderAmount = parsedAmount,
            commissionPercent = settings.buyCommissionPercent,
            fixedBonus = settings.buyFixedBonus
        )
    } else null

    val presetAmounts = listOf(100, 500, 1000, 5000, 10000).filter {
        it >= settings.minBuyAmount && it <= settings.maxBuyAmount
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
                    text = "Buy Orders",
                    style = MaterialTheme.typography.headlineMedium,
                    fontWeight = FontWeight.Bold
                )
                Text(
                    text = "Transparent rate: ${settings.buyCommissionPercent}% commission + ${CommissionCalculator.formatInr(settings.buyFixedBonus)} fixed bonus per approved order.",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }

            // Available Buy Order Desks
            item {
                SectionHeader(title = "Available Buy Order Desks")
            }

            item {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    state.buyOrderPool.forEach { desk ->
                        val isSelected = desk.poolOrderId == selectedDesk?.poolOrderId
                        Card(
                            onClick = { selectedDeskId = desk.poolOrderId },
                            shape = RoundedCornerShape(16.dp),
                            colors = CardDefaults.cardColors(
                                containerColor = if (isSelected) SkyBlueLight else PureWhite
                            ),
                            border = BorderStroke(
                                width = if (isSelected) 2.dp else 1.dp,
                                color = if (isSelected) TrustBlue else SoftBlueBorder
                            ),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(14.dp),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(
                                        text = desk.title,
                                        style = MaterialTheme.typography.titleSmall,
                                        fontWeight = FontWeight.Bold
                                    )
                                    Text(
                                        text = "${desk.providerName} • ${CommissionCalculator.formatInr(desk.minAmount)} – ${CommissionCalculator.formatInr(desk.maxAmount)}",
                                        style = MaterialTheme.typography.bodySmall,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                }
                                if (isSelected) {
                                    Icon(
                                        imageVector = Icons.Default.CheckCircle,
                                        contentDescription = "Selected desk",
                                        tint = EmeraldSuccess
                                    )
                                } else {
                                    StatusPill(status = "ACTIVE")
                                }
                            }
                        }
                    }
                }
            }

            // Amount Selection & Transparent Commission Calculator
            item {
                Card(
                    shape = RoundedCornerShape(20.dp),
                    colors = CardDefaults.cardColors(containerColor = PureWhite),
                    border = BorderStroke(1.dp, SoftBlueBorder)
                ) {
                    Column(
                        modifier = Modifier.padding(16.dp),
                        verticalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        Text(
                            text = "Select Buy Amount",
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold
                        )
                        Text(
                            text = "Allowed range: ${CommissionCalculator.formatInr(settings.minBuyAmount)} – ${CommissionCalculator.formatInr(settings.maxBuyAmount)}",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )

                        FlowRow(
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                            verticalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            presetAmounts.forEach { preset ->
                                val selected = parsedAmount == preset.toDouble()
                                FilterChip(
                                    selected = selected,
                                    onClick = { amountText = preset.toString() },
                                    label = {
                                        Text(
                                            text = "₹$preset",
                                            fontFamily = JetBrainsMonoFamily,
                                            fontWeight = FontWeight.SemiBold
                                        )
                                    },
                                    colors = FilterChipDefaults.filterChipColors(
                                        selectedContainerColor = TrustBlue,
                                        selectedLabelColor = PureWhite
                                    )
                                )
                            }
                        }

                        OutlinedTextField(
                            value = amountText,
                            onValueChange = { input ->
                                if (input.all { it.isDigit() || it == '.' }) {
                                    amountText = input
                                }
                            },
                            label = { Text("Custom Buy Amount (₹)") },
                            prefix = { Text("₹ ") },
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                            singleLine = true,
                            isError = amountText.isNotBlank() && !isAmountValid,
                            supportingText = {
                                if (amountText.isNotBlank() && !isAmountValid) {
                                    Text("Amount must be between ${CommissionCalculator.formatInr(settings.minBuyAmount)} and ${CommissionCalculator.formatInr(settings.maxBuyAmount)}")
                                }
                            },
                            modifier = Modifier
                                .fillMaxWidth()
                                .testTag("buy_amount_input")
                        )

                        AnimatedVisibility(visible = previewBreakdown != null && isAmountValid) {
                            previewBreakdown?.let { b ->
                                Surface(
                                    color = IceBlueSurface,
                                    shape = RoundedCornerShape(14.dp),
                                    border = BorderStroke(1.dp, SoftBlueBorder),
                                    modifier = Modifier.fillMaxWidth()
                                ) {
                                    Column(
                                        modifier = Modifier.padding(14.dp),
                                        verticalArrangement = Arrangement.spacedBy(6.dp)
                                    ) {
                                        Text(
                                            text = "Commission Breakdown Preview",
                                            style = MaterialTheme.typography.titleSmall,
                                            fontWeight = FontWeight.Bold,
                                            color = TrustBlue
                                        )
                                        BreakdownRow("Order Amount", CommissionCalculator.formatInr(b.orderAmount))
                                        BreakdownRow(
                                            "Commission (${b.commissionPercent}%)",
                                            "+ ${CommissionCalculator.formatInr(b.percentageCommission)}"
                                        )
                                        BreakdownRow(
                                            "Fixed Bonus",
                                            "+ ${CommissionCalculator.formatInr(b.fixedBonus)}"
                                        )
                                        HorizontalDivider(color = SoftBlueBorder)
                                        Row(
                                            modifier = Modifier.fillMaxWidth(),
                                            horizontalArrangement = Arrangement.SpaceBetween
                                        ) {
                                            Text(
                                                text = "Total Settlement on Approval",
                                                style = MaterialTheme.typography.labelLarge,
                                                color = EmeraldSuccessText,
                                                fontWeight = FontWeight.Bold
                                            )
                                            Text(
                                                text = CommissionCalculator.formatInr(b.totalSettlementCredit),
                                                style = MaterialTheme.typography.titleMedium.copy(fontFamily = JetBrainsMonoFamily),
                                                color = EmeraldSuccess,
                                                fontWeight = FontWeight.Bold
                                            )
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
                            enabled = !isBusy && isAmountValid && selectedDesk != null,
                            colors = ButtonDefaults.buttonColors(containerColor = TrustBlue),
                            shape = RoundedCornerShape(14.dp),
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(52.dp)
                                .testTag("buy_review_button")
                        ) {
                            Icon(Icons.Default.ShoppingBag, contentDescription = null, modifier = Modifier.size(18.dp))
                            Spacer(Modifier.width(8.dp))
                            Text("Review & Confirm Buy Order", style = MaterialTheme.typography.labelLarge)
                        }
                    }
                }
            }

            item { TransparencyBanner() }

            item {
                SectionHeader(title = "Buy History (${state.buyHistory.size})")
            }

            if (state.buyHistory.isEmpty()) {
                item {
                    EmptyLedgerState(
                        title = "No Buy orders yet",
                        subtitle = "Your submitted Buy orders and automatic transaction IDs will appear here."
                    )
                }
            } else {
                items(state.buyHistory, key = { it.txId }) { tx ->
                    TransactionRowCard(tx = tx)
                }
            }
        }
    }

    if (showConfirmDialog && previewBreakdown != null && selectedDesk != null) {
        AlertDialog(
            onDismissRequest = { showConfirmDialog = false },
            containerColor = PureWhite,
            title = {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(Icons.Default.ReceiptLong, contentDescription = null, tint = TrustBlue)
                    Spacer(Modifier.width(8.dp))
                    Text("Confirm Buy Order")
                }
            },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text(
                        text = "Authorized Provider: ${selectedDesk.title}",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    Surface(
                        color = EmeraldSuccessLight,
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Column(
                            modifier = Modifier.padding(12.dp),
                            verticalArrangement = Arrangement.spacedBy(4.dp)
                        ) {
                            BreakdownRow("Principal Amount", CommissionCalculator.formatInr(previewBreakdown.orderAmount))
                            BreakdownRow("Commission (${previewBreakdown.commissionPercent}%)", CommissionCalculator.formatInr(previewBreakdown.percentageCommission))
                            BreakdownRow("Fixed Bonus", CommissionCalculator.formatInr(previewBreakdown.fixedBonus))
                            HorizontalDivider(color = SoftBlueBorder)
                            BreakdownRow("Total Credit When Approved", CommissionCalculator.formatInr(previewBreakdown.totalSettlementCredit))
                        }
                    }
                    Text(
                        text = "An automatic Transaction ID will be assigned. Real payments are settled through authorized payment providers only.",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            },
            confirmButton = {
                Button(
                    onClick = {
                        showConfirmDialog = false
                        onSubmitBuyOrder(
                            previewBreakdown.orderAmount,
                            selectedDesk.title,
                            pendingIdempotencyKey
                        )
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = TrustBlue),
                    modifier = Modifier.testTag("buy_confirm_submit")
                ) {
                    Text("Confirm Order")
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

@Composable
private fun BreakdownRow(label: String, value: String) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Text(
            text = label,
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
        Text(
            text = value,
            style = MaterialTheme.typography.bodySmall.copy(fontFamily = JetBrainsMonoFamily),
            fontWeight = FontWeight.SemiBold,
            color = MaterialTheme.colorScheme.onSurface
        )
    }
}
