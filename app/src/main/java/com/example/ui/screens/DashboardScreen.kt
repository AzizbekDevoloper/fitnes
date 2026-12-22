package com.example.ui.screens

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBars
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Group
import androidx.compose.material.icons.outlined.Payments
import androidx.compose.material.icons.rounded.Error
import androidx.compose.material.icons.rounded.Group
import androidx.compose.material.icons.rounded.GroupOff
import androidx.compose.material.icons.rounded.Payments
import androidx.compose.material.icons.rounded.PersonAdd
import androidx.compose.material.icons.rounded.PersonRemove
import androidx.compose.material.icons.rounded.Schedule
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material.icons.rounded.VerifiedUser
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationBarItemDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.data.FormatUtils
import com.example.data.MemberUiModel
import com.example.ui.components.BrandHeaderBadge
import com.example.ui.components.ElevatedPulseCard
import com.example.ui.components.MemberInitialsAvatar
import com.example.ui.components.MemberStatusBadge
import com.example.ui.theme.MonoTextStyle
import com.example.ui.theme.PulseTheme
import com.example.ui.viewmodel.DashboardTab
import com.example.ui.viewmodel.KpiMetrics
import com.example.ui.viewmodel.MemberFilter
import com.example.ui.viewmodel.PulseArenaUiState
import kotlinx.coroutines.launch

@Composable
fun DashboardScreen(
    state: PulseArenaUiState,
    onSwitchTab: (DashboardTab) -> Unit,
    onAddMemberClick: () -> Unit,
    onRemoveSelectedMember: () -> Unit,
    onSearchQueryChange: (String) -> Unit,
    onDirectorySearchQueryChange: (String) -> Unit,
    onFilterChange: (MemberFilter) -> Unit,
    onSelectMember: (MemberUiModel) -> Unit,
    onSelectMemberAndGoToPayments: (MemberUiModel) -> Unit,
    onCashierAmountChange: (String) -> Unit,
    onConfirmPayment: () -> Unit,
    onPrintReceipt: () -> Unit,
    onOpenReceipts: () -> Unit
) {
    BoxWithConstraints(modifier = Modifier.fillMaxSize()) {
        val isExpanded = maxWidth >= 840.dp
        val scheme = MaterialTheme.colorScheme

        if (isExpanded) {
            Row(
                modifier = Modifier
                    .fillMaxSize()
                    .background(scheme.surface)
                    .windowInsetsPadding(WindowInsets.statusBars)
                    .windowInsetsPadding(WindowInsets.navigationBars)
            ) {
                PersistentSidebar(
                    activeTab = state.activeTab,
                    memberCount = state.kpis.totalCount,
                    onSwitchTab = onSwitchTab
                )
                Box(
                    modifier = Modifier
                        .weight(1f)
                        .fillMaxHeight(),
                    contentAlignment = Alignment.TopCenter
                ) {
                    DashboardContent(
                        state = state,
                        isExpanded = true,
                        onAddMemberClick = onAddMemberClick,
                        onRemoveSelectedMember = onRemoveSelectedMember,
                        onSearchQueryChange = onSearchQueryChange,
                        onDirectorySearchQueryChange = onDirectorySearchQueryChange,
                        onFilterChange = onFilterChange,
                        onSelectMember = onSelectMember,
                        onSelectMemberAndGoToPayments = onSelectMemberAndGoToPayments,
                        onCashierAmountChange = onCashierAmountChange,
                        onConfirmPayment = onConfirmPayment,
                        onPrintReceipt = onPrintReceipt,
                        onOpenReceipts = onOpenReceipts
                    )
                }
            }
        } else {
            Scaffold(
                modifier = Modifier.fillMaxSize(),
                containerColor = scheme.surface,
                contentWindowInsets = WindowInsets.statusBars,
                bottomBar = {
                    MobileBottomNav(
                        activeTab = state.activeTab,
                        memberCount = state.kpis.totalCount,
                        onSwitchTab = onSwitchTab
                    )
                }
            ) { innerPadding ->
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(innerPadding)
                ) {
                    DashboardContent(
                        state = state,
                        isExpanded = false,
                        onAddMemberClick = onAddMemberClick,
                        onRemoveSelectedMember = onRemoveSelectedMember,
                        onSearchQueryChange = onSearchQueryChange,
                        onDirectorySearchQueryChange = onDirectorySearchQueryChange,
                        onFilterChange = onFilterChange,
                        onSelectMember = onSelectMember,
                        onSelectMemberAndGoToPayments = onSelectMemberAndGoToPayments,
                        onCashierAmountChange = onCashierAmountChange,
                        onConfirmPayment = onConfirmPayment,
                        onPrintReceipt = onPrintReceipt,
                        onOpenReceipts = onOpenReceipts
                    )
                }
            }
        }
    }
}

