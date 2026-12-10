package com.example.ui.screens

import android.content.Intent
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
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ContentCopy
import androidx.compose.material.icons.filled.GroupAdd
import androidx.compose.material.icons.filled.Groups
import androidx.compose.material.icons.filled.Paid
import androidx.compose.material.icons.filled.Share
import androidx.compose.material.icons.filled.Today
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.ScrollableTabRow
import androidx.compose.material3.Surface
import androidx.compose.material3.Tab
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalClipboardManager
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.domain.CommissionCalculator
import com.example.ui.UserDashboardState
import com.example.ui.components.EmptyLedgerState
import com.example.ui.components.MetricCard
import com.example.ui.components.StatusPill
import com.example.ui.components.TransactionRowCard
import com.example.ui.components.formatTimestamp
import com.example.ui.theme.EmeraldSuccess
import com.example.ui.theme.EmeraldSuccessLight
import com.example.ui.theme.IceBlueSurface
import com.example.ui.theme.JetBrainsMonoFamily
import com.example.ui.theme.PureWhite
import com.example.ui.theme.SkyBlueLight
import com.example.ui.theme.SoftBlueBorder
import com.example.ui.theme.TrustBlue

@Composable
fun TeamScreen(
    state: UserDashboardState,
    onCopiedNotice: (String) -> Unit
) {
    val clipboard = LocalClipboardManager.current
    val context = LocalContext.current
    val referralLink = "https://tradeledger.app/invite/${state.user.referralCode}"
    var selectedTab by remember { mutableIntStateOf(0) }
    val tabs = listOf("Commissions", "Members", "Team Buy", "Team Sell")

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
                    text = "Referral & Team",
                    style = MaterialTheme.typography.headlineMedium,
                    fontWeight = FontWeight.Bold
                )
                Text(
                    text = "Earn ${state.settings.teamCommissionPercent}% team commission automatically on eligible approved team transactions (duplicate payouts prevented).",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }

            // Referral Card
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
                            text = "Your Referral Credentials",
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold
                        )

                        Surface(
                            color = SkyBlueLight,
                            shape = RoundedCornerShape(14.dp),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 14.dp, vertical = 10.dp),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Column {
                                    Text(
                                        text = "Unique Referral ID",
                                        style = MaterialTheme.typography.labelSmall,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                    Text(
                                        text = state.user.referralCode,
                                        style = MaterialTheme.typography.titleLarge.copy(fontFamily = JetBrainsMonoFamily),
                                        fontWeight = FontWeight.Bold,
                                        color = TrustBlue,
                                        modifier = Modifier.testTag("team_referral_code")
                                    )
                                }
                                IconButton(
                                    onClick = {
                                        clipboard.setText(AnnotatedString(state.user.referralCode))
                                        onCopiedNotice("Referral ID copied")
                                    },
                                    modifier = Modifier.testTag("copy_referral_code_button")
                                ) {
                                    Icon(Icons.Default.ContentCopy, contentDescription = "Copy Referral ID", tint = TrustBlue)
                                }
                            }
                        }

                        Surface(
                            color = IceBlueSurface,
                            shape = RoundedCornerShape(12.dp),
                            border = BorderStroke(1.dp, SoftBlueBorder),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Text(
                                text = referralLink,
                                style = MaterialTheme.typography.bodySmall.copy(fontFamily = JetBrainsMonoFamily),
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                modifier = Modifier.padding(12.dp)
                            )
                        }

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            OutlinedButton(
                                onClick = {
                                    clipboard.setText(AnnotatedString(referralLink))
                                    onCopiedNotice("Referral link copied")
                                },
                                border = BorderStroke(1.dp, SoftBlueBorder),
                                shape = RoundedCornerShape(12.dp),
                                modifier = Modifier
                                    .weight(1f)
                                    .height(48.dp)
                            ) {
                                Icon(Icons.Default.ContentCopy, contentDescription = null, tint = TrustBlue, modifier = Modifier.size(18.dp))
                                Spacer(Modifier.width(6.dp))
                                Text("Copy Link", color = TrustBlue)
                            }
                            Button(
                                onClick = {
                                    val shareIntent = Intent(Intent.ACTION_SEND).apply {
                                        type = "text/plain"
                                        putExtra(
                                            Intent.EXTRA_TEXT,
                                            "Join TradeLedger using my Referral ID ${state.user.referralCode}: $referralLink"
                                        )
                                    }
                                    context.startActivity(Intent.createChooser(shareIntent, "Share Referral Link"))
                                },
                                colors = ButtonDefaults.buttonColors(containerColor = TrustBlue),
                                shape = RoundedCornerShape(12.dp),
                                modifier = Modifier
                                    .weight(1f)
                                    .height(48.dp)
                                    .testTag("share_referral_button")
                            ) {
                                Icon(Icons.Default.Share, contentDescription = null, modifier = Modifier.size(18.dp))
                                Spacer(Modifier.width(6.dp))
                                Text("Share")
                            }
                        }
                    }
                }
            }

            // Team Metrics Grid
            item {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        MetricCard(
                            title = "Total Team",
                            value = "${state.totalTeamCount}",
                            subtitle = "All levels",
                            icon = Icons.Default.Groups,
                            modifier = Modifier.weight(1f)
                        )
                        MetricCard(
                            title = "Direct Team",
                            value = "${state.directTeamMembers.size}",
                            subtitle = "Referred by you",
                            icon = Icons.Default.GroupAdd,
                            modifier = Modifier.weight(1f)
                        )
                    }
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        MetricCard(
                            title = "Daily Commission",
                            value = CommissionCalculator.formatInr(state.dailyTeamCommission),
                            subtitle = "Rate: ${state.settings.teamCommissionPercent}%",
                            icon = Icons.Default.Today,
                            accentColor = EmeraldSuccess,
                            containerTint = EmeraldSuccessLight,
                            modifier = Modifier.weight(1f)
                        )
                        MetricCard(
                            title = "Team Earnings",
                            value = CommissionCalculator.formatInr(state.totalTeamCommission),
                            subtitle = "${state.teamCommissions.size} payouts",
                            icon = Icons.Default.Paid,
                            accentColor = EmeraldSuccess,
                            containerTint = EmeraldSuccessLight,
                            modifier = Modifier.weight(1f)
                        )
                    }
                }
            }

            // Tabs for Commissions / Members / Team Buy / Team Sell
            item {
                ScrollableTabRow(
                    selectedTabIndex = selectedTab,
                    containerColor = PureWhite,
                    edgePadding = 0.dp
                ) {
                    tabs.forEachIndexed { idx, label ->
                        Tab(
                            selected = selectedTab == idx,
                            onClick = { selectedTab = idx },
                            text = { Text(label, fontWeight = FontWeight.SemiBold) }
                        )
                    }
                }
            }

            when (selectedTab) {
                0 -> {
                    if (state.teamCommissions.isEmpty()) {
                        item {
                            EmptyLedgerState(
                                title = "No team commissions yet",
                                subtitle = "When direct team members complete eligible Buy or Sell orders, ${state.settings.teamCommissionPercent}% commissions appear here."
                            )
                        }
                    } else {
                        items(state.teamCommissions, key = { it.commissionId }) { com ->
                            Card(
                                shape = RoundedCornerShape(16.dp),
                                colors = CardDefaults.cardColors(containerColor = PureWhite),
                                border = BorderStroke(1.dp, SoftBlueBorder)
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
                                            text = "${com.sourceUserName} (${com.sourceTxType})",
                                            style = MaterialTheme.typography.titleSmall,
                                            fontWeight = FontWeight.Bold
                                        )
                                        Text(
                                            text = "Tx: ${com.sourceTxId} • ${com.ratePercent}% of ${CommissionCalculator.formatInr(com.sourceAmount)}",
                                            style = MaterialTheme.typography.bodySmall,
                                            color = MaterialTheme.colorScheme.onSurfaceVariant
                                        )
                                        Text(
                                            text = formatTimestamp(com.createdAt),
                                            style = MaterialTheme.typography.labelSmall,
                                            color = MaterialTheme.colorScheme.onSurfaceVariant
                                        )
                                    }
                                    Surface(
                                        color = EmeraldSuccessLight,
                                        shape = RoundedCornerShape(10.dp)
                                    ) {
                                        Text(
                                            text = "+ ${CommissionCalculator.formatInr(com.commissionEarned)}",
                                            style = MaterialTheme.typography.titleSmall.copy(fontFamily = JetBrainsMonoFamily),
                                            fontWeight = FontWeight.Bold,
                                            color = EmeraldSuccess,
                                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp)
                                        )
                                    }
                                }
                            }
                        }
                    }
                }

                1 -> {
                    if (state.directTeamMembers.isEmpty()) {
                        item {
                            EmptyLedgerState(
                                title = "No direct team members yet",
                                subtitle = "Share your Referral ID ${state.user.referralCode} so new members can link to your team during registration."
                            )
                        }
                    } else {
                        items(state.directTeamMembers, key = { it.uid }) { member ->
                            Card(
                                shape = RoundedCornerShape(16.dp),
                                colors = CardDefaults.cardColors(containerColor = PureWhite),
                                border = BorderStroke(1.dp, SoftBlueBorder)
                            ) {
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(14.dp),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Column {
                                        Text(
                                            text = member.fullName,
                                            style = MaterialTheme.typography.titleSmall,
                                            fontWeight = FontWeight.Bold
                                        )
                                        Text(
                                            text = "ID: ${member.uid} • Joined ${formatTimestamp(member.createdAt)}",
                                            style = MaterialTheme.typography.bodySmall,
                                            color = MaterialTheme.colorScheme.onSurfaceVariant
                                        )
                                        Text(
                                            text = "Buy: ${CommissionCalculator.formatInr(member.totalBuyVolume)} • Sell: ${CommissionCalculator.formatInr(member.totalSellVolume)}",
                                            style = MaterialTheme.typography.labelSmall,
                                            color = TrustBlue
                                        )
                                    }
                                    StatusPill(status = if (member.suspended) "SUSPENDED" else "ACTIVE")
                                }
                            }
                        }
                    }
                }

                2 -> {
                    if (state.teamBuyHistory.isEmpty()) {
                        item {
                            EmptyLedgerState(
                                title = "No team Buy history",
                                subtitle = "Buy orders placed by your direct team members will appear here."
                            )
                        }
                    } else {
                        items(state.teamBuyHistory, key = { it.txId }) { tx ->
                            TransactionRowCard(tx = tx, showUserName = true)
                        }
                    }
                }

                else -> {
                    if (state.teamSellHistory.isEmpty()) {
                        item {
                            EmptyLedgerState(
                                title = "No team Sell history",
                                subtitle = "Sell requests submitted by your direct team members will appear here."
                            )
                        }
                    } else {
                        items(state.teamSellHistory, key = { it.txId }) { tx ->
                            TransactionRowCard(tx = tx, showUserName = true)
                        }
                    }
                }
            }
        }
    }
}
