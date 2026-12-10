package com.example

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.animation.AnimatedContent
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AccountBalanceWallet
import androidx.compose.material.icons.filled.Groups
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.ShoppingBag
import androidx.compose.material.icons.outlined.AccountBalanceWallet
import androidx.compose.material.icons.outlined.Groups
import androidx.compose.material.icons.outlined.Home
import androidx.compose.material.icons.outlined.Person
import androidx.compose.material.icons.outlined.ShoppingBag
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationBarItemDefaults
import androidx.compose.material3.NavigationRail
import androidx.compose.material3.NavigationRailItem
import androidx.compose.material3.NavigationRailItemDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Snackbar
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import com.example.data.TradeLedgerRepository
import com.example.data.local.AppDatabase
import com.example.data.local.SessionStore
import com.example.ui.AuthSessionState
import com.example.ui.MainViewModel
import com.example.ui.screens.AdminScreen
import com.example.ui.screens.AuthScreen
import com.example.ui.screens.BankAccountsScreen
import com.example.ui.screens.BuyScreen
import com.example.ui.screens.HomeScreen
import com.example.ui.screens.MineScreen
import com.example.ui.screens.SellScreen
import com.example.ui.screens.SupportScreen
import com.example.ui.screens.TeamCommissionHistoryScreen
import com.example.ui.screens.TeamScreen
import com.example.ui.screens.TransactionHistoryScreen
import com.example.ui.theme.CrimsonError
import com.example.ui.theme.EmeraldSuccess
import com.example.ui.theme.PureWhite
import com.example.ui.theme.SkyBlueLight
import com.example.ui.theme.SlateBackground
import com.example.ui.theme.TradeLedgerTheme
import com.example.ui.theme.TrustBlue

enum class MainTab(
    val label: String,
    val selectedIcon: ImageVector,
    val unselectedIcon: ImageVector,
    val tag: String
) {
    HOME("Home", Icons.Filled.Home, Icons.Outlined.Home, "tab_home"),
    BUY("Buy", Icons.Filled.ShoppingBag, Icons.Outlined.ShoppingBag, "tab_buy"),
    SELL("Sell / UPI", Icons.Filled.AccountBalanceWallet, Icons.Outlined.AccountBalanceWallet, "tab_sell"),
    TEAM("Team", Icons.Filled.Groups, Icons.Outlined.Groups, "tab_team"),
    MINE("Mine", Icons.Filled.Person, Icons.Outlined.Person, "tab_mine")
}

sealed interface SubScreenRoute {
    data object None : SubScreenRoute
    data object BankAccounts : SubScreenRoute
    data object Support : SubScreenRoute
    data object BuyHistory : SubScreenRoute
    data object SellHistory : SubScreenRoute
    data object TeamCommissions : SubScreenRoute
    data object AdminPanel : SubScreenRoute
}

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            TradeLedgerTheme {
                TradeLedgerAppRoot()
            }
        }
    }
}