@Composable
private fun PersistentSidebar(
    activeTab: DashboardTab,
    memberCount: Int,
    onSwitchTab: (DashboardTab) -> Unit
) {
    val scheme = MaterialTheme.colorScheme
    Surface(
        modifier = Modifier
            .width(224.dp)
            .fillMaxHeight(),
        color = scheme.surfaceContainerLowest,
        shadowElevation = 2.dp
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(24.dp)
        ) {
            BrandHeaderBadge(modifier = Modifier.padding(horizontal = 4.dp, vertical = 4.dp))

            Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                SidebarNavItem(
                    label = stringResource(R.string.nav_payments),
                    selected = activeTab == DashboardTab.PAYMENTS,
                    selectedIcon = Icons.Rounded.Payments,
                    unselectedIcon = Icons.Outlined.Payments,
                    badgeCount = null,
                    testTag = "nav_payments_tab",
                    onClick = { onSwitchTab(DashboardTab.PAYMENTS) }
                )
                SidebarNavItem(
                    label = stringResource(R.string.nav_members),
                    selected = activeTab == DashboardTab.DIRECTORY,
                    selectedIcon = Icons.Rounded.Group,
                    unselectedIcon = Icons.Outlined.Group,
                    badgeCount = memberCount,
                    testTag = "nav_members_tab",
                    onClick = { onSwitchTab(DashboardTab.DIRECTORY) }
                )
            }
        }
    }
}

@Composable
private fun SidebarNavItem(
    label: String,
    selected: Boolean,
    selectedIcon: ImageVector,
    unselectedIcon: ImageVector,
    badgeCount: Int?,
    testTag: String,
    onClick: () -> Unit
) {
    val scheme = MaterialTheme.colorScheme
    val bg = if (selected) scheme.primary else Color.Transparent
    val fg = if (selected) scheme.onPrimary else scheme.onSurfaceVariant

    Row(
        modifier = Modifier
            .fillMaxWidth()
            .minimumInteractiveComponentSize()
            .clip(CircleShape)
            .background(bg)
            .clickable(onClick = onClick)
            .padding(horizontal = 16.dp, vertical = 12.dp)
            .testTag(testTag),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(10.dp),
            modifier = Modifier.weight(1f)
        ) {
            Icon(
                imageVector = if (selected) selectedIcon else unselectedIcon,
                contentDescription = null,
                tint = fg,
                modifier = Modifier.size(20.dp)
            )
            Text(
                text = label,
                style = MaterialTheme.typography.labelLarge,
                color = fg,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
        }
        if (badgeCount != null) {
            Box(
                modifier = Modifier
                    .clip(CircleShape)
                    .background(if (selected) scheme.onPrimary.copy(alpha = 0.2f) else scheme.surfaceContainer)
                    .padding(horizontal = 8.dp, vertical = 2.dp),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = badgeCount.toString(),
                    style = MaterialTheme.typography.labelSmall.copy(fontFeatureSettings = "tnum"),
                    color = if (selected) scheme.onPrimary else scheme.onSurfaceVariant
                )
            }
        }
    }
}

