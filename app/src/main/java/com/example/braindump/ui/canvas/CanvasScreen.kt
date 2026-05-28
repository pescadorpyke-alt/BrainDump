package com.example.braindump.ui.canvas

import androidx.lifecycle.compose.collectAsStateWithLifecycle
import android.content.Context
import android.content.Intent
import android.graphics.Bitmap
import android.graphics.Canvas
import android.net.Uri
import android.widget.Toast
import androidx.core.content.FileProvider
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.animation.*
import androidx.compose.foundation.*
import androidx.compose.foundation.gestures.*
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.StickyNote2
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.input.pointer.*
import androidx.compose.ui.layout.onGloballyPositioned
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.*
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.compose.ui.layout.ContentScale
import coil.compose.AsyncImage
import coil.request.ImageRequest
import coil.size.Size
import com.example.braindump.domain.model.CanvasItem
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import java.io.File
import java.io.FileOutputStream
import java.text.SimpleDateFormat
import java.util.*
import kotlin.math.roundToInt

@Composable
fun CanvasScreen(
    onNavigateBack: () -> Unit,
    viewModel: CanvasViewModel = hiltViewModel()
) {
    val uiState   by viewModel.uiState.collectAsStateWithLifecycle()
    val items     by viewModel.items.collectAsStateWithLifecycle()
    val context   = LocalContext.current
    val scope     = rememberCoroutineScope()

    var screenCenter by remember { mutableStateOf(Offset(540f, 960f)) }
    var pendingCenter by remember { mutableStateOf(Offset.Zero) }
    
    val galleryLauncher = rememberLauncherForActivityResult(
        ActivityResultContracts.GetContent()
    ) { uri: Uri? ->
        uri?.let { viewModel.addImageFromUri(context, it, pendingCenter) }
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(Color(0xFF121212))
            .onGloballyPositioned { coords ->
                screenCenter = Offset(coords.size.width / 2f, coords.size.height / 2f)
            }
    ) {
        CanvasBoard(
            items       = items,
            viewport    = uiState.viewport,
            selectedId  = uiState.selectedItemId,
            onPanZoom   = viewModel::onPanZoom,
            onSelect    = viewModel::selectItem,
            onMove      = viewModel::moveItem,
            onUpdateContent = viewModel::updateContent,
            onUpdateColor   = viewModel::updateColor,
            onResize        = viewModel::updateSize,
            onDelete        = viewModel::deleteItem,
            onDeselect      = { viewModel.selectItem(null) }
        )

        TopBar(
            onBack = onNavigateBack,
            onReset = viewModel::resetViewport,
            onExport = {
                scope.launch {
                    val file = exportCanvasAsImage(context, items)
                    if (file != null) {
                        try {
                            val uri = FileProvider.getUriForFile(
                                context,
                                "${context.packageName}.fileprovider",
                                file
                            )
                            val shareIntent = Intent(Intent.ACTION_SEND).apply {
                                type = "image/jpeg"
                                putExtra(Intent.EXTRA_STREAM, uri)
                                addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
                            }
                            context.startActivity(
                                Intent.createChooser(shareIntent, "Compartilhar Canvas")
                            )
                        } catch (e: Exception) {
                            Toast.makeText(context, "Erro ao compartilhar: ${e.message}", Toast.LENGTH_SHORT).show()
                        }
                    } else {
                        Toast.makeText(context, "Erro ao exportar canvas", Toast.LENGTH_SHORT).show()
                    }
                }
            }
        )

        AddFabMenu(
            isOpen = uiState.isAddMenuOpen,
            onToggle = viewModel::toggleAddMenu,
            onAddSticky = { viewModel.addSticky(screenCenter) },
            onAddText = { viewModel.addTextBlock(screenCenter) },
            onAddChecklist = { viewModel.addChecklist(screenCenter) },
            onAddImage = {
                pendingCenter = screenCenter
                galleryLauncher.launch("image/*")
            }
        )
    }
}

