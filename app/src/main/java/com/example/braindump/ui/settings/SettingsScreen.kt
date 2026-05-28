package com.example.braindump.ui.settings

import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.braindump.BuildConfig
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.ArrowForward
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.FolderOpen
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.hilt.navigation.compose.hiltViewModel
import com.example.braindump.ui.auth.AuthViewModel
import com.example.braindump.ui.paywall.PaywallViewModel
import com.example.braindump.ui.shared.StyledDivider
import com.example.braindump.ui.shared.components.cyber.GlitchText
import androidx.compose.ui.text.TextStyle
import com.example.braindump.ui.settings.components.AccentColorRow
import com.example.braindump.ui.settings.components.AccountSection
import com.example.braindump.ui.settings.components.BackupSection
import com.example.braindump.ui.settings.components.BehaviorSection
import com.example.braindump.ui.settings.components.ColorThemeSection
import com.example.braindump.ui.settings.components.DataExportImportSection
import com.example.braindump.ui.settings.components.DevModeSection
import com.example.braindump.ui.settings.components.FontFamilyRow
import com.example.braindump.ui.settings.components.LanguageSection
import com.example.braindump.ui.settings.components.ProBannerSection
import com.example.braindump.ui.settings.components.SecuritySection
import com.example.braindump.ui.settings.components.SettingsDivider
import com.example.braindump.ui.settings.components.SettingsSectionLabel
import com.example.braindump.ui.settings.components.TextSizeRow
import com.example.braindump.ui.settings.components.VisualStyleSection
import com.example.braindump.ui.settings.components.WriteModeSection
import com.example.braindump.ui.settings.components.builtinThemeOptions
import com.example.braindump.ui.theme.*

