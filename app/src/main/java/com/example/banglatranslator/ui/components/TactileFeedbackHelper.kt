package com.example.banglatranslator.ui.components

import android.os.Build
import android.view.HapticFeedbackConstants
import android.view.View
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.platform.LocalView
import com.example.banglatranslator.model.TactileCueProfile

/**
 * Visceral-level tactile haptic controller using Android system View haptics.
 * Respects system Touch Feedback settings and requires zero extra permissions.
 */
class TactileFeedbackController(private val view: View) {
    fun trigger(profile: TactileCueProfile) {
        val constant = when (profile) {
            TactileCueProfile.LIGHT_SELECTION -> HapticFeedbackConstants.CLOCK_TICK
            TactileCueProfile.EXECUTION_CONFIRM -> HapticFeedbackConstants.KEYBOARD_TAP
            TactileCueProfile.OUTCOME_SUCCESS -> {
                if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.R) {
                    HapticFeedbackConstants.CONFIRM
                } else {
                    HapticFeedbackConstants.LONG_PRESS
                }
            }
            TactileCueProfile.GENTLE_CORRECTION -> {
                if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.R) {
                    HapticFeedbackConstants.REJECT
                } else {
                    HapticFeedbackConstants.KEYBOARD_TAP
                }
            }
        }
        runCatching {
            view.performHapticFeedback(constant)
        }
    }
}

@Composable
fun rememberTactileFeedbackController(): TactileFeedbackController {
    val view = LocalView.current
    return remember(view) { TactileFeedbackController(view) }
}
