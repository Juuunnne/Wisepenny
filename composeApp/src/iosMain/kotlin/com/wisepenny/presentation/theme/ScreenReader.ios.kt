package com.wisepenny.presentation.theme

import androidx.compose.runtime.Composable
import platform.UIKit.UIAccessibilityIsVoiceOverRunning

@Composable
actual fun screenReaderEnabled(): Boolean = UIAccessibilityIsVoiceOverRunning()
