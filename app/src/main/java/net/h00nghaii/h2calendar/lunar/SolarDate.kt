package net.h00nghaii.h2calendar.lunar

import java.util.Calendar
import java.util.TimeZone

data class SolarDate(
    val day: Int,
    val month: Int,
    val year: Int
) : Comparable<SolarDate> {

    val formattedDDMM: String
        get() = String.format("%02d/%02d", day, month)

    val formattedDDMMYYYY: String
        get() = String.format("%02d/%02d/%04d", day, month, year)

    val weekdayMondayFirst: Int
        get() = (((VietnameseLunarCalendar.julianDayNumber(day, month, year) % 7) + 7) % 7) + 1

    val vietnameseWeekdayName: String
        get() = when (weekdayMondayFirst) {
            1 -> "Thứ Hai"
            2 -> "Thứ Ba"
            3 -> "Thứ Tư"
            4 -> "Thứ Năm"
            5 -> "Thứ Sáu"
            6 -> "Thứ Bảy"
            else -> "Chủ Nhật"
        }

    override fun compareTo(other: SolarDate): Int {
        if (year != other.year) return year.compareTo(other.year)
        if (month != other.month) return month.compareTo(other.month)
        return day.compareTo(other.day)
    }

    companion object {
        fun today(timeZone: TimeZone = TimeZone.getTimeZone("Asia/Ho_Chi_Minh")): SolarDate {
            val calendar = Calendar.getInstance(timeZone)
            return SolarDate(
                day = calendar.get(Calendar.DAY_OF_MONTH),
                month = calendar.get(Calendar.MONTH) + 1,
                year = calendar.get(Calendar.YEAR)
            )
        }
    }
}
