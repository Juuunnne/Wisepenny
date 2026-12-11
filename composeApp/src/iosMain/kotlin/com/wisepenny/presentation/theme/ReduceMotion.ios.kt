package com.wisepenny.presentation.theme

import androidx.compose.runtime.Composable
import platform.UIKit.UIAccessibilityIsReduceMotionEnabled

/** iOS keeps this on UIAccessibility; it is cheap enough to read per frame. */
@Composable
actual fun reduceMotionEnabled(): Boolean = UIAccessibilityIsReduceMotionEnabled()
