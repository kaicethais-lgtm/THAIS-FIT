package com.example.ui.screens

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.BarChart
import androidx.compose.material.icons.filled.EmojiEvents
import androidx.compose.material.icons.filled.ExpandLess
import androidx.compose.material.icons.filled.ExpandMore
import androidx.compose.material.icons.filled.FitnessCenter
import androidx.compose.material.icons.filled.History
import androidx.compose.material.icons.filled.TrendingUp
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.toArgb
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.data.model.WorkoutLogWithSets
import com.example.ui.viewmodel.ProgressDashboardState
import com.patrykandpatrick.vico.compose.cartesian.CartesianChartHost
import com.patrykandpatrick.vico.compose.cartesian.axis.rememberBottom
import com.patrykandpatrick.vico.compose.cartesian.axis.rememberStart
import com.patrykandpatrick.vico.compose.cartesian.layer.rememberColumnCartesianLayer
import com.patrykandpatrick.vico.compose.cartesian.layer.rememberLine
import com.patrykandpatrick.vico.compose.cartesian.layer.rememberLineCartesianLayer
import com.patrykandpatrick.vico.compose.cartesian.rememberCartesianChart
import com.patrykandpatrick.vico.compose.common.component.rememberLineComponent
import com.patrykandpatrick.vico.compose.common.component.rememberTextComponent
import com.patrykandpatrick.vico.compose.common.fill
import com.patrykandpatrick.vico.core.cartesian.axis.HorizontalAxis
import com.patrykandpatrick.vico.core.cartesian.axis.VerticalAxis
import com.patrykandpatrick.vico.core.cartesian.data.CartesianChartModelProducer
import com.patrykandpatrick.vico.core.cartesian.data.CartesianValueFormatter
import com.patrykandpatrick.vico.core.cartesian.data.columnSeries
import com.patrykandpatrick.vico.core.cartesian.data.lineSeries
import com.patrykandpatrick.vico.core.cartesian.layer.ColumnCartesianLayer
import com.patrykandpatrick.vico.core.cartesian.layer.LineCartesianLayer
import com.patrykandpatrick.vico.core.common.shader.ShaderProvider
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

