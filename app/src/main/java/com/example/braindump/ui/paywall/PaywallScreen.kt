package com.example.braindump.ui.paywall

import androidx.lifecycle.compose.collectAsStateWithLifecycle
import android.app.Activity
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Check
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.hilt.navigation.compose.hiltViewModel
import com.example.braindump.ui.theme.*

@Composable
fun PaywallScreen(
    onNavigateBack: () -> Unit,
    viewModel: PaywallViewModel = hiltViewModel()
) {
    val isPro     by viewModel.isPro.collectAsStateWithLifecycle()
    val isLoading by viewModel.isLoading.collectAsStateWithLifecycle()
    val context   = LocalContext.current

    val proFeatures = listOf(
        "histórico de versões de cada nota",
        "exportar notas como PDF",
        "pastas aninhadas (subpastas)",
        "senha individual por nota",
        "transcrição automática de áudio",
        "estatísticas avançadas de uso",
        "OCR em imagens do canvas",
        "sincronização seletiva de pastas"
    )
    val freeFeatures = listOf(
        "notas de texto, áudio e canvas ilimitados",
        "modo privado com criptografia AES-256",
        "busca global, tags e pastas",
        "widget de captura e leitura rápida",
        "temas, fontes e cores personalizáveis",
        "lembretes e modo foco"
    )

    Scaffold(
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
                Text(
                    text = "braindump pro",
                    color = TextPrimary,
                    fontSize = 18.sp,
                    fontWeight = FontWeight.Medium,
                    fontFamily = DmSans,
                    modifier = Modifier.padding(start = 4.dp)
                )
            }
        }
    ) { padding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .padding(horizontal = 24.dp)
                .verticalScroll(rememberScrollState()),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Spacer(Modifier.height(32.dp))

            if (isPro) {
                Text(
                    "você já é Pro ✓",
                    color = Accent,
                    fontSize = 22.sp,
                    fontWeight = FontWeight.Bold,
                    fontFamily = DmSans
                )
                Spacer(Modifier.height(8.dp))
                Text(
                    "obrigado por apoiar o Braindump.",
                    color = TextTertiary,
                    fontSize = 14.sp,
                    fontFamily = DmSans
                )
            } else {
                Text(
                    "desbloqueie tudo",
                    color = TextPrimary,
                    fontSize = 26.sp,
                    fontWeight = FontWeight.Bold,
                    fontFamily = DmSans
                )
                Spacer(Modifier.height(4.dp))
                Text(
                    "por apenas US\$ 1 por mês",
                    color = Accent,
                    fontSize = 15.sp,
                    fontFamily = DmSans
                )
                Spacer(Modifier.height(32.dp))

                Text(
                    "pro inclui:",
                    color = TextTertiary,
                    fontSize = 12.sp,
                    fontFamily = DmSans,
                    modifier = Modifier.fillMaxWidth()
                )
                Spacer(Modifier.height(8.dp))
                proFeatures.forEach { feature ->
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(vertical = 4.dp)
                    ) {
                        Icon(
                            Icons.Default.Check,
                            contentDescription = null,
                            tint = Accent,
                            modifier = Modifier.size(16.dp)
                        )
                        Spacer(Modifier.width(10.dp))
                        Text(feature, color = TextPrimary, fontSize = 14.sp, fontFamily = DmSans)
                    }
                }

                Spacer(Modifier.height(16.dp))
                HorizontalDivider(color = Border)
                Spacer(Modifier.height(16.dp))

                Text(
                    "free sempre inclui:",
                    color = TextTertiary,
                    fontSize = 12.sp,
                    fontFamily = DmSans,
                    modifier = Modifier.fillMaxWidth()
                )
                Spacer(Modifier.height(8.dp))
                freeFeatures.forEach { feature ->
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(vertical = 3.dp)
                    ) {
                        Box(
                            modifier = Modifier
                                .size(6.dp)
                                .clip(RoundedCornerShape(50))
                                .background(Border)
                        )
                        Spacer(Modifier.width(12.dp))
                        Text(feature, color = TextTertiary, fontSize = 13.sp, fontFamily = DmSans)
                    }
                }

                Spacer(Modifier.height(32.dp))

                Button(
                    onClick = { viewModel.subscribe(context as Activity) },
                    enabled = !isLoading,
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(52.dp),
                    shape = RoundedCornerShape(14.dp),
                    colors = ButtonDefaults.buttonColors(containerColor = Accent)
                ) {
                    if (isLoading) {
                        CircularProgressIndicator(
                            modifier = Modifier.size(20.dp),
                            color = Color.Black,
                            strokeWidth = 2.dp
                        )
                    } else {
                        Text(
                            "assinar por US\$ 1/mês",
                            color = Color.Black,
                            fontWeight = FontWeight.Bold,
                            fontSize = 15.sp,
                            fontFamily = DmSans
                        )
                    }
                }
                Spacer(Modifier.height(8.dp))
                Text(
                    "cancele quando quiser. sem compromisso.",
                    color = TextTertiary,
                    fontSize = 11.sp,
                    fontFamily = DmSans
                )
                Spacer(Modifier.height(24.dp))
            }
        }
    }
}
