package com.marinedose.app.ui

import com.marinedose.api.MarineDoseFirmwareLimits
import java.util.Locale

internal fun doseMinLabel(): String =
    MarineDoseFirmwareLimits.MIN_ML.toDoseLimitLabel()

internal fun doseMaxLabel(): String =
    MarineDoseFirmwareLimits.MAX_ML.toDoseLimitLabel()

private fun Double.toDoseLimitLabel(): String =
    String.format(Locale.US, "%.1f", this).trimTrailingZeros()

private fun String.trimTrailingZeros(): String =
    if (contains('.')) trimEnd('0').trimEnd('.') else this
