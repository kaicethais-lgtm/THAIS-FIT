package com.example.ui.animations

import android.content.Context
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.util.LruCache
import androidx.annotation.DrawableRes
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Pause
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.Replay
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.IconButtonDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Slider
import androidx.compose.material3.SliderDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.produceState
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.runtime.withFrameNanos
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.IntSize
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.data.model.CartoonAnimationType
import com.example.ui.theme.BerryRoseSecondary
import com.example.ui.theme.LilacGlowTertiary
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import kotlin.math.floor
import kotlin.math.roundToInt

private object SpriteBitmapCache {
    private val maxKb = ((Runtime.getRuntime().maxMemory() / 1024L) / 6L)
        .toInt()
        .coerceIn(8 * 1024, 24 * 1024)

    private val cache = object : LruCache<String, CachedBitmapEntry>(maxKb) {
        override fun sizeOf(key: String, value: CachedBitmapEntry): Int = value.sizeKb
    }

    private data class CachedBitmapEntry(
        val bitmap: ImageBitmap,
        val sizeKb: Int,
    )

    fun get(resId: Int, sampleSize: Int): ImageBitmap? =
        cache.get("$resId:$sampleSize")?.bitmap

    fun loadOrDecode(context: Context, @DrawableRes resId: Int, sampleSize: Int): ImageBitmap? {
        val key = "$resId:$sampleSize"
        cache.get(key)?.let { return it.bitmap }
        val opts = BitmapFactory.Options().apply {
            inSampleSize = sampleSize
            inPreferredConfig = Bitmap.Config.RGB_565
        }
        val decoded = BitmapFactory.decodeResource(context.resources, resId, opts) ?: return null
        val sizeKb = (decoded.allocationByteCount / 1024).coerceAtLeast(1)
        val imageBitmap = decoded.asImageBitmap()
        cache.put(key, CachedBitmapEntry(imageBitmap, sizeKb))
        return imageBitmap
    }
}

@Composable
private fun rememberAsyncSpriteBitmap(
    @DrawableRes resId: Int,
    sampleSize: Int,
): ImageBitmap? {
    val context = LocalContext.current
    val cached = remember(resId, sampleSize) { SpriteBitmapCache.get(resId, sampleSize) }
    val loaded by produceState<ImageBitmap?>(initialValue = cached, key1 = resId, key2 = sampleSize) {
        if (value == null) {
            value = withContext(Dispatchers.IO) {
                SpriteBitmapCache.loadOrDecode(context.applicationContext, resId, sampleSize)
            }
        }
    }
    return loaded
}