@Composable
private fun MobileBottomNav(
    activeTab: DashboardTab,
    memberCount: Int,
    onSwitchTab: (DashboardTab) -> Unit
) {
    val scheme = MaterialTheme.colorScheme
    NavigationBar(
        containerColor = scheme.surfaceContainerLowest,
        tonalElevation = 4.dp,
        windowInsets = WindowInsets.navigationBars
    ) {
        NavigationBarItem(
            selected = activeTab == DashboardTab.PAYMENTS,
            onClick = { onSwitchTab(DashboardTab.PAYMENTS) },
            icon = {
                Icon(
                    imageVector = if (activeTab == DashboardTab.PAYMENTS) Icons.Rounded.Payments else Icons.Outlined.Payments,
                    contentDescription = stringResource(R.string.nav_payments)
                )
            },
            label = {
                Text(
                    text = stringResource(R.string.nav_payments),
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            },
            colors = NavigationBarItemDefaults.colors(
                selectedIconColor = scheme.onPrimary,
                selectedTextColor = scheme.primary,
                indicatorColor = scheme.primary,
                unselectedIconColor = scheme.onSurfaceVariant,
                unselectedTextColor = scheme.onSurfaceVariant
            ),
            modifier = Modifier.testTag("bottom_nav_payments")
        )
        NavigationBarItem(
            selected = activeTab == DashboardTab.DIRECTORY,
            onClick = { onSwitchTab(DashboardTab.DIRECTORY) },
            icon = {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    Icon(
                        imageVector = if (activeTab == DashboardTab.DIRECTORY) Icons.Rounded.Group else Icons.Outlined.Group,
                        contentDescription = stringResource(R.string.nav_members)
                    )
                    if (memberCount > 0) {
                        Box(
                            modifier = Modifier
                                .clip(CircleShape)
                                .background(
                                    if (activeTab == DashboardTab.DIRECTORY) scheme.onPrimary.copy(alpha = 0.25f)
                                    else scheme.surfaceContainer
                                )
                                .padding(horizontal = 6.dp, vertical = 1.dp)
                        ) {
                            Text(
                                text = memberCount.toString(),
                                style = MaterialTheme.typography.labelSmall.copy(fontFeatureSettings = "tnum"),
                                color = if (activeTab == DashboardTab.DIRECTORY) scheme.onPrimary else scheme.onSurfaceVariant
                            )
                        }
                    }
                }
            },
            label = {
                Text(
                    text = stringResource(R.string.nav_members),
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            },
            colors = NavigationBarItemDefaults.colors(
                selectedIconColor = scheme.onPrimary,
                selectedTextColor = scheme.primary,
                indicatorColor = scheme.primary,
                unselectedIconColor = scheme.onSurfaceVariant,
                unselectedTextColor = scheme.onSurfaceVariant
            ),
            modifier = Modifier.testTag("bottom_nav_members")
        )
    }
}

@Composable
private fun DashboardContent(
    state: PulseArenaUiState,
    isExpanded: Boolean,
    onAddMemberClick: () -> Unit,
    onRemoveSelectedMember: () -> Unit,
    onSearchQueryChange: (String) -> Unit,
    onDirectorySearchQueryChange: (String) -> Unit,
    onFilterChange: (MemberFilter) -> Unit,
    onSelectMember: (MemberUiModel) -> Unit,
    onSelectMemberAndGoToPayments: (MemberUiModel) -> Unit,
    onCashierAmountChange: (String) -> Unit,
    onConfirmPayment: () -> Unit,
    onPrintReceipt: () -> Unit,
    onOpenReceipts: () -> Unit
) {
    val scheme = MaterialTheme.colorScheme
    val scrollState = rememberScrollState()
    val scope = rememberCoroutineScope()

    val pageTitle = stringResource(
        if (state.activeTab == DashboardTab.PAYMENTS) R.string.page_title_payments else R.string.page_title_members
    )
    val pageSubtitle = if (state.activeTab == DashboardTab.PAYMENTS) {
        stringResource(R.string.page_subtitle_branch, state.todayLabel)
    } else {
        stringResource(R.string.page_subtitle_members)
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .widthIn(max = 1440.dp)
            .verticalScroll(scrollState)
            .padding(horizontal = if (isExpanded) 24.dp else 16.dp, vertical = if (isExpanded) 24.dp else 16.dp),
        verticalArrangement = Arrangement.spacedBy(if (isExpanded) 24.dp else 16.dp)
    ) {
        // Mobile Brand Strip
        if (!isExpanded) {
            BrandHeaderBadge(compact = true)
        }

        // Top Header + Action Pills
        if (isExpanded) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(
                    verticalArrangement = Arrangement.spacedBy(4.dp),
                    modifier = Modifier.weight(1f)
                ) {
                    Text(
                        text = pageTitle,
                        style = MaterialTheme.typography.headlineLarge,
                        color = scheme.onSurface
                    )
                    Text(
                        text = pageSubtitle,
                        style = MaterialTheme.typography.bodyMedium,
                        color = scheme.onSurfaceVariant
                    )
                }
                Spacer(modifier = Modifier.width(16.dp))
                HeaderActionButtons(
                    canRemove = state.selectedMember != null,
                    onRemoveClick = onRemoveSelectedMember,
                    onAddClick = onAddMemberClick,
                    compact = false
                )
            }
        } else {
            Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                    Text(
                        text = pageTitle,
                        style = MaterialTheme.typography.headlineMedium,
                        color = scheme.onSurface
                    )
                    Text(
                        text = pageSubtitle,
                        style = MaterialTheme.typography.bodyMedium,
                        color = scheme.onSurfaceVariant
                    )
                }
                HeaderActionButtons(
                    canRemove = state.selectedMember != null,
                    onRemoveClick = onRemoveSelectedMember,
                    onAddClick = onAddMemberClick,
                    compact = true
                )
            }
        }

        if (state.activeTab == DashboardTab.PAYMENTS) {
            KpiSection(
                kpis = state.kpis,
                monthName = state.currentMonthName,
                isExpanded = isExpanded
            )

            if (isExpanded) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(16.dp),
                    verticalAlignment = Alignment.Top
                ) {
                    MembersTableCard(
                        members = state.filteredMembers,
                        totalMembersCount = state.members.size,
                        selectedMemberId = state.selectedMemberId,
                        searchQuery = state.searchQuery,
                        activeFilter = state.activeFilter,
                        onSearchQueryChange = onSearchQueryChange,
                        onFilterChange = onFilterChange,
                        onSelectMember = onSelectMember,
                        onAddMemberClick = onAddMemberClick,
                        modifier = Modifier.weight(2f)
                    )
                    QuickCashierPanel(
                        selectedMember = state.selectedMember,
                        amountDigits = state.cashierAmountDigits,
                        todayLabel = state.todayLabel,
                        onAmountDigitsChange = onCashierAmountChange,
                        onConfirmPayment = onConfirmPayment,
                        onPrintReceipt = onPrintReceipt,
                        onOpenReceipts = onOpenReceipts,
                        modifier = Modifier.weight(1f)
                    )
                }
            } else {
                MembersTableCard(
                    members = state.filteredMembers,
                    totalMembersCount = state.members.size,
                    selectedMemberId = state.selectedMemberId,
                    searchQuery = state.searchQuery,
                    activeFilter = state.activeFilter,
                    onSearchQueryChange = onSearchQueryChange,
                    onFilterChange = onFilterChange,
                    onSelectMember = { member ->
                        onSelectMember(member)
                        scope.launch {
                            scrollState.animateScrollTo(scrollState.maxValue)
                        }
                    },
                    onAddMemberClick = onAddMemberClick,
                    modifier = Modifier.fillMaxWidth()
                )
                QuickCashierPanel(
                    selectedMember = state.selectedMember,
                    amountDigits = state.cashierAmountDigits,
                    todayLabel = state.todayLabel,
                    onAmountDigitsChange = onCashierAmountChange,
                    onConfirmPayment = onConfirmPayment,
                    onPrintReceipt = onPrintReceipt,
                    onOpenReceipts = onOpenReceipts,
                    modifier = Modifier.fillMaxWidth()
                )
            }
        } else {
            DirectoryCard(
                members = state.directoryMembers,
                searchQuery = state.directorySearchQuery,
                onSearchQueryChange = onDirectorySearchQueryChange,
                onPayClick = onSelectMemberAndGoToPayments
            )
        }

        Spacer(modifier = Modifier.height(8.dp))
    }
}

