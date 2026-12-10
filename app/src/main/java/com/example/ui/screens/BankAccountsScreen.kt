package com.example.ui.screens

import androidx.activity.compose.BackHandler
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
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.AccountBalance
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.Security
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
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
import com.example.data.local.BankAccountEntity
import com.example.domain.CommissionCalculator
import com.example.ui.components.EmptyLedgerState
import com.example.ui.components.StatusPill
import com.example.ui.theme.IceBlueSurface
import com.example.ui.theme.JetBrainsMonoFamily
import com.example.ui.theme.PureWhite
import com.example.ui.theme.SlateBackground
import com.example.ui.theme.SoftBlueBorder
import com.example.ui.theme.TrustBlue

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun BankAccountsScreen(
    accounts: List<BankAccountEntity>,
    isBusy: Boolean,
    onBack: () -> Unit,
    onSaveBankAccount: (
        existingId: String?,
        holderName: String,
        bankName: String,
        accountNumber: String,
        confirmAccountNumber: String,
        ifscCode: String,
        upiId: String?,
        onSuccess: () -> Unit
    ) -> Unit
) {
    BackHandler { onBack() }

    var editingAccount by remember { mutableStateOf<BankAccountEntity?>(null) }
    var showFormDialog by remember { mutableStateOf(false) }

    Scaffold(
        containerColor = SlateBackground,
        topBar = {
            TopAppBar(
                title = { Text("Bank Account Management", fontWeight = FontWeight.Bold) },
                navigationIcon = {
                    IconButton(onClick = onBack) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back")
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(containerColor = PureWhite)
            )
        },
        floatingActionButton = {
            FloatingActionButton(
                onClick = {
                    editingAccount = null
                    showFormDialog = true
                },
                containerColor = TrustBlue,
                contentColor = PureWhite,
                modifier = Modifier.testTag("add_bank_fab")
            ) {
                Icon(Icons.Default.Add, contentDescription = "Add Bank Account")
            }
        }
    ) { innerPadding ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding),
            contentAlignment = Alignment.TopCenter
        ) {
            LazyColumn(
                modifier = Modifier
                    .widthIn(max = 640.dp)
                    .fillMaxSize(),
                contentPadding = PaddingValues(16.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                item {
                    Surface(
                        color = IceBlueSurface,
                        shape = RoundedCornerShape(14.dp),
                        border = BorderStroke(1.dp, SoftBlueBorder),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Row(
                            modifier = Modifier.padding(12.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Icon(Icons.Default.Security, contentDescription = null, tint = TrustBlue)
                            Spacer(Modifier.width(10.dp))
                            Text(
                                text = "Account numbers are masked for privacy. Only verified accounts can be selected for Sell withdrawals.",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }
                }

                if (accounts.isEmpty()) {
                    item {
                        EmptyLedgerState(
                            title = "No bank accounts added",
                            subtitle = "Tap the + button to securely link a bank account for verified withdrawals."
                        )
                    }
                } else {
                    items(accounts, key = { it.accountId }) { acc ->
                        Card(
                            shape = RoundedCornerShape(18.dp),
                            colors = CardDefaults.cardColors(containerColor = PureWhite),
                            border = BorderStroke(1.dp, SoftBlueBorder)
                        ) {
                            Column(
                                modifier = Modifier.padding(16.dp),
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
                                            Text(
                                                text = acc.bankName,
                                                style = MaterialTheme.typography.titleMedium,
                                                fontWeight = FontWeight.Bold
                                            )
                                            Text(
                                                text = acc.accountHolderName,
                                                style = MaterialTheme.typography.bodySmall,
                                                color = MaterialTheme.colorScheme.onSurfaceVariant
                                            )
                                        }
                                    }
                                    StatusPill(status = acc.verificationStatus)
                                }

                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Column {
                                        Text(
                                            text = CommissionCalculator.maskAccountNumber(acc.accountNumber),
                                            style = MaterialTheme.typography.titleSmall.copy(fontFamily = JetBrainsMonoFamily),
                                            fontWeight = FontWeight.Bold
                                        )
                                        Text(
                                            text = "IFSC: ${acc.ifscCode}" + (acc.upiId?.let { " • UPI: $it" } ?: ""),
                                            style = MaterialTheme.typography.bodySmall.copy(fontFamily = JetBrainsMonoFamily),
                                            color = MaterialTheme.colorScheme.onSurfaceVariant
                                        )
                                    }
                                    IconButton(
                                        onClick = {
                                            editingAccount = acc
                                            showFormDialog = true
                                        },
                                        modifier = Modifier.testTag("edit_bank_${acc.accountId}")
                                    ) {
                                        Icon(Icons.Default.Edit, contentDescription = "Edit Bank Account", tint = TrustBlue)
                                    }
                                }

                                if (!acc.adminNote.isNullOrBlank()) {
                                    Text(
                                        text = "Verification Note: ${acc.adminNote}",
                                        style = MaterialTheme.typography.bodySmall,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }
    }

    if (showFormDialog) {
        BankAccountFormDialog(
            existing = editingAccount,
            isBusy = isBusy,
            onDismiss = { showFormDialog = false },
            onSave = { holder, bank, accNo, confirmAccNo, ifsc, upi ->
                onSaveBankAccount(
                    editingAccount?.accountId,
                    holder,
                    bank,
                    accNo,
                    confirmAccNo,
                    ifsc,
                    upi
                ) {
                    showFormDialog = false
                }
            }
        )
    }
}

@Composable
private fun BankAccountFormDialog(
    existing: BankAccountEntity?,
    isBusy: Boolean,
    onDismiss: () -> Unit,
    onSave: (String, String, String, String, String, String?) -> Unit
) {
    var holderName by remember { mutableStateOf(existing?.accountHolderName ?: "") }
    var bankName by remember { mutableStateOf(existing?.bankName ?: "") }
    var accountNumber by remember { mutableStateOf(existing?.accountNumber ?: "") }
    var confirmAccountNumber by remember { mutableStateOf(existing?.accountNumber ?: "") }
    var ifscCode by remember { mutableStateOf(existing?.ifscCode ?: "") }
    var upiId by remember { mutableStateOf(existing?.upiId ?: "") }

    val accMatch = accountNumber.isNotBlank() && accountNumber == confirmAccountNumber
    val validIfsc = CommissionCalculator.isValidIfsc(ifscCode)
    val canSubmit = holderName.trim().length >= 2 &&
        bankName.trim().length >= 2 &&
        accountNumber.trim().length in 9..18 &&
        accMatch &&
        validIfsc &&
        (upiId.isBlank() || CommissionCalculator.isValidUpi(upiId))

    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = PureWhite,
        title = { Text(if (existing == null) "Add Bank Account" else "Edit Bank Account") },
        text = {
            Column(
                modifier = Modifier.verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                OutlinedTextField(
                    value = holderName,
                    onValueChange = { holderName = it },
                    label = { Text("Account Holder Name *") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth().testTag("bank_holder_input")
                )
                OutlinedTextField(
                    value = bankName,
                    onValueChange = { bankName = it },
                    label = { Text("Bank Name *") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth().testTag("bank_name_input")
                )
                OutlinedTextField(
                    value = accountNumber,
                    onValueChange = { if (it.all { c -> c.isDigit() }) accountNumber = it },
                    label = { Text("Account Number *") },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth().testTag("bank_acc_input")
                )
                OutlinedTextField(
                    value = confirmAccountNumber,
                    onValueChange = { if (it.all { c -> c.isDigit() }) confirmAccountNumber = it },
                    label = { Text("Confirm Account Number *") },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                    singleLine = true,
                    isError = confirmAccountNumber.isNotBlank() && !accMatch,
                    supportingText = {
                        if (confirmAccountNumber.isNotBlank() && !accMatch) Text("Account numbers must match")
                    },
                    modifier = Modifier.fillMaxWidth().testTag("bank_acc_confirm_input")
                )
                OutlinedTextField(
                    value = ifscCode,
                    onValueChange = { ifscCode = it.uppercase() },
                    label = { Text("IFSC Code * (e.g. HDFC0001234)") },
                    singleLine = true,
                    isError = ifscCode.isNotBlank() && !validIfsc,
                    supportingText = {
                        if (ifscCode.isNotBlank() && !validIfsc) Text("Invalid 11-character IFSC format")
                    },
                    modifier = Modifier.fillMaxWidth().testTag("bank_ifsc_input")
                )
                OutlinedTextField(
                    value = upiId,
                    onValueChange = { upiId = it },
                    label = { Text("UPI ID (Optional)") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth().testTag("bank_upi_input")
                )
            }
        },
        confirmButton = {
            Button(
                onClick = { onSave(holderName, bankName, accountNumber, confirmAccountNumber, ifscCode, upiId.ifBlank { null }) },
                enabled = !isBusy && canSubmit,
                colors = ButtonDefaults.buttonColors(containerColor = TrustBlue),
                modifier = Modifier.testTag("bank_save_button")
            ) {
                Text("Save Account")
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) { Text("Cancel") }
        }
    )
}
