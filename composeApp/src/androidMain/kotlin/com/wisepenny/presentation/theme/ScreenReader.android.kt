package com.wisepenny.presentation.theme

import android.content.Context
import android.view.accessibility.AccessibilityManager
import androidx.compose.runtime.Composable
import androidx.compose.ui.platform.LocalContext

/**
 * Touch exploration is what TalkBack (and similar readers) turn on; plain
 * `isEnabled` would also be true for services like password managers.
 */
@Composable
actual fun screenReaderEnabled(): Boolean {
    val manager = LocalContext.current.getSystemService(Context.ACCESSIBILITY_SERVICE) as? AccessibilityManager
    return manager?.isTouchExplorationEnabled == true
}
