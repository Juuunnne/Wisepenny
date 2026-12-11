package com.wisepenny.presentation.theme

import android.provider.Settings
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.platform.LocalContext

/**
 * Android exposes the setting as an animator duration scale; 0 means
 * "Supprimer les animations" is on. Read once per composition — the
 * platform restarts activities when the setting changes.
 */
@Composable
actual fun reduceMotionEnabled(): Boolean {
    val resolver = LocalContext.current.contentResolver
    return remember(resolver) {
        Settings.Global.getFloat(resolver, Settings.Global.ANIMATOR_DURATION_SCALE, 1f) == 0f
    }
}
