package com.example.myapplication.data.local

import androidx.room.TypeConverter
import com.example.myapplication.model.LoggedSet
import com.example.myapplication.model.WorkoutExercise
import com.google.gson.Gson
import com.google.gson.reflect.TypeToken

class Converters {

    private val gson = Gson()

    @TypeConverter
    fun fromWorkoutExerciseList(value: List<WorkoutExercise>): String {
        return gson.toJson(value)
    }

    @TypeConverter
    fun toWorkoutExerciseList(value: String): List<WorkoutExercise> {
        if (value.isBlank()) return emptyList()
        val listType = object : TypeToken<List<WorkoutExercise>>() {}.type
        return gson.fromJson(value, listType) ?: emptyList()
    }

    @TypeConverter
    fun fromLoggedSetList(value: List<LoggedSet>): String {
        return gson.toJson(value)
    }

    @TypeConverter
    fun toLoggedSetList(value: String): List<LoggedSet> {
        if (value.isBlank()) return emptyList()
        val listType = object : TypeToken<List<LoggedSet>>() {}.type
        return gson.fromJson(value, listType) ?: emptyList()
    }
}