@Composable
fun TradeLedgerAppRoot() {
    val context = LocalContext.current
    val viewModel: MainViewModel = viewModel(
        factory = viewModelFactory {
            initializer {
                val db = AppDatabase.getInstance(context.applicationContext)
                val session = SessionStore(context.applicationContext)
                MainViewModel(TradeLedgerRepository(db, session))
            }
        }
    )

    val authState by viewModel.authState.collectAsStateWithLifecycle()
    val dashboardState by viewModel.dashboardState.collectAsStateWithLifecycle()
    val adminState by viewModel.adminState.collectAsStateWithLifecycle()
    val feedbackMsg by viewModel.feedbackMessage.collectAsStateWithLifecycle()
    val errorMsg by viewModel.errorMessage.collectAsStateWithLifecycle()
    val isBusy by viewModel.isBusy.collectAsStateWithLifecycle()

    val snackbarHostState = remember { SnackbarHostState() }
    var currentTab by remember { mutableStateOf(MainTab.HOME) }
    var subScreen by remember { mutableStateOf<SubScreenRoute>(SubScreenRoute.None) }
    var localNotice by remember { mutableStateOf<String?>(null) }

    LaunchedEffect(feedbackMsg, errorMsg, localNotice) {
        val msg = errorMsg ?: feedbackMsg ?: localNotice
        if (!msg.isNullOrBlank()) {
            snackbarHostState.showSnackbar(msg)
            viewModel.clearMessages()
            localNotice = null
        }
    }

    when (val auth = authState) {
        AuthSessionState.Loading -> {
            Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                CircularProgressIndicator(color = TrustBlue)
            }
        }

        AuthSessionState.SignedOut -> {
            AuthScreen(
                isBusy = isBusy,
                errorMessage = errorMsg,
                onRegisterOrSignIn = { name, email, ref ->
                    currentTab = MainTab.HOME
                    subScreen = SubScreenRoute.None
                    viewModel.registerOrSignIn(name, email, ref)
                },
                onAdminSignIn = { pin ->
                    currentTab = MainTab.HOME
                    subScreen = SubScreenRoute.AdminPanel
                    viewModel.signInAsAdmin(pin)
                }
            )
        }

        is AuthSessionState.SignedIn -> {
            val state = dashboardState
            if (state == null) {
                Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                    CircularProgressIndicator(color = TrustBlue)
                }
                return
            }

            if (subScreen != SubScreenRoute.None) {
                Box(Modifier.fillMaxSize()) {
                    when (subScreen) {
                        SubScreenRoute.BankAccounts -> BankAccountsScreen(
                            accounts = state.bankAccounts,
                            isBusy = isBusy,
                            onBack = { subScreen = SubScreenRoute.None },
                            onSaveBankAccount = { id, holder, bank, acc, confirm, ifsc, upi, done ->
                                viewModel.saveBankAccount(
                                    state.user.uid, id, holder, bank, acc, confirm, ifsc, upi, done
                                )
                            }
                        )

                        SubScreenRoute.Support -> SupportScreen(
                            tickets = state.supportTickets,
                            isBusy = isBusy,
                            onBack = { subScreen = SubScreenRoute.None },
                            onSubmitTicket = { subj, msg, done ->
                                viewModel.submitSupportTicket(state.user.uid, subj, msg, done)
                            }
                        )

                        SubScreenRoute.BuyHistory -> TransactionHistoryScreen(
                            title = "Buy History",
                            transactions = state.buyHistory,
                            onBack = { subScreen = SubScreenRoute.None }
                        )

                        SubScreenRoute.SellHistory -> TransactionHistoryScreen(
                            title = "Sell History",
                            transactions = state.sellHistory,
                            onBack = { subScreen = SubScreenRoute.None }
                        )

                        SubScreenRoute.TeamCommissions -> TeamCommissionHistoryScreen(
                            commissions = state.teamCommissions,
                            onBack = { subScreen = SubScreenRoute.None }
                        )

                        SubScreenRoute.AdminPanel -> {
                            if (state.user.role == "ADMIN") {
                                AdminScreen(
                                    adminState = adminState,
                                    adminUid = state.user.uid,
                                    isBusy = isBusy,
                                    onBack = { subScreen = SubScreenRoute.None },
                                    onUpdateTxStatus = { txId, status, note ->
                                        viewModel.adminUpdateTransactionStatus(state.user.uid, txId, status, note)
                                    },
                                    onSaveSettings = { minB, maxB, bp, bf, tp ->
                                        viewModel.adminUpdateSettings(state.user.uid, minB, maxB, bp, bf, tp)
                                    },
                                    onVerifyBank = { accId, approved, note ->
                                        viewModel.adminVerifyBankAccount(state.user.uid, accId, approved, note)
                                    },
                                    onToggleSuspension = { uid, suspend ->
                                        viewModel.adminToggleSuspension(state.user.uid, uid, suspend)
                                    },
                                    onReplyTicket = { tId, status, reply ->
                                        viewModel.adminReplyTicket(state.user.uid, tId, status, reply)
                                    },
                                    onExportCsv = { list -> viewModel.exportCsvReport(context, list) }
                                )
                            } else {
                                subScreen = SubScreenRoute.None
                            }
                        }

                        SubScreenRoute.None -> Unit
                    }

                    SnackbarHost(
                        hostState = snackbarHostState,
                        modifier = Modifier
                            .align(Alignment.BottomCenter)
                            .padding(16.dp)
                    )
                }
            } else {
                BoxWithConstraints(modifier = Modifier.fillMaxSize()) {
                    val useRail = maxWidth >= 600.dp

                    Scaffold(
                        containerColor = SlateBackground,
                        contentWindowInsets = WindowInsets.safeDrawing,
                        snackbarHost = {
                            SnackbarHost(hostState = snackbarHostState) { data ->
                                Snackbar(
                                    snackbarData = data,
                                    containerColor = if (errorMsg != null) CrimsonError else EmeraldSuccess,
                                    contentColor = PureWhite
                                )
                            }
                        },
                        bottomBar = {
                            if (!useRail) {
                                NavigationBar(containerColor = PureWhite) {
                                    MainTab.entries.forEach { tab ->
                                        val selected = currentTab == tab
                                        NavigationBarItem(
                                            selected = selected,
                                            onClick = { currentTab = tab },
                                            icon = {
                                                Icon(
                                                    imageVector = if (selected) tab.selectedIcon else tab.unselectedIcon,
                                                    contentDescription = tab.label
                                                )
                                            },
                                            label = { Text(tab.label, maxLines = 1) },
                                            colors = NavigationBarItemDefaults.colors(
                                                selectedIconColor = TrustBlue,
                                                selectedTextColor = TrustBlue,
                                                indicatorColor = SkyBlueLight
                                            ),
                                            modifier = Modifier.testTag(tab.tag)
                                        )
                                    }
                                }
                            }
                        }
                    ) { innerPadding ->
                        Row(
                            modifier = Modifier
                                .fillMaxSize()
                                .padding(innerPadding)
                        ) {
                            if (useRail) {
                                NavigationRail(containerColor = PureWhite) {
                                    MainTab.entries.forEach { tab ->
                                        val selected = currentTab == tab
                                        NavigationRailItem(
                                            selected = selected,
                                            onClick = { currentTab = tab },
                                            icon = {
                                                Icon(
                                                    imageVector = if (selected) tab.selectedIcon else tab.unselectedIcon,
                                                    contentDescription = tab.label
                                                )
                                            },
                                            label = { Text(tab.label) },
                                            colors = NavigationRailItemDefaults.colors(
                                                selectedIconColor = TrustBlue,
                                                selectedTextColor = TrustBlue,
                                                indicatorColor = SkyBlueLight
                                            ),
                                            modifier = Modifier.testTag(tab.tag)
                                        )
                                    }
                                }
                            }

                            AnimatedContent(
                                targetState = currentTab,
                                label = "tab_content",
                                modifier = Modifier.weight(1f)
                            ) { tab ->
                                when (tab) {
                                    MainTab.HOME -> HomeScreen(
                                        state = state,
                                        onNavigateBuy = { currentTab = MainTab.BUY },
                                        onNavigateSell = { currentTab = MainTab.SELL },
                                        onNavigateTeam = { currentTab = MainTab.TEAM },
                                        onNavigateSupport = { subScreen = SubScreenRoute.Support },
                                        onOpenBuyHistory = { subScreen = SubScreenRoute.BuyHistory },
                                        onOpenSellHistory = { subScreen = SubScreenRoute.SellHistory }
                                    )

                                    MainTab.BUY -> BuyScreen(
                                        state = state,
                                        isBusy = isBusy,
                                        onSubmitBuyOrder = { amount, deskTitle, key ->
                                            viewModel.placeBuyOrder(state.user.uid, amount, deskTitle, key)
                                        }
                                    )

                                    MainTab.SELL -> SellScreen(
                                        state = state,
                                        isBusy = isBusy,
                                        onOpenBankAccounts = { subScreen = SubScreenRoute.BankAccounts },
                                        onSubmitSellRequest = { amount, upi, bankId, key ->
                                            viewModel.submitSellRequest(state.user.uid, amount, upi, bankId, key)
                                        }
                                    )

                                    MainTab.TEAM -> TeamScreen(
                                        state = state,
                                        onCopiedNotice = { localNotice = it }
                                    )

                                    MainTab.MINE -> MineScreen(
                                        state = state,
                                        onOpenBankCards = { subScreen = SubScreenRoute.BankAccounts },
                                        onOpenBuyHistory = { subScreen = SubScreenRoute.BuyHistory },
                                        onOpenSellHistory = { subScreen = SubScreenRoute.SellHistory },
                                        onOpenTeamCommissions = { subScreen = SubScreenRoute.TeamCommissions },
                                        onOpenReferralDetails = { currentTab = MainTab.TEAM },
                                        onOpenSupport = { subScreen = SubScreenRoute.Support },
                                        onOpenAdminPanel = { subScreen = SubScreenRoute.AdminPanel },
                                        onSwitchToAdminWithPin = { pin ->
                                            subScreen = SubScreenRoute.AdminPanel
                                            viewModel.signInAsAdmin(pin)
                                        },
                                        onLogout = {
                                            subScreen = SubScreenRoute.None
                                            viewModel.signOut()
                                        }
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}