@Composable
fun ProgressScreen(
    state: ProgressDashboardState,
    onSelectExercise: (Long) -> Unit,
    modifier: Modifier = Modifier,
) {
    val selectedExercise = remember(state.loggedExercises, state.selectedExerciseId) {
        state.loggedExercises.firstOrNull { it.id == state.selectedExerciseId }
    }

    Box(
        modifier = modifier.fillMaxSize(),
        contentAlignment = Alignment.TopCenter,
    ) {
        LazyColumn(
            modifier = Modifier
                .widthIn(max = 720.dp)
                .fillMaxSize(),
            contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 12.dp, bottom = 36.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp),
        ) {
            item {
                Column {
                    Text(
                        text = "Estatísticas e Evolução",
                        style = MaterialTheme.typography.headlineSmall,
                        color = MaterialTheme.colorScheme.onBackground,
                    )
                    Text(
                        text = "Acompanhe sua progressão de carga semanal e treinos concluídos",
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                }
            }

            // KPI Summary Strip
            item {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                ) {
                    StatKpiCard(
                        icon = Icons.Filled.FitnessCenter,
                        label = "Treinos",
                        value = "${state.totalWorkouts}",
                        accent = MaterialTheme.colorScheme.tertiary,
                        modifier = Modifier.weight(1f),
                    )
                    StatKpiCard(
                        icon = Icons.Filled.BarChart,
                        label = "Volume Total",
                        value = if (state.totalVolumeKg >= 1000f) {
                            String.format(Locale.getDefault(), "%.1f t", state.totalVolumeKg / 1000f)
                        } else {
                            "${state.totalVolumeKg.toInt()} kg"
                        },
                        accent = MaterialTheme.colorScheme.secondary,
                        modifier = Modifier.weight(1f),
                    )
                    StatKpiCard(
                        icon = Icons.Filled.EmojiEvents,
                        label = "Recorde (PR)",
                        value = if (state.personalRecordKg > 0f) {
                            "${state.personalRecordKg} kg"
                        } else {
                            "—"
                        },
                        accent = MaterialTheme.colorScheme.tertiary,
                        modifier = Modifier.weight(1f),
                    )
                }
            }

            // Exercise selector chips + Vico Line Chart (Weight progression across weeks)
            item {
                Card(
                    shape = RoundedCornerShape(22.dp),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                    modifier = Modifier
                        .fillMaxWidth()
                        .border(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.45f), RoundedCornerShape(22.dp)),
                ) {
                    Column(
                        modifier = Modifier.padding(16.dp),
                        verticalArrangement = Arrangement.spacedBy(12.dp),
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(
                                imageVector = Icons.Filled.TrendingUp,
                                contentDescription = null,
                                tint = MaterialTheme.colorScheme.tertiary,
                            )
                            Spacer(Modifier.width(8.dp))
                            Column {
                                Text(
                                    text = "Evolução de Carga Semanal",
                                    style = MaterialTheme.typography.titleMedium,
                                )
                                Text(
                                    text = selectedExercise?.name ?: "Selecione um exercício",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.tertiary,
                                )
                            }
                        }

                        if (state.loggedExercises.isNotEmpty()) {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .horizontalScroll(rememberScrollState()),
                                horizontalArrangement = Arrangement.spacedBy(8.dp),
                            ) {
                                state.loggedExercises.forEach { ex ->
                                    FilterChip(
                                        selected = ex.id == state.selectedExerciseId,
                                        onClick = { onSelectExercise(ex.id) },
                                        label = { Text(ex.name) },
                                        colors = FilterChipDefaults.filterChipColors(
                                            selectedContainerColor = MaterialTheme.colorScheme.primary,
                                            selectedLabelColor = MaterialTheme.colorScheme.onPrimary,
                                        ),
                                        modifier = Modifier.testTag("chart_exercise_chip_${ex.id}"),
                                    )
                                }
                            }
                        }

                        if (state.weeklyWeightSeries.isEmpty()) {
                            EmptyChartPlaceholder(
                                message = "Conclua séries deste exercício para visualizar a curva de evolução semanal.",
                            )
                        } else {
                            WeightProgressionLineChart(
                                labels = state.weeklyWeightSeries.map { it.weekLabel },
                                weights = state.weeklyWeightSeries.map { it.maxWeightKg },
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(220.dp)
                                    .testTag("vico_weight_line_chart"),
                            )
                        }
                    }
                }
            }

            // Vico Column Chart (Weekly Volume kg)
            item {
                Card(
                    shape = RoundedCornerShape(22.dp),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                    modifier = Modifier
                        .fillMaxWidth()
                        .border(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.45f), RoundedCornerShape(22.dp)),
                ) {
                    Column(
                        modifier = Modifier.padding(16.dp),
                        verticalArrangement = Arrangement.spacedBy(12.dp),
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(
                                imageVector = Icons.Filled.BarChart,
                                contentDescription = null,
                                tint = MaterialTheme.colorScheme.secondary,
                            )
                            Spacer(Modifier.width(8.dp))
                            Column {
                                Text(
                                    text = "Volume Semanal Levantado (kg)",
                                    style = MaterialTheme.typography.titleMedium,
                                )
                                Text(
                                    text = "Soma de carga × repetições por semana",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                                )
                            }
                        }

                        if (state.weeklyVolumeSeries.isEmpty()) {
                            EmptyChartPlaceholder(
                                message = "Seu volume semanal aparecerá aqui após o primeiro treino concluído.",
                            )
                        } else {
                            WeeklyVolumeBarChart(
                                labels = state.weeklyVolumeSeries.map { it.weekLabel },
                                volumes = state.weeklyVolumeSeries.map { it.totalVolumeKg },
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(200.dp)
                                    .testTag("vico_volume_bar_chart"),
                            )
                        }
                    }
                }
            }

            // Completed Workouts History
            item {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier.padding(top = 4.dp),
                ) {
                    Icon(
                        imageVector = Icons.Filled.History,
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.tertiary,
                    )
                    Spacer(Modifier.width(8.dp))
                    Text(
                        text = "Histórico de Treinos Concluídos (${state.workoutHistory.size})",
                        style = MaterialTheme.typography.titleLarge,
                    )
                }
            }

            if (state.workoutHistory.isEmpty()) {
                item {
                    EmptyChartPlaceholder(
                        message = "Nenhum treino concluído ainda. Inicie uma rotina na aba Treinos!",
                    )
                }
            } else {
                items(state.workoutHistory, key = { it.log.id }) { item ->
                    WorkoutHistoryCard(item = item)
                }
            }
        }
    }
}

