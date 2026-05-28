package com.example.braindump.ui.graph

import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.gestures.detectTransformGestures
import androidx.compose.foundation.layout.*
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.drawText
import androidx.compose.ui.text.rememberTextMeasurer
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.hilt.navigation.compose.hiltViewModel
import com.example.braindump.ui.theme.*
import kotlin.math.sqrt

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun GraphScreen(
    onNavigateBack:  () -> Unit,
    onNavigateToNote: (String) -> Unit = {},
    viewModel:       GraphViewModel = hiltViewModel()
) {
    val graphData by viewModel.graphData.collectAsStateWithLifecycle()

    var scale       by remember { mutableFloatStateOf(1f) }
    var offsetX     by remember { mutableFloatStateOf(0f) }
    var offsetY     by remember { mutableFloatStateOf(0f) }

    // Tamanho do Canvas em px — preenchido no callback onGloballyPositioned via pointerInput
    var canvasWidth  by remember { mutableFloatStateOf(0f) }
    var canvasHeight by remember { mutableFloatStateOf(0f) }

    val textMeasurer = rememberTextMeasurer()

    val nodeColor  = Accent
    val edgeColor  = Border
    val labelColor = TextPrimary

    Scaffold(
        containerColor = Background,
        topBar = {
            TopAppBar(
                colors = TopAppBarDefaults.topAppBarColors(containerColor = Surface),
                title  = {
                    Text("grafo de notas", color = TextPrimary, fontFamily = DmSans)
                },
                navigationIcon = {
                    IconButton(onClick = onNavigateBack) {
                        Icon(
                            Icons.AutoMirrored.Filled.ArrowBack,
                            contentDescription = "Voltar",
                            tint = TextPrimary
                        )
                    }
                }
            )
        }
    ) { padding ->
        if (graphData.nodes.isEmpty()) {
            Box(modifier = Modifier.fillMaxSize().padding(padding)) {
                com.example.braindump.ui.shared.components.EmptyState(
                    emoji      = "🕸",
                    cyberGlyph = "⊟ NO_NODES ⊟",
                    headline   = "sem notas conectadas",
                    sub        = "use [[wikilinks]] dentro das notas para criar conexões"
                )
            }
            return@Scaffold
        }

        Canvas(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .background(Background)
                .pointerInput(Unit) {
                    detectTransformGestures { _, pan, zoom, _ ->
                        scale   = (scale * zoom).coerceIn(0.2f, 5f)
                        offsetX += pan.x
                        offsetY += pan.y
                    }
                }
                .pointerInput(graphData, scale, offsetX, offsetY) {
                    // Detecta toque em nó → navega para a nota correspondente.
                    // graphicsLayer escala em torno do CENTRO do composable (pivot padrão = center),
                    // então: screen_x = canvasWidth/2 + node.x * scale + offsetX
                    detectTapGestures { tapOffset ->
                        val pivotX = canvasWidth  / 2f
                        val pivotY = canvasHeight / 2f
                        graphData.nodes.forEach { node ->
                            val screenX    = pivotX + node.x * scale + offsetX
                            val screenY    = pivotY + node.y * scale + offsetY
                            val drawRadius = (8f + node.connectionCount * 3f).coerceIn(6f, 40f)
                            val dist = sqrt(
                                (tapOffset.x - screenX) * (tapOffset.x - screenX) +
                                (tapOffset.y - screenY) * (tapOffset.y - screenY)
                            )
                            if (dist <= (drawRadius + 8f) * scale) {
                                onNavigateToNote(node.id)
                                return@detectTapGestures
                            }
                        }
                    }
                }
                .graphicsLayer {
                    scaleX          = scale
                    scaleY          = scale
                    translationX    = offsetX
                    translationY    = offsetY
                }
        ) {
            canvasWidth  = size.width
            canvasHeight = size.height
            val cx = size.width  / 2f
            val cy = size.height / 2f

            // Draw edges
            graphData.edges.forEach { edge ->
                val from = graphData.nodes.find { it.id == edge.fromId } ?: return@forEach
                val to   = graphData.nodes.find { it.id == edge.toId   } ?: return@forEach
                drawLine(
                    color       = edgeColor,
                    start       = Offset(cx + from.x, cy + from.y),
                    end         = Offset(cx + to.x,   cy + to.y),
                    strokeWidth = 1.5f
                )
            }

            // Draw nodes + labels
            graphData.nodes.forEach { node ->
                val nx         = cx + node.x
                val ny         = cy + node.y
                val nodeRadius = (8f + node.connectionCount * 3f).coerceIn(6f, 40f)

                if (node.isDocument) {
                    // Documentos: anel dourado + fundo âmbar escuro
                    drawCircle(
                        color  = Color(0x40F0C040),   // halo âmbar translúcido
                        radius = nodeRadius + 8f,
                        center = Offset(nx, ny)
                    )
                    drawCircle(
                        color  = Color(0xFFF0C040),   // anel dourado
                        radius = nodeRadius + 4f,
                        center = Offset(nx, ny),
                        style  = Stroke(width = 1.5f)
                    )
                    drawCircle(
                        color  = Color(0xFF2A2200),   // centro escuro
                        radius = nodeRadius,
                        center = Offset(nx, ny)
                    )
                } else {
                    // Dumps: nós padrão dimensionados pela conectividade
                    drawCircle(
                        color  = nodeColor.copy(alpha = 0.15f),
                        radius = nodeRadius + 8f,
                        center = Offset(nx, ny)
                    )
                    drawCircle(
                        color  = if (node.connectionCount > 0) nodeColor else nodeColor.copy(alpha = 0.5f),
                        radius = nodeRadius,
                        center = Offset(nx, ny)
                    )
                    drawCircle(
                        color  = nodeColor.copy(alpha = 0.5f),
                        radius = nodeRadius,
                        center = Offset(nx, ny),
                        style  = Stroke(width = 1.5f)
                    )
                }

                // Label
                val measured = textMeasurer.measure(
                    text  = node.title,
                    style = TextStyle(color = labelColor, fontSize = 10.sp)
                )
                drawText(
                    textLayoutResult = measured,
                    topLeft          = Offset(
                        nx - measured.size.width / 2f,
                        ny + nodeRadius + 4f
                    )
                )
            }
        }

        // Hint overlay
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .padding(bottom = 16.dp, end = 16.dp),
            contentAlignment = Alignment.BottomEnd
        ) {
            Text(
                "pinça para zoom · arraste para mover",
                color    = TextTertiary,
                fontSize = 11.sp,
                fontFamily = DmSans
            )
        }
    }
}