@Composable
private fun TopBar(onBack: () -> Unit, onReset: () -> Unit, onExport: () -> Unit) {
    Row(
        modifier = Modifier.fillMaxWidth().padding(12.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        IconButton(onClick = onBack, modifier = Modifier.background(Color.Black.copy(0.3f), CircleShape)) {
            Icon(Icons.AutoMirrored.Filled.ArrowBack, null, tint = Color.White)
        }
        Text("Canvas Infinito", color = Color.White, fontWeight = FontWeight.Bold)
        Row {
            IconButton(onClick = onExport, modifier = Modifier.background(Color.Black.copy(0.3f), CircleShape)) {
                Icon(Icons.Default.Download, "Exportar Imagem", tint = Color.White)
            }
            Spacer(Modifier.width(8.dp))
            IconButton(onClick = onReset, modifier = Modifier.background(Color.Black.copy(0.3f), CircleShape)) {
                Icon(Icons.Default.FilterCenterFocus, null, tint = Color.White)
            }
        }
    }
}

@Composable
private fun CanvasBoard(
    items: List<CanvasItem>,
    viewport: CanvasViewport,
    selectedId: String?,
    onPanZoom: (Offset, Float, Offset) -> Unit,
    onSelect: (String?) -> Unit,
    onMove: (String, Offset) -> Unit,
    onUpdateContent: (String, String) -> Unit,
    onUpdateColor: (String, String) -> Unit,
    onResize: (String, Float, Float) -> Unit,
    onDelete: (CanvasItem) -> Unit,
    onDeselect: () -> Unit
) {
    Box(
        Modifier
            .fillMaxSize()
            .drawBehind {
                val dotColor = Color(0x33FFFFFF)
                val gridSize = 40f * viewport.scale
                val offX = viewport.offsetX % gridSize
                val offY = viewport.offsetY % gridSize
                var x = offX
                while (x < size.width) {
                    var y = offY
                    while (y < size.height) {
                        drawCircle(dotColor, radius = 2f * viewport.scale.coerceIn(0.5f, 2f), center = Offset(x, y))
                        y += gridSize
                    }
                    x += gridSize
                }
            }
            .pointerInput(Unit) {
                detectTransformGestures { centroid, pan, zoom, _ ->
                    onPanZoom(pan, zoom, centroid)
                }
            }
            .pointerInput(Unit) {
                detectTapGestures { onDeselect() }
            }
    ) {
        items.sortedBy { it.zIndex }.forEach { item ->
            CanvasItemView(
                item = item,
                viewport = viewport,
                isSelected = item.id == selectedId,
                onSelect = { onSelect(item.id) },
                onMove = { delta -> onMove(item.id, delta) },
                onUpdateContent = { onUpdateContent(item.id, it) },
                onUpdateColor = { onUpdateColor(item.id, it) },
                onResize = onResize,
                onDelete = { onDelete(item) }
            )
        }
    }
}

@Composable
private fun CanvasItemView(
    item: CanvasItem,
    viewport: CanvasViewport,
    isSelected: Boolean,
    onSelect: () -> Unit,
    onMove: (Offset) -> Unit,
    onUpdateContent: (String) -> Unit,
    onUpdateColor: (String) -> Unit,
    onResize: (String, Float, Float) -> Unit,
    onDelete: () -> Unit
) {
    val screenX = item.x * viewport.scale + viewport.offsetX
    val screenY = item.y * viewport.scale + viewport.offsetY
    
    Box(
        modifier = Modifier
            .offset { IntOffset(screenX.roundToInt(), screenY.roundToInt()) }
            .width((item.width * viewport.scale).dp)
            .pointerInput(item.id) {
                detectDragGestures(onDragStart = { onSelect() }) { _, dragAmount -> onMove(dragAmount) }
            }
            .pointerInput(item.id) {
                detectTapGestures(onTap = { onSelect() })
            }
    ) {
        when (item) {
            is CanvasItem.Sticky -> StickyCard(item, isSelected, viewport.scale, onUpdateContent, onUpdateColor, onDelete)
            is CanvasItem.TextBlock -> TextBlockCard(item, isSelected, viewport.scale, onUpdateContent, onDelete)
            is CanvasItem.ImageItem -> ImageCard(item, isSelected, viewport.scale, onDelete)
            is CanvasItem.ChecklistItem -> ChecklistCard(item, isSelected, viewport.scale, onUpdateContent, onDelete)
        }
    }
}

@Composable
private fun StickyCard(
    item: CanvasItem.Sticky,
    isSelected: Boolean,
    scale: Float,
    onContent: (String) -> Unit,
    onColor: (String) -> Unit,
    onDelete: () -> Unit
) {
    val bg = Color(android.graphics.Color.parseColor(item.colorHex))
    Column(
        modifier = Modifier
            .shadow(if (isSelected) 12.dp else 4.dp, RoundedCornerShape(8.dp))
            .background(bg, RoundedCornerShape(8.dp))
            .border(if (isSelected) 2.dp else 0.dp, Color.White, RoundedCornerShape(8.dp))
            .padding(12.dp)
    ) {
        if (isSelected) {
            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                IconButton(onClick = onDelete, modifier = Modifier.size(24.dp)) {
                    Icon(Icons.Default.Delete, null, tint = Color.Black.copy(0.6f))
                }
            }
        }
        BasicTextField(
            value = item.text,
            onValueChange = onContent,
            modifier = Modifier.fillMaxWidth().defaultMinSize(minHeight = 100.dp),
            textStyle = TextStyle(fontSize = (16 * scale).sp, color = Color.Black)
        )
    }
}

