package net.h00nghaii.h2calendar.ui.screens

import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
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
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.ContentCopy
import androidx.compose.material.icons.rounded.ContentPaste
import androidx.compose.material.icons.rounded.DeleteOutline
import androidx.compose.material.icons.rounded.Download
import androidx.compose.material.icons.rounded.Edit
import androidx.compose.material.icons.rounded.ImportExport
import androidx.compose.material.icons.rounded.Notifications
import androidx.compose.material.icons.rounded.NotificationsActive
import androidx.compose.material.icons.rounded.Star
import androidx.compose.material.icons.rounded.Upload
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.IconButtonDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedCard
import androidx.compose.material3.OutlinedIconButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalClipboardManager
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import net.h00nghaii.h2calendar.lunar.CanChiCalculator
import net.h00nghaii.h2calendar.lunar.EventCalendarType
import net.h00nghaii.h2calendar.lunar.EventCategory
import net.h00nghaii.h2calendar.lunar.EventRecurrence
import net.h00nghaii.h2calendar.lunar.MemorialCalculator
import net.h00nghaii.h2calendar.lunar.MemorialDay
import net.h00nghaii.h2calendar.lunar.MemorialMergeResult
import net.h00nghaii.h2calendar.lunar.MemorialOccurrence
import net.h00nghaii.h2calendar.lunar.MemorialTransferCodec
import net.h00nghaii.h2calendar.ui.AppState
import net.h00nghaii.h2calendar.ui.components.NotificationSettingsDialog
import net.h00nghaii.h2calendar.ui.theme.AppDimensions
import net.h00nghaii.h2calendar.ui.theme.LocalH2CalendarPalette
import java.io.BufferedReader
import java.io.InputStreamReader
import java.util.UUID

