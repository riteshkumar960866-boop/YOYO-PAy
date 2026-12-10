package com.example.ui.screens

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
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowRight
import androidx.compose.material.icons.automirrored.filled.Logout
import androidx.compose.material.icons.filled.AccountBalance
import androidx.compose.material.icons.filled.AdminPanelSettings
import androidx.compose.material.icons.filled.Badge
import androidx.compose.material.icons.filled.Groups
import androidx.compose.material.icons.filled.History
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.SupportAgent
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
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
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.unit.dp
import com.example.domain.CommissionCalculator
import com.example.ui.UserDashboardState
import com.example.ui.components.StatusPill
import com.example.ui.theme.CrimsonError
import com.example.ui.theme.EmeraldSuccess
import com.example.ui.theme.JetBrainsMonoFamily
import com.example.ui.theme.PureWhite
import com.example.ui.theme.SkyBlueLight
import com.example.ui.theme.SlateDivider
import com.example.ui.theme.SoftBlueBorder
import com.example.ui.theme.TrustBlue

@Composable
fun MineScreen(
    state: UserDashboardState,
    onOpenBankCards: () -> Unit,
    onOpenBuyHistory: () -> Unit,
    onOpenSellHistory: () -> Unit,
    onOpenTeamCommissions: () -> Unit,
    onOpenReferralDetails: () -> Unit,
    onOpenSupport: () -> Unit,
    onOpenAdminPanel: () -> Unit,
    onSwitchToAdminWithPin: (String) -> Unit,
    onLogout: () -> Unit
) {
    var showAdminPinDialog by remember { mutableStateOf(false) }
    var adminPin by remember { mutableStateOf("") }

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
            // Profile Header Card
            item {
                Card(
                    shape = RoundedCornerShape(22.dp),
                    colors = CardDefaults.cardColors(containerColor = PureWhite),
                    border = BorderStroke(1.dp, SoftBlueBorder)
                ) {
                    Column(
                        modifier = Modifier.padding(18.dp),
                        verticalArrangement = Arrangement.spacedBy(14.dp)
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Box(
                                    modifier = Modifier
                                        .size(54.dp)
                                        .clip(CircleShape)
                                        .background(SkyBlueLight),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Icon(
                                        Icons.Default.Person,
                                        contentDescription = "User Profile",
                                        tint = TrustBlue,
                                        modifier = Modifier.size(30.dp)
                                    )
                                }
                                Spacer(Modifier.width(12.dp))
                                Column {
                                    Text(
                                        text = state.user.fullName,
                                        style = MaterialTheme.typography.titleLarge,
                                        fontWeight = FontWeight.Bold
                                    )
                                    Text(
                                        text = state.user.email,
                                        style = MaterialTheme.typography.bodySmall,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                    Text(
                                        text = "User ID: ${state.user.uid}",
                                        style = MaterialTheme.typography.labelSmall.copy(fontFamily = JetBrainsMonoFamily),
                                        color = TrustBlue
                                    )
                                }
                            }
                            StatusPill(status = state.user.role)
                        }

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            Surface(
                                color = SkyBlueLight,
                                shape = RoundedCornerShape(14.dp),
                                modifier = Modifier.weight(1f)
                            ) {
                                Column(modifier = Modifier.padding(12.dp)) {
                                    Text(
                                        text = "My Balance",
                                        style = MaterialTheme.typography.labelSmall,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                    Text(
                                        text = CommissionCalculator.formatInr(state.user.walletBalance),
                                        style = MaterialTheme.typography.titleMedium.copy(fontFamily = JetBrainsMonoFamily),
                                        fontWeight = FontWeight.Bold,
                                        color = TrustBlue
                                    )
                                }
                            }
                            Surface(
                                color = SkyBlueLight,
                                shape = RoundedCornerShape(14.dp),
                                modifier = Modifier.weight(1f)
                            ) {
                                Column(modifier = Modifier.padding(12.dp)) {
                                    Text(
                                        text = "Total Profit",
                                        style = MaterialTheme.typography.labelSmall,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                    Text(
                                        text = CommissionCalculator.formatInr(state.user.totalEarnings),
                                        style = MaterialTheme.typography.titleMedium.copy(fontFamily = JetBrainsMonoFamily),
                                        fontWeight = FontWeight.Bold,
                                        color = EmeraldSuccess
                                    )
                                }
                            }
                        }
                    }
                }
            }

            // Menu List Card
            item {
                Card(
                    shape = RoundedCornerShape(20.dp),
                    colors = CardDefaults.cardColors(containerColor = PureWhite),
                    border = BorderStroke(1.dp, SoftBlueBorder)
                ) {
                    Column {
                        ProfileMenuRow(
                            icon = Icons.Default.AccountBalance,
                            title = "Bank Cards",
                            subtitle = "${state.bankAccounts.size} linked (${state.bankAccounts.count { it.verificationStatus == "VERIFIED" }} verified)",
                            onClick = onOpenBankCards,
                            testTag = "mine_bank_cards"
                        )
                        HorizontalDivider(color = SlateDivider)
                        ProfileMenuRow(
                            icon = Icons.Default.History,
                            title = "Buy History",
                            subtitle = "${state.buyHistory.size} orders • ${CommissionCalculator.formatInr(state.user.totalBuyVolume)}",
                            onClick = onOpenBuyHistory,
                            testTag = "mine_buy_history"
                        )
                        HorizontalDivider(color = SlateDivider)
                        ProfileMenuRow(
                            icon = Icons.Default.History,
                            title = "Sell History",
                            subtitle = "${state.sellHistory.size} requests • ${CommissionCalculator.formatInr(state.user.totalSellVolume)}",
                            onClick = onOpenSellHistory,
                            testTag = "mine_sell_history"
                        )
                        HorizontalDivider(color = SlateDivider)
                        ProfileMenuRow(
                            icon = Icons.Default.Groups,
                            title = "Team Commission History",
                            subtitle = "${state.teamCommissions.size} payouts • ${CommissionCalculator.formatInr(state.totalTeamCommission)}",
                            onClick = onOpenTeamCommissions,
                            testTag = "mine_team_commissions"
                        )
                        HorizontalDivider(color = SlateDivider)
                        ProfileMenuRow(
                            icon = Icons.Default.Badge,
                            title = "Referral Details",
                            subtitle = "ID: ${state.user.referralCode} • ${state.totalTeamCount} team members",
                            onClick = onOpenReferralDetails,
                            testTag = "mine_referral_details"
                        )
                        HorizontalDivider(color = SlateDivider)
                        ProfileMenuRow(
                            icon = Icons.Default.SupportAgent,
                            title = "Customer Support",
                            subtitle = "${state.supportTickets.size} support tickets",
                            onClick = onOpenSupport,
                            testTag = "mine_customer_support"
                        )
                    }
                }
            }

            // Admin Dashboard Access Card
            item {
                Card(
                    shape = RoundedCornerShape(18.dp),
                    colors = CardDefaults.cardColors(containerColor = PureWhite),
                    border = BorderStroke(1.dp, SoftBlueBorder)
                ) {
                    ProfileMenuRow(
                        icon = Icons.Default.AdminPanelSettings,
                        title = "Admin Panel",
                        subtitle = if (state.user.role == "ADMIN") "Open secure Admin Dashboard" else "Requires Administrator PIN",
                        onClick = {
                            if (state.user.role == "ADMIN") onOpenAdminPanel()
                            else showAdminPinDialog = true
                        },
                        testTag = "mine_admin_panel"
                    )
                }
            }

            // Logout Button
            item {
                OutlinedButton(
                    onClick = onLogout,
                    border = BorderStroke(1.dp, CrimsonError.copy(alpha = 0.4f)),
                    shape = RoundedCornerShape(14.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(50.dp)
                        .testTag("mine_logout_button")
                ) {
                    Icon(
                        Icons.AutoMirrored.Filled.Logout,
                        contentDescription = "Logout",
                        tint = CrimsonError,
                        modifier = Modifier.size(18.dp)
                    )
                    Spacer(Modifier.width(8.dp))
                    Text("Logout", color = CrimsonError, fontWeight = FontWeight.Bold)
                }
            }
        }
    }

    if (showAdminPinDialog) {
        AlertDialog(
            onDismissRequest = { showAdminPinDialog = false },
            containerColor = PureWhite,
            title = { Text("Admin Verification") },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text(
                        text = "Enter Admin Security PIN to switch to the Admin Dashboard. (Default PIN: 2468)",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    OutlinedTextField(
                        value = adminPin,
                        onValueChange = { adminPin = it },
                        label = { Text("Admin PIN") },
                        leadingIcon = { Icon(Icons.Default.Lock, contentDescription = null) },
                        visualTransformation = PasswordVisualTransformation(),
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.NumberPassword),
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth()
                    )
                }
            },
            confirmButton = {
                Button(
                    onClick = {
                        showAdminPinDialog = false
                        onSwitchToAdminWithPin(adminPin)
                        adminPin = ""
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = TrustBlue)
                ) {
                    Text("Verify & Open")
                }
            },
            dismissButton = {
                TextButton(onClick = { showAdminPinDialog = false }) { Text("Cancel") }
            }
        )
    }
}

@Composable
private fun ProfileMenuRow(
    icon: ImageVector,
    title: String,
    subtitle: String,
    onClick: () -> Unit,
    testTag: String
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onClick)
            .padding(horizontal = 16.dp, vertical = 14.dp)
            .testTag(testTag),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            modifier = Modifier.weight(1f)
        ) {
            Box(
                modifier = Modifier
                    .size(40.dp)
                    .clip(RoundedCornerShape(12.dp))
                    .background(SkyBlueLight),
                contentAlignment = Alignment.Center
            ) {
                Icon(icon, contentDescription = title, tint = TrustBlue, modifier = Modifier.size(20.dp))
            }
            Spacer(Modifier.width(12.dp))
            Column {
                Text(
                    text = title,
                    style = MaterialTheme.typography.titleSmall,
                    fontWeight = FontWeight.SemiBold
                )
                Text(
                    text = subtitle,
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }
        Icon(
            imageVector = Icons.AutoMirrored.Filled.KeyboardArrowRight,
            contentDescription = null,
            tint = MaterialTheme.colorScheme.onSurfaceVariant
        )
    }
}
