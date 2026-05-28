package com.example.braindump.ui.shared

import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.ListAlt
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalClipboardManager
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.hilt.navigation.compose.hiltViewModel
import com.example.braindump.ui.shared.components.AuthField
import com.example.braindump.ui.theme.*

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SharedListScreen(
    onNavigateBack: () -> Unit,
    viewModel: SharedListViewModel = hiltViewModel()
) {
    val currentList by viewModel.currentList.collectAsStateWithLifecycle()
    val myLists     by viewModel.myLists.collectAsStateWithLifecycle()
    val message     by viewModel.message.collectAsStateWithLifecycle()
    val shareCode   by viewModel.shareCode.collectAsStateWithLifecycle()
    val clipboard   = LocalClipboardManager.current

    val snackbarHostState = remember { SnackbarHostState() }
    var newItemText   by remember { mutableStateOf("") }
    var showCreate    by remember { mutableStateOf(false) }
    var showJoin      by remember { mutableStateOf(false) }
    var createTitle   by remember { mutableStateOf("") }
    var joinCode      by remember { mutableStateOf("") }

    LaunchedEffect(message) {
        message?.let { snackbarHostState.showSnackbar(it); viewModel.clearMessage() }
    }

    // Mostra código de convite ao criar lista
    LaunchedEffect(shareCode) {
        shareCode?.let {
            snackbarHostState.showSnackbar("Código: $it — compartilhe com quem quiser entrar")
        }
    }

    if (!viewModel.isLoggedIn) {
        // Usuário em modo local — funcionalidade indisponível
        Box(Modifier.fillMaxSize().background(Background), contentAlignment = Alignment.Center) {
            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                Icon(Icons.Default.Lock, null, tint = TextTertiary, modifier = Modifier.size(40.dp))
                Spacer(Modifier.height(12.dp))
                Text("listas compartilhadas requerem uma conta",
                    color = TextSecondary, fontSize = 14.sp, fontFamily = DmSans)
                Spacer(Modifier.height(4.dp))
                Text("entre com email nas configurações para usar esta função",
                    color = TextTertiary, fontSize = 12.sp, fontFamily = DmSans)
                Spacer(Modifier.height(20.dp))
                TextButton(onClick = onNavigateBack) {
                    Text("voltar", color = Accent, fontFamily = DmSans)
                }
            }
        }
        return
    }

    Scaffold(
        containerColor = Background,
        snackbarHost   = { SnackbarHost(snackbarHostState) },
        topBar = {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(Surface)
                    .padding(horizontal = 12.dp, vertical = 14.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    IconButton(onClick = {
                        if (currentList != null) viewModel.backToLists()
                        else onNavigateBack()
                    }) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, null, tint = TextPrimary)
                    }
                    Text(
                        text = currentList?.title ?: "listas compartilhadas",
                        color = TextPrimary, fontSize = 18.sp,
                        fontWeight = FontWeight.Medium, fontFamily = DmSans,
                        modifier = Modifier.padding(start = 4.dp)
                    )
                }
                // Botão de copiar código se estiver numa lista
                if (currentList != null) {
                    IconButton(onClick = {
                        clipboard.setText(AnnotatedString(currentList!!.id))
                        viewModel.clearMessage()
                    }) {
                        Icon(Icons.Default.ContentCopy, null, tint = TextSecondary, modifier = Modifier.size(20.dp))
                    }
                }
            }
        }
    ) { padding ->

        if (currentList == null) {
            // ── Tela inicial: minhas listas ──────────────────────────────
            Column(modifier = Modifier.fillMaxSize().padding(padding)) {
                HorizontalDivider(color = Border, thickness = 1.dp)

                // Código de acesso rápido
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(16.dp),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    OutlinedButton(
                        onClick = { showCreate = true },
                        modifier = Modifier.weight(1f),
                        shape    = RoundedCornerShape(10.dp),
                        colors   = ButtonDefaults.outlinedButtonColors(contentColor = Accent),
                        border   = androidx.compose.foundation.BorderStroke(1.dp, Accent)
                    ) {
                        Icon(Icons.Default.Add, null, modifier = Modifier.size(16.dp))
                        Spacer(Modifier.width(4.dp))
                        Text("nova lista", fontFamily = DmSans, fontSize = 13.sp)
                    }
                    OutlinedButton(
                        onClick = { showJoin = true },
                        modifier = Modifier.weight(1f),
                        shape    = RoundedCornerShape(10.dp),
                        colors   = ButtonDefaults.outlinedButtonColors(contentColor = TextSecondary),
                        border   = androidx.compose.foundation.BorderStroke(1.dp, Border)
                    ) {
                        Icon(Icons.Default.Link, null, modifier = Modifier.size(16.dp))
                        Spacer(Modifier.width(4.dp))
                        Text("entrar por código", fontFamily = DmSans, fontSize = 13.sp)
                    }
                }

                HorizontalDivider(color = Border, thickness = 1.dp)

                if (myLists.isEmpty()) {
                    Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                        Column(horizontalAlignment = Alignment.CenterHorizontally) {
                            Icon(Icons.AutoMirrored.Filled.ListAlt, null,
                                tint = TextTertiary, modifier = Modifier.size(36.dp))
                            Spacer(Modifier.height(10.dp))
                            Text("nenhuma lista ainda", color = TextTertiary,
                                fontSize = 14.sp, fontFamily = DmSans)
                        }
                    }
                } else {
                    LazyColumn(contentPadding = PaddingValues(vertical = 6.dp)) {
                        items(myLists, key = { it.id }) { list ->
                            ListItem(
                                headlineContent = {
                                    Text(list.title, color = TextPrimary,
                                        fontFamily = DmSans, fontWeight = FontWeight.Medium)
                                },
                                supportingContent = {
                                    Text("${list.items.size} itens · código: ${list.id}",
                                        color = TextTertiary, fontSize = 12.sp, fontFamily = DmSans)
                                },
                                leadingContent = {
                                    Box(
                                        modifier = Modifier.size(36.dp).clip(CircleShape)
                                            .background(Accent.copy(alpha = 0.15f)),
                                        contentAlignment = Alignment.Center
                                    ) {
                                        Icon(Icons.AutoMirrored.Filled.ListAlt, null,
                                            tint = Accent, modifier = Modifier.size(18.dp))
                                    }
                                },
                                modifier = Modifier.clickable { viewModel.openList(list.id) },
                                colors   = ListItemDefaults.colors(containerColor = Color.Transparent)
                            )
                            HorizontalDivider(color = Divider)
                        }
                    }
                }
            }
        } else {
            // ── Dentro de uma lista ──────────────────────────────────────
            val list = currentList!!
            val itemsList = list.items.values.toList()
            val done  = itemsList.count { it.checked }
            val total = itemsList.size

            Column(modifier = Modifier.fillMaxSize().padding(padding)) {
                // Progresso
                if (total > 0) {
                    LinearProgressIndicator(
                        progress = { done.toFloat() / total },
                        modifier = Modifier.fillMaxWidth(),
                        color    = Accent,
                        trackColor = SurfaceElevated
                    )
                    Text(
                        "$done de $total concluídos",
                        color = TextTertiary, fontSize = 10.sp, fontFamily = DmSans,
                        modifier = Modifier.padding(horizontal = 16.dp, vertical = 4.dp)
                    )
                }

                HorizontalDivider(color = Border, thickness = 1.dp)

                // Input para novo item
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp, vertical = 10.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    TextField(
                        value         = newItemText,
                        onValueChange = { newItemText = it },
                        modifier      = Modifier.weight(1f),
                        placeholder   = { Text("adicionar item...", color = TextTertiary, fontFamily = DmSans) },
                        colors        = TextFieldDefaults.colors(
                            focusedContainerColor   = SurfaceElevated,
                            unfocusedContainerColor = SurfaceElevated,
                            focusedTextColor        = TextPrimary,
                            unfocusedTextColor      = TextPrimary,
                            cursorColor             = Accent,
                            focusedIndicatorColor   = Color.Transparent,
                            unfocusedIndicatorColor = Color.Transparent
                        ),
                        shape         = RoundedCornerShape(10.dp),
                        singleLine    = true,
                        textStyle     = LocalTextStyle.current.copy(
                            fontSize = 14.sp, fontFamily = DmSans
                        ),
                        keyboardOptions = KeyboardOptions(imeAction = ImeAction.Send),
                        keyboardActions = KeyboardActions(
                            onSend = {
                                if (newItemText.isNotBlank()) {
                                    viewModel.addItem(newItemText.trim())
                                    newItemText = ""
                                }
                            }
                        )
                    )
                    IconButton(
                        onClick = {
                            if (newItemText.isNotBlank()) {
                                viewModel.addItem(newItemText.trim())
                                newItemText = ""
                            }
                        },
                        modifier = Modifier
                            .size(40.dp)
                            .background(Accent, CircleShape)
                    ) {
                        Icon(Icons.Default.Add, null, tint = AccentContent, modifier = Modifier.size(18.dp))
                    }
                }

                HorizontalDivider(color = Border, thickness = 1.dp)

                LazyColumn(
                    modifier       = Modifier.fillMaxSize(),
                    contentPadding = PaddingValues(vertical = 4.dp)
                ) {
                    // Itens pendentes
                    items(
                        itemsList.filter { !it.checked }
                            .sortedByDescending { it.createdAt },
                        key = { it.id }
                    ) { item ->
                        SharedItemRow(
                            text      = item.text,
                            checked   = false,
                            onCheck   = { viewModel.toggleItem(item.id, true) },
                            onDelete  = { viewModel.deleteItem(item.id) }
                        )
                    }

                    // Itens concluídos
                    val completed = itemsList.filter { it.checked }.sortedByDescending { it.createdAt }
                    if (completed.isNotEmpty()) {
                        item {
                            Text(
                                "concluídos",
                                color    = TextTertiary,
                                fontSize = 12.sp,
                                modifier = Modifier.padding(horizontal = 16.dp, vertical = 8.dp),
                                fontFamily = DmSans
                            )
                        }
                        items(completed, key = { it.id }) { item ->
                            SharedItemRow(
                                text      = item.text,
                                checked   = true,
                                onCheck   = { viewModel.toggleItem(item.id, false) },
                                onDelete  = { viewModel.deleteItem(item.id) }
                            )
                        }
                    }
                }
            }
        }
    }

    // Dialog Criar
    if (showCreate) {
        AlertDialog(
            onDismissRequest = { showCreate = false },
            title   = { Text("nova lista compartilhada", color = TextPrimary, fontFamily = DmSans) },
            text    = {
                AuthField(
                    value = createTitle,
                    onValueChange = { createTitle = it },
                    placeholder = "nome da lista"
                )
            },
            confirmButton = {
                TextButton(onClick = {
                    if (createTitle.isNotBlank()) {
                        viewModel.createList(createTitle.trim())
                        createTitle = ""
                        showCreate = false
                    }
                }) { Text("criar", color = Accent, fontFamily = DmSans) }
            },
            dismissButton = {
                TextButton(onClick = { showCreate = false }) {
                    Text("cancelar", color = TextSecondary, fontFamily = DmSans)
                }
            },
            containerColor = SurfaceElevated
        )
    }

    // Dialog Entrar
    if (showJoin) {
        AlertDialog(
            onDismissRequest = { showJoin = false },
            title   = { Text("entrar em lista", color = TextPrimary, fontFamily = DmSans) },
            text    = {
                AuthField(
                    value = joinCode,
                    onValueChange = { joinCode = it },
                    placeholder = "código da lista"
                )
            },
            confirmButton = {
                TextButton(onClick = {
                    if (joinCode.isNotBlank()) {
                        viewModel.joinList(joinCode.trim())
                        joinCode = ""
                        showJoin = false
                    }
                }) { Text("entrar", color = Accent, fontFamily = DmSans) }
            },
            dismissButton = {
                TextButton(onClick = { showJoin = false }) {
                    Text("cancelar", color = TextSecondary, fontFamily = DmSans)
                }
            },
            containerColor = SurfaceElevated
        )
    }
}

@Composable
fun SharedItemRow(
    text: String,
    checked: Boolean,
    onCheck: () -> Unit,
    onDelete: () -> Unit
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clickable { onCheck() }
            .padding(horizontal = 16.dp, vertical = 12.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Checkbox(
            checked = checked,
            onCheckedChange = { onCheck() },
            colors = CheckboxDefaults.colors(
                checkedColor   = Accent,
                uncheckedColor = TextSecondary,
                checkmarkColor = AccentContent
            )
        )
        Text(
            text       = text,
            modifier   = Modifier.weight(1f).padding(start = 8.dp),
            color      = if (checked) TextTertiary else TextPrimary,
            fontSize   = 15.sp,
            fontFamily = DmSans
        )
        IconButton(onClick = onDelete) {
            Icon(Icons.Default.DeleteOutline, null, tint = Danger.copy(alpha = 0.6f), modifier = Modifier.size(20.dp))
        }
    }
}
