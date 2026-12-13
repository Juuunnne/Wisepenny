package com.wisepenny.presentation.theme

import androidx.compose.runtime.Composable

/**
 * Whether a screen reader is driving the device: TalkBack on Android,
 * VoiceOver on iOS.
 *
 * Used to skip auto-focusing a text field when a dialog opens. Without a
 * reader, jumping straight into the field saves a tap. With one, it moves
 * the reader past the dialog title, so the user doesn't hear which dialog
 * opened.
 */
@Composable
expect fun screenReaderEnabled(): Boolean
