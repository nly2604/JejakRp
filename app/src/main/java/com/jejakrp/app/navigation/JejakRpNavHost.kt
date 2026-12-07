package com.jejakrp.app.navigation

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import com.jejakrp.app.data.auth.AuthResult
import com.jejakrp.app.data.auth.DeviceLockHelper
import com.jejakrp.app.data.auth.LocalAuthRepository
import com.jejakrp.app.data.dummy.DummyFinanceData
import com.jejakrp.app.data.model.AccountWallet
import com.jejakrp.app.data.model.AppNotification
import com.jejakrp.app.data.model.ReceiptScanResult
import com.jejakrp.app.data.model.Transaction
import com.jejakrp.app.data.model.TransactionType
import com.jejakrp.app.data.notification.DailyReminderScheduler
import com.jejakrp.app.data.storage.FinanceRepository
import com.jejakrp.app.ui.util.formatRupiah
import com.jejakrp.app.ui.components.JejakRpBottomBar
import com.jejakrp.app.ui.components.JejakRpTopBar
import com.jejakrp.app.ui.screens.AddTransactionScreen
import com.jejakrp.app.ui.screens.CameraCaptureScreen
import com.jejakrp.app.ui.screens.ForgotPasswordScreen
import com.jejakrp.app.ui.screens.HomeScreen
import com.jejakrp.app.ui.screens.LoginScreen
import com.jejakrp.app.ui.screens.NotificationsScreen
import com.jejakrp.app.ui.screens.PinLockScreen
import com.jejakrp.app.ui.screens.PinSetupScreen
import com.jejakrp.app.ui.screens.ProfileScreen
import com.jejakrp.app.ui.screens.RegisterScreen
import com.jejakrp.app.ui.screens.ReportScreen
import com.jejakrp.app.ui.screens.ScanReceiptScreen
import com.jejakrp.app.ui.screens.TargetsScreen
import com.jejakrp.app.ui.screens.TransactionsScreen
import com.jejakrp.app.ui.screens.WalletsScreen
import com.jejakrp.app.ui.theme.SurfaceCream
import kotlinx.coroutines.launch