@Composable
fun CartoonExercisePlayer(
    animationType: CartoonAnimationType,
    modifier: Modifier = Modifier,
    exerciseName: String = animationType.label,
    targetSets: Int = 4,
    targetReps: Int = 12,
    targetWeightKg: Float = 0f,
    restSeconds: Int = 75,
    autoPlay: Boolean = true,
) {
    val videoSpec = remember(animationType) { getRealExerciseVideoSpec(animationType) }
    val spriteBitmap = rememberAsyncSpriteBitmap(resId = videoSpec.spriteSheetRes, sampleSize = 1)

    var isPlaying by remember(animationType) { mutableStateOf(autoPlay) }
    var speed by remember { mutableFloatStateOf(1.0f) }
    var cycleProgress by remember(animationType) { mutableFloatStateOf(0f) }
    var simulateSeriesMode by remember { mutableStateOf(true) }
    var currentSetDemo by remember(animationType) { mutableIntStateOf(1) }
    var currentRepDemo by remember(animationType) { mutableIntStateOf(1) }
    var isRestingDemo by remember(animationType) { mutableStateOf(false) }
    var restTransitionProgress by remember { mutableFloatStateOf(0f) }
    var selectedPhaseIndex by remember(animationType) { mutableIntStateOf(0) }

    val safeSets = targetSets.coerceAtLeast(1)
    val safeReps = targetReps.coerceAtLeast(1)
    val spec = remember(animationType, targetWeightKg, safeSets, safeReps) {
        getExerciseDemoSpec(
            type = animationType,
            targetWeightKg = targetWeightKg,
            targetSets = safeSets,
            targetReps = safeReps,
        )
    }

    val demoRepsPerSet = if (animationType == CartoonAnimationType.PLANK) 3 else minOf(safeReps, 4)

    LaunchedEffect(isPlaying, speed, simulateSeriesMode, animationType) {
        if (!isPlaying) return@LaunchedEffect
        var lastNanos = 0L
        while (isPlaying) {
            withFrameNanos { frameNanos ->
                if (lastNanos != 0L) {
                    val deltaSec = (frameNanos - lastNanos) / 1_000_000_000f
                    if (isRestingDemo && simulateSeriesMode) {
                        restTransitionProgress += deltaSec / (1.8f / speed)
                        if (restTransitionProgress >= 1f) {
                            restTransitionProgress = 0f
                            isRestingDemo = false
                            currentRepDemo = 1
                            currentSetDemo = if (currentSetDemo >= safeSets) 1 else currentSetDemo + 1
                            cycleProgress = 0f
                        }
                    } else {
                        val cycleDurationSec = 2.15f / speed
                        val nextProgress = cycleProgress + deltaSec / cycleDurationSec
                        if (nextProgress >= 1f) {
                            cycleProgress = nextProgress % 1f
                            if (simulateSeriesMode) {
                                if (currentRepDemo >= demoRepsPerSet) {
                                    isRestingDemo = true
                                    restTransitionProgress = 0f
                                    cycleProgress = 0f
                                } else {
                                    currentRepDemo++
                                }
                            }
                        } else {
                            cycleProgress = nextProgress
                        }
                    }
                }
                lastNanos = frameNanos
            }
        }
    }

    val activePhaseIndex = when {
        cycleProgress < 0.16f -> 0
        cycleProgress < 0.42f -> 1
        cycleProgress < 0.62f -> 2
        else -> 3
    }
    val currentPhase = spec.phases.getOrElse(if (isPlaying) activePhaseIndex else selectedPhaseIndex) { spec.phases.first() }

    val phaseBadgeText = when {
        isRestingDemo -> "Intervalo entre séries · ${restSeconds}s"
        animationType == CartoonAnimationType.PLANK -> "Isometria · Core Ativo"
        else -> "${currentPhase.stepNumber}. ${currentPhase.title}"
    }

    val stageHeight = if (videoSpec.layout == SpriteSheetLayout.STRIP_4X1) 320.dp else 242.dp

    Column(
        modifier = modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(24.dp))
            .background(MaterialTheme.colorScheme.surfaceVariant)
            .border(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.55f), RoundedCornerShape(24.dp))
            .padding(12.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp),
    ) {
        // Photorealistic Video Stage starring Thais Fit
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(stageHeight)
                .clip(RoundedCornerShape(18.dp))
                .background(Color(0xFF0E0817)),
        ) {
            if (spriteBitmap != null) {
                Canvas(modifier = Modifier.fillMaxSize()) {
                    drawPhotorealisticVideoFrame(
                        bitmap = spriteBitmap,
                        layout = videoSpec.layout,
                        sequence = videoSpec.frameSequence,
                        progress = if (isRestingDemo) 0f else biomechProgress(cycleProgress),
                    )
                }
            } else {
                Box(
                    modifier = Modifier.fillMaxSize(),
                    contentAlignment = Alignment.Center,
                ) {
                    Image(
                        painter = painterResource(id = R.drawable.img_thais_fit_real_v3_1797224690042),
                        contentDescription = "Demonstração Thais Fit",
                        contentScale = ContentScale.Crop,
                        modifier = Modifier.fillMaxSize(),
                    )
                    CircularProgressIndicator(
                        color = LilacGlowTertiary,
                        strokeWidth = 3.dp,
                        modifier = Modifier.size(34.dp),
                    )
                }
            }

            // Subtle dark edge vignette for crisp HUD legibility
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(
                        Brush.verticalGradient(
                            colors = listOf(
                                Color(0x660A0512),
                                Color.Transparent,
                                Color.Transparent,
                                Color(0x880A0512),
                            )
                        )
                    )
            )

            // Top-left Live Phase Pill
            Surface(
                color = MaterialTheme.colorScheme.surface.copy(alpha = 0.88f),
                shape = RoundedCornerShape(50),
                modifier = Modifier
                    .align(Alignment.TopStart)
                    .padding(10.dp),
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp),
                ) {
                    Box(
                        modifier = Modifier
                            .size(8.dp)
                            .clip(CircleShape)
                            .background(
                                when {
                                    isRestingDemo -> BerryRoseSecondary
                                    isPlaying -> LilacGlowTertiary
                                    else -> MaterialTheme.colorScheme.onSurfaceVariant
                                }
                            )
                    )
                    Spacer(Modifier.width(6.dp))
                    Text(
                        text = phaseBadgeText,
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurface,
                        fontWeight = FontWeight.Bold,
                    )
                }
            }

            // Top-right Thais Fit Portrait Badge + Live Set Counter
            Surface(
                color = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.92f),
                shape = RoundedCornerShape(50),
                modifier = Modifier
                    .align(Alignment.TopEnd)
                    .padding(10.dp),
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier.padding(start = 4.dp, end = 10.dp, top = 3.dp, bottom = 3.dp),
                ) {
                    Image(
                        painter = painterResource(id = R.drawable.img_thais_fit_real_v3_1797224690042),
                        contentDescription = "Thais Fit",
                        contentScale = ContentScale.Crop,
                        modifier = Modifier
                            .size(22.dp)
                            .clip(CircleShape)
                            .border(1.dp, LilacGlowTertiary, CircleShape),
                    )
                    Spacer(Modifier.width(6.dp))
                    Text(
                        text = if (simulateSeriesMode) "Série $currentSetDemo/$safeSets" else "Thais Fit",
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onPrimaryContainer,
                        fontWeight = FontWeight.Bold,
                    )
                }
            }

            // Rest transition overlay between simulated sets
            if (isRestingDemo) {
                Box(
                    modifier = Modifier
                        .align(Alignment.Center)
                        .clip(RoundedCornerShape(16.dp))
                        .background(
                            Brush.horizontalGradient(
                                listOf(Color(0xE62E1147), Color(0xE64B175A))
                            )
                        )
                        .border(1.dp, LilacGlowTertiary.copy(alpha = 0.7f), RoundedCornerShape(16.dp))
                        .padding(horizontal = 16.dp, vertical = 10.dp),
                ) {
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        Text(
                            text = "Série $currentSetDemo concluída!",
                            style = MaterialTheme.typography.titleSmall,
                            color = Color.White,
                            fontWeight = FontWeight.Bold,
                        )
                        Text(
                            text = "Descanse ${restSeconds}s antes da Série ${if (currentSetDemo >= safeSets) 1 else currentSetDemo + 1}",
                            style = MaterialTheme.typography.labelSmall,
                            color = LilacGlowTertiary,
                        )
                    }
                }
            }

            // Bottom-left Live Rep & Load Counter
            Surface(
                color = Color(0xCC120B1D),
                shape = RoundedCornerShape(50),
                modifier = Modifier
                    .align(Alignment.BottomStart)
                    .padding(10.dp),
            ) {
                val repText = if (animationType == CartoonAnimationType.PLANK) {
                    "Tempo alvo: ${safeReps}s"
                } else {
                    "Rep $currentRepDemo/$demoRepsPerSet (Meta: $safeReps)"
                }
                val weightSuffix = if (targetWeightKg > 0f) " · ${targetWeightKg} kg" else ""
                Text(
                    text = "$repText$weightSuffix",
                    style = MaterialTheme.typography.labelSmall,
                    color = Color.White,
                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp),
                )
            }

            // Bottom-right Target Muscles Pill
            Surface(
                color = Color(0xCC120B1D),
                shape = RoundedCornerShape(50),
                modifier = Modifier
                    .align(Alignment.BottomEnd)
                    .padding(10.dp),
            ) {
                Text(
                    text = "Execução Real · HD",
                    style = MaterialTheme.typography.labelSmall,
                    color = LilacGlowTertiary,
                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp),
                )
            }
        }

        // Video Scrubber & Play/Pause Controls
        Row(
            verticalAlignment = Alignment.CenterVertically,
            modifier = Modifier.fillMaxWidth(),
        ) {
            IconButton(
                onClick = { isPlaying = !isPlaying },
                colors = IconButtonDefaults.filledIconButtonColors(
                    containerColor = MaterialTheme.colorScheme.primary,
                    contentColor = MaterialTheme.colorScheme.onPrimary,
                ),
                modifier = Modifier
                    .size(48.dp)
                    .testTag("cartoon_play_pause_button"),
            ) {
                Icon(
                    imageVector = if (isPlaying) Icons.Filled.Pause else Icons.Filled.PlayArrow,
                    contentDescription = if (isPlaying) "Pausar vídeo" else "Reproduzir vídeo",
                )
            }

            Spacer(Modifier.width(6.dp))

            Slider(
                value = cycleProgress,
                onValueChange = {
                    isPlaying = false
                    isRestingDemo = false
                    cycleProgress = it
                },
                colors = SliderDefaults.colors(
                    thumbColor = MaterialTheme.colorScheme.tertiary,
                    activeTrackColor = MaterialTheme.colorScheme.tertiary,
                    inactiveTrackColor = MaterialTheme.colorScheme.outline,
                ),
                modifier = Modifier.weight(1f),
            )

            IconButton(
                onClick = {
                    cycleProgress = 0f
                    currentSetDemo = 1
                    currentRepDemo = 1
                    isRestingDemo = false
                    isPlaying = true
                },
                modifier = Modifier.size(48.dp),
            ) {
                Icon(
                    imageVector = Icons.Filled.Replay,
                    contentDescription = "Reiniciar vídeo",
                    tint = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }
        }

        // Playback Speed & Series Simulation Chips
        Row(
            horizontalArrangement = Arrangement.spacedBy(6.dp),
            verticalAlignment = Alignment.CenterVertically,
            modifier = Modifier
                .fillMaxWidth()
                .horizontalScroll(rememberScrollState()),
        ) {
            listOf(0.5f to "0.5x Lento", 1.0f to "1x Normal", 1.5f to "1.5x").forEach { (spd, label) ->
                FilterChip(
                    selected = speed == spd,
                    onClick = { speed = spd },
                    label = { Text(label, style = MaterialTheme.typography.labelSmall) },
                    colors = FilterChipDefaults.filterChipColors(
                        selectedContainerColor = MaterialTheme.colorScheme.primary,
                        selectedLabelColor = MaterialTheme.colorScheme.onPrimary,
                    ),
                )
            }
            FilterChip(
                selected = simulateSeriesMode,
                onClick = {
                    simulateSeriesMode = !simulateSeriesMode
                    isRestingDemo = false
                    currentSetDemo = 1
                    currentRepDemo = 1
                },
                label = { Text("Simular Séries", style = MaterialTheme.typography.labelSmall) },
                colors = FilterChipDefaults.filterChipColors(
                    selectedContainerColor = MaterialTheme.colorScheme.secondary,
                    selectedLabelColor = MaterialTheme.colorScheme.onSecondary,
                ),
                modifier = Modifier.testTag("simulate_series_chip"),
            )
        }

        // Interactive 4-Phase Movement Breakdown
        Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
            Text(
                text = "Passo a Passo do Movimento (toque para pausar na fase):",
                style = MaterialTheme.typography.labelMedium,
                color = MaterialTheme.colorScheme.tertiary,
                fontWeight = FontWeight.Bold,
            )
            Row(
                horizontalArrangement = Arrangement.spacedBy(6.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .horizontalScroll(rememberScrollState()),
            ) {
                spec.phases.forEachIndexed { idx, phase ->
                    val selected = if (isPlaying) activePhaseIndex == idx else selectedPhaseIndex == idx
                    FilterChip(
                        selected = selected,
                        onClick = {
                            isPlaying = false
                            isRestingDemo = false
                            selectedPhaseIndex = idx
                            cycleProgress = phase.progressSample
                        },
                        label = {
                            Text("${phase.stepNumber}. ${phase.title}", style = MaterialTheme.typography.labelSmall)
                        },
                        colors = FilterChipDefaults.filterChipColors(
                            selectedContainerColor = MaterialTheme.colorScheme.primaryContainer,
                            selectedLabelColor = MaterialTheme.colorScheme.onPrimaryContainer,
                        ),
                        modifier = Modifier.testTag("phase_step_chip_${phase.stepNumber}"),
                    )
                }
            }

            // Thais Fit Live Coaching Speech Bubble
            Surface(
                color = MaterialTheme.colorScheme.surface,
                shape = RoundedCornerShape(14.dp),
                modifier = Modifier.fillMaxWidth(),
            ) {
                Row(
                    modifier = Modifier.padding(10.dp),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Image(
                        painter = painterResource(id = R.drawable.img_thais_fit_real_v3_1797224690042),
                        contentDescription = "Dica da Thais Fit",
                        contentScale = ContentScale.Crop,
                        modifier = Modifier
                            .size(40.dp)
                            .clip(CircleShape)
                            .border(1.5.dp, MaterialTheme.colorScheme.tertiary, CircleShape),
                    )
                    Spacer(Modifier.width(10.dp))
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = "Thais Fit · ${currentPhase.title}",
                            style = MaterialTheme.typography.labelMedium,
                            color = MaterialTheme.colorScheme.tertiary,
                            fontWeight = FontWeight.Bold,
                        )
                        Text(
                            text = currentPhase.instruction,
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurface,
                        )
                    }
                }
            }
        }

        // Complete Series Execution Guide ("Como Fazer as Séries")
        Surface(
            color = MaterialTheme.colorScheme.surface,
            shape = RoundedCornerShape(16.dp),
            modifier = Modifier
                .fillMaxWidth()
                .border(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.45f), RoundedCornerShape(16.dp))
                .testTag("series_demo_guide_card"),
        ) {
            Column(
                modifier = Modifier.padding(12.dp),
                verticalArrangement = Arrangement.spacedBy(6.dp),
            ) {
                Text(
                    text = "Como Fazer as Séries · $exerciseName",
                    style = MaterialTheme.typography.titleSmall,
                    color = MaterialTheme.colorScheme.tertiary,
                    fontWeight = FontWeight.Bold,
                )
                SeriesProtocolRow(step = "1. Aquecimento", detail = spec.warmupAdvice)
                val loadText = if (targetWeightKg > 0f) " com ${targetWeightKg} kg" else ""
                val repUnit = if (animationType == CartoonAnimationType.PLANK) "s" else " reps"
                SeriesProtocolRow(
                    step = "2. Séries de Trabalho",
                    detail = "Execute $safeSets séries de $safeReps$repUnit$loadText · Cadência ${spec.tempoLabel}.",
                )
                SeriesProtocolRow(step = "3. Respiração", detail = spec.breathingCue)
                SeriesProtocolRow(
                    step = "4. Descanso & Evolução",
                    detail = "Descanse ${restSeconds}s entre séries. ${spec.progressionTip}",
                )
            }
        }
    }
}