@Composable
fun MemorialsScreen(
    appState: AppState,
    onRequestNotificationPermission: () -> Unit
) {
    val palette = LocalH2CalendarPalette.current

    var showYearlyMode by remember { mutableStateOf(false) }
    var selectedCategory by remember { mutableStateOf<EventCategory?>(null) }
    var filterYear by remember { mutableIntStateOf(appState.todayLunar.year) }
    var editingMemorial by remember { mutableStateOf<MemorialDay?>(null) }
    var showAddEditDialog by remember { mutableStateOf(false) }
    var showNotificationsDialog by remember { mutableStateOf(false) }
    var showExportImportDialog by remember { mutableStateOf(false) }

    val baseList = if (showYearlyMode) {
        MemorialCalculator.occurrences(appState.memorials, filterYear, appState.today)
    } else {
        MemorialCalculator.sortedUpcoming(appState.memorials, appState.today)
    }

    val filteredList = if (selectedCategory != null) {
        baseList.filter { it.memorial.category == selectedCategory }
    } else {
        baseList
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(palette.background)
            .padding(horizontal = 14.dp, vertical = 12.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        // Header
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = "Sự Kiện",
                    color = palette.primaryText,
                    style = MaterialTheme.typography.titleLarge,
                    fontWeight = FontWeight.Bold
                )
                Text(
                    text = "Lịch Âm & Dương · 1 lần, tuần, tháng, năm",
                    color = palette.subtleText,
                    style = MaterialTheme.typography.bodySmall,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }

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

            Spacer(modifier = Modifier.width(6.dp))

            Button(
                onClick = {
                    editingMemorial = null
                    showAddEditDialog = true
                },
                modifier = Modifier.height(AppDimensions.buttonHeightSmall),
                shape = AppDimensions.shapeSmall,
                contentPadding = AppDimensions.buttonPaddingSmall,
                colors = ButtonDefaults.buttonColors(containerColor = palette.oceanBlue)
            ) {
                Icon(
                    imageVector = Icons.Rounded.Add,
                    contentDescription = null,
                    modifier = Modifier.size(AppDimensions.iconSizeSmall),
                    tint = Color.White
                )
                Spacer(modifier = Modifier.width(4.dp))
                Text(
                    text = "Thêm",
                    color = Color.White,
                    style = MaterialTheme.typography.labelLarge,
                    fontWeight = FontWeight.Bold
                )
            }
        }

        // Mode toggle + year stepper or export/import button
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            SegmentedToggle(
                leftLabel = "Sắp tới",
                rightLabel = "Giỗ theo năm",
                selectedRight = showYearlyMode,
                onSelectRight = { showYearlyMode = it },
                modifier = Modifier.weight(1f)
            )

            if (showYearlyMode) {
                YearStepper(
                    year = filterYear,
                    onYearChange = { filterYear = it }
                )
            } else {
                OutlinedButton(
                    onClick = { showExportImportDialog = true },
                    modifier = Modifier.height(AppDimensions.buttonHeightSmall),
                    shape = AppDimensions.shapeSmall,
                    contentPadding = AppDimensions.buttonPaddingSmall,
                    border = BorderStroke(1.dp, palette.cardBorder),
                    colors = ButtonDefaults.outlinedButtonColors(
                        containerColor = palette.chipBackground,
                        contentColor = palette.primaryText
                    )
                ) {
                    Icon(
                        imageVector = Icons.Rounded.ImportExport,
                        contentDescription = null,
                        modifier = Modifier.size(AppDimensions.iconSizeSmall)
                    )
                    Spacer(modifier = Modifier.width(4.dp))
                    Text(
                        text = "Xuất / Nhập",
                        style = MaterialTheme.typography.labelMedium,
                        fontWeight = FontWeight.SemiBold
                    )
                }
            }
        }

        // Category filter chips
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .horizontalScroll(rememberScrollState()),
            horizontalArrangement = Arrangement.spacedBy(7.dp)
        ) {
            M3CategoryFilterChip(
                label = "Tất cả",
                selected = selectedCategory == null,
                onClick = { selectedCategory = null }
            )
            EventCategory.entries.forEach { category ->
                M3CategoryFilterChip(
                    label = "${category.emoji} ${category.displayName}",
                    selected = selectedCategory == category,
                    onClick = { selectedCategory = category }
                )
            }
        }

        if (showYearlyMode) {
            val (_, emoji) = CanChiCalculator.zodiac(filterYear)
            Text(
                text = "Năm $filterYear · ${CanChiCalculator.yearCanChi(filterYear)} $emoji",
                color = palette.subtleText,
                style = MaterialTheme.typography.bodyMedium,
                fontWeight = FontWeight.SemiBold
            )
        }

        // Content area
        if (appState.memorials.isEmpty()) {
            Box(
                modifier = Modifier.fillMaxSize(),
                contentAlignment = Alignment.Center
            ) {
                Column(
                    modifier = Modifier.padding(24.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Surface(
                        modifier = Modifier.size(58.dp),
                        shape = RoundedCornerShape(16.dp),
                        color = palette.memorialSoft
                    ) {
                        Box(contentAlignment = Alignment.Center) {
                            Icon(
                                imageVector = Icons.Rounded.Star,
                                contentDescription = null,
                                modifier = Modifier.size(28.dp),
                                tint = palette.memorialAccent
                            )
                        }
                    }
                    Text(
                        text = "Chưa có sự kiện hay ngày giỗ nào",
                        color = palette.primaryText,
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold
                    )
                    Text(
                        text = "Lưu Ngày giỗ (Âm lịch), Sinh nhật, Kỷ niệm hoặc lịch nhắc lặp theo thứ, hằng tháng, hằng năm để đếm ngược và hiện trực tiếp trên Widget.",
                        color = palette.subtleText,
                        style = MaterialTheme.typography.bodyMedium,
                        textAlign = TextAlign.Center
                    )
                    Button(
                        onClick = {
                            editingMemorial = null
                            showAddEditDialog = true
                        },
                        modifier = Modifier.height(AppDimensions.buttonHeightMedium),
                        shape = AppDimensions.shapeMedium,
                        contentPadding = AppDimensions.buttonPaddingMedium,
                        colors = ButtonDefaults.buttonColors(containerColor = palette.oceanBlue)
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.Add,
                            contentDescription = null,
                            modifier = Modifier.size(AppDimensions.iconSizeSmall),
                            tint = Color.White
                        )
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(
                            text = "Thêm sự kiện đầu tiên",
                            color = Color.White,
                            style = MaterialTheme.typography.labelLarge,
                            fontWeight = FontWeight.SemiBold
                        )
                    }
                }
            }
        } else if (filteredList.isEmpty()) {
            Box(
                modifier = Modifier.fillMaxSize(),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = "Chưa có mục nào trong phân loại này",
                    color = palette.subtleText,
                    style = MaterialTheme.typography.bodyMedium
                )
            }
        } else {
            val configuration = LocalConfiguration.current
            val isTablet = configuration.screenWidthDp >= 600

            if (isTablet) {
                LazyVerticalGrid(
                    columns = GridCells.Fixed(2),
                    modifier = Modifier.fillMaxSize(),
                    contentPadding = PaddingValues(bottom = 16.dp),
                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    items(filteredList, key = { it.id }) { occ ->
                        MemorialOccurrenceCard(
                            occurrence = occ,
                            onClick = {
                                appState.jumpToMonth(occ.solarDate.year, occ.solarDate.month, occ.solarDate)
                            },
                            onEdit = {
                                editingMemorial = occ.memorial
                                showAddEditDialog = true
                            },
                            onDelete = {
                                appState.memorials = appState.memorials.filterNot { it.id == occ.memorial.id }
                                appState.saveMemorials()
                            }
                        )
                    }
                }
            } else {
                LazyColumn(
                    modifier = Modifier.fillMaxSize(),
                    contentPadding = PaddingValues(bottom = 16.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    items(filteredList, key = { it.id }) { occ ->
                        MemorialOccurrenceCard(
                            occurrence = occ,
                            onClick = {
                                appState.jumpToMonth(occ.solarDate.year, occ.solarDate.month, occ.solarDate)
                            },
                            onEdit = {
                                editingMemorial = occ.memorial
                                showAddEditDialog = true
                            },
                            onDelete = {
                                appState.memorials = appState.memorials.filterNot { it.id == occ.memorial.id }
                                appState.saveMemorials()
                            }
                        )
                    }
                }
            }
        }
    }

    if (showAddEditDialog) {
        AddEditEventDialog(
            appState = appState,
            existing = editingMemorial,
            defaultCategory = selectedCategory ?: EventCategory.MEMORIAL,
            onDismiss = {
                showAddEditDialog = false
                editingMemorial = null
            }
        )
    }

    if (showNotificationsDialog) {
        NotificationSettingsDialog(
            appState = appState,
            onRequestPermission = onRequestNotificationPermission,
            onDismiss = { showNotificationsDialog = false }
        )
    }

    if (showExportImportDialog) {
        ExportImportDialog(
            appState = appState,
            onDismiss = { showExportImportDialog = false }
        )
    }
}

