package com.datediff.calculator.ui

import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.PressInteraction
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
import androidx.compose.foundation.text.BasicTextField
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
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SegmentedButton
import androidx.compose.material3.SegmentedButtonDefaults
import androidx.compose.material3.SingleChoiceSegmentedButtonRow
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.rememberDatePickerState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.focus.onFocusChanged
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.text.TextRange
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.TextFieldValue
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.datediff.calculator.AddedDateResult
import com.datediff.calculator.DateDifference
import com.datediff.calculator.DateInputFields
import com.datediff.calculator.DateParseResult
import com.datediff.calculator.DurationInputFields
import com.datediff.calculator.DurationParseResult
import com.datediff.calculator.calculateAddedDate
import com.datediff.calculator.calculateDifference
import com.datediff.calculator.localDateToUtcMillis
import com.datediff.calculator.parseDateFields
import com.datediff.calculator.parseDurationFields
import com.datediff.calculator.utcMillisToLocalDate
import java.text.NumberFormat
import java.time.LocalDate
import java.time.format.DateTimeFormatter
import java.util.Locale

private enum class CalculatorTab(val label: String) {
    DATE_DIFF("Date Diff"),
    ADD_TO_DATE("Add to Date")
}

private enum class ActiveDateTarget {
    FROM,
    TO,
    ADD_FROM
}

private val displayDateFormatter: DateTimeFormatter =
    DateTimeFormatter.ofPattern("EEE, dd MMM yyyy", Locale.getDefault())

private val fullDisplayDateFormatter: DateTimeFormatter =
    DateTimeFormatter.ofPattern("EEEE, dd MMMM yyyy", Locale.getDefault())