@Composable
private fun SeriesProtocolRow(
    step: String,
    detail: String,
) {
    Column(verticalArrangement = Arrangement.spacedBy(1.dp)) {
        Text(
            text = step,
            style = MaterialTheme.typography.labelMedium,
            color = MaterialTheme.colorScheme.secondary,
            fontWeight = FontWeight.Bold,
        )
        Text(
            text = detail,
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
    }
}

@Composable
fun CartoonMiniThumbnail(
    animationType: CartoonAnimationType,
    modifier: Modifier = Modifier,
) {
    val videoSpec = remember(animationType) { getRealExerciseVideoSpec(animationType) }
    val spriteBitmap = rememberAsyncSpriteBitmap(resId = videoSpec.spriteSheetRes, sampleSize = 4)

    Box(
        modifier = modifier
            .clip(RoundedCornerShape(14.dp))
            .background(Color(0xFF0E0817))
            .border(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.5f), RoundedCornerShape(14.dp)),
    ) {
        if (spriteBitmap != null) {
            Canvas(modifier = Modifier.fillMaxSize()) {
                drawPhotorealisticVideoFrame(
                    bitmap = spriteBitmap,
                    layout = videoSpec.layout,
                    sequence = videoSpec.frameSequence,
                    progress = 0.42f,
                    cropToFill = true,
                )
            }
        } else {
            Image(
                painter = painterResource(id = R.drawable.img_thais_fit_real_v3_1797224690042),
                contentDescription = animationType.label,
                contentScale = ContentScale.Crop,
                modifier = Modifier.fillMaxSize(),
            )
        }
    }
}