@Composable
private fun HeaderActionButtons(
    canRemove: Boolean,
    onRemoveClick: () -> Unit,
    onAddClick: () -> Unit,
    compact: Boolean
) {
    val scheme = MaterialTheme.colorScheme
    Row(
        horizontalArrangement = Arrangement.spacedBy(8.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Button(
            onClick = onRemoveClick,
            enabled = canRemove,
            shape = CircleShape,
            colors = ButtonDefaults.buttonColors(
                containerColor = scheme.surfaceContainerLow,
                contentColor = scheme.primary,
                disabledContainerColor = scheme.surfaceContainerLow.copy(alpha = 0.6f),
                disabledContentColor = scheme.primary.copy(alpha = 0.45f)
            ),
            elevation = ButtonDefaults.buttonElevation(0.dp, 0.dp),
            contentPadding = PaddingValues(horizontal = if (compact) 14.dp else 20.dp),
            modifier = Modifier
                .height(48.dp)
                .then(if (compact) Modifier.weight(1f) else Modifier)
                .testTag("remove_member_button")
        ) {
            Icon(
                imageVector = Icons.Rounded.PersonRemove,
                contentDescription = null,
                modifier = Modifier.size(18.dp)
            )
            Spacer(modifier = Modifier.width(6.dp))
            Text(
                text = stringResource(if (compact) R.string.action_remove_short else R.string.action_remove_member),
                style = MaterialTheme.typography.labelLarge,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
        }

        Button(
            onClick = onAddClick,
            shape = CircleShape,
            colors = ButtonDefaults.buttonColors(
                containerColor = scheme.primary,
                contentColor = scheme.onPrimary
            ),
            contentPadding = PaddingValues(horizontal = if (compact) 14.dp else 20.dp),
            modifier = Modifier
                .height(48.dp)
                .then(if (compact) Modifier.weight(1.25f) else Modifier)
                .testTag("add_member_button")
        ) {
            Icon(
                imageVector = Icons.Rounded.PersonAdd,
                contentDescription = null,
                modifier = Modifier.size(18.dp)
            )
            Spacer(modifier = Modifier.width(6.dp))
            Text(
                text = stringResource(R.string.action_add_member),
                style = MaterialTheme.typography.labelLarge,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
        }
    }
}

@Composable
private fun KpiSection(
    kpis: KpiMetrics,
    monthName: String,
    isExpanded: Boolean
) {
    val scheme = MaterialTheme.colorScheme
    val semantic = PulseTheme.semanticColors

    val cards = listOf(
        Triple(
            stringResource(R.string.kpi_revenue_title, monthName),
            FormatUtils.formatSum(kpis.activeRevenueSum),
            stringResource(R.string.kpi_revenue_sub, kpis.totalCount, kpis.activeCount)
        ) to (Icons.Rounded.Payments to (scheme.primary to semantic.success)),
        Triple(
            stringResource(R.string.kpi_active_title),
            stringResource(R.string.kpi_members_count, kpis.activeCount),
            stringResource(R.string.kpi_active_sub, kpis.activePercent, kpis.totalCount)
        ) to (Icons.Rounded.VerifiedUser to (semantic.success to scheme.onSurfaceVariant)),
        Triple(
            stringResource(R.string.kpi_expiring_title),
            stringResource(R.string.kpi_members_count, kpis.expiringCount),
            if (kpis.expiringExpectedSum > 0L)
                stringResource(R.string.kpi_waiting_sum, FormatUtils.formatSum(kpis.expiringExpectedSum))
            else
                stringResource(R.string.kpi_expiring_sub_default)
        ) to (Icons.Rounded.Schedule to (semantic.warning to semantic.warning)),
        Triple(
            stringResource(R.string.kpi_overdue_title),
            stringResource(R.string.kpi_members_count, kpis.overdueCount),
            if (kpis.overdueExpectedSum > 0L)
                stringResource(R.string.kpi_waiting_sum, FormatUtils.formatSum(kpis.overdueExpectedSum))
            else
                stringResource(R.string.kpi_overdue_sub_default)
        ) to (Icons.Rounded.Error to (scheme.error to scheme.error))
    )

    if (isExpanded) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            cards.forEach { (texts, visuals) ->
                KpiCard(
                    title = texts.first,
                    value = texts.second,
                    subtitle = texts.third,
                    icon = visuals.first,
                    iconTint = visuals.second.first,
                    subtitleColor = visuals.second.second,
                    modifier = Modifier.weight(1f)
                )
            }
        }
    } else {
        Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                KpiCard(
                    title = cards[0].first.first,
                    value = cards[0].first.second,
                    subtitle = cards[0].first.third,
                    icon = cards[0].second.first,
                    iconTint = cards[0].second.second.first,
                    subtitleColor = cards[0].second.second.second,
                    modifier = Modifier.weight(1f)
                )
                KpiCard(
                    title = cards[1].first.first,
                    value = cards[1].first.second,
                    subtitle = cards[1].first.third,
                    icon = cards[1].second.first,
                    iconTint = cards[1].second.second.first,
                    subtitleColor = cards[1].second.second.second,
                    modifier = Modifier.weight(1f)
                )
            }
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                KpiCard(
                    title = cards[2].first.first,
                    value = cards[2].first.second,
                    subtitle = cards[2].first.third,
                    icon = cards[2].second.first,
                    iconTint = cards[2].second.second.first,
                    subtitleColor = cards[2].second.second.second,
                    modifier = Modifier.weight(1f)
                )
                KpiCard(
                    title = cards[3].first.first,
                    value = cards[3].first.second,
                    subtitle = cards[3].first.third,
                    icon = cards[3].second.first,
                    iconTint = cards[3].second.second.first,
                    subtitleColor = cards[3].second.second.second,
                    modifier = Modifier.weight(1f)
                )
            }
        }
    }
}

