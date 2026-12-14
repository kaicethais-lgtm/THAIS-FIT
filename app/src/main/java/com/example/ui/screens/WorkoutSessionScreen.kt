package com.example.ui.screens

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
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
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.PlayCircleOutline
import androidx.compose.material.icons.filled.Remove
import androidx.compose.material.icons.filled.Timer
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.data.model.CartoonAnimationType
import com.example.data.model.ExerciseEntity
import com.example.data.model.RoutineWithItems
import com.example.data.repository.ActiveExerciseEntry
import com.example.data.repository.ActiveSetInput
import com.example.ui.animations.CartoonExercisePlayer
import com.example.ui.animations.CartoonMiniThumbnail
import com.example.ui.viewmodel.toActiveEntries
import kotlinx.coroutines.delay

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun WorkoutSessionScreen(
    routineWithItems: RoutineWithItems?,
    allExercises: List<ExerciseEntity>,
    onBack: () -> Unit,
    onAddExerciseToRoutine: (Long, ExerciseEntity, Int) -> Unit,
    onFinishWorkout: (routineId: Long, routineName: String, durationSeconds: Int, entries: List<ActiveExerciseEntry>, notes: String) -> Unit,
) {
    if (routineWithItems == null) {
        Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
            Text("Carregando ficha...")
        }
        return
    }

    val haptic = LocalHapticFeedback.current
    val activeEntries = remember(routineWithItems.routine.id, routineWithItems.items.size) {
        mutableStateListOf<ActiveExerciseEntry>().apply {
            addAll(routineWithItems.toActiveEntries())
        }
    }

    var elapsedSeconds by remember { mutableIntStateOf(0) }
    var restSecondsRemaining by remember { mutableIntStateOf(0) }
    var restSecondsTotal by remember { mutableIntStateOf(75) }
    var demoEntry by remember { mutableStateOf<ActiveExerciseEntry?>(null) }
    var showFinishDialog by remember { mutableStateOf(false) }
    var showAddExerciseDialog by remember { mutableStateOf(false) }

    LaunchedEffect(Unit) {
        while (true) {
            delay(1000L)
            elapsedSeconds++
            if (restSecondsRemaining > 0) {
                restSecondsRemaining--
            }
        }
    }

    val completedSetsCount = activeEntries.sumOf { entry -> entry.sets.count { it.completed } }
    val totalSetsCount = activeEntries.sumOf { it.sets.size }
    val totalSessionVolume = activeEntries.sumOf { entry ->
        entry.sets.filter { it.completed }.sumOf { (it.weightKg * it.reps).toDouble() }
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = {
                    Column {
                        Text(
                            text = routineWithItems.routine.name,
                            style = MaterialTheme.typography.titleMedium,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                        )
                        Text(
                            text = "%02d:%02d · $completedSetsCount/$totalSetsCount séries · ${totalSessionVolume.toInt()} kg".format(
                                elapsedSeconds / 60,
                                elapsedSeconds % 60,
                            ),
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.tertiary,
                        )
                    }
                },
                navigationIcon = {
                    IconButton(onClick = onBack, modifier = Modifier.testTag("session_back_button")) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Voltar")
                    }
                },
                actions = {
                    Button(
                        onClick = { showFinishDialog = true },
                        colors = ButtonDefaults.buttonColors(
                            containerColor = MaterialTheme.colorScheme.primary,
                            contentColor = MaterialTheme.colorScheme.onPrimary,
                        ),
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier
                            .padding(end = 8.dp)
                            .testTag("finish_workout_button"),
                    ) {
                        Text("Finalizar")
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = MaterialTheme.colorScheme.surface,
                ),
            )
        },
    ) { innerPadding ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding),
            contentAlignment = Alignment.TopCenter,
        ) {
            LazyColumn(
                modifier = Modifier
                    .widthIn(max = 720.dp)
                    .fillMaxSize(),
                contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 12.dp, bottom = 36.dp),
                verticalArrangement = Arrangement.spacedBy(14.dp),
            ) {
                item {
                    AnimatedVisibility(visible = restSecondsRemaining > 0) {
                        RestTimerBanner(
                            remaining = restSecondsRemaining,
                            total = restSecondsTotal,
                            onAdd15s = {
                                restSecondsRemaining += 15
                                restSecondsTotal = maxOf(restSecondsTotal, restSecondsRemaining)
                            },
                            onSkip = { restSecondsRemaining = 0 },
                        )
                    }
                }

                itemsIndexed(activeEntries, key = { _, e -> e.routineItemId }) { exIndex, entry ->
                    SessionExerciseCard(
                        entry = entry,
                        onOpenCartoonDemo = { demoEntry = entry },
                        onUpdateSet = { setIdx, updatedSet ->
                            val newSets = entry.sets.toMutableList()
                            newSets[setIdx] = updatedSet
                            activeEntries[exIndex] = entry.copy(sets = newSets)
                            if (updatedSet.completed && !entry.sets[setIdx].completed) {
                                haptic.performHapticFeedback(HapticFeedbackType.LongPress)
                                restSecondsTotal = entry.restSeconds
                                restSecondsRemaining = entry.restSeconds
                            }
                        },
                        onAddSet = {
                            val lastSet = entry.sets.lastOrNull()
                            val newSet = ActiveSetInput(
                                setNumber = entry.sets.size + 1,
                                weightKg = lastSet?.weightKg ?: entry.exercise.currentWeightKg,
                                reps = lastSet?.reps ?: entry.exercise.defaultReps,
                                completed = false,
                            )
                            activeEntries[exIndex] = entry.copy(sets = entry.sets + newSet)
                        },
                        onRemoveLastSet = {
                            if (entry.sets.size > 1) {
                                activeEntries[exIndex] = entry.copy(sets = entry.sets.dropLast(1))
                            }
                        },
                    )
                }

                item {
                    OutlinedButton(
                        onClick = { showAddExerciseDialog = true },
                        shape = RoundedCornerShape(14.dp),
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(48.dp),
                    ) {
                        Icon(Icons.Filled.Add, contentDescription = null)
                        Spacer(Modifier.width(6.dp))
                        Text("Adicionar Exercício à Ficha")
                    }
                }
            }
        }
    }

    demoEntry?.let { entry ->
        val ex = entry.exercise
        val activeWeight = entry.sets.firstOrNull()?.weightKg ?: ex.currentWeightKg
        val activeReps = entry.sets.firstOrNull()?.reps ?: ex.defaultReps
        val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
        ModalBottomSheet(
            onDismissRequest = { demoEntry = null },
            sheetState = sheetState,
            containerColor = MaterialTheme.colorScheme.surface,
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .verticalScroll(rememberScrollState())
                    .padding(horizontal = 16.dp, vertical = 8.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp),
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Text(
                        text = ex.name,
                        style = MaterialTheme.typography.titleLarge,
                        modifier = Modifier.weight(1f),
                    )
                    IconButton(
                        onClick = { demoEntry = null },
                        modifier = Modifier
                            .size(48.dp)
                            .testTag("close_video_preview_button"),
                    ) {
                        Icon(
                            imageVector = Icons.Filled.Close,
                            contentDescription = "Fechar pré-visualização",
                            tint = MaterialTheme.colorScheme.onSurfaceVariant,
                        )
                    }
                }
                CartoonExercisePlayer(
                    animationType = CartoonAnimationType.fromName(ex.animationType),
                    exerciseName = ex.name,
                    targetSets = entry.sets.size.coerceAtLeast(1),
                    targetReps = activeReps,
                    targetWeightKg = activeWeight,
                    restSeconds = entry.restSeconds,
                )
                Text(
                    text = "Execução Correta",
                    style = MaterialTheme.typography.titleSmall,
                    color = MaterialTheme.colorScheme.tertiary,
                )
                Text(ex.formTips, style = MaterialTheme.typography.bodyMedium)
                Text(
                    text = "Erro Comum",
                    style = MaterialTheme.typography.titleSmall,
                    color = MaterialTheme.colorScheme.secondary,
                )
                Text(ex.commonMistake, style = MaterialTheme.typography.bodyMedium)
                Spacer(Modifier.height(16.dp))
            }
        }
    }

    if (showFinishDialog) {
        var notes by remember { mutableStateOf("") }
        AlertDialog(
            onDismissRequest = { showFinishDialog = false },
            title = { Text("Concluir Treino?") },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Text(
                        text = "Você completou $completedSetsCount série(s) com volume total de ${totalSessionVolume.toInt()} kg.",
                        style = MaterialTheme.typography.bodyMedium,
                    )
                    OutlinedTextField(
                        value = notes,
                        onValueChange = { notes = it },
                        label = { Text("Observações do treino (opcional)") },
                        modifier = Modifier.fillMaxWidth(),
                    )
                }
            },
            confirmButton = {
                Button(
                    onClick = {
                        showFinishDialog = false
                        onFinishWorkout(
                            routineWithItems.routine.id,
                            routineWithItems.routine.name,
                            elapsedSeconds,
                            activeEntries.toList(),
                            notes,
                        )
                    },
                    modifier = Modifier.testTag("confirm_finish_workout_button"),
                ) {
                    Text("Salvar no Histórico")
                }
            },
            dismissButton = {
                TextButton(onClick = { showFinishDialog = false }) {
                    Text("Continuar Treinando")
                }
            },
        )
    }

    if (showAddExerciseDialog) {
        val currentExerciseIds = activeEntries.map { it.exercise.id }.toSet()
        val available = allExercises.filter { it.id !in currentExerciseIds }
        AlertDialog(
            onDismissRequest = { showAddExerciseDialog = false },
            title = { Text("Adicionar Exercício") },
            text = {
                if (available.isEmpty()) {
                    Text("Todos os exercícios do catálogo já estão nesta ficha.")
                } else {
                    Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                        available.forEach { ex ->
                            Surface(
                                shape = RoundedCornerShape(12.dp),
                                color = MaterialTheme.colorScheme.surfaceVariant,
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clickable {
                                        onAddExerciseToRoutine(
                                            routineWithItems.routine.id,
                                            ex,
                                            activeEntries.size,
                                        )
                                        showAddExerciseDialog = false
                                    },
                            ) {
                                Row(
                                    modifier = Modifier.padding(12.dp),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                ) {
                                    Text(ex.name, style = MaterialTheme.typography.bodyMedium)
                                    Text(
                                        ex.muscleGroup,
                                        style = MaterialTheme.typography.labelSmall,
                                        color = MaterialTheme.colorScheme.tertiary,
                                    )
                                }
                            }
                        }
                    }
                }
            },
            confirmButton = {
                TextButton(onClick = { showAddExerciseDialog = false }) {
                    Text("Fechar")
                }
            },
        )
    }
}

