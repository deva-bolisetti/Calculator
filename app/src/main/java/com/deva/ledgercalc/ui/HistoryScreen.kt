package com.deva.ledgercalc.ui

import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.rememberScrollState
import androidx.activity.compose.BackHandler
import androidx.compose.runtime.getValue
import androidx.compose.runtime.setValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.material3.Button
import androidx.compose.material3.TextButton
import androidx.compose.material3.FilterChip
import com.deva.ledgercalc.domain.Operator
import com.deva.ledgercalc.domain.Tape
import androidx.compose.foundation.clickable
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
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.GridItemSpan
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.DeleteOutline
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.deva.ledgercalc.domain.Amounts
import com.deva.ledgercalc.domain.HistoryEntry
import java.text.DateFormat
import java.util.Date

/**
 * Past calculations, newest first. Each row is a summary that can be reopened on the calculator,
 * because the point of the tape is re-checking figures and that usually happens later, not now.
 */
@Composable
fun HistoryScreen(
    entries: List<HistoryEntry>,
    onBack: (() -> Unit)?,
    onOpen: (Long) -> Unit,
    onDelete: (Long) -> Unit,
    onCombine: (List<Long>, Operator) -> Unit,
    modifier: Modifier = Modifier
) {


    var selecting by rememberSaveable { mutableStateOf(false) }
    var ids by rememberSaveable { mutableStateOf(longArrayOf()) }
    var operator by rememberSaveable { mutableStateOf(Operator.PLUS) }
    BackHandler(enabled = selecting) { selecting = false }
    Column(modifier.fillMaxSize().padding(horizontal = 16.dp)) {
        Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween) {
            if (onBack != null) {
                IconButton(onClick = onBack) {
                    Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Calculator")
                }
            }
            Text("History", Modifier.weight(1f), style = MaterialTheme.typography.titleLarge)
            TextButton(enabled = selecting || entries.size >= 2, onClick = {
                selecting = !selecting
                ids = longArrayOf()
                operator = Operator.PLUS
            }) { Text(if (selecting) "Cancel" else "Select results") }
        }
        if (entries.isEmpty()) {
            EmptyHistory()
            return@Column
        }
        LazyVerticalGrid(
            columns = GridCells.Adaptive(292.dp),
            horizontalArrangement = Arrangement.spacedBy(12.dp),
            modifier = Modifier.weight(1f),
            contentPadding = PaddingValues(vertical = 8.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            items(entries, key = { it.id }) { entry ->
                if (selecting) {
                    val order = ids.indexOf(entry.id)
                    FilterChip(
                        selected = order >= 0,
                        onClick = {
                            ids = if (order < 0) ids + entry.id else ids.filterNot { it == entry.id }.toLongArray()
                        },
                        label = {
                            Column(Modifier.padding(vertical = 6.dp)) {
                                Text(Amounts.format(entry.total), style = MaterialTheme.typography.titleLarge)
                                Text(formatTimestamp(entry.savedAt), style = MaterialTheme.typography.labelMedium)
                            }
                        },
                        leadingIcon = if (order < 0) null else ({ Text((order + 1).toString()) })
                    )
                } else {
                    HistoryCard(entry, onOpen = { onOpen(entry.id) }, onDelete = { onDelete(entry.id) })
                }
            }
        }
        if (selecting) {
            val byId = entries.associateBy { it.id }
            val selected = ids.toList().mapNotNull(byId::get)
            if (selected.size < 2) {
                Text(if (selected.isEmpty()) "Select the first result" else "Select another result",
                    Modifier.padding(vertical = 12.dp))
            } else {
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    FilterChip(operator == Operator.PLUS, { operator = Operator.PLUS }, { Text("Add") })
                    FilterChip(operator == Operator.MINUS, { operator = Operator.MINUS }, { Text("Subtract") })
                    if (operator == Operator.MINUS) {
                        TextButton(onClick = { ids = ids.reversedArray() }) { Text(if (ids.size == 2) "Swap order" else "Reverse order") }
                    }
                }
                val operands = selected.map { it.displayedTotal }
                val result = operands.reduce { sum, number -> Tape.applyOperator(sum, operator, number) }
                Text(operands.joinToString(" ${operator.symbol} ", postfix = " = ${Amounts.format(result)}") { Amounts.format(it) },
                    modifier = Modifier.horizontalScroll(rememberScrollState(), reverseScrolling = true),
                    softWrap = false, style = MaterialTheme.typography.titleMedium)
                Button(onClick = { onCombine(ids.toList(), operator) },
                    modifier = Modifier.fillMaxWidth().padding(vertical = 8.dp)) { Text("Save as new tape") }
            }
        }
    }
}

@Composable
private fun HistoryCard(entry: HistoryEntry, onOpen: () -> Unit, onDelete: () -> Unit) {
    Surface(
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onOpen),
        shape = RoundedCornerShape(20.dp),
        color = MaterialTheme.colorScheme.surfaceVariant
    ) {
        Column(modifier = Modifier.padding(horizontal = 14.dp, vertical = 12.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Text(
                    text = formatTimestamp(entry.savedAt),
                    style = MaterialTheme.typography.labelMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                Spacer(Modifier.weight(1f))
                Text(
                    text = "${entry.rowCount} ${if (entry.rowCount == 1) "row" else "rows"}",
                    style = MaterialTheme.typography.labelMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                Spacer(Modifier.width(4.dp))
                IconButton(onClick = onDelete) {
                    Icon(
                        imageVector = Icons.Filled.DeleteOutline,
                        contentDescription = "Delete entry",
                        tint = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }

            Spacer(Modifier.height(6.dp))
            Text(
                text = Amounts.format(entry.total),
                style = MaterialTheme.typography.headlineLarge,
                fontWeight = FontWeight.SemiBold,
                color = if (entry.total.signum() < 0) {
                    MaterialTheme.colorScheme.error
                } else {
                    MaterialTheme.colorScheme.onSurface
                }
            )

            Spacer(Modifier.height(8.dp))
            HorizontalDivider(color = MaterialTheme.colorScheme.outline)
            Spacer(Modifier.height(8.dp))

            // A three-row preview is enough to recognise the calculation without opening it.
            entry.rows.take(3).forEachIndexed { index, row ->
                val gutter = if (index == 0) {
                    if (row.amount.signum() < 0) "−" else " "
                } else {
                    row.operator?.symbol ?: "+"
                }
                Row(modifier = Modifier.fillMaxWidth()) {
                    Text(
                        text = gutter,
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        modifier = Modifier.width(20.dp)
                    )
                    Text(
                        text = Amounts.formatOperand(if (index == 0) row.amount.abs() else row.amount),
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                    if (row.expression != null) {
                        Spacer(Modifier.width(8.dp))
                        Text(
                            text = row.expression,
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.secondary
                        )
                    }
                }
            }
            if (entry.rowCount > 3) {
                Text(
                    text = "+${entry.rowCount - 3} more",
                    style = MaterialTheme.typography.labelMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }
    }
}

@Composable
private fun EmptyHistory(modifier: Modifier = Modifier) {
    Box(modifier = modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
        Column(horizontalAlignment = Alignment.CenterHorizontally) {
            Text(
                text = "No saved calculations yet",
                style = MaterialTheme.typography.titleLarge,
                color = MaterialTheme.colorScheme.onSurface
            )
            Spacer(Modifier.height(6.dp))
            Text(
                text = "Press = on a tape and it will appear here.",
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
    }
}

private fun formatTimestamp(millis: Long): String =
    DateFormat.getDateTimeInstance(DateFormat.MEDIUM, DateFormat.SHORT).format(Date(millis))
