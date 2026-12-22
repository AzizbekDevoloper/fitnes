package com.example.ui.viewmodel

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.data.FormatUtils
import com.example.data.MemberRepository
import com.example.data.MemberUiModel
import com.example.data.MembershipStatus
import com.example.data.PulseArenaDatabase
import com.example.data.ReceiptEntity
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

enum class AppScreen {
    DASHBOARD,
    ADD_MEMBER,
    RECEIPTS
}

enum class DashboardTab {
    PAYMENTS,
    DIRECTORY
}

enum class MemberFilter {
    ALL,
    OVERDUE,
    EXPIRING,
    ACTIVE
}

data class FeedbackDetailRow(
    val label: String,
    val value: String,
    val isMono: Boolean = false,
    val isHighlight: Boolean = false
)

enum class FeedbackType {
    SUCCESS,
    ERROR
}

data class FeedbackModalState(
    val type: FeedbackType,
    val title: String,
    val message: String,
    val details: List<FeedbackDetailRow> = emptyList(),
    val showDirectoryAction: Boolean = false
)

data class KpiMetrics(
    val totalCount: Int = 0,
    val activeCount: Int = 0,
    val activeRevenueSum: Long = 0L,
    val activePercent: Int = 0,
    val expiringCount: Int = 0,
    val expiringExpectedSum: Long = 0L,
    val overdueCount: Int = 0,
    val overdueExpectedSum: Long = 0L
)

data class PulseArenaUiState(
    val currentScreen: AppScreen = AppScreen.DASHBOARD,
    val activeTab: DashboardTab = DashboardTab.PAYMENTS,
    val members: List<MemberUiModel> = emptyList(),
    val filteredMembers: List<MemberUiModel> = emptyList(),
    val directoryMembers: List<MemberUiModel> = emptyList(),
    val receipts: List<ReceiptEntity> = emptyList(),
    val kpis: KpiMetrics = KpiMetrics(),
    val searchQuery: String = "",
    val directorySearchQuery: String = "",
    val activeFilter: MemberFilter = MemberFilter.ALL,
    val selectedMemberId: String? = null,
    val cashierAmountDigits: String = "",
    val feedbackModal: FeedbackModalState? = null,
    val todayLabel: String = FormatUtils.todayDateString(),
    val currentMonthName: String = FormatUtils.currentMonthNameUz()
) {
    val selectedMember: MemberUiModel?
        get() = members.firstOrNull { it.id == selectedMemberId }

    val cashierAmountValue: Long
        get() = FormatUtils.parseAmountDigits(cashierAmountDigits)
}

private data class LocalUiControls(
    val currentScreen: AppScreen = AppScreen.DASHBOARD,
    val activeTab: DashboardTab = DashboardTab.PAYMENTS,
    val searchQuery: String = "",
    val directorySearchQuery: String = "",
    val activeFilter: MemberFilter = MemberFilter.ALL,
    val selectedMemberId: String? = null,
    val cashierAmountDigits: String = "",
    val feedbackModal: FeedbackModalState? = null
)

class PulseArenaViewModel(application: Application) : AndroidViewModel(application) {
    private val repository: MemberRepository

    private val controls = MutableStateFlow(LocalUiControls())

    init {
        val db = PulseArenaDatabase.getInstance(application)
        repository = MemberRepository(db.memberDao(), db.receiptDao())
    }

