package net.h00nghaii.h2calendar.ui.screens

import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.gestures.detectHorizontalDragGestures
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.ChevronLeft
import androidx.compose.material.icons.rounded.ChevronRight
import androidx.compose.material.icons.rounded.KeyboardArrowDown
import androidx.compose.material.icons.rounded.NightsStay
import androidx.compose.material.icons.rounded.Notifications
import androidx.compose.material.icons.rounded.NotificationsActive
import androidx.compose.material.icons.rounded.Schedule
import androidx.compose.material.icons.rounded.Star
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButtonDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedCard
import androidx.compose.material3.OutlinedIconButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import kotlinx.coroutines.delay
import net.h00nghaii.h2calendar.lunar.CalendarDayItem
import net.h00nghaii.h2calendar.lunar.Holiday
import net.h00nghaii.h2calendar.lunar.MemorialCalculator
import net.h00nghaii.h2calendar.lunar.MemorialDay
import net.h00nghaii.h2calendar.lunar.MemorialOccurrence
import net.h00nghaii.h2calendar.lunar.SolarDate
import net.h00nghaii.h2calendar.lunar.VietnameseHolidays
import net.h00nghaii.h2calendar.lunar.VietnameseLunarCalendar
import net.h00nghaii.h2calendar.ui.AppState
import net.h00nghaii.h2calendar.ui.components.MonthYearPickerDialog
import net.h00nghaii.h2calendar.ui.components.NotificationSettingsDialog
import net.h00nghaii.h2calendar.ui.components.SmallSquareIconButton
import net.h00nghaii.h2calendar.ui.components.ThemeToggleButton
import net.h00nghaii.h2calendar.ui.theme.AppDimensions
import net.h00nghaii.h2calendar.ui.theme.LocalH2CalendarPalette

private val MONTH_WEEKDAY_LABELS = listOf("T2", "T3", "T4", "T5", "T6", "T7", "CN")