private val numericDateFormatter: DateTimeFormatter =
    DateTimeFormatter.ofPattern("dd / MM / yyyy", Locale.getDefault())

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun DateDifferenceScreen() {
    val today = remember { LocalDate.now() }
    val todayFields = remember(today) { DateInputFields.fromLocalDate(today) }

    var selectedTab by remember { mutableStateOf(CalculatorTab.DATE_DIFF) }

    var fromFields by remember { mutableStateOf(DateInputFields()) }
    var toFields by remember { mutableStateOf(todayFields) }

    var addFromFields by remember { mutableStateOf(todayFields) }
    var durationFields by remember { mutableStateOf(DurationInputFields()) }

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

    val addFromParse = remember(addFromFields) { parseDateFields(addFromFields) }
    val durationParse = remember(durationFields) { parseDurationFields(durationFields) }
    val addedDateCalculation = remember(addFromParse, durationParse) {
        if (addFromParse is DateParseResult.Valid && durationParse is DurationParseResult.Valid) {
            val calculated = calculateAddedDate(
                fromDate = addFromParse.date,
                years = durationParse.years,
                months = durationParse.months,
                days = durationParse.days
            )
            calculated to (calculated == null)
        } else {
            null to false
        }
    }
    val addedResult = addedDateCalculation.first
    val isAddedDateOutOfRange = addedDateCalculation.second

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
                .padding(horizontal = 16.dp, vertical = 6.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            val tabs = CalculatorTab.entries
            SingleChoiceSegmentedButtonRow(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(40.dp)
            ) {
                tabs.forEachIndexed { index, tab ->
                    SegmentedButton(
                        selected = selectedTab == tab,
                        onClick = { selectedTab = tab },
                        shape = SegmentedButtonDefaults.itemShape(
                            index = index,
                            count = tabs.size
                        )
                    ) {
                        Text(tab.label)
                    }
                }
            }

            when (selectedTab) {
                CalculatorTab.DATE_DIFF -> {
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

                CalculatorTab.ADD_TO_DATE -> {
                    DateInputCard(
                        label = "From Date",
                        fields = addFromFields,
                        parseResult = addFromParse,
                        actionLabel = if (addFromFields != todayFields) "Today" else null,
                        onActionClick = { addFromFields = todayFields },
                        onFieldsChange = { addFromFields = it },
                        onCalendarClick = { pickerTarget = ActiveDateTarget.ADD_FROM }
                    )

                    DurationInputCard(
                        fields = durationFields,
                        parseResult = durationParse,
                        isOutOfRange = isAddedDateOutOfRange,
                        onClearClick = { durationFields = DurationInputFields() },
                        onFieldsChange = { durationFields = it }
                    )

                    Row(
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        OutlinedButton(
                            onClick = {
                                addFromFields = todayFields
                                durationFields = DurationInputFields()
                            },
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Icon(
                                imageVector = Icons.Default.Refresh,
                                contentDescription = null
                            )
                            Spacer(modifier = Modifier.width(8.dp))
                            Text("Reset")
                        }
                    }

                    if (addedResult != null) {
                        AddedDateResultCard(result = addedResult)
                    }
                }
            }
        }
    }

    val currentTarget = pickerTarget
    if (currentTarget != null) {
        val initialDate = when (currentTarget) {
            ActiveDateTarget.FROM -> (fromParse as? DateParseResult.Valid)?.date ?: today
            ActiveDateTarget.TO -> (toParse as? DateParseResult.Valid)?.date ?: today
            ActiveDateTarget.ADD_FROM -> (addFromParse as? DateParseResult.Valid)?.date ?: today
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
                                ActiveDateTarget.ADD_FROM -> addFromFields = selectedFields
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
                .padding(horizontal = 14.dp, vertical = 10.dp),
            verticalArrangement = Arrangement.spacedBy(4.dp)
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(28.dp),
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
                        modifier = Modifier.height(28.dp),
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
                CompactNumericTextField(
                    value = fields.day,
                    onValueChange = { filtered ->
                        onFieldsChange(fields.copy(day = filtered))
                        if (filtered.length == 2 && fields.day.length < 2) {
                            monthFocus.requestFocus()
                        }
                    },
                    label = "DD",
                    placeholder = "DD",
                    maxLength = 2,
                    isError = isError,
                    imeAction = ImeAction.Next,
                    keyboardActions = KeyboardActions(
                        onNext = { monthFocus.requestFocus() }
                    ),
                    modifier = Modifier.weight(1f)
                )

                Text(
                    text = "/",
                    style = MaterialTheme.typography.titleLarge,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )

                CompactNumericTextField(
                    value = fields.month,
                    onValueChange = { filtered ->
                        onFieldsChange(fields.copy(month = filtered))
                        if (filtered.length == 2 && fields.month.length < 2) {
                            yearFocus.requestFocus()
                        }
                    },
                    label = "MM",
                    placeholder = "MM",
                    maxLength = 2,
                    isError = isError,
                    imeAction = ImeAction.Next,
                    keyboardActions = KeyboardActions(
                        onNext = { yearFocus.requestFocus() }
                    ),
                    modifier = Modifier
                        .weight(1f)
                        .focusRequester(monthFocus)
                )

                Text(
                    text = "/",
                    style = MaterialTheme.typography.titleLarge,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )

                CompactNumericTextField(
                    value = fields.year,
                    onValueChange = { filtered ->
                        onFieldsChange(fields.copy(year = filtered))
                    },
                    label = "YYYY",
                    placeholder = "YYYY",
                    maxLength = 4,
                    isError = isError,
                    imeAction = ImeAction.Done,
                    keyboardActions = KeyboardActions(
                        onDone = { focusManager.clearFocus() }
                    ),
                    modifier = Modifier
                        .weight(1.45f)
                        .focusRequester(yearFocus)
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
                    .height(16.dp),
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
private fun DurationInputCard(
    fields: DurationInputFields,
    parseResult: DurationParseResult,
    isOutOfRange: Boolean,
    onClearClick: () -> Unit,
    onFieldsChange: (DurationInputFields) -> Unit
) {
    val monthsFocus = remember { FocusRequester() }
    val daysFocus = remember { FocusRequester() }
    val focusManager = LocalFocusManager.current
    val isError = parseResult is DurationParseResult.Invalid || isOutOfRange

    Card(
        modifier = Modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.45f)
        )
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 14.dp, vertical = 10.dp),
            verticalArrangement = Arrangement.spacedBy(4.dp)
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(28.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Text(
                        text = "Add Duration",
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.SemiBold
                    )
                    Text(
                        text = "Y / M / D",
                        style = MaterialTheme.typography.labelMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }

                if (!fields.isBlank()) {
                    TextButton(
                        onClick = onClearClick,
                        modifier = Modifier.height(28.dp),
                        contentPadding = PaddingValues(horizontal = 8.dp, vertical = 0.dp)
                    ) {
                        Text("Clear")
                    }
                }
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                CompactNumericTextField(
                    value = fields.years,
                    onValueChange = { filtered ->
                        onFieldsChange(fields.copy(years = filtered))
                    },
                    label = "Years",
                    placeholder = "0",
                    maxLength = 4,
                    isError = isError,
                    imeAction = ImeAction.Next,
                    keyboardActions = KeyboardActions(
                        onNext = { monthsFocus.requestFocus() }
                    ),
                    modifier = Modifier.weight(1f)
                )

                CompactNumericTextField(
                    value = fields.months,
                    onValueChange = { filtered ->
                        onFieldsChange(fields.copy(months = filtered))
                    },
                    label = "Months",
                    placeholder = "0",
                    maxLength = 4,
                    isError = isError,
                    imeAction = ImeAction.Next,
                    keyboardActions = KeyboardActions(
                        onNext = { daysFocus.requestFocus() }
                    ),
                    modifier = Modifier
                        .weight(1f)
                        .focusRequester(monthsFocus)
                )

                CompactNumericTextField(
                    value = fields.days,
                    onValueChange = { filtered ->
                        onFieldsChange(fields.copy(days = filtered))
                    },
                    label = "Days",
                    placeholder = "0",
                    maxLength = 5,
                    isError = isError,
                    imeAction = ImeAction.Done,
                    keyboardActions = KeyboardActions(
                        onDone = { focusManager.clearFocus() }
                    ),
                    modifier = Modifier
                        .weight(1f)
                        .focusRequester(daysFocus)
                )
            }

            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(16.dp),
                contentAlignment = Alignment.CenterStart
            ) {
                when {
                    parseResult is DurationParseResult.Invalid -> {
                        Text(
                            text = parseResult.message,
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.error,
                            maxLines = 1
                        )
                    }
                    isOutOfRange -> {
                        Text(
                            text = "Resulting year exceeds 9999",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.error,
                            maxLines = 1
                        )
                    }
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
private fun AddedDateResultCard(result: AddedDateResult) {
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
                    text = "Result Date",
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.SemiBold,
                    color = MaterialTheme.colorScheme.onPrimaryContainer
                )
            }

            Column(
                modifier = Modifier.fillMaxWidth(),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Text(
                    text = result.resultDate.format(numericDateFormatter),
                    style = MaterialTheme.typography.headlineMedium.copy(
                        fontFeatureSettings = "tnum"
                    ),
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.primary,
                    textAlign = TextAlign.Center
                )
                Spacer(modifier = Modifier.height(4.dp))
                Text(
                    text = result.resultDate.format(fullDisplayDateFormatter),
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onPrimaryContainer,
                    textAlign = TextAlign.Center
                )
            }

            HorizontalDivider(
                color = MaterialTheme.colorScheme.onPrimaryContainer.copy(alpha = 0.15f)
            )

            Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                BreakdownRow(
                    label = "Total Days Added",
                    value = "${numberFormat.format(result.totalDaysAdded)} ${pluralize(result.totalDaysAdded, "day", "days")}"
                )
                BreakdownRow(
                    label = "Weeks & Days",
                    value = "${numberFormat.format(result.totalWeeks)} ${pluralize(result.totalWeeks, "week", "weeks")}, " +
                        "${result.remainingDaysAfterWeeks} ${pluralize(result.remainingDaysAfterWeeks, "day", "days")}"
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

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun CompactNumericTextField(
    value: String,
    onValueChange: (String) -> Unit,
    label: String,
    placeholder: String,
    maxLength: Int,
    isError: Boolean,
    imeAction: ImeAction,
    keyboardActions: KeyboardActions,
    modifier: Modifier = Modifier
) {
    val interactionSource = remember { MutableInteractionSource() }
    val latestValue by rememberUpdatedState(value)
    var textFieldValue by remember {
        mutableStateOf(TextFieldValue(text = value, selection = TextRange(value.length)))
    }
    var isFocused by remember { mutableStateOf(false) }
    var pendingSelectAll by remember { mutableStateOf(false) }

    val currentValue = if (textFieldValue.text == value) {
        textFieldValue
    } else {
        TextFieldValue(text = value, selection = TextRange(value.length))
    }

    LaunchedEffect(value) {
        if (textFieldValue.text != value) {
            textFieldValue = TextFieldValue(text = value, selection = TextRange(value.length))
        }
    }

    LaunchedEffect(interactionSource) {
        interactionSource.interactions.collect { interaction ->
            when (interaction) {
                is PressInteraction.Press -> {
                    if (latestValue.isNotEmpty()) {
                        pendingSelectAll = true
                    }
                }
                is PressInteraction.Release -> {
                    if (latestValue.isNotEmpty()) {
                        textFieldValue = TextFieldValue(
                            text = latestValue,
                            selection = TextRange(0, latestValue.length)
                        )
                    }
                }
                is PressInteraction.Cancel -> {
                    pendingSelectAll = false
                }
            }
        }
    }

    BasicTextField(
        value = currentValue,
        onValueChange = { newValue ->
            if (newValue.text == currentValue.text) {
                if (pendingSelectAll && currentValue.text.isNotEmpty()) {
                    pendingSelectAll = false
                    textFieldValue = newValue.copy(
                        selection = TextRange(0, currentValue.text.length)
                    )
                } else {
                    textFieldValue = newValue
                }
            } else {
                pendingSelectAll = false
                val filtered = newValue.text.filter { it.isDigit() }.take(maxLength)
                val newSelection = if (filtered == newValue.text) {
                    newValue.selection
                } else {
                    TextRange(filtered.length)
                }
                textFieldValue = TextFieldValue(text = filtered, selection = newSelection)
                onValueChange(filtered)
            }
        },
        modifier = modifier.onFocusChanged { focusState ->
            if (!isFocused && focusState.isFocused) {
                isFocused = true
                if (latestValue.isNotEmpty()) {
                    pendingSelectAll = true
                    textFieldValue = TextFieldValue(
                        text = latestValue,
                        selection = TextRange(0, latestValue.length)
                    )
                }
            } else if (isFocused && !focusState.isFocused) {
                isFocused = false
                pendingSelectAll = false
            }
        },
        singleLine = true,
        textStyle = MaterialTheme.typography.bodyLarge.copy(
            color = MaterialTheme.colorScheme.onSurface
        ),
        cursorBrush = SolidColor(MaterialTheme.colorScheme.primary),
        keyboardOptions = KeyboardOptions(
            keyboardType = KeyboardType.Number,
            imeAction = imeAction
        ),
        keyboardActions = keyboardActions,
        interactionSource = interactionSource,
        decorationBox = { innerTextField ->
            OutlinedTextFieldDefaults.DecorationBox(
                value = currentValue.text,
                innerTextField = innerTextField,
                enabled = true,
                singleLine = true,
                visualTransformation = VisualTransformation.None,
                interactionSource = interactionSource,
                isError = isError,
                label = { Text(label) },
                placeholder = { Text(placeholder) },
                contentPadding = PaddingValues(horizontal = 10.dp, vertical = 8.dp)
            )
        }
    )
}

private fun pluralize(count: Long, singular: String, plural: String): String =
    if (count == 1L) singular else plural
