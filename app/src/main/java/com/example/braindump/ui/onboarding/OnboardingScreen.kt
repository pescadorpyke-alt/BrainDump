package com.example.braindump.ui.onboarding

import androidx.compose.animation.*
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.CheckBox
import androidx.compose.material.icons.filled.CheckBoxOutlineBlank
import androidx.compose.material.icons.filled.Link
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.text.withStyle
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.hilt.navigation.compose.hiltViewModel
import com.example.braindump.ui.theme.*

@Composable
fun OnboardingScreen(
    onFinish:  () -> Unit,
    viewModel: OnboardingViewModel = hiltViewModel()
) {
    var step by remember { mutableIntStateOf(0) }

    Box(
        modifier          = Modifier
            .fillMaxSize()
            .background(Background),
        contentAlignment  = Alignment.Center
    ) {
        AnimatedContent(
            targetState    = step,
            transitionSpec = {
                if (targetState > initialState)
                    slideInHorizontally { it } + fadeIn() togetherWith
                    slideOutHorizontally { -it } + fadeOut()
                else
                    slideInHorizontally { -it } + fadeIn() togetherWith
                    slideOutHorizontally { it } + fadeOut()
            },
            label          = "onboarding_step"
        ) { s ->
            when (s) {
                0 -> StepWelcome(
                    onNext   = { step = 1 },
                    onSkip   = { viewModel.markDone(); onFinish() }
                )
                1 -> StepDemo(
                    onNext   = { step = 2 }
                )
                else -> StepDone(
                    onFinish = { viewModel.markDone(); onFinish() }
                )
            }
        }
    }
}

// ── Step 0: Boas-vindas ───────────────────────────────────────────────────────
@Composable
private fun StepWelcome(onNext: () -> Unit, onSkip: () -> Unit) {
    Column(
        modifier            = Modifier
            .fillMaxWidth()
            .padding(horizontal = 32.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Spacer(Modifier.weight(1f))

        Text("🧠", fontSize = 72.sp)
        Spacer(Modifier.height(32.dp))

        Text(
            "bem-vindo ao braindump",
            color      = TextPrimary,
            fontSize   = 26.sp,
            fontWeight = FontWeight.Bold,
            fontFamily = DmSans
        )
        Spacer(Modifier.height(12.dp))
        Text(
            "capture pensamentos, ideias e lembretes em segundos — sem julgamento.",
            color      = TextTertiary,
            fontSize   = 15.sp,
            fontFamily = DmSans,
            lineHeight = 22.sp
        )

        Spacer(Modifier.weight(1f))

        Button(
            onClick  = onNext,
            modifier = Modifier
                .fillMaxWidth()
                .height(52.dp),
            shape    = RoundedCornerShape(14.dp),
            colors   = ButtonDefaults.buttonColors(containerColor = Accent)
        ) {
            Text(
                "ver como funciona",
                color      = AccentContent,
                fontWeight = FontWeight.Bold,
                fontSize   = 15.sp,
                fontFamily = DmSans
            )
        }

        TextButton(onClick = onSkip) {
            Text("pular", color = TextTertiary, fontSize = 13.sp, fontFamily = DmSans)
        }

        Spacer(Modifier.height(24.dp))
    }
}

// ── Step 1: Demo interativa ───────────────────────────────────────────────────
@Composable
private fun StepDemo(onNext: () -> Unit) {
    val checks = remember { mutableStateListOf(false, false, false) }
    val labels  = listOf("escreva qualquer coisa", "adicione um [[link para nota]]", "toque no check para completar")
    val doneCount = checks.count { it }
    val progress  by animateFloatAsState(doneCount / 3f, label = "demo_progress")

    Column(
        modifier            = Modifier
            .fillMaxWidth()
            .padding(horizontal = 24.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Spacer(Modifier.height(48.dp))

        // Header
        Row(
            modifier              = Modifier.fillMaxWidth(),
            verticalAlignment     = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Text(
                "experimente aqui",
                color      = TextPrimary,
                fontSize   = 18.sp,
                fontWeight = FontWeight.Medium,
                fontFamily = DmSans
            )
            Text(
                "$doneCount/3",
                color      = if (doneCount == 3) Accent else TextTertiary,
                fontSize   = 14.sp,
                fontFamily = DmSans,
                fontWeight = FontWeight.Bold
            )
        }

        Spacer(Modifier.height(8.dp))

        // Progress bar
        LinearProgressIndicator(
            progress         = { progress },
            modifier         = Modifier.fillMaxWidth().height(3.dp).clip(RoundedCornerShape(2.dp)),
            color            = Accent,
            trackColor       = Border
        )

        Spacer(Modifier.height(16.dp))

        // Demo note card
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(16.dp))
                .background(Surface)
                .border(0.5.dp, Border, RoundedCornerShape(16.dp))
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            labels.forEachIndexed { i, label ->
                DemoCheckItem(
                    checked   = checks[i],
                    label     = label,
                    hasLink   = i == 1,
                    onToggle  = { checks[i] = !checks[i] }
                )
            }

            // Wikilink example
            Spacer(Modifier.height(4.dp))
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(
                    Icons.Default.Link,
                    contentDescription = null,
                    tint     = Accent,
                    modifier = Modifier.size(14.dp)
                )
                Spacer(Modifier.width(6.dp))
                Text(
                    buildAnnotatedString {
                        append("use ")
                        withStyle(SpanStyle(color = Accent, textDecoration = TextDecoration.Underline)) {
                            append("[[wikilinks]]")
                        }
                        append(" para conectar notas")
                    },
                    color      = TextSecondary,
                    fontSize   = 12.sp,
                    fontFamily = DmSans
                )
            }
        }

        Spacer(Modifier.weight(1f))

        AnimatedVisibility(visible = doneCount == 3) {
            Button(
                onClick  = onNext,
                modifier = Modifier
                    .fillMaxWidth()
                    .height(52.dp),
                shape    = RoundedCornerShape(14.dp),
                colors   = ButtonDefaults.buttonColors(containerColor = Accent)
            ) {
                Text(
                    "ótimo! continuar →",
                    color      = AccentContent,
                    fontWeight = FontWeight.Bold,
                    fontSize   = 15.sp,
                    fontFamily = DmSans
                )
            }
        }

        if (doneCount < 3) {
            TextButton(onClick = onNext) {
                Text("pular demonstração", color = TextTertiary, fontSize = 13.sp, fontFamily = DmSans)
            }
        }

        Spacer(Modifier.height(32.dp))
    }
}

