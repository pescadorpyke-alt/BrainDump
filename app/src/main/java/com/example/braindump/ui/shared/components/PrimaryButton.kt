package com.example.braindump.ui.shared.components

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.size
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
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

/**
 * Botão primário 52dp com loading spinner. Antes era reescrito em 6 telas
 * (Login/Register/LocalSetup/LocalUnlock/Onboarding/Paywall).
 */
@Composable
fun PrimaryButton(
    text: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
    loading: Boolean = false
) {
    Button(
        onClick  = onClick,
        modifier = modifier.fillMaxWidth().height(52.dp),
        enabled  = enabled && !loading,
        shape    = AuthFieldShape,
        colors   = ButtonDefaults.buttonColors(
            containerColor = TextPrimary,
            contentColor   = Background
        )
    ) {
        Box(contentAlignment = Alignment.Center) {
            if (loading) {
                CircularProgressIndicator(
                    modifier    = Modifier.size(20.dp),
                    color       = Background,
                    strokeWidth = 2.dp
                )
            } else {
                Text(text, fontSize = 15.sp, fontWeight = FontWeight.Medium, fontFamily = DmSans)
            }
        }
    }
}
