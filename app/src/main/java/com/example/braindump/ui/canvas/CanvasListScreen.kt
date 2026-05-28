package com.example.braindump.ui.canvas

import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.hilt.navigation.compose.hiltViewModel
import com.example.braindump.data.local.CanvasEntity
import com.example.braindump.ui.theme.*

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun CanvasListScreen(
    onNavigateBack:     () -> Unit,
    onNavigateToCanvas: (canvasId: String) -> Unit,
    viewModel: CanvasListViewModel = hiltViewModel()
) {
    val canvases by viewModel.canvases.collectAsStateWithLifecycle()
    var showCreateDialog by remember { mutableStateOf(false) }

    Scaffold(
        containerColor = Background,
        topBar = {
            TopAppBar(
                title = {
                    Text("canvas", color = TextPrimary, fontSize = 18.sp, fontWeight = FontWeight.SemiBold)
                },
                navigationIcon = {
                    IconButton(onClick = onNavigateBack) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Voltar", tint = TextPrimary)
                    }
                },
                actions = {
                    IconButton(onClick = { showCreateDialog = true }) {
                        Icon(Icons.Default.Add, contentDescription = "Novo canvas", tint = Accent)
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(containerColor = Background)
            )
        }
    ) { padding ->
        LazyVerticalGrid(
            columns             = GridCells.Fixed(2),
            modifier            = Modifier.fillMaxSize().padding(padding),
            contentPadding      = PaddingValues(16.dp),
            horizontalArrangement = Arrangement.spacedBy(12.dp),
            verticalArrangement   = Arrangement.spacedBy(12.dp)
        ) {
            items(canvases, key = { it.id }) { canvas ->
                CanvasCard(
                    canvas          = canvas,
                    onClick         = { onNavigateToCanvas(canvas.id) },
                    onDelete        = if (canvas.id == "default") null
                                      else ({ viewModel.deleteCanvas(canvas) })
                )
            }
        }
    }

    if (showCreateDialog) {
        CreateCanvasDialog(
            onDismiss = { showCreateDialog = false },
            onCreate  = { name ->
                viewModel.createCanvas(name)
                showCreateDialog = false
            }
        )
    }
}

@Composable
private fun CanvasCard(
    canvas:   CanvasEntity,
    onClick:  () -> Unit,
    onDelete: (() -> Unit)?
) {
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .aspectRatio(1.4f)
            .clip(RoundedCornerShape(12.dp))
            .background(Surface)
            .border(1.dp, Border, RoundedCornerShape(12.dp))
            .clickable(onClick = onClick)
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(12.dp),
            verticalArrangement = Arrangement.SpaceBetween
        ) {
            // Mini preview — grade de pontos
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .weight(1f)
                    .clip(RoundedCornerShape(6.dp))
                    .background(Background)
            )
            Spacer(Modifier.height(8.dp))
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Text(
                    text      = canvas.name,
                    color     = TextPrimary,
                    fontSize  = 13.sp,
                    fontWeight = FontWeight.Medium,
                    modifier  = Modifier.weight(1f)
                )
                if (onDelete != null) {
                    IconButton(
                        onClick  = onDelete,
                        modifier = Modifier.size(28.dp)
                    ) {
                        Icon(Icons.Default.Delete, contentDescription = "Excluir", tint = TextSecondary, modifier = Modifier.size(16.dp))
                    }
                }
            }
        }
    }
}

@Composable
private fun CreateCanvasDialog(
    onDismiss: () -> Unit,
    onCreate:  (String) -> Unit
) {
    var name by remember { mutableStateOf("") }

    AlertDialog(
        onDismissRequest = onDismiss,
        title   = { Text("Novo canvas", color = TextPrimary) },
        text    = {
            BasicTextField(
                value         = name,
                onValueChange = { name = it },
                textStyle     = TextStyle(color = TextPrimary, fontSize = 15.sp),
                cursorBrush   = SolidColor(Accent),
                singleLine    = true,
                modifier      = Modifier
                    .fillMaxWidth()
                    .background(Background, RoundedCornerShape(8.dp))
                    .border(1.dp, Border, RoundedCornerShape(8.dp))
                    .padding(12.dp),
                decorationBox = { inner ->
                    if (name.isEmpty()) Text("Nome do canvas", color = TextSecondary, fontSize = 15.sp)
                    inner()
                }
            )
        },
        confirmButton = {
            TextButton(onClick = { onCreate(name) }) { Text("Criar", color = Accent) }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) { Text("Cancelar", color = TextSecondary) }
        },
        containerColor = Surface
    )
}
