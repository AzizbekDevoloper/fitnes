package com.example.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsFocusedAsState
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.imePadding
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
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.rounded.CalendarToday
import androidx.compose.material.icons.rounded.PersonAdd
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.DatePicker
import androidx.compose.material3.DatePickerDialog
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.rememberDatePickerState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.input.KeyboardCapitalization
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.data.FormatUtils
import com.example.ui.components.ElevatedPulseCard
import com.example.ui.components.NumericAmountInput
import com.example.ui.components.SoftDivider
import com.example.ui.components.StatusBadgePill
import com.example.ui.components.SummaryMetricRow
import com.example.ui.theme.PulseTheme

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AddMemberScreen(
    todayLabel: String,
    onBack: () -> Unit,
    onSaveMember: (
        name: String,
        phone: String,
        gender: String,
        amountDigits: String,
        startDate: String,
        onSavedSuccess: () -> Unit
    ) -> Unit
) {
    BackHandler { onBack() }

    var name by remember { mutableStateOf("") }
    var phone by remember { mutableStateOf("") }
    var gender by remember { mutableStateOf("Erkak") }
    var amountDigits by remember { mutableStateOf("") }
    var startDate by remember { mutableStateOf(todayLabel) }
    var showDatePicker by remember { mutableStateOf(false) }

    val scheme = MaterialTheme.colorScheme
    val endDate = remember(startDate) { FormatUtils.addOneMonth(startDate) }
    val displayName = name.trim().ifEmpty { stringResource(R.string.summary_new_member) }
    val displayPhone = phone.trim().ifEmpty { stringResource(R.string.placeholder_phone) }
    val displayInitials = remember(name) { FormatUtils.computeInitials(name) }
    val amountValue = remember(amountDigits) { FormatUtils.parseAmountDigits(amountDigits) }

    if (showDatePicker) {
        val initialMillis = remember(startDate) {
            FormatUtils.parseUzDateToMillis(startDate) ?: System.currentTimeMillis()
        }
        val datePickerState = rememberDatePickerState(initialSelectedDateMillis = initialMillis)
        DatePickerDialog(
            onDismissRequest = { showDatePicker = false },
            confirmButton = {
                TextButton(
                    onClick = {
                        datePickerState.selectedDateMillis?.let { millis ->
                            startDate = FormatUtils.formatMillisToUzDate(millis)
                        }
                        showDatePicker = false
                    }
                ) {
                    Text(text = stringResource(R.string.action_understood))
                }
            },
            dismissButton = {
                TextButton(onClick = { showDatePicker = false }) {
                    Text(text = stringResource(R.string.action_cancel))
                }
            }
        ) {
            DatePicker(state = datePickerState)
        }
    }

    BoxWithConstraints(
        modifier = Modifier
            .fillMaxSize()
            .background(scheme.surface)
            .windowInsetsPadding(WindowInsets.statusBars)
            .windowInsetsPadding(WindowInsets.navigationBars)
            .imePadding()
    ) {
        val isExpanded = maxWidth >= 840.dp
        val maleLabel = stringResource(R.string.gender_male)
        val femaleLabel = stringResource(R.string.gender_female)

        Box(
            modifier = Modifier.fillMaxSize(),
            contentAlignment = Alignment.TopCenter
        ) {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .widthIn(max = 1280.dp)
                    .verticalScroll(rememberScrollState())
                    .padding(horizontal = if (isExpanded) 24.dp else 16.dp, vertical = if (isExpanded) 24.dp else 16.dp),
                verticalArrangement = Arrangement.spacedBy(20.dp)
            ) {
                // Contextual Header
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(14.dp)
                ) {
                    Surface(
                        onClick = onBack,
                        shape = CircleShape,
                        color = scheme.surfaceContainerLowest,
                        shadowElevation = 2.dp,
                        modifier = Modifier
                            .size(48.dp)
                            .testTag("add_member_back_button")
                    ) {
                        Box(contentAlignment = Alignment.Center) {
                            Icon(
                                imageVector = Icons.AutoMirrored.Rounded.ArrowBack,
                                contentDescription = stringResource(R.string.action_back_to_payments),
                                tint = scheme.onSurface,
                                modifier = Modifier.size(20.dp)
                            )
                        }
                    }
                    Column(
                        verticalArrangement = Arrangement.spacedBy(2.dp),
                        modifier = Modifier.weight(1f)
                    ) {
                        Text(
                            text = stringResource(R.string.add_member_title),
                            style = if (isExpanded) MaterialTheme.typography.headlineLarge else MaterialTheme.typography.headlineMedium,
                            color = scheme.onSurface
                        )
                        Text(
                            text = stringResource(R.string.add_member_subtitle),
                            style = MaterialTheme.typography.bodyMedium,
                            color = scheme.onSurfaceVariant
                        )
                    }
                }

                val formSections: @Composable (Modifier) -> Unit = { mod ->
                    Column(
                        modifier = mod,
                        verticalArrangement = Arrangement.spacedBy(16.dp)
                    ) {
                        // Section 1: Shaxsiy ma'lumotlar
                        ElevatedPulseCard(modifier = Modifier.fillMaxWidth()) {
                            Column(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(20.dp),
                                verticalArrangement = Arrangement.spacedBy(16.dp)
                            ) {
                                SectionHeaderRow(
                                    number = "1",
                                    title = stringResource(R.string.section_personal_info),
                                    trailing = stringResource(R.string.label_required_fields)
                                )

                                if (isExpanded) {
                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        horizontalArrangement = Arrangement.spacedBy(16.dp),
                                        verticalAlignment = Alignment.Top
                                    ) {
                                        SoftInputField(
                                            label = stringResource(R.string.label_full_name),
                                            value = name,
                                            onValueChange = { name = it },
                                            placeholder = stringResource(R.string.hint_full_name),
                                            keyboardOptions = KeyboardOptions(capitalization = KeyboardCapitalization.Words),
                                            testTag = "add_member_name_input",
                                            modifier = Modifier.weight(1f)
                                        )
                                        SoftInputField(
                                            label = stringResource(R.string.label_phone),
                                            value = phone,
                                            onValueChange = { phone = it },
                                            placeholder = stringResource(R.string.hint_phone),
                                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Phone),
                                            testTag = "add_member_phone_input",
                                            modifier = Modifier.weight(1f)
                                        )
                                        GenderToggle(
                                            label = stringResource(R.string.label_gender),
                                            selected = gender,
                                            maleLabel = maleLabel,
                                            femaleLabel = femaleLabel,
                                            onSelect = { gender = it },
                                            modifier = Modifier.weight(1f)
                                        )
                                    }
                                } else {
                                    SoftInputField(
                                        label = stringResource(R.string.label_full_name),
                                        value = name,
                                        onValueChange = { name = it },
                                        placeholder = stringResource(R.string.hint_full_name),
                                        keyboardOptions = KeyboardOptions(capitalization = KeyboardCapitalization.Words),
                                        testTag = "add_member_name_input"
                                    )
                                    SoftInputField(
                                        label = stringResource(R.string.label_phone),
                                        value = phone,
                                        onValueChange = { phone = it },
                                        placeholder = stringResource(R.string.hint_phone),
                                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Phone),
                                        testTag = "add_member_phone_input"
                                    )
                                    GenderToggle(
                                        label = stringResource(R.string.label_gender),
                                        selected = gender,
                                        maleLabel = maleLabel,
                                        femaleLabel = femaleLabel,
                                        onSelect = { gender = it }
                                    )
                                }
                            }
                        }

                        // Section 2: To'lov summasi
                        ElevatedPulseCard(modifier = Modifier.fillMaxWidth()) {
                            Column(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(20.dp),
                                verticalArrangement = Arrangement.spacedBy(14.dp)
                            ) {
                                SectionHeaderRow(
                                    number = "2",
                                    title = stringResource(R.string.label_payment_amount),
                                    trailing = stringResource(R.string.plan_monthly)
                                )
                                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                                    Text(
                                        text = stringResource(R.string.label_payment_amount),
                                        style = MaterialTheme.typography.labelMedium,
                                        color = scheme.onSurface
                                    )
                                    NumericAmountInput(
                                        digitsValue = amountDigits,
                                        onDigitsChange = { amountDigits = it },
                                        largeText = true,
                                        testTag = "add_member_amount_input"
                                    )
                                    Text(
                                        text = stringResource(R.string.hint_amount_example),
                                        style = MaterialTheme.typography.labelSmall,
                                        color = scheme.onSurfaceVariant
                                    )
                                }
                            }
                        }

                        // Section 3: Boshlanish sanasi
                        ElevatedPulseCard(modifier = Modifier.fillMaxWidth()) {
                            Column(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(20.dp),
                                verticalArrangement = Arrangement.spacedBy(14.dp)
                            ) {
                                SectionHeaderRow(
                                    number = "3",
                                    title = stringResource(R.string.section_start_date),
                                    trailing = null
                                )
                                Column(
                                    verticalArrangement = Arrangement.spacedBy(6.dp),
                                    modifier = Modifier.widthIn(max = 320.dp)
                                ) {
                                    Text(
                                        text = stringResource(R.string.label_start_date),
                                        style = MaterialTheme.typography.labelMedium,
                                        color = scheme.onSurface
                                    )
                                    Row(
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .height(48.dp)
                                            .clip(RoundedCornerShape(12.dp))
                                            .background(scheme.surfaceContainerLow)
                                            .clickable { showDatePicker = true }
                                            .padding(horizontal = 16.dp)
                                            .testTag("start_date_picker_field"),
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.SpaceBetween
                                    ) {
                                        Text(
                                            text = startDate,
                                            style = MaterialTheme.typography.bodyMedium.copy(fontFeatureSettings = "tnum"),
                                            color = scheme.onSurface
                                        )
                                        Icon(
                                            imageVector = Icons.Rounded.CalendarToday,
                                            contentDescription = null,
                                            tint = scheme.primary,
                                            modifier = Modifier.size(18.dp)
                                        )
                                    }
                                }
                            }
                        }
                    }
                }

                val summaryCard: @Composable (Modifier) -> Unit = { mod ->
                    val semantic = PulseTheme.semanticColors
                    ElevatedPulseCard(modifier = mod.fillMaxWidth()) {
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(20.dp),
                            verticalArrangement = Arrangement.spacedBy(16.dp)
                        ) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(12.dp),
                                    modifier = Modifier.weight(1f)
                                ) {
                                    Box(
                                        modifier = Modifier
                                            .size(44.dp)
                                            .clip(CircleShape)
                                            .background(scheme.primary),
                                        contentAlignment = Alignment.Center
                                    ) {
                                        Text(
                                            text = displayInitials,
                                            style = MaterialTheme.typography.labelLarge,
                                            color = scheme.onPrimary
                                        )
                                    }
                                    Column(modifier = Modifier.weight(1f)) {
                                        Text(
                                            text = stringResource(R.string.summary_new_member).uppercase(),
                                            style = MaterialTheme.typography.labelSmall,
                                            color = scheme.primary,
                                            maxLines = 1
                                        )
                                        Text(
                                            text = displayName,
                                            style = MaterialTheme.typography.titleLarge,
                                            color = scheme.onSurface,
                                            maxLines = 1,
                                            overflow = TextOverflow.Ellipsis
                                        )
                                    }
                                }
                                Spacer(modifier = Modifier.width(8.dp))
                                StatusBadgePill(
                                    label = stringResource(R.string.status_will_pay),
                                    containerColor = semantic.successContainer,
                                    contentColor = semantic.onSuccessContainer,
                                    dotColor = semantic.success
                                )
                            }

                            Column(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clip(RoundedCornerShape(12.dp))
                                    .background(scheme.surfaceContainerLow)
                                    .padding(14.dp),
                                verticalArrangement = Arrangement.spacedBy(10.dp)
                            ) {
                                SummaryMetricRow(
                                    label = stringResource(R.string.col_phone),
                                    value = displayPhone,
                                    isMono = true
                                )
                                SummaryMetricRow(
                                    label = stringResource(R.string.label_validity_period),
                                    value = "$startDate — $endDate"
                                )
                                SoftDivider()
                                SummaryMetricRow(
                                    label = stringResource(R.string.label_total_payment),
                                    value = FormatUtils.formatSum(amountValue),
                                    isHighlight = true
                                )
                            }

                            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                                Button(
                                    onClick = {
                                        onSaveMember(name, phone, gender, amountDigits, startDate) {
                                            name = ""
                                            phone = ""
                                            amountDigits = ""
                                        }
                                    },
                                    shape = CircleShape,
                                    colors = ButtonDefaults.buttonColors(
                                        containerColor = scheme.primary,
                                        contentColor = scheme.onPrimary
                                    ),
                                    contentPadding = PaddingValues(horizontal = 24.dp),
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .height(48.dp)
                                        .testTag("submit_member_button")
                                ) {
                                    Icon(
                                        imageVector = Icons.Rounded.PersonAdd,
                                        contentDescription = null,
                                        modifier = Modifier.size(20.dp)
                                    )
                                    Spacer(modifier = Modifier.width(8.dp))
                                    Text(
                                        text = stringResource(R.string.action_save_member),
                                        style = MaterialTheme.typography.labelLarge
                                    )
                                }

                                Button(
                                    onClick = onBack,
                                    shape = CircleShape,
                                    colors = ButtonDefaults.buttonColors(
                                        containerColor = scheme.surfaceContainerLow,
                                        contentColor = scheme.primary
                                    ),
                                    elevation = ButtonDefaults.buttonElevation(0.dp, 0.dp),
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .height(48.dp)
                                        .testTag("cancel_add_member_button")
                                ) {
                                    Text(
                                        text = stringResource(R.string.action_cancel),
                                        style = MaterialTheme.typography.labelLarge
                                    )
                                }
                            }
                        }
                    }
                }

                if (isExpanded) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(16.dp),
                        verticalAlignment = Alignment.Top
                    ) {
                        formSections(Modifier.weight(2f))
                        summaryCard(Modifier.weight(1f))
                    }
                } else {
                    formSections(Modifier.fillMaxWidth())
                    summaryCard(Modifier.fillMaxWidth())
                }

                Spacer(modifier = Modifier.height(12.dp))
            }
        }
    }
}