@Composable
private fun WeightProgressionLineChart(
    labels: List<String>,
    weights: List<Float>,
    modifier: Modifier = Modifier,
) {
    val modelProducer = remember { CartesianChartModelProducer() }
    val lineColor = MaterialTheme.colorScheme.tertiary
    val axisLabelColor = MaterialTheme.colorScheme.onSurfaceVariant

    LaunchedEffect(weights) {
        modelProducer.runTransaction {
            lineSeries {
                series(x = weights.indices.toList(), y = weights)
            }
        }
    }

    val startFormatter = remember {
        CartesianValueFormatter { _, value, _ -> "${value.toInt()} kg" }
    }
    val bottomFormatter = remember(labels) {
        CartesianValueFormatter { _, value, _ ->
            labels.getOrElse(value.toInt()) { "Sem ${value.toInt() + 1}" }
        }
    }

    CartesianChartHost(
        chart = rememberCartesianChart(
            rememberLineCartesianLayer(
                lineProvider = LineCartesianLayer.LineProvider.series(
                    LineCartesianLayer.rememberLine(
                        fill = remember(lineColor) { LineCartesianLayer.LineFill.single(fill(lineColor)) },
                        areaFill = remember(lineColor) {
                            LineCartesianLayer.AreaFill.single(
                                fill(
                                    ShaderProvider.verticalGradient(
                                        lineColor.copy(alpha = 0.35f).toArgb(),
                                        Color.Transparent.toArgb(),
                                    )
                                )
                            )
                        },
                    )
                )
            ),
            startAxis = VerticalAxis.rememberStart(
                label = rememberTextComponent(color = axisLabelColor),
                valueFormatter = startFormatter,
            ),
            bottomAxis = HorizontalAxis.rememberBottom(
                label = rememberTextComponent(color = axisLabelColor),
                valueFormatter = bottomFormatter,
            ),
        ),
        modelProducer = modelProducer,
        modifier = modifier,
    )
}

@Composable
private fun WeeklyVolumeBarChart(
    labels: List<String>,
    volumes: List<Float>,
    modifier: Modifier = Modifier,
) {
    val modelProducer = remember { CartesianChartModelProducer() }
    val barColor = MaterialTheme.colorScheme.secondary
    val axisLabelColor = MaterialTheme.colorScheme.onSurfaceVariant

    LaunchedEffect(volumes) {
        modelProducer.runTransaction {
            columnSeries {
                series(x = volumes.indices.toList(), y = volumes)
            }
        }
    }

    val startFormatter = remember {
        CartesianValueFormatter { _, value, _ ->
            if (value >= 1000.0) String.format(Locale.getDefault(), "%.1fk", value / 1000.0)
            else "${value.toInt()}"
        }
    }
    val bottomFormatter = remember(labels) {
        CartesianValueFormatter { _, value, _ ->
            labels.getOrElse(value.toInt()) { "Sem ${value.toInt() + 1}" }
        }
    }

    CartesianChartHost(
        chart = rememberCartesianChart(
            rememberColumnCartesianLayer(
                columnProvider = ColumnCartesianLayer.ColumnProvider.series(
                    rememberLineComponent(
                        fill = fill(barColor),
                        thickness = 18.dp,
                    )
                )
            ),
            startAxis = VerticalAxis.rememberStart(
                label = rememberTextComponent(color = axisLabelColor),
                valueFormatter = startFormatter,
            ),
            bottomAxis = HorizontalAxis.rememberBottom(
                label = rememberTextComponent(color = axisLabelColor),
                valueFormatter = bottomFormatter,
            ),
        ),
        modelProducer = modelProducer,
        modifier = modifier,
    )
}

