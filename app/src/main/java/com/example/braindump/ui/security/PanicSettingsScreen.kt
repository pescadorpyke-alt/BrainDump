package com.example.braindump.ui.security

import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.LocalFireDepartment
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.hilt.navigation.compose.hiltViewModel
import com.example.braindump.ui.settings.components.SettingsToggleItem
import com.example.braindump.ui.theme.*

@Composable
fun PanicSettingsScreen(
    onNavigateBack: () -> Unit,
    viewModel: PanicViewModel = hiltViewModel()
) {
    val panicEnabled  by viewModel.panicEnabled.collectAsStateWithLifecycle()
    val panicShake    by viewModel.panicShake.collectAsStateWithLifecycle()
    val panicAttempts by viewModel.panicAttempts.collectAsStateWithLifecycle()
    val attemptsLimit by viewModel.attemptsLimit.collectAsStateWithLifecycle()

    var showConfirmWipe by remember { mutableStateOf(false) }

    Column(modifier = Modifier.fillMaxSize().background(Background)) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .background(Surface)
                .padding(horizontal = 12.dp, vertical = 14.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            IconButton(onClick = onNavigateBack) {
                Icon(Icons.AutoMirrored.Filled.ArrowBack, null, tint = TextPrimary)
            }
            Text(
                "modo de queima",
                color = TextPrimary, fontSize = 18.sp,
                fontWeight = FontWeight.Medium, fontFamily = DmSans,
                modifier = Modifier.padding(start = 4.dp)
            )
        }

        HorizontalDivider(color = Border, thickness = 1.dp)

        Column(
            modifier = Modifier
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
        ) {
            // Aviso
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(16.dp)
                    .background(Danger.copy(alpha = 0.08f), RoundedCornerShape(12.dp))
                    .padding(14.dp),
                horizontalArrangement = Arrangement.spacedBy(10.dp),
                verticalAlignment     = Alignment.Top
            ) {
                Icon(Icons.Default.LocalFireDepartment, null,
                    tint = Danger, modifier = Modifier.size(20.dp).padding(top = 1.dp))
                Column {
                    Text("atenção", color = Danger, fontSize = 13.sp,
                        fontWeight = FontWeight.Medium, fontFamily = DmSans)
                    Spacer(Modifier.height(2.dp))
                    Text(
                        "quando ativado, os gatilhos abaixo apagam permanentemente todas " +
                        "as notas, áudios e chaves de criptografia. esta ação é irreversível.",
                        color = Danger.copy(alpha = 0.8f), fontSize = 12.sp,
                        lineHeight = 18.sp, fontFamily = DmSans
                    )
                }
            }

            Spacer(Modifier.height(4.dp))

            // Ativar modo de queima
            SettingsToggleItem(
                title    = "ativar modo de queima",
                subtitle = "habilita os gatilhos abaixo",
                checked  = panicEnabled,
                onToggle = { viewModel.togglePanic() }
            )

            HorizontalDivider(color = Divider, modifier = Modifier.padding(horizontal = 20.dp))

            // Gatilho: shake
            SettingsToggleItem(
                title    = "agitar o celular",
                subtitle = "3 shakes rápidos apaga tudo",
                checked  = panicShake && panicEnabled,
                onToggle = { if (panicEnabled) viewModel.toggleShake() }
            )

            HorizontalDivider(color = Divider, modifier = Modifier.padding(horizontal = 20.dp))

            // Gatilho: tentativas erradas
            SettingsToggleItem(
                title    = "tentativas erradas de senha",
                subtitle = "apaga após N senhas incorretas",
                checked  = panicAttempts && panicEnabled,
                onToggle = { if (panicEnabled) viewModel.toggleAttempts() }
            )

            // Seletor de limite de tentativas
            if (panicAttempts && panicEnabled) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 20.dp, vertical = 8.dp),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    listOf("3", "5", "10").forEach { limit ->
                        val selected = attemptsLimit == limit
                        Surface(
                            modifier  = Modifier
                                .weight(1f),
                            color     = if (selected) Accent else SurfaceElevated,
                            shape     = RoundedCornerShape(8.dp),
                            onClick   = { viewModel.setAttemptsLimit(limit) }
                        ) {
                            Text(
                                "$limit tentativas",
                                color      = if (selected) AccentContent else TextSecondary,
                                fontSize   = 12.sp,
                                fontFamily = DmSans,
                                modifier   = Modifier.padding(vertical = 10.dp, horizontal = 4.dp),
                                textAlign  = androidx.compose.ui.text.style.TextAlign.Center
                            )
                        }
                    }
                }
            }

            HorizontalDivider(color = Border, thickness = 1.dp,
                modifier = Modifier.padding(top = 8.dp))
            Spacer(Modifier.height(8.dp))

            // Apagar agora manualmente
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 20.dp, vertical = 12.dp),
                verticalAlignment     = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Column(Modifier.weight(1f)) {
                    Text("apagar tudo agora", color = Danger, fontSize = 14.sp, fontFamily = DmSans,
                        fontWeight = FontWeight.Medium)
                    Spacer(Modifier.height(2.dp))
                    Text("apaga notas, áudios e chaves imediatamente",
                        color = TextSecondary, fontSize = 12.sp, fontFamily = DmSans)
                }
                TextButton(onClick = { showConfirmWipe = true }) {
                    Text("apagar", color = Danger, fontFamily = DmSans)
                }
            }

            Spacer(Modifier.height(32.dp))
        }
    }

    // Confirmação de apagar
    if (showConfirmWipe) {
        AlertDialog(
            onDismissRequest = { showConfirmWipe = false },
            title = {
                Text("confirmar queima", color = Danger, fontFamily = DmSans,
                    fontWeight = FontWeight.Medium)
            },
            text = {
                Text(
                    "todos os dados serão apagados permanentemente. " +
                    "não há como recuperar. deseja continuar?",
                    color = TextSecondary, fontSize = 14.sp, fontFamily = DmSans
                )
            },
            confirmButton = {
                TextButton(onClick = {
                    showConfirmWipe = false
                    viewModel.wipeAll()
                }) {
                    Text("apagar tudo", color = Danger, fontFamily = DmSans)
                }
            },
            dismissButton = {
                TextButton(onClick = { showConfirmWipe = false }) {
                    Text("cancelar", color = TextSecondary, fontFamily = DmSans)
                }
            },
            containerColor = SurfaceElevated
        )
    }
}