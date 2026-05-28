package com.example.braindump.ui.auth

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.braindump.ui.theme.*

@Composable
fun ModeSelectionScreen(
    onChooseLocal: () -> Unit,
    onChooseFirebase: () -> Unit
) {
    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(Background),
        contentAlignment = Alignment.Center
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 28.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Text(
                text = "braindump",
                color = TextPrimary,
                fontSize = 32.sp,
                fontWeight = FontWeight.SemiBold,
                fontFamily = DmSans,
                letterSpacing = (-1).sp
            )
            Text(
                text = "escolha como deseja usar o app",
                color = TextTertiary,
                fontSize = 13.sp,
                fontFamily = DmSans,
                modifier = Modifier.padding(top = 6.dp, bottom = 48.dp)
            )

            // Modo Privado
            ModeCard(
                title = "modo privado",
                subtitle = "notas salvas localmente com criptografia e senha. sem nuvem.",
                recommended = true,
                onClick = onChooseLocal
            )

            Spacer(modifier = Modifier.height(16.dp))

            // Modo Firebase
            ModeCard(
                title = "entrar com email",
                subtitle = "sincronize suas notas entre dispositivos usando sua conta.",
                recommended = false,
                onClick = onChooseFirebase
            )
        }
    }
}

@Composable
private fun ModeCard(
    title: String,
    subtitle: String,
    recommended: Boolean,
    onClick: () -> Unit
) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(16.dp))
            .background(Surface)
            .border(
                width = if (recommended) 2.dp else 1.dp,
                color = if (recommended) Accent else Border,
                shape = RoundedCornerShape(16.dp)
            )
            .clickable { onClick() }
            .padding(20.dp)
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween,
            modifier = Modifier.fillMaxWidth()
        ) {
            Text(
                text = title,
                color = TextPrimary,
                fontSize = 18.sp,
                fontWeight = FontWeight.Medium,
                fontFamily = DmSans
            )
            if (recommended) {
                Text(
                    text = "RECOMENDADO",
                    color = AccentContent,
                    fontSize = 10.sp,
                    fontWeight = FontWeight.Bold,
                    fontFamily = DmSans,
                    modifier = Modifier
                        .clip(RoundedCornerShape(4.dp))
                        .background(Accent)
                        .padding(horizontal = 6.dp, vertical = 2.dp)
                )
            }
        }
        Spacer(modifier = Modifier.height(8.dp))
        Text(
            text = subtitle,
            color = TextSecondary,
            fontSize = 14.sp,
            lineHeight = 20.sp,
            fontFamily = DmSans
        )
    }
}
