package com.example.braindump.ui.shared

import androidx.compose.material3.HorizontalDivider
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import com.example.braindump.ui.theme.Border

/**
 * Divisor padrão. (O estilo "Gothic" tinha um ornamento ◆ aqui, mas foi
 * descontinuado — sobrou só o divider simples.)
 */
@Composable
fun StyledDivider(modifier: Modifier = Modifier) {
    HorizontalDivider(color = Border, modifier = modifier)
}
