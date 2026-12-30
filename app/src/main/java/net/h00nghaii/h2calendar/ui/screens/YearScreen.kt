package net.h00nghaii.h2calendar.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.lazy.grid.rememberLazyGridState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedCard
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import kotlinx.coroutines.launch
import net.h00nghaii.h2calendar.lunar.CalendarGridBuilder
import net.h00nghaii.h2calendar.lunar.CalendarMonthModel
import net.h00nghaii.h2calendar.lunar.Holiday
import net.h00nghaii.h2calendar.ui.AppState
import net.h00nghaii.h2calendar.ui.theme.AppDimensions
import net.h00nghaii.h2calendar.ui.theme.LocalH2CalendarPalette

@Composable
fun YearScreen(appState: AppState) {
    val palette = LocalH2CalendarPalette.current
    val configuration = LocalConfiguration.current
    val columnCount = when {
        configuration.screenWidthDp >= 900 -> 4
        configuration.screenWidthDp >= 600 -> 3
        else -> 2
    }
    val months = appState.yearCache.getOrPut(appState.displayedYear.toString()) {
        CalendarGridBuilder.buildYear(appState.displayedYear, appState.today)
    }
    val gridState = rememberLazyGridState()
    val coroutineScope = rememberCoroutineScope()

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(palette.background)
            .padding(top = AppDimensions.spaceMd),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 14.dp, vertical = AppDimensions.spaceXs),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = "Năm ${appState.displayedYear}",
                    color = palette.primaryText,
                    style = MaterialTheme.typography.titleLarge,
                    fontWeight = FontWeight.Bold
                )
                Text(
                    text = CalendarGridBuilder.yearCanChiSummary(appState.displayedYear),
                    color = palette.subtleText,
                    style = MaterialTheme.typography.bodySmall,
                    fontWeight = FontWeight.Medium
                )
            }

            YearStepper(
                year = appState.displayedYear,
                onYearChange = { appState.setDisplayedYearClamped(it) }
            )

            Spacer(modifier = Modifier.width(6.dp))

            OutlinedButton(
                onClick = {
                    appState.goToToday()
                    coroutineScope.launch {
                        gridState.animateScrollToItem((appState.today.month - 1).coerceIn(0, 11))
                    }
                },
                modifier = Modifier.height(AppDimensions.buttonHeightSmall),
                shape = AppDimensions.shapeSmall,
                contentPadding = AppDimensions.buttonPaddingSmall,
                border = BorderStroke(1.dp, palette.oceanBlueBorder),
                colors = ButtonDefaults.outlinedButtonColors(
                    containerColor = palette.oceanBlueSoft,
                    contentColor = palette.oceanBlueText
                )
            ) {
                Text(
                    text = "Nay",
                    style = MaterialTheme.typography.labelMedium,
                    fontWeight = FontWeight.Bold
                )
            }
        }

        LazyVerticalGrid(
            columns = GridCells.Fixed(columnCount),
            modifier = Modifier.fillMaxSize(),
            state = gridState,
            contentPadding = PaddingValues(AppDimensions.spaceMd),
            horizontalArrangement = Arrangement.spacedBy(AppDimensions.spaceSm),
            verticalArrangement = Arrangement.spacedBy(AppDimensions.spaceSm)
        ) {
            items(months, key = { it.id }) { monthModel ->
                val isCurrentMonth =
                    monthModel.year == appState.today.year && monthModel.month == appState.today.month
                MiniMonthCard(
                    model = monthModel,
                    isCurrentMonth = isCurrentMonth,
                    onClick = { appState.jumpToMonth(monthModel.year, monthModel.month) }
                )
            }
        }
    }
}

