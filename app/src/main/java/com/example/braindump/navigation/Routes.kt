package com.example.braindump.navigation

import androidx.navigation.NavType
import androidx.navigation.navArgument

/**
 * Rotas tipadas do app. Cada subclasse expõe `path` (template para o NavHost)
 * + (quando aplicável) builders type-safe pra construir a URL com argumentos.
 *
 * Antes desta consolidação, strings hardcoded estavam espalhadas em chamadas
 * `navController.navigate("editor?noteId=...")` por todo o NavGraph — qualquer
 * mudança de rota exigia editar 2+ pontos textualmente.
 */
sealed class Route(val path: String) {

    object Splash         : Route("splash")
    object Onboarding     : Route("onboarding")
    object ModeSelection  : Route("mode_selection")
    object LocalSetup     : Route("local_setup")
    object LocalUnlock    : Route("local_unlock")
    object Login          : Route("login")
    object Register       : Route("register")
    object Dump           : Route("dump")
    object CanvasList     : Route("canvas_list")
    object Graph          : Route("graph")
    object Search         : Route("search")
    object Organized      : Route("organized")
    object Recordings     : Route("recordings")
    object Stats          : Route("stats")
    object SharedList     : Route("shared_list")
    object Panic          : Route("panic")
    object Trash          : Route("trash")
    object Settings       : Route("settings")
    object Folders        : Route("folders")
    object Paywall        : Route("paywall")
    object Reminders      : Route("reminders")

    object Canvas : Route("canvas/{canvasId}") {
        const val ARG_CANVAS_ID = "canvasId"
        val arguments = listOf(
            navArgument(ARG_CANVAS_ID) { type = NavType.StringType; defaultValue = "default" }
        )
        fun build(canvasId: String) = "canvas/$canvasId"
    }

    object Editor : Route("editor?folderId={folderId}&noteId={noteId}&noteType={noteType}") {
        const val ARG_FOLDER_ID = "folderId"
        const val ARG_NOTE_ID   = "noteId"
        const val ARG_NOTE_TYPE = "noteType"
        val arguments = listOf(
            navArgument(ARG_FOLDER_ID) { type = NavType.StringType; nullable = true; defaultValue = null },
            navArgument(ARG_NOTE_ID)   { type = NavType.StringType; nullable = true; defaultValue = null },
            navArgument(ARG_NOTE_TYPE) { type = NavType.StringType; nullable = true; defaultValue = "dump" }
        )

        fun build(
            folderId: String? = null,
            noteId:   String? = null,
            noteType: String? = null
        ): String = buildString {
            append("editor")
            val parts = mutableListOf<String>()
            folderId?.let { parts += "folderId=$it" }
            noteId?.let   { parts += "noteId=$it" }
            noteType?.let { parts += "noteType=$it" }
            if (parts.isNotEmpty()) append('?').append(parts.joinToString("&"))
        }
    }
}
