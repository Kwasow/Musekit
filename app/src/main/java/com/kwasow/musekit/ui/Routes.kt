package com.kwasow.musekit.ui

import androidx.annotation.StringRes
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.MusicNote
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material.icons.filled.Timer
import androidx.compose.material.icons.outlined.MusicNote
import androidx.compose.material.icons.outlined.Settings
import androidx.compose.material.icons.outlined.Timer
import com.kwasow.musekit.R
import com.kwasow.musekit.ui.components.RouteIcon
import kotlinx.serialization.Serializable

// ====== Main routes
@Serializable
object Main

@Serializable
object NoteFork

@Serializable
object Metronome

@Serializable
object Settings

enum class TopLevelRoute(
    @StringRes val nameId: Int,
    val icon: RouteIcon,
    val route: Any,
) {
    NOTE_FORK(
        nameId = R.string.tuning,
        icon = RouteIcon.Vector(Icons.Outlined.MusicNote, Icons.Filled.MusicNote),
        route = NoteFork,
    ),
    METRONOME(
        nameId = R.string.metronome,
        icon = RouteIcon.Vector(Icons.Outlined.Timer, Icons.Filled.Timer),
        route = Metronome,
    ),
    SETTINGS(
        nameId = R.string.settings,
        icon = RouteIcon.Vector(Icons.Outlined.Settings, Icons.Filled.Settings),
        route = Settings,
    ),
    ;

    @StringRes
    operator fun component1(): Int = nameId

    operator fun component2(): RouteIcon = icon

    operator fun component3(): Any = route
}

// ====== Subroutes
@Serializable
object Worklog
