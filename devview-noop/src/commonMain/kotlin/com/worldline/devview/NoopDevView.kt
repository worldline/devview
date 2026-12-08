@file:Suppress(
    "EmptyFunctionBlock",
    "ComposableParamOrder",
    "ModifierWithoutDefault",
    "LongParameterList",
    "UNUSED_PARAMETER"
)

package com.worldline.devview

import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import com.worldline.devview.core.Module
import kotlinx.collections.immutable.ImmutableList

@Composable
internal fun DevViewHost(
    devViewIsOpen: Boolean,
    closeDevView: () -> Unit,
    modules: ImmutableList<Module>,
    modifier: Modifier
) {}