@Composable
fun MonthScreen(
    appState: AppState,
    onRequestNotificationPermission: () -> Unit
) {
    val palette = LocalH2CalendarPalette.current
    val monthModel = appState.displayedMonthModel()
    val memorialsInMonth = remember(appState.memorials, monthModel, appState.today) {
        MemorialCalculator.inMonth(appState.memorials, monthModel, appState.today)
    }
    val memorialsBySolar = remember(monthModel, appState.memorials) {
        monthModel.days.associate { dayItem ->
            dayItem.solar to appState.memorialsMatching(dayItem.solar, dayItem.lunar)
        }
    }
    val upcomingMemorials = remember(appState.memorials, appState.today) {
        MemorialCalculator.sortedUpcoming(appState.memorials, appState.today)
    }
    val weeks = remember(monthModel) { monthModel.days.chunked(7) }

    var showMonthYearPicker by remember { mutableStateOf(false) }
    var showNotificationsDialog by remember { mutableStateOf(false) }
    var pulseToday by remember { mutableStateOf(false) }

    LaunchedEffect(pulseToday) {
        if (pulseToday) {
            delay(420)
            pulseToday = false
        }
    }

    val isViewingToday = appState.displayedYear == appState.today.year &&
        appState.displayedMonth == appState.today.month &&
        appState.selectedDay.solar == appState.today

    val configuration = LocalConfiguration.current
    val isTablet = configuration.screenWidthDp >= 600

    val headerRow = @Composable {
        Surface(
            modifier = Modifier.fillMaxWidth(),
            color = palette.background
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 14.dp, vertical = AppDimensions.spaceSm),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Surface(
                    modifier = Modifier.size(38.dp),
                    shape = AppDimensions.shapeMedium,
                    color = palette.oceanBlue
                ) {
                    Box(contentAlignment = Alignment.Center) {
                        Icon(
                            imageVector = Icons.Rounded.NightsStay,
                            contentDescription = null,
                            modifier = Modifier.size(AppDimensions.iconSizeLarge),
                            tint = Color.White
                        )
                    }
                }

                Spacer(modifier = Modifier.width(AppDimensions.spaceSm))

                Surface(
                    onClick = { showMonthYearPicker = true },
                    modifier = Modifier.weight(1f),
                    shape = AppDimensions.shapeSmall,
                    color = Color.Transparent
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 4.dp, vertical = 2.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = "Tháng ${appState.displayedMonth}, ${appState.displayedYear}",
                            modifier = Modifier.weight(1f, fill = false),
                            color = palette.primaryText,
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold
                        )
                        Icon(
                            imageVector = Icons.Rounded.KeyboardArrowDown,
                            contentDescription = null,
                            modifier = Modifier.size(AppDimensions.iconSizeLarge),
                            tint = palette.subtleText
                        )
                    }
                }

                Spacer(modifier = Modifier.width(6.dp))

                Row(
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    ThemeToggleButton(
                        themeMode = appState.themeMode,
                        onClick = { appState.cycleThemeMode() }
                    )

                    OutlinedIconButton(
                        onClick = { showNotificationsDialog = true },
                        modifier = Modifier.size(AppDimensions.buttonHeightSmall),
                        shape = AppDimensions.shapeSmall,
                        border = BorderStroke(1.dp, palette.cardBorder),
                        colors = IconButtonDefaults.outlinedIconButtonColors(
                            containerColor = palette.cardBackground,
                            contentColor = if (appState.notificationPreferences.isAnyEnabled) palette.oceanBlueText else palette.subtleText
                        )
                    ) {
                        Icon(
                            imageVector = if (appState.notificationPreferences.isAnyEnabled) Icons.Rounded.NotificationsActive else Icons.Rounded.Notifications,
                            contentDescription = "Thông báo",
                            modifier = Modifier.size(AppDimensions.iconSizeMedium)
                        )
                    }

                    OutlinedButton(
                        onClick = {
                            appState.goToToday()
                            pulseToday = true
                        },
                        modifier = Modifier.height(AppDimensions.buttonHeightSmall),
                        shape = AppDimensions.shapeSmall,
                        contentPadding = AppDimensions.buttonPaddingSmall,
                        border = BorderStroke(1.dp, if (isViewingToday) palette.cardBorder else palette.oceanBlueBorder),
                        colors = ButtonDefaults.outlinedButtonColors(
                            containerColor = if (isViewingToday) palette.cardBackground else palette.oceanBlueSoft,
                            contentColor = if (isViewingToday) palette.subtleText else palette.oceanBlueText
                        )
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
            }
        }
    }

    val calendarGridSection = @Composable {
        Column(verticalArrangement = Arrangement.spacedBy(14.dp)) {
            // Lunar month summary + prev/next month buttons
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = monthModel.lunarSummary,
                    modifier = Modifier.weight(1f),
                    color = palette.subtleText,
                    style = MaterialTheme.typography.bodyMedium,
                    fontWeight = FontWeight.Medium
                )
                Spacer(modifier = Modifier.width(8.dp))
                Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    SmallSquareIconButton(
                        icon = Icons.Rounded.ChevronLeft,
                        onClick = { appState.previousMonth() }
                    )
                    SmallSquareIconButton(
                        icon = Icons.Rounded.ChevronRight,
                        onClick = { appState.nextMonth() }
                    )
                }
            }

            // Calendar grid card with horizontal swipe
            var dragOffset by remember { mutableFloatStateOf(0f) }
            OutlinedCard(
                modifier = Modifier
                    .fillMaxWidth()
                    .pointerInput(appState.displayedYear, appState.displayedMonth) {
                        detectHorizontalDragGestures(
                            onDragEnd = {
                                if (dragOffset < -70f) {
                                    appState.nextMonth()
                                } else if (dragOffset > 70f) {
                                    appState.previousMonth()
                                }
                                dragOffset = 0f
                            },
                            onDragCancel = { dragOffset = 0f },
                            onHorizontalDrag = { _, dragAmount ->
                                dragOffset += dragAmount
                            }
                        )
                    },
                shape = RoundedCornerShape(18.dp),
                border = BorderStroke(1.dp, palette.cardBorder),
                colors = CardDefaults.outlinedCardColors(containerColor = palette.cardBackground)
            ) {
                Column(
                    modifier = Modifier.padding(horizontal = 7.dp, vertical = 12.dp),
                    verticalArrangement = Arrangement.spacedBy(5.dp)
                ) {
                    Row(modifier = Modifier.fillMaxWidth()) {
                        MONTH_WEEKDAY_LABELS.forEachIndexed { index, label ->
                            Text(
                                text = label,
                                modifier = Modifier.weight(1f),
                                color = if (index == 6) palette.oceanBlueText else palette.subtleText,
                                style = MaterialTheme.typography.labelMedium,
                                fontWeight = FontWeight.Bold,
                                textAlign = TextAlign.Center
                            )
                        }
                    }

                    Spacer(modifier = Modifier.height(2.dp))

                    weeks.forEach { week ->
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(3.dp)
                        ) {
                            week.forEach { dayItem ->
                                val matchingMemorials = memorialsBySolar[dayItem.solar] ?: emptyList()
                                val isSelected = dayItem.solar == appState.selectedDay.solar
                                val isPulsing = dayItem.isToday && pulseToday
                                DayCell(
                                    item = dayItem,
                                    matchingMemorials = matchingMemorials,
                                    isSelected = isSelected,
                                    isPulsing = isPulsing,
                                    modifier = Modifier.weight(1f),
                                    onClick = { appState.selectDay(dayItem) }
                                )
                            }
                        }
                    }
                }
            }

            // Legend footer
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 4.dp, vertical = 4.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                LegendDot(color = palette.oceanBlueText, label = "Mùng 1 / Lễ")
                Spacer(modifier = Modifier.width(10.dp))
                LegendDot(color = palette.moonGold, label = "Rằm")
                Spacer(modifier = Modifier.width(10.dp))
                LegendDot(color = palette.jadeAccent, label = "Lễ DL")
                if (appState.memorials.isNotEmpty()) {
                    Spacer(modifier = Modifier.width(10.dp))
                    LegendDot(color = palette.memorialAccent, label = "Sự kiện")
                }
                Spacer(modifier = Modifier.weight(1f))
                Icon(
                    imageVector = Icons.Rounded.NightsStay,
                    contentDescription = null,
                    modifier = Modifier.size(14.dp),
                    tint = palette.oceanBlueText
                )
                Spacer(modifier = Modifier.width(4.dp))
                Text(
                    text = "H2Calendar • h00nghaii",
                    color = palette.subtleText,
                    style = MaterialTheme.typography.labelSmall,
                    fontWeight = FontWeight.Bold
                )
            }
        }
    }

    val detailsSection = @Composable {
        Column(verticalArrangement = Arrangement.spacedBy(14.dp)) {
            SelectedDayDetailCard(
                dayItem = appState.selectedDay,
                memorials = memorialsBySolar[appState.selectedDay.solar]
                    ?: appState.memorialsMatching(appState.selectedDay.solar, appState.selectedDay.lunar),
                relativeLabel = appState.relativeDaysLabel(appState.selectedDay.solar)
            )

            if (memorialsInMonth.isNotEmpty()) {
                MonthMemorialsCard(
                    month = monthModel.month,
                    occurrences = memorialsInMonth,
                    selectedSolar = appState.selectedDay.solar,
                    onSelectOccurrence = { occ ->
                        appState.selectDay(CalendarDayItem.make(occ.solarDate, true, appState.today))
                    }
                )
            }

            UpcomingEventsCard(
                today = appState.today,
                upcomingMemorials = upcomingMemorials,
                onSelectDate = { solar ->
                    appState.jumpToMonth(solar.year, solar.month, solar)
                }
            )
        }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(palette.background)
    ) {
        headerRow()

        if (isTablet) {
            Row(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(horizontal = 16.dp, vertical = 6.dp),
                horizontalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                Column(
                    modifier = Modifier
                        .weight(1.15f)
                        .verticalScroll(rememberScrollState()),
                    verticalArrangement = Arrangement.spacedBy(14.dp)
                ) {
                    calendarGridSection()
                }

                Column(
                    modifier = Modifier
                        .weight(0.85f)
                        .verticalScroll(rememberScrollState()),
                    verticalArrangement = Arrangement.spacedBy(14.dp)
                ) {
                    detailsSection()
                }
            }
        } else {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .verticalScroll(rememberScrollState())
                    .padding(horizontal = 12.dp, vertical = 6.dp),
                verticalArrangement = Arrangement.spacedBy(14.dp)
            ) {
                calendarGridSection()
                detailsSection()
            }
        }
    }

    if (showMonthYearPicker) {
        MonthYearPickerDialog(
            appState = appState,
            onDismiss = { showMonthYearPicker = false }
        )
    }

    if (showNotificationsDialog) {
        NotificationSettingsDialog(
            appState = appState,
            onRequestPermission = onRequestNotificationPermission,
            onDismiss = { showNotificationsDialog = false }
        )
    }
}

