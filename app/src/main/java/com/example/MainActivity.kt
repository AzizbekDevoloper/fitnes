package com.example

import android.content.Intent
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.animation.Crossfade
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.data.FormatUtils
import com.example.ui.components.FeedbackModalDialog
import com.example.ui.screens.AddMemberScreen
import com.example.ui.screens.DashboardScreen
import com.example.ui.screens.ReceiptsScreen
import com.example.ui.theme.PulseArenaTheme
import com.example.ui.viewmodel.AppScreen
import com.example.ui.viewmodel.DashboardTab
import com.example.ui.viewmodel.PulseArenaViewModel

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            PulseArenaTheme {
                PulseArenaApp()
            }
        }
    }
}

@Composable
private fun PulseArenaApp(
    viewModel: PulseArenaViewModel = viewModel()
) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()
    val context = LocalContext.current
    val cashMethod = stringResource(R.string.payment_method_cash)
    val monthlyPlan = stringResource(R.string.plan_monthly)

    Crossfade(
        targetState = state.currentScreen,
        label = "screen_transition"
    ) { screen ->
        when (screen) {
            AppScreen.DASHBOARD -> {
                DashboardScreen(
                    state = state,
                    onSwitchTab = viewModel::switchTab,
                    onAddMemberClick = viewModel::openAddMemberScreen,
                    onRemoveSelectedMember = viewModel::removeSelectedMember,
                    onSearchQueryChange = viewModel::updateSearchQuery,
                    onDirectorySearchQueryChange = viewModel::updateDirectorySearchQuery,
                    onFilterChange = viewModel::updateFilter,
                    onSelectMember = viewModel::selectMember,
                    onSelectMemberAndGoToPayments = viewModel::selectMemberAndGoToPayments,
                    onCashierAmountChange = viewModel::updateCashierAmount,
                    onConfirmPayment = { viewModel.confirmPayment(cashMethod) },
                    onPrintReceipt = {
                        viewModel.showPrintReceiptFeedback()
                    },
                    onOpenReceipts = viewModel::openReceiptsScreen
                )
            }
            AppScreen.ADD_MEMBER -> {
                AddMemberScreen(
                    todayLabel = state.todayLabel,
                    onBack = { viewModel.navigateBackToDashboard() },
                    onSaveMember = { name, phone, gender, amountDigits, startDate, onSavedSuccess ->
                        viewModel.saveNewMember(
                            rawName = name,
                            rawPhone = phone,
                            gender = gender,
                            rawAmount = amountDigits,
                            startDate = startDate,
                            planLabel = monthlyPlan,
                            methodLabel = cashMethod,
                            onSavedSuccess = onSavedSuccess
                        )
                    }
                )
            }
            AppScreen.RECEIPTS -> {
                ReceiptsScreen(
                    receipts = state.receipts,
                    onBack = { viewModel.navigateBackToDashboard(DashboardTab.PAYMENTS) },
                    onShareReceipt = { receipt ->
                        val text = buildString {
                            appendLine("Pulse Arena — Kassa cheki")
                            appendLine("Chek: ${receipt.checkId}")
                            appendLine("A'zo: ${receipt.memberName}")
                            appendLine("Summa: ${FormatUtils.formatSum(receipt.amount)}")
                            appendLine("Usul: ${receipt.method}")
                            append("Sana: ${receipt.timestampLabel}")
                        }
                        val intent = Intent(Intent.ACTION_SEND).apply {
                            type = "text/plain"
                            putExtra(Intent.EXTRA_TEXT, text)
                        }
                        context.startActivity(Intent.createChooser(intent, "Chekni ulashish"))
                    }
                )
            }
        }
    }

    state.feedbackModal?.let { modalState ->
        FeedbackModalDialog(
            state = modalState,
            onDismiss = viewModel::dismissFeedbackModal,
            onViewDirectory = if (modalState.showDirectoryAction) {
                { viewModel.navigateBackToDashboard(DashboardTab.DIRECTORY) }
            } else {
                null
            }
        )
    }
}
