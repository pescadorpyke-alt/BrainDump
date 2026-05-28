package com.example.braindump.ui.shared.components

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.braindump.ui.theme.Background
import com.example.braindump.ui.theme.DmSans
import com.example.braindump.ui.theme.TextPrimary
import com.example.braindump.ui.theme.TextTertiary

/**
 * Scaffold padrão das telas de auth/onboarding/paywall — Box(Background) com
 * Column central, título "braindump" e subtítulo opcional. Antes era repetido
 * em 4-6 telas com pequenas variações acidentais.
 */
@Composable
fun AuthScaffold(
    subtitle: String? = null,
    title: String = "braindump",
    content: @Composable ColumnScope.() -> Unit
) {
    Box(
        modifier = Modifier.fillMaxSize().background(Background),
        contentAlignment = Alignment.Center
    ) {
        Column(
            modifier = Modifier.fillMaxWidth().padding(horizontal = 28.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Text(
                text = title,
                color = TextPrimary,
                fontSize = 32.sp,
                fontWeight = FontWeight.SemiBold,
                fontFamily = DmSans,
                letterSpacing = (-1).sp
            )
            if (subtitle != null) {
                Spacer(Modifier.height(6.dp))
                Text(text = subtitle, color = TextTertiary, fontSize = 13.sp, fontFamily = DmSans)
            }
            Spacer(Modifier.height(48.dp))
            content()
        }
    }
}
