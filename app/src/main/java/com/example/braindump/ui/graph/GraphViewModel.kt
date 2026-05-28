package com.example.braindump.ui.graph

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.braindump.domain.repository.NoteRepository
import com.example.braindump.domain.model.Note
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.FlowPreview
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.debounce
import kotlinx.coroutines.flow.flowOn
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import javax.inject.Inject
import kotlin.math.cos
import kotlin.math.sin
import kotlin.math.sqrt

data class GraphNode(
    val id:              String,
    val title:           String,
    val x:               Float,
    val y:               Float,
    val connectionCount: Int     = 0,
    val isDocument:      Boolean = false
)

data class GraphEdge(
    val fromId: String,
    val toId:   String
)

data class GraphData(
    val nodes: List<GraphNode>,
    val edges: List<GraphEdge>
)

private val WIKILINK_RE = Regex("""\[\[([^\]]+)]]""")

@HiltViewModel
class GraphViewModel @Inject constructor(
    private val noteRepository: NoteRepository
) : ViewModel() {

    // Cache do último resultado — chave é o hash da topologia (ids + arestas).
    // Edição do TEXTO da nota que não muda wikilinks não dispara recálculo.
    // Antes: 60 iterações × O(n²) rodavam a cada keystroke que persistia no DB.
    private var lastTopologyHash: Int? = null
    private var lastGraphData: GraphData = GraphData(emptyList(), emptyList())

    @OptIn(FlowPreview::class)
    val graphData: StateFlow<GraphData> = noteRepository.getAllNotes()
        .debounce(300)
        .map { notes -> cachedBuildGraph(notes) }
        .flowOn(Dispatchers.Default)
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), GraphData(emptyList(), emptyList()))

    /**
     * Wrapper sobre [buildGraph] que faz cache por topologia.
     *
     * "Topologia" = conjunto de noteIds + conjunto de (from, to) extraídos
     * dos wikilinks. Se a topologia não mudou desde a última construção,
     * retorna o `lastGraphData` em O(1) — sem rodar a simulação O(n²·60).
     */
    private fun cachedBuildGraph(notes: List<Note>): GraphData {
        val topologyHash = computeTopologyHash(notes)
        if (topologyHash == lastTopologyHash) return lastGraphData
        lastTopologyHash = topologyHash
        lastGraphData    = buildGraph(notes)
        return lastGraphData
    }

    private fun computeTopologyHash(notes: List<Note>): Int {
        // ids ordenados + extração leve de wikilinks (sem resolver títulos).
        // Mudanças no `text` que não tocam `[[...]]` produzem o mesmo hash.
        val sortedIds = notes.map { it.id }.sorted()
        val edgeKeys  = notes.flatMap { note ->
            WIKILINK_RE.findAll(note.text)
                .map { m -> note.id + "→" + m.groupValues[1] }
                .toList()
        }.sorted()
        return 31 * sortedIds.hashCode() + edgeKeys.hashCode()
    }

    private fun buildGraph(notes: List<Note>): GraphData {
        if (notes.isEmpty()) return GraphData(emptyList(), emptyList())

        // Map título → id para resolução de wikilinks
        val titleToId: Map<String, String> = notes
            .groupBy { noteDisplayTitle(it) }
            .mapValues { (_, group) -> group.maxBy { it.createdAt }.id }

        // Build edges
        val edges = mutableListOf<GraphEdge>()
        notes.forEach { note ->
            WIKILINK_RE.findAll(note.text).forEach { m ->
                val wikilinkTitle = m.groupValues[1]
                val targetId = titleToId[wikilinkTitle]
                    ?: titleToId[wikilinkTitle.lowercase()]
                if (targetId != null && targetId != note.id) {
                    val edge = GraphEdge(note.id, targetId)
                    if (edge !in edges) edges += edge
                }
            }
        }

        // Count connections per node
        val connectionCount = mutableMapOf<String, Int>()
        edges.forEach { edge ->
            connectionCount[edge.fromId] = (connectionCount[edge.fromId] ?: 0) + 1
            connectionCount[edge.toId]   = (connectionCount[edge.toId]   ?: 0) + 1
        }

        // Inicializa posições em círculo
        val count  = notes.size
        val initR  = if (count == 1) 0f else (120f + count * 18f)
        val posX   = FloatArray(count) { i -> initR * cos((2.0 * Math.PI * i / count).toFloat()) }
        val posY   = FloatArray(count) { i -> initR * sin((2.0 * Math.PI * i / count).toFloat()) }

        // Force-directed layout — spring simulation
        val idToIdx  = notes.mapIndexed { i, n -> n.id to i }.toMap()
        val repulsion  = 4000f
        val attraction = 0.08f
        val damping    = 0.85f
        var temperature = 80f
        val iterations  = 60

        val velX = FloatArray(count)
        val velY = FloatArray(count)

        repeat(iterations) {
            val fx = FloatArray(count)
            val fy = FloatArray(count)

            // Repulsion entre todos os pares
            for (i in 0 until count) {
                for (j in i + 1 until count) {
                    val dx = posX[i] - posX[j]
                    val dy = posY[i] - posY[j]
                    val dist = sqrt(dx * dx + dy * dy).coerceAtLeast(1f)
                    val force = repulsion / (dist * dist)
                    val nx = dx / dist * force
                    val ny = dy / dist * force
                    fx[i] += nx;  fy[i] += ny
                    fx[j] -= nx;  fy[j] -= ny
                }
            }

            // Attraction nas arestas
            edges.forEach { edge ->
                val i = idToIdx[edge.fromId] ?: return@forEach
                val j = idToIdx[edge.toId]   ?: return@forEach
                val dx = posX[j] - posX[i]
                val dy = posY[j] - posY[i]
                val dist = sqrt(dx * dx + dy * dy).coerceAtLeast(1f)
                val force = dist * attraction
                val nx = dx / dist * force
                val ny = dy / dist * force
                fx[i] += nx;  fy[i] += ny
                fx[j] -= nx;  fy[j] -= ny
            }

            // Integração com temperatura
            for (i in 0 until count) {
                velX[i] = (velX[i] + fx[i]) * damping
                velY[i] = (velY[i] + fy[i]) * damping
                val speed = sqrt(velX[i] * velX[i] + velY[i] * velY[i])
                val capped = speed.coerceAtMost(temperature)
                if (speed > 0f) {
                    posX[i] += velX[i] / speed * capped
                    posY[i] += velY[i] / speed * capped
                }
            }
            temperature *= 0.92f  // cooling
        }

        val nodes = notes.mapIndexed { i, note ->
            GraphNode(
                id              = note.id,
                title           = noteDisplayTitle(note).take(25),
                x               = posX[i],
                y               = posY[i],
                connectionCount = connectionCount[note.id] ?: 0,
                isDocument      = note.noteType == "document"
            )
        }

        return GraphData(nodes, edges)
    }

    /** Retorna o título de exibição: usa note.title para documentos, primeira linha para dumps. */
    private fun noteDisplayTitle(note: Note): String =
        if (note.noteType == "document" && note.title.isNotBlank())
            note.title.take(60)
        else
            note.text.lines()
                .firstOrNull { it.isNotBlank() }
                ?.trimStart('#').orEmpty().trim()
                .take(60)
                .ifEmpty { note.id.take(8) }
}
