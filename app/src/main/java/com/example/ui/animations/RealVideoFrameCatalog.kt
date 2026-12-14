package com.example.ui.animations

import androidx.annotation.DrawableRes
import com.example.R
import com.example.data.model.CartoonAnimationType

enum class SpriteSheetLayout(val cols: Int, val rows: Int) {
    GRID_2X2(cols = 2, rows = 2),
    GRID_3X2(cols = 3, rows = 2),
    STRIP_4X1(cols = 4, rows = 1),
}

data class RealExerciseVideoSpec(
    @DrawableRes val spriteSheetRes: Int,
    val layout: SpriteSheetLayout,
    val frameSequence: List<Int>,
)

fun getRealExerciseVideoSpec(type: CartoonAnimationType): RealExerciseVideoSpec = when (type) {
    CartoonAnimationType.HIP_THRUST -> RealExerciseVideoSpec(
        spriteSheetRes = R.drawable.img_demo_hip_thrust_v3_1797224717080,
        layout = SpriteSheetLayout.GRID_3X2,
        frameSequence = listOf(0, 1, 2, 3, 4, 5, 0),
    )
    CartoonAnimationType.GLUTE_KICKBACK -> RealExerciseVideoSpec(
        spriteSheetRes = R.drawable.img_demo_kickback_v3_1797224802794,
        layout = SpriteSheetLayout.STRIP_4X1,
        frameSequence = listOf(0, 1, 2, 1, 3),
    )
    CartoonAnimationType.SQUAT -> RealExerciseVideoSpec(
        spriteSheetRes = R.drawable.img_demo_squat_v4_1797225206800,
        layout = SpriteSheetLayout.STRIP_4X1,
        frameSequence = listOf(0, 1, 2, 3, 0),
    )
    CartoonAnimationType.DEADLIFT -> RealExerciseVideoSpec(
        spriteSheetRes = R.drawable.img_demo_deadlift_v4_1797225206344,
        layout = SpriteSheetLayout.STRIP_4X1,
        frameSequence = listOf(0, 1, 2, 1, 3, 0),
    )
    CartoonAnimationType.LEG_PRESS -> RealExerciseVideoSpec(
        spriteSheetRes = R.drawable.img_demo_leg_press_v3_1797224778933,
        layout = SpriteSheetLayout.GRID_3X2,
        frameSequence = listOf(0, 1, 2, 3, 4, 5, 0),
    )
    CartoonAnimationType.BULGARIAN_SPLIT_SQUAT -> RealExerciseVideoSpec(
        spriteSheetRes = R.drawable.img_demo_bulgarian_v3_1797224717803,
        layout = SpriteSheetLayout.STRIP_4X1,
        frameSequence = listOf(0, 1, 2, 3, 0),
    )
    CartoonAnimationType.SUMO_SQUAT -> RealExerciseVideoSpec(
        spriteSheetRes = R.drawable.img_demo_sumo_squat_v3_1797224715204,
        layout = SpriteSheetLayout.STRIP_4X1,
        frameSequence = listOf(0, 1, 2, 3, 0),
    )
    CartoonAnimationType.CABLE_HIP_ABDUCTION -> RealExerciseVideoSpec(
        spriteSheetRes = R.drawable.img_demo_hip_abduction_v2_1797223739674,
        layout = SpriteSheetLayout.STRIP_4X1,
        frameSequence = listOf(0, 1, 2, 1, 3),
    )
    CartoonAnimationType.LUNGE -> RealExerciseVideoSpec(
        spriteSheetRes = R.drawable.img_demo_lunge_v4_1797225207592,
        layout = SpriteSheetLayout.STRIP_4X1,
        frameSequence = listOf(0, 1, 2, 3, 0),
    )
    CartoonAnimationType.LAT_PULLDOWN -> RealExerciseVideoSpec(
        spriteSheetRes = R.drawable.img_demo_lat_v4_1797225212649,
        layout = SpriteSheetLayout.STRIP_4X1,
        frameSequence = listOf(0, 1, 2, 3, 0),
    )
    CartoonAnimationType.BARBELL_ROW -> RealExerciseVideoSpec(
        spriteSheetRes = R.drawable.img_demo_row_v3_1797224755101,
        layout = SpriteSheetLayout.STRIP_4X1,
        frameSequence = listOf(0, 1, 2, 3, 0),
    )
    CartoonAnimationType.OVERHEAD_PRESS -> RealExerciseVideoSpec(
        spriteSheetRes = R.drawable.img_demo_overhead_v3_1797224749383,
        layout = SpriteSheetLayout.STRIP_4X1,
        frameSequence = listOf(0, 1, 2, 1, 3),
    )
    CartoonAnimationType.LATERAL_RAISE -> RealExerciseVideoSpec(
        spriteSheetRes = R.drawable.img_demo_lateral_v3_1797224749510,
        layout = SpriteSheetLayout.STRIP_4X1,
        frameSequence = listOf(0, 1, 2, 1, 3),
    )
    CartoonAnimationType.TRICEP_PUSHDOWN -> RealExerciseVideoSpec(
        spriteSheetRes = R.drawable.img_demo_tricep_v4_1797225212720,
        layout = SpriteSheetLayout.STRIP_4X1,
        frameSequence = listOf(0, 1, 2, 3, 0),
    )
    CartoonAnimationType.BICEP_CURL -> RealExerciseVideoSpec(
        spriteSheetRes = R.drawable.img_demo_bicep_v3_1797224754499,
        layout = SpriteSheetLayout.STRIP_4X1,
        frameSequence = listOf(0, 1, 2, 1, 3),
    )
    CartoonAnimationType.BENCH_PRESS -> RealExerciseVideoSpec(
        spriteSheetRes = R.drawable.img_demo_bench_press_v2_1797223767230,
        layout = SpriteSheetLayout.GRID_3X2,
        frameSequence = listOf(0, 1, 2, 3, 4, 5, 0),
    )
    CartoonAnimationType.PLANK -> RealExerciseVideoSpec(
        spriteSheetRes = R.drawable.img_demo_plank_v4_1797225210122,
        layout = SpriteSheetLayout.GRID_2X2,
        frameSequence = listOf(0, 1, 2, 3, 0),
    )
    CartoonAnimationType.PUSH_UP -> RealExerciseVideoSpec(
        spriteSheetRes = R.drawable.img_demo_push_up_1797223295201,
        layout = SpriteSheetLayout.GRID_2X2,
        frameSequence = listOf(0, 1, 2, 3, 0),
    )
}
