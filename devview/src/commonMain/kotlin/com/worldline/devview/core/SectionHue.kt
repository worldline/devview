package com.worldline.devview.core

internal val Section.hue: Float
    get() = when (this) {
        Section.SETTINGS -> 235f
        Section.FEATURES -> 265f
        Section.NETWORK -> 215f
        Section.LOGGING -> 175f
        Section.CUSTOM -> 35f
    }
