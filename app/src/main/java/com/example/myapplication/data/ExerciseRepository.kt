package com.example.myapplication.data

import com.example.myapplication.model.AiTrainerParams
import com.example.myapplication.model.BodyPartCategory
import com.example.myapplication.model.CompletedWorkout
import com.example.myapplication.model.Exercise
import com.example.myapplication.model.FitnessLevel
import com.example.myapplication.model.LoggedSet
import com.example.myapplication.model.WorkoutExercise
import com.example.myapplication.model.WorkoutPlan
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import java.util.UUID

object ExerciseRepository {

    val bodyParts = listOf(
        BodyPartCategory("klatka", "Klatka", 6),
        BodyPartCategory("plecy", "Plecy", 6),
        BodyPartCategory("nogi", "Nogi", 7),
        BodyPartCategory("posladki", "Pośladki", 2),
        BodyPartCategory("barki", "Barki", 5),
        BodyPartCategory("ramiona", "Ramiona", 6),
        BodyPartCategory("brzuch", "Brzuch", 4)
    )

    val exercisesDatabase = listOf(
        // BRZUCH
        Exercise(
            id = "brzuch_1",
            name = "Deska",
            bodyPartId = "brzuch",
            defaultSets = 3,
            defaultReps = 1,
            description = "Klasyczne ćwiczenie izometryczne wzmacniające mięśnie głębokie tułowia (core).",
            instructions = listOf(
                "Oprzyj się na przedramionach i palcach stóp.",
                "Utrzymuj ciało w jednej linii prostej od głowy do pięt.",
                "Napnij brzuch i pośladki, nie opuszczaj bioder."
            ),
            targetMuscles = listOf("Mięsień poprzeczny brzucha", "Mięśnie proste brzucha", "Dolny odcinek pleców"),
            equipmentRequired = "Mata",
            imageResType = "plank"
        ),
        Exercise(
            id = "brzuch_2",
            name = "Spięcia brzucha",
            bodyPartId = "brzuch",
            defaultSets = 3,
            defaultReps = 20,
            description = "Podstawowe ćwiczenie izolowane na górną część mięśnia prostego brzucha.",
            instructions = listOf(
                "Leżąc na plecach, ugnij kolana i postaw stopy na podłodze.",
                "Dłonie umieść za głową lub na klatce piersiowej.",
                "Unoś łopatki od podłoża, mocno spinając brzuch przy wydechu."
            ),
            targetMuscles = listOf("Mięsień prosty brzucha"),
            equipmentRequired = "Brak / Mata",
            imageResType = "crunches"
        ),
        Exercise(
            id = "brzuch_3",
            name = "Unoszenie nóg w zwisie",
            bodyPartId = "brzuch",
            defaultSets = 3,
            defaultReps = 12,
            description = "Znakomite ćwiczenie angażujące dolną część mięśni brzucha oraz zginacze bioder.",
            instructions = listOf(
                "Zawiśnij na drążku prostymi ramionami.",
                "Unoś ugięte lub proste nogi do klatki piersiowej, kontrolując ruch.",
                "Powoli opuszczaj nogi bez kołysania ciałem."
            ),
            targetMuscles = listOf("Dolne partie mięśnia prostego brzucha", "Zginacze bioder"),
            equipmentRequired = "Drążek",
            imageResType = "leg_raises"
        ),
        Exercise(
            id = "brzuch_4",
            name = "Russian twist",
            bodyPartId = "brzuch",
            defaultSets = 3,
            defaultReps = 20,
            description = "Dynamiczne ćwiczenie ze skrętami tułowia budujące mięśnie skośne brzucha.",
            instructions = listOf(
                "Usiądź na podłodze, lekko odchyl tułów w tył i unieś stopy.",
                "Skręcaj tułów dynamicznie z boku na bok, dotykając dłońmi lub ciężarkiem podłogi."
            ),
            targetMuscles = listOf("Mięśnie skośne brzucha", "Mięsień prosty brzucha"),
            equipmentRequired = "Brak / Talerz / Hantel",
            imageResType = "russian_twist"
        ),

        // KLATKA
        Exercise(
            id = "klatka_1",
            name = "Wyciskanie sztangi na ławce płaskiej",
            bodyPartId = "klatka",
            defaultSets = 4,
            defaultReps = 8,
            defaultWeightKg = 60.0,
            description = "Kultowe ćwiczenie wielostawowe rozwijające siłę i masę klatki piersiowej.",
            instructions = listOf(
                "Połóż się na ławce, stopy mocno opierając na podłodze.",
                "Chwyć sztangę nieco szerzej niż szerokość barków.",
                "Opuszczaj sztangę do środka klatki, a następnie dynamicznie wyciskaj w górę."
            ),
            targetMuscles = listOf("Mięsień piersiowy większy", "Triceps", "Przedni akton barków"),
            equipmentRequired = "Sztanga + Ławka",
            imageResType = "bench_press"
        ),
        Exercise(
            id = "klatka_2",
            name = "Wyciskanie hantli na skosie",
            bodyPartId = "klatka",
            defaultSets = 3,
            defaultReps = 10,
            defaultWeightKg = 20.0,
            description = "Skupienie na górnej części mięśnia piersiowego większego.",
            instructions = listOf(
                "Ustaw ławkę pod kątem 30-45 stopni.",
                "Wyciskaj hantle w górę łącząc je lekko w fazie końcowej."
            ),
            targetMuscles = listOf("Górna część mięśnia piersiowego", "Przedni akton barków"),
            equipmentRequired = "Hantle + Ławka skośna",
            imageResType = "incline_press"
        ),
        Exercise(
            id = "klatka_3",
            name = "Rozpiętki z hantlami na ławce",
            bodyPartId = "klatka",
            defaultSets = 3,
            defaultReps = 12,
            defaultWeightKg = 12.0,
            description = "Ćwiczenie rozciągające mięśnie piersiowe pod obciążeniem.",
            instructions = listOf(
                "Opuszczaj hantle na boki lekko uginając łokcie.",
                "Wracaj do pozycji wyjściowej napinając klatkę."
            ),
            targetMuscles = listOf("Mięsień piersiowy większy"),
            equipmentRequired = "Hantle + Ławka",
            imageResType = "flyes"
        ),
        Exercise(
            id = "klatka_4",
            name = "Pompki klasyczne",
            bodyPartId = "klatka",
            defaultSets = 3,
            defaultReps = 15,
            description = "Podstawowe ćwiczenie z masą własnego ciała.",
            instructions = listOf("Trzymaj ciało proste, uginaj ramiona w łokciach pod kątem 45 stopni do tułowia."),
            targetMuscles = listOf("Klatka piersiowa", "Triceps", "Barki"),
            equipmentRequired = "Brak",
            imageResType = "pushups"
        ),
        Exercise(
            id = "klatka_5",
            name = "Pompki na poręczach (Dipy)",
            bodyPartId = "klatka",
            defaultSets = 3,
            defaultReps = 10,
            description = "Zaawansowane ćwiczenie na dolną część klatki oraz tricepsy.",
            instructions = listOf("Pochyl tułów do przodu i uginaj ramiona w łokciach."),
            targetMuscles = listOf("Dolna część klatki", "Triceps"),
            equipmentRequired = "Poręcze",
            imageResType = "dips"
        ),

        // PLECY
        Exercise(
            id = "plecy_1",
            name = "Podciąganie na drążku nachwytem",
            bodyPartId = "plecy",
            defaultSets = 4,
            defaultReps = 8,
            description = "Fundamentalne ćwiczenie budujące szerokość pleców (najszerszy grzbietu).",
            instructions = listOf("Chwyć drążek nachwytem i podciągaj się klatką piersiową w stronę drążka."),
            targetMuscles = listOf("Najszerszy grzbietu", "Biceps", "Czworoboczny"),
            equipmentRequired = "Drążek",
            imageResType = "pullups"
        ),
        Exercise(
            id = "plecy_2",
            name = "Wiosłowanie sztangą w opadzie",
            bodyPartId = "plecy",
            defaultSets = 4,
            defaultReps = 10,
            defaultWeightKg = 50.0,
            description = "Ćwiczenie budujące grubość i gęstość mięśni grzbietu.",
            instructions = listOf("Pochyl tułów pod kątem 45 stopni, przyciągaj sztangę do podbrzusza."),
            targetMuscles = listOf("Najszerszy grzbietu", "Równoległoboczny", "Prostownik grzbietu"),
            equipmentRequired = "Sztanga",
            imageResType = "rows"
        ),
        Exercise(
            id = "plecy_4",
            name = "Ściąganie drążka wyciągu górnego",
            bodyPartId = "plecy",
            defaultSets = 3,
            defaultReps = 12,
            description = "Świetna alternatywa dla podciągania pozwalająca na precyzyjne operowanie ciężarem.",
            instructions = listOf("Ściągaj drążek w stronę górnej części klatki piersiowej."),
            targetMuscles = listOf("Najszerszy grzbietu"),
            equipmentRequired = "Wyciąg górny",
            imageResType = "lat_pulldown"
        ),
        Exercise(
            id = "plecy_5",
            name = "Wiosłowanie jednorącz hantlem",
            bodyPartId = "plecy",
            defaultSets = 3,
            defaultReps = 12,
            defaultWeightKg = 22.0,
            description = "Izolacyjna praca nad każdą stroną pleców osobno.",
            instructions = listOf("Oprzyj jedno kolano na ławce, dociągaj hantel do biodra."),
            targetMuscles = listOf("Najszerszy grzbietu", "Równoległoboczny"),
            equipmentRequired = "Hantel + Ławka",
            imageResType = "dumbbell_row"
        ),

        // NOGI
        Exercise(
            id = "nogi_1",
            name = "Przysiady ze sztangą na plecach",
            bodyPartId = "nogi",
            defaultSets = 4,
            defaultReps = 10,
            defaultWeightKg = 70.0,
            description = "Główne ćwiczenie budujące siłę i masę mięśni nóg.",
            instructions = listOf("Schodź w dół utrzymując plecy proste, kolana skierowane na zewnątrz."),
            targetMuscles = listOf("Czworogłowy uda", "Pośladki", "Dwugłowy uda"),
            equipmentRequired = "Sztanga + Stojak",
            imageResType = "squat"
        ),
        Exercise(
            id = "nogi_2",
            name = "Wyciskanie na suwnicy leg press",
            bodyPartId = "nogi",
            defaultSets = 3,
            defaultReps = 12,
            description = "Bezpieczne wyciskanie dużych ciężarów bez obciążania kręgosłupa.",
            instructions = listOf("Wypychaj platformę nogami nie blokując kolan w stawie."),
            targetMuscles = listOf("Czworogłowy uda", "Pośladki"),
            equipmentRequired = "Suwnica",
            imageResType = "leg_press"
        ),
        Exercise(
            id = "nogi_3",
            name = "Wykroki z hantlami",
            bodyPartId = "nogi",
            defaultSets = 3,
            defaultReps = 12,
            defaultWeightKg = 12.0,
            description = "Ćwiczenie unilateralne poprawiające równowagę i siłę nóg.",
            instructions = listOf("Rób krok w przód opuszczając tylne kolano tuż nad podłogę."),
            targetMuscles = listOf("Czworogłowy uda", "Pośladki"),
            equipmentRequired = "Hantle",
            imageResType = "lunges"
        ),
        Exercise(
            id = "nogi_4",
            name = "Uginanie nóg na maszynie leżąc",
            bodyPartId = "nogi",
            defaultSets = 3,
            defaultReps = 15,
            description = "Izolowane ćwiczenie na tylną część ud.",
            instructions = listOf("Uginaj nogi w kolanach przyciągając wałek do pośladków."),
            targetMuscles = listOf("Dwugłowy uda"),
            equipmentRequired = "Maszyna",
            imageResType = "leg_curl"
        ),

        // POŚLADKI
        Exercise(
            id = "posladki_1",
            name = "Hip Thrust ze sztangą",
            bodyPartId = "posladki",
            defaultSets = 4,
            defaultReps = 12,
            defaultWeightKg = 50.0,
            description = "Najlepsze ćwiczenie dedykowane rozbudowie mięśni pośladkowych.",
            instructions = listOf("Oprzyj łopatki na ławce, sztangę umieść na biodrach i wypychaj biodra w górę."),
            targetMuscles = listOf("Mięsień pośladkowy wielki"),
            equipmentRequired = "Sztanga + Ławka",
            imageResType = "hip_thrust"
        ),

        // BARKI
        Exercise(
            id = "barki_4",
            name = "Wyciskanie hantli siedząc",
            bodyPartId = "barki",
            defaultSets = 3,
            defaultReps = 10,
            defaultWeightKg = 16.0,
            description = "Wariant wyciskania rozwijający barki.",
            instructions = listOf("Unoś hantle nad głowę w pozycji siedzącej."),
            targetMuscles = listOf("Przedni i boczny akton naramiennego"),
            equipmentRequired = "Hantle + Ławka",
            imageResType = "arnold_press"
        ),
        Exercise(
            id = "barki_2",
            name = "Unoszenie hantli bokiem",
            bodyPartId = "barki",
            defaultSets = 4,
            defaultReps = 12,
            defaultWeightKg = 8.0,
            description = "Podstawowe ćwiczenie nadające barkom szeroki, kulisty kształt.",
            instructions = listOf("Unoś hantle na boki lekko uginając łokcie do wysokości barków."),
            targetMuscles = listOf("Boczny akton mięśnia naramiennego"),
            equipmentRequired = "Hantle",
            imageResType = "lateral_raises"
        ),

        // RAMIONA
        Exercise(
            id = "ramiona_1",
            name = "Uginanie przedramion ze sztangą",
            bodyPartId = "ramiona",
            defaultSets = 3,
            defaultReps = 10,
            defaultWeightKg = 25.0,
            description = "Podstawowe ćwiczenie na biceps.",
            instructions = listOf("Uginaj ramiona w łokciach."),
            targetMuscles = listOf("Biceps"),
            equipmentRequired = "Sztanga",
            imageResType = "biceps_curl"
        ),
        Exercise(
            id = "ramiona_5",
            name = "Francuskie wyciskanie leżąc",
            bodyPartId = "ramiona",
            defaultSets = 3,
            defaultReps = 10,
            defaultWeightKg = 25.0,
            description = "Rozbudowa głowy długiej tricepsa.",
            instructions = listOf("Opuszczaj sztangę za głowę utrzymując łokcie skierowane w górę."),
            targetMuscles = listOf("Triceps"),
            equipmentRequired = "Sztanga EZ + Ławka",
            imageResType = "skullcrushers"
        )
    )