@Composable
private fun KpiCard(
    title: String,
    value: String,
    subtitle: String,
    icon: ImageVector,
    iconTint: Color,
    subtitleColor: Color,
    modifier: Modifier = Modifier
) {
    val scheme = MaterialTheme.colorScheme
    ElevatedPulseCard(modifier = modifier) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.Top
            ) {
                Text(
                    text = title,
                    style = MaterialTheme.typography.labelMedium,
                    color = scheme.onSurfaceVariant,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis,
                    modifier = Modifier.weight(1f)
                )
                Spacer(modifier = Modifier.width(6.dp))
                Icon(
                    imageVector = icon,
                    contentDescription = null,
                    tint = iconTint,
                    modifier = Modifier.size(20.dp)
                )
            }
            Text(
                text = value,
                style = MaterialTheme.typography.headlineMedium.copy(fontFeatureSettings = "tnum"),
                color = scheme.onSurface,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
            Text(
                text = subtitle,
                style = MaterialTheme.typography.labelSmall.copy(fontFeatureSettings = "tnum"),
                color = subtitleColor,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
        }
    }
}

@Composable
private fun MembersTableCard(
    members: List<MemberUiModel>,
    totalMembersCount: Int,
    selectedMemberId: String?,
    searchQuery: String,
    activeFilter: MemberFilter,
    onSearchQueryChange: (String) -> Unit,
    onFilterChange: (MemberFilter) -> Unit,
    onSelectMember: (MemberUiModel) -> Unit,
    onAddMemberClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val scheme = MaterialTheme.colorScheme
    ElevatedPulseCard(modifier = modifier.fillMaxWidth()) {
        Column(modifier = Modifier.fillMaxWidth()) {
            // Toolbar: Search + Filter Chips
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                SearchPillField(
                    value = searchQuery,
                    onValueChange = onSearchQueryChange,
                    placeholder = stringResource(R.string.search_member_hint),
                    testTag = "member_search_input"
                )
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    FilterChipPill(
                        label = stringResource(R.string.filter_all),
                        selected = activeFilter == MemberFilter.ALL,
                        testTag = "filter_all",
                        onClick = { onFilterChange(MemberFilter.ALL) }
                    )
                    FilterChipPill(
                        label = stringResource(R.string.filter_overdue),
                        selected = activeFilter == MemberFilter.OVERDUE,
                        testTag = "filter_overdue",
                        onClick = { onFilterChange(MemberFilter.OVERDUE) }
                    )
                    FilterChipPill(
                        label = stringResource(R.string.filter_expiring),
                        selected = activeFilter == MemberFilter.EXPIRING,
                        testTag = "filter_expiring",
                        onClick = { onFilterChange(MemberFilter.EXPIRING) }
                    )
                    FilterChipPill(
                        label = stringResource(R.string.filter_active),
                        selected = activeFilter == MemberFilter.ACTIVE,
                        testTag = "filter_active",
                        onClick = { onFilterChange(MemberFilter.ACTIVE) }
                    )
                }
            }

            HorizontalDivider(color = scheme.surfaceContainer, thickness = 1.dp)

            // List Content or Empty State
            if (totalMembersCount == 0) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 24.dp, vertical = 44.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Icon(
                        imageVector = Icons.Rounded.GroupOff,
                        contentDescription = null,
                        tint = scheme.onSurfaceVariant,
                        modifier = Modifier.size(36.dp)
                    )
                    Text(
                        text = stringResource(R.string.empty_members_title),
                        style = MaterialTheme.typography.titleMedium,
                        color = scheme.onSurface,
                        textAlign = TextAlign.Center
                    )
                    Text(
                        text = stringResource(R.string.empty_members_desc),
                        style = MaterialTheme.typography.bodyMedium,
                        color = scheme.onSurfaceVariant,
                        textAlign = TextAlign.Center
                    )
                    Spacer(modifier = Modifier.height(4.dp))
                    Button(
                        onClick = onAddMemberClick,
                        shape = CircleShape,
                        colors = ButtonDefaults.buttonColors(
                            containerColor = scheme.primary,
                            contentColor = scheme.onPrimary
                        ),
                        modifier = Modifier
                            .height(48.dp)
                            .testTag("empty_add_member_button")
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.PersonAdd,
                            contentDescription = null,
                            modifier = Modifier.size(18.dp)
                        )
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(
                            text = stringResource(R.string.action_add_member_full),
                            style = MaterialTheme.typography.labelMedium
                        )
                    }
                }
            } else if (members.isEmpty()) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 24.dp, vertical = 36.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Icon(
                        imageVector = Icons.Rounded.Search,
                        contentDescription = null,
                        tint = scheme.onSurfaceVariant,
                        modifier = Modifier.size(32.dp)
                    )
                    Text(
                        text = stringResource(R.string.empty_filtered_title),
                        style = MaterialTheme.typography.titleMedium,
                        color = scheme.onSurface
                    )
                    Text(
                        text = stringResource(R.string.empty_filtered_desc),
                        style = MaterialTheme.typography.bodyMedium,
                        color = scheme.onSurfaceVariant,
                        textAlign = TextAlign.Center
                    )
                }
            } else {
                Column(modifier = Modifier.fillMaxWidth()) {
                    members.forEachIndexed { index, member ->
                        MemberRowItem(
                            member = member,
                            selected = member.id == selectedMemberId,
                            onClick = { onSelectMember(member) }
                        )
                        if (index < members.lastIndex) {
                            HorizontalDivider(color = scheme.surfaceContainer, thickness = 1.dp)
                        }
                    }
                }
            }

            // Table Footer
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(scheme.surfaceContainerLow.copy(alpha = 0.6f))
                    .padding(horizontal = 16.dp, vertical = 12.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = stringResource(R.string.table_count_label, members.size),
                    style = MaterialTheme.typography.labelSmall.copy(fontFeatureSettings = "tnum"),
                    color = scheme.onSurfaceVariant
                )
                AnimatedVisibility(visible = members.isNotEmpty()) {
                    Text(
                        text = stringResource(R.string.table_footer_hint),
                        style = MaterialTheme.typography.labelSmall,
                        color = scheme.onSurfaceVariant,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
            }
        }
    }
}