@Composable
private fun DayCell(
    item: CalendarDayItem,
    matchingMemorials: List<MemorialDay>,
    isSelected: Boolean,
    isPulsing: Boolean,
    modifier: Modifier = Modifier,
    onClick: () -> Unit
) {
    val palette = LocalH2CalendarPalette.current
    val isMajorHoliday = item.holidays.any {
        it.kind == Holiday.Kind.LUNAR_MAJOR || it.kind == Holiday.Kind.SOLAR_PUBLIC
    }
    val isLunarCultural = item.holidays.any { it.kind == Holiday.Kind.LUNAR_CULTURAL }
    val isSolarObservance = item.holidays.any { it.kind == Holiday.Kind.SOLAR_OBSERVANCE }
    val emphasize = item.isToday || isSelected

    val cellModifier = if (item.isToday) {
        val scale by animateFloatAsState(
            targetValue = if (isPulsing) 1.09f else 1.0f,
            animationSpec = spring(dampingRatio = 0.5f, stiffness = Spring.StiffnessMediumLow),
            label = "todayPulse"
        )
        modifier
            .height(52.dp)
            .graphicsLayer {
                scaleX = scale
                scaleY = scale
            }
    } else {
        modifier.height(52.dp)
    }

    val dots = buildList {
        if (matchingMemorials.isNotEmpty()) {
            add(if (item.isToday) Color.White else palette.memorialAccent)
        }
        if (isMajorHoliday) {
            add(if (item.isToday) Color.White else palette.oceanBlueText)
        } else if (item.isFullMoon || isLunarCultural) {
            add(if (item.isToday) Color.White.copy(alpha = 0.9f) else palette.moonGold)
        } else if (isSolarObservance) {
            add(if (item.isToday) Color.White.copy(alpha = 0.85f) else palette.jadeAccent)
        }
    }

    val solarColor = when {
        item.isToday -> Color.White
        !item.isInDisplayedMonth -> palette.mutedText
        item.isSunday || isMajorHoliday -> palette.oceanBlueText
        else -> palette.primaryText
    }

    val lunarColor = when {
        item.isToday -> Color.White.copy(alpha = 0.95f)
        !item.isInDisplayedMonth -> palette.mutedText.copy(alpha = 0.72f)
        item.isFirstLunarDay || isMajorHoliday -> palette.oceanBlueText
        item.isFullMoon || isLunarCultural -> palette.moonGold
        else -> palette.subtleText
    }

    val bgColor = when {
        item.isToday -> palette.oceanBlue
        isSelected -> palette.selectedFill
        item.isInDisplayedMonth && item.isFirstLunarDay -> palette.oceanBlueSoft
        item.isInDisplayedMonth && item.isFullMoon -> palette.moonGoldSoft
        else -> Color.Transparent
    }

    val borderColor = when {
        isPulsing -> Color.White.copy(alpha = 0.9f)
        isSelected && !item.isToday -> palette.oceanBlue.copy(alpha = 0.85f)
        else -> Color.Transparent
    }

    Surface(
        onClick = onClick,
        modifier = cellModifier,
        shape = RoundedCornerShape(9.dp),
        color = bgColor,
        border = BorderStroke(if (isPulsing) 2.dp else 1.5.dp, borderColor)
    ) {
        Box(contentAlignment = Alignment.Center) {
            Column(
                modifier = Modifier.padding(bottom = if (dots.isNotEmpty()) 4.dp else 0.dp),
                verticalArrangement = Arrangement.Center,
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Text(
                    text = item.solar.day.toString(),
                    color = solarColor,
                    style = if (emphasize) MaterialTheme.typography.titleMedium else MaterialTheme.typography.bodyLarge,
                    fontWeight = if (emphasize) FontWeight.ExtraBold else FontWeight.SemiBold,
                    lineHeight = if (emphasize) 22.sp else 17.sp,
                    maxLines = 1
                )
                Text(
                    text = item.lunarCellLabel,
                    color = lunarColor,
                    style = MaterialTheme.typography.labelSmall,
                    fontWeight = if (emphasize || item.isFirstLunarDay || item.isFullMoon) {
                        FontWeight.Bold
                    } else {
                        FontWeight.Medium
                    },
                    lineHeight = 11.sp,
                    maxLines = 1
                )
            }

            if (dots.isNotEmpty()) {
                Row(
                    modifier = Modifier
                        .align(Alignment.BottomCenter)
                        .padding(bottom = 3.dp),
                    horizontalArrangement = Arrangement.spacedBy(3.dp)
                ) {
                    dots.forEach { dotColor ->
                        Box(
                            modifier = Modifier
                                .size(4.dp)
                                .background(dotColor, CircleShape)
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun MonthMemorialsCard(
    month: Int,
    occurrences: List<MemorialOccurrence>,
    selectedSolar: SolarDate,
    onSelectOccurrence: (MemorialOccurrence) -> Unit
) {
    val palette = LocalH2CalendarPalette.current
    OutlinedCard(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(16.dp),
        border = BorderStroke(1.dp, palette.memorialBorder),
        colors = CardDefaults.outlinedCardColors(
            containerColor = palette.memorialSoft.copy(alpha = 0.65f)
        )
    ) {
        Column(
            modifier = Modifier.padding(12.dp),
            verticalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(
                    imageVector = Icons.Rounded.Star,
                    contentDescription = null,
                    modifier = Modifier.size(15.dp),
                    tint = palette.memorialAccent
                )
                Spacer(modifier = Modifier.width(5.dp))
                Text(
                    text = "Sự kiện trong Tháng $month",
                    color = palette.memorialAccent,
                    style = MaterialTheme.typography.labelLarge,
                    fontWeight = FontWeight.Bold
                )
                Spacer(modifier = Modifier.weight(1f))
                Text(
                    text = "${occurrences.size} sự kiện",
                    color = palette.subtleText,
                    style = MaterialTheme.typography.bodySmall
                )
            }

            occurrences.forEach { occ ->
                val days = occ.daysRemaining
                val badgeText = when {
                    days == 0 -> "Hôm nay"
                    days == 1 -> "Ngày mai"
                    days > 1 -> "Còn $days ngày"
                    else -> "Qua ${-days} ngày"
                }
                val urgent = days in 0..7
                val isSelected = occ.solarDate == selectedSolar

                Surface(
                    onClick = { onSelectOccurrence(occ) },
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(8.dp),
                    color = if (isSelected) palette.cardBackground else Color.Transparent
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 6.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = "${occ.memorial.emoji} ${occ.memorial.title}",
                                color = palette.primaryText,
                                style = MaterialTheme.typography.bodyMedium,
                                fontWeight = FontWeight.SemiBold
                            )
                            Text(
                                text = if (occ.memorial.isLunar) {
                                    "${occ.memorial.shortLunarLabel} → ${occ.solarDate.formattedDDMM}"
                                } else {
                                    occ.memorial.shortLunarLabel
                                },
                                color = palette.subtleText,
                                style = MaterialTheme.typography.bodySmall
                            )
                        }
                        Spacer(modifier = Modifier.width(8.dp))
                        Surface(
                            shape = RoundedCornerShape(5.dp),
                            color = when {
                                days == 0 -> palette.oceanBlue
                                urgent -> palette.oceanBlueSoft
                                else -> palette.memorialSoft
                            }
                        ) {
                            Text(
                                text = badgeText,
                                modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp),
                                color = when {
                                    days == 0 -> Color.White
                                    urgent -> palette.oceanBlueText
                                    else -> palette.memorialAccent
                                },
                                style = MaterialTheme.typography.labelSmall,
                                fontWeight = FontWeight.Bold
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun SelectedDayDetailCard(
    dayItem: CalendarDayItem,
    memorials: List<MemorialDay>,
    relativeLabel: String
) {
    val palette = LocalH2CalendarPalette.current
    val isCultural = dayItem.holidays.any { it.kind == Holiday.Kind.LUNAR_CULTURAL }
    val dayNumberColor = if (dayItem.isFullMoon || isCultural) palette.moonGold else palette.oceanBlueText

    OutlinedCard(
        modifier = Modifier.fillMaxWidth(),
        shape = AppDimensions.shapeXLarge,
        border = BorderStroke(1.dp, if (dayItem.isToday) palette.oceanBlueBorder else palette.cardBorder),
        colors = CardDefaults.outlinedCardColors(containerColor = palette.cardBackground)
    ) {
        Row(
            modifier = Modifier.padding(AppDimensions.spaceMd),
            horizontalArrangement = Arrangement.spacedBy(AppDimensions.spaceMd),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Surface(
                modifier = Modifier.width(96.dp),
                shape = AppDimensions.shapeLarge,
                color = if (dayItem.isFullMoon) palette.moonGoldSoft else palette.oceanBlueSoft,
                border = BorderStroke(
                    1.dp,
                    if (dayItem.isFullMoon) palette.moonGold.copy(alpha = 0.4f) else palette.oceanBlueBorder
                )
            ) {
                Column(
                    modifier = Modifier.padding(horizontal = 6.dp, vertical = 10.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Text(
                        text = dayItem.lunar.day.toString(),
                        color = dayNumberColor,
                        style = MaterialTheme.typography.titleLarge,
                        fontWeight = FontWeight.ExtraBold,
                        fontSize = AppDimensions.fontFocusDayNumber,
                        lineHeight = 32.sp
                    )
                    Text(
                        text = dayItem.lunar.monthDisplayName,
                        color = palette.primaryText,
                        style = MaterialTheme.typography.labelMedium,
                        fontWeight = FontWeight.Bold,
                        textAlign = TextAlign.Center
                    )
                    Text(
                        text = if (dayItem.lunar.monthLength == 30) "Tháng đủ (30)" else "Tháng thiếu (29)",
                        color = palette.subtleText,
                        style = MaterialTheme.typography.labelSmall,
                        textAlign = TextAlign.Center
                    )
                }
            }

            Column(
                modifier = Modifier.weight(1f),
                verticalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text(
                        text = "${dayItem.solar.vietnameseWeekdayName}, ${dayItem.solar.formattedDDMMYYYY}",
                        modifier = Modifier.weight(1f),
                        color = palette.primaryText,
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold
                    )
                    Spacer(modifier = Modifier.width(6.dp))
                    Surface(
                        shape = AppDimensions.shapeSmall,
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

                Text(
                    text = "Ngày ${dayItem.canChi.dayName} • Tháng ${dayItem.canChi.monthName}",
                    color = palette.subtleText,
                    style = MaterialTheme.typography.bodySmall,
                    fontWeight = FontWeight.Medium
                )

                Text(
                    text = "Năm ${dayItem.canChi.yearName} ${dayItem.canChi.zodiacEmoji}",
                    color = palette.primaryText,
                    style = MaterialTheme.typography.bodyMedium,
                    fontWeight = FontWeight.SemiBold
                )

                if (memorials.isNotEmpty() || dayItem.holidays.isNotEmpty()) {
                    Row(
                        modifier = Modifier.horizontalScroll(rememberScrollState()),
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        memorials.forEach { m ->
                            Surface(
                                shape = RoundedCornerShape(6.dp),
                                color = palette.memorialSoft,
                                border = BorderStroke(1.dp, palette.memorialBorder)
                            ) {
                                Text(
                                    text = "${m.emoji} ${m.title}",
                                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp),
                                    color = palette.memorialAccent,
                                    style = MaterialTheme.typography.labelSmall,
                                    fontWeight = FontWeight.SemiBold
                                )
                            }
                        }

                        dayItem.holidays.forEach { h ->
                            val isSolarHoliday = h.kind == Holiday.Kind.SOLAR_PUBLIC || h.kind == Holiday.Kind.SOLAR_OBSERVANCE
                            val color = if (isSolarHoliday) palette.jadeAccent else palette.oceanBlueText
                            val bg = if (isSolarHoliday) palette.jadeSoft else palette.oceanBlueSoft
                            Surface(
                                shape = RoundedCornerShape(6.dp),
                                color = bg
                            ) {
                                Row(
                                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp),
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Icon(
                                        imageVector = if (isSolarHoliday) Icons.Rounded.Star else Icons.Rounded.AutoAwesome,
                                        contentDescription = null,
                                        modifier = Modifier.size(12.dp),
                                        tint = color
                                    )
                                    Spacer(modifier = Modifier.width(4.dp))
                                    Text(
                                        text = h.name,
                                        color = color,
                                        style = MaterialTheme.typography.labelSmall,
                                        fontWeight = FontWeight.SemiBold
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}

private data class UpcomingRowModel(
    val title: String,
    val subtitle: String,
    val solarDate: SolarDate,
    val daysRemaining: Int,
    val isMemorial: Boolean,
    val isFullMoon: Boolean
)

@Composable
private fun UpcomingEventsCard(
    today: SolarDate,
    upcomingMemorials: List<MemorialOccurrence>,
    onSelectDate: (SolarDate) -> Unit
) {
    val palette = LocalH2CalendarPalette.current
    val items = remember(today, upcomingMemorials) {
        val list = mutableListOf<UpcomingRowModel>()
        upcomingMemorials.filter { it.daysRemaining >= 0 }.take(2).forEach { occ ->
            list.add(
                UpcomingRowModel(
                    title = "${occ.memorial.emoji} ${occ.memorial.title}",
                    subtitle = "${occ.memorial.shortLunarLabel} · ${occ.solarDate.vietnameseWeekdayName}, ${occ.solarDate.formattedDDMMYYYY}",
                    solarDate = occ.solarDate,
                    daysRemaining = occ.daysRemaining,
                    isMemorial = true,
                    isFullMoon = false
                )
            )
        }
        if (list.size < 3) {
            val todayJdn = VietnameseLunarCalendar.julianDayNumber(today.day, today.month, today.year)
            for (offset in 1..60) {
                val solar = VietnameseLunarCalendar.dateFromJulianDay(todayJdn + offset)
                val lunar = VietnameseLunarCalendar.solarToLunar(solar.day, solar.month, solar.year)
                val holiday = VietnameseHolidays.holidays(solar, lunar).firstOrNull {
                    it.kind == Holiday.Kind.LUNAR_MAJOR || it.kind == Holiday.Kind.LUNAR_CULTURAL
                }
                when {
                    holiday != null -> list.add(
                        UpcomingRowModel(
                            title = holiday.name,
                            subtitle = "${lunar.day}/${lunar.month} ÂL · ${solar.vietnameseWeekdayName}, ${solar.formattedDDMMYYYY}",
                            solarDate = solar,
                            daysRemaining = offset,
                            isMemorial = false,
                            isFullMoon = false
                        )
                    )
                    lunar.day == 1 -> list.add(
                        UpcomingRowModel(
                            title = "Mùng 1 ${lunar.monthDisplayName}",
                            subtitle = "${solar.vietnameseWeekdayName}, ${solar.formattedDDMMYYYY}",
                            solarDate = solar,
                            daysRemaining = offset,
                            isMemorial = false,
                            isFullMoon = false
                        )
                    )
                    lunar.day == 15 -> list.add(
                        UpcomingRowModel(
                            title = "Rằm ${lunar.monthDisplayName}",
                            subtitle = "${solar.vietnameseWeekdayName}, ${solar.formattedDDMMYYYY}",
                            solarDate = solar,
                            daysRemaining = offset,
                            isMemorial = false,
                            isFullMoon = true
                        )
                    )
                }
                if (list.size >= 3) break
            }
        }
        list.sortedBy { it.daysRemaining }
    }

    OutlinedCard(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(18.dp),
        border = BorderStroke(1.dp, palette.cardBorder),
        colors = CardDefaults.outlinedCardColors(containerColor = palette.cardBackground)
    ) {
        Column(
            modifier = Modifier.padding(14.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(
                    imageVector = Icons.Rounded.Schedule,
                    contentDescription = null,
                    modifier = Modifier.size(14.dp),
                    tint = palette.moonGold
                )
                Spacer(modifier = Modifier.width(6.dp))
                Text(
                    text = "SẮP TỚI",
                    color = palette.subtleText,
                    style = MaterialTheme.typography.labelSmall,
                    fontWeight = FontWeight.Bold
                )
            }

            items.forEach { row ->
                val accent = when {
                    row.isMemorial && row.daysRemaining <= 7 -> palette.oceanBlueText
                    row.isMemorial -> palette.memorialAccent
                    row.isFullMoon -> palette.moonGold
                    else -> palette.oceanBlueText
                }
                val badgeBg = when {
                    row.isMemorial && row.daysRemaining <= 7 -> palette.oceanBlueSoft
                    row.isMemorial -> palette.memorialSoft
                    row.isFullMoon -> palette.moonGoldSoft
                    else -> palette.oceanBlueSoft
                }
                val badgeLabel = when (row.daysRemaining) {
                    0 -> "Hôm nay"
                    1 -> "Ngày mai"
                    else -> "Còn ${row.daysRemaining} ngày"
                }

                Surface(
                    onClick = { onSelectDate(row.solarDate) },
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(10.dp),
                    color = Color.Transparent
                ) {
                    Row(
                        modifier = Modifier.padding(vertical = 2.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Surface(
                            modifier = Modifier.size(32.dp),
                            shape = RoundedCornerShape(8.dp),
                            color = badgeBg
                        ) {
                            Box(contentAlignment = Alignment.Center) {
                                Icon(
                                    imageVector = when {
                                        row.isMemorial -> Icons.Rounded.Star
                                        row.isFullMoon -> Icons.Rounded.NightsStay
                                        else -> Icons.Rounded.AutoAwesome
                                    },
                                    contentDescription = null,
                                    modifier = Modifier.size(16.dp),
                                    tint = accent
                                )
                            }
                        }
                        Spacer(modifier = Modifier.width(10.dp))
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = row.title,
                                color = palette.primaryText,
                                style = MaterialTheme.typography.bodyMedium,
                                fontWeight = FontWeight.SemiBold
                            )
                            Text(
                                text = row.subtitle,
                                color = palette.subtleText,
                                style = MaterialTheme.typography.bodySmall
                            )
                        }
                        Spacer(modifier = Modifier.width(8.dp))
                        Surface(
                            shape = RoundedCornerShape(6.dp),
                            color = badgeBg
                        ) {
                            Text(
                                text = badgeLabel,
                                modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp),
                                color = accent,
                                style = MaterialTheme.typography.labelSmall,
                                fontWeight = FontWeight.Bold
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun LegendDot(color: Color, label: String) {
    val palette = LocalH2CalendarPalette.current
    Row(verticalAlignment = Alignment.CenterVertically) {
        Box(
            modifier = Modifier
                .size(6.dp)
                .background(color, CircleShape)
        )
        Spacer(modifier = Modifier.width(4.dp))
        Text(
            text = label,
            color = palette.subtleText,
            style = MaterialTheme.typography.labelSmall
        )
    }
}
