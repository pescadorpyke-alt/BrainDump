package com.example.braindump.navigation

import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.rememberCoroutineScope
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.navigation.NavHostController
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import kotlinx.coroutines.launch
import com.example.braindump.data.local.CryptoManager
import com.example.braindump.ui.auth.AuthViewModel
import com.example.braindump.ui.auth.LocalSetupScreen
import com.example.braindump.ui.auth.LocalUnlockScreen
import com.example.braindump.ui.auth.LoginScreen
import com.example.braindump.ui.auth.ModeSelectionScreen
import com.example.braindump.ui.auth.RegisterScreen
import com.example.braindump.ui.canvas.CanvasListScreen
import com.example.braindump.ui.canvas.CanvasScreen
import com.example.braindump.ui.dump.DumpScreen
import com.example.braindump.ui.editor.NoteEditorScreen
import com.example.braindump.ui.folders.FolderScreen
import com.example.braindump.ui.graph.GraphScreen
import com.example.braindump.ui.onboarding.OnboardingScreen
import com.example.braindump.ui.onboarding.OnboardingViewModel
import com.example.braindump.ui.organized.OrganizedScreen
import com.example.braindump.ui.paywall.PaywallScreen
import com.example.braindump.ui.recordings.RecordingsScreen
import com.example.braindump.ui.reminders.RemindersScreen
import com.example.braindump.ui.search.GlobalSearchScreen
import com.example.braindump.ui.security.PanicSettingsScreen
import com.example.braindump.ui.settings.SettingsScreen
import com.example.braindump.ui.shared.SharedListScreen
import com.example.braindump.ui.splash.SplashScreen
import com.example.braindump.ui.stats.StatsScreen
import com.example.braindump.ui.trash.TrashScreen

