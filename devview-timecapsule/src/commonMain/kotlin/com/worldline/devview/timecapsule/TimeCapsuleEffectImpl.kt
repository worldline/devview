package com.worldline.devview.timecapsule

import androidx.compose.foundation.text.input.TextFieldState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.remember
import com.worldline.devview.utils.DevViewGate
import kotlin.reflect.KProperty1

/**
 * Implementation of [TimeCapsuleEffect]; the public facade delegates here.
 *
 * Does nothing when [DevViewGate.isEnabled] is `false`.
 */
@Composable
internal fun <S : Any> TimeCapsuleEffectImpl(
    owner: TimeCapsuleOwner<S>,
    textFields: List<KProperty1<S, TextFieldState>>,
    label: (S) -> String,
    subtitle: String?,
    maxEntries: Int
) {
    // The gate is constant for the process, so this early return never changes between recompositions.
    if (!DevViewGate.isEnabled) return

    val fields = textFields.toList()
    val capsule = remember(key1 = owner, key2 = fields) {
        ScreenCapsule(
            owner = owner,
            label = label,
            maxEntries = maxEntries,
            subtitleOverride = subtitle,
            textFields = fields
        )
    }

    DisposableEffect(key1 = capsule) {
        TimeCapsule.register(capsule = capsule)
        onDispose { TimeCapsule.unregister(capsule = capsule) }
    }

    LaunchedEffect(key1 = capsule) {
        capsule.collectStates()
    }
}
