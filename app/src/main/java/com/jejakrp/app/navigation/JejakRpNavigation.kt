package com.jejakrp.app.navigation

import com.jejakrp.app.data.model.TransactionType

enum class MainTab(val title: String) {
    HOME("Home"),
    SCAN("Scan Struk"),
    TRANSACTIONS("Transactions"),
    REPORT("Report")
}

sealed interface JejakRpDestination {
    data object Login : JejakRpDestination
    data object Register : JejakRpDestination
    data object ForgotPassword : JejakRpDestination
    data object PinLock : JejakRpDestination
    data class SetupPin(val allowSkip: Boolean = false) : JejakRpDestination
    data class Main(val tab: MainTab = MainTab.HOME) : JejakRpDestination
    data class AddTransaction(
        val startWithScan: Boolean = false,
        val initialType: TransactionType = TransactionType.EXPENSE,
        val editingTransactionId: String? = null
    ) : JejakRpDestination
    data class Wallets(val selectedWalletId: String? = null) : JejakRpDestination
    data object Targets : JejakRpDestination
    data object Notifications : JejakRpDestination
    data object Profile : JejakRpDestination
    data class CameraScan(val returnToAddTransaction: Boolean = false) : JejakRpDestination
}
