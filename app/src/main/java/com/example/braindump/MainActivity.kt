package com.example.braindump

import androidx.lifecycle.compose.collectAsStateWithLifecycle
import android.Manifest
import android.content.Intent
import android.content.pm.PackageManager
import android.os.Build
import android.os.Bundle
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.result.contract.ActivityResultContracts
import androidx.appcompat.app.AppCompatActivity
import androidx.appcompat.app.AppCompatDelegate
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.core.content.ContextCompat
import androidx.core.os.LocaleListCompat
import androidx.lifecycle.lifecycleScope
import com.example.braindump.data.local.BootPrefs
import com.example.braindump.data.local.CryptoManager
import com.example.braindump.data.local.PreferencesDataStore
import com.example.braindump.navigation.BraindumpNavGraph
import com.example.braindump.security.PanicManager
import com.example.braindump.security.ShakeDetector
import com.example.braindump.ui.capture.ShakeCaptureActivity
import com.example.braindump.ui.theme.BrainDumpTheme
import dagger.hilt.android.AndroidEntryPoint
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.launch
import javax.inject.Inject

@AndroidEntryPoint
class MainActivity : AppCompatActivity() {

    @Inject lateinit var prefs:         PreferencesDataStore
    @Inject lateinit var bootPrefs:     BootPrefs
    @Inject lateinit var cryptoManager: CryptoManager
    @Inject lateinit var panicManager:  PanicManager

    // Scope dedicado para operações de pânico (não atado ao lifecycle da Activity)
    private val panicScope = CoroutineScope(SupervisorJob() + Dispatchers.IO)
    private var shakeDetector:        ShakeDetector? = null
    private var captureShakeDetector: ShakeDetector? = null

    // Solicitação de permissão de notificações (Android 13+)
    private val notificationPermissionLauncher = registerForActivityResult(
        ActivityResultContracts.RequestPermission()
    ) { /* granted or denied — silently handled */ }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()

        // Solicitar permissão de notificações em Android 13+ (API 33)
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            if (ContextCompat.checkSelfPermission(this, Manifest.permission.POST_NOTIFICATIONS)
                != PackageManager.PERMISSION_GRANTED
            ) {
                notificationPermissionLauncher.launch(Manifest.permission.POST_NOTIFICATIONS)
            }
        }

        // Locale aplicada sincronamente a partir do mirror BootPrefs (cache em
        // SharedPreferences). DataStore é a fonte de verdade, mas o read async
        // causava ANR/jank — o LaunchedEffect abaixo reconcilia se houver diff.
        val savedLang = bootPrefs.appLanguage
        applyLocale(savedLang)

        setContent {
            val appTheme   by prefs.appTheme.collectAsStateWithLifecycle("dark")
            val appStyle   by prefs.appStyle.collectAsStateWithLifecycle("default")
            val fontSize   by prefs.fontSize.collectAsStateWithLifecycle("medium")
            val fontFamily by prefs.fontFamily.collectAsStateWithLifecycle("default")
            val accentHex  by prefs.accentColor.collectAsStateWithLifecycle("#F0F0F0")
            val language   by prefs.appLanguage.collectAsStateWithLifecycle(savedLang)

            LaunchedEffect(language) {
                if (language != bootPrefs.appLanguage) bootPrefs.appLanguage = language
                applyLocale(language)
            }

            BrainDumpTheme(
                appTheme   = appTheme,
                appStyle   = appStyle,
                fontSize   = fontSize,
                fontFamily = fontFamily,
                accentHex  = accentHex
            ) {
                BraindumpNavGraph(cryptoManager = cryptoManager)
            }
        }
    }

    override fun onResume() {
        super.onResume()
        // Leitura síncrona via mirror BootPrefs (~µs). Em paralelo, reconcilia
        // contra o DataStore em IO — se o usuário mudou em outra tela, o detector
        // será (re)registrado no próximo resume.
        val panicEnabled = bootPrefs.panicEnabled
        val panicShake   = bootPrefs.panicShake
        val captureShake = bootPrefs.captureShake

        lifecycleScope.launch(Dispatchers.IO) {
            val freshEnabled = prefs.panicEnabled.first()
            val freshShake   = prefs.panicShake.first()
            val freshCapture = prefs.captureShake.first()
            if (freshEnabled != bootPrefs.panicEnabled) bootPrefs.panicEnabled = freshEnabled
            if (freshShake   != bootPrefs.panicShake)   bootPrefs.panicShake   = freshShake
            if (freshCapture != bootPrefs.captureShake) bootPrefs.captureShake = freshCapture
        }

        if (panicEnabled && panicShake) {
            shakeDetector = ShakeDetector(this) {
                // BUG CORRIGIDO: lança coroutine no panicScope (IO thread) em vez de runBlocking
                panicScope.launch {
                    panicManager.wipeAll()
                    android.os.Process.killProcess(android.os.Process.myPid())
                }
            }.also { it.register() }
        }
        // Shake para captura rápida (somente quando panic shake não está ativo)
        if (captureShake && !(panicEnabled && panicShake)) {
            captureShakeDetector = ShakeDetector(this) {
                startActivity(
                    Intent(this, ShakeCaptureActivity::class.java)
                        .addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
                )
            }.also { it.register() }
        }
    }

    override fun onPause() {
        super.onPause()
        shakeDetector?.unregister()
        shakeDetector = null
        captureShakeDetector?.unregister()
        captureShakeDetector = null
    }

    private fun applyLocale(langCode: String) {
        val localeList = LocaleListCompat.forLanguageTags(langCode)
        AppCompatDelegate.setApplicationLocales(localeList)
    }
}
