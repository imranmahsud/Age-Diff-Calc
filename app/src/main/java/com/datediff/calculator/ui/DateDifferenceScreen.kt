package com.datediff.calculator.ui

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
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.CalendarMonth
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.SwapVert
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CenterAlignedTopAppBar
import androidx.compose.material3.DatePicker
import androidx.compose.material3.DatePickerDialog
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilledTonalIconButton
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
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
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.datediff.calculator.DateDifference
import com.datediff.calculator.DateInputFields
import com.datediff.calculator.DateParseResult
import com.datediff.calculator.calculateDifference
import com.datediff.calculator.localDateToUtcMillis
import com.datediff.calculator.parseDateFields
import com.datediff.calculator.utcMillisToLocalDate
import java.text.NumberFormat
import java.time.LocalDate
import java.time.format.DateTimeFormatter
import java.util.Locale

private enum class ActiveDateTarget {
    FROM,
    TO
}

private val displayDateFormatter: DateTimeFormatter =
    DateTimeFormatter.ofPattern("EEE, dd MMM yyyy", Locale.getDefault())

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun DateDifferenceScreen() {
    val today = remember { LocalDate.now() }
    val todayFields = remember(today) { DateInputFields.fromLocalDate(today) }

    var fromFields by remember { mutableStateOf(DateInputFields()) }
    var toFields by remember { mutableStateOf(todayFields) }
    var pickerTarget by remember { mutableStateOf<ActiveDateTarget?>(null) }

    val fromParse = remember(fromFields) { parseDateFields(fromFields) }
    val toParse = remember(toFields) { parseDateFields(toFields) }

    val difference = remember(fromParse, toParse) {
        if (fromParse is DateParseResult.Valid && toParse is DateParseResult.Valid) {
            calculateDifference(fromParse.date, toParse.date)
        } else {
            null
        }
    }

    Scaffold(
        topBar = {
            CenterAlignedTopAppBar(
                title = { Text("Dates Diff") }
            )
        }
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .padding(horizontal = 16.dp, vertical = 8.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            DateInputCard(
                label = "From Date",
                fields = fromFields,
                parseResult = fromParse,
                actionLabel = if (!fromFields.isBlank()) "Clear" else null,
                onActionClick = { fromFields = DateInputFields() },
                onFieldsChange = { fromFields = it },
                onCalendarClick = { pickerTarget = ActiveDateTarget.FROM }
            )

            DateInputCard(
                label = "To Date",
                fields = toFields,
                parseResult = toParse,
                actionLabel = if (toFields != todayFields) "Today" else null,
                onActionClick = { toFields = todayFields },
                onFieldsChange = { toFields = it },
                onCalendarClick = { pickerTarget = ActiveDateTarget.TO }
            )

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                OutlinedButton(
                    onClick = {
                        fromFields = DateInputFields()
                        toFields = todayFields
                    },
                    modifier = Modifier.weight(1f)
                ) {
                    Icon(
                        imageVector = Icons.Default.Refresh,
                        contentDescription = null
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Text("Reset")
                }

                OutlinedButton(
                    onClick = {
                        val temp = fromFields
                        fromFields = toFields
                        toFields = temp
                    },
                    modifier = Modifier.weight(1f)
                ) {
                    Icon(
                        imageVector = Icons.Default.SwapVert,
                        contentDescription = null
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Text("Swap")
                }
            }

            if (difference != null) {
                ResultCard(difference = difference)
            }
        }
    }

    val currentTarget = pickerTarget
    if (currentTarget != null) {
        val initialDate = when (currentTarget) {
            ActiveDateTarget.FROM -> (fromParse as? DateParseResult.Valid)?.date ?: today
            ActiveDateTarget.TO -> (toParse as? DateParseResult.Valid)?.date ?: today
        }
        val datePickerState = rememberDatePickerState(
            initialSelectedDateMillis = localDateToUtcMillis(initialDate)
        )

        DatePickerDialog(
            onDismissRequest = { pickerTarget = null },
            confirmButton = {
                TextButton(
                    onClick = {
                        val selectedMillis = datePickerState.selectedDateMillis
                        if (selectedMillis != null) {
                            val selectedFields = DateInputFields.fromLocalDate(
                                utcMillisToLocalDate(selectedMillis)
                            )
                            when (currentTarget) {
                                ActiveDateTarget.FROM -> fromFields = selectedFields
                                ActiveDateTarget.TO -> toFields = selectedFields
                            }
                        }
                        pickerTarget = null
                    }
                ) {
                    Text("OK")
                }
            },
            dismissButton = {
                TextButton(onClick = { pickerTarget = null }) {
                    Text("Cancel")
                }
            }
        ) {
            DatePicker(state = datePickerState)
        }
    }
}

@Composable
private fun DateInputCard(
    label: String,
    fields: DateInputFields,
    parseResult: DateParseResult,
    actionLabel: String?,
    onActionClick: () -> Unit,
    onFieldsChange: (DateInputFields) -> Unit,
    onCalendarClick: () -> Unit
) {
    val monthFocus = remember { FocusRequester() }
    val yearFocus = remember { FocusRequester() }
    val focusManager = LocalFocusManager.current
    val isError = parseResult is DateParseResult.Invalid

    Card(
        modifier = Modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.45f)
        )
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(14.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(36.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Text(
                        text = label,
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.SemiBold
                    )
                    Text(
                        text = "DD / MM / YYYY",
                        style = MaterialTheme.typography.labelMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }

                if (actionLabel != null) {
                    TextButton(
                        onClick = onActionClick,
                        contentPadding = PaddingValues(horizontal = 8.dp, vertical = 0.dp)
                    ) {
                        Text(actionLabel)
                    }
                }
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                OutlinedTextField(
                    value = fields.day,
                    onValueChange = { raw ->
                        val filtered = raw.filter { it.isDigit() }.take(2)
                        onFieldsChange(fields.copy(day = filtered))
                        if (filtered.length == 2 && fields.day.length < 2) {
                            monthFocus.requestFocus()
                        }
                    },
                    modifier = Modifier.weight(1f),
                    label = { Text("DD") },
                    placeholder = { Text("DD") },
                    singleLine = true,
                    isError = isError,
                    keyboardOptions = KeyboardOptions(
                        keyboardType = KeyboardType.Number,
                        imeAction = ImeAction.Next
                    ),
                    keyboardActions = KeyboardActions(
                        onNext = { monthFocus.requestFocus() }
                    )
                )

                Text(
                    text = "/",
                    style = MaterialTheme.typography.titleLarge,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )

                OutlinedTextField(
                    value = fields.month,
                    onValueChange = { raw ->
                        val filtered = raw.filter { it.isDigit() }.take(2)
                        onFieldsChange(fields.copy(month = filtered))
                        if (filtered.length == 2 && fields.month.length < 2) {
                            yearFocus.requestFocus()
                        }
                    },
                    modifier = Modifier
                        .weight(1f)
                        .focusRequester(monthFocus),
                    label = { Text("MM") },
                    placeholder = { Text("MM") },
                    singleLine = true,
                    isError = isError,
                    keyboardOptions = KeyboardOptions(
                        keyboardType = KeyboardType.Number,
                        imeAction = ImeAction.Next
                    ),
                    keyboardActions = KeyboardActions(
                        onNext = { yearFocus.requestFocus() }
                    )
                )

                Text(
                    text = "/",
                    style = MaterialTheme.typography.titleLarge,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )

                OutlinedTextField(
                    value = fields.year,
                    onValueChange = { raw ->
                        val filtered = raw.filter { it.isDigit() }.take(4)
                        onFieldsChange(fields.copy(year = filtered))
                    },
                    modifier = Modifier
                        .weight(1.45f)
                        .focusRequester(yearFocus),
                    label = { Text("YYYY") },
                    placeholder = { Text("YYYY") },
                    singleLine = true,
                    isError = isError,
                    keyboardOptions = KeyboardOptions(
                        keyboardType = KeyboardType.Number,
                        imeAction = ImeAction.Done
                    ),
                    keyboardActions = KeyboardActions(
                        onDone = { focusManager.clearFocus() }
                    )
                )

                FilledTonalIconButton(onClick = onCalendarClick) {
                    Icon(
                        imageVector = Icons.Default.CalendarMonth,
                        contentDescription = "Pick $label from calendar"
                    )
                }
            }

            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(18.dp),
                contentAlignment = Alignment.CenterStart
            ) {
                when (parseResult) {
                    is DateParseResult.Valid -> {
                        Text(
                            text = parseResult.date.format(displayDateFormatter),
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.primary,
                            maxLines = 1
                        )
                    }
                    is DateParseResult.Invalid -> {
                        Text(
                            text = parseResult.message,
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.error,
                            maxLines = 1
                        )
                    }
                    DateParseResult.Incomplete -> Unit
                }
            }
        }
    }
}

