package com.example.ui.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsFocusedAsState
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.Error
import androidx.compose.material.icons.rounded.FitnessCenter
import androidx.compose.material.icons.rounded.Payments
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.TextRange
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.TextFieldValue
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import com.example.R
import com.example.data.FormatUtils
import com.example.data.MembershipStatus
import com.example.ui.theme.MonoTextStyle
import com.example.ui.theme.PulseTheme
import com.example.ui.viewmodel.FeedbackModalState
import com.example.ui.viewmodel.FeedbackType

@Composable
fun BrandHeaderBadge(
    modifier: Modifier = Modifier,
    compact: Boolean = false
) {
    Row(
        modifier = modifier,
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        Box(
            modifier = Modifier
                .size(if (compact) 38.dp else 40.dp)
                .clip(CircleShape)
                .background(MaterialTheme.colorScheme.primary),
            contentAlignment = Alignment.Center
        ) {
            Icon(
                imageVector = Icons.Rounded.FitnessCenter,
                contentDescription = stringResource(R.string.app_name),
                tint = MaterialTheme.colorScheme.onPrimary,
                modifier = Modifier.size(20.dp)
            )
        }
        Column {
            Text(
                text = stringResource(R.string.app_name),
                style = MaterialTheme.typography.titleLarge,
                color = MaterialTheme.colorScheme.onSurface,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
            Text(
                text = stringResource(R.string.brand_subtitle),
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
        }
    }
}

@Composable
fun StatusBadgePill(
    label: String,
    containerColor: Color,
    contentColor: Color,
    dotColor: Color,
    modifier: Modifier = Modifier
) {
    Row(
        modifier = modifier
            .clip(CircleShape)
            .background(containerColor)
            .padding(horizontal = 10.dp, vertical = 5.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(6.dp)
    ) {
        Box(
            modifier = Modifier
                .size(6.dp)
                .clip(CircleShape)
                .background(dotColor)
        )
        Text(
            text = label,
            style = MaterialTheme.typography.labelSmall,
            color = contentColor,
            maxLines = 1,
            softWrap = false,
            overflow = TextOverflow.Ellipsis
        )
    }
}

@Composable
fun MemberStatusBadge(
    status: MembershipStatus,
    isPendingLabel: Boolean,
    modifier: Modifier = Modifier
) {
    val semantic = PulseTheme.semanticColors
    val scheme = MaterialTheme.colorScheme
    when (status) {
        MembershipStatus.ACTIVE -> StatusBadgePill(
            label = stringResource(R.string.status_active),
            containerColor = semantic.successContainer,
            contentColor = semantic.onSuccessContainer,
            dotColor = semantic.success,
            modifier = modifier
        )
        MembershipStatus.EXPIRING -> StatusBadgePill(
            label = stringResource(R.string.status_expiring),
            containerColor = semantic.warningContainer,
            contentColor = semantic.onWarningContainer,
            dotColor = semantic.warning,
            modifier = modifier
        )
        MembershipStatus.OVERDUE -> StatusBadgePill(
            label = stringResource(
                if (isPendingLabel) R.string.status_waiting else R.string.status_overdue
            ),
            containerColor = scheme.errorContainer,
            contentColor = scheme.onErrorContainer,
            dotColor = scheme.error,
            modifier = modifier
        )
    }
}

@Composable
fun MemberInitialsAvatar(
    initials: String,
    status: MembershipStatus,
    size: Dp = 40.dp,
    modifier: Modifier = Modifier
) {
    val semantic = PulseTheme.semanticColors
    val scheme = MaterialTheme.colorScheme
    val (bg, fg) = when (status) {
        MembershipStatus.ACTIVE -> semantic.successContainer to semantic.onSuccessContainer
        MembershipStatus.EXPIRING -> semantic.warningContainer to semantic.onWarningContainer
        MembershipStatus.OVERDUE -> scheme.errorContainer to scheme.onErrorContainer
    }
    Box(
        modifier = modifier
            .size(size)
            .clip(CircleShape)
            .background(bg),
        contentAlignment = Alignment.Center
    ) {
        Text(
            text = initials,
            style = MaterialTheme.typography.labelMedium,
            color = fg,
            maxLines = 1
        )
    }
}

@Composable
fun NumericAmountInput(
    digitsValue: String,
    onDigitsChange: (String) -> Unit,
    isError: Boolean = false,
    largeText: Boolean = false,
    testTag: String = "amount_input",
    modifier: Modifier = Modifier
) {
    val interactionSource = remember { MutableInteractionSource() }
    val isFocused by interactionSource.collectIsFocusedAsState()
    val scheme = MaterialTheme.colorScheme

    val formatted = remember(digitsValue) {
        val numeric = FormatUtils.parseAmountDigits(digitsValue)
        if (numeric > 0L) FormatUtils.formatNumberWithSpaces(numeric) else ""
    }

    val borderColor = when {
        isError -> scheme.error
        isFocused -> scheme.primary
        else -> scheme.outlineVariant
    }
    val borderWidth = if (isError || isFocused) 2.dp else 1.dp

    Surface(
        modifier = modifier
            .fillMaxWidth()
            .border(borderWidth, borderColor, RoundedCornerShape(12.dp)),
        shape = RoundedCornerShape(12.dp),
        color = scheme.surfaceContainerLowest
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 14.dp, vertical = if (largeText) 14.dp else 12.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Icon(
                imageVector = Icons.Rounded.Payments,
                contentDescription = null,
                tint = scheme.onSurfaceVariant,
                modifier = Modifier.size(if (largeText) 22.dp else 20.dp)
            )
            Spacer(modifier = Modifier.width(12.dp))
            Box(modifier = Modifier.weight(1f)) {
                if (formatted.isEmpty()) {
                    Text(
                        text = "0",
                        style = (if (largeText) MaterialTheme.typography.headlineMedium else MaterialTheme.typography.titleLarge)
                            .copy(fontFeatureSettings = "tnum"),
                        color = scheme.outline
                    )
                }
                BasicTextField(
                    value = TextFieldValue(
                        text = formatted,
                        selection = TextRange(formatted.length)
                    ),
                    onValueChange = { newVal ->
                        onDigitsChange(newVal.text.filter { it.isDigit() }.take(12))
                    },
                    singleLine = true,
                    textStyle = (if (largeText) MaterialTheme.typography.headlineMedium else MaterialTheme.typography.titleLarge)
                        .copy(
                            color = scheme.onSurface,
                            fontFeatureSettings = "tnum"
                        ),
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                    cursorBrush = SolidColor(scheme.primary),
                    interactionSource = interactionSource,
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag(testTag)
                )
            }
            Spacer(modifier = Modifier.width(10.dp))
            Box(
                modifier = Modifier
                    .width(1.dp)
                    .height(22.dp)
                    .background(scheme.outlineVariant.copy(alpha = 0.6f))
            )
            Spacer(modifier = Modifier.width(12.dp))
            Text(
                text = stringResource(R.string.currency_som),
                style = MaterialTheme.typography.labelMedium,
                color = scheme.onSurfaceVariant
            )
        }
    }
}

@Composable
fun FeedbackModalDialog(
    state: FeedbackModalState,
    onDismiss: () -> Unit,
    onViewDirectory: (() -> Unit)? = null
) {
    val semantic = PulseTheme.semanticColors
    val scheme = MaterialTheme.colorScheme
    val isSuccess = state.type == FeedbackType.SUCCESS

    val iconBg = if (isSuccess) semantic.successContainer else scheme.errorContainer
    val iconFg = if (isSuccess) semantic.onSuccessContainer else scheme.onErrorContainer
    val pillText = stringResource(
        if (isSuccess) R.string.feedback_pill_success else R.string.feedback_pill_error
    )

    Dialog(
        onDismissRequest = onDismiss,
        properties = DialogProperties(usePlatformDefaultWidth = false)
    ) {
        Surface(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 24.dp)
                .testTag("feedback_modal"),
            shape = RoundedCornerShape(16.dp),
            color = scheme.surfaceContainerLowest,
            shadowElevation = 16.dp
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(24.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Box(
                    modifier = Modifier
                        .size(56.dp)
                        .clip(CircleShape)
                        .background(iconBg),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = if (isSuccess) Icons.Rounded.CheckCircle else Icons.Rounded.Error,
                        contentDescription = null,
                        tint = iconFg,
                        modifier = Modifier.size(28.dp)
                    )
                }

                Box(
                    modifier = Modifier
                        .clip(CircleShape)
                        .background(iconBg)
                        .padding(horizontal = 12.dp, vertical = 4.dp)
                ) {
                    Text(
                        text = pillText,
                        style = MaterialTheme.typography.labelSmall,
                        color = iconFg
                    )
                }

                Text(
                    text = state.title,
                    style = MaterialTheme.typography.headlineMedium,
                    color = scheme.onSurface,
                    textAlign = TextAlign.Center
                )

                Text(
                    text = state.message,
                    style = MaterialTheme.typography.bodyMedium,
                    color = scheme.onSurfaceVariant,
                    textAlign = TextAlign.Center
                )

                if (state.details.isNotEmpty()) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(12.dp))
                            .background(scheme.surfaceContainerLow)
                            .padding(16.dp),
                        verticalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        state.details.forEach { row ->
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text(
                                    text = row.label,
                                    style = MaterialTheme.typography.labelSmall,
                                    color = scheme.onSurfaceVariant
                                )
                                Text(
                                    text = row.value,
                                    style = when {
                                        row.isHighlight -> MaterialTheme.typography.titleMedium.copy(
                                            fontFeatureSettings = "tnum"
                                        )
                                        row.isMono -> MonoTextStyle
                                        else -> MaterialTheme.typography.labelMedium.copy(
                                            fontFeatureSettings = "tnum"
                                        )
                                    },
                                    color = if (row.isHighlight) scheme.primary else scheme.onSurface,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                            }
                        }
                    }
                }

                Spacer(modifier = Modifier.height(4.dp))

                if (state.showDirectoryAction && onViewDirectory != null) {
                    Button(
                        onClick = onViewDirectory,
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(48.dp)
                            .testTag("feedback_view_directory_button"),
                        shape = CircleShape,
                        colors = ButtonDefaults.buttonColors(
                            containerColor = scheme.primary,
                            contentColor = scheme.onPrimary
                        ),
                        contentPadding = PaddingValues(horizontal = 24.dp)
                    ) {
                        Text(
                            text = stringResource(R.string.action_view_directory),
                            style = MaterialTheme.typography.labelLarge
                        )
                    }
                    Button(
                        onClick = onDismiss,
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(48.dp)
                            .testTag("feedback_close_button"),
                        shape = CircleShape,
                        colors = ButtonDefaults.buttonColors(
                            containerColor = scheme.surfaceContainerLow,
                            contentColor = scheme.primary
                        ),
                        elevation = ButtonDefaults.buttonElevation(0.dp, 0.dp)
                    ) {
                        Text(
                            text = stringResource(R.string.action_understood),
                            style = MaterialTheme.typography.labelLarge
                        )
                    }
                } else {
                    Button(
                        onClick = onDismiss,
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(48.dp)
                            .testTag("feedback_close_button"),
                        shape = CircleShape,
                        colors = ButtonDefaults.buttonColors(
                            containerColor = scheme.primary,
                            contentColor = scheme.onPrimary
                        )
                    ) {
                        Text(
                            text = stringResource(R.string.action_understood),
                            style = MaterialTheme.typography.labelLarge
                        )
                    }
                }
            }
        }
    }
}

@Composable
fun ElevatedPulseCard(
    modifier: Modifier = Modifier,
    border: BorderStroke? = null,
    content: @Composable () -> Unit
) {
    Surface(
        modifier = modifier,
        shape = RoundedCornerShape(16.dp),
        color = MaterialTheme.colorScheme.surfaceContainerLowest,
        shadowElevation = 2.dp,
        border = border,
        content = content
    )
}

@Composable
fun SummaryMetricRow(
    label: String,
    value: String,
    isMono: Boolean = false,
    isHighlight: Boolean = false
) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(
            text = label,
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
        Text(
            text = value,
            style = when {
                isHighlight -> MaterialTheme.typography.headlineMedium.copy(fontFeatureSettings = "tnum")
                isMono -> MonoTextStyle
                else -> MaterialTheme.typography.labelMedium.copy(fontFeatureSettings = "tnum")
            },
            color = if (isHighlight) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurface,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis
        )
    }
}

@Composable
fun SoftDivider(modifier: Modifier = Modifier) {
    HorizontalDivider(
        modifier = modifier,
        thickness = 1.dp,
        color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.4f)
    )
}
