package com.wisepenny.presentation.goal

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.sizeIn
import androidx.compose.foundation.selection.selectable
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import com.wisepenny.domain.model.SavingsCadence
import com.wisepenny.presentation.theme.Spacing
import com.wisepenny.presentation.theme.WisepennyColors
import com.wisepenny.presentation.theme.WisepennyShapes

/**
 * Amount-entry dialog for "Ajouter à l'objectif".
 *
 * Android: a centered [androidx.compose.material3.AlertDialog].
 * iOS: a [androidx.compose.material3.ModalBottomSheet] sliding up from the
 * bottom, matching the platform's native sheet convention.
 */
@Composable
expect fun AmountDialog(
    title: String,
    confirmLabel: String,
    onConfirm: (Long) -> Unit,
    onDismiss: () -> Unit,
)

/**
 * Amount + cadence dialog for "Programmer une auto-épargne".
 *
 * Android: a centered [androidx.compose.material3.AlertDialog].
 * iOS: a [androidx.compose.material3.ModalBottomSheet] sliding up from the
 * bottom, matching the platform's native sheet convention.
 */
@Composable
expect fun AutoSaveDialog(
    onConfirm: (Long, SavingsCadence) -> Unit,
    onDismiss: () -> Unit,
)

/** Nine digits: the largest amount that cannot overflow when turned into cents. */
private const val MAX_AMOUNT_DIGITS = 9

/**
 * The confirm button next to this field is disabled until the amount is valid,
 * and used to say nothing about why — a screen reader announced only
 * "Ajouter, désactivé". [supportingText] names the missing piece instead.
 *
 * The digit cap is a correctness guard, not a cosmetic one. Both dialogs on
 * both platforms turn this text into cents with `toLongOrNull()?.times(100)`,
 * and Kotlin's `times` wraps silently on overflow. A 17-digit entry such as
 * 10000000000000000 parses fine and wraps to a *positive* 1000000000000000000
 * cents, so the confirm button stayed enabled and that value went straight to
 * `onAddManual` and into the goal. Capping the single entry point bounds the
 * parse, the ×100 and the hint together.
 */
@Composable
internal fun AmountTextField(
    text: String,
    onValueChange: (String) -> Unit,
    focusRequester: FocusRequester,
    modifier: Modifier = Modifier,
) {
    val amount = text.toLongOrNull()
    val hint = when {
        text.isEmpty() -> "Saisis un montant pour continuer."
        amount == null || amount <= 0L -> "Le montant doit être supérieur à 0."
        else -> null
    }
    OutlinedTextField(
        value = text,
        onValueChange = { onValueChange(it.filter { c -> c.isDigit() }.take(MAX_AMOUNT_DIGITS)) },
        label = { Text("Montant en €") },
        singleLine = true,
        isError = text.isNotEmpty() && hint != null,
        supportingText = hint?.let { message -> { Text(message) } },
        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
        modifier = modifier.focusRequester(focusRequester),
    )
}

@Composable
internal fun CadenceRow(cadence: SavingsCadence, onCadenceChange: (SavingsCadence) -> Unit) {
    Row(horizontalArrangement = Arrangement.spacedBy(Spacing.sm)) {
        CadenceChip("Par semaine", cadence == SavingsCadence.WEEKLY) {
            onCadenceChange(SavingsCadence.WEEKLY)
        }
        CadenceChip("Par mois", cadence == SavingsCadence.MONTHLY) {
            onCadenceChange(SavingsCadence.MONTHLY)
        }
    }
}

/**
 * Was a [androidx.compose.material3.Button] when selected and an
 * [androidx.compose.material3.OutlinedButton] when not — a difference a screen
 * reader cannot see, so the chosen cadence was unreadable. `selectable` with a
 * RadioButton role states it, and the pair now share one shape and one target
 * size (Material's button default is 40dp, under the 48dp floor).
 */
@Composable
private fun CadenceChip(label: String, selected: Boolean, onClick: () -> Unit) {
    Box(
        modifier = Modifier
            .clip(WisepennyShapes.extraSmall)
            .then(
                if (selected) Modifier.background(WisepennyColors.AccentMint)
                // TextTertiary, not BorderSubtle: on this surface BorderSubtle is
                // 1.17:1 and the unselected chip had no visible outline.
                else Modifier.border(1.5.dp, WisepennyColors.TextTertiary, WisepennyShapes.extraSmall)
            )
            .selectable(selected = selected, onClick = onClick, role = Role.RadioButton)
            .sizeIn(minWidth = 48.dp, minHeight = 48.dp)
            .padding(horizontal = Spacing.md, vertical = Spacing.sm),
        contentAlignment = Alignment.Center,
    ) {
        Text(
            text = label,
            style = MaterialTheme.typography.labelSmall,
            color = if (selected) WisepennyColors.TextOnLight else WisepennyColors.TextSecondary,
            fontWeight = FontWeight.Bold,
        )
    }
}