@Composable
private fun ResultCard(difference: DateDifference) {
    val numberFormat = remember { NumberFormat.getIntegerInstance() }

    Card(
        modifier = Modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.5f)
        )
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(14.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(24.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "Difference",
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.SemiBold,
                    color = MaterialTheme.colorScheme.onPrimaryContainer
                )
                if (difference.isReversed) {
                    Text(
                        text = "Reversed (abs)",
                        style = MaterialTheme.typography.labelMedium,
                        color = MaterialTheme.colorScheme.onPrimaryContainer.copy(alpha = 0.75f)
                    )
                }
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceEvenly
            ) {
                SummaryUnitColumn(
                    value = difference.years,
                    singular = "Year",
                    plural = "Years",
                    modifier = Modifier.weight(1f)
                )
                SummaryUnitColumn(
                    value = difference.months,
                    singular = "Month",
                    plural = "Months",
                    modifier = Modifier.weight(1f)
                )
                SummaryUnitColumn(
                    value = difference.days,
                    singular = "Day",
                    plural = "Days",
                    modifier = Modifier.weight(1f)
                )
            }

            HorizontalDivider(
                color = MaterialTheme.colorScheme.onPrimaryContainer.copy(alpha = 0.15f)
            )

            Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                BreakdownRow(
                    label = "Total Days",
                    value = "${numberFormat.format(difference.totalDays)} ${pluralize(difference.totalDays, "day", "days")}"
                )
                BreakdownRow(
                    label = "Weeks & Days",
                    value = "${numberFormat.format(difference.totalWeeks)} ${pluralize(difference.totalWeeks, "week", "weeks")}, " +
                        "${difference.remainingDaysAfterWeeks} ${pluralize(difference.remainingDaysAfterWeeks, "day", "days")}"
                )
                BreakdownRow(
                    label = "Total Months & Days",
                    value = "${numberFormat.format(difference.totalMonths)} ${pluralize(difference.totalMonths, "month", "months")}, " +
                        "${difference.remainingDaysAfterMonths} ${pluralize(difference.remainingDaysAfterMonths.toLong(), "day", "days")}"
                )
            }
        }
    }
}

@Composable
private fun SummaryUnitColumn(
    value: Int,
    singular: String,
    plural: String,
    modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier,
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Text(
            text = value.toString(),
            style = MaterialTheme.typography.displaySmall.copy(
                fontFeatureSettings = "tnum"
            ),
            fontWeight = FontWeight.Bold,
            color = MaterialTheme.colorScheme.primary,
            textAlign = TextAlign.Center
        )
        Spacer(modifier = Modifier.height(2.dp))
        Text(
            text = pluralize(value.toLong(), singular, plural),
            style = MaterialTheme.typography.labelLarge,
            color = MaterialTheme.colorScheme.onPrimaryContainer
        )
    }
}

@Composable
private fun BreakdownRow(
    label: String,
    value: String
) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Text(
            text = label,
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onPrimaryContainer.copy(alpha = 0.8f)
        )
        Text(
            text = value,
            style = MaterialTheme.typography.bodyMedium,
            fontWeight = FontWeight.Medium,
            color = MaterialTheme.colorScheme.onPrimaryContainer
        )
    }
}

private fun pluralize(count: Long, singular: String, plural: String): String =
    if (count == 1L) singular else plural
