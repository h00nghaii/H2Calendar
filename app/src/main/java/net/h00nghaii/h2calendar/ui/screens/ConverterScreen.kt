package net.h00nghaii.h2calendar.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowForward
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material.icons.rounded.ChevronLeft
import androidx.compose.material.icons.rounded.ChevronRight
import androidx.compose.material.icons.rounded.ContentCopy
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.IconButtonDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedCard
import androidx.compose.material3.OutlinedIconButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.platform.LocalClipboardManager
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import kotlinx.coroutines.delay
import net.h00nghaii.h2calendar.lunar.CalendarDayItem
import net.h00nghaii.h2calendar.lunar.CalendarGridBuilder
import net.h00nghaii.h2calendar.lunar.CanChiCalculator
import net.h00nghaii.h2calendar.lunar.SolarDate
import net.h00nghaii.h2calendar.lunar.VietnameseLunarCalendar
import net.h00nghaii.h2calendar.ui.AppState
import net.h00nghaii.h2calendar.ui.theme.AppDimensions
import net.h00nghaii.h2calendar.ui.theme.LocalH2CalendarPalette

@Composable
fun ConverterScreen(appState: AppState) {
    val palette = LocalH2CalendarPalette.current
    val clipboard = LocalClipboardManager.current

    var isLunarToSolar by remember { mutableStateOf(false) }
    var solarDay by remember { mutableIntStateOf(appState.selectedDay.solar.day) }
    var solarMonth by remember { mutableIntStateOf(appState.selectedDay.solar.month) }
    var solarYear by remember { mutableIntStateOf(appState.selectedDay.solar.year) }

    var lunarDay by remember { mutableIntStateOf(appState.selectedDay.lunar.day) }
    var lunarMonth by remember { mutableIntStateOf(appState.selectedDay.lunar.month) }
    var lunarIsLeap by remember { mutableStateOf(appState.selectedDay.lunar.isLeap) }
    var lunarYear by remember { mutableIntStateOf(appState.selectedDay.lunar.year) }

    var copiedFeedback by remember { mutableStateOf(false) }

    LaunchedEffect(copiedFeedback) {
        if (copiedFeedback) {
            delay(1500)
            copiedFeedback = false
        }
    }

    fun syncFromSolar(target: SolarDate) {
        solarYear = target.year.coerceIn(1900, 2100)
        solarMonth = target.month
        val maxD = CalendarGridBuilder.daysInSolarMonth(solarYear, solarMonth)
        solarDay = target.day.coerceAtMost(maxD)
        val lunar = VietnameseLunarCalendar.solarToLunar(solarDay, solarMonth, solarYear)
        lunarYear = lunar.year.coerceIn(1900, 2100)
        lunarMonth = lunar.month
        lunarIsLeap = lunar.isLeap
        lunarDay = lunar.day
    }

    val maxSolarDays = remember(solarYear, solarMonth) {
        CalendarGridBuilder.daysInSolarMonth(solarYear, solarMonth)
    }
    if (solarDay > maxSolarDays) solarDay = maxSolarDays

    val leapMonthInLunarYear = remember(lunarYear) {
        VietnameseLunarCalendar.leapMonth(lunarYear)
    }
    if (lunarIsLeap && leapMonthInLunarYear != lunarMonth) {
        lunarIsLeap = false
    }
    val maxLunarDays = remember(lunarMonth, lunarYear, lunarIsLeap) {
        VietnameseLunarCalendar.daysInLunarMonth(lunarMonth, lunarYear, lunarIsLeap).let {
            if (it <= 0) 29 else it
        }
    }
    if (lunarDay > maxLunarDays) lunarDay = maxLunarDays

    val resultSolar = remember(isLunarToSolar, lunarDay, lunarMonth, lunarYear, lunarIsLeap, maxLunarDays, solarDay, solarMonth, solarYear, maxSolarDays, appState.today) {
        if (isLunarToSolar) {
            val converted = VietnameseLunarCalendar.lunarToSolar(
                lunarDay.coerceIn(1, maxLunarDays),
                lunarMonth,
                lunarYear,
                lunarIsLeap
            )
            if (converted.year == 0) appState.today else converted
        } else {
            SolarDate(solarDay.coerceIn(1, maxSolarDays), solarMonth, solarYear)
        }
    }

    val dayItem = remember(appState.today, resultSolar) {
        CalendarDayItem.make(resultSolar, isInDisplayedMonth = true, today = appState.today)
    }
    val relativeLabel = appState.relativeDaysLabel(dayItem.solar)
    val configuration = LocalConfiguration.current
    val isTablet = configuration.screenWidthDp >= 600

    val inputSection = @Composable {
        Column(verticalArrangement = Arrangement.spacedBy(14.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = "Đổi Ngày Âm ↔ Dương",
                        color = palette.primaryText,
                        style = MaterialTheme.typography.titleLarge,
                        fontWeight = FontWeight.Bold
                    )
                    Text(
                        text = "Chính xác 100% offline từ năm 1900 đến 2100 (UTC+7)",
                        color = palette.subtleText,
                        style = MaterialTheme.typography.bodySmall
                    )
                }
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                SegmentedToggle(
                    leftLabel = "Dương → Âm",
                    rightLabel = "Âm → Dương",
                    selectedRight = isLunarToSolar,
                    onSelectRight = { selectRight ->
                        if (selectRight != isLunarToSolar) {
                            syncFromSolar(resultSolar)
                            isLunarToSolar = selectRight
                        }
                    },
                    modifier = Modifier.weight(1f)
                )

                OutlinedButton(
                    onClick = { syncFromSolar(appState.today) },
                    modifier = Modifier.height(AppDimensions.buttonHeightSmall),
                    shape = AppDimensions.shapeSmall,
                    border = BorderStroke(1.dp, palette.oceanBlueBorder),
                    colors = ButtonDefaults.outlinedButtonColors(
                        containerColor = palette.oceanBlueSoft,
                        contentColor = palette.oceanBlueText
                    ),
                    contentPadding = AppDimensions.buttonPaddingSmall
                ) {
                    Text(
                        text = "Hôm nay",
                        style = MaterialTheme.typography.labelMedium,
                        fontWeight = FontWeight.SemiBold,
                        maxLines = 1,
                        softWrap = false
                    )
                }
            }

            OutlinedCard(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(16.dp),
                border = BorderStroke(1.dp, palette.cardBorder),
                colors = CardDefaults.outlinedCardColors(containerColor = palette.cardBackground)
            ) {
                Column(
                    modifier = Modifier.padding(14.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    if (!isLunarToSolar) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            NumberStepper(
                                label = "Ngày",
                                value = solarDay,
                                range = 1..maxSolarDays,
                                onChange = { solarDay = it },
                                modifier = Modifier.weight(1f)
                            )
                            NumberStepper(
                                label = "Tháng",
                                value = solarMonth,
                                range = 1..12,
                                onChange = { solarMonth = it },
                                modifier = Modifier.weight(1f)
                            )
                        }
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = "Năm Dương lịch",
                                color = palette.subtleText,
                                style = MaterialTheme.typography.bodyMedium,
                                fontWeight = FontWeight.Medium
                            )
                            Spacer(modifier = Modifier.weight(1f))
                            YearStepper(
                                year = solarYear,
                                onYearChange = { solarYear = it }
                            )
                        }
                    } else {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            NumberStepper(
                                label = "Ngày ÂL",
                                value = lunarDay,
                                range = 1..maxLunarDays,
                                onChange = { lunarDay = it },
                                modifier = Modifier.weight(1f)
                            )
                            NumberStepper(
                                label = "Tháng ÂL",
                                value = lunarMonth,
                                range = 1..12,
                                onChange = { lunarMonth = it },
                                modifier = Modifier.weight(1f)
                            )
                        }
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            val (_, emoji) = CanChiCalculator.zodiac(lunarYear)
                            Column {
                                Text(
                                    text = "Năm ${CanChiCalculator.yearCanChi(lunarYear)} $emoji",
                                    color = palette.primaryText,
                                    style = MaterialTheme.typography.titleSmall,
                                    fontWeight = FontWeight.SemiBold
                                )
                                if (leapMonthInLunarYear != null) {
                                    Text(
                                        text = "Năm nhuận tháng $leapMonthInLunarYear",
                                        color = palette.moonGold,
                                        style = MaterialTheme.typography.bodySmall,
                                        fontWeight = FontWeight.SemiBold
                                    )
                                }
                            }
                            Spacer(modifier = Modifier.weight(1f))
                            YearStepper(
                                year = lunarYear,
                                onYearChange = { lunarYear = it }
                            )
                        }
                        if (leapMonthInLunarYear != null && leapMonthInLunarYear == lunarMonth) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text(
                                    text = "Tháng $lunarMonth nhuận",
                                    color = palette.moonGold,
                                    style = MaterialTheme.typography.bodyMedium,
                                    fontWeight = FontWeight.SemiBold
                                )
                                Spacer(modifier = Modifier.weight(1f))
                                Switch(
                                    checked = lunarIsLeap,
                                    onCheckedChange = { lunarIsLeap = it },
                                    colors = SwitchDefaults.colors(
                                        checkedThumbColor = Color.White,
                                        checkedTrackColor = palette.oceanBlue
                                    )
                                )
                            }
                        }
                    }
                }
            }
        }
    }

    val resultSection = @Composable {
        Column(verticalArrangement = Arrangement.spacedBy(14.dp)) {
            OutlinedCard(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(16.dp),
                border = BorderStroke(1.dp, palette.oceanBlueBorder),
                colors = CardDefaults.outlinedCardColors(containerColor = palette.cardBackground)
            ) {
                Column(
                    modifier = Modifier.padding(14.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = if (isLunarToSolar) "KẾT QUẢ DƯƠNG LỊCH" else "KẾT QUẢ ÂM LỊCH",
                            color = palette.oceanBlueText,
                            style = MaterialTheme.typography.labelSmall,
                            fontWeight = FontWeight.Bold
                        )
                        Spacer(modifier = Modifier.weight(1f))
                        Surface(
                            shape = RoundedCornerShape(6.dp),
                            color = if (dayItem.isToday) palette.oceanBlue else palette.oceanBlueSoft
                        ) {
                            Text(
                                text = relativeLabel,
                                modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp),
                                color = if (dayItem.isToday) Color.White else palette.oceanBlueText,
                                style = MaterialTheme.typography.labelSmall,
                                fontWeight = FontWeight.Bold
                            )
                        }
                    }

                    if (isLunarToSolar) {
                        Text(
                            text = "${dayItem.solar.vietnameseWeekdayName}, ${dayItem.solar.formattedDDMMYYYY}",
                            color = palette.primaryText,
                            style = MaterialTheme.typography.titleLarge,
                            fontWeight = FontWeight.ExtraBold
                        )
                        Text(
                            text = "Âm lịch: ${dayItem.lunar.dayDisplayName} ${dayItem.lunar.monthDisplayName}, năm ${dayItem.canChi.yearName} ${dayItem.canChi.zodiacEmoji}",
                            color = palette.subtleText,
                            style = MaterialTheme.typography.bodyMedium
                        )
                    } else {
                        Text(
                            text = "${dayItem.lunar.dayDisplayName}, ${dayItem.lunar.monthDisplayName}",
                            color = palette.primaryText,
                            style = MaterialTheme.typography.titleLarge,
                            fontWeight = FontWeight.ExtraBold
                        )
                        val leapTag = if (dayItem.lunar.isLeap) "N" else ""
                        val lengthLabel = if (dayItem.lunar.monthLength == 30) "Tháng đủ (30)" else "Tháng thiếu (29)"
                        Text(
                            text = "Năm ${dayItem.canChi.yearName} ${dayItem.canChi.zodiacEmoji} · ${dayItem.lunar.day}/${dayItem.lunar.month}$leapTag/${dayItem.lunar.year} ÂL · $lengthLabel",
                            color = palette.subtleText,
                            style = MaterialTheme.typography.bodyMedium
                        )
                    }

                    Text(
                        text = "Ngày ${dayItem.canChi.dayName} • Tháng ${dayItem.canChi.monthName} • Năm ${dayItem.canChi.yearName}",
                        color = palette.subtleText,
                        style = MaterialTheme.typography.bodySmall,
                        fontWeight = FontWeight.Medium
                    )

                    if (dayItem.holidays.isNotEmpty()) {
                        Surface(
                            shape = RoundedCornerShape(6.dp),
                            color = palette.oceanBlueSoft
                        ) {
                            Text(
                                text = "✨ ${dayItem.holidays.joinToString(" · ") { it.name }}",
                                modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp),
                                color = palette.oceanBlueText,
                                style = MaterialTheme.typography.labelMedium,
                                fontWeight = FontWeight.SemiBold
                            )
                        }
                    }
                }
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                OutlinedButton(
                    onClick = {
                        val leapTag = if (dayItem.lunar.isLeap) "N" else ""
                        val copyText = "${dayItem.solar.vietnameseWeekdayName}, ${dayItem.solar.formattedDDMMYYYY} = ${dayItem.lunar.dayDisplayName} ${dayItem.lunar.monthDisplayName}, năm ${dayItem.canChi.yearName} (${dayItem.lunar.day}/${dayItem.lunar.month}$leapTag/${dayItem.lunar.year} ÂL)"
                        clipboard.setText(AnnotatedString(copyText))
                        copiedFeedback = true
                    },
                    modifier = Modifier
                        .weight(1f)
                        .height(AppDimensions.buttonHeightLarge),
                    shape = AppDimensions.shapeMedium,
                    border = BorderStroke(1.dp, palette.cardBorder),
                    colors = ButtonDefaults.outlinedButtonColors(
                        containerColor = palette.cardBackground,
                        contentColor = if (copiedFeedback) palette.jadeAccent else palette.primaryText
                    )
                ) {
                    Icon(
                        imageVector = if (copiedFeedback) Icons.Rounded.Check else Icons.Rounded.ContentCopy,
                        contentDescription = null,
                        modifier = Modifier.size(AppDimensions.iconSizeSmall)
                    )
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(
                        text = if (copiedFeedback) "Đã sao chép" else "Sao chép",
                        style = MaterialTheme.typography.labelLarge,
                        fontWeight = FontWeight.SemiBold
                    )
                }

                Button(
                    onClick = {
                        appState.jumpToMonth(dayItem.solar.year, dayItem.solar.month, dayItem.solar)
                    },
                    modifier = Modifier
                        .weight(1f)
                        .height(AppDimensions.buttonHeightLarge),
                    shape = AppDimensions.shapeMedium,
                    colors = ButtonDefaults.buttonColors(containerColor = palette.oceanBlue)
                ) {
                    Text(
                        text = "Xem trên lịch",
                        color = Color.White,
                        style = MaterialTheme.typography.labelLarge,
                        fontWeight = FontWeight.SemiBold
                    )
                    Spacer(modifier = Modifier.width(6.dp))
                    Icon(
                        imageVector = Icons.AutoMirrored.Rounded.ArrowForward,
                        contentDescription = null,
                        modifier = Modifier.size(AppDimensions.iconSizeSmall),
                        tint = Color.White
                    )
                }
            }
        }
    }

    if (isTablet) {
        Row(
            modifier = Modifier
                .fillMaxSize()
                .background(palette.background)
                .padding(16.dp),
            horizontalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            Column(
                modifier = Modifier
                    .weight(1f)
                    .verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(14.dp)
            ) {
                inputSection()
            }
            Column(
                modifier = Modifier
                    .weight(1f)
                    .verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(14.dp)
            ) {
                resultSection()
            }
        }
    } else {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .background(palette.background)
                .verticalScroll(rememberScrollState())
                .padding(14.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            inputSection()
            resultSection()
        }
    }
}

