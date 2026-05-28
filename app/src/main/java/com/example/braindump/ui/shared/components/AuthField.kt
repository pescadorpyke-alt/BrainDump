package com.example.braindump.ui.shared.components

import androidx.compose.foundation.border
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.LocalTextStyle
import androidx.compose.material3.TextField
import androidx.compose.material3.TextFieldDefaults
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.braindump.ui.theme.Border
import com.example.braindump.ui.theme.DmSans
import com.example.braindump.ui.theme.Surface
import com.example.braindump.ui.theme.TextPrimary
import com.example.braindump.ui.theme.TextTertiary

internal val AuthFieldShape = RoundedCornerShape(14.dp)

/**
 * Campo de texto padrão do app (auth, dialogs, formulários). Antes vivia em
 * `LoginScreen.kt` e era importado de lá por 4+ telas — agora mora em
 * `ui/shared/components/` que é o lugar canônico para Composables compartilhados.
 */
@Composable
fun AuthField(
    value: String,
    onValueChange: (String) -> Unit,
    placeholder: String,
    visualTransformation: VisualTransformation = VisualTransformation.None,
    keyboardOptions: KeyboardOptions = KeyboardOptions.Default,
    keyboardActions: KeyboardActions = KeyboardActions.Default,
) {
    TextField(
        value = value,
        onValueChange = onValueChange,
        modifier = Modifier
            .fillMaxWidth()
            .clip(AuthFieldShape)
            .border(1.dp, Border, AuthFieldShape),
        placeholder = {
            androidx.compose.material3.Text(
                placeholder, color = TextTertiary, fontSize = 15.sp, fontFamily = DmSans
            )
        },
        visualTransformation = visualTransformation,
        keyboardOptions = keyboardOptions,
        keyboardActions = keyboardActions,
        singleLine = true,
        colors = authTextFieldColors(),
        textStyle = LocalTextStyle.current.copy(
            fontSize = 15.sp, fontFamily = DmSans, color = TextPrimary
        )
    )
}

@Composable
fun authTextFieldColors() = TextFieldDefaults.colors(
    focusedContainerColor   = Surface,
    unfocusedContainerColor = Surface,
    focusedTextColor        = TextPrimary,
    unfocusedTextColor      = TextPrimary,
    cursorColor             = TextPrimary,
    focusedIndicatorColor   = Color.Transparent,
    unfocusedIndicatorColor = Color.Transparent
)