@Composable
private fun SectionHeaderRow(
    number: String,
    title: String,
    trailing: String?
) {
    val scheme = MaterialTheme.colorScheme
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(10.dp),
            modifier = Modifier.weight(1f)
        ) {
            Box(
                modifier = Modifier
                    .size(32.dp)
                    .clip(CircleShape)
                    .background(scheme.surfaceContainerLow),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = number,
                    style = MaterialTheme.typography.labelMedium,
                    color = scheme.primary
                )
            }
            Text(
                text = title,
                style = MaterialTheme.typography.titleLarge,
                color = scheme.onSurface,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
        }
        if (trailing != null) {
            Text(
                text = trailing,
                style = MaterialTheme.typography.labelSmall,
                color = scheme.onSurfaceVariant,
                maxLines = 1
            )
        }
    }
}

@Composable
private fun SoftInputField(
    label: String,
    value: String,
    onValueChange: (String) -> Unit,
    placeholder: String,
    keyboardOptions: KeyboardOptions = KeyboardOptions.Default,
    testTag: String,
    modifier: Modifier = Modifier
) {
    val interactionSource = remember { MutableInteractionSource() }
    val isFocused by interactionSource.collectIsFocusedAsState()
    val scheme = MaterialTheme.colorScheme

    Column(
        modifier = modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(6.dp)
    ) {
        Text(
            text = label,
            style = MaterialTheme.typography.labelMedium,
            color = scheme.onSurface
        )
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(48.dp)
                .clip(RoundedCornerShape(12.dp))
                .background(scheme.surfaceContainerLow)
                .then(
                    if (isFocused) Modifier.border(2.dp, scheme.primary, RoundedCornerShape(12.dp))
                    else Modifier
                )
                .padding(horizontal = 16.dp),
            contentAlignment = Alignment.CenterStart
        ) {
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
                keyboardOptions = keyboardOptions,
                textStyle = MaterialTheme.typography.bodyMedium.copy(
                    color = scheme.onSurface,
                    fontFeatureSettings = "tnum"
                ),
                cursorBrush = SolidColor(scheme.primary),
                interactionSource = interactionSource,
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag(testTag)
            )
        }
    }
}