@Composable
private fun RestTimerBanner(
    remaining: Int,
    total: Int,
    onAdd15s: () -> Unit,
    onSkip: () -> Unit,
) {
    Surface(
        color = MaterialTheme.colorScheme.tertiaryContainer,
        shape = RoundedCornerShape(18.dp),
        modifier = Modifier.fillMaxWidth(),
    ) {
        Column(modifier = Modifier.padding(14.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween,
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(
                        imageVector = Icons.Filled.Timer,
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.onTertiaryContainer,
                    )
                    Spacer(Modifier.width(8.dp))
                    Text(
                        text = "Descanso: ${remaining}s",
                        style = MaterialTheme.typography.titleMedium,
                        color = MaterialTheme.colorScheme.onTertiaryContainer,
                    )
                }
                Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    TextButton(onClick = onAdd15s) {
                        Text("+15s", color = MaterialTheme.colorScheme.onTertiaryContainer)
                    }
                    TextButton(onClick = onSkip) {
                        Text("Pular", color = MaterialTheme.colorScheme.onTertiaryContainer)
                    }
                }
            }
            Spacer(Modifier.height(6.dp))
            LinearProgressIndicator(
                progress = { (remaining.toFloat() / total.coerceAtLeast(1)).coerceIn(0f, 1f) },
                modifier = Modifier
                    .fillMaxWidth()
                    .height(6.dp)
                    .clip(RoundedCornerShape(50)),
                color = MaterialTheme.colorScheme.tertiary,
            )
        }
    }
}

