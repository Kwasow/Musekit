package com.kwasow.musekit.ui.components

import androidx.annotation.DrawableRes
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.painter.Painter
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.graphics.vector.rememberVectorPainter
import androidx.compose.ui.res.painterResource

sealed interface RouteIcon {
    data class Vector(
        val outlined: ImageVector,
        val filled: ImageVector?,
    ) : RouteIcon

    data class Drawable(
        @DrawableRes val outlined: Int,
        @DrawableRes val filled: Int?,
    ) : RouteIcon

    @Composable
    fun outlinedPainter(): Painter =
        when (this) {
            is Vector -> rememberVectorPainter(outlined)
            is Drawable -> painterResource(outlined)
        }

    @Composable
    fun filledPainter(): Painter =
        when (this) {
            is Vector -> filled?.let { rememberVectorPainter(it) } ?: outlinedPainter()
            is Drawable -> filled?.let { painterResource(it) } ?: outlinedPainter()
        }
}
