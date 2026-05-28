package com.example.braindump.ui.folders

import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.GroupAdd
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.hilt.navigation.compose.hiltViewModel
import com.example.braindump.domain.model.Folder
import com.example.braindump.domain.model.Note
import com.example.braindump.ui.shared.components.AuthField
import com.example.braindump.ui.theme.*
import com.example.braindump.utils.formatRelativeTime

private val ChipShape = RoundedCornerShape(10.dp)

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun FolderScreen(
    onNavigateBack: () -> Unit,
    viewModel: FolderViewModel = hiltViewModel()
) {
    val folders          by viewModel.folders.collectAsStateWithLifecycle()
    val selectedFolderId by viewModel.selectedFolderId.collectAsStateWithLifecycle()
    val notes            by viewModel.notesForSelectedFolder.collectAsStateWithLifecycle()
    val collabCode       by viewModel.collabCode.collectAsStateWithLifecycle()
    val collabLoading    by viewModel.collabLoading.collectAsStateWithLifecycle()
    val collabError      by viewModel.collabError.collectAsStateWithLifecycle()
    val joinResult       by viewModel.joinResult.collectAsStateWithLifecycle()

    var showAddFolderDialog by remember { mutableStateOf(false) }
    var folderToDelete      by remember { mutableStateOf<Folder?>(null) }
    var folderToRename      by remember { mutableStateOf<Folder?>(null) }
    var showCollabDialog    by remember { mutableStateOf(false) }

    Scaffold(
        containerColor = Background,
        topBar = {
            @Suppress("TextLiteralCorrection")
            TopAppBar(
                title = {
                    Text(
                        "pastas",
                        color      = TextPrimary,
                        fontFamily = DmSans,
                        fontWeight = FontWeight.Medium
                    )
                },
                navigationIcon = {
                    IconButton(onClick = onNavigateBack) {
                        Icon(
                            Icons.AutoMirrored.Filled.ArrowBack,
                            contentDescription = "Voltar",
                            tint = TextPrimary
                        )
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(containerColor = Surface),
                actions = {
                    // Botão de colaboração
                    IconButton(onClick = { showCollabDialog = true }) {
                        Icon(Icons.Default.GroupAdd, contentDescription = "Colaborar", tint = TextPrimary)
                    }
                    // Contador de notas na pasta selecionada
                    if (notes.isNotEmpty()) {
                        Text(
                            text      = "${notes.size}",
                            color     = TextTertiary,
                            fontSize  = 12.sp,
                            fontFamily = DmSans,
                            modifier  = Modifier.padding(end = 16.dp)
                        )
                    }
                }
            )
        },
        floatingActionButton = {
            FloatingActionButton(
                onClick        = { showAddFolderDialog = true },
                containerColor = Accent,
                contentColor   = AccentContent,
                shape          = RoundedCornerShape(14.dp)
            ) {
                Icon(Icons.Default.Add, contentDescription = "Nova Pasta")
            }
        }
    ) { padding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
        ) {
            HorizontalDivider(color = Border, thickness = 1.dp)

            // Chips de pastas
            LazyRow(
                modifier       = Modifier
                    .fillMaxWidth()
                    .padding(vertical = 10.dp),
                contentPadding = PaddingValues(horizontal = 16.dp),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                item {
                    FolderChip(
                        name        = "todas",
                        isSelected  = selectedFolderId == null,
                        onClick     = { viewModel.selectFolder(null) },
                        onLongClick = {}
                    )
                }
                items(folders) { folder ->
                    FolderChip(
                        name        = folder.name,
                        isSelected  = selectedFolderId == folder.id,
                        onClick     = { viewModel.selectFolder(folder.id) },
                        onLongClick = { folderToRename = folder }
                    )
                }
            }

            HorizontalDivider(color = Border, thickness = 1.dp)

            if (notes.isEmpty()) {
                com.example.braindump.ui.shared.components.EmptyState(
                    emoji      = "📁",
                    cyberGlyph = "⊟ EMPTY_FOLDER ⊟",
                    headline   = "nenhuma nota aqui",
                    sub        = "selecione uma pasta com notas ou crie uma nova"
                )
            } else {
                LazyColumn(
                    modifier       = Modifier.fillMaxSize(),
                    contentPadding = PaddingValues(vertical = 4.dp)
                ) {
                    items(notes) { note ->
                        FolderNoteItem(note = note)
                    }
                }
            }
        }
    }

    // Dialog nova pasta
    if (showAddFolderDialog) {
        var newFolderName by remember { mutableStateOf("") }
        AlertDialog(
            onDismissRequest = { showAddFolderDialog = false },
            title = {
                Text(
                    "nova pasta",
                    color      = TextPrimary,
                    fontFamily = DmSans,
                    fontWeight = FontWeight.Medium
                )
            },
            text = {
                AuthField(
                    value         = newFolderName,
                    onValueChange = { newFolderName = it },
                    placeholder   = "nome da pasta"
                )
            },
            confirmButton = {
                @Suppress("TextLiteralCorrection")
                TextButton(onClick = {
                    if (newFolderName.isNotBlank()) {
                        viewModel.createFolder(newFolderName.trim())
                        showAddFolderDialog = false
                    }
                }) {
                    Text("criar", color = TextPrimary, fontFamily = DmSans)
                }
            },
            dismissButton = {
                @Suppress("TextLiteralCorrection")
                TextButton(onClick = { showAddFolderDialog = false }) {
                    Text("cancelar", color = TextSecondary, fontFamily = DmSans)
                }
            },
            containerColor = SurfaceElevated
        )
    }

    // Dialog renomear pasta
    folderToRename?.let { folder ->
        var newName by remember(folder.id) { mutableStateOf(folder.name) }
        AlertDialog(
            onDismissRequest = { folderToRename = null },
            title = {
                Text(
                    "editar pasta",
                    color      = TextPrimary,
                    fontFamily = DmSans,
                    fontWeight = FontWeight.Medium
                )
            },
            text = {
                AuthField(
                    value         = newName,
                    onValueChange = { newName = it },
                    placeholder   = "nome da pasta"
                )
            },
            confirmButton = {
                TextButton(onClick = {
                    if (newName.isNotBlank()) {
                        viewModel.renameFolder(folder, newName.trim())
                        folderToRename = null
                    }
                }) {
                    Text("renomear", color = TextPrimary, fontFamily = DmSans)
                }
            },
            dismissButton = {
                Row {
                    TextButton(onClick = {
                        folderToDelete = folder
                        folderToRename = null
                    }) {
                        Text("deletar", color = Danger, fontFamily = DmSans)
                    }
                    TextButton(onClick = { folderToRename = null }) {
                        Text("cancelar", color = TextSecondary, fontFamily = DmSans)
                    }
                }
            },
            containerColor = SurfaceElevated
        )
    }

    // Dialog de colaboração
    if (showCollabDialog) {
        val selectedFolder = folders.find { it.id == selectedFolderId }
        CollabDialog(
            folder         = selectedFolder,
            collabCode     = collabCode,
            collabLoading  = collabLoading,
            collabError    = collabError,
            joinResult     = joinResult,
            onShareFolder  = { viewModel.shareFolder(it) },
            onJoinFolder   = { viewModel.joinFolder(it) },
            onDismiss      = { showCollabDialog = false; viewModel.clearCollabCode() }
        )
    }

    // Dialog deletar pasta
    folderToDelete?.let { folder ->
        AlertDialog(
            onDismissRequest = { folderToDelete = null },
            title = {
                Text(
                    "deletar pasta",
                    color      = TextPrimary,
                    fontFamily = DmSans,
                    fontWeight = FontWeight.Medium
                )
            },
            text = {
                Text(
                    "As notas em \"${folder.name}\" voltarão para a raiz.",
                    color      = TextSecondary,
                    fontSize   = 14.sp,
                    fontFamily = DmSans
                )
            },
            confirmButton = {
                @Suppress("TextLiteralCorrection")
                TextButton(onClick = {
                    viewModel.deleteFolder(folder)
                    folderToDelete = null
                }) {
                    Text("deletar", color = Danger, fontFamily = DmSans)
                }
            },
            dismissButton = {
                @Suppress("TextLiteralCorrection")
                TextButton(onClick = { folderToDelete = null }) {
                    Text("cancelar", color = TextSecondary, fontFamily = DmSans)
                }
            },
            containerColor = SurfaceElevated
        )
    }
}

@Composable
fun FolderChip(
    name: String,
    isSelected: Boolean,
    onClick: () -> Unit,
    onLongClick: () -> Unit
) {
    Surface(
        modifier = Modifier
            .clip(ChipShape)
            .pointerInput(Unit) {
                detectTapGestures(
                    onTap       = { onClick() },
                    onLongPress = { onLongClick() }
                )
            },
        color = if (isSelected) TextPrimary else SurfaceElevated,
        shape = ChipShape
    ) {
        Text(
            text       = name,
            color      = if (isSelected) Background else TextSecondary,
            modifier   = Modifier.padding(horizontal = 14.dp, vertical = 7.dp),
            fontSize   = 13.sp,
            fontWeight = FontWeight.Medium,
            fontFamily = DmSans
        )
    }
}

@Composable
fun FolderNoteItem(note: Note) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 20.dp, vertical = 14.dp)
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            if (note.isPinned) {
                Box(
                    modifier = Modifier
                        .padding(top = 4.dp, end = 10.dp)
                        .size(5.dp)
                        .clip(CircleShape)
                        .background(TextSecondary)
                )
            }
            Text(
                text       = note.text,
                color      = TextPrimary,
                fontSize   = 15.sp,
                lineHeight = 22.sp,
                fontFamily = DmSans,
                maxLines   = 4
            )
        }
        Spacer(modifier = Modifier.height(5.dp))
        Text(
            text       = formatRelativeTime(note.createdAt),
            color      = TextTertiary,
            fontSize   = 11.sp,
            fontFamily = DmSans
        )
        HorizontalDivider(
            modifier  = Modifier.padding(top = 14.dp),
            color     = Divider,
            thickness = 1.dp
        )
    }
}
