package com.datediff.calculator

import java.time.DateTimeException
import java.time.Instant
import java.time.LocalDate
import java.time.Period
import java.time.ZoneOffset
import java.time.temporal.ChronoUnit

data class DateInputFields(
    val day: String = "",
    val month: String = "",
    val year: String = ""
) {
    fun isBlank(): Boolean = day.isBlank() && month.isBlank() && year.isBlank()

    companion object {
        fun fromLocalDate(date: LocalDate): DateInputFields = DateInputFields(
            day = date.dayOfMonth.toString().padStart(2, '0'),
            month = date.monthValue.toString().padStart(2, '0'),
            year = date.year.toString().padStart(4, '0')
        )
    }
}

sealed class DateParseResult {
    data object Incomplete : DateParseResult()
    data class Valid(val date: LocalDate) : DateParseResult()
    data class Invalid(val message: String) : DateParseResult()
}

data class DateDifference(
    val years: Int,
    val months: Int,
    val days: Int,
    val totalDays: Long,
    val totalWeeks: Long,
    val remainingDaysAfterWeeks: Long,
    val totalMonths: Long,
    val remainingDaysAfterMonths: Int,
    val isReversed: Boolean
)

fun parseDateFields(fields: DateInputFields): DateParseResult {
    val dayText = fields.day.trim()
    val monthText = fields.month.trim()
    val yearText = fields.year.trim()

    if (dayText.isEmpty() || monthText.isEmpty() || yearText.length < 4) {
        return DateParseResult.Incomplete
    }

    val day = dayText.toIntOrNull()
        ?: return DateParseResult.Invalid("Day must be a valid number")
    val month = monthText.toIntOrNull()
        ?: return DateParseResult.Invalid("Month must be a valid number")
    val year = yearText.toIntOrNull()
        ?: return DateParseResult.Invalid("Year must be a valid number")

    if (year !in 1..9999) {
        return DateParseResult.Invalid("Year must be between 0001 and 9999")
    }
    if (month !in 1..12) {
        return DateParseResult.Invalid("Month must be between 01 and 12")
    }

    return try {
        DateParseResult.Valid(LocalDate.of(year, month, day))
    } catch (_: DateTimeException) {
        DateParseResult.Invalid("Invalid day for $month/$year")
    }
}

fun calculateDifference(fromDate: LocalDate, toDate: LocalDate): DateDifference {
    val isReversed = fromDate.isAfter(toDate)
    val earlier = if (isReversed) toDate else fromDate
    val later = if (isReversed) fromDate else toDate

    val period = Period.between(earlier, later)
    val totalDays = ChronoUnit.DAYS.between(earlier, later)
    val totalWeeks = totalDays / 7L
    val remainingDaysAfterWeeks = totalDays % 7L

    return DateDifference(
        years = period.years,
        months = period.months,
        days = period.days,
        totalDays = totalDays,
        totalWeeks = totalWeeks,
        remainingDaysAfterWeeks = remainingDaysAfterWeeks,
        totalMonths = period.toTotalMonths(),
        remainingDaysAfterMonths = period.days,
        isReversed = isReversed
    )
}

fun localDateToUtcMillis(date: LocalDate): Long =
    date.atStartOfDay(ZoneOffset.UTC).toInstant().toEpochMilli()

fun utcMillisToLocalDate(millis: Long): LocalDate =
    Instant.ofEpochMilli(millis).atZone(ZoneOffset.UTC).toLocalDate()

data class DurationInputFields(
    val years: String = "",
    val months: String = "",
    val days: String = ""
) {
    fun isBlank(): Boolean = years.isBlank() && months.isBlank() && days.isBlank()
}

sealed class DurationParseResult {
    data object Empty : DurationParseResult()
    data class Valid(val years: Long, val months: Long, val days: Long) : DurationParseResult()
    data class Invalid(val message: String) : DurationParseResult()
}

data class AddedDateResult(
    val fromDate: LocalDate,
    val resultDate: LocalDate,
    val yearsAdded: Long,
    val monthsAdded: Long,
    val daysAdded: Long,
    val totalDaysAdded: Long,
    val totalWeeks: Long,
    val remainingDaysAfterWeeks: Long
)

fun parseDurationFields(fields: DurationInputFields): DurationParseResult {
    if (fields.isBlank()) {
        return DurationParseResult.Empty
    }

    val years = parseNonNegativePart(fields.years, "Years")
        ?: return DurationParseResult.Invalid("Years must be a non-negative number")
    val months = parseNonNegativePart(fields.months, "Months")
        ?: return DurationParseResult.Invalid("Months must be a non-negative number")
    val days = parseNonNegativePart(fields.days, "Days")
        ?: return DurationParseResult.Invalid("Days must be a non-negative number")

    return DurationParseResult.Valid(years = years, months = months, days = days)
}

private fun parseNonNegativePart(raw: String, label: String): Long? {
    val trimmed = raw.trim()
    if (trimmed.isEmpty()) return 0L
    val value = trimmed.toLongOrNull() ?: return null
    return if (value < 0L) null else value
}

fun calculateAddedDate(
    fromDate: LocalDate,
    years: Long,
    months: Long,
    days: Long
): AddedDateResult? {
    val resultDate = try {
        fromDate.plusYears(years).plusMonths(months).plusDays(days)
    } catch (_: DateTimeException) {
        return null
    } catch (_: ArithmeticException) {
        return null
    }

    if (resultDate.year !in 1..9999) {
        return null
    }

    val totalDaysAdded = ChronoUnit.DAYS.between(fromDate, resultDate)
    val totalWeeks = totalDaysAdded / 7L
    val remainingDaysAfterWeeks = totalDaysAdded % 7L

    return AddedDateResult(
        fromDate = fromDate,
        resultDate = resultDate,
        yearsAdded = years,
        monthsAdded = months,
        daysAdded = days,
        totalDaysAdded = totalDaysAdded,
        totalWeeks = totalWeeks,
        remainingDaysAfterWeeks = remainingDaysAfterWeeks
    )
}
