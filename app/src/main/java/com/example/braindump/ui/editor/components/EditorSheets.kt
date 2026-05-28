package com.example.braindump.ui.editor.components

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ContentCopy
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalClipboardManager
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.braindump.data.local.NoteVersionEntity
import com.example.braindump.ui.editor.NoteEditorViewModel.ShareUiState
import com.example.braindump.ui.theme.*

/**
 * Bottom sheets / dialogs do editor extraídos do monolítico
 * `NoteEditorScreen.kt`. Cada um é triggado por flag boolean ou state do VM.
 */

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun HistoryVersionsSheet(
    isPro: Boolean,
    versions: List<NoteVersionEntity>,
    onDismiss: () -> Unit,
    onRestoreVersion: (NoteVersionEntity) -> Unit,
    onNavigateToPaywall: () -> Unit
) {
    ModalBottomSheet(onDismissRequest = onDismiss, containerColor = Surface) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 20.dp)
                .padding(bottom = 32.dp)
        ) {
            Text(
                "histórico de versões",
                color = TextPrimary,
                fontSize = 16.sp,
                fontFamily = DmSans,
                modifier = Modifier.padding(bottom = 16.dp)
            )

            when {
                !isPro -> ProGate(onNavigateToPaywall = {
                    onDismiss()
                    onNavigateToPaywall()
                })
                versions.isEmpty() -> Text(
                    "nenhuma versão anterior salva ainda.",
                    color = TextTertiary, fontSize = 13.sp, fontFamily = DmSans
                )
                else -> LazyColumn(
                    verticalArrangement = Arrangement.spacedBy(8.dp),
                    modifier = Modifier.heightIn(max = 400.dp)
                ) {
                    items(versions) { version ->
                        VersionCard(version = version, onClick = { onRestoreVersion(version) })
                    }
                }
            }
        }
    }
}

@Composable
private fun ProGate(onNavigateToPaywall: () -> Unit) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .background(Background, RoundedCornerShape(12.dp))
            .padding(16.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        Icon(Icons.Default.Lock, null, tint = Accent, modifier = Modifier.size(28.dp))
        Text("recurso Pro", color = Accent, fontSize = 14.sp, fontFamily = DmSans)
        Text(
            "assine por US\$ 1/mês para acessar o histórico de versões",
            color = TextTertiary, fontSize = 13.sp, fontFamily = DmSans
        )
        Button(
            onClick = onNavigateToPaywall,
            shape = RoundedCornerShape(10.dp),
            colors = ButtonDefaults.buttonColors(containerColor = Accent)
        ) {
            Text("ver planos", color = Color.Black, fontFamily = DmSans)
        }
    }
}

@Composable
fun RemovePasswordConfirmDialog(
    onConfirm: () -> Unit,
    onDismiss: () -> Unit
) {
    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Remover senha?", fontFamily = DmSans) },
        text  = { Text("A nota ficará acessível sem senha.", fontFamily = DmSans) },
        confirmButton = {
            TextButton(onClick = onConfirm) { Text("Remover", color = Accent) }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) { Text("Cancelar") }
        }
    )
}

/**
 * Dialog de compartilhamento. Consome o `ShareUiState` sealed do ViewModel —
 * antes recebia 3 flows separados (link/loading/error) que permitiam combinações
 * ilegais (`loading=true E error=preenchido` ao mesmo tempo).
 */
@Composable
fun ShareLinkDialog(
    state: ShareUiState,
    onDismiss: () -> Unit
) {
    val clipboardManager = LocalClipboardManager.current

    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor   = Surface,
        title            = { Text("compartilhar nota", color = TextPrimary, fontFamily = DmSans) },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                when (state) {
                    ShareUiState.Idle -> Unit
                    ShareUiState.Loading -> Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        CircularProgressIndicator(modifier = Modifier.size(20.dp), color = Accent)
                        Text("gerando link…", color = TextTertiary, fontFamily = DmSans)
                    }
                    is ShareUiState.Error -> Text(
                        state.message, color = MaterialTheme.colorScheme.error,
                        fontFamily = DmSans, fontSize = 13.sp
                    )
                    is ShareUiState.Ready -> ReadyContent(state.url, clipboardManager)
                }
            }
        },
        confirmButton = {
            TextButton(onClick = onDismiss) {
                Text("fechar", color = Accent, fontFamily = DmSans)
            }
        }
    )
}

@Composable
private fun ReadyContent(
    url: String,
    clipboardManager: androidx.compose.ui.platform.ClipboardManager
) {
    Text(
        "link gerado com sucesso. qualquer pessoa com o link pode ler a nota.",
        color = TextSecondary, fontSize = 13.sp, fontFamily = DmSans, lineHeight = 19.sp
    )
    OutlinedTextField(
        value         = url,
        onValueChange = {},
        readOnly      = true,
        modifier      = Modifier.fillMaxWidth(),
        textStyle     = TextStyle(color = Accent, fontSize = 13.sp, fontFamily = DmSans),
        trailingIcon  = {
            IconButton(onClick = { clipboardManager.setText(AnnotatedString(url)) }) {
                Icon(Icons.Default.ContentCopy, null, tint = Accent)
            }
        },
        colors = OutlinedTextFieldDefaults.colors(
            focusedBorderColor   = Accent,
            unfocusedBorderColor = Border
        )
    )
}
