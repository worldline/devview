@file:Suppress(
    "EmptyFunctionBlock",
    "UnusedReceiverParameter",
    "UNUSED_PARAMETER",
    "LongParameterList"
)

package com.worldline.devview.timecapsule

import androidx.compose.foundation.text.input.TextFieldState
import androidx.compose.runtime.Composable
import androidx.compose.ui.unit.Dp
import androidx.navigation3.runtime.EntryProviderScope
import androidx.navigation3.runtime.NavKey
import kotlin.reflect.KProperty1

internal fun clearTimeCapsuleHistory() {}

internal fun EntryProviderScope<NavKey>.registerTimeCapsuleContent(bottomPadding: Dp) {}

@Composable
internal fun <S : Any> TimeCapsuleEffectImpl(
    owner: TimeCapsuleOwner<S>,
    textFields: List<KProperty1<S, TextFieldState>>,
    label: (S) -> String,
    subtitle: String?,
    maxEntries: Int
) {}
