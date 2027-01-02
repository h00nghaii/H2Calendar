package net.h00nghaii.h2calendar.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.CalendarMonth
import androidx.compose.material.icons.rounded.GridView
import androidx.compose.material.icons.rounded.Star
import androidx.compose.material.icons.rounded.SwapHoriz
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationBarItemDefaults
import androidx.compose.material3.NavigationRail
import androidx.compose.material3.NavigationRailItem
import androidx.compose.material3.NavigationRailItemDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.text.font.FontWeight
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import net.h00nghaii.h2calendar.lunar.CalendarGridBuilder
import net.h00nghaii.h2calendar.ui.screens.ConverterScreen
import net.h00nghaii.h2calendar.ui.screens.MemorialsScreen
import net.h00nghaii.h2calendar.ui.screens.MonthScreen
import net.h00nghaii.h2calendar.ui.screens.YearScreen
import net.h00nghaii.h2calendar.ui.theme.AppDimensions
import net.h00nghaii.h2calendar.ui.theme.LocalH2CalendarPalette

@Composable
fun H2CalendarApp(
    appState: AppState,
    onRequestNotificationPermission: () -> Unit,
) {
    val palette = LocalH2CalendarPalette.current
    val configuration = LocalConfiguration.current
    val isTablet = configuration.screenWidthDp >= 600

    LaunchedEffect(appState.today) {
        val cacheKey = "${appState.today.year}-${appState.today.formattedDDMMYYYY}"
        if (!appState.yearCache.containsKey(cacheKey)) {
            val built = withContext(Dispatchers.Default) {
                CalendarGridBuilder.buildYear(appState.today.year, appState.today)
            }
            appState.yearCache[cacheKey] = built
        }
    }

    val tabs = listOf(
        AppTab.MONTH to Icons.Rounded.CalendarMonth,
        AppTab.YEAR to Icons.Rounded.GridView,
        AppTab.MEMORIALS to Icons.Rounded.Star,
        AppTab.CONVERTER to Icons.Rounded.SwapHoriz
    )

    if (isTablet) {
        Row(
            modifier = Modifier
                .fillMaxSize()
                .background(palette.background)
        ) {
            NavigationRail(
                containerColor = palette.navBarBg,
                header = {
                    Spacer(modifier = Modifier.height(AppDimensions.spaceLg))
                }
            ) {
                tabs.forEach { (tab, icon) ->
                    val selected = appState.selectedTab == tab
                    NavigationRailItem(
                        selected = selected,
                        onClick = { appState.selectedTab = tab },
                        icon = {
                            Icon(
                                imageVector = icon,
                                contentDescription = tab.label
                            )
                        },
                        label = {
                            Text(
                                text = tab.label,
                                style = MaterialTheme.typography.labelMedium,
                                fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium
                            )
                        },
                        colors = NavigationRailItemDefaults.colors(
                            selectedIconColor = palette.oceanBlueText,
                            selectedTextColor = palette.oceanBlueText,
                            indicatorColor = Color.Transparent,
                            unselectedIconColor = palette.mutedText,
                            unselectedTextColor = palette.mutedText
                        )
                    )
                }
            }

            Box(
                modifier = Modifier
                    .weight(1f)
                    .fillMaxHeight()
            ) {
                ScreenContent(
                    appState = appState,
                    onRequestNotificationPermission = onRequestNotificationPermission
                )
            }
        }
    } else {
        Scaffold(
            containerColor = palette.background,
            bottomBar = {
                NavigationBar(containerColor = palette.navBarBg) {
                    tabs.forEach { (tab, icon) ->
                        val selected = appState.selectedTab == tab
                        NavigationBarItem(
                            selected = selected,
                            onClick = { appState.selectedTab = tab },
                            icon = {
                                Icon(
                                    imageVector = icon,
                                    contentDescription = tab.label
                                )
                            },
                            label = {
                                Text(
                                    text = tab.label,
                                    style = MaterialTheme.typography.labelMedium,
                                    fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium
                                )
                            },
                            colors = NavigationBarItemDefaults.colors(
                                selectedIconColor = palette.oceanBlueText,
                                selectedTextColor = palette.oceanBlueText,
                                indicatorColor = Color.Transparent,
                                unselectedIconColor = palette.mutedText,
                                unselectedTextColor = palette.mutedText
                            )
                        )
                    }
                }
            }
        ) { innerPadding ->
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(innerPadding)
            ) {
                ScreenContent(
                    appState = appState,
                    onRequestNotificationPermission = onRequestNotificationPermission
                )
            }
        }
    }
}

@Composable
private fun ScreenContent(
    appState: AppState,
    onRequestNotificationPermission: () -> Unit
) {
    when (appState.selectedTab) {
        AppTab.MONTH -> MonthScreen(
            appState = appState,
            onRequestNotificationPermission = onRequestNotificationPermission
        )
        AppTab.YEAR -> YearScreen(appState = appState)
        AppTab.MEMORIALS -> MemorialsScreen(
            appState = appState,
            onRequestNotificationPermission = onRequestNotificationPermission
        )
        AppTab.CONVERTER -> ConverterScreen(appState = appState)
    }
}
