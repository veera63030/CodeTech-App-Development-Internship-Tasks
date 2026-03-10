package com.fittrack.app.ui.screens

import androidx.compose.foundation.layout.*
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import com.fittrack.app.viewmodel.MainViewModel
import com.fittrack.app.viewmodel.Tab

data class NavItem(val tab: Tab, val label: String, val icon: ImageVector)

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun MainScaffold(
    selectedTab: Tab,
    onTabSelected: (Tab) -> Unit,
    viewModel: MainViewModel
) {
    val navItems = listOf(
        NavItem(Tab.DASHBOARD, "Dashboard", Icons.Default.Home),
        NavItem(Tab.STATS,     "Stats",     Icons.Default.BarChart),
        NavItem(Tab.HISTORY,   "History",   Icons.Default.History),
        NavItem(Tab.PROFILE,   "Profile",   Icons.Default.Person),
    )

    Scaffold(
        bottomBar = {
            NavigationBar {
                navItems.forEach { item ->
                    NavigationBarItem(
                        icon    = { Icon(item.icon, contentDescription = item.label) },
                        label   = { Text(item.label) },
                        selected = selectedTab == item.tab,
                        onClick = { onTabSelected(item.tab) }
                    )
                }
            }
        }
    ) { padding ->
        Box(Modifier.padding(padding)) {
            when (selectedTab) {
                Tab.DASHBOARD -> DashboardScreen(viewModel)
                Tab.STATS     -> StatsScreen(viewModel)
                Tab.HISTORY   -> HistoryScreen(viewModel)
                Tab.PROFILE   -> ProfileScreen(viewModel)
            }
        }
    }
}
