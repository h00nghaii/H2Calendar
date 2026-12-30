package net.h00nghaii.h2calendar.lunar

object CanChiCalculator {
    private val can = listOf("Giáp", "Ất", "Bính", "Đinh", "Mậu", "Kỷ", "Canh", "Tân", "Nhâm", "Quý")
    private val chi = listOf("Tý", "Sửu", "Dần", "Mão", "Thìn", "Tỵ", "Ngọ", "Mùi", "Thân", "Dậu", "Tuất", "Hợi")
    private val zodiacNames = listOf("Chuột", "Trâu", "Hổ", "Mèo", "Rồng", "Rắn", "Ngựa", "Dê", "Khỉ", "Gà", "Chó", "Lợn")
    private val zodiacEmojis = listOf("🐭", "🐮", "🐯", "🐱", "🐉", "🐍", "🐴", "🐐", "🐵", "🐔", "🐶", "🐷")

    private fun positiveMod(value: Int, mod: Int): Int = ((value % mod) + mod) % mod

    fun yearCanChi(year: Int): String {
        val c = can[positiveMod(year + 6, 10)]
        val ch = chi[positiveMod(year + 8, 12)]
        return "$c $ch"
    }

    fun monthCanChi(lunarMonth: Int, lunarYear: Int): String {
        val c = can[positiveMod(lunarYear * 12 + lunarMonth + 3, 10)]
        val ch = chi[positiveMod(lunarMonth + 1, 12)]
        return "$c $ch"
    }

    fun dayCanChi(day: Int, month: Int, year: Int): String {
        val jdn = VietnameseLunarCalendar.julianDayNumber(day, month, year)
        val c = can[positiveMod(jdn + 9, 10)]
        val ch = chi[positiveMod(jdn + 1, 12)]
        return "$c $ch"
    }

    fun zodiac(lunarYear: Int): Pair<String, String> {
        val idx = positiveMod(lunarYear + 8, 12)
        return zodiacNames[idx] to zodiacEmojis[idx]
    }

    fun info(solar: SolarDate, lunar: LunarDate): CanChiInfo {
        val (zodiacName, zodiacEmoji) = zodiac(lunar.year)
        return CanChiInfo(
            dayName = dayCanChi(solar.day, solar.month, solar.year),
            monthName = monthCanChi(lunar.month, lunar.year),
            yearName = yearCanChi(lunar.year),
            zodiacName = zodiacName,
            zodiacEmoji = zodiacEmoji
        )
    }
}