@Composable
private fun M3CategoryFilterChip(
    label: String,
    selected: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val palette = LocalH2CalendarPalette.current
    FilterChip(
        selected = selected,
        onClick = onClick,
        label = {
            Text(
                text = label,
                style = MaterialTheme.typography.labelMedium,
                fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium,
                maxLines = 1,
                softWrap = false
            )
        },
        modifier = modifier.height(AppDimensions.chipHeight),
        shape = AppDimensions.chipShape,
        border = FilterChipDefaults.filterChipBorder(
            enabled = true,
            selected = selected,
            borderColor = palette.cardBorder,
            selectedBorderColor = Color.Transparent
        ),
        colors = FilterChipDefaults.filterChipColors(
            containerColor = palette.chipBackground,
            labelColor = palette.primaryText,
            selectedContainerColor = palette.oceanBlue,
            selectedLabelColor = Color.White
        )
    )
}

@Composable
private fun MemorialOccurrenceCard(
    occurrence: MemorialOccurrence,
    onClick: () -> Unit,
    onEdit: () -> Unit,
    onDelete: () -> Unit
) {
    val palette = LocalH2CalendarPalette.current
    val memorial = occurrence.memorial
    val days = occurrence.daysRemaining
    val urgent = days in 0..7

    val badgeText = when {
        days == 0 -> "Hôm nay"
        days == 1 -> "Ngày mai"
        days > 1 -> "Còn $days ngày"
        else -> "Qua ${-days} ngày"
    }

    OutlinedCard(
        onClick = onClick,
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(14.dp),
        border = BorderStroke(1.dp, palette.cardBorder),
        colors = CardDefaults.outlinedCardColors(
            containerColor = palette.cardBackground
        )
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(12.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Surface(
                modifier = Modifier.width(62.dp),
                shape = RoundedCornerShape(10.dp),
                color = if (urgent) palette.oceanBlueSoft else palette.memorialSoft,
                border = BorderStroke(1.dp, if (urgent) palette.oceanBlueBorder else palette.memorialBorder)
            ) {
                Column(
                    modifier = Modifier.padding(vertical = 8.dp, horizontal = 4.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Text(
                        text = memorial.badgeTopText,
                        color = if (urgent) palette.oceanBlueText else palette.memorialAccent,
                        style = MaterialTheme.typography.labelLarge,
                        fontWeight = FontWeight.ExtraBold,
                        maxLines = 1
                    )
                    Text(
                        text = memorial.badgeBottomText,
                        color = palette.subtleText,
                        style = MaterialTheme.typography.labelSmall,
                        fontWeight = FontWeight.SemiBold,
                        maxLines = 1
                    )
                }
            }

            Spacer(modifier = Modifier.width(11.dp))

            Column(
                modifier = Modifier.weight(1f),
                verticalArrangement = Arrangement.spacedBy(3.dp)
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text(
                        text = "${memorial.emoji} ${memorial.title}",
                        modifier = Modifier.weight(1f, fill = false),
                        color = palette.primaryText,
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                    Spacer(modifier = Modifier.width(6.dp))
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

                Text(
                    text = "${occurrence.solarDate.vietnameseWeekdayName}, ${occurrence.solarDate.formattedDDMMYYYY} · ${memorial.shortLunarLabel}",
                    color = palette.subtleText,
                    style = MaterialTheme.typography.bodySmall,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )

                if (memorial.note.isNotBlank()) {
                    Text(
                        text = memorial.note,
                        color = palette.mutedText,
                        style = MaterialTheme.typography.bodySmall,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
            }

            IconButton(onClick = onEdit, modifier = Modifier.size(AppDimensions.iconButtonSizeSmall)) {
                Icon(
                    imageVector = Icons.Rounded.Edit,
                    contentDescription = "Sửa",
                    modifier = Modifier.size(AppDimensions.iconSizeMedium),
                    tint = palette.subtleText
                )
            }
            IconButton(onClick = onDelete, modifier = Modifier.size(AppDimensions.iconButtonSizeSmall)) {
                Icon(
                    imageVector = Icons.Rounded.DeleteOutline,
                    contentDescription = "Xoá",
                    modifier = Modifier.size(AppDimensions.iconSizeMedium),
                    tint = palette.oceanBlueText
                )
            }
        }
    }
}

@Composable
private fun AddEditEventDialog(
    appState: AppState,
    existing: MemorialDay?,
    defaultCategory: EventCategory,
    onDismiss: () -> Unit
) {
    val palette = LocalH2CalendarPalette.current

    var title by remember { mutableStateOf(existing?.title ?: "") }
    var category by remember { mutableStateOf(existing?.category ?: defaultCategory) }
    var calendarType by remember {
        mutableStateOf(
            existing?.effectiveCalendarType ?: when (defaultCategory) {
                EventCategory.MEMORIAL -> EventCalendarType.LUNAR
                EventCategory.BIRTHDAY, EventCategory.EVENT -> EventCalendarType.SOLAR
            }
        )
    }
    var recurrence by remember {
        mutableStateOf(
            existing?.recurrence ?: when (defaultCategory) {
                EventCategory.MEMORIAL, EventCategory.BIRTHDAY -> EventRecurrence.YEARLY
                EventCategory.EVENT -> EventRecurrence.ONCE
            }
        )
    }
    var day by remember {
        mutableIntStateOf(
            existing?.safeLunarDay ?: if (calendarType == EventCalendarType.LUNAR) {
                appState.selectedDay.lunar.day
            } else {
                appState.selectedDay.solar.day
            }
        )
    }
    var month by remember {
        mutableIntStateOf(
            existing?.safeLunarMonth ?: if (calendarType == EventCalendarType.LUNAR) {
                appState.selectedDay.lunar.month
            } else {
                appState.selectedDay.solar.month
            }
        )
    }
    var year by remember {
        mutableIntStateOf(existing?.safeYear ?: appState.selectedDay.solar.year)
    }
    var weekdays by remember {
        mutableStateOf(
            existing?.safeWeekdays?.takeIf { it.isNotEmpty() }?.toSet()
                ?: setOf(appState.selectedDay.solar.weekdayMondayFirst)
        )
    }
    var note by remember { mutableStateOf(existing?.note ?: "") }

    val maxDay = when {
        calendarType == EventCalendarType.LUNAR -> 30
        recurrence == EventRecurrence.MONTHLY -> 31
        else -> net.h00nghaii.h2calendar.lunar.CalendarGridBuilder.daysInSolarMonth(
            if (recurrence == EventRecurrence.ONCE) year else 2024,
            month
        )
    }
    if (day > maxDay) day = maxDay

    val recurrenceOptions = EventRecurrence.availableOptions(calendarType)
    val previewModel = MemorialDay(
        title = title.ifBlank { "Sự kiện" },
        lunarDay = day.coerceIn(1, maxDay),
        lunarMonth = month,
        note = note,
        calendarType = if (recurrence == EventRecurrence.WEEKLY) EventCalendarType.SOLAR else calendarType,
        category = category,
        recurrence = recurrence,
        year = if (recurrence == EventRecurrence.ONCE) year else null,
        weekdays = if (recurrence == EventRecurrence.WEEKLY) weekdays.sorted() else emptyList()
    )
    val previewOccurrence = MemorialCalculator.nextOccurrence(previewModel, appState.today)

    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = palette.cardBackground,
        title = {
            Text(
                text = if (existing == null) "Thêm Sự Kiện" else "Sửa Sự Kiện",
                color = palette.primaryText,
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold
            )
        },
        text = {
            Column(
                modifier = Modifier.verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                OutlinedTextField(
                    value = title,
                    onValueChange = { title = it },
                    label = { Text("Tên sự kiện / ngày giỗ") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(10.dp),
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedTextColor = palette.primaryText,
                        unfocusedTextColor = palette.primaryText,
                        focusedBorderColor = palette.oceanBlueBorder,
                        unfocusedBorderColor = palette.cardBorder,
                        focusedLabelColor = palette.oceanBlueText,
                        unfocusedLabelColor = palette.subtleText
                    )
                )

                Text("Phân loại", color = palette.subtleText, style = MaterialTheme.typography.labelMedium, fontWeight = FontWeight.SemiBold)
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    EventCategory.entries.forEach { cat ->
                        M3CategoryFilterChip(
                            label = "${cat.emoji} ${cat.displayName}",
                            selected = category == cat,
                            onClick = { category = cat }
                        )
                    }
                }

                if (recurrence != EventRecurrence.WEEKLY) {
                    Text("Loại lịch", color = palette.subtleText, style = MaterialTheme.typography.labelMedium, fontWeight = FontWeight.SemiBold)
                    SegmentedToggle(
                        leftLabel = "Âm lịch",
                        rightLabel = "Dương lịch",
                        selectedRight = calendarType == EventCalendarType.SOLAR,
                        onSelectRight = { isSolar ->
                            calendarType = if (isSolar) EventCalendarType.SOLAR else EventCalendarType.LUNAR
                            if (!isSolar && recurrence == EventRecurrence.WEEKLY) {
                                recurrence = EventRecurrence.YEARLY
                            }
                        },
                        modifier = Modifier.fillMaxWidth(),
                        activeColor = palette.oceanBlue
                    )
                }

                Text("Lặp lại", color = palette.subtleText, style = MaterialTheme.typography.labelMedium, fontWeight = FontWeight.SemiBold)
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    recurrenceOptions.forEach { opt ->
                        M3CategoryFilterChip(
                            label = opt.displayName,
                            selected = recurrence == opt,
                            onClick = { recurrence = opt }
                        )
                    }
                }

                if (recurrence == EventRecurrence.WEEKLY) {
                    Text("Chọn thứ", color = palette.subtleText, style = MaterialTheme.typography.labelMedium, fontWeight = FontWeight.SemiBold)
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .horizontalScroll(rememberScrollState()),
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        (1..7).forEach { wd ->
                            val selected = wd in weekdays
                            FilterChip(
                                selected = selected,
                                onClick = {
                                    weekdays = if (selected && weekdays.size > 1) {
                                        weekdays - wd
                                    } else {
                                        weekdays + wd
                                    }
                                },
                                label = {
                                    Text(
                                        text = MemorialDay.shortWeekdayName(wd),
                                        style = MaterialTheme.typography.labelSmall,
                                        fontWeight = FontWeight.Bold,
                                        textAlign = TextAlign.Center
                                    )
                                },
                                modifier = Modifier.height(36.dp),
                                shape = RoundedCornerShape(8.dp),
                                border = FilterChipDefaults.filterChipBorder(
                                    enabled = true,
                                    selected = selected,
                                    borderColor = palette.cardBorder,
                                    selectedBorderColor = Color.Transparent
                                ),
                                colors = FilterChipDefaults.filterChipColors(
                                    containerColor = palette.chipBackground,
                                    labelColor = palette.primaryText,
                                    selectedContainerColor = palette.oceanBlue,
                                    selectedLabelColor = Color.White
                                )
                            )
                        }
                    }
                } else {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        NumberStepper(
                            label = if (calendarType == EventCalendarType.LUNAR) "Ngày ÂL" else "Ngày",
                            value = day,
                            range = 1..maxDay,
                            onChange = { day = it },
                            modifier = Modifier.weight(1f)
                        )
                        if (recurrence != EventRecurrence.MONTHLY) {
                            NumberStepper(
                                label = if (calendarType == EventCalendarType.LUNAR) "Tháng ÂL" else "Tháng",
                                value = month,
                                range = 1..12,
                                onChange = { month = it },
                                modifier = Modifier.weight(1f)
                            )
                        }
                    }
                    if (recurrence == EventRecurrence.ONCE) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text("Năm", color = palette.subtleText, style = MaterialTheme.typography.bodyMedium)
                            Spacer(modifier = Modifier.weight(1f))
                            YearStepper(year = year, onYearChange = { year = it })
                        }
                    }
                }

                OutlinedTextField(
                    value = note,
                    onValueChange = { note = it },
                    label = { Text("Ghi chú (tuỳ chọn)") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(10.dp),
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedTextColor = palette.primaryText,
                        unfocusedTextColor = palette.primaryText,
                        focusedBorderColor = palette.oceanBlueBorder,
                        unfocusedBorderColor = palette.cardBorder,
                        focusedLabelColor = palette.oceanBlueText,
                        unfocusedLabelColor = palette.subtleText
                    )
                )

                Surface(
                    shape = RoundedCornerShape(8.dp),
                    color = palette.oceanBlueSoft,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text(
                        text = "Lần tới: ${previewOccurrence.solarDate.vietnameseWeekdayName}, ${previewOccurrence.solarDate.formattedDDMMYYYY}",
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
                        color = palette.oceanBlueText,
                        style = MaterialTheme.typography.labelMedium,
                        fontWeight = FontWeight.SemiBold
                    )
                }
            }
        },
        confirmButton = {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(top = 4.dp),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                OutlinedButton(
                    onClick = onDismiss,
                    modifier = Modifier
                        .weight(1f)
                        .height(AppDimensions.buttonHeightMedium),
                    shape = AppDimensions.shapeMedium,
                    border = BorderStroke(1.dp, palette.cardBorder),
                    colors = ButtonDefaults.outlinedButtonColors(
                        contentColor = palette.primaryText
                    )
                ) {
                    Text("Huỷ", style = MaterialTheme.typography.labelLarge, fontWeight = FontWeight.SemiBold)
                }

                Button(
                    enabled = title.trim().isNotEmpty(),
                    onClick = {
                        val cleanTitle = title.trim()
                        if (cleanTitle.isNotEmpty()) {
                            val effectiveCal = if (recurrence == EventRecurrence.WEEKLY) {
                                EventCalendarType.SOLAR
                            } else {
                                calendarType
                            }
                            val targetYear = if (recurrence == EventRecurrence.ONCE) year else null
                            val targetWeekdays = if (recurrence == EventRecurrence.WEEKLY) weekdays.sorted() else emptyList()

                            if (existing != null) {
                                val updated = existing.copy(
                                    title = cleanTitle,
                                    lunarDay = day.coerceIn(1, maxDay),
                                    lunarMonth = month,
                                    note = note.trim(),
                                    calendarType = effectiveCal,
                                    category = category,
                                    recurrence = recurrence,
                                    year = targetYear,
                                    weekdays = targetWeekdays
                                )
                                appState.memorials = appState.memorials.map {
                                    if (it.id == updated.id) updated else it
                                }
                            } else {
                                val created = MemorialDay(
                                    id = UUID.randomUUID().toString(),
                                    title = cleanTitle,
                                    lunarDay = day.coerceIn(1, maxDay),
                                    lunarMonth = month,
                                    note = note.trim(),
                                    calendarType = effectiveCal,
                                    category = category,
                                    recurrence = recurrence,
                                    year = targetYear,
                                    weekdays = targetWeekdays
                                )
                                appState.memorials = appState.memorials + created
                            }
                            appState.saveMemorials()
                            onDismiss()
                        }
                    },
                    modifier = Modifier
                        .weight(1f)
                        .height(AppDimensions.buttonHeightMedium),
                    shape = AppDimensions.shapeMedium,
                    colors = ButtonDefaults.buttonColors(
                        containerColor = palette.oceanBlue,
                        contentColor = Color.White,
                        disabledContainerColor = palette.chipBackground,
                        disabledContentColor = palette.mutedText
                    )
                ) {
                    Text("Lưu", color = Color.White, style = MaterialTheme.typography.labelLarge, fontWeight = FontWeight.Bold)
                }
            }
        },
        dismissButton = null
    )
}

