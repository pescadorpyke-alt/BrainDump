package com.example.braindump.ui.security

import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInVertically
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Fingerprint
import androidx.compose.material.icons.outlined.Lock
import androidx.compose.material.icons.outlined.Visibility
import androidx.compose.material.icons.outlined.VisibilityOff
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.fragment.app.FragmentActivity
import androidx.hilt.navigation.compose.hiltViewModel
import com.example.braindump.biometric.BiometricAuthManager

/**
 * Tela de desbloqueio do Modo Privado.
 */
@Composable
fun UnlockScreen(
    onUnlocked: () -> Unit,
    onWiped: () -> Unit,
    viewModel: UnlockViewModel = hiltViewModel()
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    val event by viewModel.events.collectAsStateWithLifecycle()

    val context = LocalContext.current
    val activity = context as FragmentActivity

    val biometricManager = remember { BiometricAuthManager(activity, context) }

    LaunchedEffect(event) {
        when (event) {
            is UnlockEvent.NavigateToHome -> { onUnlocked(); viewModel.onEventConsumed() }
            is UnlockEvent.WipeCompleted  -> { onWiped(); viewModel.onEventConsumed() }
            is UnlockEvent.ShowBiometricPrompt -> {
                val cipher = (event as UnlockEvent.ShowBiometricPrompt).decryptCipher
                biometricManager.promptForUnlock(cipher) { result ->
                    viewModel.onBiometricResult(result)
                }
                viewModel.onEventConsumed()
            }
            null -> {}
        }
    }

    LaunchedEffect(Unit) {
        viewModel.initialize()
    }

    UnlockContent(
        uiState = uiState,
        onPasswordSubmit = viewModel::onPasswordSubmit,
        onBiometricRetry = viewModel::triggerBiometricPrompt
    )
}

@Composable
private fun UnlockContent(
    uiState: UnlockUiState,
    onPasswordSubmit: (String) -> Unit,
    onBiometricRetry: () -> Unit
) {
    var password by remember { mutableStateOf("") }
    var passwordVisible by remember { mutableStateOf(false) }
    val focusRequester = remember { FocusRequester() }

    Box(
        modifier = Modifier.fillMaxSize(),
        contentAlignment = Alignment.Center
    ) {
        if (uiState.isLoading) {
            CircularProgressIndicator()
            return@Box
        }

        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 40.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(24.dp)
        ) {

            Icon(
                imageVector = Icons.Outlined.Lock,
                contentDescription = null,
                modifier = Modifier.size(48.dp),
                tint = MaterialTheme.colorScheme.primary
            )

            Text(
                text = "BrainDump",
                style = MaterialTheme.typography.headlineSmall
            )

            if (uiState.biometricError != null) {
                Text(
                    text = uiState.biometricError,
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.error,
                    textAlign = TextAlign.Center
                )
            }

            AnimatedVisibility(
                visible = uiState.showPasswordFallback ||
                          uiState.mode == UnlockMode.PASSWORD_ONLY ||
                          uiState.mode == UnlockMode.PASSWORD_FALLBACK,
                enter = fadeIn() + slideInVertically(),
                exit = fadeOut()
            ) {
                Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                    OutlinedTextField(
                        value = password,
                        onValueChange = { password = it },
                        label = { Text("Senha") },
                        singleLine = true,
                        isError = uiState.passwordError != null,
                        supportingText = {
                            uiState.passwordError?.let {
                                Text(it, color = MaterialTheme.colorScheme.error)
                            }
                        },
                        visualTransformation = if (passwordVisible)
                            VisualTransformation.None
                        else
                            PasswordVisualTransformation(),
                        keyboardOptions = KeyboardOptions(
                            keyboardType = KeyboardType.Password,
                            imeAction = ImeAction.Done
                        ),
                        keyboardActions = KeyboardActions(
                            onDone = { if (password.isNotBlank()) onPasswordSubmit(password) }
                        ),
                        trailingIcon = {
                            IconButton(onClick = { passwordVisible = !passwordVisible }) {
                                Icon(
                                    imageVector = if (passwordVisible)
                                        Icons.Outlined.VisibilityOff
                                    else
                                        Icons.Outlined.Visibility,
                                    contentDescription = if (passwordVisible)
                                        "Ocultar senha" else "Mostrar senha"
                                )
                            }
                        },
                        modifier = Modifier
                            .fillMaxWidth()
                            .focusRequester(focusRequester)
                    )

                    Button(
                        onClick = { if (password.isNotBlank()) onPasswordSubmit(password) },
                        modifier = Modifier.fillMaxWidth(),
                        enabled = password.isNotBlank()
                    ) {
                        Text("Desbloquear")
                    }

                    if (uiState.remainingAttempts != null && uiState.remainingAttempts <= 3) {
                        Text(
                            text = "Atenção: após ${uiState.remainingAttempts} tentativas incorretas, " +
                                   "todos os dados serão apagados permanentemente.",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.error,
                            textAlign = TextAlign.Center
                        )
                    }
                }

                LaunchedEffect(Unit) { focusRequester.requestFocus() }
            }

            AnimatedVisibility(
                visible = uiState.mode == UnlockMode.BIOMETRIC && !uiState.showPasswordFallback
            ) {
                Column(
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(16.dp)
                ) {
                    Text(
                        text = "Toque no sensor de impressão digital",
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        textAlign = TextAlign.Center
                    )

                    FilledTonalIconButton(
                        onClick = onBiometricRetry,
                        modifier = Modifier.size(72.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Outlined.Fingerprint,
                            contentDescription = "Autenticar com impressão digital",
                            modifier = Modifier.size(40.dp)
                        )
                    }

                    TextButton(onClick = onBiometricRetry) {
                        Text("Tentar novamente")
                    }
                }
            }
        }
    }
}
