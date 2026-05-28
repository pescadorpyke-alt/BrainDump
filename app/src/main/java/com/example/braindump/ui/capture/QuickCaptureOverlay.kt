package com.example.braindump.ui.capture

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Close
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.TextFieldValue
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.braindump.ui.theme.*

/**
 * Overlay reutilizável de captura rápida — usado pelo `ShakeCaptureActivity`
 * (vazio) e pelo `ShareReceiverActivity` (pré-preenchido com texto compartilhado).
 *
 * @param initialText texto pré-preenchido. Quando não-vazio, o cursor vai pro fim.
 * @param title cabeçalho ("captura rápida" / "salvar do compartilhamento" / etc).
 */
@Composable
fun QuickCaptureOverlay(
    onDismiss:   () -> Unit,
    onSave:      (String) -> Unit,
    initialText: String = "",
    title:       String = "captura rápida"
) {
    var fieldValue by remember {
        mutableStateOf(TextFieldValue(initialText, selection = androidx.compose.ui.text.TextRange(initialText.length)))
    }
    val focusRequester = remember { FocusRequester() }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(Color(0xCC000000)),
        contentAlignment = Alignment.BottomCenter
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(topStart = 20.dp, topEnd = 20.dp))
                .background(Surface)
                .padding(20.dp)
                .navigationBarsPadding()
                .imePadding()
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Text(
                    title,
                    color      = TextPrimary,
                    fontSize   = 16.sp,
                    fontWeight = FontWeight.Medium,
                    fontFamily = DmSans
                )
                IconButton(onClick = onDismiss) {
                    Icon(Icons.Default.Close, contentDescription = "Fechar", tint = TextTertiary)
                }
            }

            Spacer(Modifier.height(12.dp))

            BasicTextField(
                value         = fieldValue,
                onValueChange = { fieldValue = it },
                modifier      = Modifier
                    .fillMaxWidth()
                    .heightIn(min = 120.dp)
                    .focusRequester(focusRequester),
                textStyle     = TextStyle(
                    color      = TextPrimary,
                    fontSize   = 15.sp,
                    fontFamily = DmSans,
                    lineHeight = 22.sp
                ),
                cursorBrush   = SolidColor(Accent),
                decorationBox = { inner ->
                    if (fieldValue.text.isEmpty()) {
                        Text(
                            "escreva aqui sua ideia…",
                            color      = TextTertiary,
                            fontSize   = 15.sp,
                            fontFamily = DmSans
                        )
                    }
                    inner()
                }
            )

            Spacer(Modifier.height(16.dp))

            Button(
                onClick = {
                    val txt = fieldValue.text
                    if (txt.isNotBlank()) onSave(txt) else onDismiss()
                },
                modifier = Modifier.fillMaxWidth(),
                colors   = ButtonDefaults.buttonColors(
                    containerColor = Accent,
                    contentColor   = AccentContent
                ),
                shape    = RoundedCornerShape(12.dp)
            ) {
                Text(
                    if (fieldValue.text.isBlank()) "descartar" else "salvar nota",
                    fontSize   = 14.sp,
                    fontFamily = DmSans,
                    fontWeight = FontWeight.Medium
                )
            }
        }
    }

    LaunchedEffect(Unit) { focusRequester.requestFocus() }
}
