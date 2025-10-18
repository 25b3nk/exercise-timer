package com.example.exercisetimer

import androidx.compose.ui.graphics.Color

enum class TimerState(val color: Color, val label: String) {
    PREPARE(Color(0xFFFF9800), "PREPARE"),      // Orange
    WORK(Color(0xFF4CAF50), "WORK"),            // Green
    REST(Color(0xFF2196F3), "REST"),            // Blue
    REST_BETWEEN_SETS(Color(0xFF2196F3), "REST BETWEEN SETS"),  // Blue
    COMPLETED(Color(0xFF9C27B0), "COMPLETED")   // Purple
}
