package com.example.braindump.ui.organized

import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.compose.animation.*
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.KeyboardArrowDown
import androidx.compose.material.icons.filled.KeyboardArrowUp
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.hilt.navigation.compose.hiltViewModel
import com.example.braindump.domain.model.Category
import com.example.braindump.ui.theme.*

@Composable
fun OrganizedScreen(
    onNavigateBack: () -> Unit,
    viewModel: OrganizedViewModel = hiltViewModel()
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()

    LaunchedEffect(Unit) { viewModel.categorizeNotes() }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(Background)
    ) {
        // Cabeçalho
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .background(Surface)
                .padding(horizontal = 12.dp, vertical = 14.dp),
            verticalAlignment     = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                IconButton(onClick = onNavigateBack) {
                    Icon(
                        Icons.AutoMirrored.Filled.ArrowBack,
                        contentDescription = "Voltar",
                        tint = TextPrimary
                    )
                }
                Text(
                    text       = "organizado",
                    color      = TextPrimary,
                    fontSize   = 18.sp,
                    fontWeight = FontWeight.Medium,
                    fontFamily = DmSans,
                    modifier   = Modifier.padding(start = 4.dp)
                )
            }
            IconButton(onClick = { viewModel.categorizeNotes() }) {
                Icon(
                    Icons.Default.Refresh,
                    contentDescription = "Recategorizar",
                    tint = TextSecondary,
                    modifier = Modifier.size(20.dp)
                )
            }
        }

        HorizontalDivider(color = Border, thickness = 1.dp)

        Box(
            modifier         = Modifier.fillMaxSize(),
            contentAlignment = Alignment.Center
        ) {
            when (val state = uiState) {
                is OrganizedUiState.Idle -> {}

                is OrganizedUiState.Loading -> {
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        CircularProgressIndicator(
                            color       = TextSecondary,
                            strokeWidth = 2.dp,
                            modifier    = Modifier.size(28.dp)
                        )
                        Spacer(modifier = Modifier.height(12.dp))
                        Text(
                            "organizando suas notas...",
                            color      = TextTertiary,
                            fontSize   = 13.sp,
                            fontFamily = DmSans
                        )
                    }
                }

                is OrganizedUiState.Success -> {
                    if (state.categories.isEmpty()) {
                        EmptyState()
                    } else {
                        Column(modifier = Modifier.fillMaxSize()) {
                            Text(
                                text     = "${state.categories.sumOf { it.notes.size }} notas · ${state.categories.size} categorias",
                                color    = TextTertiary,
                                fontSize = 11.sp,
                                fontFamily = DmSans,
                                modifier = Modifier.padding(horizontal = 20.dp, vertical = 10.dp)
                            )
                            LazyColumn(
                                modifier       = Modifier.fillMaxSize(),
                                contentPadding = PaddingValues(
                                    start  = 16.dp,
                                    end    = 16.dp,
                                    bottom = 24.dp
                                ),
                                verticalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                items(state.categories) { category ->
                                    CategoryCard(category = category)
                                }
                            }
                        }
                    }
                }

                is OrganizedUiState.Error -> {
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        Text(
                            text       = state.message,
                            color      = TextSecondary,
                            fontSize   = 14.sp,
                            fontFamily = DmSans
                        )
                        Spacer(modifier = Modifier.height(16.dp))
                        TextButton(onClick = { viewModel.categorizeNotes() }) {
                            Text(
                                "tentar novamente",
                                color      = TextPrimary,
                                fontFamily = DmSans
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun EmptyState() {
    Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center,
        modifier            = Modifier.fillMaxSize()
    ) {
        @Suppress("TextLiteralCorrection")
        Text(
            "nenhuma nota ainda",
            color      = TextTertiary,
            fontSize   = 15.sp,
            fontFamily = DmSans
        )
        Spacer(modifier = Modifier.height(6.dp))
        @Suppress("TextLiteralCorrection")
        Text(
            "adicione pensamentos na tela anterior",
            color      = TextTertiary,
            fontSize   = 13.sp,
            fontFamily = DmSans
        )
    }
}

@Composable
fun CategoryCard(category: Category) {
    var expanded by remember { mutableStateOf(true) }

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .background(Surface, RoundedCornerShape(14.dp))
    ) {
        // Header clicável
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .clickable { expanded = !expanded }
                .padding(horizontal = 16.dp, vertical = 14.dp),
            verticalAlignment     = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Text(
                text       = category.name,
                color      = TextPrimary,
                fontSize   = 14.sp,
                fontWeight = FontWeight.Medium,
                fontFamily = DmSans,
                modifier   = Modifier.weight(1f)
            )
            Row(
                verticalAlignment     = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                Text(
                    text       = "${category.notes.size}",
                    color      = TextTertiary,
                    fontSize   = 12.sp,
                    fontFamily = DmSans
                )
                Icon(
                    imageVector        = if (expanded) Icons.Default.KeyboardArrowUp
                                         else Icons.Default.KeyboardArrowDown,
                    contentDescription = null,
                    tint               = TextTertiary,
                    modifier           = Modifier.size(18.dp)
                )
            }
        }

        // Notas expandíveis
        AnimatedVisibility(
            visible = expanded,
            enter   = fadeIn() + expandVertically(),
            exit    = fadeOut() + shrinkVertically()
        ) {
            Column {
                HorizontalDivider(color = Divider, thickness = 1.dp)
                category.notes.forEach { note ->
                    Text(
                        text      = note.text,
                        color     = TextSecondary,
                        fontSize  = 13.sp,
                        lineHeight = 19.sp,
                        fontFamily = DmSans,
                        modifier  = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 16.dp, vertical = 10.dp)
                    )
                    HorizontalDivider(color = Divider, thickness = 1.dp)
                }
            }
        }
    }
}