@Composable
fun MiniMonthCard(
    model: CalendarMonthModel,
    isCurrentMonth: Boolean,
    onClick: () -> Unit
) {
    val palette = LocalH2CalendarPalette.current
    val weekdayLabels = listOf("T2", "T3", "T4", "T5", "T6", "T7", "CN")
    val weeks = remember(model) { model.days.chunked(7) }
    val lunarRangeLabel = remember(model) {
        val first = model.days.firstOrNull { it.isInDisplayedMonth }?.lunar
        val last = model.days.lastOrNull { it.isInDisplayedMonth }?.lunar
        if (first == null || last == null) {
            ""
        } else {
            val base = "ÂL ${first.month}${if (first.isLeap) "N" else ""}"
            if (first.month != last.month || first.isLeap != last.isLeap) {
                "$base–${last.month}${if (last.isLeap) "N" else ""}"
            } else {
                base
            }
        }
    }

    OutlinedCard(
        onClick = onClick,
        modifier = Modifier
            .fillMaxWidth()
            .height(210.dp),
        shape = AppDimensions.shapeLarge,
        border = BorderStroke(
            width = if (isCurrentMonth) 1.5.dp else 1.dp,
            color = if (isCurrentMonth) palette.oceanBlue.copy(alpha = 0.6f) else palette.cardBorder
        ),
        colors = CardDefaults.outlinedCardColors(containerColor = palette.cardBackground)
    ) {
        Column(
            modifier = Modifier.padding(AppDimensions.spaceSm),
            verticalArrangement = Arrangement.spacedBy(AppDimensions.spaceXs),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "Tháng ${model.month}",
                    color = if (isCurrentMonth) palette.oceanBlueText else palette.primaryText,
                    style = MaterialTheme.typography.titleSmall,
                    fontWeight = FontWeight.Bold
                )
                Spacer(modifier = Modifier.weight(1f))
                Text(
                    text = lunarRangeLabel,
                    color = palette.subtleText,
                    style = MaterialTheme.typography.labelSmall,
                    fontSize = AppDimensions.fontYearGridSolarDay
                )
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.Start
            ) {
                weekdayLabels.forEachIndexed { index, label ->
                    Text(
                        text = label,
                        modifier = Modifier.weight(1f),
                        color = if (index == 6) palette.oceanBlueText else palette.subtleText,
                        style = MaterialTheme.typography.labelSmall,
                        fontSize = 8.sp,
                        fontWeight = FontWeight.Bold,
                        textAlign = TextAlign.Center
                    )
                }
            }

            Column(
                modifier = Modifier.fillMaxWidth(),
                verticalArrangement = Arrangement.spacedBy(1.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                weeks.forEach { week ->
                    Row(modifier = Modifier.fillMaxWidth()) {
                        week.forEach { dayItem ->
                            if (dayItem.isInDisplayedMonth) {
                                val isMajorHoliday = dayItem.holidays.any {
                                    it.kind == Holiday.Kind.LUNAR_MAJOR || it.kind == Holiday.Kind.SOLAR_PUBLIC
                                }
                                val solarColor = when {
                                    dayItem.isToday -> Color.White
                                    dayItem.isSunday || isMajorHoliday -> palette.oceanBlueText
                                    else -> palette.primaryText
                                }
                                val lunarColor = when {
                                    dayItem.isToday -> Color.White.copy(alpha = 0.95f)
                                    dayItem.isFirstLunarDay || isMajorHoliday -> palette.oceanBlueText
                                    dayItem.isFullMoon -> palette.moonGold
                                    else -> palette.subtleText
                                }

                                Surface(
                                    modifier = Modifier
                                        .weight(1f)
                                        .height(25.dp),
                                    shape = RoundedCornerShape(4.dp),
                                    color = if (dayItem.isToday) palette.oceanBlue else Color.Transparent
                                ) {
                                    Column(
                                        verticalArrangement = Arrangement.Center,
                                        horizontalAlignment = Alignment.CenterHorizontally
                                    ) {
                                        Text(
                                            text = dayItem.solar.day.toString(),
                                            color = solarColor,
                                            style = MaterialTheme.typography.labelSmall,
                                            fontSize = AppDimensions.fontYearGridSolarDay,
                                            fontWeight = if (dayItem.isToday) FontWeight.Bold else FontWeight.SemiBold,
                                            lineHeight = 10.sp
                                        )
                                        Text(
                                            text = dayItem.lunarCellLabel,
                                            color = lunarColor,
                                            style = MaterialTheme.typography.labelSmall,
                                            fontSize = AppDimensions.fontYearGridLunarDay,
                                            fontWeight = if (dayItem.isToday || dayItem.isFirstLunarDay || dayItem.isFullMoon) {
                                                FontWeight.Bold
                                            } else {
                                                FontWeight.Normal
                                            },
                                            lineHeight = 8.sp,
                                            maxLines = 1
                                        )
                                    }
                                }
                            } else {
                                Spacer(
                                    modifier = Modifier
                                        .weight(1f)
                                        .height(25.dp)
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}