    private val _plansState = MutableStateFlow<List<WorkoutPlan>>(emptyList())
    val plansState: StateFlow<List<WorkoutPlan>> = _plansState.asStateFlow()

    private val _historyState = MutableStateFlow<List<CompletedWorkout>>(emptyList())
    val historyState: StateFlow<List<CompletedWorkout>> = _historyState.asStateFlow()

    fun getExercisesForBodyPart(bodyPartId: String): List<Exercise> {
        return exercisesDatabase.filter { it.bodyPartId.equals(bodyPartId, ignoreCase = true) }
    }

    fun savePlan(plan: WorkoutPlan) {
        _plansState.update { current ->
            val index = current.indexOfFirst { it.id == plan.id }
            if (index >= 0) {
                current.toMutableList().apply { set(index, plan) }
            } else {
                listOf(plan) + current
            }
        }
    }

    fun deletePlan(planId: String) {
        _plansState.update { current -> current.filterNot { it.id == planId } }
    }

    fun addCompletedWorkout(workout: CompletedWorkout) {
        _historyState.update { listOf(workout) + it }
    }

    fun deleteHistoryItem(historyId: String) {
        _historyState.update { current -> current.filterNot { it.id == historyId } }
    }

    fun clearHistory() {
        _historyState.value = emptyList()
    }

