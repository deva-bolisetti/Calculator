package com.deva.ledgercalc.ui

import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.material3.NavigationRail
import androidx.compose.material3.NavigationRailItem
import androidx.compose.material3.MaterialTheme
import androidx.compose.ui.unit.dp
import androidx.activity.compose.BackHandler
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Calculate
import androidx.compose.material.icons.filled.History
import androidx.compose.material3.Icon
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.lifecycle.compose.collectAsStateWithLifecycle

private enum class Tab(val label: String, val icon: ImageVector) {
    CALCULATOR("Calculator", Icons.Filled.Calculate),
    HISTORY("History", Icons.Filled.History)
}

/**
 * Two-tab shell. The calculator keeps its own scaffold and toolbar; history is a plain list, so
 * this only owns the bottom bar and the selected tab.
 *
 * About is not a tab: it is a detail page opened from the calculator toolbar, so it takes over the
 * whole body and hides the bottom bar while it is showing.
 */
@Composable
fun LedgerApp(viewModel: TapeViewModel) {
    var tab by rememberSaveable { mutableStateOf(Tab.CALCULATOR) }
    var showAbout by rememberSaveable { mutableStateOf(false) }
    val history by viewModel.history.collectAsStateWithLifecycle()

    if (showAbout) {
        BackHandler { showAbout = false }
        AboutScreen(onBack = { showAbout = false })
        return
    }

    BoxWithConstraints(Modifier.fillMaxSize()) {
        val useRail = maxWidth >= 600.dp
        val compact = !useRail && (maxWidth <= 380.dp || maxHeight < 740.dp)
        val showCalculator = { tab = Tab.CALCULATOR }
        BackHandler(enabled = compact && tab == Tab.HISTORY) { showCalculator() }
        Scaffold(bottomBar = {
            if (!useRail && !compact) {
                NavigationBar(containerColor = MaterialTheme.colorScheme.surface) {
                    Tab.entries.forEach { item ->
                        NavigationBarItem(
                            selected = tab == item,
                            onClick = { tab = item },
                            icon = { Icon(item.icon, contentDescription = null) },
                            label = { Text(item.label) }
                        )
                    }
                }
            }
        }) { padding ->
            Row(Modifier.fillMaxSize().padding(padding)) {
                if (useRail) {
                    NavigationRail(windowInsets = WindowInsets(0, 0, 0, 0)) {
                        Tab.entries.forEach { item ->
                            NavigationRailItem(
                                selected = tab == item,
                                onClick = { tab = item },
                                icon = { Icon(item.icon, contentDescription = null) },
                                label = { Text(item.label) }
                            )
                        }
                    }
                }
                when (tab) {
                    Tab.CALCULATOR -> CalculatorScreen(
                        viewModel = viewModel,
                        compact = compact,
                        onHistory = { tab = Tab.HISTORY },
                        onAbout = { showAbout = true }
                    )
                    Tab.HISTORY -> HistoryScreen(
                        entries = history,
                        onBack = if (compact) showCalculator else null,
                        onOpen = { id ->
                            viewModel.openFromHistory(id)
                            tab = Tab.CALCULATOR
                        },
                        onCombine = { ids, operator ->
                            if (viewModel.combineHistory(ids, operator)) tab = Tab.CALCULATOR
                        },
                        onDelete = viewModel::deleteHistory
                    )
                }
            }
        }
    }
}
