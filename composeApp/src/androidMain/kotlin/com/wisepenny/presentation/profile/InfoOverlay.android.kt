package com.wisepenny.presentation.profile

import androidx.compose.material3.AlertDialog
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import com.wisepenny.presentation.theme.WisepennyColors

@Composable
actual fun InfoOverlay(title: String, body: String, onDismiss: () -> Unit) {
    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = WisepennyColors.SurfaceElevated,
        title = {
            Text(
                text = title,
                style = MaterialTheme.typography.titleMedium,
                color = WisepennyColors.TextPrimary,
                modifier = Modifier.semantics { heading() },
            )
        },
        text = {
            // The RGPD body is long: an AlertDialog's text slot does not scroll on
            // its own, so at a large system font size the end was simply cut off.
            Text(
                text = body,
                style = MaterialTheme.typography.bodyMedium,
                color = WisepennyColors.TextSecondary,
                modifier = Modifier.verticalScroll(rememberScrollState()),
            )
        },
        confirmButton = {
            TextButton(onClick = onDismiss) {
                Text(text = "Fermer", color = WisepennyColors.AccentMint)
            }
        },
    )
}
