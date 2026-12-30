package net.h00nghaii.h2calendar.lunar

import kotlin.math.PI
import kotlin.math.floor
import kotlin.math.sin

object VietnameseLunarCalendar {
    const val VIETNAM_TIME_ZONE = 7.0

    fun julianDayNumber(day: Int, month: Int, year: Int): Int {
        val a = (14 - month) / 12
        val y = year + 4800 - a
        val m = month + 12 * a - 3
        val jdn = day + (153 * m + 2) / 5 + 365 * y + y / 4 - y / 100 + y / 400 - 32045
        return if (jdn < 2299161) {
            day + (153 * m + 2) / 5 + 365 * y + y / 4 - 32083
        } else {
            jdn
        }
    }

    fun dateFromJulianDay(jdn: Int): SolarDate {
        val b: Int
        val c: Int
        if (jdn > 2299160) {
            val a = jdn + 32044
            b = (4 * a + 3) / 146097
            c = a - (146097 * b) / 4
        } else {
            b = 0
            c = jdn + 32082
        }
        val d = (4 * c + 3) / 1461
        val e = c - (1461 * d) / 4
        val m = (5 * e + 2) / 153
        val day = e - (153 * m + 2) / 5 + 1
        val month = m + 3 - 12 * (m / 10)
        val year = b * 100 + d - 4800 + (m / 10)
        return SolarDate(day, month, year)
    }

    private fun newMoonJulianDay(k: Int): Double {
        val t = k / 1236.85
        val t2 = t * t
        val t3 = t2 * t
        val dr = PI / 180.0
        var jd1 = 2415020.75933 + 29.53058868 * k + 0.0001178 * t2 - 0.000000155 * t3
        jd1 += 0.00033 * sin((166.56 + 132.87 * t - 0.009173 * t2) * dr)
        val m = 359.2242 + 29.10535608 * k - 0.0000333 * t2 - 0.00000347 * t3
        val mpr = 306.0253 + 385.81691806 * k + 0.0107306 * t2 + 0.00001236 * t3
        val f = 21.2964 + 390.67050646 * k - 0.0016528 * t2 - 0.00000239 * t3
        var c1 = (0.1734 - 0.000393 * t) * sin(m * dr) + 0.0021 * sin(2 * dr * m)
        c1 -= 0.4068 * sin(mpr * dr) + 0.0161 * sin(dr * 2 * mpr)
        c1 -= 0.0004 * sin(dr * 3 * mpr)
        c1 += 0.0104 * sin(dr * 2 * f) - 0.0051 * sin(dr * (m + mpr))
        c1 -= 0.0074 * sin(dr * (m - mpr)) + 0.0004 * sin(dr * (2 * f + m))
        c1 -= 0.0004 * sin(dr * (2 * f - m)) - 0.0006 * sin(dr * (2 * f + mpr))
        c1 += 0.0010 * sin(dr * (2 * f - mpr)) + 0.0005 * sin(dr * (2 * mpr + m))
        val deltaT = if (t < -11.0) {
            0.001 + 0.000839 * t + 0.0002261 * t2 - 0.00000845 * t3 - 0.000000081 * t * t3
        } else {
            -0.000278 + 0.000265 * t + 0.000262 * t2
        }
        return jd1 + c1 - deltaT
    }

    private fun newMoonDay(k: Int, timeZone: Double): Int {
        return floor(newMoonJulianDay(k) + 0.5 + timeZone / 24.0).toInt()
    }

    private fun sunLongitudeRadians(jdn: Double): Double {
        val t = (jdn - 2451545.0) / 36525.0
        val t2 = t * t
        val dr = PI / 180.0
        val m = 357.52910 + 35999.05030 * t - 0.0001559 * t2 - 0.00000048 * t * t2
        val l0 = 280.46645 + 36000.76983 * t + 0.0003032 * t2
        var dl = (1.914600 - 0.004817 * t - 0.000014 * t2) * sin(dr * m)
        dl += (0.019993 - 0.000101 * t) * sin(dr * 2 * m) + 0.000290 * sin(dr * 3 * m)
        var l = (l0 + dl) * dr
        l -= PI * 2 * floor(l / (PI * 2))
        return l
    }

    private fun sunLongitudeSector(jdn: Int, timeZone: Double): Int {
        return floor(sunLongitudeRadians(jdn - 0.5 - timeZone / 24.0) / PI * 6.0).toInt()
    }

    private fun lunarMonth11Start(year: Int, timeZone: Double): Int {
        val off = julianDayNumber(31, 12, year) - 2415021
        val k = floor(off / 29.530588853).toInt()
        val nm = newMoonDay(k, timeZone)
        val sunLong = sunLongitudeSector(nm, timeZone)
        return if (sunLong >= 9) newMoonDay(k - 1, timeZone) else nm
    }

