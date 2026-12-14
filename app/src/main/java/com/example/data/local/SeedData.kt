package com.example.data.local

import com.example.data.model.CartoonAnimationType
import com.example.data.model.ExerciseEntity
import com.example.data.model.RoutineItemEntity
import com.example.data.model.SetLogEntity
import com.example.data.model.WorkoutLogEntity
import com.example.data.model.WorkoutRoutineEntity

object SeedData {

    suspend fun populateIfEmpty(dao: WorkoutDao) {
        if (dao.countRoutines() > 0) return

        // 1. Catalogo focado em treinos femininos com Thais Fit
        val hipThrustId = dao.insertExercise(
            ExerciseEntity(
                name = "Elevação Pélvica com Barra",
                muscleGroup = "Glúteos",
                equipment = "Barra e Banco",
                animationType = CartoonAnimationType.HIP_THRUST.name,
                description = "Exercício principal para construir glúteos fortes, arredondados e empinados com máxima ativação.",
                formTips = "Apoie as escápulas no banco, mantenha o queixo recolhido, pés firmes e empurre o quadril até alinhar joelhos e tronco segurando 2s no topo.",
                commonMistake = "Hiperextender a lombar no topo ou colocar os pés muito longe do quadril.",
                defaultSets = 4,
                defaultReps = 12,
                currentWeightKg = 95f,
            )
        )
        val gluteKickbackId = dao.insertExercise(
            ExerciseEntity(
                name = "Glúteo Coice na Polia",
                muscleGroup = "Glúteos",
                equipment = "Polia Baixa e Tornozeleira",
                animationType = CartoonAnimationType.GLUTE_KICKBACK.name,
                description = "Isolamento perfeito para o glúteo máximo e contorno inferior sem sobrecarregar as coxas.",
                formTips = "Incline levemente o tronco apoiada na torre, contraia o abdômen e estenda a perna para trás e levemente na diagonal.",
                commonMistake = "Curvar a lombar para jogar a perna mais alto usando impulso.",
                defaultSets = 4,
                defaultReps = 15,
                currentWeightKg = 22.5f,
            )
        )
        val squatId = dao.insertExercise(
            ExerciseEntity(
                name = "Agachamento Livre / Sumô",
                muscleGroup = "Pernas",
                equipment = "Barra e Rack",
                animationType = CartoonAnimationType.SQUAT.name,
                description = "Trabalha quadríceps, glúteos e parte interna das coxas, deixando pernas firmes e definidas.",
                formTips = "Pés na largura dos ombros (ou mais abertos no sumô), joelhos alinhados às pontas dos pés, desça controlando com a coluna neutra.",
                commonMistake = "Deixar os joelhos fecharem para dentro ou tirar os calcanhares do chão.",
                defaultSets = 4,
                defaultReps = 10,
                currentWeightKg = 65f,
            )
        )
        val legPressId = dao.insertExercise(
            ExerciseEntity(
                name = "Leg Press 45° (Pés Altos)",
                muscleGroup = "Pernas",
                equipment = "Máquina 45°",
                animationType = CartoonAnimationType.LEG_PRESS.name,
                description = "Excelente para volume de coxas e ênfase em glúteos posicionando os pés mais altos na plataforma.",
                formTips = "Mantenha a lombar e o quadril colados no encosto durante toda a descida até 90° nos joelhos.",
                commonMistake = "Tirar o quadril do banco ao descer demais ou travar os joelhos no topo.",
                defaultSets = 4,
                defaultReps = 12,
                currentWeightKg = 130f,
            )
        )
        val deadliftId = dao.insertExercise(
            ExerciseEntity(
                name = "Stiff com Barra",
                muscleGroup = "Posterior",
                equipment = "Barra / Halteres",
                animationType = CartoonAnimationType.DEADLIFT.name,
                description = "Modela a parte posterior da coxa e a transição entre posterior e glúteo com alongamento profundo.",
                formTips = "Joelhos semiflexionados fixos, empurre o quadril para trás mantendo a barra próxima às pernas e coluna reta.",
                commonMistake = "Arredondar as costas ou transformar o movimento em agachamento.",
                defaultSets = 4,
                defaultReps = 10,
                currentWeightKg = 55f,
            )
        )
        val latPulldownId = dao.insertExercise(
            ExerciseEntity(
                name = "Puxada Frontal Aberta",
                muscleGroup = "Costas",
                equipment = "Polia Alta",
                animationType = CartoonAnimationType.LAT_PULLDOWN.name,
                description = "Desenvolve postura elegante e costas desenhadas, criando visual de cintura mais fina.",
                formTips = "Abaixe os ombros antes de puxar, leve a barra ao peito superior e controle a subida alongando as dorsais.",
                commonMistake = "Encolher os ombros ou balançar demais o tronco para trás.",
                defaultSets = 3,
                defaultReps = 12,
                currentWeightKg = 37.5f,
            )
        )
        val barbellRowId = dao.insertExercise(
            ExerciseEntity(
                name = "Remada Curvada",
                muscleGroup = "Costas",
                equipment = "Barra / Halteres",
                animationType = CartoonAnimationType.BARBELL_ROW.name,
                description = "Fortalece a musculatura das costas, melhora a postura e previne dores lombares.",
                formTips = "Tronco inclinado com abdômen ativo, puxe os cotovelos para trás fechando as escápulas.",
                commonMistake = "Curvar a lombar ou puxar usando apenas os bíceps.",
                defaultSets = 3,
                defaultReps = 12,
                currentWeightKg = 32.5f,
            )
        )
        val shoulderPressId = dao.insertExercise(
            ExerciseEntity(
                name = "Desenvolvimento com Halteres",
                muscleGroup = "Ombros",
                equipment = "Halteres",
                animationType = CartoonAnimationType.OVERHEAD_PRESS.name,
                description = "Define os ombros de forma harmoniosa sem alargar excessivamente o trapézio.",
                formTips = "Mantenha o core firme para não arquear a lombar e empurre os halteres acima da cabeça.",
                commonMistake = "Subir os ombros junto às orelhas ou hiperextender a coluna.",
                defaultSets = 3,
                defaultReps = 12,
                currentWeightKg = 18f,
            )
        )
        val lateralRaiseId = dao.insertExercise(
            ExerciseEntity(
                name = "Elevação Lateral",
                muscleGroup = "Ombros",
                equipment = "Halteres",
                animationType = CartoonAnimationType.LATERAL_RAISE.name,
                description = "Traz desenho arredondado aos ombros, valorizando a proporção com a cintura.",
                formTips = "Cotovelos levemente dobrados, eleve os halteres até a linha dos ombros controlando a descida.",
                commonMistake = "Usar impulso do quadril ou passar muito acima da altura dos ombros.",
                defaultSets = 3,
                defaultReps = 15,
                currentWeightKg = 6f,
            )
        )
        val tricepPushdownId = dao.insertExercise(
            ExerciseEntity(
                name = "Tríceps na Polia (Tchauzinho)",
                muscleGroup = "Braços",
                equipment = "Cabo / Corda",
                animationType = CartoonAnimationType.TRICEP_PUSHDOWN.name,
                description = "Firmeza e definição na parte posterior do braço.",
                formTips = "Cotovelos fixos ao lado do corpo, abra a corda no final da extensão contraindo o tríceps.",
                commonMistake = "Movimentar os ombros e cotovelos durante a repetição.",
                defaultSets = 3,
                defaultReps = 15,
                currentWeightKg = 20f,
            )
        )
        val bicepCurlId = dao.insertExercise(
            ExerciseEntity(
                name = "Rosca Direta Definida",
                muscleGroup = "Braços",
                equipment = "Halteres / Barra W",
                animationType = CartoonAnimationType.BICEP_CURL.name,
                description = "Define os braços com proporção estética e força funcional para o dia a dia.",
                formTips = "Suba os pesos de forma fluida sem tirar os cotovelos da linha do tronco.",
                commonMistake = "Balançar as costas para levantar cargas acima do ideal.",
                defaultSets = 3,
                defaultReps = 12,
                currentWeightKg = 14f,
            )
        )
        val plankId = dao.insertExercise(
            ExerciseEntity(
                name = "Prancha Isométrica (Cintura)",
                muscleGroup = "Abdômen",
                equipment = "Peso Corporal",
                animationType = CartoonAnimationType.PLANK.name,
                description = "Ativa o transverso do abdômen, ajudando a estabilizar a postura e afinar a linha de cintura.",
                formTips = "Cotovelos sob os ombros, umbigo sugado para dentro, glúteos contraídos e respiração calma.",
                commonMistake = "Deixar a lombar cair ou levantar demais o quadril.",
                defaultSets = 3,
                defaultReps = 45,
                currentWeightKg = 0f,
            )
        )
        val pushUpId = dao.insertExercise(
            ExerciseEntity(
                name = "Flexão de Braço Feminina",
                muscleGroup = "Superiores",
                equipment = "Peso Corporal",
                animationType = CartoonAnimationType.PUSH_UP.name,
                description = "Fortalece peitoral, ombros, tríceps e abdômen simultaneamente.",
                formTips = "Mantenha o corpo alinhado, cotovelos a 45° do tronco e desça com controle.",
                commonMistake = "Deixar o quadril cair antes do peito.",
                defaultSets = 3,
                defaultReps = 12,
                currentWeightKg = 0f,
            )
        )

        // 2. Rotinas femininas completas
        val routineA = dao.insertRoutine(
            WorkoutRoutineEntity(
                name = "Treino A · Glúteos & Posteriores",
                focus = "Foco Bumbum Empinado & Posterior",
                dayOfWeek = "Segunda & Quinta",
                estimatedMinutes = 50,
                accentIndex = 0,
            )
        )
        dao.insertRoutineItem(RoutineItemEntity(routineId = routineA, exerciseId = hipThrustId, orderIndex = 0, targetSets = 4, targetReps = 12, targetWeightKg = 95f))
        dao.insertRoutineItem(RoutineItemEntity(routineId = routineA, exerciseId = squatId, orderIndex = 1, targetSets = 4, targetReps = 10, targetWeightKg = 65f))
        dao.insertRoutineItem(RoutineItemEntity(routineId = routineA, exerciseId = deadliftId, orderIndex = 2, targetSets = 4, targetReps = 10, targetWeightKg = 55f))
        dao.insertRoutineItem(RoutineItemEntity(routineId = routineA, exerciseId = gluteKickbackId, orderIndex = 3, targetSets = 4, targetReps = 15, targetWeightKg = 22.5f))

        val routineB = dao.insertRoutine(
            WorkoutRoutineEntity(
                name = "Treino B · Superiores Definidos",
                focus = "Postura, Costas, Ombros & Braços",
                dayOfWeek = "Terça & Sexta",
                estimatedMinutes = 45,
                accentIndex = 1,
            )
        )
        dao.insertRoutineItem(RoutineItemEntity(routineId = routineB, exerciseId = latPulldownId, orderIndex = 0, targetSets = 3, targetReps = 12, targetWeightKg = 37.5f))
        dao.insertRoutineItem(RoutineItemEntity(routineId = routineB, exerciseId = barbellRowId, orderIndex = 1, targetSets = 3, targetReps = 12, targetWeightKg = 32.5f))
        dao.insertRoutineItem(RoutineItemEntity(routineId = routineB, exerciseId = shoulderPressId, orderIndex = 2, targetSets = 3, targetReps = 12, targetWeightKg = 18f))
        dao.insertRoutineItem(RoutineItemEntity(routineId = routineB, exerciseId = lateralRaiseId, orderIndex = 3, targetSets = 3, targetReps = 15, targetWeightKg = 6f))
        dao.insertRoutineItem(RoutineItemEntity(routineId = routineB, exerciseId = tricepPushdownId, orderIndex = 4, targetSets = 3, targetReps = 15, targetWeightKg = 20f))

        val routineC = dao.insertRoutine(
            WorkoutRoutineEntity(
                name = "Treino C · Pernas Torneadas",
                focus = "Quadríceps, Coxas & Glúteos",
                dayOfWeek = "Quarta & Sábado",
                estimatedMinutes = 55,
                accentIndex = 2,
            )
        )
        dao.insertRoutineItem(RoutineItemEntity(routineId = routineC, exerciseId = squatId, orderIndex = 0, targetSets = 4, targetReps = 10, targetWeightKg = 65f))
        dao.insertRoutineItem(RoutineItemEntity(routineId = routineC, exerciseId = legPressId, orderIndex = 1, targetSets = 4, targetReps = 12, targetWeightKg = 130f))
        dao.insertRoutineItem(RoutineItemEntity(routineId = routineC, exerciseId = hipThrustId, orderIndex = 2, targetSets = 3, targetReps = 12, targetWeightKg = 95f))
        dao.insertRoutineItem(RoutineItemEntity(routineId = routineC, exerciseId = deadliftId, orderIndex = 3, targetSets = 3, targetReps = 12, targetWeightKg = 55f))

        val routineD = dao.insertRoutine(
            WorkoutRoutineEntity(
                name = "Treino D · Cintura & Core",
                focus = "Abdômen, Estabilidade & Tônus",
                dayOfWeek = "Domingo / Ativo",
                estimatedMinutes = 30,
                accentIndex = 0,
            )
        )
        dao.insertRoutineItem(RoutineItemEntity(routineId = routineD, exerciseId = plankId, orderIndex = 0, targetSets = 3, targetReps = 45, targetWeightKg = 0f))
        dao.insertRoutineItem(RoutineItemEntity(routineId = routineD, exerciseId = pushUpId, orderIndex = 1, targetSets = 3, targetReps = 12, targetWeightKg = 0f))
        dao.insertRoutineItem(RoutineItemEntity(routineId = routineD, exerciseId = bicepCurlId, orderIndex = 2, targetSets = 3, targetReps = 12, targetWeightKg = 14f))

        // 3. 6 semanas de histórico realista de progressão feminina
        val now = System.currentTimeMillis()
        val dayMs = 24L * 60L * 60L * 1000L
        val weekMs = 7L * dayMs

        data class WeekSeed(
            val weeksAgo: Int,
            val hipThrustKg: Float,
            val squatKg: Float,
            val stiffKg: Float,
            val kickbackKg: Float,
            val legPressKg: Float,
            val pulldownKg: Float,
        )

        val progression = listOf(
            WeekSeed(5, 65.0f, 45.0f, 40.0f, 15.0f, 95.0f, 27.5f),
            WeekSeed(4, 72.5f, 50.0f, 42.5f, 17.5f, 105.0f, 30.0f),
            WeekSeed(3, 80.0f, 55.0f, 47.5f, 17.5f, 112.5f, 32.5f),
            WeekSeed(2, 85.0f, 57.5f, 50.0f, 20.0f, 120.0f, 35.0f),
            WeekSeed(1, 90.0f, 62.5f, 52.5f, 20.0f, 125.0f, 35.0f),
            WeekSeed(0, 95.0f, 65.0f, 55.0f, 22.5f, 130.0f, 37.5f),
        )

        progression.forEach { w ->
            val tsA = now - w.weeksAgo * weekMs - 2 * dayMs
            val volA = (4 * 12 * w.hipThrustKg) + (4 * 10 * w.squatKg) + (4 * 10 * w.stiffKg) + (4 * 15 * w.kickbackKg)
            val logAId = dao.insertWorkoutLog(
                WorkoutLogEntity(
                    routineId = routineA,
                    routineName = "Treino A · Glúteos & Posteriores",
                    completedAtMillis = tsA,
                    durationSeconds = 2940,
                    totalVolumeKg = volA,
                    totalSetsCompleted = 16,
                    notes = "Ótima ativação de glúteos com Thais Fit!",
                )
            )
            val setsA = buildList {
                for (s in 1..4) add(SetLogEntity(workoutLogId = logAId, exerciseId = hipThrustId, exerciseName = "Elevação Pélvica com Barra", setNumber = s, weightKg = w.hipThrustKg, reps = 12, completedAtMillis = tsA))
                for (s in 1..4) add(SetLogEntity(workoutLogId = logAId, exerciseId = stiffId(deadliftId), exerciseName = "Stiff com Barra", setNumber = s, weightKg = w.stiffKg, reps = 10, completedAtMillis = tsA))
                for (s in 1..4) add(SetLogEntity(workoutLogId = logAId, exerciseId = gluteKickbackId, exerciseName = "Glúteo Coice na Polia", setNumber = s, weightKg = w.kickbackKg, reps = 15, completedAtMillis = tsA))
            }
            dao.insertSetLogs(setsA)

            val tsB = now - w.weeksAgo * weekMs - 1 * dayMs
            val volB = (3 * 12 * w.pulldownKg) + (3 * 12 * 30f) + (3 * 12 * 16f) + (3 * 15 * 20f)
            val logBId = dao.insertWorkoutLog(
                WorkoutLogEntity(
                    routineId = routineB,
                    routineName = "Treino B · Superiores Definidos",
                    completedAtMillis = tsB,
                    durationSeconds = 2580,
                    totalVolumeKg = volB,
                    totalSetsCompleted = 15,
                    notes = "Postura alinhada nas puxadas e ombros firmes.",
                )
            )
            val setsB = buildList {
                for (s in 1..3) add(SetLogEntity(workoutLogId = logBId, exerciseId = latPulldownId, exerciseName = "Puxada Frontal Aberta", setNumber = s, weightKg = w.pulldownKg, reps = 12, completedAtMillis = tsB))
            }
            dao.insertSetLogs(setsB)

            val tsC = now - w.weeksAgo * weekMs
            val volC = (4 * 10 * w.squatKg) + (4 * 12 * w.legPressKg) + (3 * 12 * w.hipThrustKg)
            val logCId = dao.insertWorkoutLog(
                WorkoutLogEntity(
                    routineId = routineC,
                    routineName = "Treino C · Pernas Torneadas",
                    completedAtMillis = tsC,
                    durationSeconds = 3180,
                    totalVolumeKg = volC,
                    totalSetsCompleted = 14,
                    notes = "Descida controlada e amplitude total.",
                )
            )
            val setsC = buildList {
                for (s in 1..4) add(SetLogEntity(workoutLogId = logCId, exerciseId = squatId, exerciseName = "Agachamento Livre / Sumô", setNumber = s, weightKg = w.squatKg, reps = 10, completedAtMillis = tsC))
                for (s in 1..4) add(SetLogEntity(workoutLogId = logCId, exerciseId = legPressId, exerciseName = "Leg Press 45° (Pés Altos)", setNumber = s, weightKg = w.legPressKg, reps = 12, completedAtMillis = tsC))
            }
            dao.insertSetLogs(setsC)
        }

        ensureAdvancedLowerBodyWorkouts(dao)
    }

