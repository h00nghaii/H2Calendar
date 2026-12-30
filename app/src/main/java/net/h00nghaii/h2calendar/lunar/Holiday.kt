package net.h00nghaii.h2calendar.lunar

data class Holiday(
    val name: String,
    val shortName: String,
    val kind: Kind
) {
    enum class Kind {
        LUNAR_MAJOR,
        LUNAR_CULTURAL,
        SOLAR_PUBLIC,
        SOLAR_OBSERVANCE
    }

    val id: String
        get() = "${kind.name}-$name"
}
