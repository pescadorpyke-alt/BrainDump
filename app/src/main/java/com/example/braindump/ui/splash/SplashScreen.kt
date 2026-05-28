package com.example.braindump.ui.splash

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.tween
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.braindump.ui.shared.components.cyber.GlitchText
import com.example.braindump.ui.theme.AppStyleCurrent
import com.example.braindump.ui.theme.Background
import com.example.braindump.ui.theme.DmSans
import com.example.braindump.ui.theme.TextPrimary
import com.example.braindump.ui.theme.TextTertiary
import kotlinx.coroutines.delay

@Composable
fun SplashScreen(onNavigateToDump: () -> Unit) {
    val isCyberpunk = AppStyleCurrent.key == "cyberpunk"
    val alpha = remember { Animatable(0f) }

    // No cyberpunk: typewriter letra por letra. Em outros estilos: fade in normal.
    val fullText = "braindump"
    var typed by remember { mutableStateOf(if (isCyberpunk) "" else fullText) }

    LaunchedEffect(Unit) {
        alpha.animateTo(1f, animationSpec = tween(durationMillis = 600))
        if (isCyberpunk) {
            for (i in 1..fullText.length) {
                typed = fullText.take(i)
                delay(70)
            }
        }
        delay(800)
        onNavigateToDump()
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(Background),
        contentAlignment = Alignment.Center
    ) {
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            modifier = Modifier.alpha(alpha.value)
        ) {
            GlitchText(
                text     = typed + if (isCyberpunk && typed.length < fullText.length) "█" else "",
                isActive = isCyberpunk,
                style    = TextStyle(
                    color         = TextPrimary,
                    fontSize      = 34.sp,
                    fontWeight    = FontWeight.SemiBold,
                    fontFamily    = DmSans,
                    letterSpacing = (-1).sp
                )
            )
            Spacer(modifier = Modifier.height(8.dp))
            Text(
                text     = "suas ideias, organizadas",
                color    = TextTertiary,
                fontSize = 13.sp,
                fontFamily = DmSans
            )
        }
    }
}
