package com.example.braindump.ui.paywall

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.braindump.billing.ProFeature
import com.example.braindump.ui.theme.*

/**
 * Envolva qualquer feature Pro com este composable.
 * Se isPro=true, mostra o conteúdo normalmente.
 * Se isPro=false, mostra um overlay de bloqueio que navega para a Paywall.
 */
@Composable
fun ProGate(
    isPro: Boolean,
    feature: ProFeature,
    onNavigateToPaywall: () -> Unit,
    content: @Composable () -> Unit
) {
    if (isPro) {
        content()
    } else {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(12.dp))
                .background(Surface)
                .clickable { onNavigateToPaywall() }
                .padding(16.dp),
            contentAlignment = Alignment.Center
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Icon(
                    Icons.Default.Lock,
                    contentDescription = null,
                    tint = Accent,
                    modifier = Modifier.size(18.dp)
                )
                Column {
                    Text(
                        "recurso Pro",
                        color = Accent,
                        fontSize = 12.sp,
                        fontWeight = FontWeight.Bold,
                        fontFamily = DmSans
                    )
                    Text(
                        feature.displayName,
                        color = TextTertiary,
                        fontSize = 13.sp,
                        fontFamily = DmSans
                    )
                }
            }
        }
    }
}
