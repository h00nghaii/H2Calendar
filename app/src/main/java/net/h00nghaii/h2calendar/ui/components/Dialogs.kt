package net.h00nghaii.h2calendar.ui.components

import android.appwidget.AppWidgetManager
import android.content.ComponentName
import android.os.Build
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.ChevronLeft
import androidx.compose.material.icons.rounded.ChevronRight
import androidx.compose.material.icons.rounded.DarkMode
import androidx.compose.material.icons.rounded.LightMode
import androidx.compose.material.icons.rounded.SettingsBrightness
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButtonDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedIconButton
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import net.h00nghaii.h2calendar.lunar.CalendarGridBuilder
import net.h00nghaii.h2calendar.ui.AppState
import net.h00nghaii.h2calendar.ui.screens.YearStepper
import net.h00nghaii.h2calendar.ui.theme.AppDimensions
import net.h00nghaii.h2calendar.ui.theme.LocalH2CalendarPalette
import net.h00nghaii.h2calendar.ui.theme.ThemeMode
import net.h00nghaii.h2calendar.widget.StandardTodayLunarWidgetProvider

@Composable
fun NotificationSettingsDialog(
    appState: AppState,
    onRequestPermission: () -> Unit,
    onDismiss: () -> Unit,
) {
    val palette = LocalH2CalendarPalette.current
    val context = LocalContext.current
    val prefs = appState.notificationPreferences

    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = palette.cardBackground,
        title = {
            Text(
                text = "Thông báo nhắc lịch (Offline)",
                color = palette.primaryText,
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold
            )
        },
        text = {
            Column(
                modifier = Modifier.verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(AppDimensions.spaceMd)
            ) {
                Text(
                    text = "Đang lên lịch ${appState.scheduledReminders.size} thông báo sắp tới lúc ${prefs.formattedTime}.",
                    color = palette.subtleText,
                    style = MaterialTheme.typography.bodySmall
                )

                PreferenceSwitchRow(
                    label = "Nhắc Sự Kiện & Ngày Giỗ",
                    checked = prefs.notifyMemorials,
                    onCheckedChange = { enabled ->
                        onRequestPermission()
                        appState.updateNotificationPreferences(prefs.copy(notifyMemorials = enabled))
                    }
                )

                if (prefs.notifyMemorials) {
                    PreferenceSwitchRow(
                        label = "  • Báo trước 1 ngày",
                        checked = prefs.memorialDayBefore,
                        onCheckedChange = {
                            appState.updateNotificationPreferences(prefs.copy(memorialDayBefore = it))
                        }
                    )
                    PreferenceSwitchRow(
                        label = "  • Báo sáng đúng ngày diễn ra",
                        checked = prefs.memorialOnDay,
                        onCheckedChange = {
                            appState.updateNotificationPreferences(prefs.copy(memorialOnDay = it))
                        }
                    )
                }

                PreferenceSwitchRow(
                    label = "Nhắc Mùng 1 & Rằm",
                    checked = prefs.notifyMung1Ram,
                    onCheckedChange = { enabled ->
                        onRequestPermission()
                        appState.updateNotificationPreferences(prefs.copy(notifyMung1Ram = enabled))
                    }
                )

                if (prefs.notifyMung1Ram) {
                    PreferenceSwitchRow(
                        label = "  • Báo thêm trước 1 ngày",
                        checked = prefs.mung1RamDayBefore,
                        onCheckedChange = {
                            appState.updateNotificationPreferences(prefs.copy(mung1RamDayBefore = it))
                        }
                    )
                }

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "Giờ nhắc",
                        color = palette.primaryText,
                        style = MaterialTheme.typography.bodyMedium,
                        fontWeight = FontWeight.Medium
                    )
                    Spacer(modifier = Modifier.weight(1f))
                    SmallSquareIconButton(
                        icon = Icons.Rounded.ChevronLeft,
                        onClick = {
                            val prevHour = if (prefs.reminderHour <= 0) 23 else prefs.reminderHour - 1
                            appState.updateNotificationPreferences(prefs.copy(reminderHour = prevHour))
                        }
                    )
                    Text(
                        text = prefs.formattedTime,
                        modifier = Modifier.padding(horizontal = AppDimensions.spaceMd),
                        color = palette.oceanBlueText,
                        style = MaterialTheme.typography.titleSmall,
                        fontWeight = FontWeight.Bold
                    )
                    SmallSquareIconButton(
                        icon = Icons.Rounded.ChevronRight,
                        onClick = {
                            val nextHour = if (prefs.reminderHour >= 23) 0 else prefs.reminderHour + 1
                            appState.updateNotificationPreferences(prefs.copy(reminderHour = nextHour))
                        }
                    )
                }

                Button(
                    onClick = {
                        onRequestPermission()
                        appState.sendTestNotification()
                    },
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(AppDimensions.buttonHeightMedium),
                    shape = AppDimensions.shapeMedium,
                    contentPadding = AppDimensions.buttonPaddingMedium,
                    colors = ButtonDefaults.buttonColors(containerColor = palette.oceanBlue)
                ) {
                    Text(
                        text = "Gửi thử thông báo (sau 2 giây)",
                        color = Color.White,
                        style = MaterialTheme.typography.labelLarge,
                        fontWeight = FontWeight.SemiBold
                    )
                }

                if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
                    val widgetManager = AppWidgetManager.getInstance(context)
                    if (widgetManager.isRequestPinAppWidgetSupported) {
                        Button(
                            onClick = {
                                widgetManager.requestPinAppWidget(
                                    ComponentName(context, StandardTodayLunarWidgetProvider::class.java),
                                    null,
                                    null
                                )
                                appState.toastMessage = "Đã gửi yêu cầu ghim Widget ra màn hình chính!"
                            },
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(AppDimensions.buttonHeightMedium),
                            shape = AppDimensions.shapeMedium,
                            contentPadding = AppDimensions.buttonPaddingMedium,
                            colors = ButtonDefaults.buttonColors(containerColor = palette.chipBackground)
                        ) {
                            Text(
                                text = "Ghim Widget ra màn hình chính",
                                color = palette.primaryText,
                                style = MaterialTheme.typography.labelLarge,
                                fontWeight = FontWeight.SemiBold
                            )
                        }
                    }
                }

                appState.toastMessage?.let { msg ->
                    Text(
                        text = msg,
                        color = palette.moonGold,
                        style = MaterialTheme.typography.bodySmall
                    )
                }

                Text(
                    text = "H2Calendar • Tác giả: h00nghaii",
                    color = palette.subtleText,
                    style = MaterialTheme.typography.bodySmall,
                    fontWeight = FontWeight.Medium
                )
            }
        },
        confirmButton = {
            TextButton(onClick = onDismiss) {
                Text(
                    text = "Xong",
                    color = palette.oceanBlueText,
                    style = MaterialTheme.typography.labelLarge,
                    fontWeight = FontWeight.Bold
                )
            }
        }
    )
}

