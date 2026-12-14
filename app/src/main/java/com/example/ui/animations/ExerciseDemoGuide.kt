package com.example.ui.animations

import com.example.data.model.CartoonAnimationType

data class MovementPhaseTip(
    val stepNumber: Int,
    val title: String,
    val progressSample: Float,
    val instruction: String,
)

data class ExerciseSeriesDemoSpec(
    val tempoLabel: String,
    val breathingCue: String,
    val targetMuscles: String,
    val warmupAdvice: String,
    val progressionTip: String,
    val phases: List<MovementPhaseTip>,
)

fun getExerciseDemoSpec(
    type: CartoonAnimationType,
    targetWeightKg: Float,
    targetSets: Int,
    targetReps: Int,
): ExerciseSeriesDemoSpec {
    val warmupKg = if (targetWeightKg > 0f) {
        val half = ((targetWeightKg * 0.5f) / 2.5f).toInt() * 2.5f
        if (half >= 5f) "${if (half % 1f == 0f) half.toInt() else half} kg" else "barra/carga leve"
    } else {
        "peso corporal leve"
    }

    return when (type) {
        CartoonAnimationType.HIP_THRUST -> ExerciseSeriesDemoSpec(
            tempoLabel = "2-2-1 · 2s descida · 2s pico · 1s subida",
            breathingCue = "Inspire na descida · Expire forte travando o glúteo no topo",
            targetMuscles = "Glúteo Máximo, Glúteo Médio & Posteriores",
            warmupAdvice = "1 série de ativação com $warmupKg (12–15 reps) antes das $targetSets séries válidas.",
            progressionTip = "Quando completar todas as $targetSets×$targetReps com 2s de isometria no topo, suba +2,5 a +5 kg.",
            phases = listOf(
                MovementPhaseTip(1, "Preparação", 0.04f, "Apoie a ponta das escápulas no banco, queixo recolhido e joelhos a 90° no topo."),
                MovementPhaseTip(2, "Subida Forte", 0.34f, "Empurre pelos calcanhares mantendo a pelve em retroversão sem arquear a lombar."),
                MovementPhaseTip(3, "Pico (2s)", 0.50f, "Alinhe ombros, quadril e joelhos em linha reta contraindo o glúteo ao máximo."),
                MovementPhaseTip(4, "Controle", 0.80f, "Desça o quadril controlando em 2 segundos sem perder a tensão antes da próxima rep."),
            ),
        )
        CartoonAnimationType.GLUTE_KICKBACK -> ExerciseSeriesDemoSpec(
            tempoLabel = "2-1-1 · 2s retorno · 1s pico · 1s chute",
            breathingCue = "Expire estendendo a perna · Inspire trazendo o joelho de volta",
            targetMuscles = "Glúteo Máximo (contorno inferior) & Glúteo Médio",
            warmupAdvice = "1 série unilateral leve ($warmupKg) por lado para sentir o glúteo antes de carregar.",
            progressionTip = "Execute todas as $targetReps reps de uma perna, descanse 15s e faça a outra antes do intervalo.",
            phases = listOf(
                MovementPhaseTip(1, "Apoio Firme", 0.04f, "Segure na torre da polia, tronco inclinado ~25° e abdômen bem travado."),
                MovementPhaseTip(2, "Extensão", 0.34f, "Empurre o calcanhar para trás e levemente para fora sem girar o quadril."),
                MovementPhaseTip(3, "Pico Glúteo", 0.50f, "Segure 1 segundo no topo com a perna quase estendida e lombar imóvel."),
                MovementPhaseTip(4, "Retorno", 0.80f, "Volte devagar resistindo ao cabo até alinhar ao lado da perna de apoio."),
            ),
        )
        CartoonAnimationType.SQUAT -> ExerciseSeriesDemoSpec(
            tempoLabel = "3-1-1 · 3s descida · 1s base · 1s subida",
            breathingCue = "Inspire fundo travando o core antes de descer · Expire na subida",
            targetMuscles = "Quadríceps, Glúteos & Adutores",
            warmupAdvice = "Faça 1 série de mobilidade + 1 série preparatória com $warmupKg para aquecer quadris.",
            progressionTip = "Mantenha a profundidade igual em todas as $targetSets séries antes de aumentar a carga.",
            phases = listOf(
                MovementPhaseTip(1, "Base Firme", 0.04f, "Pés firmes no chão, joelhos apontando na mesma direção das pontas dos pés."),
                MovementPhaseTip(2, "Descida 3s", 0.32f, "Empurre o quadril para trás e para baixo mantendo o peito aberto."),
                MovementPhaseTip(3, "Profundidade", 0.50f, "Passe levemente dos 90° sem arredondar a lombar nem tirar calcanhares."),
                MovementPhaseTip(4, "Subida", 0.78f, "Empurre o chão com os pés inteiros estendendo joelhos e quadril juntos."),
            ),
        )
        CartoonAnimationType.DEADLIFT -> ExerciseSeriesDemoSpec(
            tempoLabel = "3-1-1 · 3s descida · 1s alongamento · 1s subida",
            breathingCue = "Inspire travando as escápulas · Expire trazendo o quadril à frente",
            targetMuscles = "Posteriores de Coxa & Transição Glúteo-Posterior",
            warmupAdvice = "1 série leve com $warmupKg focando em sentir o alongamento atrás da coxa.",
            progressionTip = "Só aumente a carga se a coluna permanecer 100% neutra até a última repetição.",
            phases = listOf(
                MovementPhaseTip(1, "Postura", 0.04f, "Barra rente às coxas, ombros encaixados para trás e joelhos semiflexionados."),
                MovementPhaseTip(2, "Quadril Atrás", 0.34f, "Deslize a barra colada nas pernas empurrando o quadril bem para trás."),
                MovementPhaseTip(3, "Alongamento", 0.50f, "Desça até abaixo dos joelhos sentindo máxima tensão nos posteriores."),
                MovementPhaseTip(4, "Retorno", 0.78f, "Contraia glúteos e posteriores trazendo o quadril de volta à posição ereta."),
            ),
        )
        CartoonAnimationType.LEG_PRESS -> ExerciseSeriesDemoSpec(
            tempoLabel = "3-0-1 · 3s descida · subida firme sem travar joelho",
            breathingCue = "Inspire descendo a plataforma · Expire empurrando sem travar",
            targetMuscles = "Quadríceps, Glúteos & Coxas",
            warmupAdvice = "1 série de 15 reps com $warmupKg para lubrificar os joelhos.",
            progressionTip = "Pés mais altos na plataforma aumentam o trabalho de glúteos e posteriores.",
            phases = listOf(
                MovementPhaseTip(1, "Apoio Lombar", 0.04f, "Lombar e glúteos totalmente colados no encosto, pés altos e alinhados."),
                MovementPhaseTip(2, "Descida", 0.34f, "Flexione os joelhos em direção aos ombros sem tirar o quadril do banco."),
                MovementPhaseTip(3, "Ângulo 90°", 0.50f, "Pare quando as coxas chegarem perto do abdômen com calcanhares firmes."),
                MovementPhaseTip(4, "Empurrão", 0.78f, "Empurre a plataforma mantendo microflexão de joelhos ao final."),
            ),
        )
        CartoonAnimationType.BULGARIAN_SPLIT_SQUAT -> ExerciseSeriesDemoSpec(
            tempoLabel = "3-1-1 · 3s descida · 1s base · 1s subida unilateral",
            breathingCue = "Inspire descendo com controle · Expire empurrando pelo calcanhar da frente",
            targetMuscles = "Glúteo Máximo (Unilateral), Quadríceps & Estabilizadores",
            warmupAdvice = "Faça 8 reps livres por perna ajustando a distância do banco antes de pegar $warmupKg.",
            progressionTip = "Incline o tronco ~20° à frente para isolar ainda mais o glúteo na subida.",
            phases = listOf(
                MovementPhaseTip(1, "Apoio Traseiro", 0.04f, "Peito do pé apoiado no banco atrás e pé da frente bem firme no chão."),
                MovementPhaseTip(2, "Descida Profunda", 0.34f, "Desça o quadril para trás e para baixo sem deixar o joelho cair para dentro."),
                MovementPhaseTip(3, "Pico Glúteo", 0.50f, "Coxa da frente paralela ao chão com alongamento máximo do glúteo."),
                MovementPhaseTip(4, "Impulso", 0.78f, "Empurre pelo calcanhar da frente sem jogar o peso para o pé de trás."),
            ),
        )
        CartoonAnimationType.SUMO_SQUAT -> ExerciseSeriesDemoSpec(
            tempoLabel = "3-2-1 · 3s descida · 2s base · 1s subida",
            breathingCue = "Inspire abrindo os joelhos · Expire fechando o glúteo no topo",
            targetMuscles = "Glúteo Máximo, Adutores (Interno da Coxa) & Quadríceps",
            warmupAdvice = "1 série de mobilidade de quadril + 12 reps leves com $warmupKg.",
            progressionTip = "Use 2 steps baixos sob os pés se quiser amplitude extra no nível avançado.",
            phases = listOf(
                MovementPhaseTip(1, "Base Aberta", 0.04f, "Pés bem afastados e pontas giradas ~40° para fora, halter firme no centro."),
                MovementPhaseTip(2, "Abertura", 0.34f, "Desça empurrando os joelhos para fora na mesma linha dos dedos."),
                MovementPhaseTip(3, "Amplitude Total", 0.50f, "Quebre a linha paralela mantendo a coluna reta e peito alto."),
                MovementPhaseTip(4, "Contração", 0.78f, "Suba apertando glúteos e parte interna das coxas sem travar joelhos."),
            ),
        )
        CartoonAnimationType.CABLE_HIP_ABDUCTION -> ExerciseSeriesDemoSpec(
            tempoLabel = "2-1-2 · 1s abertura · 1s pico · 2s retorno",
            breathingCue = "Expire abrindo a perna na diagonal · Inspire controlando a volta",
            targetMuscles = "Glúteo Médio (Contorno Lateral) & Glúteo Mínimo",
            warmupAdvice = "Comece pela perna menos dominante com $warmupKg para garantir simetria.",
            progressionTip = "Faça sem descanso entre uma perna e outra e descanse apenas após fechar os dois lados.",
            phases = listOf(
                MovementPhaseTip(1, "Base Firme", 0.04f, "Segure na torre, perna de apoio firme e abdômen contraído."),
                MovementPhaseTip(2, "Abertura Lateral", 0.34f, "Eleve a perna para o lado e levemente para trás sem inclinar a cintura."),
                MovementPhaseTip(3, "Pico Lateral", 0.50f, "Segure 1 segundo sentindo a lateral superior do glúteo queimar."),
                MovementPhaseTip(4, "Retorno Lento", 0.80f, "Resista ao cabo na volta sem deixar os pesos baterem antes de finalizar."),
            ),
        )
        CartoonAnimationType.LUNGE -> ExerciseSeriesDemoSpec(
            tempoLabel = "2-1-1 · 2s descida · 1s base · 1s subida",
            breathingCue = "Inspire descendo reto · Expire subindo firme pela perna da frente",
            targetMuscles = "Quadríceps, Glúteo Máximo & Posterior de Coxa",
            warmupAdvice = "1 série de 10 passadas sem carga para alinhar equilíbrio e amplitude.",
            progressionTip = "Para nível avançado, faça drop-set na última série soltando os halteres até a falha.",
            phases = listOf(
                MovementPhaseTip(1, "Passo Longo", 0.04f, "Tronco ereto, passada firme e halteres estabilizados ao lado do quadril."),
                MovementPhaseTip(2, "Descida Vertical", 0.34f, "Abaixe o joelho de trás em direção ao chão mantendo o tornozelo da frente estável."),
                MovementPhaseTip(3, "Duplo 90°", 0.50f, "Forme 90 graus nos dois joelhos sem tocar o joelho de trás com impacto."),
                MovementPhaseTip(4, "Subida Firme", 0.78f, "Empurre pelo calcanhar da frente mantendo o abdômen travado."),
            ),
        )
        CartoonAnimationType.LAT_PULLDOWN -> ExerciseSeriesDemoSpec(
            tempoLabel = "2-1-2 · 1s puxada · 1s contração · 2s subida",
            breathingCue = "Expire puxando a barra ao peito · Inspire alongando em cima",
            targetMuscles = "Dorsais, Costas & Postura Elegante",
            warmupAdvice = "1 série leve com $warmupKg focando em abaixar os ombros antes de dobrar os cotovelos.",
            progressionTip = "Evite balançar o tronco: puxe com os cotovelos apontando para baixo.",
            phases = listOf(
                MovementPhaseTip(1, "Alongamento", 0.04f, "Braços estendidos acima, escápulas soltas e peito levemente elevado."),
                MovementPhaseTip(2, "Puxada", 0.34f, "Abaixe os ombros e traga os cotovelos para baixo junto às costelas."),
                MovementPhaseTip(3, "Pico Costas", 0.50f, "Barra próxima à clavícula segurando 1s com as escápulas unidas."),
                MovementPhaseTip(4, "Retorno", 0.80f, "Suba a barra de forma controlada sentindo toda a lateral das costas."),
            ),
        )
        CartoonAnimationType.BARBELL_ROW -> ExerciseSeriesDemoSpec(
            tempoLabel = "2-1-1 · 1s remada · 1s pico · 2s descida",
            breathingCue = "Expire remando em direção ao umbigo · Inspire descendo",
            targetMuscles = "Dorsais, Romboides & Estabilidade Lombar",
            warmupAdvice = "1 série técnica com $warmupKg ajustando a inclinação neutra do tronco.",
            progressionTip = "Puxe em direção à linha do umbigo para ativar mais o meio das costas.",
            phases = listOf(
                MovementPhaseTip(1, "Inclinação", 0.04f, "Tronco firme a ~45°, abdômen contraído e coluna alinhada."),
                MovementPhaseTip(2, "Remada", 0.34f, "Traga os cotovelos para trás rente ao corpo fechando as escápulas."),
                MovementPhaseTip(3, "Contração", 0.50f, "Segure a barra perto do abdômen por 1 segundo sem subir os ombros."),
                MovementPhaseTip(4, "Descida", 0.80f, "Estenda os braços devagar mantendo o tronco completamente estável."),
            ),
        )
        CartoonAnimationType.OVERHEAD_PRESS -> ExerciseSeriesDemoSpec(
            tempoLabel = "2-0-1 · 1s subida · 2s descida controlada",
            breathingCue = "Inspire antes de empurrar · Expire elevando os halteres",
            targetMuscles = "Deltoides (Ombros Desenhados) & Tríceps",
            warmupAdvice = "1 série leve de mobilidade escapular e desenvolvimento com $warmupKg.",
            progressionTip = "Contraia abdômen e glúteos para proteger a lombar durante toda a série.",
            phases = listOf(
                MovementPhaseTip(1, "Base", 0.04f, "Halteres na altura das orelhas, cotovelos levemente à frente do tronco."),
                MovementPhaseTip(2, "Subida", 0.34f, "Empurre os halteres acima da cabeça sem encolher o trapézio."),
                MovementPhaseTip(3, "Topo", 0.50f, "Braços alinhados ao lado das orelhas, core firme e coluna neutra."),
                MovementPhaseTip(4, "Descida", 0.80f, "Retorne devagar em 2s até a linha do queixo mantendo tensão."),
            ),
        )
        CartoonAnimationType.LATERAL_RAISE -> ExerciseSeriesDemoSpec(
            tempoLabel = "2-1-1 · 1s subida · 1s topo · 2s descida",
            breathingCue = "Expire elevando os braços · Inspire segurando a descida",
            targetMuscles = "Deltoide Lateral (Proporção Ombro-Cintura)",
            warmupAdvice = "1 série leve ($warmupKg) com foco em não usar impulso do quadril.",
            progressionTip = "Pense em empurrar os halteres para os lados da sala, não para cima.",
            phases = listOf(
                MovementPhaseTip(1, "Início", 0.04f, "Braços ao lado do corpo, cotovelos com microflexão fixa."),
                MovementPhaseTip(2, "Elevação", 0.34f, "Suba os braços lateralmente liderando com os cotovelos."),
                MovementPhaseTip(3, "Linha Ombros", 0.50f, "Pare na altura dos ombros segurando 1 segundo de contração."),
                MovementPhaseTip(4, "Descida Lenta", 0.80f, "Desça resistindo à gravidade sem encostar os halteres no corpo."),
            ),
        )
        CartoonAnimationType.TRICEP_PUSHDOWN -> ExerciseSeriesDemoSpec(
            tempoLabel = "2-1-1 · 1s extensão · 1s pico · 2s retorno",
            breathingCue = "Expire empurrando o cabo para baixo · Inspire subindo",
            targetMuscles = "Tríceps (Firmeza Posterior do Braço)",
            warmupAdvice = "1 série leve com $warmupKg ajustando os cotovelos colados na cintura.",
            progressionTip = "Não deixe os cotovelos avançarem para frente quando o peso ficar pesado.",
            phases = listOf(
                MovementPhaseTip(1, "Encaixe", 0.04f, "Cotovelos travados ao lado das costelas e peito erguido."),
                MovementPhaseTip(2, "Extensão", 0.34f, "Empurre a barra/corda para baixo girando apenas o antebraço."),
                MovementPhaseTip(3, "Trava Tríceps", 0.50f, "Estenda completo embaixo e aperte o tríceps por 1 segundo."),
                MovementPhaseTip(4, "Controle", 0.80f, "Suba até 90° nos cotovelos sem perder o alinhamento dos ombros."),
            ),
        )
        CartoonAnimationType.BICEP_CURL -> ExerciseSeriesDemoSpec(
            tempoLabel = "2-1-1 · 1s subida · 1s pico · 2s descida",
            breathingCue = "Expire subindo o peso · Inspire controlando a descida",
            targetMuscles = "Bíceps & Antebraços Definidos",
            warmupAdvice = "1 série com $warmupKg para ativar os cotovelos e antebraços.",
            progressionTip = "Mantenha a descida lenta (2–3s) para máxima definição muscular.",
            phases = listOf(
                MovementPhaseTip(1, "Postura", 0.04f, "Braços estendidos ao lado do corpo, ombros para trás e core firme."),
                MovementPhaseTip(2, "Flexão", 0.34f, "Suba os halteres mantendo os cotovelos parados ao lado do tronco."),
                MovementPhaseTip(3, "Pico", 0.50f, "Contraia o bíceps no topo por 1s sem jogar os ombros para frente."),
                MovementPhaseTip(4, "Descida", 0.80f, "Estenda os braços suavemente controlando todo o percurso."),
            ),
        )
        CartoonAnimationType.BENCH_PRESS -> ExerciseSeriesDemoSpec(
            tempoLabel = "2-1-1 · 2s descida · 1s peito · 1s subida",
            breathingCue = "Inspire descendo a barra · Expire empurrando firme",
            targetMuscles = "Peitoral, Ombros Anteriores & Tríceps",
            warmupAdvice = "1 série de aquecimento com $warmupKg ajustando a pegada.",
            progressionTip = "Mantenha escápulas fechadas no banco e pés firmes no chão.",
            phases = listOf(
                MovementPhaseTip(1, "Estabilidade", 0.04f, "Braços estendidos, escápulas apoiadas no banco e pés firmes."),
                MovementPhaseTip(2, "Descida", 0.34f, "Desça a barra em direção ao meio do peito com cotovelos a 45°."),
                MovementPhaseTip(3, "Base", 0.50f, "Toque leve e controlado mantendo a tensão no peitoral."),
                MovementPhaseTip(4, "Empurrão", 0.80f, "Empurre de volta até a posição inicial sem perder a postura."),
            ),
        )
        CartoonAnimationType.PLANK -> ExerciseSeriesDemoSpec(
            tempoLabel = "Isometria · 30–60s por série",
            breathingCue = "Respiração contínua pelo diafragma mantendo umbigo sugado",
            targetMuscles = "Transverso Abdominal (Cintura) & Core Profundo",
            warmupAdvice = "Comece cada série alinhando primeiro cotovelos sob os ombros e glúteos contraídos.",
            progressionTip = "Quando sustentar ${targetReps}s com postura impecável em $targetSets séries, aumente +10s.",
            phases = listOf(
                MovementPhaseTip(1, "Alinhamento", 0.15f, "Cotovelos exatamente abaixo dos ombros e olhar voltado para o colchonete."),
                MovementPhaseTip(2, "Ativação", 0.40f, "Sugue o umbigo para dentro e contraia glúteos e coxas juntos."),
                MovementPhaseTip(3, "Resistência", 0.65f, "Mantenha o quadril na mesma linha dos ombros sem deixar cair."),
                MovementPhaseTip(4, "Respiração", 0.90f, "Respire curto e constante até completar os segundos da série."),
            ),
        )
        CartoonAnimationType.PUSH_UP -> ExerciseSeriesDemoSpec(
            tempoLabel = "2-1-1 · 2s descida · 1s baixo · 1s subida",
            breathingCue = "Inspire descendo o tronco · Expire empurrando o chão",
            targetMuscles = "Peitoral, Ombros, Tríceps & Core",
            warmupAdvice = "Se necessário, inicie a 1ª série em banco inclinado para aquecer ombros e punhos.",
            progressionTip = "Cotovelos a 45° protegem seus ombros e fortalecem mais os braços.",
            phases = listOf(
                MovementPhaseTip(1, "Prancha Alta", 0.04f, "Mãos um pouco além dos ombros e corpo reto dos pés à cabeça."),
                MovementPhaseTip(2, "Descida", 0.34f, "Flexione os cotovelos a 45° levando o peito em direção ao solo."),
                MovementPhaseTip(3, "Ponto Baixo", 0.50f, "Aproxime o peito do chão mantendo o quadril alinhado."),
                MovementPhaseTip(4, "Empurrão", 0.80f, "Empurre o solo com firmeza mantendo o abdômen travado."),
            ),
        )
    }
}
