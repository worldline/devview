package com.worldline.devview.utils

import kotlin.experimental.ExperimentalNativeApi
import kotlin.native.Platform

@OptIn(ExperimentalNativeApi::class)
internal actual fun detectDebuggable(): Boolean = Platform.isDebugBinary
