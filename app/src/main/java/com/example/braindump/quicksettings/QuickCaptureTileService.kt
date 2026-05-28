package com.example.braindump.quicksettings

import android.content.Intent
import android.os.Build
import android.service.quicksettings.Tile
import android.service.quicksettings.TileService
import androidx.annotation.RequiresApi
import com.example.braindump.widget.WidgetInputActivity

/**
 * Tile do Quick Settings (sombra de notificação) — extensão natural do widget.
 * Tap → abre a `WidgetInputActivity` (mesmo overlay de captura rápida usado
 * pelo widget, shake e share target).
 *
 * Disponível em Android 7.0+ (API 24). Em Android 13+ podemos solicitar
 * `requestAddTile(...)`, mas mantemos passivo — usuário arrasta da paleta de
 * tiles do sistema. O ícone é o `ic_widget_edit` que já criamos.
 */
class QuickCaptureTileService : TileService() {

    override fun onStartListening() {
        super.onStartListening()
        qsTile?.apply {
            state = Tile.STATE_INACTIVE
            label = "Captura rápida"
            updateTile()
        }
    }

    override fun onClick() {
        super.onClick()
        val intent = Intent(this, WidgetInputActivity::class.java).apply {
            addFlags(Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TOP)
        }
        // Em API 34+ o sistema exige o uso do PendingIntent + startActivityAndCollapse.
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.UPSIDE_DOWN_CAKE) {
            startActivityAndCollapsePI(intent)
        } else {
            @Suppress("DEPRECATION")
            startActivityAndCollapse(intent)
        }
    }

    @RequiresApi(Build.VERSION_CODES.UPSIDE_DOWN_CAKE)
    private fun startActivityAndCollapsePI(intent: Intent) {
        val pi = android.app.PendingIntent.getActivity(
            this,
            0,
            intent,
            android.app.PendingIntent.FLAG_IMMUTABLE or android.app.PendingIntent.FLAG_UPDATE_CURRENT
        )
        startActivityAndCollapse(pi)
    }
}
