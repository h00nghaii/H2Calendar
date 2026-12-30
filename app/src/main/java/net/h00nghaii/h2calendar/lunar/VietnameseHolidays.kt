package net.h00nghaii.h2calendar.lunar

object VietnameseHolidays {
    fun holidays(solar: SolarDate, lunar: LunarDate): List<Holiday> {
        val result = ArrayList<Holiday>()
        if (!lunar.isLeap) {
            when (lunar.month to lunar.day) {
                1 to 1 -> result.add(Holiday("Tết Nguyên Đán (Mùng 1)", "Mùng 1 Tết", Holiday.Kind.LUNAR_MAJOR))
                1 to 2 -> result.add(Holiday("Tết Nguyên Đán (Mùng 2)", "Mùng 2 Tết", Holiday.Kind.LUNAR_MAJOR))
                1 to 3 -> result.add(Holiday("Tết Nguyên Đán (Mùng 3)", "Mùng 3 Tết", Holiday.Kind.LUNAR_MAJOR))
                1 to 15 -> result.add(Holiday("Rằm tháng Giêng (Tết Nguyên Tiêu)", "Nguyên Tiêu", Holiday.Kind.LUNAR_CULTURAL))
                3 to 3 -> result.add(Holiday("Tết Hàn Thực", "Hàn Thực", Holiday.Kind.LUNAR_CULTURAL))
                3 to 10 -> result.add(Holiday("Giỗ Tổ Hùng Vương", "Giỗ Tổ", Holiday.Kind.LUNAR_MAJOR))
                4 to 15 -> result.add(Holiday("Lễ Phật Đản", "Phật Đản", Holiday.Kind.LUNAR_CULTURAL))
                5 to 5 -> result.add(Holiday("Tết Đoan Ngọ", "Đoan Ngọ", Holiday.Kind.LUNAR_CULTURAL))
                7 to 15 -> result.add(Holiday("Lễ Vu Lan", "Vu Lan", Holiday.Kind.LUNAR_CULTURAL))
                8 to 15 -> result.add(Holiday("Tết Trung Thu", "Trung Thu", Holiday.Kind.LUNAR_CULTURAL))
                10 to 10 -> result.add(Holiday("Tết Cơm Mới", "Cơm Mới", Holiday.Kind.LUNAR_CULTURAL))
                12 to 23 -> result.add(Holiday("Ông Công Ông Táo", "Ông Táo", Holiday.Kind.LUNAR_CULTURAL))
            }
            if (lunar.month == 12 && lunar.day == lunar.monthLength) {
                result.add(Holiday("Đêm Giao thừa (Tất niên)", "Giao thừa", Holiday.Kind.LUNAR_MAJOR))
            }
        }
        when (solar.month to solar.day) {
            1 to 1 -> result.add(Holiday("Tết Dương lịch", "Tết DL", Holiday.Kind.SOLAR_PUBLIC))
            2 to 14 -> result.add(Holiday("Lễ Tình nhân", "Valentine", Holiday.Kind.SOLAR_OBSERVANCE))
            2 to 27 -> result.add(Holiday("Ngày Thầy thuốc Việt Nam", "Thầy thuốc", Holiday.Kind.SOLAR_OBSERVANCE))
            3 to 8 -> result.add(Holiday("Quốc tế Phụ nữ", "8/3", Holiday.Kind.SOLAR_OBSERVANCE))
            4 to 30 -> result.add(Holiday("Giải phóng miền Nam", "30/4", Holiday.Kind.SOLAR_PUBLIC))
            5 to 1 -> result.add(Holiday("Quốc tế Lao động", "1/5", Holiday.Kind.SOLAR_PUBLIC))
            6 to 1 -> result.add(Holiday("Quốc tế Thiếu nhi", "1/6", Holiday.Kind.SOLAR_OBSERVANCE))
            7 to 27 -> result.add(Holiday("Ngày Thương binh Liệt sĩ", "27/7", Holiday.Kind.SOLAR_OBSERVANCE))
            9 to 2 -> result.add(Holiday("Quốc khánh Việt Nam", "Quốc khánh", Holiday.Kind.SOLAR_PUBLIC))
            10 to 20 -> result.add(Holiday("Ngày Phụ nữ Việt Nam", "20/10", Holiday.Kind.SOLAR_OBSERVANCE))
            11 to 20 -> result.add(Holiday("Ngày Nhà giáo Việt Nam", "20/11", Holiday.Kind.SOLAR_OBSERVANCE))
            12 to 22 -> result.add(Holiday("Ngày Quân đội Nhân dân VN", "22/12", Holiday.Kind.SOLAR_OBSERVANCE))
            12 to 25 -> result.add(Holiday("Lễ Giáng sinh", "Giáng sinh", Holiday.Kind.SOLAR_OBSERVANCE))
        }
        return result
    }
}