@Composable
fun MonthYearPickerDialog(
    appState: AppState,
    onDismiss: () -> Unit,
) {
    val palette = LocalH2CalendarPalette.current
    var pickedYear by remember { mutableIntStateOf(appState.displayedYear) }

    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = palette.cardBackground,
        title = {
            Text(
                text = "Chọn nhanh Tháng / Năm",
                color = palette.primaryText,
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold
            )
        },
        text = {
            val pickedYearCanChi = remember(pickedYear) {
                CalendarGridBuilder.yearCanChiSummary(pickedYear)
            }
            Column(verticalArrangement = Arrangement.spacedBy(AppDimensions.spaceMd)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "Năm",
                        color = palette.subtleText,
                        style = MaterialTheme.typography.bodyMedium,
                        fontWeight = FontWeight.SemiBold
                    )
                    Spacer(modifier = Modifier.weight(1f))
                    YearStepper(
                        year = pickedYear,
                        onYearChange = { pickedYear = it }
                    )
                }

                Text(
                    text = pickedYearCanChi,
                    color = palette.oceanBlueText,
                    style = MaterialTheme.typography.bodyMedium,
                    fontWeight = FontWeight.SemiBold
                )

                for (row in 0 until 4) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(AppDimensions.spaceSm)
                    ) {
                        for (col in 1..3) {
                            val m = row * 3 + col
                            val isSelected = pickedYear == appState.displayedYear && m == appState.displayedMonth

                            FilterChip(
                                selected = isSelected,
                                onClick = {
                                    appState.jumpToMonth(pickedYear, m)
                                    onDismiss()
                                },
                                label = {
                                    Text(
                                        text = "Thg $m",
                                        style = MaterialTheme.typography.labelMedium,
                                        fontWeight = FontWeight.SemiBold,
                                        modifier = Modifier.fillMaxWidth(),
                                        textAlign = TextAlign.Center
                                    )
                                },
                                modifier = Modifier.weight(1f),
                                shape = AppDimensions.chipShape,
                                border = FilterChipDefaults.filterChipBorder(
                                    enabled = true,
                                    selected = isSelected,
                                    borderColor = palette.cardBorder,
                                    selectedBorderColor = palette.oceanBlueBorder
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
                }
            }
        },
        confirmButton = {
            TextButton(onClick = onDismiss) {
                Text(
                    text = "Đóng",
                    color = palette.oceanBlueText,
                    style = MaterialTheme.typography.labelLarge
                )
            }
        }
    )
}

