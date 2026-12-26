package com.datediff.calculator

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test
import java.time.LocalDate

class DateDifferenceCalculatorTest {

    @Test
    fun `standard multi-year difference`() {
        val from = LocalDate.of(1995, 8, 15)
        val to = LocalDate.of(2026, 12, 25)
        val diff = calculateDifference(from, to)

        assertEquals(31, diff.years)
        assertEquals(4, diff.months)
        assertEquals(10, diff.days)
        assertFalse(diff.isReversed)
        assertEquals(11455L, diff.totalDays)
        assertEquals(1636L, diff.totalWeeks)
        assertEquals(3L, diff.remainingDaysAfterWeeks)
        assertEquals(376L, diff.totalMonths)
        assertEquals(10, diff.remainingDaysAfterMonths)
    }

    @Test
    fun `leap year exact four years`() {
        val from = LocalDate.of(2020, 2, 29)
        val to = LocalDate.of(2024, 2, 29)
        val diff = calculateDifference(from, to)

        assertEquals(4, diff.years)
        assertEquals(0, diff.months)
        assertEquals(0, diff.days)
        assertEquals(1461L, diff.totalDays)
    }

    @Test
    fun `leap day to non-leap end of february`() {
        val from = LocalDate.of(2020, 2, 29)
        val to = LocalDate.of(2021, 2, 28)
        val diff = calculateDifference(from, to)

        assertEquals(0, diff.years)
        assertEquals(11, diff.months)
        assertEquals(30, diff.days)
        assertEquals(365L, diff.totalDays)
    }

    @Test
    fun `leap day to next year march first`() {
        val from = LocalDate.of(2024, 2, 29)
        val to = LocalDate.of(2025, 3, 1)
        val diff = calculateDifference(from, to)

        assertEquals(1, diff.years)
        assertEquals(0, diff.months)
        assertEquals(1, diff.days)
        assertEquals(366L, diff.totalDays)
    }

    @Test
    fun `end of month january to february`() {
        val from = LocalDate.of(2023, 1, 31)
        val to = LocalDate.of(2023, 2, 28)
        val diff = calculateDifference(from, to)

        assertEquals(0, diff.years)
        assertEquals(0, diff.months)
        assertEquals(28, diff.days)
        assertEquals(28L, diff.totalDays)
    }

    @Test
    fun `end of month march to april`() {
        val from = LocalDate.of(2023, 3, 31)
        val to = LocalDate.of(2023, 4, 30)
        val diff = calculateDifference(from, to)

        assertEquals(0, diff.years)
        assertEquals(0, diff.months)
        assertEquals(30, diff.days)
        assertEquals(30L, diff.totalDays)
    }

    @Test
    fun `same date returns all zeros`() {
        val date = LocalDate.of(2026, 12, 25)
        val diff = calculateDifference(date, date)

        assertEquals(0, diff.years)
        assertEquals(0, diff.months)
        assertEquals(0, diff.days)
        assertEquals(0L, diff.totalDays)
        assertEquals(0L, diff.totalWeeks)
        assertEquals(0L, diff.remainingDaysAfterWeeks)
        assertEquals(0L, diff.totalMonths)
        assertEquals(0, diff.remainingDaysAfterMonths)
        assertFalse(diff.isReversed)
    }

    @Test
    fun `reversed dates set flag and return positive difference`() {
        val from = LocalDate.of(2026, 12, 25)
        val to = LocalDate.of(2024, 1, 10)
        val diff = calculateDifference(from, to)

        assertTrue(diff.isReversed)
        assertEquals(2, diff.years)
        assertEquals(11, diff.months)
        assertEquals(15, diff.days)
        assertEquals(1080L, diff.totalDays)
    }

    @Test
    fun `invalid dates return Invalid`() {
        assertTrue(parseDateFields(DateInputFields("29", "02", "2025")) is DateParseResult.Invalid)
        assertTrue(parseDateFields(DateInputFields("31", "04", "2026")) is DateParseResult.Invalid)
        assertTrue(parseDateFields(DateInputFields("00", "01", "2026")) is DateParseResult.Invalid)
        assertTrue(parseDateFields(DateInputFields("10", "13", "2026")) is DateParseResult.Invalid)
    }

    @Test
    fun `blank or partial dates return Incomplete`() {
        assertEquals(DateParseResult.Incomplete, parseDateFields(DateInputFields()))
        assertEquals(DateParseResult.Incomplete, parseDateFields(DateInputFields("25", "", "2026")))
        assertEquals(DateParseResult.Incomplete, parseDateFields(DateInputFields("25", "12", "202")))
    }

    @Test
    fun `valid dates parse and format with zero padding`() {
        val result = parseDateFields(DateInputFields("5", "3", "2026"))
        assertEquals(DateParseResult.Valid(LocalDate.of(2026, 3, 5)), result)

        val formatted = DateInputFields.fromLocalDate(LocalDate.of(2026, 3, 5))
        assertEquals(DateInputFields("05", "03", "2026"), formatted)
    }

    @Test
    fun `utc millis round-trip preserves local date`() {
        val date = LocalDate.of(2026, 12, 25)
        val millis = localDateToUtcMillis(date)
        assertEquals(date, utcMillisToLocalDate(millis))
    }

    @Test
    fun `add years months and days crosses leap year accurately`() {
        val from = LocalDate.of(2026, 12, 25)
        val result = calculateAddedDate(from, years = 1L, months = 2L, days = 10L)!!

        assertEquals(LocalDate.of(2028, 3, 6), result.resultDate)
        assertEquals(437L, result.totalDaysAdded)
        assertEquals(62L, result.totalWeeks)
        assertEquals(3L, result.remainingDaysAfterWeeks)
    }

    @Test
    fun `partial duration fields default blank parts to zero`() {
        assertEquals(DurationParseResult.Empty, parseDurationFields(DurationInputFields()))

        val daysOnly = parseDurationFields(DurationInputFields(days = "45"))
        assertEquals(DurationParseResult.Valid(0L, 0L, 45L), daysOnly)

        val monthsOnly = parseDurationFields(DurationInputFields(months = "18"))
        assertEquals(DurationParseResult.Valid(0L, 18L, 0L), monthsOnly)
    }

    @Test
    fun `add duration clamps leap day and end of month properly`() {
        val leap = LocalDate.of(2020, 2, 29)
        assertEquals(
            LocalDate.of(2021, 2, 28),
            calculateAddedDate(leap, 1L, 0L, 0L)!!.resultDate
        )
        assertEquals(
            LocalDate.of(2024, 2, 29),
            calculateAddedDate(leap, 4L, 0L, 0L)!!.resultDate
        )

        val janEnd = LocalDate.of(2024, 1, 31)
        assertEquals(
            LocalDate.of(2024, 2, 29),
            calculateAddedDate(janEnd, 0L, 1L, 0L)!!.resultDate
        )
    }

    @Test
    fun `zero duration returns same date with zero days added`() {
        val from = LocalDate.of(2026, 12, 25)
        val result = calculateAddedDate(from, 0L, 0L, 0L)!!

        assertEquals(from, result.resultDate)
        assertEquals(0L, result.totalDaysAdded)
        assertEquals(0L, result.totalWeeks)
        assertEquals(0L, result.remainingDaysAfterWeeks)
    }

    @Test
    fun `adding duration past year 9999 returns null`() {
        val from = LocalDate.of(9995, 1, 1)
        assertNull(calculateAddedDate(from, years = 10L, months = 0L, days = 0L))
    }
}
