package com.egywarsha.shamaa.admin.core

import java.text.SimpleDateFormat
import java.time.Instant
import java.time.LocalDate
import java.time.OffsetDateTime
import java.time.ZoneId
import java.time.format.DateTimeFormatter
import java.util.Date
import java.util.Locale

object Fmt {
    private val zone = ZoneId.of("Africa/Cairo")
    private val money = java.text.NumberFormat.getIntegerInstance(Locale.US)
    private val dayFmt = DateTimeFormatter.ofPattern("d MMM yyyy", Locale("ar", "EG"))
    private val monthFmt = DateTimeFormatter.ofPattern("MMM yyyy", Locale("ar", "EG"))
    private val timeFmt = DateTimeFormatter.ofPattern("h:mm a", Locale("ar", "EG"))

    fun egp(v: Double?): String {
        if (v == null) return "—"
        val n = money.format(Math.round(v * 100.0) / 100.0)
        return "$n ج.م"
    }

    fun egpShort(v: Double?): String {
        if (v == null) return "—"
        return when {
            Math.abs(v) >= 1_000_000 -> String.format(Locale.US, "%.1fم", v / 1_000_000.0)
            Math.abs(v) >= 10_000 -> String.format(Locale.US, "%.0fألف", v / 1000.0)
            else -> money.format(Math.round(v).toLong())
        }
    }

    fun num(v: Int?): String = v?.let { money.format(it.toLong()) } ?: "—"

    fun parseDate(iso: String?): OffsetDateTime? = runCatching {
        if (iso.isNullOrBlank()) null else OffsetDateTime.parse(iso)
    }.getOrNull()

    fun day(iso: String?): String {
        val d = parseDate(iso) ?: return "—"
        return d.atZoneSameInstant(zone).format(dayFmt)
    }

    fun month(iso: String?): String {
        val d = parseDate(iso) ?: return "—"
        return d.atZoneSameInstant(zone).format(monthFmt)
    }

    fun dateTime(iso: String?): String {
        val d = parseDate(iso) ?: return "—"
        val z = d.atZoneSameInstant(zone)
        return z.format(dayFmt) + " · " + z.format(timeFmt)
    }

    fun timeAgo(iso: String?): String {
        val d = parseDate(iso) ?: return "—"
        val secs = (System.currentTimeMillis() - d.toInstant().toEpochMilli()) / 1000
        return when {
            secs < 60 -> "دلوقتي"
            secs < 3600 -> "من ${secs / 60} دقيقة"
            secs < 86400 -> "من ${secs / 3600} ساعة"
            secs < 2592000 -> "من ${secs / 86400} يوم"
            else -> day(iso)
        }
    }

    /** تاريخ اليوم بصيغة yyyy-MM-dd في توقيت القاهرة */
    fun todayIso(): String = LocalDate.now(zone).toString()

    fun isoDaysAgo(days: Long): String =
        LocalDate.now(zone).minusDays(days).atStartOfDay(zone).toOffsetDateTime().toString()

    fun monthKey(iso: String?): String {
        val d = parseDate(iso) ?: return ""
        return d.atZoneSameInstant(zone).format(DateTimeFormatter.ofPattern("yyyy-MM"))
    }

    fun arabicDayName(iso: String?): String {
        val d = parseDate(iso) ?: return ""
        return d.atZoneSameInstant(zone).format(DateTimeFormatter.ofPattern("EEEE", Locale("ar", "EG")))
    }
}