@Composable
fun BraindumpNavGraph(
    cryptoManager: CryptoManager,
    navController: NavHostController = rememberNavController()
) {
    val scope          = rememberCoroutineScope()
    val authViewModel: AuthViewModel = hiltViewModel()
    val currentUser by authViewModel.currentUser.collectAsStateWithLifecycle()

    val onboardingViewModel: OnboardingViewModel = hiltViewModel()
    val onboardingDone by onboardingViewModel.onboardingDone.collectAsStateWithLifecycle()

    fun postLaunchDestination(): String = when {
        !onboardingDone                          -> Route.Onboarding.path
        cryptoManager.isFirstLaunch()            -> Route.ModeSelection.path
        cryptoManager.getAuthMode() == "local"   -> Route.LocalUnlock.path
        currentUser != null                      -> Route.Dump.path
        else                                     -> Route.Login.path
    }

    NavHost(navController = navController, startDestination = Route.Splash.path) {

        composable(Route.Splash.path) {
            SplashScreen(
                onNavigateToDump = {
                    navController.navigate(postLaunchDestination()) {
                        popUpTo(Route.Splash.path) { inclusive = true }
                    }
                }
            )
        }

        composable(Route.Onboarding.path) {
            OnboardingScreen(
                onFinish = {
                    val dest = when {
                        cryptoManager.isFirstLaunch()          -> Route.ModeSelection.path
                        cryptoManager.getAuthMode() == "local" -> Route.LocalUnlock.path
                        currentUser != null                    -> Route.Dump.path
                        else                                   -> Route.ModeSelection.path
                    }
                    navController.navigate(dest) {
                        popUpTo(Route.Onboarding.path) { inclusive = true }
                    }
                }
            )
        }

        composable(Route.Paywall.path) {
            PaywallScreen(onNavigateBack = { navController.popBackStack() })
        }

        composable(Route.ModeSelection.path) {
            ModeSelectionScreen(
                onChooseLocal    = { navController.navigate(Route.LocalSetup.path) },
                onChooseFirebase = {
                    cryptoManager.setAuthMode("firebase")
                    cryptoManager.generateRandomDatabaseKey()
                    navController.navigate(Route.Login.path)
                }
            )
        }

        composable(Route.LocalSetup.path) {
            LocalSetupScreen(
                onSetupComplete = {
                    navController.navigate(Route.Dump.path) {
                        popUpTo(Route.ModeSelection.path) { inclusive = true }
                    }
                }
            )
        }

        composable(Route.LocalUnlock.path) {
            LocalUnlockScreen(
                onUnlocked = {
                    navController.navigate(Route.Dump.path) {
                        popUpTo(Route.LocalUnlock.path) { inclusive = true }
                    }
                }
            )
        }

        composable(Route.Login.path) {
            LoginScreen(
                onNavigateToRegister = { navController.navigate(Route.Register.path) },
                onLoginSuccess       = {
                    navController.navigate(Route.Dump.path) {
                        popUpTo(Route.Login.path) { inclusive = true }
                    }
                }
            )
        }

        composable(Route.Register.path) {
            RegisterScreen(
                onNavigateToLogin = { navController.popBackStack() },
                onRegisterSuccess = {
                    navController.navigate(Route.Dump.path) {
                        popUpTo(Route.Register.path) { inclusive = true }
                    }
                }
            )
        }

        composable(Route.Dump.path) {
            val dumpVm: com.example.braindump.ui.dump.DumpViewModel = hiltViewModel()
            DumpScreen(
                onNavigateToOrganized  = { navController.navigate(Route.Organized.path) },
                onNavigateToSettings   = { navController.navigate(Route.Settings.path) },
                onNavigateToFolders    = { navController.navigate(Route.Folders.path) },
                onNavigateToRecordings = { navController.navigate(Route.Recordings.path) },
                onNavigateToStats      = { navController.navigate(Route.Stats.path) },
                onNavigateToSharedList = { navController.navigate(Route.SharedList.path) },
                onNavigateToCanvas     = { navController.navigate(Route.CanvasList.path) },
                onNavigateToSearch     = { navController.navigate(Route.Search.path) },
                onNavigateToGraph      = { navController.navigate(Route.Graph.path) },
                onNavigateToPaywall    = { navController.navigate(Route.Paywall.path) },
                onNavigateToEditor     = { folderId, noteType ->
                    navController.navigate(Route.Editor.build(folderId = folderId, noteType = noteType))
                },
                onNavigateToDailyNote  = {
                    scope.launch {
                        val noteId = dumpVm.getOrCreateDailyNote()
                        navController.navigate(Route.Editor.build(noteId = noteId))
                    }
                },
                viewModel = dumpVm
            )
        }

        composable(Route.CanvasList.path) {
            CanvasListScreen(
                onNavigateBack     = { navController.popBackStack() },
                onNavigateToCanvas = { canvasId -> navController.navigate(Route.Canvas.build(canvasId)) }
            )
        }

        composable(route = Route.Canvas.path, arguments = Route.Canvas.arguments) {
            CanvasScreen(onNavigateBack = { navController.popBackStack() })
        }

        composable(Route.Graph.path) {
            GraphScreen(
                onNavigateBack   = { navController.popBackStack() },
                onNavigateToNote = { noteId ->
                    navController.navigate(Route.Editor.build(noteId = noteId))
                }
            )
        }

        composable(Route.Search.path) {
            GlobalSearchScreen(
                onNavigateBack = { navController.popBackStack() },
                onNoteClick    = { note ->
                    navController.navigate(Route.Editor.build(noteId = note.id))
                }
            )
        }

        composable(route = Route.Editor.path, arguments = Route.Editor.arguments) { backStackEntry ->
            val folderId = backStackEntry.arguments?.getString(Route.Editor.ARG_FOLDER_ID)
            val noteId   = backStackEntry.arguments?.getString(Route.Editor.ARG_NOTE_ID)
            val noteType = backStackEntry.arguments?.getString(Route.Editor.ARG_NOTE_TYPE) ?: "dump"
            NoteEditorScreen(
                onNavigateBack      = { navController.popBackStack() },
                onNavigateToNote    = { targetId ->
                    navController.navigate(Route.Editor.build(noteId = targetId))
                },
                onNavigateToPaywall = { navController.navigate(Route.Paywall.path) },
                folderId            = folderId,
                initialNoteId       = noteId,
                initialNoteType     = noteType
            )
        }

        composable(Route.Organized.path)  { OrganizedScreen(onNavigateBack = { navController.popBackStack() }) }
        composable(Route.Recordings.path) { RecordingsScreen(onNavigateBack = { navController.popBackStack() }) }
        composable(Route.Stats.path)      {
            StatsScreen(
                onNavigateBack      = { navController.popBackStack() },
                onNavigateToPaywall = { navController.navigate(Route.Paywall.path) }
            )
        }
        composable(Route.SharedList.path) { SharedListScreen(onNavigateBack = { navController.popBackStack() }) }
        composable(Route.Panic.path)      { PanicSettingsScreen(onNavigateBack = { navController.popBackStack() }) }
        composable(Route.Trash.path)      { TrashScreen(onNavigateBack = { navController.popBackStack() }) }

        composable(Route.Settings.path) {
            SettingsScreen(
                onNavigateBack      = { navController.popBackStack() },
                onNavigateToPanic   = { navController.navigate(Route.Panic.path) },
                onNavigateToTrash   = { navController.navigate(Route.Trash.path) },
                onNavigateToPaywall = { navController.navigate(Route.Paywall.path) },
                onNavigateToReminders = { navController.navigate(Route.Reminders.path) },
                onLogout            = {
                    val dest = if (cryptoManager.getAuthMode() == "local") Route.LocalUnlock.path
                               else                                         Route.Login.path
                    navController.navigate(dest) { popUpTo(0) { inclusive = true } }
                }
            )
        }

        composable(Route.Folders.path) { FolderScreen(onNavigateBack = { navController.popBackStack() }) }

        composable(Route.Reminders.path) {
            RemindersScreen(
                onNavigateBack    = { navController.popBackStack() },
                onNavigateToNote  = { id ->
                    navController.navigate(Route.Editor.build(noteId = id))
                }
            )
        }
    }
}