    private fun leapMonthOffset(a11: Int, timeZone: Double): Int {
        val k = floor((a11 - 2415021.076998695) / 29.530588853 + 0.5).toInt()
        var last = 0
        var i = 1
        var arc = sunLongitudeSector(newMoonDay(k + i, timeZone), timeZone)
        do {
            last = arc
            i++
            arc = sunLongitudeSector(newMoonDay(k + i, timeZone), timeZone)
        } while (arc != last && i < 14)
        return i - 1
    }

    fun solarToLunar(
        day: Int,
        month: Int,
        year: Int,
        timeZone: Double = VIETNAM_TIME_ZONE
    ): LunarDate {
        val dayNumber = julianDayNumber(day, month, year)
        var k = floor((dayNumber - 2415021.076998695) / 29.530588853).toInt()
        var monthStart = newMoonDay(k + 1, timeZone)
        if (monthStart > dayNumber) {
            monthStart = newMoonDay(k, timeZone)
        } else {
            k++
        }
        val monthLength = newMoonDay(k + 1, timeZone) - monthStart
        var a11 = lunarMonth11Start(year, timeZone)
        var b11 = a11
        var lunarYear: Int
        if (a11 >= monthStart) {
            lunarYear = year
            a11 = lunarMonth11Start(year - 1, timeZone)
        } else {
            lunarYear = year + 1
            b11 = lunarMonth11Start(year + 1, timeZone)
        }
        val lunarDay = dayNumber - monthStart + 1
        val diff = floor((monthStart - a11) / 29.0).toInt()
        var lunarLeap = false
        var lunarMonth = diff + 11
        if (b11 - a11 > 365) {
            val leapMonthDiff = leapMonthOffset(a11, timeZone)
            if (diff >= leapMonthDiff) {
                lunarMonth = diff + 10
                if (diff == leapMonthDiff) {
                    lunarLeap = true
                }
            }
        }
        if (lunarMonth > 12) {
            lunarMonth -= 12
        }
        if (lunarMonth >= 11 && diff < 4) {
            lunarYear--
        }
        return LunarDate(lunarDay, lunarMonth, lunarYear, lunarLeap, monthLength)
    }

    fun lunarToSolar(
        lunarDay: Int,
        lunarMonth: Int,
        lunarYear: Int,
        lunarLeap: Boolean = false,
        timeZone: Double = VIETNAM_TIME_ZONE
    ): SolarDate {
        val a11: Int
        val b11: Int
        if (lunarMonth < 11) {
            a11 = lunarMonth11Start(lunarYear - 1, timeZone)
            b11 = lunarMonth11Start(lunarYear, timeZone)
        } else {
            a11 = lunarMonth11Start(lunarYear, timeZone)
            b11 = lunarMonth11Start(lunarYear + 1, timeZone)
        }
        val k = floor(0.5 + (a11 - 2415021.076998695) / 29.530588853).toInt()
        var off = lunarMonth - 11
        if (off < 0) {
            off += 12
        }
        if (b11 - a11 > 365) {
            val leapOff = leapMonthOffset(a11, timeZone)
            var leapMonth = leapOff - 2
            if (leapMonth < 0) {
                leapMonth += 12
            }
            if (lunarLeap && lunarMonth != leapMonth) {
                return SolarDate(0, 0, 0)
            }
            if (lunarLeap || off >= leapOff) {
                off++
            }
        } else if (lunarLeap) {
            return SolarDate(0, 0, 0)
        }
        val monthStart = newMoonDay(k + off, timeZone)
        return dateFromJulianDay(monthStart + lunarDay - 1)
    }

    fun daysInLunarMonth(
        lunarMonth: Int,
        lunarYear: Int,
        isLeap: Boolean = false,
        timeZone: Double = VIETNAM_TIME_ZONE
    ): Int {
        if (lunarMonth !in 1..12) return 0
        val solar = lunarToSolar(1, lunarMonth, lunarYear, isLeap, timeZone)
        if (solar.year == 0) return 0
        val lunar = solarToLunar(solar.day, solar.month, solar.year, timeZone)
        return if (lunar.month == lunarMonth && lunar.year == lunarYear && lunar.isLeap == isLeap) {
            lunar.monthLength
        } else {
            0
        }
    }

    fun leapMonth(year: Int, timeZone: Double = VIETNAM_TIME_ZONE): Int? {
        val prevA11 = lunarMonth11Start(year - 1, timeZone)
        val currA11 = lunarMonth11Start(year, timeZone)
        if (currA11 - prevA11 > 365) {
            val offset = leapMonthOffset(prevA11, timeZone)
            val m = offset - 2
            if (m in 1..10) return m
        }
        val nextA11 = lunarMonth11Start(year + 1, timeZone)
        if (nextA11 - currA11 <= 365) return null
        val offset2 = leapMonthOffset(currA11, timeZone)
        return when (offset2) {
            1 -> 11
            2 -> 12
            else -> null
        }
    }
}