    /**
     * Ensures advanced lower-body & glute exercises and routines (Treino E & Treino F)
     * exist even when the app upgrades an existing offline Room database.
     */
    suspend fun ensureAdvancedLowerBodyWorkouts(dao: WorkoutDao) {
        val existingExercises = dao.getAllExercisesOnce()
        val byAnimType = existingExercises.associateBy { it.animationType }.toMutableMap()

        suspend fun getOrInsertExercise(entity: ExerciseEntity): Long {
            val found = byAnimType[entity.animationType]
            if (found != null) return found.id
            val newId = dao.insertExercise(entity)
            byAnimType[entity.animationType] = entity.copy(id = newId)
            return newId
        }

        val bulgarianId = getOrInsertExercise(
            ExerciseEntity(
                name = "Agachamento Búlgaro com Halteres",
                muscleGroup = "Glúteos",
                equipment = "Halteres e Banco",
                animationType = CartoonAnimationType.BULGARIAN_SPLIT_SQUAT.name,
                description = "Exercício unilateral avançado de alta intensidade para hipertrofia máxima de glúteos e quadríceps.",
                formTips = "Apoie o peito do pé atrás no banco, incline levemente o tronco à frente e desça profundo empurrando pelo calcanhar da frente.",
                commonMistake = "Empurrar com a perna de trás ou deixar o joelho da frente cair para dentro.",
                defaultSets = 4,
                defaultReps = 10,
                currentWeightKg = 24f,
            )
        )
        val sumoId = getOrInsertExercise(
            ExerciseEntity(
                name = "Agachamento Sumô Profundo",
                muscleGroup = "Pernas",
                equipment = "Halter Pesado / Step",
                animationType = CartoonAnimationType.SUMO_SQUAT.name,
                description = "Variação avançada com base bem aberta para esculpir interno das coxas e glúteo máximo em amplitude máxima.",
                formTips = "Pés bem afastados a 40° para fora, empurre os joelhos para fora na descida e contraia o glúteo no topo.",
                commonMistake = "Fechar os joelhos durante a subida ou inclinar demais o tronco para frente.",
                defaultSets = 4,
                defaultReps = 12,
                currentWeightKg = 36f,
            )
        )
        val abductionId = getOrInsertExercise(
            ExerciseEntity(
                name = "Abdução de Quadril na Polia",
                muscleGroup = "Glúteos",
                equipment = "Polia Baixa e Tornozeleira",
                animationType = CartoonAnimationType.CABLE_HIP_ABDUCTION.name,
                description = "Modela o glúteo médio para preencher a lateral do quadril e criar contorno arredondado.",
                formTips = "Mantenha a cintura estável sem tombar para o lado, abra a perna na diagonal traseira segurando 1s no pico.",
                commonMistake = "Usar impulso do tronco para erguer mais carga do que o glúteo médio suporta.",
                defaultSets = 4,
                defaultReps = 15,
                currentWeightKg = 17.5f,
            )
        )
        val lungeId = getOrInsertExercise(
            ExerciseEntity(
                name = "Afundo / Passada Avançada",
                muscleGroup = "Pernas",
                equipment = "Halteres",
                animationType = CartoonAnimationType.LUNGE.name,
                description = "Trabalho intenso de quadríceps, posteriores e glúteos com foco em controle excêntrico e drop-set.",
                formTips = "Mantenha o tronco firme, forme 90° nos dois joelhos e suba com força pela perna da frente.",
                commonMistake = "Dar passos curtos demais jogando o joelho muito à frente da ponta do pé.",
                defaultSets = 4,
                defaultReps = 12,
                currentWeightKg = 22f,
            )
        )

        val hipThrustId = byAnimType[CartoonAnimationType.HIP_THRUST.name]?.id
        val squatId = byAnimType[CartoonAnimationType.SQUAT.name]?.id
        val stiffId = byAnimType[CartoonAnimationType.DEADLIFT.name]?.id
        val legPressId = byAnimType[CartoonAnimationType.LEG_PRESS.name]?.id
        val kickbackId = byAnimType[CartoonAnimationType.GLUTE_KICKBACK.name]?.id

        val existingRoutineNames = dao.getAllRoutinesOnce().map { it.name }.toSet()

        if ("Treino E · Glúteos Avançado" !in existingRoutineNames) {
            val routineE = dao.insertRoutine(
                WorkoutRoutineEntity(
                    name = "Treino E · Glúteos Avançado",
                    focus = "Hipertrofia Máxima & Contorno (Nível Avançado)",
                    dayOfWeek = "Segunda & Quinta · Avançado",
                    estimatedMinutes = 60,
                    accentIndex = 0,
                )
            )
            var order = 0
            if (hipThrustId != null) {
                dao.insertRoutineItem(RoutineItemEntity(routineId = routineE, exerciseId = hipThrustId, orderIndex = order++, targetSets = 5, targetReps = 10, targetWeightKg = 110f, restSeconds = 90))
            }
            dao.insertRoutineItem(RoutineItemEntity(routineId = routineE, exerciseId = bulgarianId, orderIndex = order++, targetSets = 4, targetReps = 10, targetWeightKg = 24f, restSeconds = 75))
            if (stiffId != null) {
                dao.insertRoutineItem(RoutineItemEntity(routineId = routineE, exerciseId = stiffId, orderIndex = order++, targetSets = 4, targetReps = 10, targetWeightKg = 62.5f, restSeconds = 75))
            }
            if (kickbackId != null) {
                dao.insertRoutineItem(RoutineItemEntity(routineId = routineE, exerciseId = kickbackId, orderIndex = order++, targetSets = 4, targetReps = 15, targetWeightKg = 25f, restSeconds = 60))
            }
            dao.insertRoutineItem(RoutineItemEntity(routineId = routineE, exerciseId = abductionId, orderIndex = order, targetSets = 4, targetReps = 15, targetWeightKg = 17.5f, restSeconds = 60))
        }

        if ("Treino F · Pernas Avançado" !in existingRoutineNames) {
            val routineF = dao.insertRoutine(
                WorkoutRoutineEntity(
                    name = "Treino F · Pernas Avançado",
                    focus = "Quadríceps, Adutores & Falha (Nível Avançado)",
                    dayOfWeek = "Quarta & Sábado · Avançado",
                    estimatedMinutes = 65,
                    accentIndex = 2,
                )
            )
            var order = 0
            if (squatId != null) {
                dao.insertRoutineItem(RoutineItemEntity(routineId = routineF, exerciseId = squatId, orderIndex = order++, targetSets = 5, targetReps = 8, targetWeightKg = 75f, restSeconds = 90))
            }
            if (legPressId != null) {
                dao.insertRoutineItem(RoutineItemEntity(routineId = routineF, exerciseId = legPressId, orderIndex = order++, targetSets = 4, targetReps = 12, targetWeightKg = 150f, restSeconds = 90))
            }
            dao.insertRoutineItem(RoutineItemEntity(routineId = routineF, exerciseId = sumoId, orderIndex = order++, targetSets = 4, targetReps = 12, targetWeightKg = 36f, restSeconds = 75))
            dao.insertRoutineItem(RoutineItemEntity(routineId = routineF, exerciseId = lungeId, orderIndex = order++, targetSets = 4, targetReps = 12, targetWeightKg = 22f, restSeconds = 75))
            if (stiffId != null) {
                dao.insertRoutineItem(RoutineItemEntity(routineId = routineF, exerciseId = stiffId, orderIndex = order, targetSets = 3, targetReps = 12, targetWeightKg = 60f, restSeconds = 75))
            }
        }
    }

    private fun stiffId(id: Long): Long = id
}