@Composable
private fun ExportImportDialog(
    appState: AppState,
    onDismiss: () -> Unit
) {
    val palette = LocalH2CalendarPalette.current
    val context = LocalContext.current
    val clipboard = LocalClipboardManager.current

    var statusMessage by remember { mutableStateOf<String?>(null) }
    var isError by remember { mutableStateOf(false) }

    fun formatMergeMessage(result: MemorialMergeResult): String {
        if (result.addedCount == 0 && result.updatedCount == 0) {
            return "Không có mục mới (${result.skippedCount} mục đã có sẵn)."
        }
        val parts = buildList {
            if (result.addedCount > 0) add("thêm ${result.addedCount} sự kiện")
            if (result.updatedCount > 0) add("cập nhật ${result.updatedCount} ghi chú")
            if (result.skippedCount > 0) add("bỏ qua ${result.skippedCount} trùng")
        }
        return "Đã nhập: ${parts.joinToString(", ")}."
    }

    val exportLauncher = rememberLauncherForActivityResult(
        ActivityResultContracts.CreateDocument("application/json")
    ) { uri ->
        if (uri != null) {
            try {
                val json = MemorialTransferCodec.exportJsonString(appState.memorials)
                context.contentResolver.openOutputStream(uri)?.use { out ->
                    out.write(json.toByteArray(Charsets.UTF_8))
                }
                statusMessage = "Đã xuất ${appState.memorials.size} sự kiện ra file .json thành công!"
                isError = false
            } catch (e: Exception) {
                statusMessage = "Không thể xuất file: ${e.message}"
                isError = true
            }
        }
    }

    val importLauncher = rememberLauncherForActivityResult(
        ActivityResultContracts.OpenDocument()
    ) { uri ->
        if (uri != null) {
            try {
                val input = context.contentResolver.openInputStream(uri)
                    ?: throw IllegalStateException("Không đọc được file")
                val text = BufferedReader(InputStreamReader(input, Charsets.UTF_8)).use { it.readText() }
                val imported = MemorialTransferCodec.decodeMemorials(text)
                val result = MemorialTransferCodec.merge(appState.memorials, imported)
                appState.memorials = result.merged
                appState.saveMemorials()
                statusMessage = formatMergeMessage(result)
                isError = false
            } catch (_: Exception) {
                statusMessage = "File không đúng định dạng Sự Kiện / Ngày Giỗ (.json) của H2Calendar."
                isError = true
            }
        }
    }

    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = palette.cardBackground,
        title = {
            Text(
                text = "Xuất / Nhập Sự Kiện",
                color = palette.primaryText,
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold
            )
        },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Text(
                    text = "Dùng chung định dạng file H2Calendar-SuKien.json (tương thích ngược file HupVoi-SuKien.json cũ) giữa macOS, iOS và Android.",
                    color = palette.subtleText,
                    style = MaterialTheme.typography.bodySmall
                )

                TransferActionRow(
                    icon = Icons.Rounded.Upload,
                    accent = palette.oceanBlueText,
                    title = "Xuất ra file .json",
                    subtitle = "Lưu ${appState.memorials.size} sự kiện để chuyển sang máy khác",
                    enabled = appState.memorials.isNotEmpty(),
                    onClick = { exportLauncher.launch(MemorialTransferCodec.DEFAULT_FILE_NAME) }
                )

                TransferActionRow(
                    icon = Icons.Rounded.Download,
                    accent = palette.jadeAccent,
                    title = "Nhập từ file .json",
                    subtitle = "Chọn file H2Calendar-SuKien.json hoặc HupVoi-SuKien.json",
                    enabled = true,
                    onClick = { importLauncher.launch(arrayOf("application/json", "text/plain", "*/*")) }
                )

                TransferActionRow(
                    icon = Icons.Rounded.ContentCopy,
                    accent = palette.moonGold,
                    title = "Sao chép mã sao lưu (JSON)",
                    subtitle = "Dán nhanh qua Zalo / Telegram sang máy khác",
                    enabled = appState.memorials.isNotEmpty(),
                    onClick = {
                        val json = MemorialTransferCodec.exportJsonString(appState.memorials)
                        clipboard.setText(AnnotatedString(json))
                        statusMessage = "Đã sao chép mã sao lưu (${appState.memorials.size} sự kiện) vào bộ nhớ tạm."
                        isError = false
                    }
                )

                TransferActionRow(
                    icon = Icons.Rounded.ContentPaste,
                    accent = palette.memorialAccent,
                    title = "Dán & nhập từ bộ nhớ tạm",
                    subtitle = "Nhập ngay từ mã JSON đã sao chép",
                    enabled = true,
                    onClick = {
                        val raw = clipboard.getText()?.text?.trim().orEmpty()
                        if (raw.isEmpty()) {
                            statusMessage = "Bộ nhớ tạm đang trống."
                            isError = true
                        } else {
                            try {
                                val imported = MemorialTransferCodec.decodeMemorials(raw)
                                val result = MemorialTransferCodec.merge(appState.memorials, imported)
                                appState.memorials = result.merged
                                appState.saveMemorials()
                                statusMessage = formatMergeMessage(result)
                                isError = false
                            } catch (_: Exception) {
                                statusMessage = "Nội dung trong bộ nhớ tạm không đúng định dạng Sự Kiện."
                                isError = true
                            }
                        }
                    }
                )

                statusMessage?.let { msg ->
                    Surface(
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(8.dp),
                        color = if (isError) palette.oceanBlueSoft else palette.jadeSoft
                    ) {
                        Text(
                            text = msg,
                            modifier = Modifier.padding(9.dp),
                            color = if (isError) palette.oceanBlueText else palette.jadeAccent,
                            style = MaterialTheme.typography.bodySmall,
                            fontWeight = FontWeight.Medium
                        )
                    }
                }
            }
        },
        confirmButton = {
            TextButton(onClick = onDismiss) {
                Text("Đóng", color = palette.oceanBlueText, style = MaterialTheme.typography.labelLarge)
            }
        }
    )
}

@Composable
private fun TransferActionRow(
    icon: ImageVector,
    accent: Color,
    title: String,
    subtitle: String,
    enabled: Boolean,
    onClick: () -> Unit
) {
    val palette = LocalH2CalendarPalette.current
    OutlinedCard(
        onClick = onClick,
        enabled = enabled,
        modifier = Modifier.fillMaxWidth(),
        shape = AppDimensions.shapeMedium,
        border = BorderStroke(1.dp, palette.cardBorder),
        colors = CardDefaults.outlinedCardColors(
            containerColor = palette.chipBackground
        )
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(AppDimensions.spaceSm),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Icon(
                imageVector = icon,
                contentDescription = null,
                modifier = Modifier.size(AppDimensions.iconSizeLarge),
                tint = if (enabled) accent else palette.mutedText
            )
            Spacer(modifier = Modifier.width(10.dp))
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = title,
                    color = if (enabled) palette.primaryText else palette.mutedText,
                    style = MaterialTheme.typography.labelLarge,
                    fontWeight = FontWeight.Medium
                )
                Text(
                    text = subtitle,
                    color = palette.subtleText,
                    style = MaterialTheme.typography.bodySmall
                )
            }
        }
    }
}
