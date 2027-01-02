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
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedCard
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.produceState
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.drawWithCache
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.text.TextLayoutResult
import androidx.compose.ui.text.TextMeasurer
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.drawText
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.rememberTextMeasurer
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import net.h00nghaii.h2calendar.lunar.CalendarGridBuilder
import net.h00nghaii.h2calendar.lunar.CalendarMonthModel
import net.h00nghaii.h2calendar.lunar.Holiday
import net.h00nghaii.h2calendar.ui.AppState
import net.h00nghaii.h2calendar.ui.theme.AppDimensions
import net.h00nghaii.h2calendar.ui.theme.LocalH2CalendarPalette

private val WEEKDAY_LABELS = listOf("T2", "T3", "T4", "T5", "T6", "T7", "CN")

private data class MiniCellDrawData(
    val row: Int,
    val col: Int,
    val isToday: Boolean,
    val solarLayout: TextLayoutResult,
    val lunarLayout: TextLayoutResult
)

@Composable
fun YearScreen(appState: AppState) {
    val palette = LocalH2CalendarPalette.current
    val configuration = LocalConfiguration.current
    val columnCount = when {
        configuration.screenWidthDp >= 900 -> 4
        configuration.screenWidthDp >= 600 -> 3
        else -> 2
    }
    val cacheKey = "${appState.displayedYear}-${appState.today.formattedDDMMYYYY}"
    val months by produceState<List<CalendarMonthModel>>(
        initialValue = appState.yearCache[cacheKey] ?: emptyList(),
        key1 = cacheKey
    ) {
        val cached = appState.yearCache[cacheKey]
        if (cached != null) {
            value = cached
        } else {
            val built = withContext(Dispatchers.Default) {
                CalendarGridBuilder.buildYear(appState.displayedYear, appState.today)
            }
            appState.yearCache[cacheKey] = built
            value = built
        }
    }
    val yearCanChi = remember(appState.displayedYear) {
        CalendarGridBuilder.yearCanChiSummary(appState.displayedYear)
    }
    val gridState = rememberLazyGridState()
    val coroutineScope = rememberCoroutineScope()
    val textMeasurer = rememberTextMeasurer(cacheSize = 256)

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
                    text = yearCanChi,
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
                    textMeasurer = textMeasurer,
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
    textMeasurer: TextMeasurer,
    onClick: () -> Unit
) {
    val palette = LocalH2CalendarPalette.current
    val baseLabelSmall = MaterialTheme.typography.labelSmall
    val rowCount = remember(model) { (model.days.size + 6) / 7 }
    val gridHeight = remember(rowCount) { (rowCount * 25 + (rowCount - 1).coerceAtLeast(0)).dp }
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
                    style = baseLabelSmall,
                    fontSize = AppDimensions.fontYearGridSolarDay
                )
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.Start
            ) {
                WEEKDAY_LABELS.forEachIndexed { index, label ->
                    Text(
                        text = label,
                        modifier = Modifier.weight(1f),
                        color = if (index == 6) palette.oceanBlueText else palette.subtleText,
                        style = baseLabelSmall,
                        fontSize = 8.sp,
                        fontWeight = FontWeight.Bold,
                        textAlign = TextAlign.Center
                    )
                }
            }

            Spacer(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(gridHeight)
                    .drawWithCache {
                        val cellWidth = size.width / 7f
                        val rowHeight = 25.dp.toPx()
                        val rowGap = 1.dp.toPx()
                        val cornerRadiusPx = 4.dp.toPx()
                        val todayColor = palette.oceanBlue

                        val solarBaseStyle = baseLabelSmall.copy(
                            fontSize = AppDimensions.fontYearGridSolarDay,
                            lineHeight = 10.sp
                        )
                        val lunarBaseStyle = baseLabelSmall.copy(
                            fontSize = AppDimensions.fontYearGridLunarDay,
                            lineHeight = 8.sp
                        )

                        val cells = ArrayList<MiniCellDrawData>(31)
                        for (index in model.days.indices) {
                            val dayItem = model.days[index]
                            if (!dayItem.isInDisplayedMonth) continue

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

                            val solarLayout = textMeasurer.measure(
                                text = dayItem.solar.day.toString(),
                                style = solarBaseStyle.copy(
                                    color = solarColor,
                                    fontWeight = if (dayItem.isToday) FontWeight.Bold else FontWeight.SemiBold
                                ),
                                maxLines = 1,
                                softWrap = false
                            )
                            val lunarLayout = textMeasurer.measure(
                                text = dayItem.lunarCellLabel,
                                style = lunarBaseStyle.copy(
                                    color = lunarColor,
                                    fontWeight = if (dayItem.isToday || dayItem.isFirstLunarDay || dayItem.isFullMoon) {
                                        FontWeight.Bold
                                    } else {
                                        FontWeight.Normal
                                    }
                                ),
                                maxLines = 1,
                                softWrap = false
                            )

                            cells.add(
                                MiniCellDrawData(
                                    row = index / 7,
                                    col = index % 7,
                                    isToday = dayItem.isToday,
                                    solarLayout = solarLayout,
                                    lunarLayout = lunarLayout
                                )
                            )
                        }

                        onDrawBehind {
                            for (i in 0 until cells.size) {
                                val cell = cells[i]
                                val cellLeft = cell.col * cellWidth
                                val cellTop = cell.row * (rowHeight + rowGap)

                                if (cell.isToday) {
                                    drawRoundRect(
                                        color = todayColor,
                                        topLeft = Offset(cellLeft, cellTop),
                                        size = Size(cellWidth, rowHeight),
                                        cornerRadius = CornerRadius(cornerRadiusPx, cornerRadiusPx)
                                    )
                                }

                                val totalTextHeight = cell.solarLayout.size.height + cell.lunarLayout.size.height
                                val startY = cellTop + (rowHeight - totalTextHeight) / 2f

                                drawText(
                                    textLayoutResult = cell.solarLayout,
                                    topLeft = Offset(
                                        x = cellLeft + (cellWidth - cell.solarLayout.size.width) / 2f,
                                        y = startY
                                    )
                                )
                                drawText(
                                    textLayoutResult = cell.lunarLayout,
                                    topLeft = Offset(
                                        x = cellLeft + (cellWidth - cell.lunarLayout.size.width) / 2f,
                                        y = startY + cell.solarLayout.size.height
                                    )
                                )
                            }
                        }
                    }
            )
        }
    }
}