    val uiState: StateFlow<PulseArenaUiState> = combine(
        repository.members,
        repository.receipts,
        controls
    ) { entities, receipts, ctrl ->
        val memberModels = entities.map { entity ->
            val (status, isPendingLabel) = FormatUtils.computeStatusFromExpiry(
                expiryStr = entity.expiryDate,
                isPendingPayment = entity.isPendingPayment
            )
            MemberUiModel(
                entity = entity,
                status = status,
                isPendingLabel = isPendingLabel
            )
        }

        val total = memberModels.size
        var activeCount = 0
        var activeSum = 0L
        var expiringCount = 0
        var expiringSum = 0L
        var overdueCount = 0
        var overdueSum = 0L

        memberModels.forEach { m ->
            when (m.status) {
                MembershipStatus.ACTIVE -> {
                    activeCount++
                    activeSum += m.price
                }
                MembershipStatus.EXPIRING -> {
                    expiringCount++
                    expiringSum += m.price
                }
                MembershipStatus.OVERDUE -> {
                    overdueCount++
                    overdueSum += m.price
                }
            }
        }
        val activePct = if (total > 0) ((activeCount.toDouble() / total) * 100.0).toInt() else 0

        val kpis = KpiMetrics(
            totalCount = total,
            activeCount = activeCount,
            activeRevenueSum = activeSum,
            activePercent = activePct,
            expiringCount = expiringCount,
            expiringExpectedSum = expiringSum,
            overdueCount = overdueCount,
            overdueExpectedSum = overdueSum
        )

        val query = ctrl.searchQuery.trim().lowercase()
        val filtered = memberModels.filter { m ->
            val matchesFilter = when (ctrl.activeFilter) {
                MemberFilter.ALL -> true
                MemberFilter.OVERDUE -> m.status == MembershipStatus.OVERDUE
                MemberFilter.EXPIRING -> m.status == MembershipStatus.EXPIRING
                MemberFilter.ACTIVE -> m.status == MembershipStatus.ACTIVE
            }
            val matchesSearch = query.isEmpty() ||
                m.name.lowercase().contains(query) ||
                m.phone.lowercase().contains(query) ||
                m.plan.lowercase().contains(query)
            matchesFilter && matchesSearch
        }

        val dirQuery = ctrl.directorySearchQuery.trim().lowercase()
        val dirFiltered = memberModels.filter { m ->
            dirQuery.isEmpty() ||
                m.name.lowercase().contains(dirQuery) ||
                m.phone.lowercase().contains(dirQuery) ||
                m.plan.lowercase().contains(dirQuery)
        }

        // Preserve valid selection or keep null when list empty
        val effectiveSelectedId = ctrl.selectedMemberId?.takeIf { id ->
            memberModels.any { it.id == id }
        }

        PulseArenaUiState(
            currentScreen = ctrl.currentScreen,
            activeTab = ctrl.activeTab,
            members = memberModels,
            filteredMembers = filtered,
            directoryMembers = dirFiltered,
            receipts = receipts,
            kpis = kpis,
            searchQuery = ctrl.searchQuery,
            directorySearchQuery = ctrl.directorySearchQuery,
            activeFilter = ctrl.activeFilter,
            selectedMemberId = effectiveSelectedId,
            cashierAmountDigits = if (effectiveSelectedId == null) "" else ctrl.cashierAmountDigits,
            feedbackModal = ctrl.feedbackModal,
            todayLabel = FormatUtils.todayDateString(),
            currentMonthName = FormatUtils.currentMonthNameUz()
        )
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5000),
        initialValue = PulseArenaUiState()
    )

    fun switchTab(tab: DashboardTab) {
        controls.update { it.copy(activeTab = tab, currentScreen = AppScreen.DASHBOARD) }
    }

    fun openAddMemberScreen() {
        controls.update { it.copy(currentScreen = AppScreen.ADD_MEMBER, feedbackModal = null) }
    }

    fun openReceiptsScreen() {
        controls.update { it.copy(currentScreen = AppScreen.RECEIPTS, feedbackModal = null) }
    }

    fun navigateBackToDashboard(targetTab: DashboardTab? = null) {
        controls.update {
            it.copy(
                currentScreen = AppScreen.DASHBOARD,
                activeTab = targetTab ?: it.activeTab,
                feedbackModal = null
            )
        }
    }

    fun updateSearchQuery(query: String) {
        controls.update { it.copy(searchQuery = query) }
    }

    fun updateDirectorySearchQuery(query: String) {
        controls.update { it.copy(directorySearchQuery = query) }
    }

    fun updateFilter(filter: MemberFilter) {
        controls.update { it.copy(activeFilter = filter) }
    }

    fun selectMember(member: MemberUiModel) {
        controls.update {
            it.copy(
                selectedMemberId = member.id,
                cashierAmountDigits = if (member.price > 0L) member.price.toString() else ""
            )
        }
    }

    fun selectMemberAndGoToPayments(member: MemberUiModel) {
        controls.update {
            it.copy(
                currentScreen = AppScreen.DASHBOARD,
                activeTab = DashboardTab.PAYMENTS,
                selectedMemberId = member.id,
                cashierAmountDigits = if (member.price > 0L) member.price.toString() else ""
            )
        }
    }

    fun updateCashierAmount(rawInput: String) {
        val digits = rawInput.filter { it.isDigit() }.take(12)
        controls.update { it.copy(cashierAmountDigits = digits) }
    }

    fun confirmPayment(methodLabel: String) {
        val state = uiState.value
        val target = state.selectedMember
        if (target == null) {
            controls.update {
                it.copy(
                    feedbackModal = FeedbackModalState(
                        type = FeedbackType.ERROR,
                        title = "A'zo tanlanmagan",
                        message = "To'lovni tasdiqlash uchun avval ro'yxatdan a'zo tanlang."
                    )
                )
            }
            return
        }
        val amount = state.cashierAmountValue
        if (amount <= 0L) {
            controls.update {
                it.copy(
                    feedbackModal = FeedbackModalState(
                        type = FeedbackType.ERROR,
                        title = "Summa kiritilmagan",
                        message = "Iltimos, to'lov summasini kiriting."
                    )
                )
            }
            return
        }
        viewModelScope.launch {
            val receipt = repository.acceptPayment(
                member = target.entity,
                amount = amount,
                method = methodLabel
            )
            controls.update {
                it.copy(
                    feedbackModal = FeedbackModalState(
                        type = FeedbackType.SUCCESS,
                        title = "To'lov tasdiqlandi!",
                        message = "Obuna faollashtirildi va kassa cheki rasmiylashtirildi.",
                        details = listOf(
                            FeedbackDetailRow("A'zo", target.name),
                            FeedbackDetailRow("Chek raqami", receipt.checkId, isMono = true),
                            FeedbackDetailRow("To'langan summa", FormatUtils.formatSum(amount), isHighlight = true)
                        )
                    )
                )
            }
        }
    }

    fun showPrintReceiptFeedback() {
        val state = uiState.value
        val memberName = state.selectedMember?.name ?: "A'zo tanlanmagan"
        val formattedAmount = FormatUtils.formatSum(state.cashierAmountValue)
        controls.update {
            it.copy(
                feedbackModal = FeedbackModalState(
                    type = FeedbackType.SUCCESS,
                    title = "Chek yuborildi",
                    message = "Chek chop etishga yuborildi • $memberName ($formattedAmount)"
                )
            )
        }
    }

    fun removeSelectedMember() {
        val state = uiState.value
        val target = state.selectedMember ?: return
        viewModelScope.launch {
            repository.removeMember(target.id)
            val nextMember = state.members.firstOrNull { it.id != target.id }
            controls.update {
                it.copy(
                    selectedMemberId = nextMember?.id,
                    cashierAmountDigits = nextMember?.price?.takeIf { p -> p > 0L }?.toString().orEmpty(),
                    feedbackModal = FeedbackModalState(
                        type = FeedbackType.SUCCESS,
                        title = "A'zo olib tashlandi",
                        message = "${target.name} ro'yxatdan olib tashlandi."
                    )
                )
            }
        }
    }

    fun saveNewMember(
        rawName: String,
        rawPhone: String,
        gender: String,
        rawAmount: String,
        startDate: String,
        planLabel: String,
        methodLabel: String,
        onSavedSuccess: () -> Unit
    ) {
        val name = rawName.trim()
        val phone = rawPhone.trim()
        val amount = FormatUtils.parseAmountDigits(rawAmount)

        if (name.isEmpty() || phone.isEmpty() || amount <= 0L || startDate.isBlank()) {
            controls.update {
                it.copy(
                    feedbackModal = FeedbackModalState(
                        type = FeedbackType.ERROR,
                        title = "Maydonlar to'ldirilmagan",
                        message = "Iltimos, ism-familiya, telefon raqami va to'lov summasini kiriting."
                    )
                )
            }
            return
        }

        val normName = FormatUtils.normalizeName(name)
        val normPhone = FormatUtils.normalizePhoneDigits(phone)
        val duplicate = uiState.value.members.firstOrNull { existing ->
            val sameName = FormatUtils.normalizeName(existing.name) == normName
            val existingDigits = FormatUtils.normalizePhoneDigits(existing.phone)
            val samePhone = normPhone.length >= 7 && existingDigits.length >= 7 && existingDigits == normPhone
            sameName || samePhone
        }

        if (duplicate != null) {
            controls.update {
                it.copy(
                    feedbackModal = FeedbackModalState(
                        type = FeedbackType.ERROR,
                        title = "Allaqachon kiritilgan",
                        message = "${duplicate.name} allaqachon a'zolar bazasiga kiritilgan!"
                    )
                )
            }
            return
        }

        val expiryDate = FormatUtils.addOneMonth(startDate)
        viewModelScope.launch {
            val (member, _) = repository.addMemberWithReceipt(
                name = name,
                phone = phone,
                gender = gender,
                plan = planLabel,
                price = amount,
                startDate = startDate,
                expiryDate = expiryDate,
                method = methodLabel
            )
            controls.update {
                it.copy(
                    selectedMemberId = member.id,
                    cashierAmountDigits = amount.toString(),
                    feedbackModal = FeedbackModalState(
                        type = FeedbackType.SUCCESS,
                        title = "A'zo qo'shildi!",
                        message = "Yangi klub a'zosi muvaffaqiyatli ro'yxatga olindi.",
                        details = listOf(
                            FeedbackDetailRow("A'zo", member.name),
                            FeedbackDetailRow("Telefon", member.phone, isMono = true),
                            FeedbackDetailRow("Muddat", "$expiryDate gacha"),
                            FeedbackDetailRow("To'langan summa", FormatUtils.formatSum(amount), isHighlight = true)
                        ),
                        showDirectoryAction = true
                    )
                )
            }
            onSavedSuccess()
        }
    }

    fun dismissFeedbackModal() {
        controls.update { it.copy(feedbackModal = null) }
    }
}
