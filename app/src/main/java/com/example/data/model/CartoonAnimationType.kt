package com.example.data.model

enum class CartoonAnimationType(val label: String) {
    HIP_THRUST("Elevação Pélvica"),
    GLUTE_KICKBACK("Glúteo Coice na Polia"),
    SQUAT("Agachamento Livre"),
    DEADLIFT("Stiff com Barra"),
    LEG_PRESS("Leg Press 45°"),
    BULGARIAN_SPLIT_SQUAT("Agachamento Búlgaro"),
    SUMO_SQUAT("Agachamento Sumô"),
    CABLE_HIP_ABDUCTION("Abdução na Polia"),
    LUNGE("Afundo Avançado"),
    LAT_PULLDOWN("Puxada Frontal"),
    BARBELL_ROW("Remada Curvada"),
    OVERHEAD_PRESS("Desenvolvimento"),
    LATERAL_RAISE("Elevação Lateral"),
    TRICEP_PUSHDOWN("Tríceps na Polia"),
    BICEP_CURL("Rosca Direta"),
    BENCH_PRESS("Supino Reto"),
    PLANK("Prancha Isométrica"),
    PUSH_UP("Flexão de Braço"),
    ;

    companion object {
        fun fromName(raw: String): CartoonAnimationType =
            entries.firstOrNull { it.name == raw } ?: HIP_THRUST
    }
}
