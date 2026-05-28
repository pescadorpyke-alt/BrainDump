package com.example.braindump.ui.auth

import com.example.braindump.ui.shared.components.AuthField
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.hilt.navigation.compose.hiltViewModel
import com.example.braindump.ui.theme.*

@Composable
fun LocalUnlockScreen(
    onUnlocked: () -> Unit,
    viewModel: LocalAuthViewModel = hiltViewModel()
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    var password by remember { mutableStateOf("") }

    LaunchedEffect(uiState) {
        if (uiState is LocalAuthUiState.Success) {
            onUnlocked()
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
                text = "braindump",
                color = TextPrimary,
                fontSize = 32.sp,
                fontWeight = FontWeight.SemiBold,
                fontFamily = DmSans,
                letterSpacing = (-1).sp
            )
            Text(
                text = "digite sua senha para desbloquear",
                color = TextTertiary,
                fontSize = 13.sp,
                fontFamily = DmSans,
                modifier = Modifier.padding(top = 8.dp, bottom = 48.dp)
            )

            AuthField(
                value = password,
                onValueChange = { password = it },
                placeholder = "senha",
                visualTransformation = PasswordVisualTransformation()
            )

            if (uiState is LocalAuthUiState.Error) {
                Text(
                    text = (uiState as LocalAuthUiState.Error).message,
                    color = Danger,
                    fontSize = 13.sp,
                    fontFamily = DmSans,
                    modifier = Modifier.padding(top = 12.dp)
                )
            }

            Spacer(modifier = Modifier.height(32.dp))

            Button(
                onClick = { viewModel.unlockWithPassword(password) },
                modifier = Modifier
                    .fillMaxWidth()
                    .height(52.dp),
                shape = RoundedCornerShape(14.dp),
                colors = ButtonDefaults.buttonColors(
                    containerColor = Accent,
                    contentColor = AccentContent
                ),
                enabled = uiState !is LocalAuthUiState.Loading
            ) {
                if (uiState is LocalAuthUiState.Loading) {
                    CircularProgressIndicator(color = AccentContent, modifier = Modifier.size(20.dp), strokeWidth = 2.dp)
                } else {
                    Text("desbloquear", fontSize = 15.sp, fontWeight = FontWeight.Medium, fontFamily = DmSans)
                }
            }
        }
    }
}