@Composable
fun SettingsScreen(
    onNavigateBack:      () -> Unit,
    onLogout:            () -> Unit,
    onNavigateToPanic:   () -> Unit = {},
    onNavigateToTrash:   () -> Unit = {},
    onNavigateToPaywall: () -> Unit = {},
    onNavigateToReminders: () -> Unit = {},
    viewModel:      SettingsViewModel  = hiltViewModel(),
    authViewModel:  AuthViewModel      = hiltViewModel(),
    paywallViewModel: PaywallViewModel = hiltViewModel()
) {
    val isPro               by paywallViewModel.isPro.collectAsStateWithLifecycle()
    val devProOverride      by paywallViewModel.devProOverride.collectAsStateWithLifecycle()
    val appStyle            by viewModel.appStyle.collectAsStateWithLifecycle()
    val sortByOldest        by viewModel.sortByOldest.collectAsStateWithLifecycle()
    val hapticEnabled       by viewModel.hapticEnabled.collectAsStateWithLifecycle()
    val captureShake        by viewModel.captureShake.collectAsStateWithLifecycle()
    val appTheme            by viewModel.appTheme.collectAsStateWithLifecycle()
    val fontSize            by viewModel.fontSize.collectAsStateWithLifecycle()
    val fontFamily          by viewModel.fontFamily.collectAsStateWithLifecycle()
    val accentColor         by viewModel.accentColor.collectAsStateWithLifecycle()
    val appLanguage         by viewModel.appLanguage.collectAsStateWithLifecycle()
    val exportImportMessage by viewModel.exportImportMessage.collectAsStateWithLifecycle()
    val backupEnabled       by viewModel.backupEnabled.collectAsStateWithLifecycle()
    val backupFolderUri     by viewModel.backupFolderUri.collectAsStateWithLifecycle()
    val importResult        by viewModel.importResult.collectAsStateWithLifecycle()
    val currentUser         by authViewModel.currentUser.collectAsStateWithLifecycle()

    val snackbarHostState = remember { SnackbarHostState() }

    val exportTxtLauncher = rememberLauncherForActivityResult(
        ActivityResultContracts.CreateDocument("text/plain")
    ) { uri -> uri?.let { viewModel.exportTxt(it) } }

    val exportJsonLauncher = rememberLauncherForActivityResult(
        ActivityResultContracts.CreateDocument("application/json")
    ) { uri -> uri?.let { viewModel.exportJson(it) } }

    val importLauncher = rememberLauncherForActivityResult(
        ActivityResultContracts.OpenDocument()
    ) { uri ->
        uri?.let {
            val isTxt = uri.toString().endsWith(".txt", ignoreCase = true)
            viewModel.importFile(it, isTxt)
        }
    }

    // Launcher para selecionar pasta de backup (SAF)
    val backupFolderLauncher = rememberLauncherForActivityResult(
        ActivityResultContracts.OpenDocumentTree()
    ) { uri -> uri?.let { viewModel.setBackupFolder(it) } }

    // Launcher para importar .enex do Evernote
    val enexLauncher = rememberLauncherForActivityResult(
        ActivityResultContracts.OpenDocument()
    ) { uri -> uri?.let { viewModel.importEnex(it) } }

    // Launcher para importar ZIP do Notion
    val notionZipLauncher = rememberLauncherForActivityResult(
        ActivityResultContracts.OpenDocument()
    ) { uri -> uri?.let { viewModel.importNotionZip(it) } }

    LaunchedEffect(exportImportMessage) {
        exportImportMessage?.let {
            snackbarHostState.showSnackbar(it)
            viewModel.clearExportImportMessage()
        }
    }

    LaunchedEffect(importResult) {
        importResult?.let {
            snackbarHostState.showSnackbar(it)
            viewModel.clearImportResult()
        }
    }

    Scaffold(
        snackbarHost   = { SnackbarHost(snackbarHostState) },
        containerColor = Background,
        topBar = {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(Surface)
                    .padding(horizontal = 12.dp, vertical = 14.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                IconButton(onClick = onNavigateBack) {
                    Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Voltar", tint = TextPrimary)
                }
                @Suppress("TextLiteralCorrection")
                GlitchText(
                    text     = "configurações",
                    isActive = AppStyleCurrent.key == "cyberpunk",
                    style    = TextStyle(
                        color      = TextPrimary,
                        fontSize   = 18.sp,
                        fontWeight = FontWeight.Medium,
                        fontFamily = DmSans
                    ),
                    modifier = Modifier.padding(start = 4.dp)
                )
            }
        }
    ) { padding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .verticalScroll(rememberScrollState())
        ) {
            StyledDivider()
            Spacer(modifier = Modifier.height(8.dp))

            ProBannerSection(isPro = isPro, onNavigateToPaywall = onNavigateToPaywall)
            SettingsDivider(full = true)
            Spacer(modifier = Modifier.height(8.dp))

            BehaviorSection(
                sortByOldest         = sortByOldest,
                hapticEnabled        = hapticEnabled,
                captureShake         = captureShake,
                onToggleSort         = { viewModel.toggleSort() },
                onToggleHaptic       = { viewModel.toggleHaptic() },
                onToggleCaptureShake = { viewModel.toggleCaptureShake() }
            )

            Spacer(modifier = Modifier.height(8.dp))
            SettingsDivider(full = true)
            Spacer(modifier = Modifier.height(8.dp))

            // ── aparência ────────────────────────────────────────────────
            SettingsSectionLabel("aparência")

            VisualStyleSection(
                appStyle            = appStyle,
                isPro               = isPro,
                onSelectStyle       = { viewModel.setAppStyle(it) },
                onNavigateToPaywall = onNavigateToPaywall
            )

            Spacer(Modifier.height(8.dp))
            SettingsDivider(full = true)
            Spacer(Modifier.height(8.dp))

            ColorThemeSection(
                themes              = builtinThemeOptions,
                selectedThemeKey    = appTheme,
                accentHex           = accentColor,
                isPro               = isPro,
                onSelectTheme       = { viewModel.setAppTheme(it) },
                onNavigateToPaywall = onNavigateToPaywall
            )

            Spacer(Modifier.height(16.dp))

            AccentColorRow(
                selectedHex         = accentColor,
                isPro               = isPro,
                onSelectAccent      = { viewModel.setAccentColor(it) },
                onNavigateToPaywall = onNavigateToPaywall
            )

            Spacer(Modifier.height(16.dp))

            TextSizeRow(
                selected = fontSize,
                onSelect = { viewModel.setFontSize(it) }
            )

            Spacer(Modifier.height(16.dp))

            FontFamilyRow(
                selected = fontFamily,
                onSelect = { viewModel.setFontFamily(it) }
            )

            Spacer(modifier = Modifier.height(8.dp))
            SettingsDivider(full = true)
            Spacer(modifier = Modifier.height(8.dp))

            val focusModeEnabled by viewModel.focusModeEnabled.collectAsStateWithLifecycle()
            WriteModeSection(
                focusModeEnabled = focusModeEnabled,
                onToggleFocusMode = { viewModel.toggleFocusMode() }
            )

            Spacer(modifier = Modifier.height(8.dp))
            SettingsDivider(full = true)
            Spacer(modifier = Modifier.height(8.dp))

            LanguageSection(
                currentLanguage  = appLanguage,
                onSelectLanguage = {
                    // BUG FIX: NÃO chamar Activity.recreate() aqui. O setAppLanguage é
                    // suspend (escreve bootPrefs + DataStore); chamar recreate() em
                    // seguida criava race que recriava a Activity com o locale antigo.
                    // O LaunchedEffect(language) na MainActivity reage à mudança do
                    // flow e chama AppCompatDelegate.setApplicationLocales, que por
                    // sua vez triggera o recreate com o locale correto.
                    viewModel.setAppLanguage(it)
                }
            )
            Spacer(modifier = Modifier.height(8.dp))
            SettingsDivider(full = true)
            Spacer(modifier = Modifier.height(8.dp))

            DataExportImportSection(
                onExportTxt    = { exportTxtLauncher.launch("braindump_notas.txt") },
                onExportJson   = { exportJsonLauncher.launch("braindump_notas.json") },
                onImportFile   = { importLauncher.launch(arrayOf("text/plain", "application/json")) },
                onImportEnex   = { enexLauncher.launch(arrayOf("*/*")) },
                onImportNotion = { notionZipLauncher.launch(arrayOf("application/zip", "*/*")) }
            )

            Spacer(modifier = Modifier.height(8.dp))
            SettingsDivider(full = true)
            Spacer(modifier = Modifier.height(8.dp))

            BackupSection(
                isPro = isPro,
                backupFolderUri = backupFolderUri,
                backupEnabled = backupEnabled,
                onNavigateToPaywall = onNavigateToPaywall,
                onPickFolder = { backupFolderLauncher.launch(null) },
                onToggleDriveBackup = { viewModel.toggleDriveBackup() }
            )

            Spacer(modifier = Modifier.height(8.dp))
            SettingsDivider(full = true)
            Spacer(modifier = Modifier.height(8.dp))

            SecuritySection(
                onNavigateToTrash     = onNavigateToTrash,
                onNavigateToPanic     = onNavigateToPanic,
                onBackupNow           = { viewModel.backupNow() },
                onNavigateToReminders = onNavigateToReminders
            )
            Spacer(modifier = Modifier.height(8.dp))
            SettingsDivider(full = true)
            Spacer(modifier = Modifier.height(8.dp))

            AccountSection(
                email   = currentUser?.email,
                onLogout = { authViewModel.logout(); onLogout() }
            )

            if (BuildConfig.DEBUG) {
                Spacer(modifier = Modifier.height(8.dp))
                SettingsDivider(full = true)
                Spacer(modifier = Modifier.height(8.dp))

                DevModeSection(
                    devProOverride = devProOverride,
                    onToggleDevPro = { paywallViewModel.toggleDevPro() }
                )
            }

            Spacer(modifier = Modifier.height(32.dp))
        }
    }
}

