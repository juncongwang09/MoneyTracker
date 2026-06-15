package com.moneytracker.app.util

import java.time.DayOfWeek
import java.time.Instant
import java.time.LocalDate
import java.time.LocalDateTime
import java.time.LocalTime
import java.time.YearMonth
import java.time.ZoneId
import java.time.format.DateTimeFormatter
import java.time.temporal.TemporalAdjusters
import java.util.Locale

object DateUtils {

    private val dateFormatter = DateTimeFormatter.ofPattern("yyyy-MM-dd")
    private val monthFormatter = DateTimeFormatter.ofPattern("yyyy-MM")
    private val displayDateFormatter = DateTimeFormatter.ofPattern("MM月dd日")
    private val displayDateWithWeekdayFormatter = DateTimeFormatter.ofPattern("M月d日")
    private val displayMonthFormatter = DateTimeFormatter.ofPattern("yyyy年MM月")
    private val fullDateFormatter = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm")
    private val timeFormatter = DateTimeFormatter.ofPattern("HH:mm")
    private val dotDateFormatter = DateTimeFormatter.ofPattern("yyyy.M.d")

    fun formatDate(millis: Long): String {
        val date = Instant.ofEpochMilli(millis).atZone(ZoneId.systemDefault()).toLocalDate()
        return date.format(dateFormatter)
    }

    fun formatDisplayDate(millis: Long): String {
        val date = Instant.ofEpochMilli(millis).atZone(ZoneId.systemDefault()).toLocalDate()
        return date.format(displayDateFormatter)
    }

    fun formatDisplayDateWithWeekday(date: LocalDate): String {
        val weekday = when (date.dayOfWeek) {
            DayOfWeek.MONDAY -> "周一"
            DayOfWeek.TUESDAY -> "周二"
            DayOfWeek.WEDNESDAY -> "周三"
            DayOfWeek.THURSDAY -> "周四"
            DayOfWeek.FRIDAY -> "周五"
            DayOfWeek.SATURDAY -> "周六"
            DayOfWeek.SUNDAY -> "周日"
        }
        return "${date.format(displayDateWithWeekdayFormatter)}（$weekday）"
    }

    fun formatDotDate(start: LocalDate, end: LocalDate): String {
        return "${start.format(dotDateFormatter)}-${end.format(dotDateFormatter)}"
    }

    fun formatTime(millis: Long): String {
        val time = Instant.ofEpochMilli(millis).atZone(ZoneId.systemDefault()).toLocalTime()
        return time.format(timeFormatter)
    }

    fun formatTime(hour: Int, minute: Int): String {
        return String.format("%02d:%02d", hour, minute)
    }

    fun formatFullDate(millis: Long): String {
        val date = Instant.ofEpochMilli(millis).atZone(ZoneId.systemDefault()).toLocalDateTime()
        return date.format(fullDateFormatter)
    }

    fun formatMonth(yearMonth: YearMonth): String {
        return yearMonth.format(monthFormatter)
    }

    fun formatDisplayMonth(yearMonth: YearMonth): String {
        return yearMonth.format(displayMonthFormatter)
    }

    fun todayStartMillis(): Long {
        return LocalDate.now().atStartOfDay(ZoneId.systemDefault()).toInstant().toEpochMilli()
    }

    fun dayStartMillis(date: LocalDate): Long {
        return date.atStartOfDay(ZoneId.systemDefault()).toInstant().toEpochMilli()
    }

    fun monthStartMillis(yearMonth: YearMonth): Long {
        return yearMonth.atDay(1).atStartOfDay(ZoneId.systemDefault()).toInstant().toEpochMilli()
    }

    fun monthEndMillis(yearMonth: YearMonth): Long {
        return yearMonth.plusMonths(1).atDay(1).atStartOfDay(ZoneId.systemDefault()).toInstant().toEpochMilli()
    }

    /** 组合日期和时间为时间戳 */
    fun dateTimeToMillis(date: LocalDate, time: LocalTime): Long {
        return LocalDateTime.of(date, time)
            .atZone(ZoneId.systemDefault())
            .toInstant()
            .toEpochMilli()
    }

    fun millisToLocalDate(millis: Long): LocalDate {
        return Instant.ofEpochMilli(millis).atZone(ZoneId.systemDefault()).toLocalDate()
    }

    fun millisToLocalTime(millis: Long): LocalTime {
        return Instant.ofEpochMilli(millis).atZone(ZoneId.systemDefault()).toLocalTime()
    }

    fun localDateToMillis(date: LocalDate): Long {
        return date.atStartOfDay(ZoneId.systemDefault()).toInstant().toEpochMilli()
    }

    fun currentMonth(): String {
        return YearMonth.now().format(monthFormatter)
    }

    fun parseMonth(monthStr: String): YearMonth {
        return YearMonth.parse(monthStr, monthFormatter)
    }

    fun today(): LocalDate = LocalDate.now()

    /** 本周一日期 */
    fun thisWeekMonday(): LocalDate {
        return LocalDate.now().with(TemporalAdjusters.previousOrSame(DayOfWeek.MONDAY))
    }

    /** 本年初 */
    fun thisYearStart(): LocalDate {
        return LocalDate.now().withDayOfYear(1)
    }

    fun formatAmount(amount: Double): String {
        return String.format(Locale.CHINA, "%.2f", amount)
    }
}