@Composable
private fun MemberRowItem(
    member: MemberUiModel,
    selected: Boolean,
    onClick: () -> Unit
) {
    val scheme = MaterialTheme.colorScheme
    val rowBg = if (selected) scheme.surfaceContainerLow else Color.Transparent

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .background(rowBg)
            .clickable(onClick = onClick)
            .padding(horizontal = 16.dp, vertical = 14.dp)
            .testTag("member_row_${member.id}"),
        verticalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            MemberInitialsAvatar(
                initials = member.initials,
                status = member.status,
                size = 40.dp
            )
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = member.name,
                    style = MaterialTheme.typography.labelLarge,
                    color = scheme.onSurface,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                Text(
                    text = member.phone,
                    style = MonoTextStyle,
                    color = scheme.onSurfaceVariant,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }
            MemberStatusBadge(
                status = member.status,
                isPendingLabel = member.isPendingLabel
            )
        }

        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(start = 52.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = "${member.plan} • ${member.expiryDate}",
                style = MaterialTheme.typography.bodyMedium.copy(fontFeatureSettings = "tnum"),
                color = scheme.onSurfaceVariant,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
                modifier = Modifier.weight(1f)
            )
            Spacer(modifier = Modifier.width(8.dp))
            Text(
                text = FormatUtils.formatSum(member.price),
                style = MaterialTheme.typography.labelLarge.copy(fontFeatureSettings = "tnum"),
                color = scheme.onSurface,
                maxLines = 1
            )
        }
    }
}

