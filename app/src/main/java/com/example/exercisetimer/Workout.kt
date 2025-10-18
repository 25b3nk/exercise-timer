package com.example.exercisetimer

import kotlinx.serialization.Serializable

@Serializable
data class Workout(
    val id: String,
    val name: String,
    val prepareTime: Int,  // seconds
    val workTime: Int,     // seconds
    val restTime: Int,     // seconds
    val cycles: Int,       // number of cycles per set
    val sets: Int,         // number of sets
    val restBetweenSets: Int  // seconds
)
