package com.example.braintease.model

enum class BoxColor {
    WHITE, RED, GREEN, YELLOW, BLUE;

    /** The color after this one when tapped. White only appears before the first tap. */
    fun next(): BoxColor = if (this == BLUE) RED else entries[ordinal + 1]
}
