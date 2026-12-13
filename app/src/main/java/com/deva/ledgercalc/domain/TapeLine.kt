package com.deva.ledgercalc.domain

import java.math.BigDecimal

data class TapeLine(
    val entry: String,
    val total: BigDecimal?,
    val rowId: Long?,
    val status: String? = null
)

/** Projects a draft onto the committed rows without saving it or changing history. */
fun Tape.displayLines(): List<TapeLine> {
    val editing = rows.indexOfFirst { it.id == draft.editingId }
    val typing = draft.hasAmount || draft.isBracketOpen || draft.isEditing
    val projected = if (typing && draft.hasAmount && !draft.isBracketOpen) {
        TapeEngine.equals(this).takeIf { it.error == null }?.rows
    } else null
    val source = projected ?: rows
    val active = if (editing >= 0) editing else rows.size
    val count = rows.size + if (typing && editing < 0) 1 else 0
    var subtotal: BigDecimal? = BigDecimal.ZERO
    return List(count) { index ->
        val isDraft = typing && index == active
        val row = source.getOrNull(index)
        subtotal = when {
            row == null || (isDraft && projected == null) -> null
            index == 0 -> row.amount
            else -> subtotal?.let { Tape.applyOperator(it, row.operator, row.amount) }
        }
        val operand = if (isDraft) {
            draft.bracketText ?: (draft.digits + if (draft.percent) "%" else "")
        } else {
            requireNotNull(row)
            row.expression ?: Amounts.formatOperand(row.amount)
        }
        val operator = if (isDraft) draft.pendingOperator ?: row?.operator else row?.operator
        val entry = listOfNotNull(operator?.symbol, operand.takeIf { it.isNotEmpty() }).joinToString(" ")
        TapeLine(entry, subtotal, rows.getOrNull(index)?.id,
            if (!isDraft) null else if (editing >= 0) "Editing" else "Typing")
    }
}
