package com.worldline.devview.core

import androidx.compose.runtime.Composable
import kotlinx.collections.immutable.ImmutableList
import kotlinx.collections.immutable.persistentListOf

@Suppress("UNUSED_PARAMETER")
internal fun buildModulesImpl(block: ModuleRegistry.() -> Unit): ImmutableList<Module> =
    persistentListOf()

@Suppress("UNUSED_PARAMETER")
@Composable
internal fun rememberModulesImpl(block: ModuleRegistry.() -> Unit): ImmutableList<Module> =
    persistentListOf()
