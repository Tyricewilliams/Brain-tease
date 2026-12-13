package com.example.braintease.model

import androidx.annotation.DrawableRes
import androidx.annotation.StringRes

data class Picture(
    @StringRes val nameRes: Int,
    @DrawableRes val imageRes: Int
)