/**
 * Adds natural muscle-squeeze cadence: controlled descent/drive with a brief isometric
 * peak contraction pause at the midpoint of each repetition.
 */
private fun biomechProgress(linear: Float): Float {
    val t = linear.coerceIn(0f, 1f)
    // Gentle sine-shaped cadence modulation that lingers slightly at peak (0.5) & start (0/1)
    return (t - 0.055f * kotlin.math.sin(2f * kotlin.math.PI.toFloat() * 2f * t)).coerceIn(0f, 0.9999f)
}

/**
 * Slices sequential keyframes out of the photorealistic sprite sheet and glides
 * through a tight S-curve dissolve window so limbs stay crisp without slow ghosting.
 */
private fun DrawScope.drawPhotorealisticVideoFrame(
    bitmap: ImageBitmap,
    layout: SpriteSheetLayout,
    sequence: List<Int>,
    progress: Float,
    cropToFill: Boolean = false,
) {
    if (sequence.isEmpty()) return
    val p = progress.coerceIn(0f, 0.9999f)
    val maxIdx = (sequence.size - 1).coerceAtLeast(1)
    val scaled = p * maxIdx
    val idxA = floor(scaled).toInt().coerceIn(0, sequence.lastIndex)
    val idxB = (idxA + 1).coerceAtMost(sequence.lastIndex)
    val rawT = (scaled - idxA).coerceIn(0f, 1f)
    // Focused middle-window dissolve reduces double-exposure ghosting between frames
    val blendWindow = ((rawT - 0.22f) / 0.56f).coerceIn(0f, 1f)
    val smoothT = blendWindow * blendWindow * (3f - 2f * blendWindow)

    val frameA = sequence[idxA]
    val frameB = sequence[idxB]

    val cellW = bitmap.width / layout.cols
    val cellH = bitmap.height / layout.rows
    // Trim 2.2% margin per cell so panel dividers never bleed into edges
    val trimX = (cellW * 0.022f).roundToInt().coerceAtLeast(1)
    val trimY = (cellH * 0.022f).roundToInt().coerceAtLeast(1)
    val srcW = (cellW - trimX * 2).coerceAtLeast(1)
    val srcH = (cellH - trimY * 2).coerceAtLeast(1)

    fun cellOffset(frameIndex: Int): IntOffset {
        val col = frameIndex % layout.cols
        val row = frameIndex / layout.cols
        return IntOffset(col * cellW + trimX, row * cellH + trimY)
    }

    val dstW = size.width
    val dstH = size.height
    val srcAspect = srcW.toFloat() / srcH.toFloat()
    val dstAspect = dstW / dstH

    val drawSize: IntSize
    val drawOffset: IntOffset

    if (cropToFill || layout == SpriteSheetLayout.GRID_2X2 || layout == SpriteSheetLayout.GRID_3X2) {
        // Fill stage edge-to-edge while preserving natural aspect ratio (no stretching)
        if (srcAspect > dstAspect) {
            val w = (dstH * srcAspect).roundToInt()
            val h = dstH.roundToInt()
            drawSize = IntSize(w, h)
            drawOffset = IntOffset(((dstW - w) * 0.5f).roundToInt(), 0)
        } else {
            val w = dstW.roundToInt()
            val h = (dstW / srcAspect).roundToInt()
            drawSize = IntSize(w, h)
            val topBias = if (layout == SpriteSheetLayout.STRIP_4X1) 0.14f else 0.5f
            drawOffset = IntOffset(0, ((dstH - h) * topBias).roundToInt())
        }
    } else {
        // Vertical 4x1 strip: fit cleanly inside studio stage without clipping head or sneakers
        val h = dstH.roundToInt()
        val w = (dstH * srcAspect).roundToInt()
        drawSize = IntSize(w, h)
        drawOffset = IntOffset(((dstW - w) * 0.5f).roundToInt(), 0)
    }

    // Subtle dark purple studio backdrop behind vertical portrait frames
    drawRect(
        brush = Brush.radialGradient(
            colors = listOf(Color(0xFF281542), Color(0xFF0E0817)),
            center = Offset(dstW * 0.5f, dstH * 0.5f),
            radius = dstW * 0.65f,
        ),
        size = Size(dstW, dstH),
    )

    drawImage(
        image = bitmap,
        srcOffset = cellOffset(frameA),
        srcSize = IntSize(srcW, srcH),
        dstOffset = drawOffset,
        dstSize = drawSize,
        alpha = 1f,
    )
    if (frameB != frameA && smoothT > 0.01f) {
        drawImage(
            image = bitmap,
            srcOffset = cellOffset(frameB),
            srcSize = IntSize(srcW, srcH),
            dstOffset = drawOffset,
            dstSize = drawSize,
            alpha = smoothT,
        )
    }

    // Soft side edge feather for STRIP_4X1 inside wide stage
    if (!cropToFill && layout == SpriteSheetLayout.STRIP_4X1 && drawOffset.x > 4) {
        val featherW = 22f
        val leftX = drawOffset.x.toFloat()
        val rightX = (drawOffset.x + drawSize.width).toFloat()
        drawRect(
            brush = Brush.horizontalGradient(
                listOf(Color(0xFF0E0817), Color.Transparent),
                startX = leftX,
                endX = leftX + featherW,
            ),
            topLeft = Offset(leftX - 2f, 0f),
            size = Size(featherW + 2f, dstH),
        )
        drawRect(
            brush = Brush.horizontalGradient(
                listOf(Color.Transparent, Color(0xFF0E0817)),
                startX = rightX - featherW,
                endX = rightX,
            ),
            topLeft = Offset(rightX - featherW, 0f),
            size = Size(featherW + 2f, dstH),
        )
    }
}