@Composable private fun TextBlockCard(item: CanvasItem.TextBlock, isSelected: Boolean, scale: Float, onContent: (String) -> Unit, onDelete: () -> Unit) {
    Box(modifier = Modifier
        .shadow(if (isSelected) 8.dp else 0.dp)
        .background(if (isSelected) Color.White.copy(0.1f) else Color.Transparent)
        .padding(8.dp)) {
        BasicTextField(
            value = item.text,
            onValueChange = onContent,
            textStyle = TextStyle(color = Color.White, fontSize = (18 * scale).sp)
        )
    }
}
@Composable private fun ImageCard(item: CanvasItem.ImageItem, isSelected: Boolean, scale: Float, onDelete: () -> Unit) {
    val context = LocalContext.current
    val request = remember(item.imagePath) {
        ImageRequest.Builder(context)
            .data(item.imagePath)
            .size(Size(1024, 1024))
            .crossfade(false)
            .build()
    }
    Box(Modifier.shadow(if (isSelected) 12.dp else 4.dp, RoundedCornerShape(4.dp))) {
        AsyncImage(
            model = request,
            contentDescription = null,
            contentScale = ContentScale.Crop,
            modifier = Modifier.fillMaxWidth().clip(RoundedCornerShape(4.dp))
        )
        if (isSelected) {
            IconButton(onClick = onDelete, modifier = Modifier.align(Alignment.TopEnd).background(Color.Black.copy(0.5f), CircleShape).size(24.dp)) {
                Icon(Icons.Default.Delete, null, tint = Color.White, modifier = Modifier.size(16.dp))
            }
        }
    }
}
@Composable private fun ChecklistCard(item: CanvasItem.ChecklistItem, isSelected: Boolean, scale: Float, onContent: (String) -> Unit, onDelete: () -> Unit) {
    Column(Modifier.background(Color(0xFF252525), RoundedCornerShape(8.dp)).padding(8.dp)) {
        item.items.forEach { entry ->
            Row(verticalAlignment = Alignment.CenterVertically) {
                Checkbox(checked = entry.done, onCheckedChange = {})
                Text(entry.text, color = Color.White, fontSize = (14 * scale).sp)
            }
        }
    }
}

@Composable
private fun AddFabMenu(
    isOpen: Boolean,
    onToggle: () -> Unit,
    onAddSticky: () -> Unit,
    onAddText: () -> Unit,
    onAddChecklist: () -> Unit,
    onAddImage: () -> Unit
) {
    Box(Modifier.fillMaxSize().padding(24.dp), contentAlignment = Alignment.BottomEnd) {
        if (isOpen) {
            Column(horizontalAlignment = Alignment.End, verticalArrangement = Arrangement.spacedBy(12.dp)) {
                SmallFloatingActionButton(onClick = onAddImage) { Icon(Icons.Default.Image, null) }
                SmallFloatingActionButton(onClick = onAddChecklist) { Icon(Icons.Default.CheckBox, null) }
                SmallFloatingActionButton(onClick = onAddText) { Icon(Icons.Default.TextFields, null) }
                SmallFloatingActionButton(onClick = onAddSticky) { Icon(Icons.AutoMirrored.Filled.StickyNote2, null) }
            }
        }
        FloatingActionButton(onClick = onToggle, modifier = Modifier.padding(top = 12.dp)) {
            Icon(if (isOpen) Icons.Default.Close else Icons.Default.Add, null)
        }
    }
}

private suspend fun exportCanvasAsImage(context: Context, items: List<CanvasItem>): File? = withContext(Dispatchers.IO) {
    if (items.isEmpty()) return@withContext null
    
    val minX = items.minOf { it.x } - 50f
    val minY = items.minOf { it.y } - 50f
    val maxX = items.maxOf { it.x + it.width } + 50f
    val maxY = items.maxOf { it.y + 200f } + 50f // Estimando altura

    val width = (maxX - minX).toInt().coerceIn(100, 4000)
    val height = (maxY - minY).toInt().coerceIn(100, 4000)

    val bitmap = Bitmap.createBitmap(width, height, Bitmap.Config.ARGB_8888)
    val canvas = Canvas(bitmap)
    canvas.drawColor(android.graphics.Color.parseColor("#121212"))

    val paint = android.graphics.Paint().apply {
        isAntiAlias = true
        textSize = 40f
    }

    items.forEach { item ->
        val x = item.x - minX
        val y = item.y - minY
        
        when (item) {
            is CanvasItem.Sticky -> {
                paint.color = android.graphics.Color.parseColor(item.colorHex)
                canvas.drawRoundRect(x, y, x + item.width, y + 200f, 20f, 20f, paint)
                paint.color = android.graphics.Color.BLACK
                canvas.drawText(item.text.take(20), x + 20f, y + 60f, paint)
            }
            is CanvasItem.TextBlock -> {
                paint.color = android.graphics.Color.WHITE
                canvas.drawText(item.text, x, y + 40f, paint)
            }
            is CanvasItem.ImageItem -> {
                // Renderização básica de imagem no export pode ser adicionada aqui
            }
            is CanvasItem.ChecklistItem -> {
                // Renderização básica de checklist no export pode ser adicionada aqui
            }
        }
    }

    try {
        val timeStamp = SimpleDateFormat("yyyyMMdd_HHmmss", Locale.getDefault()).format(Date())
        val fileName = "Canvas_$timeStamp.jpg"
        val file = File(context.getExternalFilesDir(null), fileName)
        FileOutputStream(file).use { out ->
            bitmap.compress(Bitmap.CompressFormat.JPEG, 90, out)
        }
        bitmap.recycle()
        file
    } catch (e: Exception) {
        null
    }
}
