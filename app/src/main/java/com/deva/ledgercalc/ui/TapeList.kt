package com.deva.ledgercalc.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.TextFieldValue
import androidx.compose.runtime.remember
import androidx.compose.ui.ExperimentalComposeUiApi
import androidx.compose.ui.platform.InterceptPlatformTextInput
import kotlinx.coroutines.awaitCancellation
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.deva.ledgercalc.domain.Amounts
import com.deva.ledgercalc.domain.Tape
import com.deva.ledgercalc.domain.displayLines

@OptIn(ExperimentalComposeUiApi::class)
@Composable
fun TapeList(
    tape: Tape, onRowClick: (Long) -> Unit, field: TextFieldValue,
    onFieldChange: (TextFieldValue) -> Unit, compact: Boolean, modifier: Modifier = Modifier
) {
    val lines = remember(tape) { tape.displayLines() }
    val colors = MaterialTheme.colorScheme
    Column(modifier.padding(horizontal = 12.dp, vertical = 6.dp)) {
        if (lines.isEmpty()) {
            Text("Type a number to start the tape.", Modifier.padding(8.dp))
        } else {
            Row(Modifier.fillMaxWidth().padding(8.dp), horizontalArrangement = Arrangement.SpaceBetween) {
                Text("Entry", style = MaterialTheme.typography.labelLarge)
                Text("Running total", style = MaterialTheme.typography.labelLarge)
            }
        }
        lines.forEach { line ->
            val active = line.rowId != null && line.rowId == tape.draft.editingId
            val action = line.rowId?.takeUnless { active }?.let { id ->
                Modifier.clickable(onClickLabel = "Edit row") { onRowClick(id) }
            } ?: Modifier
            Row(
                Modifier.fillMaxWidth().then(action)
                    .background(if (line.status != null) colors.secondaryContainer else colors.surface,
                        RoundedCornerShape(8.dp))
                    .heightIn(min = 48.dp).padding(8.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(Modifier.weight(1f)) {
                    if (active && !tape.draft.isBracketOpen) {
                        val focus = remember(line.rowId) { FocusRequester() }
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            tape.draft.pendingOperator?.let { Text(it.symbol + " ") }
                            // The calculator keypad owns numeric input; tapping the caret must not move it.
                            InterceptPlatformTextInput(interceptor = { _, _ -> awaitCancellation() }) {
                                BasicTextField(
                                    value = field, onValueChange = onFieldChange,
                                    modifier = Modifier.weight(1f).focusRequester(focus)
                                        .semantics { contentDescription = "Edit amount" },
                                    textStyle = MaterialTheme.typography.bodyLarge.copy(color = colors.onSecondaryContainer),
                                    cursorBrush = SolidColor(colors.onSecondaryContainer),
                                    singleLine = true,
                                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal, showKeyboardOnFocus = false)
                                )
                            }
                            if (tape.draft.percent) Text("%")
                        }
                        LaunchedEffect(line.rowId) { focus.requestFocus() }
                    } else {
                        Text(line.entry, style = MaterialTheme.typography.bodyLarge)
                    }
                    line.status?.let { Text(it, style = MaterialTheme.typography.labelSmall) }
                }
                Text(line.total?.let(Amounts::format) ?: "—", Modifier.weight(1f),
                    textAlign = TextAlign.End, style = MaterialTheme.typography.titleMedium)
            }
            HorizontalDivider(color = colors.outline.copy(alpha = 0.35f))
        }
        val pending = tape.draft.pendingOperator?.symbol?.takeIf { !tape.sealed && lines.none { it.status != null } }
        Surface(Modifier.fillMaxWidth().padding(top = 8.dp), shape = RoundedCornerShape(20.dp),
            color = colors.primary, contentColor = colors.onPrimary) {
            Column(Modifier.padding(horizontal = 18.dp, vertical = if (compact) 5.dp else 12.dp)) {
                Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                    Text(if (tape.sealed) "Final total" else "Live total", style = MaterialTheme.typography.labelLarge)
                    pending?.let { Text(it, style = MaterialTheme.typography.labelLarge) }
                }
                Text(if (lines.isEmpty()) "0.00" else lines.last().total?.let(Amounts::format) ?: "—",
                    Modifier.align(Alignment.End).horizontalScroll(rememberScrollState(), reverseScrolling = true),
                    softWrap = false,
                    style = if (compact) MaterialTheme.typography.headlineLarge else MaterialTheme.typography.displayLarge)
            }
        }
    }
}
