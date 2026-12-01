package com.example.ui.components

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.ui.navigation.MenuGroup
import com.example.ui.navigation.NexusMenu
import com.example.ui.theme.JetBrainsMono
import com.example.ui.theme.LocalNexusColors
import com.example.util.Formatters
import com.example.util.WeatherState
import kotlinx.coroutines.launch

@Composable
fun NexusShell(
    currentMenu: NexusMenu,
    canNavigateBack: Boolean,
    onNavigateBack: () -> Unit,
    onSelectMenu: (NexusMenu) -> Unit,
    familyName: String,
    nowMillis: Long,
    weather: WeatherState,
    onRefreshWeather: () -> Unit,
    darkMode: Boolean,
    onToggleDarkMode: () -> Unit,
    hasPin: Boolean,
    onLockApp: () -> Unit,
    lowStockCount: Int,
    pendingRemindersCount: Int,
    snackbarHostState: SnackbarHostState,
    content: @Composable (isExpandedTablet: Boolean) -> Unit
) {
    val nexusColors = LocalNexusColors.current
    val drawerState = rememberDrawerState(DrawerValue.Closed)
    val scope = rememberCoroutineScope()

    BoxWithConstraints(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
    ) {
        val isExpandedTablet = maxWidth >= 840.dp
        val isMedium = maxWidth in 600.dp..839.dp

        if (isExpandedTablet) {
            Row(
                modifier = Modifier
                    .fillMaxSize()
                    .windowInsetsPadding(WindowInsets.safeDrawing.only(WindowInsetsSides.Vertical + WindowInsetsSides.Horizontal))
            ) {
                SmartHomeSidebar(
                    currentMenu = currentMenu,
                    onSelectMenu = onSelectMenu,
                    familyName = familyName,
                    isOnline = weather.isOnline,
                    hasPin = hasPin,
                    onLockApp = onLockApp,
                    lowStockCount = lowStockCount,
                    pendingRemindersCount = pendingRemindersCount,
                    modifier = Modifier
                        .width(264.dp)
                        .fillMaxHeight()
                )
                Column(modifier = Modifier.weight(1f).fillMaxHeight()) {
                    SmartHomeTopHeader(
                        currentMenu = currentMenu,
                        canNavigateBack = canNavigateBack,
                        onNavigateBack = onNavigateBack,
                        showMenuButton = false,
                        onOpenDrawer = {},
                        nowMillis = nowMillis,
                        weather = weather,
                        onRefreshWeather = onRefreshWeather,
                        darkMode = darkMode,
                        onToggleDarkMode = onToggleDarkMode,
                        pendingRemindersCount = pendingRemindersCount,
                        onOpenReminders = { onSelectMenu(NexusMenu.SMART_REMINDER) }
                    )
                    Scaffold(
                        snackbarHost = { SnackbarHost(snackbarHostState) },
                        containerColor = MaterialTheme.colorScheme.background,
                        contentWindowInsets = WindowInsets(0)
                    ) { innerPadding ->
                        Box(
                            modifier = Modifier
                                .fillMaxSize()
                                .padding(innerPadding)
                        ) {
                            content(true)
                        }
                    }
                }
            }
        } else {
            ModalNavigationDrawer(
                drawerState = drawerState,
                drawerContent = {
                    ModalDrawerSheet(
                        drawerContainerColor = nexusColors.sidebarBg,
                        drawerContentColor = nexusColors.sidebarText,
                        modifier = Modifier.width(280.dp)
                    ) {
                        SmartHomeSidebar(
                            currentMenu = currentMenu,
                            onSelectMenu = {
                                onSelectMenu(it)
                                scope.launch { drawerState.close() }
                            },
                            familyName = familyName,
                            isOnline = weather.isOnline,
                            hasPin = hasPin,
                            onLockApp = {
                                scope.launch { drawerState.close() }
                                onLockApp()
                            },
                            lowStockCount = lowStockCount,
                            pendingRemindersCount = pendingRemindersCount,
                            modifier = Modifier.fillMaxSize()
                        )
                    }
                }
            ) {
                Row(modifier = Modifier.fillMaxSize()) {
                    if (isMedium) {
                        NavigationRail(
                            containerColor = nexusColors.sidebarBg,
                            contentColor = nexusColors.sidebarText,
                            modifier = Modifier.windowInsetsPadding(WindowInsets.safeDrawing.only(WindowInsetsSides.Vertical + WindowInsetsSides.Start))
                        ) {
                            IconButton(
                                onClick = { scope.launch { drawerState.open() } },
                                modifier = Modifier.padding(vertical = 8.dp)
                            ) {
                                Icon(Icons.Default.Menu, contentDescription = "Buka semua menu", tint = nexusColors.sidebarText)
                            }
                            listOf(
                                NexusMenu.DASHBOARD,
                                NexusMenu.HOUSE_MANAGEMENT,
                                NexusMenu.CHILD_DEVELOPMENT,
                                NexusMenu.FAMILY_FINANCE,
                                NexusMenu.FAMILY_CALENDAR,
                                NexusMenu.SETTINGS
                            ).forEach { menu ->
                                val selected = currentMenu == menu
                                NavigationRailItem(
                                    selected = selected,
                                    onClick = { onSelectMenu(menu) },
                                    icon = {
                                        Icon(
                                            if (selected) menu.selectedIcon else menu.unselectedIcon,
                                            contentDescription = menu.label
                                        )
                                    },
                                    label = { Text(menu.shortLabel, maxLines = 1) },
                                    colors = NavigationRailItemDefaults.colors(
                                        selectedIconColor = nexusColors.sidebarText,
                                        selectedTextColor = nexusColors.sidebarText,
                                        indicatorColor = nexusColors.sidebarActiveAccent,
                                        unselectedIconColor = nexusColors.sidebarText.copy(alpha = 0.7f),
                                        unselectedTextColor = nexusColors.sidebarText.copy(alpha = 0.7f)
                                    )
                                )
                            }
                        }
                    }

                    Scaffold(
                        snackbarHost = { SnackbarHost(snackbarHostState) },
                        containerColor = MaterialTheme.colorScheme.background,
                        topBar = {
                            Box(modifier = Modifier.windowInsetsPadding(WindowInsets.statusBars)) {
                                SmartHomeTopHeader(
                                    currentMenu = currentMenu,
                                    canNavigateBack = canNavigateBack,
                                    onNavigateBack = onNavigateBack,
                                    showMenuButton = true,
                                    onOpenDrawer = { scope.launch { drawerState.open() } },
                                    nowMillis = nowMillis,
                                    weather = weather,
                                    onRefreshWeather = onRefreshWeather,
                                    darkMode = darkMode,
                                    onToggleDarkMode = onToggleDarkMode,
                                    pendingRemindersCount = pendingRemindersCount,
                                    onOpenReminders = { onSelectMenu(NexusMenu.SMART_REMINDER) }
                                )
                            }
                        },
                        bottomBar = {
                            if (!isMedium) {
                                NavigationBar(
                                    containerColor = MaterialTheme.colorScheme.surface,
                                    tonalElevation = 3.dp,
                                    windowInsets = WindowInsets.navigationBars
                                ) {
                                    listOf(
                                        NexusMenu.DASHBOARD,
                                        NexusMenu.HOUSE_MANAGEMENT,
                                        NexusMenu.CHILD_DEVELOPMENT,
                                        NexusMenu.FAMILY_FINANCE
                                    ).forEach { menu ->
                                        val selected = currentMenu == menu
                                        NavigationBarItem(
                                            selected = selected,
                                            onClick = { onSelectMenu(menu) },
                                            icon = {
                                                Icon(
                                                    if (selected) menu.selectedIcon else menu.unselectedIcon,
                                                    contentDescription = menu.label
                                                )
                                            },
                                            label = { Text(menu.shortLabel, maxLines = 1, overflow = TextOverflow.Ellipsis) }
                                        )
                                    }
                                    NavigationBarItem(
                                        selected = false,
                                        onClick = { scope.launch { drawerState.open() } },
                                        icon = { Icon(Icons.Default.Apps, contentDescription = "Semua Menu") },
                                        label = { Text("Menu") }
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
                            content(false)
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun SmartHomeSidebar(
    currentMenu: NexusMenu,
    onSelectMenu: (NexusMenu) -> Unit,
    familyName: String,
    isOnline: Boolean,
    hasPin: Boolean,
    onLockApp: () -> Unit,
    lowStockCount: Int,
    pendingRemindersCount: Int,
    modifier: Modifier = Modifier
) {
    val nexusColors = LocalNexusColors.current
    val grouped = remember { NexusMenu.entries.groupBy { it.group } }

    Column(
        modifier = modifier
            .background(nexusColors.sidebarBg)
            .padding(horizontal = 14.dp, vertical = 16.dp)
    ) {
        // Brand Header
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(12.dp),
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 6.dp, vertical = 6.dp)
        ) {
            Image(
                painter = painterResource(id = R.drawable.ic_home_nexus_fg),
                contentDescription = "Logo Home Nexus",
                modifier = Modifier
                    .size(44.dp)
                    .clip(RoundedCornerShape(12.dp)),
                contentScale = ContentScale.Crop
            )
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = "HOME NEXUS",
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold,
                    color = nexusColors.sidebarText
                )
                Text(
                    text = if (familyName.isNotBlank()) "Keluarga $familyName" else "Family Life Manager",
                    style = MaterialTheme.typography.labelSmall,
                    color = nexusColors.sidebarText.copy(alpha = 0.7f),
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }
        }

        Text(
            text = "ONE HOME. ONE FAMILY. ONE CONNECTED LIFE.",
            style = MaterialTheme.typography.labelSmall,
            color = nexusColors.sidebarActiveAccent,
            modifier = Modifier.padding(horizontal = 6.dp, vertical = 6.dp)
        )

        HorizontalDivider(color = Color.White.copy(alpha = 0.1f), modifier = Modifier.padding(vertical = 6.dp))

        LazyColumn(
            modifier = Modifier.weight(1f),
            verticalArrangement = Arrangement.spacedBy(3.dp)
        ) {
            MenuGroup.entries.forEach { group ->
                val itemsInGroup = grouped[group].orEmpty()
                if (itemsInGroup.isNotEmpty()) {
                    item(key = "header_${group.name}") {
                        Text(
                            text = group.title,
                            style = MaterialTheme.typography.labelSmall,
                            color = nexusColors.sidebarText.copy(alpha = 0.5f),
                            modifier = Modifier.padding(start = 10.dp, top = 10.dp, bottom = 4.dp)
                        )
                    }
                    items(itemsInGroup, key = { it.routeId }) { menu ->
                        val selected = currentMenu == menu
                        val badgeCount = when (menu) {
                            NexusMenu.HOUSE_INVENTORY -> lowStockCount
                            NexusMenu.SMART_REMINDER -> pendingRemindersCount
                            else -> 0
                        }
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .heightIn(min = 48.dp)
                                .clip(RoundedCornerShape(14.dp))
                                .background(if (selected) nexusColors.sidebarActiveBg else Color.Transparent)
                                .clickable { onSelectMenu(menu) }
                                .padding(horizontal = 12.dp, vertical = 10.dp)
                                .testTag("nav_${menu.routeId}"),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(12.dp)
                        ) {
                            Icon(
                                imageVector = if (selected) menu.selectedIcon else menu.unselectedIcon,
                                contentDescription = menu.label,
                                tint = if (selected) nexusColors.sidebarActiveAccent else nexusColors.sidebarText.copy(alpha = 0.78f),
                                modifier = Modifier.size(20.dp)
                            )
                            Text(
                                text = menu.label,
                                style = MaterialTheme.typography.bodyMedium,
                                fontWeight = if (selected) FontWeight.SemiBold else FontWeight.Normal,
                                color = if (selected) nexusColors.sidebarText else nexusColors.sidebarText.copy(alpha = 0.82f),
                                modifier = Modifier.weight(1f),
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                            if (badgeCount > 0) {
                                Box(
                                    modifier = Modifier
                                        .clip(CircleShape)
                                        .background(nexusColors.warning)
                                        .padding(horizontal = 7.dp, vertical = 2.dp)
                                ) {
                                    Text(
                                        text = "$badgeCount",
                                        style = MaterialTheme.typography.labelSmall,
                                        color = Color.White,
                                        fontWeight = FontWeight.Bold
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }

        HorizontalDivider(color = Color.White.copy(alpha = 0.1f), modifier = Modifier.padding(vertical = 8.dp))

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                Box(
                    modifier = Modifier
                        .size(8.dp)
                        .clip(CircleShape)
                        .background(if (isOnline) nexusColors.success else nexusColors.warning)
                )
                Text(
                    text = if (isOnline) "Online • Lokal SQLite" else "Mode Offline • Lokal",
                    style = MaterialTheme.typography.labelSmall,
                    color = nexusColors.sidebarText.copy(alpha = 0.75f)
                )
            }
            if (hasPin) {
                IconButton(
                    onClick = onLockApp,
                    modifier = Modifier.size(40.dp)
                ) {
                    Icon(
                        Icons.Default.Lock,
                        contentDescription = "Kunci Aplikasi",
                        tint = nexusColors.sidebarText.copy(alpha = 0.85f),
                        modifier = Modifier.size(18.dp)
                    )
                }
            }
        }
    }
}

@Composable
private fun SmartHomeTopHeader(
    currentMenu: NexusMenu,
    canNavigateBack: Boolean,
    onNavigateBack: () -> Unit,
    showMenuButton: Boolean,
    onOpenDrawer: () -> Unit,
    nowMillis: Long,
    weather: WeatherState,
    onRefreshWeather: () -> Unit,
    darkMode: Boolean,
    onToggleDarkMode: () -> Unit,
    pendingRemindersCount: Int,
    onOpenReminders: () -> Unit
) {
    val nexusColors = LocalNexusColors.current
    Surface(
        color = MaterialTheme.colorScheme.surface,
        tonalElevation = 1.dp,
        modifier = Modifier.fillMaxWidth()
    ) {
        Column {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 18.dp, vertical = 12.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                    modifier = Modifier.weight(1f)
                ) {
                    if (showMenuButton) {
                        IconButton(onClick = onOpenDrawer, modifier = Modifier.testTag("open_drawer_button")) {
                            Icon(Icons.Default.Menu, contentDescription = "Menu Navigasi")
                        }
                    }
                    if (canNavigateBack && currentMenu != NexusMenu.DASHBOARD) {
                        IconButton(onClick = onNavigateBack, modifier = Modifier.testTag("header_back_button")) {
                            Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Kembali")
                        }
                    }
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = currentMenu.label,
                            style = MaterialTheme.typography.titleLarge,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                        Text(
                            text = currentMenu.subtitle,
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                }

                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    // Weather Chip (compact)
                    Surface(
                        shape = RoundedCornerShape(14.dp),
                        color = nexusColors.subtleSurface,
                        modifier = Modifier
                            .clip(RoundedCornerShape(14.dp))
                            .clickable(onClick = onRefreshWeather)
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 7.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            Icon(
                                imageVector = if (weather.isOnline) Icons.Default.WbSunny else Icons.Default.CloudOff,
                                contentDescription = "Status Cuaca",
                                tint = if (weather.isOnline) nexusColors.softBlueAccent else nexusColors.warning,
                                modifier = Modifier.size(16.dp)
                            )
                            Text(
                                text = if (weather.temperatureC != null) "${weather.temperatureC.toInt()}°C" else "Offline",
                                style = MaterialTheme.typography.labelMedium,
                                fontFamily = JetBrainsMono
                            )
                        }
                    }

                    // Digital clock pill
                    Surface(
                        shape = RoundedCornerShape(14.dp),
                        color = nexusColors.softBlueSurface
                    ) {
                        Text(
                            text = Formatters.formatTime(nowMillis),
                            style = MaterialTheme.typography.labelLarge,
                            fontFamily = JetBrainsMono,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.onPrimaryContainer,
                            modifier = Modifier.padding(horizontal = 12.dp, vertical = 7.dp)
                        )
                    }

                    IconButton(onClick = onOpenReminders, modifier = Modifier.testTag("header_reminders_button")) {
                        BadgedBox(
                            badge = {
                                if (pendingRemindersCount > 0) {
                                    Badge { Text("$pendingRemindersCount") }
                                }
                            }
                        ) {
                            Icon(Icons.Default.Notifications, contentDescription = "Pengingat")
                        }
                    }

                    IconButton(onClick = onToggleDarkMode, modifier = Modifier.testTag("header_theme_toggle")) {
                        Icon(
                            imageVector = if (darkMode) Icons.Default.LightMode else Icons.Default.DarkMode,
                            contentDescription = if (darkMode) "Aktifkan Light Mode" else "Aktifkan Dark Mode"
                        )
                    }
                }
            }
            HorizontalDivider(color = nexusColors.cardBorder)
        }
    }
}