@Composable
fun NumberStepper(
    label: String,
    value: Int,
    range: IntRange,
    onChange: (Int) -> Unit,
    modifier: Modifier = Modifier
) {
    val palette = LocalH2CalendarPalette.current
    Column(
        modifier = modifier,
        verticalArrangement = Arrangement.spacedBy(4.dp)
    ) {
        Text(
            text = label,
            color = palette.subtleText,
            style = MaterialTheme.typography.labelSmall,
            fontWeight = FontWeight.Medium
        )
        Surface(
            modifier = Modifier
                .fillMaxWidth()
                .height(36.dp),
            shape = RoundedCornerShape(8.dp),
            color = palette.chipBackground,
            border = BorderStroke(1.dp, palette.cardBorder)
        ) {
            Row(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(horizontal = 4.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                IconButton(
                    onClick = { onChange(if (value <= range.first) range.last else value - 1) },
                    modifier = Modifier.size(28.dp)
                ) {
                    Icon(
                        imageVector = Icons.Rounded.ChevronLeft,
                        contentDescription = null,
                        modifier = Modifier.size(16.dp),
                        tint = palette.subtleText
                    )
                }
                Text(
                    text = value.toString(),
                    modifier = Modifier.weight(1f),
                    color = palette.primaryText,
                    style = MaterialTheme.typography.labelLarge,
                    fontWeight = FontWeight.Bold,
                    textAlign = TextAlign.Center
                )
                IconButton(
                    onClick = { onChange(if (value >= range.last) range.first else value + 1) },
                    modifier = Modifier.size(28.dp)
                ) {
                    Icon(
                        imageVector = Icons.Rounded.ChevronRight,
                        contentDescription = null,
                        modifier = Modifier.size(16.dp),
                        tint = palette.subtleText
                    )
                }
            }
        }
    }
}

@Composable
fun SegmentedToggle(
    leftLabel: String,
    rightLabel: String,
    selectedRight: Boolean,
    onSelectRight: (Boolean) -> Unit,
    modifier: Modifier = Modifier,
    activeColor: Color = LocalH2CalendarPalette.current.oceanBlue
) {
    val palette = LocalH2CalendarPalette.current
    Surface(
        modifier = modifier.height(AppDimensions.buttonHeightSmall),
        shape = AppDimensions.shapeSmall,
        color = palette.cardBackground,
        border = BorderStroke(1.dp, palette.cardBorder)
    ) {
        Row(
            modifier = Modifier
                .fillMaxSize()
                .padding(3.dp)
        ) {
            Surface(
                onClick = { onSelectRight(false) },
                modifier = Modifier
                    .weight(1f)
                    .fillMaxHeight(),
                shape = AppDimensions.shapeSmall,
                color = if (!selectedRight) activeColor else Color.Transparent
            ) {
                Box(
                    modifier = Modifier.padding(horizontal = 4.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = leftLabel,
                        color = if (!selectedRight) Color.White else palette.subtleText,
                        style = MaterialTheme.typography.labelMedium,
                        fontWeight = FontWeight.Bold,
                        textAlign = TextAlign.Center
                    )
                }
            }
            Surface(
                onClick = { onSelectRight(true) },
                modifier = Modifier
                    .weight(1f)
                    .fillMaxHeight(),
                shape = AppDimensions.shapeSmall,
                color = if (selectedRight) activeColor else Color.Transparent
            ) {
                Box(
                    modifier = Modifier.padding(horizontal = 4.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = rightLabel,
                        color = if (selectedRight) Color.White else palette.subtleText,
                        style = MaterialTheme.typography.labelMedium,
                        fontWeight = FontWeight.Bold,
                        textAlign = TextAlign.Center
                    )
                }
            }
        }
    }
}

@Composable
fun YearStepper(
    year: Int,
    onYearChange: (Int) -> Unit,
    minYear: Int = 1900,
    maxYear: Int = 2100
) {
    val palette = LocalH2CalendarPalette.current
    var text by remember(year) { mutableStateOf(year.toString()) }

    Surface(
        modifier = Modifier.height(AppDimensions.buttonHeightSmall),
        shape = AppDimensions.shapeSmall,
        color = palette.chipBackground,
        border = BorderStroke(1.dp, palette.cardBorder)
    ) {
        Row(
            modifier = Modifier
                .fillMaxHeight()
                .padding(horizontal = 3.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            IconButton(
                onClick = {
                    val next = (year - 1).coerceAtLeast(minYear)
                    text = next.toString()
                    onYearChange(next)
                },
                modifier = Modifier.size(28.dp)
            ) {
                Icon(
                    imageVector = Icons.Rounded.ChevronLeft,
                    contentDescription = null,
                    modifier = Modifier.size(16.dp),
                    tint = palette.subtleText
                )
            }

            BasicTextField(
                value = text,
                onValueChange = { raw ->
                    val digits = raw.filter { it.isDigit() }.take(4)
                    text = digits
                    if (digits.length == 4) {
                        val parsed = digits.toIntOrNull()
                        if (parsed != null && parsed in minYear..maxYear && parsed != year) {
                            onYearChange(parsed)
                        }
                    }
                },
                modifier = Modifier.width(54.dp),
                singleLine = true,
                textStyle = TextStyle(
                    color = palette.primaryText,
                    fontSize = 14.sp,
                    fontWeight = FontWeight.Bold,
                    textAlign = TextAlign.Center
                ),
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                cursorBrush = SolidColor(palette.oceanBlueText)
            )

            IconButton(
                onClick = {
                    val next = (year + 1).coerceAtMost(maxYear)
                    text = next.toString()
                    onYearChange(next)
                },
                modifier = Modifier.size(28.dp)
            ) {
                Icon(
                    imageVector = Icons.Rounded.ChevronRight,
                    contentDescription = null,
                    modifier = Modifier.size(16.dp),
                    tint = palette.subtleText
                )
            }
        }
    }
}
