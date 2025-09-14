package com.kevindai.debt.analysis.util

import android.provider.Telephony
import com.kevindai.debt.analysis.model.MonthRange
import com.kevindai.debt.analysis.model.MonthYMT
import java.time.Instant
import java.time.LocalDate
import java.time.ZoneId
import java.time.ZoneOffset
import java.time.temporal.TemporalAdjusters

fun monthsBetweenInclusive(start: MonthYMT, end: MonthYMT): List<MonthYMT> {
    var y = start.year
    var m = start.month
    val list = mutableListOf<MonthYMT>()
    while (y < end.year || (y == end.year && m <= end.month)) {
        list += MonthYMT(y, m)
        m++
        if (m > 12) {
            m = 1
            y++
        }
    }
    return list
}

fun monthStartMillis(ym: MonthYMT): Long {
    val date = LocalDate.of(ym.year, ym.month, 1)
    return date.atStartOfDay().toInstant(ZoneOffset.UTC).toEpochMilli()
}

fun monthEndExclusiveMillis(ym: MonthYMT): Long {
    val firstDay = LocalDate.of(ym.year, ym.month, 1)
    val nextMonth = firstDay.with(TemporalAdjusters.firstDayOfNextMonth())
    return nextMonth.atStartOfDay().toInstant(ZoneOffset.UTC).toEpochMilli()
}

object SmsCols {
    val URI = Telephony.Sms.CONTENT_URI
    const val ID = Telephony.Sms._ID
    const val ADDRESS = Telephony.Sms.ADDRESS
    const val DATE = Telephony.Sms.DATE
    const val DATE_SENT = Telephony.Sms.DATE_SENT
    const val BODY = Telephony.Sms.BODY
    const val TYPE = Telephony.Sms.TYPE
    const val THREAD_ID = Telephony.Sms.THREAD_ID
    const val SUBSCRIPTION_ID = "sub_id" // varies by device
}

