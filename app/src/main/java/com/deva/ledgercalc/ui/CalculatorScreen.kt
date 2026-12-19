package com.deva.ledgercalc.ui

import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.widthIn
import androidx.compose.ui.Alignment
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.Undo
import androidx.compose.material.icons.filled.History
import androidx.compose.material.icons.filled.MoreVert
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.runtime.withFrameNanos
import androidx.compose.ui.text.TextRange
import androidx.compose.ui.text.input.TextFieldValue
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.deva.ledgercalc.data.ExportManager
import kotlinx.coroutines.launch

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun CalculatorScreen(viewModel: TapeViewModel, compact: Boolean, onHistory: (() -> Unit)?, onAbout: () -> Unit) {
    val tape by viewModel.tape.collectAsStateWithLifecycle()
    val context = LocalContext.current
    val snackbar = remember { SnackbarHostState() }
    val scope = rememberCoroutineScope()
    var confirmClear by remember { mutableStateOf(false) }
    var menuOpen by remember { mutableStateOf(false) }
    val scrollState = rememberScrollState()

    val draft = tape.draft
    val text = tape.preview
    var selection by rememberSaveable(draft.editingId, stateSaver = TextFieldValue.Saver) {
        mutableStateOf(TextFieldValue(text, TextRange(text.length)))
    }
    val field = if (selection.text == text) selection else TextFieldValue(text, TextRange(text.length))
    val insideGroup = draft.isEditing && text.startsWith('(') && field.selection.min < text.length
    val editHere = draft.isEditing && (!draft.isBracketOpen || insideGroup)
    fun changeField(next: TextFieldValue) {
        if (next.text != field.text && !viewModel.changeEditedText(next.text)) return
        selection = next
    }
    fun editAtCursor(insert: String) {
        val start = field.selection.min
        val end = field.selection.max
        val from = if (insert.isEmpty() && start == end) (start - 1).coerceAtLeast(0) else start
        val text = field.text.replaceRange(from, end, insert)
        changeField(TextFieldValue(text, TextRange(from + insert.length)))
    }

    // The newest row and the total are the whole point of the tape, so keep them in view. Waiting
    // a frame lets layout settle first, otherwise maxValue is the previous, shorter value.
    LaunchedEffect(tape.rows.size, tape.preview) {
        if (draft.isEditing) return@LaunchedEffect
        withFrameNanos { }
        scrollState.animateScrollTo(scrollState.maxValue)
    }

    // The tab shell owns the outer layout, so this screen is a plain column with its own toolbar
    // rather than a nested Scaffold, which would apply the system insets twice.
    Column(modifier = Modifier.fillMaxSize()) {
        TopAppBar(
            windowInsets = WindowInsets(0, 0, 0, 0),
            title = { Text("LedgerCalc", style = MaterialTheme.typography.titleLarge) },
            colors = TopAppBarDefaults.topAppBarColors(
                containerColor = MaterialTheme.colorScheme.background
            ),
            actions = {
                if (onHistory != null) {
                    IconButton(onClick = onHistory) {
                        Icon(Icons.Filled.History, contentDescription = "History")
                    }
                }
                IconButton(
                    onClick = { viewModel.undo() },
                    enabled = tape.rows.isNotEmpty() || tape.draft.hasAmount || tape.archived != null
                ) {
                    Icon(Icons.AutoMirrored.Filled.Undo, contentDescription = "Undo")
                }
                androidx.compose.foundation.layout.Box {
                    IconButton(onClick = { menuOpen = true }) {
                        Icon(Icons.Filled.MoreVert, contentDescription = "More options")
                    }
                    DropdownMenu(expanded = menuOpen, onDismissRequest = { menuOpen = false }) {
                        DropdownMenuItem(text = { Text("Share as text") }, enabled = tape.rows.isNotEmpty(),
                            onClick = { menuOpen = false; ExportManager.shareText(context, tape) })
                        DropdownMenuItem(text = { Text("Share as PDF") }, enabled = tape.rows.isNotEmpty(),
                            onClick = { menuOpen = false; ExportManager.sharePdf(context, tape) })
                        DropdownMenuItem(text = { Text("About") }, onClick = { menuOpen = false; onAbout() })
                    }
                }
            }
        )

        SnackbarHost(hostState = snackbar)

        BoxWithConstraints(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
            val wide = maxWidth >= 600.dp
            val short = maxHeight < (if (compact) 410.dp else 510.dp)
            val tapePane: @Composable (Modifier) -> Unit = { pane ->
                Column(pane.verticalScroll(scrollState), verticalArrangement = Arrangement.Bottom) {
                    TapeList(tape, viewModel::editRow, field, ::changeField, compact, Modifier.fillMaxWidth())
                    tape.error?.let {
                        Text(it, Modifier.padding(horizontal = 20.dp, vertical = 6.dp),
                            color = MaterialTheme.colorScheme.error)
                    }
                }
            }
            val keys: @Composable () -> Unit = {
                Keypad(
                    compact = compact,
                    onDigit = { if (editHere) editAtCursor(it.toString()) else viewModel.digit(it) },
                    onDecimal = { if (editHere) editAtCursor(".") else viewModel.decimal() },
                    onOperator = { if (insideGroup) editAtCursor(it.symbol) else viewModel.operator(it) },
                    onEquals = viewModel::equals,
                    onPercent = viewModel::percent,
                    onOpenBracket = { if (insideGroup) editAtCursor("(") else viewModel.openBracket() },
                    onCloseBracket = { if (insideGroup) editAtCursor(")") else viewModel.closeBracket() },
                    onBackspace = { if (editHere) editAtCursor("") else viewModel.backspace() },
                    onClear = { confirmClear = true },
                    clearEnabled = tape.rows.isNotEmpty()
                )
            }
            if (wide) {
                Row(Modifier.widthIn(max = 1120.dp).fillMaxSize(),
                    verticalAlignment = Alignment.CenterVertically) {
                    tapePane(Modifier.weight(1f))
                    Column(Modifier.weight(1f).verticalScroll(rememberScrollState())) { keys() }
                }
            } else if (short) {
                Column(Modifier.fillMaxSize().verticalScroll(rememberScrollState())) {
                    tapePane(Modifier.fillMaxWidth().height(220.dp))
                    keys()
                }
            } else {
                Column(Modifier.fillMaxSize()) {
                    tapePane(Modifier.weight(1f).fillMaxWidth())
                    keys()
                }
            }
        }
    }

    if (confirmClear) {
        AlertDialog(
            onDismissRequest = { confirmClear = false },
            title = { Text("Clear the tape?") },
            text = { Text("Every row will be removed. You can undo this once with the undo button.") },
            confirmButton = {
                TextButton(onClick = {
                    viewModel.clear()
                    confirmClear = false
                    scope.launch { snackbar.showSnackbar("Tape cleared") }
                }) { Text("Clear") }
            },
            dismissButton = {
                TextButton(onClick = { confirmClear = false }) { Text("Cancel") }
            }
        )
    }
}