@Composable
private fun DemoCheckItem(
    checked:  Boolean,
    label:    String,
    hasLink:  Boolean = false,
    onToggle: () -> Unit
) {
    Row(
        modifier          = Modifier
            .fillMaxWidth()
            .clickable { onToggle() },
        verticalAlignment = Alignment.CenterVertically
    ) {
        Icon(
            if (checked) Icons.Default.CheckBox else Icons.Default.CheckBoxOutlineBlank,
            contentDescription = null,
            tint     = if (checked) Accent else TextTertiary,
            modifier = Modifier.size(20.dp)
        )
        Spacer(Modifier.width(10.dp))
        if (hasLink) {
            Text(
                buildAnnotatedString {
                    append("adicione um ")
                    withStyle(SpanStyle(color = Accent, textDecoration = TextDecoration.Underline)) {
                        append("[[link para nota]]")
                    }
                },
                color          = if (checked) TextTertiary else TextPrimary,
                fontSize       = 14.sp,
                fontFamily     = DmSans,
                textDecoration = if (checked) TextDecoration.LineThrough else TextDecoration.None
            )
        } else {
            Text(
                label,
                color          = if (checked) TextTertiary else TextPrimary,
                fontSize       = 14.sp,
                fontFamily     = DmSans,
                textDecoration = if (checked) TextDecoration.LineThrough else TextDecoration.None
            )
        }
    }
}

// ── Step 2: Tudo pronto ───────────────────────────────────────────────────────
@Composable
private fun StepDone(onFinish: () -> Unit) {
    Column(
        modifier            = Modifier
            .fillMaxWidth()
            .padding(horizontal = 32.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Spacer(Modifier.weight(1f))

        Text("✅", fontSize = 72.sp)
        Spacer(Modifier.height(32.dp))

        Text(
            "tudo pronto!",
            color      = TextPrimary,
            fontSize   = 28.sp,
            fontWeight = FontWeight.Bold,
            fontFamily = DmSans
        )
        Spacer(Modifier.height(12.dp))
        Text(
            "seu braindump está configurado.\ncomece capturando sua primeira ideia.",
            color      = TextTertiary,
            fontSize   = 15.sp,
            fontFamily = DmSans,
            lineHeight = 22.sp
        )

        Spacer(Modifier.weight(1f))

        Button(
            onClick  = onFinish,
            modifier = Modifier
                .fillMaxWidth()
                .height(52.dp),
            shape    = RoundedCornerShape(14.dp),
            colors   = ButtonDefaults.buttonColors(containerColor = Accent)
        ) {
            Text(
                "começar agora",
                color      = AccentContent,
                fontWeight = FontWeight.Bold,
                fontSize   = 15.sp,
                fontFamily = DmSans
            )
        }

        Spacer(Modifier.height(48.dp))
    }
}