@Composable
fun JejakRpNavHost() {
    val context = LocalContext.current
    val authRepository = remember(context) { LocalAuthRepository(context.applicationContext) }
    val financeRepository = remember(context) { FinanceRepository(context.applicationContext) }
    val initialSession = remember(authRepository) { authRepository.getActiveSession() }
    val initialHasPin = remember(authRepository, initialSession) {
        initialSession != null && authRepository.hasAppPin(initialSession.email)
    }
    val initialSnapshot = remember(financeRepository, initialSession) {
        initialSession?.let { financeRepository.loadSnapshot(it.email) }
    }

    var currentDestination by remember {
        mutableStateOf<JejakRpDestination>(
            when {
                initialSession == null -> JejakRpDestination.Login
                initialHasPin -> JejakRpDestination.PinLock
                else -> JejakRpDestination.Main(MainTab.HOME)
            }
        )
    }
    var lastMainTab by remember { mutableStateOf(MainTab.HOME) }

    var currentUserName by remember { mutableStateOf(initialSession?.name ?: DummyFinanceData.userName) }
    var currentUserEmail by remember { mutableStateOf(initialSession?.email ?: "") }
    var hasAppPin by remember { mutableStateOf(initialHasPin) }
    var deviceUnlockEnabled by remember {
        mutableStateOf(initialSession?.let { authRepository.isDeviceLockEnabled(it.email) } ?: true)
    }
    val deviceLockSupported = remember(context) { DeviceLockHelper.isDeviceLockAvailable(context) }

    // State keuangan permanen per akun (dimuat dari SharedPreferences + internal storage)
    val wallets = remember {
        mutableStateListOf(*(initialSnapshot?.wallets ?: emptyList()).toTypedArray())
    }
    val transactions = remember {
        mutableStateListOf(*(initialSnapshot?.transactions ?: emptyList()).toTypedArray())
    }
    val targets = remember {
        mutableStateListOf(*(initialSnapshot?.targets ?: emptyList()).toTypedArray())
    }
    val notifications = remember {
        mutableStateListOf(*(initialSnapshot?.notifications ?: emptyList()).toTypedArray())
    }
    var latestScanResult by remember { mutableStateOf<ReceiptScanResult?>(null) }
    var dailyBudgetLimit by remember { mutableStateOf(initialSnapshot?.dailyBudgetLimit ?: 0L) }
    var unassignedNetBalance by remember { mutableStateOf(initialSnapshot?.unassignedNetBalance ?: 0L) }
    var reminderEnabled by remember { mutableStateOf(initialSnapshot?.reminderEnabled ?: false) }

    LaunchedEffect(initialSession?.email, reminderEnabled) {
        if (initialSession != null && reminderEnabled && DailyReminderScheduler.hasNotificationPermission(context)) {
            DailyReminderScheduler.scheduleDailyAt20(context)
        }
    }

    val snackbarHostState = remember { SnackbarHostState() }
    val coroutineScope = rememberCoroutineScope()

    fun showMessage(message: String) {
        coroutineScope.launch {
            snackbarHostState.currentSnackbarData?.dismiss()
            snackbarHostState.showSnackbar(message)
        }
    }

    fun loadUserFinanceState(email: String) {
        val snapshot = financeRepository.loadSnapshot(email)
        wallets.clear()
        wallets.addAll(snapshot.wallets)
        transactions.clear()
        transactions.addAll(snapshot.transactions)
        targets.clear()
        targets.addAll(snapshot.targets)
        notifications.clear()
        notifications.addAll(snapshot.notifications)
        dailyBudgetLimit = snapshot.dailyBudgetLimit
        unassignedNetBalance = snapshot.unassignedNetBalance
        reminderEnabled = snapshot.reminderEnabled
        if (snapshot.reminderEnabled && DailyReminderScheduler.hasNotificationPermission(context)) {
            DailyReminderScheduler.scheduleDailyAt20(context)
        }
    }

    fun clearSessionState() {
        authRepository.logout()
        DailyReminderScheduler.cancel(context)
        currentUserName = DummyFinanceData.userName
        currentUserEmail = ""
        hasAppPin = false
        wallets.clear()
        transactions.clear()
        targets.clear()
        notifications.clear()
        latestScanResult = null
        dailyBudgetLimit = 0L
        unassignedNetBalance = 0L
        reminderEnabled = false
    }

    fun addNotification(emoji: String, title: String, message: String) {
        if (currentUserEmail.isBlank()) return
        notifications.add(
            0,
            AppNotification(
                id = "notif-${System.currentTimeMillis()}-${notifications.size}",
                emoji = emoji,
                title = title,
                message = message,
                timeLabel = "Baru saja",
                isRead = false
            )
        )
        financeRepository.saveNotifications(currentUserEmail, notifications)
    }

    fun persistTransactionsAndBalances() {
        if (currentUserEmail.isBlank()) return
        financeRepository.saveTransactions(currentUserEmail, transactions)
        financeRepository.saveWallets(currentUserEmail, wallets)
        financeRepository.saveBalancesAndBudget(currentUserEmail, dailyBudgetLimit, unassignedNetBalance)
    }

    fun applyBalanceDelta(walletName: String, delta: Long) {
        val idx = wallets.indexOfFirst { it.name == walletName }
        if (idx >= 0) {
            val w = wallets[idx]
            wallets[idx] = w.copy(balance = (w.balance + delta).coerceAtLeast(0L))
        } else {
            unassignedNetBalance += delta
        }
    }

    fun saveOrUpdateTransaction(tx: Transaction) {
        val persistedReceiptPath = if (tx.hasReceipt && !tx.receiptImagePath.isNullOrBlank()) {
            financeRepository.persistReceiptImage(tx.receiptImagePath) ?: tx.receiptImagePath
        } else {
            tx.receiptImagePath
        }
        val finalTx = tx.copy(receiptImagePath = persistedReceiptPath)

        val existingIdx = transactions.indexOfFirst { it.id == finalTx.id }
        if (existingIdx >= 0) {
            val oldTx = transactions[existingIdx]
            when (oldTx.type) {
                TransactionType.INCOME -> applyBalanceDelta(oldTx.walletName, -oldTx.amount)
                TransactionType.EXPENSE -> applyBalanceDelta(oldTx.walletName, oldTx.amount)
            }
            transactions[existingIdx] = finalTx
        } else {
            transactions.add(0, finalTx)
        }
        when (finalTx.type) {
            TransactionType.INCOME -> applyBalanceDelta(finalTx.walletName, finalTx.amount)
            TransactionType.EXPENSE -> applyBalanceDelta(finalTx.walletName, -finalTx.amount)
        }
        persistTransactionsAndBalances()

        if (dailyBudgetLimit > 0L && finalTx.type == TransactionType.EXPENSE) {
            val todaySpent = transactions
                .filter { it.type == TransactionType.EXPENSE && it.dateGroup.startsWith("Hari Ini") }
                .sumOf { it.amount }
            if (todaySpent >= dailyBudgetLimit) {
                addNotification(
                    emoji = "⚠️",
                    title = "Batas Pengeluaran Harian",
                    message = "Pengeluaran hari ini mencapai ${formatRupiah(todaySpent)} dari batas ${formatRupiah(dailyBudgetLimit)}."
                )
            }
        }
    }

    fun deleteTransaction(txId: String) {
        val tx = transactions.find { it.id == txId }
        if (tx != null) {
            transactions.remove(tx)
            when (tx.type) {
                TransactionType.INCOME -> applyBalanceDelta(tx.walletName, -tx.amount)
                TransactionType.EXPENSE -> applyBalanceDelta(tx.walletName, tx.amount)
            }
            persistTransactionsAndBalances()
            showMessage("Transaksi dihapus.")
        }
    }

    fun saveWallet(wallet: AccountWallet) {
        val idx = wallets.indexOfFirst { it.id == wallet.id }
        if (idx >= 0) {
            wallets[idx] = wallet
        } else {
            wallets.add(wallet)
        }
        if (currentUserEmail.isNotBlank()) {
            financeRepository.saveWallets(currentUserEmail, wallets)
        }
    }

    when (val destination = currentDestination) {
        is JejakRpDestination.Login -> {
            Scaffold(
                containerColor = SurfaceCream,
                snackbarHost = { SnackbarHost(hostState = snackbarHostState) }
            ) { innerPadding ->
                Box(modifier = Modifier.padding(innerPadding)) {
                    LoginScreen(
                        hasRegisteredAccount = authRepository.hasRegisteredAccount(),
                        onLoginSubmit = { email, password ->
                            when (val result = authRepository.login(email, password)) {
                                is AuthResult.Success -> {
                                    currentUserName = result.session.name
                                    currentUserEmail = result.session.email
                                    loadUserFinanceState(result.session.email)
                                    hasAppPin = authRepository.hasAppPin(result.session.email)
                                    deviceUnlockEnabled = authRepository.isDeviceLockEnabled(result.session.email)
                                    lastMainTab = MainTab.HOME
                                    currentDestination = if (hasAppPin) {
                                        JejakRpDestination.Main(MainTab.HOME)
                                    } else {
                                        JejakRpDestination.SetupPin(allowSkip = true)
                                    }
                                    null
                                }
                                is AuthResult.Error -> result.message
                            }
                        },
                        onNavigateToRegister = {
                            currentDestination = JejakRpDestination.Register
                        },
                        onForgotPasswordClick = {
                            currentDestination = JejakRpDestination.ForgotPassword
                        }
                    )
                }
            }
        }

        is JejakRpDestination.Register -> {
            BackHandler { currentDestination = JejakRpDestination.Login }
            RegisterScreen(
                onBackToLogin = {
                    currentDestination = JejakRpDestination.Login
                },
                onRegisterSubmit = { name, email, password, confirmPassword ->
                    when (val result = authRepository.register(name, email, password, confirmPassword)) {
                        is AuthResult.Success -> {
                            currentUserName = result.session.name
                            currentUserEmail = result.session.email
                            loadUserFinanceState(result.session.email)
                            hasAppPin = authRepository.hasAppPin(result.session.email)
                            deviceUnlockEnabled = authRepository.isDeviceLockEnabled(result.session.email)
                            lastMainTab = MainTab.HOME
                            currentDestination = JejakRpDestination.SetupPin(allowSkip = true)
                            showMessage("Akun dibuat! Pasang PIN keamanan atau lewati dulu.")
                            null
                        }
                        is AuthResult.Error -> result.message
                    }
                }
            )
        }

        is JejakRpDestination.ForgotPassword -> {
            BackHandler { currentDestination = JejakRpDestination.Login }
            ForgotPasswordScreen(
                onBackClick = { currentDestination = JejakRpDestination.Login },
                onResetPasswordSubmit = { email, newPassword, confirmPassword ->
                    when (val res = authRepository.resetPassword(email, newPassword, confirmPassword)) {
                        is AuthResult.Success -> null
                        is AuthResult.Error -> res.message
                    }
                }
            )
        }

        is JejakRpDestination.PinLock -> {
            PinLockScreen(
                userName = currentUserName,
                deviceUnlockAvailable = deviceLockSupported && deviceUnlockEnabled,
                onVerifyPin = { inputPin ->
                    authRepository.verifyAppPin(currentUserEmail, inputPin)
                },
                onUnlockSuccess = {
                    lastMainTab = MainTab.HOME
                    currentDestination = JejakRpDestination.Main(MainTab.HOME)
                },
                onForgotPinLogout = {
                    clearSessionState()
                    currentDestination = JejakRpDestination.Login
                    showMessage("Silakan masuk kembali dengan email dan kata sandi.")
                }
            )
        }

        is JejakRpDestination.SetupPin -> {
            BackHandler {
                if (destination.allowSkip) {
                    lastMainTab = MainTab.HOME
                    currentDestination = JejakRpDestination.Main(MainTab.HOME)
                } else {
                    currentDestination = JejakRpDestination.Profile
                }
            }
            PinSetupScreen(
                isUpdateMode = hasAppPin,
                allowSkip = destination.allowSkip,
                deviceLockSupported = deviceLockSupported,
                initialDeviceUnlockEnabled = deviceUnlockEnabled,
                onBackClick = {
                    currentDestination = JejakRpDestination.Profile
                },
                onSkipClick = {
                    lastMainTab = MainTab.HOME
                    currentDestination = JejakRpDestination.Main(MainTab.HOME)
                },
                onSavePin = { newPin, enableDeviceLock ->
                    authRepository.saveAppPin(currentUserEmail, newPin, enableDeviceLock)
                    hasAppPin = true
                    deviceUnlockEnabled = enableDeviceLock
                    if (destination.allowSkip) {
                        lastMainTab = MainTab.HOME
                        currentDestination = JejakRpDestination.Main(MainTab.HOME)
                    } else {
                        currentDestination = JejakRpDestination.Profile
                    }
                    showMessage("Kunci PIN aplikasi berhasil disimpan!")
                }
            )
        }

        is JejakRpDestination.Wallets -> {
            BackHandler { currentDestination = JejakRpDestination.Main(lastMainTab) }
            WalletsScreen(
                wallets = wallets,
                initialSelectedWalletId = destination.selectedWalletId,
                onBackClick = { currentDestination = JejakRpDestination.Main(lastMainTab) },
                onSaveWallet = ::saveWallet,
                onDeleteWallet = { id ->
                    wallets.removeAll { it.id == id }
                    if (currentUserEmail.isNotBlank()) {
                        financeRepository.saveWallets(currentUserEmail, wallets)
                    }
                },
                onShowMessage = ::showMessage
            )
        }

        is JejakRpDestination.Targets -> {
            BackHandler { currentDestination = JejakRpDestination.Main(lastMainTab) }
            TargetsScreen(
                targets = targets,
                onBackClick = { currentDestination = JejakRpDestination.Main(lastMainTab) },
                onAddContribution = { targetId, amount ->
                    val idx = targets.indexOfFirst { it.id == targetId }
                    if (idx >= 0) {
                        val t = targets[idx]
                        val wasComplete = t.currentAmount >= t.targetAmount
                        val updated = t.copy(currentAmount = t.currentAmount + amount)
                        targets[idx] = updated
                        if (currentUserEmail.isNotBlank()) {
                            financeRepository.saveTargets(currentUserEmail, targets)
                        }
                        if (!wasComplete && updated.currentAmount >= updated.targetAmount) {
                            addNotification(
                                emoji = "🎉",
                                title = "Target Tabungan Tercapai!",
                                message = "Selamat! Target \"${updated.title}\" sudah mencapai 100% (${formatRupiah(updated.targetAmount)})."
                            )
                        }
                    }
                },
                onCreateTarget = { newTarget ->
                    targets.add(0, newTarget)
                    if (currentUserEmail.isNotBlank()) {
                        financeRepository.saveTargets(currentUserEmail, targets)
                    }
                },
                onEditTarget = { updatedTarget ->
                    val idx = targets.indexOfFirst { it.id == updatedTarget.id }
                    if (idx >= 0) {
                        targets[idx] = updatedTarget
                        if (currentUserEmail.isNotBlank()) {
                            financeRepository.saveTargets(currentUserEmail, targets)
                        }
                    }
                },
                onDeleteTarget = { id ->
                    targets.removeAll { it.id == id }
                    if (currentUserEmail.isNotBlank()) {
                        financeRepository.saveTargets(currentUserEmail, targets)
                    }
                    showMessage("Target tabungan dihapus.")
                },
                onShowMessage = ::showMessage
            )
        }

        is JejakRpDestination.Notifications -> {
            BackHandler { currentDestination = JejakRpDestination.Main(lastMainTab) }
            NotificationsScreen(
                notifications = notifications,
                onBackClick = { currentDestination = JejakRpDestination.Main(lastMainTab) },
                onMarkAllRead = {
                    for (i in notifications.indices) {
                        notifications[i] = notifications[i].copy(isRead = true)
                    }
                    if (currentUserEmail.isNotBlank()) {
                        financeRepository.saveNotifications(currentUserEmail, notifications)
                    }
                    showMessage("Semua notifikasi ditandai sudah dibaca.")
                },
                onToggleRead = { id ->
                    val idx = notifications.indexOfFirst { it.id == id }
                    if (idx >= 0) {
                        notifications[idx] = notifications[idx].copy(isRead = !notifications[idx].isRead)
                        if (currentUserEmail.isNotBlank()) {
                            financeRepository.saveNotifications(currentUserEmail, notifications)
                        }
                    }
                }
            )
        }

        is JejakRpDestination.Profile -> {
            BackHandler { currentDestination = JejakRpDestination.Main(lastMainTab) }
            ProfileScreen(
                userName = currentUserName,
                userEmail = currentUserEmail,
                walletCount = wallets.size,
                transactionCount = transactions.size,
                targetCount = targets.size,
                hasAppPin = hasAppPin,
                deviceLockSupported = deviceLockSupported,
                deviceUnlockEnabled = deviceUnlockEnabled,
                reminderEnabled = reminderEnabled,
                onBackClick = { currentDestination = JejakRpDestination.Main(lastMainTab) },
                onOpenWallets = { currentDestination = JejakRpDestination.Wallets() },
                onOpenTargets = { currentDestination = JejakRpDestination.Targets },
                onOpenNotifications = { currentDestination = JejakRpDestination.Notifications },
                onSetupOrChangePin = {
                    currentDestination = JejakRpDestination.SetupPin(allowSkip = false)
                },
                onToggleDeviceUnlock = { enabled ->
                    deviceUnlockEnabled = enabled
                    authRepository.setDeviceLockEnabled(currentUserEmail, enabled)
                    showMessage(
                        if (enabled) "Buka cepat pakai Kunci HP / Sidik Jari diaktifkan."
                        else "Kunci HP dinonaktifkan. Hanya PIN aplikasi yang aktif."
                    )
                },
                onDisablePin = {
                    authRepository.clearAppPin(currentUserEmail)
                    hasAppPin = false
                    deviceUnlockEnabled = false
                    showMessage("Kunci PIN aplikasi dimatikan.")
                },
                onLockAppNow = {
                    currentDestination = JejakRpDestination.PinLock
                },
                onToggleReminder = { enabled ->
                    reminderEnabled = enabled
                    if (currentUserEmail.isNotBlank()) {
                        financeRepository.saveReminderEnabled(currentUserEmail, enabled)
                    }
                    if (enabled) {
                        DailyReminderScheduler.scheduleDailyAt20(context)
                        showMessage("Pengingat harian pukul 20:00 diaktifkan.")
                    } else {
                        DailyReminderScheduler.cancel(context)
                        showMessage("Pengingat harian dimatikan.")
                    }
                },
                onLogoutClick = {
                    clearSessionState()
                    currentDestination = JejakRpDestination.Login
                    showMessage("Anda telah keluar dari akun.")
                }
            )
        }

        is JejakRpDestination.CameraScan -> {
            BackHandler {
                currentDestination = if (destination.returnToAddTransaction) {
                    JejakRpDestination.AddTransaction(startWithScan = true)
                } else {
                    JejakRpDestination.Main(MainTab.SCAN)
                }
            }
            CameraCaptureScreen(
                onBackClick = {
                    currentDestination = if (destination.returnToAddTransaction) {
                        JejakRpDestination.AddTransaction(startWithScan = true)
                    } else {
                        JejakRpDestination.Main(MainTab.SCAN)
                    }
                },
                onScanCompleted = { result ->
                    latestScanResult = result
                    if (destination.returnToAddTransaction) {
                        currentDestination = JejakRpDestination.AddTransaction(startWithScan = true)
                    } else {
                        lastMainTab = MainTab.SCAN
                        currentDestination = JejakRpDestination.Main(MainTab.SCAN)
                    }
                    showMessage("Struk ${result.merchantName} berhasil dipindai offline!")
                },
                onShowMessage = ::showMessage
            )
        }

        is JejakRpDestination.AddTransaction -> {
            BackHandler {
                currentDestination = JejakRpDestination.Main(lastMainTab)
            }
            val editingTx = destination.editingTransactionId?.let { id ->
                transactions.find { it.id == id }
            }
            AddTransactionScreen(
                wallets = wallets,
                initialScanMode = destination.startWithScan,
                initialType = destination.initialType,
                editingTransaction = editingTx,
                scannedResult = if (destination.startWithScan) latestScanResult else null,
                onBackClick = {
                    currentDestination = JejakRpDestination.Main(lastMainTab)
                },
                onProfileClick = {
                    currentDestination = JejakRpDestination.Profile
                },
                onOpenCameraScan = {
                    currentDestination = JejakRpDestination.CameraScan(returnToAddTransaction = true)
                },
                onSaveTransaction = { tx, _, navigateBack ->
                    saveOrUpdateTransaction(tx)
                    if (navigateBack) {
                        lastMainTab = MainTab.TRANSACTIONS
                        currentDestination = JejakRpDestination.Main(MainTab.TRANSACTIONS)
                        showMessage(if (editingTx != null) "Transaksi diperbarui." else "Transaksi berhasil disimpan.")
                    }
                },
                onShowMessage = ::showMessage
            )
        }

        is JejakRpDestination.Main -> {
            if (destination.tab != MainTab.HOME) {
                BackHandler {
                    lastMainTab = MainTab.HOME
                    currentDestination = JejakRpDestination.Main(MainTab.HOME)
                }
            }

            Scaffold(
                containerColor = SurfaceCream,
                snackbarHost = { SnackbarHost(hostState = snackbarHostState) },
                topBar = {
                    Box(modifier = Modifier.statusBarsPadding()) {
                        JejakRpTopBar(
                            title = destination.tab.title,
                            onProfileClick = {
                                currentDestination = JejakRpDestination.Profile
                            }
                        )
                    }
                },
                bottomBar = {
                    JejakRpBottomBar(
                        currentTab = destination.tab,
                        onTabSelected = { tab ->
                            lastMainTab = tab
                            currentDestination = JejakRpDestination.Main(tab)
                        },
                        onQuickAddClick = {
                            currentDestination = JejakRpDestination.AddTransaction(startWithScan = false)
                        }
                    )
                }
            ) { innerPadding ->
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(innerPadding)
                ) {
                    when (destination.tab) {
                        MainTab.HOME -> HomeScreen(
                            userName = currentUserName,
                            hasUnreadNotifications = notifications.any { !it.isRead },
                            totalBalance = (wallets.sumOf { it.balance } + unassignedNetBalance).coerceAtLeast(0L),
                            dailyBudgetLimit = dailyBudgetLimit,
                            wallets = wallets,
                            transactions = transactions,
                            onExpenseClick = {
                                currentDestination = JejakRpDestination.AddTransaction(
                                    startWithScan = false,
                                    initialType = TransactionType.EXPENSE
                                )
                            },
                            onIncomeClick = {
                                currentDestination = JejakRpDestination.AddTransaction(
                                    startWithScan = false,
                                    initialType = TransactionType.INCOME
                                )
                            },
                            onTargetsClick = {
                                currentDestination = JejakRpDestination.Targets
                            },
                            onNotificationsClick = {
                                currentDestination = JejakRpDestination.Notifications
                            },
                            onManageWalletsClick = { selectedId ->
                                currentDestination = JejakRpDestination.Wallets(selectedId)
                            },
                            onUpdateDailyBudget = { newLimit ->
                                dailyBudgetLimit = newLimit
                                if (currentUserEmail.isNotBlank()) {
                                    financeRepository.saveBalancesAndBudget(
                                        currentUserEmail,
                                        dailyBudgetLimit,
                                        unassignedNetBalance
                                    )
                                }
                                showMessage(
                                    if (newLimit > 0L) "Batas pengeluaran harian diperbarui."
                                    else "Batas pengeluaran harian dinonaktifkan."
                                )
                            },
                            onViewAllTransactions = {
                                lastMainTab = MainTab.TRANSACTIONS
                                currentDestination = JejakRpDestination.Main(MainTab.TRANSACTIONS)
                            },
                            onViewReport = {
                                lastMainTab = MainTab.REPORT
                                currentDestination = JejakRpDestination.Main(MainTab.REPORT)
                            }
                        )

                        MainTab.SCAN -> ScanReceiptScreen(
                            defaultWalletName = wallets.firstOrNull()?.name ?: "Dompet Harian",
                            scanResult = latestScanResult,
                            onScanResultUpdated = { latestScanResult = it },
                            onOpenCameraScan = {
                                currentDestination = JejakRpDestination.CameraScan(returnToAddTransaction = false)
                            },
                            onSaveScannedItems = { scannedList ->
                                scannedList.reversed().forEach { saveOrUpdateTransaction(it) }
                                lastMainTab = MainTab.TRANSACTIONS
                                currentDestination = JejakRpDestination.Main(MainTab.TRANSACTIONS)
                                showMessage("${scannedList.size} item dari struk berhasil disimpan.")
                            },
                            onOpenManualAdd = {
                                currentDestination = JejakRpDestination.AddTransaction(startWithScan = true)
                            },
                            onShowMessage = ::showMessage
                        )

                        MainTab.TRANSACTIONS -> TransactionsScreen(
                            transactions = transactions,
                            onEditTransaction = { tx ->
                                currentDestination = JejakRpDestination.AddTransaction(
                                    editingTransactionId = tx.id
                                )
                            },
                            onDeleteTransaction = ::deleteTransaction,
                            onShowMessage = ::showMessage
                        )

                        MainTab.REPORT -> ReportScreen(
                            wallets = wallets,
                            transactions = transactions,
                            onShowMessage = ::showMessage
                        )
                    }
                }
            }
        }
    }
}