@Composable
private fun DirectoryCard(
    members: List<MemberUiModel>,
    searchQuery: String,
    onSearchQueryChange: (String) -> Unit,
    onPayClick: (MemberUiModel) -> Unit
) {
    val scheme = MaterialTheme.colorScheme
    ElevatedPulseCard(modifier = Modifier.fillMaxWidth()) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                Text(
                    text = stringResource(R.string.directory_title),
                    style = MaterialTheme.typography.titleLarge,
                    color = scheme.onSurface
                )
                Text(
                    text = stringResource(R.string.directory_subtitle),
                    style = MaterialTheme.typography.bodyMedium,
                    color = scheme.onSurfaceVariant
                )
            }

            SearchPillField(
                value = searchQuery,
                onValueChange = onSearchQueryChange,
                placeholder = stringResource(R.string.search_directory_hint),
                testTag = "directory_search_input"
            )

            if (members.isEmpty()) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(vertical = 32.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = stringResource(R.string.empty_directory_desc),
                        style = MaterialTheme.typography.bodyMedium,
                        color = scheme.onSurfaceVariant
                    )
                }
            } else {
                Column(modifier = Modifier.fillMaxWidth()) {
                    members.forEachIndexed { index, member ->
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(vertical = 12.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(12.dp)
                        ) {
                            MemberInitialsAvatar(
                                initials = member.initials,
                                status = member.status,
                                size = 40.dp
                            )
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = member.name,
                                    style = MaterialTheme.typography.labelLarge,
                                    color = scheme.onSurface,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                                Text(
                                    text = member.phone,
                                    style = MonoTextStyle,
                                    color = scheme.onSurfaceVariant,
                                    maxLines = 1
                                )
                                Text(
                                    text = "${member.plan} • ${member.expiryDate}",
                                    style = MaterialTheme.typography.labelSmall.copy(fontFeatureSettings = "tnum"),
                                    color = scheme.onSurfaceVariant
                                )
                            }
                            Button(
                                onClick = { onPayClick(member) },
                                shape = CircleShape,
                                colors = ButtonDefaults.buttonColors(
                                    containerColor = scheme.surfaceContainerLow,
                                    contentColor = scheme.primary
                                ),
                                elevation = ButtonDefaults.buttonElevation(0.dp, 0.dp),
                                contentPadding = PaddingValues(horizontal = 16.dp),
                                modifier = Modifier
                                    .height(48.dp)
                                    .testTag("dir_pay_button_${member.id}")
                            ) {
                                Text(
                                    text = stringResource(R.string.action_pay),
                                    style = MaterialTheme.typography.labelMedium
                                )
                            }
                        }
                        if (index < members.lastIndex) {
                            HorizontalDivider(color = scheme.surfaceContainer, thickness = 1.dp)
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun SearchPillField(
    value: String,
    onValueChange: (String) -> Unit,
    placeholder: String,
    testTag: String
) {
    val scheme = MaterialTheme.colorScheme
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clip(CircleShape)
            .background(scheme.surfaceContainerLow)
            .padding(horizontal = 16.dp, vertical = 12.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        Icon(
            imageVector = Icons.Rounded.Search,
            contentDescription = null,
            tint = scheme.onSurfaceVariant,
            modifier = Modifier.size(18.dp)
        )
        Box(modifier = Modifier.weight(1f)) {
            if (value.isEmpty()) {
                Text(
                    text = placeholder,
                    style = MaterialTheme.typography.bodyMedium,
                    color = scheme.onSurfaceVariant
                )
            }
            BasicTextField(
                value = value,
                onValueChange = onValueChange,
                singleLine = true,
                textStyle = MaterialTheme.typography.bodyMedium.copy(color = scheme.onSurface),
                cursorBrush = SolidColor(scheme.primary),
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag(testTag)
            )
        }
    }
}

@Composable
private fun FilterChipPill(
    label: String,
    selected: Boolean,
    testTag: String,
    onClick: () -> Unit
) {
    val scheme = MaterialTheme.colorScheme
    Surface(
        modifier = Modifier
            .minimumInteractiveComponentSize()
            .clip(CircleShape)
            .clickable(onClick = onClick)
            .testTag(testTag),
        shape = CircleShape,
        color = if (selected) scheme.primary else scheme.surfaceContainerLow,
        border = if (selected) null else BorderStroke(0.dp, Color.Transparent)
    ) {
        Box(
            modifier = Modifier.padding(horizontal = 14.dp, vertical = 9.dp),
            contentAlignment = Alignment.Center
        ) {
            Text(
                text = label,
                style = MaterialTheme.typography.labelMedium,
                color = if (selected) scheme.onPrimary else scheme.onSurfaceVariant,
                maxLines = 1
            )
        }
    }
}
