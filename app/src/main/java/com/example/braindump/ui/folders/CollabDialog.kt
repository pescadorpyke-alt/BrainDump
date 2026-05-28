package com.example.braindump.ui.folders

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ContentCopy
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.platform.LocalClipboardManager
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.braindump.domain.model.Folder
import com.example.braindump.ui.theme.*

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun CollabDialog(
    folder:       Folder?,
    collabCode:   String?,
    collabLoading: Boolean,
    collabError:  String?,
    joinResult:   String?,
    onShareFolder: (Folder) -> Unit,
    onJoinFolder:  (String) -> Unit,
    onDismiss:     () -> Unit
) {
    var selectedTab by remember { mutableIntStateOf(0) }
    var joinCode    by remember { mutableStateOf("") }

    val clipboard = LocalClipboardManager.current

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        containerColor   = Surface,
        dragHandle       = { BottomSheetDefaults.DragHandle(color = Border) }
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 20.dp)
                .padding(bottom = 40.dp)
        ) {
            Text(
                "colaboração de pasta",
                color      = TextPrimary,
                fontSize   = 16.sp,
                fontWeight = FontWeight.Medium,
                fontFamily = DmSans,
                modifier   = Modifier.padding(bottom = 16.dp)
            )

            // Tabs
            TabRow(
                selectedTabIndex = selectedTab,
                containerColor   = SurfaceElevated,
                contentColor     = Accent
            ) {
                Tab(
                    selected = selectedTab == 0,
                    onClick  = { selectedTab = 0 },
                    text     = { Text("compartilhar", fontFamily = DmSans, fontSize = 13.sp) }
                )
                Tab(
                    selected = selectedTab == 1,
                    onClick  = { selectedTab = 1 },
                    text     = { Text("entrar por código", fontFamily = DmSans, fontSize = 13.sp) }
                )
            }

            Spacer(Modifier.height(20.dp))

            when (selectedTab) {
                0 -> {
                    // ── Aba: compartilhar pasta ──────────────────────────────
                    if (folder == null) {
                        Text(
                            "selecione uma pasta para compartilhar",
                            color = TextTertiary, fontSize = 13.sp, fontFamily = DmSans
                        )
                    } else if (collabLoading) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(12.dp)
                        ) {
                            CircularProgressIndicator(modifier = Modifier.size(20.dp), color = Accent)
                            Text("gerando código…", color = TextTertiary, fontFamily = DmSans)
                        }
                    } else if (collabError != null) {
                        Text(collabError, color = MaterialTheme.colorScheme.error, fontSize = 13.sp, fontFamily = DmSans)
                    } else if (collabCode != null) {
                        // Mostrar código
                        Text(
                            "compartilhe este código de 6 dígitos:",
                            color = TextSecondary, fontSize = 13.sp, fontFamily = DmSans
                        )
                        Spacer(Modifier.height(12.dp))
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .background(SurfaceElevated, RoundedCornerShape(12.dp))
                                .padding(16.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Text(
                                collabCode,
                                color      = Accent,
                                fontSize   = 28.sp,
                                fontWeight = FontWeight.Bold,
                                fontFamily = DmSans,
                                letterSpacing = 6.sp
                            )
                            IconButton(onClick = {
                                clipboard.setText(AnnotatedString(collabCode))
                            }) {
                                Icon(Icons.Default.ContentCopy, null, tint = Accent)
                            }
                        }
                        Spacer(Modifier.height(8.dp))
                        Text(
                            "o código expira após 24 horas",
                            color = TextTertiary, fontSize = 11.sp, fontFamily = DmSans
                        )
                    } else {
                        // Ainda não gerado
                        Text(
                            "pasta: ${folder.name}",
                            color = TextPrimary, fontSize = 14.sp, fontFamily = DmSans,
                            modifier = Modifier.padding(bottom = 12.dp)
                        )
                        Text(
                            "gere um código de 6 dígitos para que outras pessoas possam importar esta pasta e suas notas.",
                            color = TextSecondary, fontSize = 13.sp, fontFamily = DmSans, lineHeight = 19.sp
                        )
                        Spacer(Modifier.height(16.dp))
                        Button(
                            onClick  = { onShareFolder(folder) },
                            modifier = Modifier.fillMaxWidth(),
                            colors   = ButtonDefaults.buttonColors(containerColor = Accent),
                            shape    = RoundedCornerShape(12.dp)
                        ) {
                            Text("gerar código", color = AccentContent, fontFamily = DmSans, fontWeight = FontWeight.Medium)
                        }
                    }
                }
                1 -> {
                    // ── Aba: entrar por código ────────────────────────────────
                    if (joinResult != null) {
                        Text(
                            "✓ pasta \"$joinResult\" importada com sucesso!",
                            color = Accent, fontSize = 14.sp, fontFamily = DmSans
                        )
                    } else {
                        Text(
                            "insira o código de 6 dígitos para importar uma pasta compartilhada:",
                            color = TextSecondary, fontSize = 13.sp, fontFamily = DmSans, lineHeight = 19.sp
                        )
                        Spacer(Modifier.height(16.dp))

                        // Campo para o código
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .background(SurfaceElevated, RoundedCornerShape(12.dp))
                                .padding(16.dp)
                        ) {
                            BasicTextField(
                                value         = joinCode,
                                onValueChange = { if (it.length <= 6) joinCode = it.filter { c -> c.isDigit() } },
                                modifier      = Modifier.fillMaxWidth(),
                                textStyle     = TextStyle(
                                    color       = if (joinCode.isEmpty()) TextTertiary else TextPrimary,
                                    fontSize    = 28.sp,
                                    fontWeight  = FontWeight.Bold,
                                    fontFamily  = DmSans,
                                    letterSpacing = 6.sp,
                                    textAlign   = TextAlign.Center
                                ),
                                cursorBrush   = SolidColor(Accent),
                                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                                decorationBox = { inner ->
                                    if (joinCode.isEmpty()) {
                                        Text(
                                            "000000",
                                            color      = TextTertiary,
                                            fontSize   = 28.sp,
                                            fontWeight = FontWeight.Bold,
                                            fontFamily = DmSans,
                                            letterSpacing = 6.sp,
                                            textAlign  = TextAlign.Center,
                                            modifier   = Modifier.fillMaxWidth()
                                        )
                                    }
                                    inner()
                                }
                            )
                        }

                        if (collabError != null) {
                            Spacer(Modifier.height(8.dp))
                            Text(collabError, color = MaterialTheme.colorScheme.error, fontSize = 12.sp, fontFamily = DmSans)
                        }

                        Spacer(Modifier.height(16.dp))

                        Button(
                            onClick  = { if (joinCode.length == 6) onJoinFolder(joinCode) },
                            enabled  = joinCode.length == 6 && !collabLoading,
                            modifier = Modifier.fillMaxWidth(),
                            colors   = ButtonDefaults.buttonColors(containerColor = Accent),
                            shape    = RoundedCornerShape(12.dp)
                        ) {
                            if (collabLoading) {
                                CircularProgressIndicator(modifier = Modifier.size(18.dp), color = AccentContent)
                            } else {
                                Text("importar pasta", color = AccentContent, fontFamily = DmSans, fontWeight = FontWeight.Medium)
                            }
                        }
                    }
                }
            }
        }
    }
}
