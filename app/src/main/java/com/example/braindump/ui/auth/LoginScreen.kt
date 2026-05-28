package com.example.braindump.ui.auth

import com.example.braindump.ui.shared.components.AuthField
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.focus.FocusDirection
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.hilt.navigation.compose.hiltViewModel
import com.example.braindump.ui.theme.*

private val FieldShape = RoundedCornerShape(14.dp)

@Composable
fun LoginScreen(
    onNavigateToRegister: () -> Unit,
    onLoginSuccess: () -> Unit,
    viewModel: AuthViewModel = hiltViewModel()
) {
    val uiState     by viewModel.uiState.collectAsStateWithLifecycle()
    val focusManager = LocalFocusManager.current

    var email    by remember { mutableStateOf("") }
    var password by remember { mutableStateOf("") }
    var showResetDialog by remember { mutableStateOf(false) }
    var resetEmail      by remember { mutableStateOf("") }
    var resetSent       by remember { mutableStateOf(false) }

    LaunchedEffect(uiState) {
        if (uiState is AuthUiState.Success) {
            onLoginSuccess()
            viewModel.clearError()
        }
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(Background),
        contentAlignment = Alignment.Center
    ) {
        @Suppress("TextLiteralCorrection")
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 28.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            // Marca
            Text(
                text          = "braindump",
                color         = TextPrimary,
                fontSize      = 32.sp,
                fontWeight    = FontWeight.SemiBold,
                fontFamily    = DmSans,
                letterSpacing = (-1).sp
            )
            Spacer(modifier = Modifier.height(6.dp))
            Text(
                text      = "suas ideias, organizadas",
                color     = TextTertiary,
                fontSize  = 13.sp,
                fontFamily = DmSans
            )

            Spacer(modifier = Modifier.height(48.dp))

            // Campo e-mail
            AuthField(
                value         = email,
                onValueChange = { email = it },
                placeholder   = "email",
                keyboardOptions = KeyboardOptions(
                    keyboardType = KeyboardType.Email,
                    imeAction    = ImeAction.Next
                ),
                keyboardActions = KeyboardActions(
                    onNext = { focusManager.moveFocus(FocusDirection.Down) }
                )
            )

            Spacer(modifier = Modifier.height(10.dp))

            // Campo senha
            AuthField(
                value                  = password,
                onValueChange          = { password = it },
                placeholder            = "senha",
                visualTransformation   = PasswordVisualTransformation(),
                keyboardOptions        = KeyboardOptions(
                    keyboardType = KeyboardType.Password,
                    imeAction    = ImeAction.Done
                ),
                keyboardActions = KeyboardActions(
                    onDone = {
                        focusManager.clearFocus()
                        viewModel.login(email, password)
                    }
                )
            )

            // Erro
            if (uiState is AuthUiState.Error) {
                Spacer(modifier = Modifier.height(10.dp))
                Text(
                    text      = (uiState as AuthUiState.Error).message,
                    color     = Danger,
                    fontSize  = 13.sp,
                    fontFamily = DmSans
                )
            }

            Spacer(modifier = Modifier.height(20.dp))

            // Botão entrar
            Button(
                onClick  = { viewModel.login(email, password) },
                modifier = Modifier
                    .fillMaxWidth()
                    .height(52.dp),
                enabled  = uiState !is AuthUiState.Loading,
                shape    = FieldShape,
                colors   = ButtonDefaults.buttonColors(
                    containerColor = TextPrimary,
                    contentColor   = Background
                )
            ) {
                if (uiState is AuthUiState.Loading) {
                    CircularProgressIndicator(
                        modifier    = Modifier.size(20.dp),
                        color       = Background,
                        strokeWidth = 2.dp
                    )
                } else {
                    Text(
                        "entrar",
                        fontSize   = 15.sp,
                        fontWeight = FontWeight.Medium,
                        fontFamily = DmSans
                    )
                }
            }

            Spacer(modifier = Modifier.height(20.dp))

            // Links
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                TextButton(onClick = onNavigateToRegister, contentPadding = PaddingValues(0.dp)) {
                    Text("criar conta", color = TextSecondary, fontSize = 14.sp, fontFamily = DmSans)
                }
                TextButton(onClick = { showResetDialog = true }, contentPadding = PaddingValues(0.dp)) {
                    Text("esqueci a senha", color = TextTertiary, fontSize = 13.sp, fontFamily = DmSans)
                }
            }
        }
    }

    // Dialog reset
    if (showResetDialog) {
        AlertDialog(
            onDismissRequest = { showResetDialog = false },
            title = { Text("Redefinir senha", color = TextPrimary, fontFamily = DmSans) },
            text = {
                if (resetSent) {
                    Text(
                        "Email enviado! Verifique sua caixa de entrada.",
                        color = TextSecondary, fontFamily = DmSans
                    )
                } else {
                    AuthField(
                        value         = resetEmail,
                        onValueChange = { resetEmail = it },
                        placeholder   = "seu email",
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Email)
                    )
                }
            },
            confirmButton = {
                if (!resetSent) {
                    TextButton(onClick = { viewModel.resetPassword(resetEmail); resetSent = true }) {
                        Text("enviar", color = TextPrimary, fontFamily = DmSans)
                    }
                } else {
                    TextButton(onClick = { showResetDialog = false; resetSent = false }) {
                        Text("fechar", color = TextPrimary, fontFamily = DmSans)
                    }
                }
            },
            dismissButton = {
                if (!resetSent) {
                    TextButton(onClick = { showResetDialog = false }) {
                        Text("cancelar", color = TextSecondary, fontFamily = DmSans)
                    }
                }
            },
            containerColor = SurfaceElevated
        )
    }
}


