package com.example.braindump.ui.auth

import com.example.braindump.ui.shared.components.AuthField
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.focus.FocusDirection
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.hilt.navigation.compose.hiltViewModel
import com.example.braindump.ui.theme.*

@Composable
fun RegisterScreen(
    onNavigateToLogin: () -> Unit,
    onRegisterSuccess: () -> Unit,
    viewModel: AuthViewModel = hiltViewModel()
) {
    val uiState      by viewModel.uiState.collectAsStateWithLifecycle()
    val focusManager = LocalFocusManager.current

    var email    by remember { mutableStateOf("") }
    var password by remember { mutableStateOf("") }
    var confirm  by remember { mutableStateOf("") }

    LaunchedEffect(uiState) {
        if (uiState is AuthUiState.Success) {
            onRegisterSuccess()
            viewModel.clearError()
        }
    }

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
                text          = "criar conta",
                color         = TextPrimary,
                fontSize      = 28.sp,
                fontWeight    = FontWeight.SemiBold,
                fontFamily    = DmSans,
                letterSpacing = (-0.5).sp,
                modifier      = Modifier.padding(bottom = 8.dp)
            )
            Text(
                text       = "preencha os dados abaixo",
                color      = TextTertiary,
                fontSize   = 13.sp,
                fontFamily = DmSans,
                modifier   = Modifier.padding(bottom = 40.dp)
            )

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
            AuthField(
                value                = password,
                onValueChange        = { password = it },
                placeholder          = "senha",
                visualTransformation = PasswordVisualTransformation(),
                keyboardOptions      = KeyboardOptions(
                    keyboardType = KeyboardType.Password,
                    imeAction    = ImeAction.Next
                ),
                keyboardActions = KeyboardActions(
                    onNext = { focusManager.moveFocus(FocusDirection.Down) }
                )
            )
            Spacer(modifier = Modifier.height(10.dp))
            AuthField(
                value                = confirm,
                onValueChange        = { confirm = it },
                placeholder          = "confirmar senha",
                visualTransformation = PasswordVisualTransformation(),
                keyboardOptions      = KeyboardOptions(
                    keyboardType = KeyboardType.Password,
                    imeAction    = ImeAction.Done
                ),
                keyboardActions = KeyboardActions(
                    onDone = {
                        focusManager.clearFocus()
                        viewModel.register(email, password, confirm)
                    }
                )
            )

            if (uiState is AuthUiState.Error) {
                Spacer(modifier = Modifier.height(10.dp))
                Text(
                    text       = (uiState as AuthUiState.Error).message,
                    color      = Danger,
                    fontSize   = 13.sp,
                    fontFamily = DmSans
                )
            }

            Spacer(modifier = Modifier.height(20.dp))

            Button(
                onClick  = { viewModel.register(email, password, confirm) },
                modifier = Modifier
                    .fillMaxWidth()
                    .height(52.dp),
                enabled  = uiState !is AuthUiState.Loading,
                shape    = RoundedCornerShape(14.dp),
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
                        "cadastrar",
                        fontSize   = 15.sp,
                        fontWeight = FontWeight.Medium,
                        fontFamily = DmSans
                    )
                }
            }

            Spacer(modifier = Modifier.height(16.dp))

            TextButton(onClick = onNavigateToLogin, contentPadding = PaddingValues(0.dp)) {
                Text(
                    "já tenho conta",
                    color      = TextSecondary,
                    fontSize   = 14.sp,
                    fontFamily = DmSans
                )
            }
        }
    }
}
