package com.example.braindump.ui.theme

import androidx.compose.runtime.Composable
import androidx.compose.runtime.ReadOnlyComposable

val Background     @Composable @ReadOnlyComposable get() = LocalAppColors.current.background
val Surface        @Composable @ReadOnlyComposable get() = LocalAppColors.current.surface
val SurfaceSecondary @Composable @ReadOnlyComposable get() = LocalAppColors.current.surfaceSecondary
val SurfaceElevated  @Composable @ReadOnlyComposable get() = LocalAppColors.current.surfaceElevated
val TextPrimary    @Composable @ReadOnlyComposable get() = LocalAppColors.current.textPrimary
val TextSecondary  @Composable @ReadOnlyComposable get() = LocalAppColors.current.textSecondary
val TextTertiary   @Composable @ReadOnlyComposable get() = LocalAppColors.current.textTertiary
val Border         @Composable @ReadOnlyComposable get() = LocalAppColors.current.border
val Divider        @Composable @ReadOnlyComposable get() = LocalAppColors.current.divider
val Danger         @Composable @ReadOnlyComposable get() = LocalAppColors.current.danger