@Composable
private fun SessionExerciseCard(
    entry: ActiveExerciseEntry,
    onOpenCartoonDemo: () -> Unit,
    onUpdateSet: (Int, ActiveSetInput) -> Unit,
    onAddSet: () -> Unit,
    onRemoveLastSet: () -> Unit,
) {
    Card(
        shape = RoundedCornerShape(22.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        modifier = Modifier
            .fillMaxWidth()
            .border(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.45f), RoundedCornerShape(22.dp)),
    ) {
        Column(modifier = Modifier.padding(14.dp)) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier.fillMaxWidth(),
            ) {
                CartoonMiniThumbnail(
                    animationType = CartoonAnimationType.fromName(entry.exercise.animationType),
                    modifier = Modifier
                        .size(64.dp)
                        .clickable(onClick = onOpenCartoonDemo),
                )
                Spacer(Modifier.width(12.dp))
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = entry.exercise.name,
                        style = MaterialTheme.typography.titleMedium,
                        color = MaterialTheme.colorScheme.onSurface,
                    )
                    Text(
                        text = "${entry.exercise.muscleGroup} · ${entry.exercise.equipment}",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                }
                IconButton(
                    onClick = onOpenCartoonDemo,
                    modifier = Modifier
                        .size(48.dp)
                        .testTag("open_cartoon_demo_${entry.exercise.id}"),
                ) {
                    Icon(
                        imageVector = Icons.Filled.PlayCircleOutline,
                        contentDescription = "Assistir vídeo demonstrativo da série",
                        tint = MaterialTheme.colorScheme.tertiary,
                    )
                }
            }

            Spacer(Modifier.height(12.dp))

            // Column headers
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 4.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Text("Série", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant, modifier = Modifier.width(42.dp))
                Text("Carga (kg)", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant, modifier = Modifier.weight(1f))
                Text("Reps", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant, modifier = Modifier.weight(0.85f))
                Text("Ok", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant, modifier = Modifier.width(48.dp))
            }

            Spacer(Modifier.height(6.dp))

            entry.sets.forEachIndexed { idx, set ->
                val rowBg = if (set.completed) {
                    MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.65f)
                } else {
                    MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.65f)
                }
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(vertical = 4.dp)
                        .clip(RoundedCornerShape(14.dp))
                        .background(rowBg)
                        .padding(horizontal = 8.dp, vertical = 6.dp),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Text(
                        text = "#${set.setNumber}",
                        style = MaterialTheme.typography.titleSmall,
                        color = if (set.completed) MaterialTheme.colorScheme.onPrimaryContainer else MaterialTheme.colorScheme.onSurface,
                        modifier = Modifier.width(36.dp),
                    )

                    // Weight Stepper
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        modifier = Modifier.weight(1f),
                    ) {
                        SmallRoundStepperButton(
                            icon = Icons.Filled.Remove,
                            contentDescription = "Diminuir peso",
                            onClick = {
                                val next = (set.weightKg - 2.5f).coerceAtLeast(0f)
                                onUpdateSet(idx, set.copy(weightKg = next))
                            },
                        )
                        Text(
                            text = if (set.weightKg % 1f == 0f) "${set.weightKg.toInt()}" else "${set.weightKg}",
                            style = MaterialTheme.typography.titleSmall,
                            fontWeight = FontWeight.Bold,
                            modifier = Modifier.padding(horizontal = 6.dp),
                        )
                        SmallRoundStepperButton(
                            icon = Icons.Filled.Add,
                            contentDescription = "Aumentar peso",
                            onClick = {
                                onUpdateSet(idx, set.copy(weightKg = set.weightKg + 2.5f))
                            },
                        )
                    }

                    // Reps Stepper
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        modifier = Modifier.weight(0.85f),
                    ) {
                        SmallRoundStepperButton(
                            icon = Icons.Filled.Remove,
                            contentDescription = "Diminuir repetições",
                            onClick = {
                                onUpdateSet(idx, set.copy(reps = (set.reps - 1).coerceAtLeast(1)))
                            },
                        )
                        Text(
                            text = "${set.reps}",
                            style = MaterialTheme.typography.titleSmall,
                            fontWeight = FontWeight.Bold,
                            modifier = Modifier.padding(horizontal = 6.dp),
                        )
                        SmallRoundStepperButton(
                            icon = Icons.Filled.Add,
                            contentDescription = "Aumentar repetições",
                            onClick = {
                                onUpdateSet(idx, set.copy(reps = set.reps + 1))
                            },
                        )
                    }

                    // Complete Set Check Button (48dp touch target)
                    Box(
                        modifier = Modifier
                            .size(48.dp)
                            .clip(CircleShape)
                            .background(
                                if (set.completed) MaterialTheme.colorScheme.primary
                                else MaterialTheme.colorScheme.surface
                            )
                            .border(
                                width = 1.5.dp,
                                color = if (set.completed) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.outline,
                                shape = CircleShape,
                            )
                            .clickable { onUpdateSet(idx, set.copy(completed = !set.completed)) }
                            .testTag("complete_set_${entry.exercise.id}_${set.setNumber}"),
                        contentAlignment = Alignment.Center,
                    ) {
                        Icon(
                            imageVector = Icons.Filled.Check,
                            contentDescription = if (set.completed) "Série concluída" else "Marcar série concluída",
                            tint = if (set.completed) MaterialTheme.colorScheme.onPrimary else MaterialTheme.colorScheme.onSurfaceVariant,
                            modifier = Modifier.size(20.dp),
                        )
                    }
                }
            }

            Spacer(Modifier.height(8.dp))
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.End,
            ) {
                if (entry.sets.size > 1) {
                    TextButton(onClick = onRemoveLastSet) {
                        Icon(Icons.Filled.Close, contentDescription = null, modifier = Modifier.size(16.dp))
                        Spacer(Modifier.width(4.dp))
                        Text("Remover Série")
                    }
                }
                TextButton(onClick = onAddSet) {
                    Icon(Icons.Filled.Add, contentDescription = null, modifier = Modifier.size(16.dp))
                    Spacer(Modifier.width(4.dp))
                    Text("Adicionar Série")
                }
            }
        }
    }
}

@Composable
private fun SmallRoundStepperButton(
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    contentDescription: String,
    onClick: () -> Unit,
) {
    Box(
        modifier = Modifier
            .size(34.dp)
            .clip(CircleShape)
            .background(MaterialTheme.colorScheme.surface)
            .clickable(onClick = onClick),
        contentAlignment = Alignment.Center,
    ) {
        Icon(
            imageVector = icon,
            contentDescription = contentDescription,
            modifier = Modifier.size(16.dp),
            tint = MaterialTheme.colorScheme.onSurface,
        )
    }
}
