package com.example.ui.screens

import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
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
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AccountBalanceWallet
import androidx.compose.material.icons.filled.ArrowDownward
import androidx.compose.material.icons.filled.ArrowUpward
import androidx.compose.material.icons.filled.Groups
import androidx.compose.material.icons.filled.History
import androidx.compose.material.icons.filled.SupportAgent
import androidx.compose.material.icons.filled.TrendingUp
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.domain.CommissionCalculator
import com.example.ui.UserDashboardState
import com.example.ui.components.EmptyLedgerState
import com.example.ui.components.MetricCard
import com.example.ui.components.SectionHeader
import com.example.ui.components.TransactionRowCard
import com.example.ui.components.TransparencyBanner
import com.example.ui.theme.EmeraldSuccess
import com.example.ui.theme.EmeraldSuccessLight
import com.example.ui.theme.JetBrainsMonoFamily
import com.example.ui.theme.PureWhite
import com.example.ui.theme.SkyBlueLight
import com.example.ui.theme.SoftBlueBorder
import com.example.ui.theme.TrustBlue
import com.example.ui.theme.TrustBlueDark

@Composable
fun HomeScreen(
    state: UserDashboardState,
    onNavigateBuy: () -> Unit,
    onNavigateSell: () -> Unit,
    onNavigateTeam: () -> Unit,
    onNavigateSupport: () -> Unit,
    onOpenBuyHistory: () -> Unit,
    onOpenSellHistory: () -> Unit
) {
    val animatedBalance by animateFloatAsState(
        targetValue = state.user.walletBalance.toFloat(),
        animationSpec = tween(durationMillis = 500),
        label = "balance_anim"
    )

    Box(
        modifier = Modifier.fillMaxSize(),
        contentAlignment = Alignment.TopCenter
    ) {
        LazyColumn(
            modifier = Modifier
                .widthIn(max = 640.dp)
                .fillMaxSize(),
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            item {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column {
                        Text(
                            text = "Welcome back,",
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                        Text(
                            text = state.user.fullName,
                            style = MaterialTheme.typography.headlineSmall,
                            fontWeight = FontWeight.Bold
                        )
                    }
                    Surface(
                        color = EmeraldSuccessLight,
                        shape = RoundedCornerShape(50),
                        modifier = Modifier
                            .clickable { onNavigateSupport() }
                            .testTag("home_support_chip")
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Icon(
                                imageVector = Icons.Default.SupportAgent,
                                contentDescription = "Customer Support",
                                tint = EmeraldSuccess,
                                modifier = Modifier.size(18.dp)
                            )
                            Spacer(Modifier.width(6.dp))
                            Text(
                                text = "Support",
                                style = MaterialTheme.typography.labelMedium,
                                fontWeight = FontWeight.SemiBold,
                                color = EmeraldSuccess
                            )
                        }
                    }
                }
            }

            // Hero Balance Card
            item {
                Card(
                    shape = RoundedCornerShape(24.dp),
                    elevation = CardDefaults.cardElevation(defaultElevation = 4.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .background(
                                Brush.linearGradient(
                                    colors = listOf(TrustBlue, TrustBlueDark)
                                )
                            )
                            .padding(20.dp)
                    ) {
                        Column(verticalArrangement = Arrangement.spacedBy(16.dp)) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    Icon(
                                        imageVector = Icons.Default.AccountBalanceWallet,
                                        contentDescription = "My Total Balance",
                                        tint = PureWhite.copy(alpha = 0.9f),
                                        modifier = Modifier.size(20.dp)
                                    )
                                    Spacer(Modifier.width(8.dp))
                                    Text(
                                        text = "My Total Balance",
                                        style = MaterialTheme.typography.titleSmall,
                                        color = PureWhite.copy(alpha = 0.9f)
                                    )
                                }
                                Surface(
                                    color = EmeraldSuccess,
                                    shape = RoundedCornerShape(50)
                                ) {
                                    Text(
                                        text = "ACTIVE WALLET",
                                        style = MaterialTheme.typography.labelSmall,
                                        color = PureWhite,
                                        fontWeight = FontWeight.Bold,
                                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                                    )
                                }
                            }

                            Text(
                                text = CommissionCalculator.formatInr(animatedBalance.toDouble()),
                                style = MaterialTheme.typography.displaySmall.copy(fontFamily = JetBrainsMonoFamily),
                                fontWeight = FontWeight.Bold,
                                color = PureWhite,
                                modifier = Modifier.testTag("home_total_balance")
                            )

                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(12.dp)
                            ) {
                                Surface(
                                    color = PureWhite.copy(alpha = 0.14f),
                                    shape = RoundedCornerShape(14.dp),
                                    modifier = Modifier.weight(1f)
                                ) {
                                    Column(modifier = Modifier.padding(12.dp)) {
                                        Text(
                                            text = "My Total Earnings",
                                            style = MaterialTheme.typography.labelSmall,
                                            color = PureWhite.copy(alpha = 0.85f)
                                        )
                                        Spacer(Modifier.height(4.dp))
                                        Text(
                                            text = CommissionCalculator.formatInr(state.user.totalEarnings),
                                            style = MaterialTheme.typography.titleMedium.copy(fontFamily = JetBrainsMonoFamily),
                                            fontWeight = FontWeight.Bold,
                                            color = PureWhite
                                        )
                                    }
                                }
                                Surface(
                                    color = PureWhite.copy(alpha = 0.14f),
                                    shape = RoundedCornerShape(14.dp),
                                    modifier = Modifier.weight(1f)
                                ) {
                                    Column(modifier = Modifier.padding(12.dp)) {
                                        Row(verticalAlignment = Alignment.CenterVertically) {
                                            Box(
                                                modifier = Modifier
                                                    .size(7.dp)
                                                    .clip(CircleShape)
                                                    .background(Color(0xFF4ADE80))
                                            )
                                            Spacer(Modifier.width(6.dp))
                                            Text(
                                                text = "Today's Profit",
                                                style = MaterialTheme.typography.labelSmall,
                                                color = PureWhite.copy(alpha = 0.85f)
                                            )
                                        }
                                        Spacer(Modifier.height(4.dp))
                                        Text(
                                            text = CommissionCalculator.formatInr(state.todaysProfit),
                                            style = MaterialTheme.typography.titleMedium.copy(fontFamily = JetBrainsMonoFamily),
                                            fontWeight = FontWeight.Bold,
                                            color = PureWhite
                                        )
                                    }
                                }
                            }

                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(10.dp)
                            ) {
                                Button(
                                    onClick = onNavigateBuy,
                                    colors = ButtonDefaults.buttonColors(
                                        containerColor = PureWhite,
                                        contentColor = TrustBlue
                                    ),
                                    shape = RoundedCornerShape(14.dp),
                                    modifier = Modifier
                                        .weight(1f)
                                        .height(48.dp)
                                        .testTag("home_buy_cta")
                                ) {
                                    Icon(Icons.Default.ArrowDownward, contentDescription = null, modifier = Modifier.size(18.dp))
                                    Spacer(Modifier.width(6.dp))
                                    Text("Buy", fontWeight = FontWeight.Bold)
                                }
                                Button(
                                    onClick = onNavigateSell,
                                    colors = ButtonDefaults.buttonColors(
                                        containerColor = EmeraldSuccess,
                                        contentColor = PureWhite
                                    ),
                                    shape = RoundedCornerShape(14.dp),
                                    modifier = Modifier
                                        .weight(1f)
                                        .height(48.dp)
                                        .testTag("home_sell_cta")
                                ) {
                                    Icon(Icons.Default.ArrowUpward, contentDescription = null, modifier = Modifier.size(18.dp))
                                    Spacer(Modifier.width(6.dp))
                                    Text("Sell / UPI", fontWeight = FontWeight.Bold)
                                }
                            }
                        }
                    }
                }
            }

            // Metrics Grid: Total Buy, Total Sell, My Team, Commission Rate
            item {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        MetricCard(
                            title = "Total Buy",
                            value = CommissionCalculator.formatInr(state.user.totalBuyVolume),
                            subtitle = "${state.buyHistory.size} orders",
                            icon = Icons.Default.ArrowDownward,
                            accentColor = TrustBlue,
                            containerTint = SkyBlueLight,
                            modifier = Modifier.weight(1f),
                            onClick = onOpenBuyHistory
                        )
                        MetricCard(
                            title = "Total Sell",
                            value = CommissionCalculator.formatInr(state.user.totalSellVolume),
                            subtitle = "${state.sellHistory.size} requests",
                            icon = Icons.Default.ArrowUpward,
                            accentColor = EmeraldSuccess,
                            containerTint = EmeraldSuccessLight,
                            modifier = Modifier.weight(1f),
                            onClick = onOpenSellHistory
                        )
                    }
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        MetricCard(
                            title = "My Team",
                            value = "${state.totalTeamCount}",
                            subtitle = "${state.directTeamMembers.size} direct • ${CommissionCalculator.formatInr(state.totalTeamCommission)}",
                            icon = Icons.Default.Groups,
                            accentColor = TrustBlue,
                            containerTint = SkyBlueLight,
                            modifier = Modifier.weight(1f),
                            onClick = onNavigateTeam
                        )
                        MetricCard(
                            title = "Buy Rate",
                            value = "${state.settings.buyCommissionPercent}% + ₹${state.settings.buyFixedBonus.toInt()}",
                            subtitle = "Team: ${state.settings.teamCommissionPercent}%",
                            icon = Icons.Default.TrendingUp,
                            accentColor = EmeraldSuccess,
                            containerTint = EmeraldSuccessLight,
                            modifier = Modifier.weight(1f),
                            onClick = onNavigateBuy
                        )
                    }
                }
            }

            // Quick History & Support Shortcuts
            item {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    QuickShortcutCard(
                        label = "Buy History",
                        icon = Icons.Default.History,
                        onClick = onOpenBuyHistory,
                        modifier = Modifier.weight(1f)
                    )
                    QuickShortcutCard(
                        label = "Sell History",
                        icon = Icons.Default.History,
                        onClick = onOpenSellHistory,
                        modifier = Modifier.weight(1f)
                    )
                    QuickShortcutCard(
                        label = "Support",
                        icon = Icons.Default.SupportAgent,
                        onClick = onNavigateSupport,
                        modifier = Modifier.weight(1f)
                    )
                }
            }

            item { TransparencyBanner() }

            item {
                SectionHeader(
                    title = "Recent Activity",
                    actionLabel = "Buy More",
                    onActionClick = onNavigateBuy
                )
            }

            if (state.allUserTransactions.isEmpty()) {
                item {
                    EmptyLedgerState(
                        title = "No transactions yet",
                        subtitle = "Place your first Buy order or manage your linked bank account to get started."
                    )
                }
            } else {
                items(state.allUserTransactions.take(6), key = { it.txId }) { tx ->
                    TransactionRowCard(tx = tx)
                }
            }
        }
    }
}

@Composable
private fun QuickShortcutCard(
    label: String,
    icon: ImageVector,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Card(
        onClick = onClick,
        modifier = modifier,
        shape = RoundedCornerShape(14.dp),
        colors = CardDefaults.cardColors(containerColor = PureWhite),
        border = BorderStroke(1.dp, SoftBlueBorder)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(vertical = 12.dp, horizontal = 8.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Icon(icon, contentDescription = label, tint = TrustBlue, modifier = Modifier.size(20.dp))
            Spacer(Modifier.height(6.dp))
            Text(
                text = label,
                style = MaterialTheme.typography.labelMedium,
                fontWeight = FontWeight.SemiBold,
                color = MaterialTheme.colorScheme.onSurface
            )
        }
    }
}