@Composable
private fun GenderToggle(
    label: String,
    selected: String,
    maleLabel: String,
    femaleLabel: String,
    onSelect: (String) -> Unit,
    modifier: Modifier = Modifier
) {
    val scheme = MaterialTheme.colorScheme
    Column(
        modifier = modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(6.dp)
    ) {
        Text(
            text = label,
            style = MaterialTheme.typography.labelMedium,
            color = scheme.onSurface
        )
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .height(48.dp)
                .clip(CircleShape)
                .background(scheme.surfaceContainerLow)
                .padding(4.dp),
            horizontalArrangement = Arrangement.spacedBy(4.dp)
        ) {
            GenderPillOption(
                label = maleLabel,
                selected = selected == maleLabel,
                onClick = { onSelect(maleLabel) },
                testTag = "gender_male_button",
                modifier = Modifier.weight(1f)
            )
            GenderPillOption(
                label = femaleLabel,
                selected = selected == femaleLabel,
                onClick = { onSelect(femaleLabel) },
                testTag = "gender_female_button",
                modifier = Modifier.weight(1f)
            )
        }
    }
}

@Composable
private fun GenderPillOption(
    label: String,
    selected: Boolean,
    onClick: () -> Unit,
    testTag: String,
    modifier: Modifier = Modifier
) {
    val scheme = MaterialTheme.colorScheme
    Box(
        modifier = modifier
            .fillMaxSize()
            .clip(CircleShape)
            .background(if (selected) scheme.primary else Color.Transparent)
            .clickable(onClick = onClick)
            .testTag(testTag),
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
