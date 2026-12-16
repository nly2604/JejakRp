package com.jejakrp.app.navigation

import android.os.SystemClock
import androidx.activity.compose.BackHandler
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.consumeWindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import androidx.lifecycle.compose.LocalLifecycleOwner
import com.jejakrp.app.data.auth.AuthResult
import com.jejakrp.app.data.auth.DeviceLockHelper
import com.jejakrp.app.data.auth.LocalAuthRepository
import com.jejakrp.app.data.auth.UserSession
import com.jejakrp.app.data.dummy.DummyFinanceData
import com.jejakrp.app.data.model.AccountWallet
import com.jejakrp.app.data.model.AppNotification
import com.jejakrp.app.data.model.CustomCategory
import com.jejakrp.app.data.model.TargetContribution
import com.jejakrp.app.data.model.Transaction
import com.jejakrp.app.data.model.TransactionEditBalanceResult
import com.jejakrp.app.data.model.TransactionType
import com.jejakrp.app.data.model.calculateRefundableByWallet
import com.jejakrp.app.data.model.computeTransactionEditBalanceDeltas
import com.jejakrp.app.data.notification.DailyReminderScheduler
import com.jejakrp.app.data.storage.FinanceRepository
import com.jejakrp.app.ui.util.DateTimeUtils
import com.jejakrp.app.ui.util.formatRupiah
import com.jejakrp.app.ui.components.JejakRpBottomBar
import com.jejakrp.app.ui.components.JejakRpTopBar
import com.jejakrp.app.ui.screens.AddTransactionScreen
import com.jejakrp.app.ui.screens.ForgotPasswordScreen
import com.jejakrp.app.ui.screens.HomeScreen
import com.jejakrp.app.ui.screens.LoginScreen
import com.jejakrp.app.ui.screens.NotificationsScreen
import com.jejakrp.app.ui.screens.PinLockScreen
import com.jejakrp.app.ui.screens.PinSetupScreen
import com.jejakrp.app.ui.screens.ProfileScreen
import com.jejakrp.app.ui.screens.RegisterScreen
import com.jejakrp.app.ui.screens.ReportScreen
import com.jejakrp.app.ui.screens.TargetsScreen
import com.jejakrp.app.ui.screens.TransactionsScreen
import com.jejakrp.app.ui.screens.WalletsScreen
import com.jejakrp.app.ui.theme.JejakRpUiStyle
import com.jejakrp.app.ui.theme.SurfaceCream
import kotlinx.coroutines.launch

private const val AUTO_LOCK_BACKGROUND_THRESHOLD_MS = 10L * 60L * 1000L

