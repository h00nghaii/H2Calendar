package net.h00nghaii.h2calendar.lunar

data class LunarDate(
    val day: Int,
    val month: Int,
    val year: Int,
    val isLeap: Boolean = false,
    val monthLength: Int = 30
) {
    val dayDisplayName: String
        get() = when {
            day <= 10 -> "Mùng $day"
            day == 15 -> "Rằm (15)"
            else -> "Ngày $day"
        }

    val monthDisplayName: String
        get() {
            val base = when (month) {
                1 -> "Tháng Giêng"
                12 -> "Tháng Chạp"
                else -> "Tháng $month"
            }
            return if (isLeap) "$base (nhuận)" else base
        }

    val shortNumericString: String
        get() = "$day/$month${if (isLeap) "N" else ""}"
}