@Composable
fun PreferenceSwitchRow(
    label: String,
    checked: Boolean,
    onCheckedChange: (Boolean) -> Unit,
) {
    val palette = LocalH2CalendarPalette.current
    Row(
        modifier = Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(
            text = label,
            modifier = Modifier.weight(1f),
            color = palette.primaryText,
            style = MaterialTheme.typography.bodyMedium
        )
        Switch(
            checked = checked,
            onCheckedChange = onCheckedChange,
            colors = SwitchDefaults.colors(
                checkedThumbColor = Color.White,
                checkedTrackColor = palette.oceanBlue,
                uncheckedThumbColor = palette.subtleText,
                uncheckedTrackColor = palette.chipBackground,
                uncheckedBorderColor = Color.Transparent
            )
        )
    }
}

@Composable
fun SmallSquareIconButton(
    icon: ImageVector,
    onClick: () -> Unit,
) {
    val palette = LocalH2CalendarPalette.current
    OutlinedIconButton(
        onClick = onClick,
        modifier = Modifier.size(AppDimensions.buttonHeightSmall),
        shape = AppDimensions.shapeSmall,
        border = BorderStroke(1.dp, palette.cardBorder),
        colors = IconButtonDefaults.outlinedIconButtonColors(
            containerColor = palette.cardBackground,
            contentColor = palette.primaryText
        )
    ) {
        Icon(
            imageVector = icon,
            contentDescription = null,
            modifier = Modifier.size(AppDimensions.iconSizeMedium)
        )
    }
}

@Composable
fun ThemeToggleButton(
    themeMode: ThemeMode,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val palette = LocalH2CalendarPalette.current
    val (icon, tint, desc) = when (themeMode) {
        ThemeMode.SYSTEM -> Triple(Icons.Rounded.SettingsBrightness, palette.oceanBlueText, "Giao diện theo hệ thống")
        ThemeMode.LIGHT -> Triple(Icons.Rounded.LightMode, palette.moonGold, "Giao diện sáng")
        ThemeMode.DARK -> Triple(Icons.Rounded.DarkMode, palette.memorialAccent, "Giao diện tối")
    }

    Box(
        modifier = modifier
            .size(AppDimensions.buttonHeightSmall)
            .clip(AppDimensions.shapeSmall)
            .background(palette.cardBackground)
            .border(1.dp, palette.cardBorder, AppDimensions.shapeSmall)
            .clickable(onClick = onClick),
        contentAlignment = Alignment.Center
    ) {
        Icon(
            imageVector = icon,
            contentDescription = desc,
            modifier = Modifier.size(AppDimensions.iconSizeMedium),
            tint = tint
        )
    }
}