@Composable
fun JejakRpNavHost(
    currentUiStyle: JejakRpUiStyle = JejakRpUiStyle.SOFT,
    onChangeUiStyle: (JejakRpUiStyle) -> Unit = {}
) {
    val context = LocalContext.current
    val authRepository = remember(context) { LocalAuthRepository(context.applicationContext) }
    val financeRepository = remember(context) { FinanceRepository(context.applicationContext) }
    val initialSession = remember(authRepository) { authRepository.getActiveSession() }
    val initialHasPin = remember(authRepository, initialSession) {
        initialSession != null && authRepository.hasAppPin(initialSession.username)
    }
    val initialSnapshot = remember(financeRepository, initialSession) {
        initialSession?.let { financeRepository.loadSnapshot(it.username) }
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
    var currentUsername by remember { mutableStateOf(initialSession?.username ?: "") }
    var currentUserAvatar by remember {
        mutableStateOf(initialSession?.avatarEmoji ?: UserSession.DEFAULT_AVATAR_EMOJI)
    }
    var hasAppPin by remember { mutableStateOf(initialHasPin) }
    var deviceUnlockEnabled by remember {
        mutableStateOf(initialSession?.let { authRepository.isDeviceLockEnabled(it.username) } ?: true)
    }
    val fingerprintSupported = remember(context) { DeviceLockHelper.isFingerprintAvailable(context) }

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
    val customCategories = remember {
        mutableStateListOf(*(initialSnapshot?.customCategories ?: emptyList()).toTypedArray())
    }
    var dailyBudgetLimit by remember { mutableStateOf(initialSnapshot?.dailyBudgetLimit ?: 0L) }
    var unassignedNetBalance by remember { mutableStateOf(initialSnapshot?.unassignedNetBalance ?: 0L) }
    var reminderEnabled by remember { mutableStateOf(initialSnapshot?.reminderEnabled ?: false) }

    LaunchedEffect(initialSession?.username, reminderEnabled) {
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

    fun loadUserFinanceState(username: String) {
        val snapshot = financeRepository.loadSnapshot(username)
        wallets.clear()
        wallets.addAll(snapshot.wallets)
        transactions.clear()
        transactions.addAll(snapshot.transactions)
        targets.clear()
        targets.addAll(snapshot.targets)
        notifications.clear()
        notifications.addAll(snapshot.notifications)
        customCategories.clear()
        customCategories.addAll(snapshot.customCategories)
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
        currentUsername = ""
        currentUserAvatar = UserSession.DEFAULT_AVATAR_EMOJI
        hasAppPin = false
        wallets.clear()
        transactions.clear()
        targets.clear()
        notifications.clear()
        customCategories.clear()
        dailyBudgetLimit = 0L
        unassignedNetBalance = 0L
        reminderEnabled = false
    }

    fun addNotification(emoji: String, title: String, message: String) {
        if (currentUsername.isBlank()) return
        notifications.add(
            0,
            AppNotification(
                id = "notif-${System.currentTimeMillis()}-${notifications.size}",
                emoji = emoji,
                title = title,
                message = message,
                timeLabel = DateTimeUtils.formatTimeLabel(System.currentTimeMillis()),
                isRead = false
            )
        )
        financeRepository.saveNotifications(currentUsername, notifications)
    }

    fun persistTransactionsAndBalances() {
        if (currentUsername.isBlank()) return
        financeRepository.saveTransactions(currentUsername, transactions)
        financeRepository.saveWallets(currentUsername, wallets)
        financeRepository.saveBalancesAndBudget(currentUsername, dailyBudgetLimit, unassignedNetBalance)
    }

    LaunchedEffect(currentUsername, wallets.size, unassignedNetBalance) {
        if (currentUsername.isNotBlank() && unassignedNetBalance != 0L && wallets.isNotEmpty()) {
            val targetIdx = wallets.indexOfFirst { it.name.equals("Dompet Harian", ignoreCase = true) }
                .takeIf { it >= 0 } ?: 0
            val receiver = wallets[targetIdx]
            wallets[targetIdx] = receiver.copy(balance = receiver.balance + unassignedNetBalance)
            for (i in transactions.indices) {
                if (transactions[i].walletName == "Dompet Harian") {
                    transactions[i] = transactions[i].copy(walletName = receiver.name)
                }
            }
            unassignedNetBalance = 0L
            persistTransactionsAndBalances()
        }
    }

    fun walletBalanceForName(walletName: String): Long? {
        val w = wallets.find { it.name == walletName }
        return when {
            w != null -> w.balance
            walletName == "Dompet Harian" -> unassignedNetBalance
            else -> null
        }
    }

    fun applyBalanceDelta(walletName: String, delta: Long) {
        val idx = wallets.indexOfFirst { it.name == walletName }
        if (idx >= 0) {
            val w = wallets[idx]
            wallets[idx] = w.copy(balance = w.balance + delta)
        } else if (walletName == "Dompet Harian") {
            unassignedNetBalance += delta
        }
    }

    fun saveOrUpdateTransaction(tx: Transaction): Boolean {
        val existingIdx = transactions.indexOfFirst { it.id == tx.id }
        val prevTodaySpent = if (dailyBudgetLimit > 0L && tx.type == TransactionType.EXPENSE && DateTimeUtils.isToday(tx.createdAtMillis)) {
            transactions
                .filter { it.type == TransactionType.EXPENSE && DateTimeUtils.isToday(it.createdAtMillis) }
                .sumOf { it.amount }
        } else 0L

        if (existingIdx >= 0) {
            val oldTx = transactions[existingIdx]
            val balanceMap = buildMap {
                wallets.forEach { put(it.name, it.balance) }
                if (!containsKey("Dompet Harian") && oldTx.walletName == "Dompet Harian") {
                    put("Dompet Harian", unassignedNetBalance)
                }
            }
            when (val editResult = computeTransactionEditBalanceDeltas(oldTx, tx, balanceMap)) {
                is TransactionEditBalanceResult.Invalid -> {
                    showMessage(editResult.message)
                    return false
                }
                is TransactionEditBalanceResult.Valid -> {
                    transactions[existingIdx] = tx
                    editResult.balanceDeltas.forEach { (walletName, delta) ->
                        applyBalanceDelta(walletName, delta)
                    }
                }
            }
        } else {
            if (tx.type == TransactionType.TRANSFER && tx.walletName.isNotBlank()) {
                val currentBal = walletBalanceForName(tx.walletName)
                if (currentBal != null && currentBal - tx.amount < 0L) {
                    showMessage("Saldo kantong \"${tx.walletName}\" tidak mencukupi.")
                    return false
                }
            }
            transactions.add(0, tx)
            when (tx.type) {
                TransactionType.INCOME -> applyBalanceDelta(tx.walletName, tx.amount)
                TransactionType.EXPENSE -> applyBalanceDelta(tx.walletName, -tx.amount)
                TransactionType.TRANSFER -> {
                    if (tx.walletName.isNotBlank()) {
                        applyBalanceDelta(tx.walletName, -tx.amount)
                    }
                    if (!tx.destinationWalletName.isNullOrBlank()) {
                        applyBalanceDelta(tx.destinationWalletName, tx.amount)
                    }
                }
            }
        }
        transactions.sortByDescending { it.createdAtMillis }
        persistTransactionsAndBalances()

        if (dailyBudgetLimit > 0L && tx.type == TransactionType.EXPENSE && DateTimeUtils.isToday(tx.createdAtMillis)) {
            val todaySpent = transactions
                .filter { it.type == TransactionType.EXPENSE && DateTimeUtils.isToday(it.createdAtMillis) }
                .sumOf { it.amount }
            if (prevTodaySpent < dailyBudgetLimit && todaySpent >= dailyBudgetLimit) {
                addNotification(
                    emoji = "⚠️",
                    title = "Batas Pengeluaran Harian",
                    message = "Pengeluaran hari ini mencapai ${formatRupiah(todaySpent)} dari batas ${formatRupiah(dailyBudgetLimit)}."
                )
            }
        }
        return true
    }

    fun deleteTransaction(txId: String) {
        val tx = transactions.find { it.id == txId }
        if (tx != null) {
            if (tx.type == TransactionType.TRANSFER && !tx.destinationWalletName.isNullOrBlank()) {
                val destBal = walletBalanceForName(tx.destinationWalletName)
                if (destBal != null && destBal < tx.amount) {
                    showMessage("Tidak dapat menghapus pemindahan saldo karena saldo di \"${tx.destinationWalletName}\" (${formatRupiah(destBal)}) sudah terpakai sebagian.")
                    return
                }
            }
            transactions.remove(tx)
            when (tx.type) {
                TransactionType.INCOME -> applyBalanceDelta(tx.walletName, -tx.amount)
                TransactionType.EXPENSE -> applyBalanceDelta(tx.walletName, tx.amount)
                TransactionType.TRANSFER -> {
                    val isTargetWithdrawal = tx.targetId != null && !tx.destinationWalletName.isNullOrBlank()
                    if (isTargetWithdrawal) {
                        applyBalanceDelta(tx.destinationWalletName!!, -tx.amount)
                        val targetIdx = targets.indexOfFirst { it.id == tx.targetId }
                        if (targetIdx >= 0) {
                            val t = targets[targetIdx]
                            targets[targetIdx] = t.copy(
                                currentAmount = t.currentAmount + tx.amount,
                                contributions = if (tx.targetContributionId != null) {
                                    t.contributions.filterNot { it.id == tx.targetContributionId }
                                } else {
                                    t.contributions
                                }
                            )
                            if (currentUsername.isNotBlank()) {
                                financeRepository.saveTargets(currentUsername, targets)
                            }
                        }
                    } else {
                        if (tx.walletName.isNotBlank()) {
                            applyBalanceDelta(tx.walletName, tx.amount)
                        }
                        if (!tx.destinationWalletName.isNullOrBlank()) {
                            applyBalanceDelta(tx.destinationWalletName, -tx.amount)
                        } else {
                            val targetIdx = tx.targetId?.let { targetId ->
                                targets.indexOfFirst { it.id == targetId }
                            } ?: -1
                            if (targetIdx >= 0) {
                                val t = targets[targetIdx]
                                targets[targetIdx] = t.copy(
                                    currentAmount = (t.currentAmount - tx.amount).coerceAtLeast(0L),
                                    contributions = if (tx.targetContributionId != null) {
                                        t.contributions.filterNot { it.id == tx.targetContributionId }
                                    } else {
                                        t.contributions
                                    }
                                )
                                if (currentUsername.isNotBlank()) {
                                    financeRepository.saveTargets(currentUsername, targets)
                                }
                            }
                        }
                    }
                }
            }
            persistTransactionsAndBalances()
            showMessage("Transaksi dihapus.")
        }
    }

    fun saveWallet(wallet: AccountWallet) {
        val idx = wallets.indexOfFirst { it.id == wallet.id }
        if (idx >= 0) {
            val existing = wallets[idx]
            if (existing.name != wallet.name) {
                var txRenamed = false
                for (i in transactions.indices) {
                    val tx = transactions[i]
                    val newSrc = if (tx.walletName == existing.name) wallet.name else tx.walletName
                    val newDest = if (tx.destinationWalletName == existing.name) wallet.name else tx.destinationWalletName
                    if (newSrc != tx.walletName || newDest != tx.destinationWalletName) {
                        transactions[i] = tx.copy(walletName = newSrc, destinationWalletName = newDest)
                        txRenamed = true
                    }
                }
                var targetRenamed = false
                for (i in targets.indices) {
                    val t = targets[i]
                    if (t.contributions.any { it.sourceWalletName == existing.name }) {
                        targets[i] = t.copy(
                            contributions = t.contributions.map { c ->
                                if (c.sourceWalletName == existing.name) {
                                    c.copy(sourceWalletName = wallet.name)
                                } else c
                            }
                        )
                        targetRenamed = true
                    }
                }
                if (txRenamed && currentUsername.isNotBlank()) {
                    financeRepository.saveTransactions(currentUsername, transactions)
                }
                if (targetRenamed && currentUsername.isNotBlank()) {
                    financeRepository.saveTargets(currentUsername, targets)
                }
            }

            val balanceDelta = wallet.balance - existing.balance
            wallets[idx] = wallet.copy(balance = existing.balance)
            if (balanceDelta != 0L) {
                val nowMillis = System.currentTimeMillis()
                val isIncrease = balanceDelta > 0L
                saveOrUpdateTransaction(
                    Transaction(
                        id = "tx-adj-$nowMillis",
                        title = "Penyesuaian Saldo ${wallet.name}",
                        amount = kotlin.math.abs(balanceDelta),
                        type = if (isIncrease) TransactionType.INCOME else TransactionType.EXPENSE,
                        categoryId = if (isIncrease) "other_in" else "other",
                        categoryName = "Penyesuaian Saldo",
                        emoji = wallet.badgeText,
                        walletName = wallet.name,
                        dateGroup = DateTimeUtils.formatRelativeDateLabel(nowMillis),
                        timeLabel = DateTimeUtils.formatTimeLabel(nowMillis),
                        note = "Saldo kantong diubah dari ${formatRupiah(existing.balance)} menjadi ${formatRupiah(wallet.balance)}",
                        createdAtMillis = nowMillis
                    )
                )
            } else if (currentUsername.isNotBlank()) {
                financeRepository.saveWallets(currentUsername, wallets)
            }
        } else {
            val isFirstWallet = wallets.isEmpty()
            val legacyBalanceToMigrate = if (isFirstWallet && unassignedNetBalance > 0L) unassignedNetBalance else 0L
            if (isFirstWallet && unassignedNetBalance != 0L) {
                for (i in transactions.indices) {
                    if (transactions[i].walletName == "Dompet Harian") {
                        transactions[i] = transactions[i].copy(walletName = wallet.name)
                    }
                }
                unassignedNetBalance = 0L
            }
            if (wallet.balance > 0L) {
                val nowMillis = System.currentTimeMillis()
                wallets.add(wallet.copy(balance = legacyBalanceToMigrate))
                saveOrUpdateTransaction(
                    Transaction(
                        id = "tx-init-$nowMillis",
                        title = "Saldo Awal ${wallet.name}",
                        amount = wallet.balance,
                        type = TransactionType.INCOME,
                        categoryId = "other_in",
                        categoryName = "Saldo Awal",
                        emoji = wallet.badgeText,
                        walletName = wallet.name,
                        dateGroup = DateTimeUtils.formatRelativeDateLabel(nowMillis),
                        timeLabel = DateTimeUtils.formatTimeLabel(nowMillis),
                        note = "Saldo awal kantong ${wallet.name}",
                        createdAtMillis = nowMillis
                    )
                )
            } else {
                wallets.add(wallet.copy(balance = legacyBalanceToMigrate))
                if (currentUsername.isNotBlank()) {
                    persistTransactionsAndBalances()
                }
            }
        }
    }

    fun transferBetweenWallets(
        sourceWalletId: String,
        destinationWalletId: String,
        amount: Long
    ): Boolean {
        val source = wallets.find { it.id == sourceWalletId } ?: return false
        val destination = wallets.find { it.id == destinationWalletId } ?: return false
        if (source.id == destination.id) {
            showMessage("Kantong tujuan harus berbeda dari kantong asal.")
            return false
        }
        if (amount <= 0L) {
            showMessage("Nominal pemindahan harus lebih dari Rp 0.")
            return false
        }
        if (amount > source.balance) {
            showMessage("Saldo kantong \"${source.name}\" (${formatRupiah(source.balance)}) tidak mencukupi.")
            return false
        }
        val nowMillis = System.currentTimeMillis()
        val ok = saveOrUpdateTransaction(
            Transaction(
                id = "tx-wt-$nowMillis",
                title = "Pindah ke ${destination.name}",
                amount = amount,
                type = TransactionType.TRANSFER,
                categoryId = "wallet_transfer",
                categoryName = "Pemindahan Saldo",
                emoji = "🔄",
                walletName = source.name,
                destinationWalletName = destination.name,
                dateGroup = DateTimeUtils.formatRelativeDateLabel(nowMillis),
                timeLabel = DateTimeUtils.formatTimeLabel(nowMillis),
                note = "Pemindahan saldo dari ${source.name} ke ${destination.name}",
                createdAtMillis = nowMillis
            )
        )
        if (ok) {
            showMessage("Berhasil memindahkan ${formatRupiah(amount)} dari ${source.name} ke ${destination.name}.")
        }
        return ok
    }

    val lifecycleOwner = LocalLifecycleOwner.current
    var backgroundedAtElapsedMs by remember { mutableStateOf<Long?>(null) }
    val latestUsername by rememberUpdatedState(currentUsername)
    val latestHasPin by rememberUpdatedState(hasAppPin)
    val latestDestination by rememberUpdatedState(currentDestination)

    DisposableEffect(lifecycleOwner) {
        val observer = LifecycleEventObserver { _, event ->
            when (event) {
                Lifecycle.Event.ON_STOP -> {
                    backgroundedAtElapsedMs = SystemClock.elapsedRealtime()
                }
                Lifecycle.Event.ON_START -> {
                    val stoppedAt = backgroundedAtElapsedMs
                    backgroundedAtElapsedMs = null
                    if (stoppedAt != null &&
                        latestUsername.isNotBlank() &&
                        latestHasPin &&
                        latestDestination != JejakRpDestination.Login &&
                        latestDestination != JejakRpDestination.Register &&
                        latestDestination != JejakRpDestination.ForgotPassword &&
                        latestDestination != JejakRpDestination.PinLock
                    ) {
                        val awayDurationMs = SystemClock.elapsedRealtime() - stoppedAt
                        if (awayDurationMs > AUTO_LOCK_BACKGROUND_THRESHOLD_MS) {
                            currentDestination = JejakRpDestination.PinLock
                        }
                    }
                }
                else -> Unit
            }
        }
        lifecycleOwner.lifecycle.addObserver(observer)
        onDispose {
            lifecycleOwner.lifecycle.removeObserver(observer)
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
                        onLoginSubmit = { username, password ->
                            when (val result = authRepository.login(username, password)) {
                                is AuthResult.Success -> {
                                    currentUserName = result.session.name
                                    currentUsername = result.session.username
                                    currentUserAvatar = result.session.avatarEmoji
                                    loadUserFinanceState(result.session.username)
                                    hasAppPin = authRepository.hasAppPin(result.session.username)
                                    deviceUnlockEnabled = authRepository.isDeviceLockEnabled(result.session.username)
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
                onRegisterSubmit = { username, password, confirmPassword ->
                    when (val result = authRepository.register(username, password, confirmPassword)) {
                        is AuthResult.Success -> {
                            currentUserName = result.session.name
                            currentUsername = result.session.username
                            currentUserAvatar = result.session.avatarEmoji
                            loadUserFinanceState(result.session.username)
                            hasAppPin = authRepository.hasAppPin(result.session.username)
                            deviceUnlockEnabled = authRepository.isDeviceLockEnabled(result.session.username)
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
                deviceLockSupported = fingerprintSupported,
                isUsernameRegistered = { username -> authRepository.isUsernameRegistered(username) },
                hasAppPinForUsername = { username -> authRepository.hasAppPin(username) },
                getPinLockoutRemainingSeconds = { username ->
                    authRepository.getPinLockoutRemainingSeconds(username)
                },
                onVerifyAppPinForUsername = { username, pin ->
                    authRepository.recordPinVerificationAttempt(username, pin)
                },
                onBackClick = { currentDestination = JejakRpDestination.Login },
                onResetPasswordSubmit = { username, newPassword, confirmPassword ->
                    when (val res = authRepository.resetPassword(username, newPassword, confirmPassword)) {
                        is AuthResult.Success -> null
                        is AuthResult.Error -> res.message
                    }
                }
            )
        }

        is JejakRpDestination.PinLock -> {
            PinLockScreen(
                userName = currentUserName,
                fingerprintAvailable = fingerprintSupported && deviceUnlockEnabled,
                initialLockoutSeconds = authRepository.getPinLockoutRemainingSeconds(currentUsername),
                onVerifyPin = { inputPin ->
                    authRepository.recordPinVerificationAttempt(currentUsername, inputPin)
                },
                onUnlockSuccess = {
                    authRepository.resetPinFailures(currentUsername)
                    currentDestination = JejakRpDestination.Main(lastMainTab)
                },
                onForgotPinLogout = {
                    clearSessionState()
                    currentDestination = JejakRpDestination.Login
                    showMessage("Silakan masuk kembali dengan nama pengguna dan kata sandi.")
                }
            )
        }

        is JejakRpDestination.SetupPin -> {
            BackHandler {
                if (destination.allowSkip) {
                    lastMainTab = MainTab.HOME
                    currentDestination = JejakRpDestination.Main(MainTab.HOME)
                } else {
                    lastMainTab = MainTab.PROFILE
                    currentDestination = JejakRpDestination.Main(MainTab.PROFILE)
                }
            }
            PinSetupScreen(
                isUpdateMode = hasAppPin,
                allowSkip = destination.allowSkip,
                initialLockoutSeconds = if (hasAppPin) {
                    authRepository.getPinLockoutRemainingSeconds(currentUsername)
                } else {
                    0L
                },
                onVerifyOldPin = { oldPin ->
                    authRepository.recordPinVerificationAttempt(currentUsername, oldPin)
                },
                onBackClick = {
                    lastMainTab = MainTab.PROFILE
                    currentDestination = JejakRpDestination.Main(MainTab.PROFILE)
                },
                onSkipClick = {
                    lastMainTab = MainTab.HOME
                    currentDestination = JejakRpDestination.Main(MainTab.HOME)
                },
                onSavePin = { newPin ->
                    val keepFingerprint = deviceUnlockEnabled && fingerprintSupported
                    authRepository.saveAppPin(currentUsername, newPin, keepFingerprint)
                    hasAppPin = true
                    deviceUnlockEnabled = keepFingerprint
                    if (destination.allowSkip) {
                        lastMainTab = MainTab.HOME
                        currentDestination = JejakRpDestination.Main(MainTab.HOME)
                    } else {
                        lastMainTab = MainTab.PROFILE
                        currentDestination = JejakRpDestination.Main(MainTab.PROFILE)
                    }
                    showMessage("Kunci PIN aplikasi berhasil disimpan!")
                }
            )
        }

        is JejakRpDestination.Wallets -> {
            BackHandler { currentDestination = JejakRpDestination.Main(lastMainTab) }
            WalletsScreen(
                wallets = wallets.toList(),
                initialSelectedWalletId = destination.selectedWalletId,
                onBackClick = { currentDestination = JejakRpDestination.Main(lastMainTab) },
                onSaveWallet = ::saveWallet,
                onTransferBetweenWallets = ::transferBetweenWallets,
                onDeleteWallet = { id ->
                    val targetWallet = wallets.find { it.id == id }
                    if (targetWallet != null && targetWallet.balance != 0L) {
                        showMessage("Kantong \"${targetWallet.name}\" memiliki saldo ${formatRupiah(targetWallet.balance)}. Jadikan saldo Rp 0 terlebih dahulu sebelum menghapus.")
                    } else {
                        wallets.removeAll { it.id == id }
                        if (currentUsername.isNotBlank()) {
                            financeRepository.saveWallets(currentUsername, wallets)
                        }
                    }
                },
                onShowMessage = ::showMessage
            )
        }

        is JejakRpDestination.Targets -> {
            BackHandler { currentDestination = JejakRpDestination.Main(lastMainTab) }
            TargetsScreen(
                targets = targets.toList(),
                wallets = wallets.toList(),
                onBackClick = { currentDestination = JejakRpDestination.Main(lastMainTab) },
                onAddContribution = { targetId, amount, sourceWalletName ->
                    val idx = targets.indexOfFirst { it.id == targetId }
                    if (idx >= 0) {
                        val t = targets[idx]
                        val nowMillis = System.currentTimeMillis()
                        val contribution = TargetContribution(
                            id = "tc-$nowMillis",
                            amount = amount,
                            sourceWalletName = sourceWalletName,
                            createdAtMillis = nowMillis
                        )
                        val wasComplete = t.currentAmount >= t.targetAmount
                        val updated = t.copy(
                            currentAmount = t.currentAmount + amount,
                            contributions = listOf(contribution) + t.contributions
                        )
                        targets[idx] = updated
                        if (!sourceWalletName.isNullOrBlank()) {
                            saveOrUpdateTransaction(
                                Transaction(
                                    id = "tx-tf-$nowMillis",
                                    title = "Tabung ke ${updated.title}",
                                    amount = amount,
                                    type = TransactionType.TRANSFER,
                                    categoryId = "target_transfer",
                                    categoryName = "Pemindahan Saldo",
                                    emoji = updated.emoji,
                                    walletName = sourceWalletName,
                                    dateGroup = DateTimeUtils.formatRelativeDateLabel(nowMillis),
                                    timeLabel = DateTimeUtils.formatTimeLabel(nowMillis),
                                    note = "Pemindahan saldo dari $sourceWalletName ke target \"${updated.title}\"",
                                    createdAtMillis = nowMillis,
                                    targetId = updated.id,
                                    targetContributionId = contribution.id
                                )
                            )
                        }
                        if (currentUsername.isNotBlank()) {
                            financeRepository.saveTargets(currentUsername, targets)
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
                    if (currentUsername.isNotBlank()) {
                        financeRepository.saveTargets(currentUsername, targets)
                    }
                },
                onEditTarget = { updatedTarget ->
                    val idx = targets.indexOfFirst { it.id == updatedTarget.id }
                    if (idx >= 0) {
                        targets[idx] = updatedTarget
                        if (currentUsername.isNotBlank()) {
                            financeRepository.saveTargets(currentUsername, targets)
                        }
                    }
                },
                onWithdrawFromTarget = { targetId, amount, destinationWalletName, note ->
                    val idx = targets.indexOfFirst { it.id == targetId }
                    if (idx >= 0) {
                        val t = targets[idx]
                        if (amount <= 0L || amount > t.currentAmount) {
                            showMessage("Nominal melebihi dana tersimpan di target.")
                        } else {
                            val nowMillis = System.currentTimeMillis()
                            val cleanNote = note.trim()
                            val contribution = TargetContribution(
                                id = "tc-wd-$nowMillis",
                                amount = amount,
                                sourceWalletName = destinationWalletName,
                                createdAtMillis = nowMillis,
                                isWithdrawal = true,
                                note = cleanNote
                            )
                            targets[idx] = t.copy(
                                currentAmount = t.currentAmount - amount,
                                contributions = listOf(contribution) + t.contributions
                            )
                            if (!destinationWalletName.isNullOrBlank()) {
                                saveOrUpdateTransaction(
                                    Transaction(
                                        id = "tx-wd-$nowMillis",
                                        title = "Ambil dari ${t.title}",
                                        amount = amount,
                                        type = TransactionType.TRANSFER,
                                        categoryId = "target_withdraw",
                                        categoryName = "Pemindahan Saldo",
                                        emoji = t.emoji,
                                        walletName = "",
                                        destinationWalletName = destinationWalletName,
                                        dateGroup = DateTimeUtils.formatRelativeDateLabel(nowMillis),
                                        timeLabel = DateTimeUtils.formatTimeLabel(nowMillis),
                                        note = cleanNote.ifBlank {
                                            "Ambil dana tabungan dari target \"${t.title}\" ke $destinationWalletName"
                                        },
                                        createdAtMillis = nowMillis,
                                        targetId = t.id,
                                        targetContributionId = contribution.id
                                    )
                                )
                            }
                            if (currentUsername.isNotBlank()) {
                                financeRepository.saveTargets(currentUsername, targets)
                            }
                        }
                    }
                },
                onDeleteTarget = { id ->
                    val removedTarget = targets.find { it.id == id }
                    var refundedTotal = 0L
                    if (removedTarget != null) {
                        val refunds = calculateRefundableByWallet(
                            target = removedTarget,
                            existingWalletNames = wallets.map { it.name }.toSet()
                        )
                        refunds.forEach { (walletName, refundAmount) ->
                            applyBalanceDelta(walletName, refundAmount)
                            refundedTotal += refundAmount
                        }
                        transactions.removeAll { it.targetId == id }
                    }
                    targets.removeAll { it.id == id }
                    if (currentUsername.isNotBlank()) {
                        financeRepository.saveTargets(currentUsername, targets)
                        persistTransactionsAndBalances()
                    }
                    showMessage(
                        if (refundedTotal > 0L) {
                            "Target dihapus dan ${formatRupiah(refundedTotal)} dikembalikan ke kantong."
                        } else {
                            "Target tabungan dihapus."
                        }
                    )
                },
                onShowMessage = ::showMessage
            )
        }

        is JejakRpDestination.Notifications -> {
            BackHandler { currentDestination = JejakRpDestination.Main(lastMainTab) }
            NotificationsScreen(
                notifications = notifications.toList(),
                onBackClick = { currentDestination = JejakRpDestination.Main(lastMainTab) },
                onMarkAllRead = {
                    for (i in notifications.indices) {
                        notifications[i] = notifications[i].copy(isRead = true)
                    }
                    if (currentUsername.isNotBlank()) {
                        financeRepository.saveNotifications(currentUsername, notifications)
                    }
                    showMessage("Semua notifikasi ditandai sudah dibaca.")
                },
                onMarkRead = { id ->
                    val idx = notifications.indexOfFirst { it.id == id }
                    if (idx >= 0 && !notifications[idx].isRead) {
                        notifications[idx] = notifications[idx].copy(isRead = true)
                        if (currentUsername.isNotBlank()) {
                            financeRepository.saveNotifications(currentUsername, notifications)
                        }
                    }
                }
            )
        }

        is JejakRpDestination.AddTransaction -> {
            val editingTx = destination.editingTransactionId?.let { id ->
                transactions.find { it.id == id }
            }
            AddTransactionScreen(
                wallets = wallets.toList(),
                customCategories = customCategories.toList(),
                initialType = destination.initialType,
                editingTransaction = editingTx,
                onBackClick = {
                    currentDestination = JejakRpDestination.Main(lastMainTab)
                },
                onAddCustomCategory = { newCategory ->
                    customCategories.add(newCategory)
                    if (currentUsername.isNotBlank()) {
                        financeRepository.saveCustomCategories(currentUsername, customCategories)
                    }
                },
                onCreateWallet = ::saveWallet,
                onSaveTransactionsBatch = { batch ->
                    val orderedBatch = batch.filter { it.type == TransactionType.INCOME } +
                        batch.filter { it.type != TransactionType.INCOME }
                    var savedCount = 0
                    for (tx in orderedBatch) {
                        if (!saveOrUpdateTransaction(tx)) {
                            return@AddTransactionScreen
                        }
                        savedCount++
                    }
                    if (savedCount > 0) {
                        lastMainTab = MainTab.TRANSACTIONS
                        currentDestination = JejakRpDestination.Main(MainTab.TRANSACTIONS)
                        showMessage(
                            when {
                                editingTx != null -> "Transaksi diperbarui."
                                savedCount > 1 -> "$savedCount transaksi berhasil disimpan."
                                else -> "Transaksi berhasil disimpan."
                            }
                        )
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
                    when (destination.tab) {
                        MainTab.HOME -> {
                            Box(modifier = Modifier.statusBarsPadding()) {
                                JejakRpTopBar(
                                    title = "JejakRp",
                                    hasUnreadNotifications = notifications.any { !it.isRead },
                                    onNotificationsClick = { currentDestination = JejakRpDestination.Notifications }
                                )
                            }
                        }
                        MainTab.PROFILE -> {
                            Box(modifier = Modifier.statusBarsPadding()) {
                                JejakRpTopBar(
                                    title = currentUserName.ifBlank { destination.tab.title },
                                    avatarEmoji = currentUserAvatar
                                )
                            }
                        }
                        MainTab.TRANSACTIONS, MainTab.REPORT -> {
                            Box(modifier = Modifier.statusBarsPadding())
                        }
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
                            currentDestination = JejakRpDestination.AddTransaction()
                        }
                    )
                }
            ) { innerPadding ->
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(innerPadding)
                        .consumeWindowInsets(innerPadding)
                        .imePadding()
                ) {
                    when (destination.tab) {
                        MainTab.HOME -> HomeScreen(
                            totalBalance = wallets.sumOf { it.balance } + unassignedNetBalance,
                            dailyBudgetLimit = dailyBudgetLimit,
                            wallets = wallets.toList(),
                            transactions = transactions.toList(),
                            targets = targets.toList(),
                            onExpenseClick = {
                                currentDestination = JejakRpDestination.AddTransaction(
                                    initialType = TransactionType.EXPENSE
                                )
                            },
                            onTargetsClick = {
                                currentDestination = JejakRpDestination.Targets
                            },
                            onManageWalletsClick = {
                                currentDestination = JejakRpDestination.Wallets()
                            },
                            onSaveWallet = ::saveWallet,
                            onTransferBetweenWallets = ::transferBetweenWallets,
                            onShowMessage = ::showMessage,
                            onUpdateDailyBudget = { newLimit ->
                                dailyBudgetLimit = newLimit
                                if (currentUsername.isNotBlank()) {
                                    financeRepository.saveBalancesAndBudget(
                                        currentUsername,
                                        dailyBudgetLimit,
                                        unassignedNetBalance
                                    )
                                }
                                showMessage(
                                    if (newLimit > 0L) "Batas pengeluaran harian diperbarui."
                                    else "Batas pengeluaran harian dinonaktifkan."
                                )
                            }
                        )

                        MainTab.TRANSACTIONS -> TransactionsScreen(
                            transactions = transactions.toList(),
                            onEditTransaction = { tx ->
                                currentDestination = JejakRpDestination.AddTransaction(
                                    editingTransactionId = tx.id
                                )
                            },
                            onDeleteTransaction = ::deleteTransaction,
                            onShowMessage = ::showMessage
                        )

                        MainTab.REPORT -> ReportScreen(
                            wallets = wallets.toList(),
                            transactions = transactions.toList(),
                            unassignedBalance = unassignedNetBalance,
                            onShowMessage = ::showMessage
                        )

                        MainTab.PROFILE -> ProfileScreen(
                            userName = currentUserName,
                            username = currentUsername,
                            userAvatar = currentUserAvatar,
                            transactionCount = transactions.size,
                            hasAppPin = hasAppPin,
                            deviceLockSupported = fingerprintSupported,
                            deviceUnlockEnabled = deviceUnlockEnabled,
                            reminderEnabled = reminderEnabled,
                            currentUiStyle = currentUiStyle,
                            onChangeUiStyle = { nextStyle ->
                                onChangeUiStyle(nextStyle)
                                showMessage(
                                    if (nextStyle == JejakRpUiStyle.BOLD) {
                                        "Tema Bold (Garis Tepi) diaktifkan."
                                    } else {
                                        "Tema Lembut diaktifkan."
                                    }
                                )
                            },
                            onUpdateProfile = { newName, newAvatar ->
                                val updated = authRepository.updateProfile(currentUsername, newName, newAvatar)
                                if (updated != null) {
                                    currentUserName = updated.name
                                    currentUserAvatar = updated.avatarEmoji
                                    showMessage("Profil diperbarui.")
                                }
                            },
                            onSetupOrChangePin = {
                                currentDestination = JejakRpDestination.SetupPin(allowSkip = false)
                            },
                            onToggleDeviceUnlock = { enabled ->
                                deviceUnlockEnabled = enabled
                                authRepository.setDeviceLockEnabled(currentUsername, enabled)
                                showMessage(
                                    if (enabled) "Buka cepat pakai Sidik Jari diaktifkan."
                                    else "Sidik jari dinonaktifkan. Hanya PIN aplikasi yang aktif."
                                )
                            },
                            onDisablePin = {
                                authRepository.clearAppPin(currentUsername)
                                hasAppPin = false
                                deviceUnlockEnabled = false
                                showMessage("Kunci PIN aplikasi dimatikan.")
                            },
                            onLockAppNow = {
                                currentDestination = JejakRpDestination.PinLock
                            },
                            onToggleReminder = { enabled ->
                                reminderEnabled = enabled
                                if (currentUsername.isNotBlank()) {
                                    financeRepository.saveReminderEnabled(currentUsername, enabled)
                                }
                                if (enabled) {
                                    DailyReminderScheduler.scheduleDailyAt20(context)
                                    showMessage("Pengingat harian pukul 20:00 diaktifkan.")
                                } else {
                                    DailyReminderScheduler.cancel(context)
                                    showMessage("Pengingat harian dimatikan.")
                                }
                            },
                            onChangePassword = { oldPassword, newPassword, confirmPassword ->
                                when (val res = authRepository.changePassword(
                                    username = currentUsername,
                                    oldPassword = oldPassword,
                                    newPassword = newPassword,
                                    confirmPassword = confirmPassword
                                )) {
                                    is AuthResult.Success -> null
                                    is AuthResult.Error -> res.message
                                }
                            },
                            onDeleteAccount = { password ->
                                val usernameToDelete = currentUsername
                                when (val res = authRepository.deleteAccount(usernameToDelete, password)) {
                                    is AuthResult.Success -> {
                                        financeRepository.deleteUserData(usernameToDelete)
                                        clearSessionState()
                                        currentDestination = JejakRpDestination.Login
                                        showMessage("Akun dan seluruh data Anda telah dihapus permanen.")
                                        null
                                    }
                                    is AuthResult.Error -> res.message
                                }
                            },
                            onShowMessage = ::showMessage,
                            onLogoutClick = {
                                clearSessionState()
                                currentDestination = JejakRpDestination.Login
                                showMessage("Anda telah keluar dari akun.")
                            }
                        )
                    }
                }
            }
        }
    }
}