    // Comprehensive AI Trainer Plan Generator
    fun generateAiPlan(params: AiTrainerParams): List<WorkoutPlan> {
        val levelText = params.level.label.replaceFirstChar { it.uppercase() }
        val goal = params.goal
        val days = params.daysPerWeek.coerceIn(1, 7)
        val equipment = params.equipment

        val generatedPlans = mutableListOf<WorkoutPlan>()

        val daysOfWeekList = listOf("Poniedziałek", "Środa", "Piątek", "Wtorek", "Czwartek", "Sobota", "Niedziela")

        for (i in 0 until days) {
            val dayName = daysOfWeekList.getOrElse(i) { "Dzień ${i + 1}" }
            val planTitle = when (i % 3) {
                0 -> "AI Trening A: Siła & Bazowe (FBW)"
                1 -> "AI Trening B: Hypertrofia & Core"
                else -> "AI Trening C: Wytrzymałość & Całe Ciało"
            }

            // Select 5-6 diverse exercises covering different muscle groups per workout
            val exercisesForDay = when (i % 3) {
                0 -> listOf(
                    WorkoutExercise(exercise = exercisesDatabase.first { it.id == "nogi_1" }, sets = 4, reps = 8, weightKg = 60.0),
                    WorkoutExercise(exercise = exercisesDatabase.first { it.id == "klatka_1" }, sets = 4, reps = 8, weightKg = 60.0),
                    WorkoutExercise(exercise = exercisesDatabase.first { it.id == "plecy_1" }, sets = 3, reps = 8),
                    WorkoutExercise(exercise = exercisesDatabase.first { it.id == "barki_4" }, sets = 3, reps = 10, weightKg = 16.0),
                    WorkoutExercise(exercise = exercisesDatabase.first { it.id == "brzuch_1" }, sets = 3, reps = 1)
                )
                1 -> listOf(
                    WorkoutExercise(exercise = exercisesDatabase.first { it.id == "nogi_2" }, sets = 3, reps = 12),
                    WorkoutExercise(exercise = exercisesDatabase.first { it.id == "klatka_2" }, sets = 3, reps = 10, weightKg = 22.0),
                    WorkoutExercise(exercise = exercisesDatabase.first { it.id == "plecy_2" }, sets = 4, reps = 10, weightKg = 50.0),
                    WorkoutExercise(exercise = exercisesDatabase.first { it.id == "barki_2" }, sets = 4, reps = 12, weightKg = 8.0),
                    WorkoutExercise(exercise = exercisesDatabase.first { it.id == "ramiona_1" }, sets = 3, reps = 10, weightKg = 25.0),
                    WorkoutExercise(exercise = exercisesDatabase.first { it.id == "brzuch_2" }, sets = 3, reps = 20)
                )
                else -> listOf(
                    WorkoutExercise(exercise = exercisesDatabase.first { it.id == "nogi_3" }, sets = 3, reps = 12, weightKg = 14.0),
                    WorkoutExercise(exercise = exercisesDatabase.first { it.id == "posladki_1" }, sets = 4, reps = 12, weightKg = 50.0),
                    WorkoutExercise(exercise = exercisesDatabase.first { it.id == "plecy_4" }, sets = 3, reps = 12),
                    WorkoutExercise(exercise = exercisesDatabase.first { it.id == "klatka_4" }, sets = 3, reps = 15),
                    WorkoutExercise(exercise = exercisesDatabase.first { it.id == "ramiona_5" }, sets = 3, reps = 10, weightKg = 25.0),
                    WorkoutExercise(exercise = exercisesDatabase.first { it.id == "brzuch_3" }, sets = 3, reps = 12)
                )
            }

            val aiPlan = WorkoutPlan(
                id = UUID.randomUUID().toString(),
                title = planTitle,
                dayOfWeek = dayName,
                time = "18:00",
                estimatedTimeMinutes = 70,
                isAiGenerated = true,
                aiDescription = "Dzień ${i + 1}/$days • Poziom: $levelText • Cel: $goal • Sprzęt: $equipment",
                exercises = exercisesForDay
            )
            generatedPlans.add(aiPlan)
        }

        generatedPlans.forEach { savePlan(it) }
        return generatedPlans
    }

    fun getInitialPlans(): List<WorkoutPlan> = _plansState.value
}