@Composable
private fun StatKpiCard(
    icon: ImageVector,
    label: String,
    value: String,
    accent: Color,
    modifier: Modifier = Modifier,
) {
    Card(
        shape = RoundedCornerShape(18.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        modifier = modifier
            .border(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.45f), RoundedCornerShape(18.dp)),
    ) {
        Column(modifier = Modifier.padding(12.dp)) {
            Box(
                modifier = Modifier
                    .size(32.dp)
                    .clip(CircleShape)
                    .background(accent.copy(alpha = 0.16f)),
                contentAlignment = Alignment.Center,
            ) {
                Icon(icon, contentDescription = null, tint = accent, modifier = Modifier.size(18.dp))
            }
            Spacer(Modifier.height(8.dp))
            Text(
                text = value,
                style = MaterialTheme.typography.titleLarge,
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.onSurface,
            )
            Text(
                text = label,
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
        }
    }
}

@Composable
private fun WorkoutHistoryCard(item: WorkoutLogWithSets) {
    var expanded by remember { mutableStateOf(false) }
    val dateFormatted = remember(item.log.completedAtMillis) {
        SimpleDateFormat("dd MMM yyyy · HH:mm", Locale("pt", "BR"))
            .format(Date(item.log.completedAtMillis))
    }
    val durationMin = (item.log.durationSeconds / 60).coerceAtLeast(1)
    val groupedSets = remember(item.sets) {
        item.sets.groupBy { it.exerciseName }
    }

    Card(
        shape = RoundedCornerShape(20.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        modifier = Modifier
            .fillMaxWidth()
            .border(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.45f), RoundedCornerShape(20.dp))
            .clickable { expanded = !expanded }
            .testTag("history_card_${item.log.id}"),
    ) {
        Column(modifier = Modifier.padding(14.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = item.log.routineName,
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold,
                    )
                    Text(
                        text = dateFormatted,
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                }
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Surface(
                        color = MaterialTheme.colorScheme.primaryContainer,
                        shape = RoundedCornerShape(50),
                    ) {
                        Text(
                            text = "${item.log.totalVolumeKg.toInt()} kg",
                            style = MaterialTheme.typography.labelMedium,
                            color = MaterialTheme.colorScheme.onPrimaryContainer,
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp),
                        )
                    }
                    Spacer(Modifier.width(6.dp))
                    Icon(
                        imageVector = if (expanded) Icons.Filled.ExpandLess else Icons.Filled.ExpandMore,
                        contentDescription = if (expanded) "Recolher detalhes" else "Ver séries registradas",
                        tint = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                }
            }

            Spacer(Modifier.height(6.dp))
            Text(
                text = "${item.log.totalSetsCompleted} séries concluídas · $durationMin min",
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )

            AnimatedVisibility(visible = expanded) {
                Column(
                    modifier = Modifier.padding(top = 10.dp),
                    verticalArrangement = Arrangement.spacedBy(6.dp),
                ) {
                    if (item.log.notes.isNotBlank()) {
                        Text(
                            text = "\"${item.log.notes}\"",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.tertiary,
                        )
                    }
                    groupedSets.forEach { (exerciseName, sets) ->
                        val maxKg = sets.maxOfOrNull { it.weightKg } ?: 0f
                        val avgReps = sets.map { it.reps }.average().toInt()
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(RoundedCornerShape(10.dp))
                                .background(MaterialTheme.colorScheme.surfaceVariant)
                                .padding(horizontal = 10.dp, vertical = 8.dp),
                            horizontalArrangement = Arrangement.SpaceBetween,
                        ) {
                            Text(exerciseName, style = MaterialTheme.typography.bodySmall, modifier = Modifier.weight(1f))
                            Text(
                                text = "${sets.size}×$avgReps · máx ${maxKg} kg",
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.tertiary,
                                fontWeight = FontWeight.Bold,
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun EmptyChartPlaceholder(message: String) {
    Surface(
        color = MaterialTheme.colorScheme.surfaceVariant,
        shape = RoundedCornerShape(16.dp),
        modifier = Modifier.fillMaxWidth(),
    ) {
        Text(
            text = message,
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            modifier = Modifier.padding(16.dp),
        )
    }
}
