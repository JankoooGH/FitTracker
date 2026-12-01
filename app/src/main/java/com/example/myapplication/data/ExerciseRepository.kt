package com.example.myapplication.data

import com.example.myapplication.model.AiTrainerParams
import com.example.myapplication.model.BodyPartCategory
import com.example.myapplication.model.CompletedWorkout
import com.example.myapplication.model.Exercise
import com.example.myapplication.model.FitnessLevel
import com.example.myapplication.model.WorkoutExercise
import com.example.myapplication.model.WorkoutPlan
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import java.util.UUID

object ExerciseRepository {

    val bodyParts = listOf(
        BodyPartCategory("klatka", "Klatka", 8),
        BodyPartCategory("plecy", "Plecy", 8),
        BodyPartCategory("nogi", "Nogi", 8),
        BodyPartCategory("posladki", "Pośladki", 6),
        BodyPartCategory("barki", "Barki", 7),
        BodyPartCategory("ramiona", "Ramiona", 8),
        BodyPartCategory("brzuch", "Brzuch", 6)
    )

    val exercisesDatabase = listOf(
        // ==================== BRZUCH (6) ====================
        Exercise(
            id = "brzuch_1",
            name = "Deska (Plank)",
            bodyPartId = "brzuch",
            defaultSets = 3,
            defaultReps = 1,
            description = "Klasyczne ćwiczenie izometryczne wzmacniające mięśnie głębokie tułowia (core) oraz stabilizację.",
            instructions = listOf(
                "Oprzyj się na przedramionach i palcach stóp.",
                "Utrzymuj ciało w jednej linii prostej od głowy do pięt.",
                "Napnij brzuch i pośladki, nie opuszczaj bioder w dół."
            ),
            targetMuscles = listOf("Mięsień poprzeczny brzucha", "Mięśnie proste brzucha", "Dolny odcinek pleców"),
            equipmentRequired = "Mata",
            imageResType = "plank",
            gifUrl = "https://raw.githubusercontent.com/yuhonas/free-exercise-db/main/exercises/Plank/images/0.jpg"
        ),
        Exercise(
            id = "brzuch_2",
            name = "Spięcia brzucha (Crunches)",
            bodyPartId = "brzuch",
            defaultSets = 3,
            defaultReps = 20,
            description = "Podstawowe ćwiczenie izolowane na górną część mięśnia prostego brzucha.",
            instructions = listOf(
                "Leżąc na plecach, ugnij kolana i postaw stopy na podłodze.",
                "Dłonie umieść lekko przy uszach lub na klatce piersiowej.",
                "Unoś łopatki od podłoża, mocno spinając brzuch przy wydechu."
            ),
            targetMuscles = listOf("Mięsień prosty brzucha"),
            equipmentRequired = "Brak / Mata",
            imageResType = "crunches",
            gifUrl = "https://raw.githubusercontent.com/yuhonas/free-exercise-db/main/exercises/Crunches/images/0.jpg"
        ),
        Exercise(
            id = "brzuch_3",
            name = "Unoszenie nóg w zwisie",
            bodyPartId = "brzuch",
            defaultSets = 3,
            defaultReps = 12,
            description = "Znakomite ćwiczenie angażujące dolną część mięśni brzucha oraz zginacze bioder.",
            instructions = listOf(
                "Zawiśnij na drążku prostymi ramionami nachwytem.",
                "Unoś ugięte lub proste nogi do klatki piersiowej, kontrolując ruch.",
                "Powoli opuszczaj nogi bez kołysania tułowiem."
            ),
            targetMuscles = listOf("Dolne partie mięśnia prostego brzucha", "Zginacze bioder"),
            equipmentRequired = "Drążek",
            imageResType = "leg_raises",
            gifUrl = "https://raw.githubusercontent.com/yuhonas/free-exercise-db/main/exercises/Hanging_leg_raise/images/0.jpg"
        ),
        Exercise(
            id = "brzuch_4",
            name = "Russian twist",
            bodyPartId = "brzuch",
            defaultSets = 3,
            defaultReps = 20,
            description = "Dynamiczne ćwiczenie ze skrętami tułowia budujące mięśnie skośne brzucha.",
            instructions = listOf(
                "Usiądź na podłodze, lekko odchyl tułów w tył i unieś stopy nad ziemię.",
                "Skręcaj tułów dynamicznie z boku na bok, dotykając dłońmi lub obciążeniem podłogi."
            ),
            targetMuscles = listOf("Mięśnie skośne brzucha", "Mięsień prosty brzucha"),
            equipmentRequired = "Brak / Talerz / Hantel",
            imageResType = "russian_twist",
            gifUrl = "https://raw.githubusercontent.com/yuhonas/free-exercise-db/main/exercises/Russian_twist/images/0.jpg"
        ),
        Exercise(
            id = "brzuch_5",
            name = "Wznosy tułowia na rzymskiej ławce",
            bodyPartId = "brzuch",
            defaultSets = 3,
            defaultReps = 15,
            description = "Skuteczne ćwiczenie z zakresem ruchu na brzuch na ławce skośnej.",
            instructions = listOf("Zablokuj stopy na ławce skośnej, opuszczaj tułów i unoś z rotacją."),
            targetMuscles = listOf("Mięsień prosty brzucha", "Mięśnie skośne"),
            equipmentRequired = "Ławka rzymska",
            imageResType = "abs",
            gifUrl = "https://raw.githubusercontent.com/yuhonas/free-exercise-db/main/exercises/Sit-up/images/0.jpg"
        ),
        Exercise(
            id = "brzuch_6",
            name = "Allahy na wyciągu klęcząc",
            bodyPartId = "brzuch",
            defaultSets = 3,
            defaultReps = 15,
            description = "Ćwiczenie angażujące cały brzuch przy użyciu wyciągu.",
            instructions = listOf("Klęknij przed wyciągiem, przyciągaj linkę do kolan zginając kręgosłup."),
            targetMuscles = listOf("Mięsień prosty brzucha"),
            equipmentRequired = "Wyciąg bramowy",
            imageResType = "abs",
            gifUrl = "https://raw.githubusercontent.com/yuhonas/free-exercise-db/main/exercises/Cable_kneeling_crunch/images/0.jpg"
        ),

        // ==================== KLATKA (8) ====================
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
                "Opuszczaj sztangę do środka klatki, a następnie wyciskaj dynamicznie w górę."
            ),
            targetMuscles = listOf("Mięsień piersiowy większy", "Triceps", "Przedni akton barków"),
            equipmentRequired = "Sztanga + Ławka",
            imageResType = "bench_press",
            gifUrl = "https://raw.githubusercontent.com/yuhonas/free-exercise-db/main/exercises/Barbell_bench_press/images/0.jpg"
        ),
        Exercise(
            id = "klatka_2",
            name = "Wyciskanie hantli na skosie dodatnim",
            bodyPartId = "klatka",
            defaultSets = 3,
            defaultReps = 10,
            defaultWeightKg = 22.0,
            description = "Skupienie na górnej części mięśnia piersiowego większego.",
            instructions = listOf(
                "Ustaw ławkę pod kątem 30-45 stopni.",
                "Wyciskaj hantle w górę łącząc je lekko w fazie końcowej."
            ),
            targetMuscles = listOf("Górna część mięśnia piersiowego", "Przedni akton barków"),
            equipmentRequired = "Hantle + Ławka skośna",
            imageResType = "incline_press",
            gifUrl = "https://raw.githubusercontent.com/yuhonas/free-exercise-db/main/exercises/Dumbbell_incline_bench_press/images/0.jpg"
        ),
        Exercise(
            id = "klatka_3",
            name = "Rozpiętki z hantlami na ławce",
            bodyPartId = "klatka",
            defaultSets = 3,
            defaultReps = 12,
            defaultWeightKg = 12.0,
            description = "Ćwiczenie izolowane rozciągające mięśnie piersiowe pod obciążeniem.",
            instructions = listOf(
                "Opuszczaj hantle na boki lekko uginając łokcie.",
                "Wracaj do pozycji wyjściowej napinając klatkę."
            ),
            targetMuscles = listOf("Mięsień piersiowy większy"),
            equipmentRequired = "Hantle + Ławka",
            imageResType = "flyes",
            gifUrl = "https://raw.githubusercontent.com/yuhonas/free-exercise-db/main/exercises/Dumbbell_fly/images/0.jpg"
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
            imageResType = "pushups",
            gifUrl = "https://raw.githubusercontent.com/yuhonas/free-exercise-db/main/exercises/Pushup/images/0.jpg"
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
            imageResType = "dips",
            gifUrl = "https://raw.githubusercontent.com/yuhonas/free-exercise-db/main/exercises/Dips/images/0.jpg"
        ),
        Exercise(
            id = "klatka_6",
            name = "Wyciskanie na maszynie siedząc",
            bodyPartId = "klatka",
            defaultSets = 3,
            defaultReps = 10,
            defaultWeightKg = 50.0,
            description = "Bezpieczne wyciskanie na maszynie ze stałym torem ruchu.",
            instructions = listOf("Wypychaj uchwyty przed siebie napinając klatkę piersiową."),
            targetMuscles = listOf("Klatka piersiowa", "Triceps"),
            equipmentRequired = "Maszyna",
            imageResType = "bench_press",
            gifUrl = "https://raw.githubusercontent.com/yuhonas/free-exercise-db/main/exercises/Lever_chest_press/images/0.jpg"
        ),
        Exercise(
            id = "klatka_7",
            name = "Bramka wyciągów (Crossover)",
            bodyPartId = "klatka",
            defaultSets = 3,
            defaultReps = 15,
            description = "Ściąganie linek wyciągu przed klatkę ze stałym napięciem.",
            instructions = listOf("Ściągaj linki po łuku przed siebie, krzyżując lekko dłonie w końcowej fazie."),
            targetMuscles = listOf("Mięsień piersiowy większy (środek)"),
            equipmentRequired = "Wyciąg bramowy",
            imageResType = "crossover",
            gifUrl = "https://raw.githubusercontent.com/yuhonas/free-exercise-db/main/exercises/Cable_crossover/images/0.jpg"
        ),
        Exercise(
            id = "klatka_8",
            name = "Wyciskanie sztangi na ławce ujemnej",
            bodyPartId = "klatka",
            defaultSets = 3,
            defaultReps = 8,
            defaultWeightKg = 65.0,
            description = "Skupienie na dolnym aktonie mięśnia piersiowego.",
            instructions = listOf("Połóż się na ławce ujemnej i wyciskaj sztangę w górę."),
            targetMuscles = listOf("Dolna część klatki piersiowej"),
            equipmentRequired = "Ławka ujemna + Sztanga",
            imageResType = "bench_press",
            gifUrl = "https://raw.githubusercontent.com/yuhonas/free-exercise-db/main/exercises/Barbell_decline_bench_press/images/0.jpg"
        ),

        // ==================== PLECY (8) ====================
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
            imageResType = "pullups",
            gifUrl = "https://raw.githubusercontent.com/yuhonas/free-exercise-db/main/exercises/Pullup/images/0.jpg"
        ),
        Exercise(
            id = "plecy_2",
            name = "Wiosłowanie sztangą w opadzie",
            bodyPartId = "plecy",
            defaultSets = 4,
            defaultReps = 10,
            defaultWeightKg = 55.0,
            description = "Ćwiczenie budujące grubość i gęstość mięśni grzbietu.",
            instructions = listOf("Pochyl tułów pod kątem 45 stopni, przyciągaj sztangę do podbrzusza."),
            targetMuscles = listOf("Najszerszy grzbietu", "Równoległoboczny", "Prostownik grzbietu"),
            equipmentRequired = "Sztanga",
            imageResType = "rows",
            gifUrl = "https://raw.githubusercontent.com/yuhonas/free-exercise-db/main/exercises/Barbell_bent_over_row/images/0.jpg"
        ),
        Exercise(
            id = "plecy_3",
            name = "Martwy ciąg klasyczny",
            bodyPartId = "plecy",
            defaultSets = 4,
            defaultReps = 6,
            defaultWeightKg = 90.0,
            description = "Król ćwiczeń wielostawowych rozwijający całą taśmę tylną ciała.",
            instructions = listOf("Trzymaj plecy proste, unosząc sztangę blisko nóg z użyciem pośladków i bioder."),
            targetMuscles = listOf("Prostownik grzbietu", "Pośladki", "Dwugłowy uda"),
            equipmentRequired = "Sztanga",
            imageResType = "deadlift",
            gifUrl = "https://raw.githubusercontent.com/yuhonas/free-exercise-db/main/exercises/Barbell_deadlift/images/0.jpg"
        ),
        Exercise(
            id = "plecy_4",
            name = "Ściąganie drążka wyciągu górnego",
            bodyPartId = "plecy",
            defaultSets = 3,
            defaultReps = 12,
            defaultWeightKg = 45.0,
            description = "Alternatywa dla podciągania na drążku z możliwością regulacji ciężaru.",
            instructions = listOf("Ściągaj drążek w stronę górnej części klatki piersiowej."),
            targetMuscles = listOf("Najszerszy grzbietu"),
            equipmentRequired = "Wyciąg górny",
            imageResType = "lat_pulldown",
            gifUrl = "https://raw.githubusercontent.com/yuhonas/free-exercise-db/main/exercises/Cable_lat_pulldown/images/0.jpg"
        ),
        Exercise(
            id = "plecy_5",
            name = "Wiosłowanie jednorącz hantlem",
            bodyPartId = "plecy",
            defaultSets = 3,
            defaultReps = 12,
            defaultWeightKg = 24.0,
            description = "Izolowana praca nad każdą stroną pleców z dużym zakresem ruchu.",
            instructions = listOf("Oprzyj kolano na ławce, przyciągaj hantel do biodra."),
            targetMuscles = listOf("Najszerszy grzbietu", "Równoległoboczny"),
            equipmentRequired = "Hantel + Ławka",
            imageResType = "dumbbell_row",
            gifUrl = "https://raw.githubusercontent.com/yuhonas/free-exercise-db/main/exercises/Dumbbell_row/images/0.jpg"
        ),
        Exercise(
            id = "plecy_6",
            name = "Face pull na wyciągu",
            bodyPartId = "plecy",
            defaultSets = 3,
            defaultReps = 15,
            defaultWeightKg = 25.0,
            description = "Zdrowotne ćwiczenie na rotator i tylny akton barku oraz górę pleców.",
            instructions = listOf("Przyciągaj linkę wyciągu na wysokość oczu rotując ramiona z tyłu."),
            targetMuscles = listOf("Tylny akton barku", "Czworoboczny", "Stożek rotatorów"),
            equipmentRequired = "Wyciąg bramowy",
            imageResType = "facepull",
            gifUrl = "https://raw.githubusercontent.com/yuhonas/free-exercise-db/main/exercises/Cable_face_pull/images/0.jpg"
        ),
        Exercise(
            id = "plecy_7",
            name = "Wiosłowanie na maszynie siedząc",
            bodyPartId = "plecy",
            defaultSets = 3,
            defaultReps = 10,
            defaultWeightKg = 55.0,
            description = "Wiosłowanie na maszynie z oparciem na klatkę.",
            instructions = listOf("Przyciągaj uchwyty maszynowe w stronę brzucha."),
            targetMuscles = listOf("Najszerszy grzbietu", "Mięśnie obłe"),
            equipmentRequired = "Maszyna",
            imageResType = "rows",
            gifUrl = "https://raw.githubusercontent.com/yuhonas/free-exercise-db/main/exercises/Lever_seated_row/images/0.jpg"
        ),
        Exercise(
            id = "plecy_8",
            name = "Szrugsy z hantlami (Kaptury)",
            bodyPartId = "plecy",
            defaultSets = 3,
            defaultReps = 15,
            defaultWeightKg = 30.0,
            description = "Izolacja mięśni czworobocznych.",
            instructions = listOf("Trzymając hantle w dłoniach, unosimy barki pionowo w górę do uszu."),
            targetMuscles = listOf("Mięsień czworoboczny (kaptury)"),
            equipmentRequired = "Hantle",
            imageResType = "rows",
            gifUrl = "https://raw.githubusercontent.com/yuhonas/free-exercise-db/main/exercises/Dumbbell_shrug/images/0.jpg"
        ),

        // ==================== NOGI (8) ====================
        Exercise(
            id = "nogi_1",
            name = "Przysiady ze sztangą na plecach",
            bodyPartId = "nogi",
            defaultSets = 4,
            defaultReps = 10,
            defaultWeightKg = 75.0,
            description = "Główne ćwiczenie budujące siłę i masę mięśni nóg.",
            instructions = listOf("Schodź w dół z prostymi plecami, kolana kierując na zewnątrz."),
            targetMuscles = listOf("Czworogłowy uda", "Pośladki", "Dwugłowy uda"),
            equipmentRequired = "Sztanga + Stojak",
            imageResType = "squat",
            gifUrl = "https://raw.githubusercontent.com/yuhonas/free-exercise-db/main/exercises/Barbell_squat/images/0.jpg"
        ),
        Exercise(
            id = "nogi_2",
            name = "Wyciskanie na suwnicy (Leg Press)",
            bodyPartId = "nogi",
            defaultSets = 3,
            defaultReps = 12,
            defaultWeightKg = 120.0,
            description = "Bezpieczne wyciskanie dużych ciężarów bez obciążania kręgosłupa.",
            instructions = listOf("Wypychaj platformę nogami, nie blokując całkowicie kolan w stawach."),
            targetMuscles = listOf("Czworogłowy uda", "Pośladki"),
            equipmentRequired = "Suwnica",
            imageResType = "leg_press",
            gifUrl = "https://raw.githubusercontent.com/yuhonas/free-exercise-db/main/exercises/Sled_leg_press/images/0.jpg"
        ),
        Exercise(
            id = "nogi_3",
            name = "Wykroki z hantlami",
            bodyPartId = "nogi",
            defaultSets = 3,
            defaultReps = 12,
            defaultWeightKg = 14.0,
            description = "Ćwiczenie unilateralne poprawiające równowagę, koordynację i siłę nóg.",
            instructions = listOf("Rób krok w przód, opuszczając biodra tak, aby tylne kolano prawie dotknęło ziemi."),
            targetMuscles = listOf("Czworogłowy uda", "Pośladki"),
            equipmentRequired = "Hantle",
            imageResType = "lunges",
            gifUrl = "https://raw.githubusercontent.com/yuhonas/free-exercise-db/main/exercises/Dumbbell_lunge/images/0.jpg"
        ),
        Exercise(
            id = "nogi_4",
            name = "Uginanie nóg na maszynie leżąc",
            bodyPartId = "nogi",
            defaultSets = 3,
            defaultReps = 15,
            defaultWeightKg = 35.0,
            description = "Izolowane ćwiczenie na mięśnie dwugłowe ud (tył uda).",
            instructions = listOf("Uginaj nogi w kolanach, przyciągając wałek maszynowy do pośladków."),
            targetMuscles = listOf("Dwugłowy uda"),
            equipmentRequired = "Maszyna",
            imageResType = "leg_curl",
            gifUrl = "https://raw.githubusercontent.com/yuhonas/free-exercise-db/main/exercises/Lever_lying_leg_curl/images/0.jpg"
        ),
        Exercise(
            id = "nogi_5",
            name = "Prostowanie nóg na maszynie siedząc",
            bodyPartId = "nogi",
            defaultSets = 3,
            defaultReps = 15,
            defaultWeightKg = 40.0,
            description = "Izolacja mięśni czworogłowych ud.",
            instructions = listOf("Prostuj nogi w kolanach, przytrzymując ciężar w górnym położeniu."),
            targetMuscles = listOf("Czworogłowy uda"),
            equipmentRequired = "Maszyna",
            imageResType = "leg_ext",
            gifUrl = "https://raw.githubusercontent.com/yuhonas/free-exercise-db/main/exercises/Lever_leg_extension/images/0.jpg"
        ),
        Exercise(
            id = "nogi_6",
            name = "Wspięcia na palce stojąc",
            bodyPartId = "nogi",
            defaultSets = 4,
            defaultReps = 20,
            defaultWeightKg = 50.0,
            description = "Rozwój mięśni brzuchatych łydek.",
            instructions = listOf("Unoś się maksymalnie na palcach stóp i powoli opuszczaj pięty poniżej poziomu podestu."),
            targetMuscles = listOf("Mięśnie brzuchate łydek"),
            equipmentRequired = "Maszyna / Podest",
            imageResType = "calf_raises",
            gifUrl = "https://raw.githubusercontent.com/yuhonas/free-exercise-db/main/exercises/Standing_calf_raise/images/0.jpg"
        ),
        Exercise(
            id = "nogi_7",
            name = "Przysiad bułgarski",
            bodyPartId = "nogi",
            defaultSets = 3,
            defaultReps = 10,
            defaultWeightKg = 12.0,
            description = "Zaawansowany przysiad jednonóż z tylną nogą opartą na ławce.",
            instructions = listOf("Oprzyj stopę z tyłu na ławce, schodź głęboko w dół na przedniej nodze."),
            targetMuscles = listOf("Czworogłowy uda", "Pośladki"),
            equipmentRequired = "Hantle + Ławka",
            imageResType = "bulgarian_squat",
            gifUrl = "https://raw.githubusercontent.com/yuhonas/free-exercise-db/main/exercises/Dumbbell_bulgarian_split_squat/images/0.jpg"
        ),
        Exercise(
            id = "nogi_8",
            name = "Martwy ciąg rumuński (RDL)",
            bodyPartId = "nogi",
            defaultSets = 3,
            defaultReps = 10,
            defaultWeightKg = 60.0,
            description = "Wariant martwego ciągu z mocnym zaakcentowaniem tyłu ud i pośladków.",
            instructions = listOf("Prowadź sztangę blisko nóg, cofając biodra w tył z lekko ugiętymi kolanami."),
            targetMuscles = listOf("Dwugłowy uda", "Pośladki", "Prostownik grzbietu"),
            equipmentRequired = "Sztanga",
            imageResType = "deadlift",
            gifUrl = "https://raw.githubusercontent.com/yuhonas/free-exercise-db/main/exercises/Barbell_romanian_deadlift/images/0.jpg"
        ),

        // ==================== POŚLADKI (6) ====================
        Exercise(
            id = "posladki_1",
            name = "Hip Thrust ze sztangą",
            bodyPartId = "posladki",
            defaultSets = 4,
            defaultReps = 12,
            defaultWeightKg = 60.0,
            description = "Najskuteczniejsze ćwiczenie na rozwój mięśni pośladkowych.",
            instructions = listOf("Oprzyj łopatki o ławkę, sztangę umieść na biodrach i wypychaj biodra w górę."),
            targetMuscles = listOf("Mięsień pośladkowy wielki"),
            equipmentRequired = "Sztanga + Ławka",
            imageResType = "hip_thrust",
            gifUrl = "https://raw.githubusercontent.com/yuhonas/free-exercise-db/main/exercises/Barbell_hip_thrust/images/0.jpg"
        ),
        Exercise(
            id = "posladki_2",
            name = "Odwodzenie nogi w tył na wyciągu",
            bodyPartId = "posladki",
            defaultSets = 3,
            defaultReps = 15,
            defaultWeightKg = 15.0,
            description = "Izolacja pośladka na dolnym wyciągu.",
            instructions = listOf("Zapnij uchwyt na kostce i prostuj nogę w tył napinając pośladek."),
            targetMuscles = listOf("Mięsień pośladkowy wielki"),
            equipmentRequired = "Wyciąg dolny",
            imageResType = "kickbacks",
            gifUrl = "https://raw.githubusercontent.com/yuhonas/free-exercise-db/main/exercises/Cable_kickback/images/0.jpg"
        ),
        Exercise(
            id = "posladki_3",
            name = "Mostki biodrowe (Glute Bridge)",
            bodyPartId = "posladki",
            defaultSets = 3,
            defaultReps = 15,
            description = "Wersja mostków wykonywana na macie z obciążeniem lub bez.",
            instructions = listOf("Leżąc na plecach, unoś biodra w górę spinając pośladki."),
            targetMuscles = listOf("Pośladki"),
            equipmentRequired = "Mata / Hantel",
            imageResType = "hip_thrust",
            gifUrl = "https://raw.githubusercontent.com/yuhonas/free-exercise-db/main/exercises/Glute_bridge/images/0.jpg"
        ),
        Exercise(
            id = "posladki_4",
            name = "Odwodzenie nóg na maszynie siedząc",
            bodyPartId = "posladki",
            defaultSets = 3,
            defaultReps = 20,
            defaultWeightKg = 40.0,
            description = "Ćwiczenie na boczny akton pośladka (pośladkowy średni).",
            instructions = listOf("Rozsuwaj kolana na zewnątrz w siedzeniu na maszynie."),
            targetMuscles = listOf("Mięsień pośladkowy średni"),
            equipmentRequired = "Maszyna",
            imageResType = "kickbacks",
            gifUrl = "https://raw.githubusercontent.com/yuhonas/free-exercise-db/main/exercises/Lever_seated_hip_abduction/images/0.jpg"
        ),
        Exercise(
            id = "posladki_5",
            name = "Przysiad sumiarski (Sumo Squat)",
            bodyPartId = "posladki",
            defaultSets = 3,
            defaultReps = 12,
            defaultWeightKg = 50.0,
            description = "Szeroki rozstaw stóp aktywuje wewnętrzną stronę ud i pośladki.",
            instructions = listOf("Ustaw stopy szeroko z palcami na zewnątrz, wykonaj głęboki przysiad."),
            targetMuscles = listOf("Pośladki", "Przywodzicieie"),
            equipmentRequired = "Hantel / Kettlebell",
            imageResType = "squat",
            gifUrl = "https://raw.githubusercontent.com/yuhonas/free-exercise-db/main/exercises/Dumbbell_sumo_squat/images/0.jpg"
        ),
        Exercise(
            id = "posladki_6",
            name = "Wznosy bioder na maszynie",
            bodyPartId = "posladki",
            defaultSets = 3,
            defaultReps = 12,
            defaultWeightKg = 55.0,
            description = "Wersja maszynowa popularnego Hip Thrusta.",
            instructions = listOf("Zajmij miejsce na maszynie do hip thrustów i wypychaj pas biodrowy."),
            targetMuscles = listOf("Pośladki"),
            equipmentRequired = "Maszyna",
            imageResType = "hip_thrust",
            gifUrl = "https://raw.githubusercontent.com/yuhonas/free-exercise-db/main/exercises/Lever_hip_thrust/images/0.jpg"
        ),

        // ==================== BARKI (7) ====================
        Exercise(
            id = "barki_1",
            name = "Wyciskanie żołnierskie (OHP)",
            bodyPartId = "barki",
            defaultSets = 4,
            defaultReps = 8,
            defaultWeightKg = 45.0,
            description = "Klasyczne wyciskanie sztangi nad głowę stojąc.",
            instructions = listOf("Wyciskaj sztangę pionowo nad głowę, napinając brzuch i pośladki."),
            targetMuscles = listOf("Przedni i boczny akton barków", "Triceps"),
            equipmentRequired = "Sztanga",
            imageResType = "ohp",
            gifUrl = "https://raw.githubusercontent.com/yuhonas/free-exercise-db/main/exercises/Barbell_overhead_press/images/0.jpg"
        ),
        Exercise(
            id = "barki_2",
            name = "Wznosy hantli bokiem stojąc",
            bodyPartId = "barki",
            defaultSets = 4,
            defaultReps = 15,
            defaultWeightKg = 9.0,
            description = "Główne ćwiczenie nadające barkom szerokość i kulisty kształt.",
            instructions = listOf("Unoś hantle na boki lekko uginając łokcie do wysokości barków."),
            targetMuscles = listOf("Boczny akton naramiennego"),
            equipmentRequired = "Hantle",
            imageResType = "lateral_raises",
            gifUrl = "https://raw.githubusercontent.com/yuhonas/free-exercise-db/main/exercises/Dumbbell_lateral_raise/images/0.jpg"
        ),
        Exercise(
            id = "barki_3",
            name = "Wznosy hantli w opadzie tułowia",
            bodyPartId = "barki",
            defaultSets = 3,
            defaultReps = 15,
            defaultWeightKg = 8.0,
            description = "Izolacja tylnego aktonu barku.",
            instructions = listOf("Pochyl tułów w przód i unoś hantle na boki w tył."),
            targetMuscles = listOf("Tylny akton naramiennego"),
            equipmentRequired = "Hantle",
            imageResType = "rear_delt",
            gifUrl = "https://raw.githubusercontent.com/yuhonas/free-exercise-db/main/exercises/Dumbbell_bent_over_lateral_raise/images/0.jpg"
        ),
        Exercise(
            id = "barki_4",
            name = "Wyciskanie hantli siedząc (Arnold Press)",
            bodyPartId = "barki",
            defaultSets = 3,
            defaultReps = 10,
            defaultWeightKg = 18.0,
            description = "Wyciskanie z rotacją nadgarstków angażujące wszystkie trzy aktony.",
            instructions = listOf("Rozpocznij z dłońmi zwróconymi ku twarzy, obracaj w górę przy wyciskaniu."),
            targetMuscles = listOf("Przedni, boczny i tylny akton barku"),
            equipmentRequired = "Hantle + Ławka",
            imageResType = "arnold_press",
            gifUrl = "https://raw.githubusercontent.com/yuhonas/free-exercise-db/main/exercises/Dumbbell_arnold_press/images/0.jpg"
        ),
        Exercise(
            id = "barki_5",
            name = "Podciąganie sztangi wzdłuż tułowia",
            bodyPartId = "barki",
            defaultSets = 3,
            defaultReps = 12,
            defaultWeightKg = 30.0,
            description = "Ruch budujący górną część barków i mięśnie czworoboczne.",
            instructions = listOf("Prowadź sztangę blisko ciała, unosząc łokcie wysoko do góry."),
            targetMuscles = listOf("Boczny akton barku", "Czworoboczny"),
            equipmentRequired = "Sztanga / EZ",
            imageResType = "upright_row",
            gifUrl = "https://raw.githubusercontent.com/yuhonas/free-exercise-db/main/exercises/Barbell_upright_row/images/0.jpg"
        ),
        Exercise(
            id = "barki_6",
            name = "Wznosy ramion w przód z hantlami",
            bodyPartId = "barki",
            defaultSets = 3,
            defaultReps = 12,
            defaultWeightKg = 10.0,
            description = "Izolacja przedniego aktonu barku.",
            instructions = listOf("Unoś hantle przed siebie naprzemiennie do wysokości oczu."),
            targetMuscles = listOf("Przedni akton barku"),
            equipmentRequired = "Hantle",
            imageResType = "lateral_raises",
            gifUrl = "https://raw.githubusercontent.com/yuhonas/free-exercise-db/main/exercises/Dumbbell_front_raise/images/0.jpg"
        ),
        Exercise(
            id = "barki_7",
            name = "Wyciskanie na maszynie nad głowę",
            bodyPartId = "barki",
            defaultSets = 3,
            defaultReps = 10,
            defaultWeightKg = 40.0,
            description = "Bezpieczne wyciskanie na barki na maszynie.",
            instructions = listOf("Wyciskaj uchwyty maszynowe w górę nad głowę."),
            targetMuscles = listOf("Barki", "Triceps"),
            equipmentRequired = "Maszyna",
            imageResType = "ohp",
            gifUrl = "https://raw.githubusercontent.com/yuhonas/free-exercise-db/main/exercises/Lever_shoulder_press/images/0.jpg"
        ),

        // ==================== RAMIONA (8) ====================
        Exercise(
            id = "ramiona_1",
            name = "Uginanie przedramion ze sztangą stojąc",
            bodyPartId = "ramiona",
            defaultSets = 3,
            defaultReps = 10,
            defaultWeightKg = 30.0,
            description = "Podstawowe ćwiczenie masowe na biceps.",
            instructions = listOf("Trzymaj łokcie przy tułowiu, uginaj sztangę ku klatce piersiowej."),
            targetMuscles = listOf("Dwugłowy ramienia (biceps)"),
            equipmentRequired = "Sztanga prosta / EZ",
            imageResType = "biceps_curl",
            gifUrl = "https://raw.githubusercontent.com/yuhonas/free-exercise-db/main/exercises/Barbell_curl/images/0.jpg"
        ),
        Exercise(
            id = "ramiona_2",
            name = "Uginanie hantli z supinacją",
            bodyPartId = "ramiona",
            defaultSets = 3,
            defaultReps = 12,
            defaultWeightKg = 14.0,
            description = "Rotacja nadgarski w górze wywołuje pełny skurcz bicepsa.",
            instructions = listOf("Obracaj dłoń kciukiem na zewnątrz w trakcie unoszenia hantla."),
            targetMuscles = listOf("Biceps"),
            equipmentRequired = "Hantle",
            imageResType = "biceps_supination",
            gifUrl = "https://raw.githubusercontent.com/yuhonas/free-exercise-db/main/exercises/Dumbbell_alternate_bicep_curl/images/0.jpg"
        ),
        Exercise(
            id = "ramiona_3",
            name = "Uginanie młotkowe z hantlami",
            bodyPartId = "ramiona",
            defaultSets = 3,
            defaultReps = 12,
            defaultWeightKg = 16.0,
            description = "Chwyt neutralny budujący mięsień ramienno-promieniowy i grubość ramienia.",
            instructions = listOf("Trzymaj hantle neutralnie przez cały zakres ruchu."),
            targetMuscles = listOf("Mięsień ramienny", "Biceps"),
            equipmentRequired = "Hantle",
            imageResType = "hammer_curl",
            gifUrl = "https://raw.githubusercontent.com/yuhonas/free-exercise-db/main/exercises/Dumbbell_hammer_curl/images/0.jpg"
        ),
        Exercise(
            id = "ramiona_4",
            name = "Prostowanie ramion na wyciągu (Triceps)",
            bodyPartId = "ramiona",
            defaultSets = 3,
            defaultReps = 12,
            defaultWeightKg = 30.0,
            description = "Świetna izolacja tricepsa na lince lub drążku.",
            instructions = listOf("Blokuj łokcie przy biodrach i prostuj przedramiona w dół."),
            targetMuscles = listOf("Trójgłowy ramienia (triceps)"),
            equipmentRequired = "Wyciąg",
            imageResType = "triceps_pushdown",
            gifUrl = "https://raw.githubusercontent.com/yuhonas/free-exercise-db/main/exercises/Cable_pushdown/images/0.jpg"
        ),
        Exercise(
            id = "ramiona_5",
            name = "Wyciskanie francuskie ze sztangą EZ",
            bodyPartId = "ramiona",
            defaultSets = 3,
            defaultReps = 10,
            defaultWeightKg = 25.0,
            description = "Rozbudowa głowy długiej tricepsa leżąc na ławce.",
            instructions = listOf("Opuszczaj sztangę za głowę w okolice czoła, trzymając łokcie stabilnie."),
            targetMuscles = listOf("Triceps"),
            equipmentRequired = "Sztanga EZ + Ławka",
            imageResType = "skullcrushers",
            gifUrl = "https://raw.githubusercontent.com/yuhonas/free-exercise-db/main/exercises/Barbell_skullcrusher/images/0.jpg"
        ),
        Exercise(
            id = "ramiona_6",
            name = "Pompki odwrotne na ławce (Dipy)",
            bodyPartId = "ramiona",
            defaultSets = 3,
            defaultReps = 15,
            description = "Klasyczne ćwiczenie na triceps z masą ciała.",
            instructions = listOf("Oprzyj dłonie na krawędzi ławki z tyłu, opuszczaj biodra pionowo."),
            targetMuscles = listOf("Triceps"),
            equipmentRequired = "Ławka",
            imageResType = "bench_dipy",
            gifUrl = "https://raw.githubusercontent.com/yuhonas/free-exercise-db/main/exercises/Bench_dip/images/0.jpg"
        ),
        Exercise(
            id = "ramiona_7",
            name = "Uginanie na modlitewniku ze sztangą EZ",
            bodyPartId = "ramiona",
            defaultSets = 3,
            defaultReps = 10,
            defaultWeightKg = 25.0,
            description = "Pełna izolacja bicepsa na modlitewniku.",
            instructions = listOf("Oprzyj ramiona na blacie modlitewnika i uginaj sztangę w górę."),
            targetMuscles = listOf("Biceps"),
            equipmentRequired = "Modlitewnik + Sztanga EZ",
            imageResType = "biceps_curl",
            gifUrl = "https://raw.githubusercontent.com/yuhonas/free-exercise-db/main/exercises/Barbell_preacher_curl/images/0.jpg"
        ),
        Exercise(
            id = "ramiona_8",
            name = "Wyciskanie francuskie jednorącz hantlem zza głowy",
            bodyPartId = "ramiona",
            defaultSets = 3,
            defaultReps = 12,
            defaultWeightKg = 12.0,
            description = "Doskonałe rozciąganie tricepsa nad głową.",
            instructions = listOf("Trzymaj hantel oburącz lub jednorącz nad głową i opuszczaj za kark."),
            targetMuscles = listOf("Triceps (głowa długa)"),
            equipmentRequired = "Hantel",
            imageResType = "skullcrushers",
            gifUrl = "https://raw.githubusercontent.com/yuhonas/free-exercise-db/main/exercises/Dumbbell_overhead_triceps_extension/images/0.jpg"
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
                    WorkoutExercise(exercise = exercisesDirectoryFirstOrNull("brzuch_3") ?: exercisesDatabase[0], sets = 3, reps = 12)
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

    private fun exercisesDirectoryFirstOrNull(id: String) = exercisesDatabase.firstOrNull { it.id == id }

    fun getInitialPlans(): List<WorkoutPlan> = _plansState.value
}
