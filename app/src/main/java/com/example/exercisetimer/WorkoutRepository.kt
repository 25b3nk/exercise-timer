package com.example.exercisetimer

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import kotlinx.serialization.encodeToString
import kotlinx.serialization.json.Json

private val Context.dataStore: DataStore<Preferences> by preferencesDataStore(name = "workouts")

class WorkoutRepository(private val context: Context) {

    private val workoutsKey = stringPreferencesKey("workouts_list")

    val workouts: Flow<List<Workout>> = context.dataStore.data
        .map { preferences ->
            val json = preferences[workoutsKey] ?: "[]"
            try {
                Json.decodeFromString<List<Workout>>(json)
            } catch (e: Exception) {
                emptyList()
            }
        }

    suspend fun saveWorkout(workout: Workout) {
        context.dataStore.edit { preferences ->
            val currentJson = preferences[workoutsKey] ?: "[]"
            val currentWorkouts = try {
                Json.decodeFromString<List<Workout>>(currentJson)
            } catch (e: Exception) {
                emptyList()
            }

            val updatedWorkouts = currentWorkouts.toMutableList()
            val existingIndex = updatedWorkouts.indexOfFirst { it.id == workout.id }

            if (existingIndex >= 0) {
                updatedWorkouts[existingIndex] = workout
            } else {
                updatedWorkouts.add(workout)
            }

            preferences[workoutsKey] = Json.encodeToString(updatedWorkouts)
        }
    }

    suspend fun deleteWorkout(workoutId: String) {
        context.dataStore.edit { preferences ->
            val currentJson = preferences[workoutsKey] ?: "[]"
            val currentWorkouts = try {
                Json.decodeFromString<List<Workout>>(currentJson)
            } catch (e: Exception) {
                emptyList()
            }

            val updatedWorkouts = currentWorkouts.filter { it.id != workoutId }
            preferences[workoutsKey] = Json.encodeToString(updatedWorkouts)
        }
    }
}
