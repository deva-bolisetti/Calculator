package com.deva.ledgercalc.ui

import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.material3.NavigationRail
import androidx.compose.material3.NavigationRailItem
import androidx.compose.ui.unit.dp
import androidx.activity.compose.BackHandler
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Calculate
import androidx.compose.material.icons.filled.History
import androidx.compose.material3.Icon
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

/** Phones open History from the toolbar. Large windows use a navigation rail. */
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
        val useRail = minOf(maxWidth, maxHeight) >= 600.dp
        val compact = !useRail && (maxWidth <= 380.dp || maxHeight < 740.dp)
        val showHistory = { tab = Tab.HISTORY }
        val showCalculator = { tab = Tab.CALCULATOR }
        BackHandler(enabled = !useRail && tab == Tab.HISTORY) { showCalculator() }
        Scaffold { padding ->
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
                        onHistory = if (useRail) null else showHistory,
                        onAbout = { showAbout = true }
                    )
                    Tab.HISTORY -> HistoryScreen(
                        entries = history,
                        onBack = if (!useRail) showCalculator else null,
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
