package com.example.exercisetimer

import android.content.Context
import android.media.MediaPlayer
import android.media.RingtoneManager
import android.os.Bundle
import android.os.VibrationEffect
import android.os.Vibrator
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import kotlinx.coroutines.*
import java.util.*

class MainActivity : ComponentActivity() {
    private lateinit var repository: WorkoutRepository
    private var mediaPlayer: MediaPlayer? = null
    private lateinit var vibrator: Vibrator

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        repository = WorkoutRepository(this)
        vibrator = getSystemService(Context.VIBRATOR_SERVICE) as Vibrator

        setContent {
            MaterialTheme {
                ExerciseTimerApp()
            }
        }
    }

    override fun onDestroy() {
        super.onDestroy()
        mediaPlayer?.release()
    }

    @Composable
    fun ExerciseTimerApp() {
        var selectedWorkout by remember { mutableStateOf<Workout?>(null) }

        if (selectedWorkout == null) {
            WorkoutListScreen(
                onWorkoutSelected = { selectedWorkout = it }
            )
        } else {
            TimerScreen(
                workout = selectedWorkout!!,
                onBack = { selectedWorkout = null }
            )
        }
    }

    @OptIn(ExperimentalMaterial3Api::class)
    @Composable
    fun WorkoutListScreen(onWorkoutSelected: (Workout) -> Unit) {
        val workouts by repository.workouts.collectAsState(initial = emptyList())
        var showAddDialog by remember { mutableStateOf(false) }
        val scope = rememberCoroutineScope()

        Scaffold(
            topBar = {
                TopAppBar(
                    title = { Text("Exercise Timer") },
                    colors = TopAppBarDefaults.topAppBarColors(
                        containerColor = MaterialTheme.colorScheme.primaryContainer
                    )
                )
            },
            floatingActionButton = {
                FloatingActionButton(onClick = { showAddDialog = true }) {
                    Icon(Icons.Default.Add, contentDescription = "Add Workout")
                }
            }
        ) { padding ->
            if (workouts.isEmpty()) {
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(padding),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        "No workouts yet.\nTap + to create one!",
                        textAlign = TextAlign.Center,
                        style = MaterialTheme.typography.bodyLarge,
                        color = Color.Gray
                    )
                }
            } else {
                LazyColumn(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(padding)
                        .padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    items(workouts, key = { it.id }) { workout ->
                        WorkoutCard(
                            workout = workout,
                            onClick = { onWorkoutSelected(workout) },
                            onDelete = {
                                scope.launch {
                                    repository.deleteWorkout(workout.id)
                                }
                            }
                        )
                    }
                }
            }
        }

        if (showAddDialog) {
            WorkoutDialog(
                onDismiss = { showAddDialog = false },
                onSave = { workout ->
                    scope.launch {
                        repository.saveWorkout(workout)
                        showAddDialog = false
                    }
                }
            )
        }
    }

    @Composable
    fun WorkoutCard(
        workout: Workout,
        onClick: () -> Unit,
        onDelete: () -> Unit
    ) {
        Card(
            modifier = Modifier
                .fillMaxWidth()
                .clickable(onClick = onClick),
            shape = RoundedCornerShape(12.dp),
            elevation = CardDefaults.cardElevation(defaultElevation = 4.dp)
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(16.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = workout.name,
                        style = MaterialTheme.typography.titleLarge,
                        fontWeight = FontWeight.Bold
                    )
                    Spacer(modifier = Modifier.height(8.dp))
                    Text(
                        text = "${workout.sets} sets × ${workout.cycles} cycles",
                        style = MaterialTheme.typography.bodyMedium,
                        color = Color.Gray
                    )
                    Text(
                        text = "Work: ${workout.workTime}s | Rest: ${workout.restTime}s",
                        style = MaterialTheme.typography.bodySmall,
                        color = Color.Gray
                    )
                }
                IconButton(onClick = onDelete) {
                    Icon(
                        Icons.Default.Delete,
                        contentDescription = "Delete",
                        tint = Color.Red
                    )
                }
            }
        }
    }

    @Composable
    fun WorkoutDialog(
        onDismiss: () -> Unit,
        onSave: (Workout) -> Unit
    ) {
        var name by remember { mutableStateOf("") }
        var prepareTime by remember { mutableStateOf("10") }
        var workTime by remember { mutableStateOf("30") }
        var restTime by remember { mutableStateOf("10") }
        var cycles by remember { mutableStateOf("8") }
        var sets by remember { mutableStateOf("3") }
        var restBetweenSets by remember { mutableStateOf("60") }

        Dialog(onDismissRequest = onDismiss) {
            Card(
                shape = RoundedCornerShape(16.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(16.dp)
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(24.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Text(
                        "New Workout",
                        style = MaterialTheme.typography.titleLarge,
                        fontWeight = FontWeight.Bold
                    )

                    OutlinedTextField(
                        value = name,
                        onValueChange = { name = it },
                        label = { Text("Workout Name") },
                        modifier = Modifier.fillMaxWidth()
                    )

                    OutlinedTextField(
                        value = prepareTime,
                        onValueChange = { prepareTime = it },
                        label = { Text("Prepare Time (seconds)") },
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                        modifier = Modifier.fillMaxWidth()
                    )

                    OutlinedTextField(
                        value = workTime,
                        onValueChange = { workTime = it },
                        label = { Text("Work Time (seconds)") },
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                        modifier = Modifier.fillMaxWidth()
                    )

                    OutlinedTextField(
                        value = restTime,
                        onValueChange = { restTime = it },
                        label = { Text("Rest Time (seconds)") },
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                        modifier = Modifier.fillMaxWidth()
                    )

                    OutlinedTextField(
                        value = cycles,
                        onValueChange = { cycles = it },
                        label = { Text("Cycles per Set") },
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                        modifier = Modifier.fillMaxWidth()
                    )

                    OutlinedTextField(
                        value = sets,
                        onValueChange = { sets = it },
                        label = { Text("Number of Sets") },
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                        modifier = Modifier.fillMaxWidth()
                    )

                    OutlinedTextField(
                        value = restBetweenSets,
                        onValueChange = { restBetweenSets = it },
                        label = { Text("Rest Between Sets (seconds)") },
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                        modifier = Modifier.fillMaxWidth()
                    )

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.End,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        TextButton(onClick = onDismiss) {
                            Text("Cancel")
                        }
                        Spacer(modifier = Modifier.width(8.dp))
                        Button(
                            onClick = {
                                if (name.isNotBlank()) {
                                    val workout = Workout(
                                        id = UUID.randomUUID().toString(),
                                        name = name,
                                        prepareTime = prepareTime.toIntOrNull() ?: 10,
                                        workTime = workTime.toIntOrNull() ?: 30,
                                        restTime = restTime.toIntOrNull() ?: 10,
                                        cycles = cycles.toIntOrNull() ?: 8,
                                        sets = sets.toIntOrNull() ?: 3,
                                        restBetweenSets = restBetweenSets.toIntOrNull() ?: 60
                                    )
                                    onSave(workout)
                                }
                            },
                            enabled = name.isNotBlank()
                        ) {
                            Text("Save")
                        }
                    }
                }
            }
        }
    }

    @Composable
    fun TimerScreen(workout: Workout, onBack: () -> Unit) {
        var currentState by remember { mutableStateOf(TimerState.PREPARE) }
        var timeRemaining by remember { mutableStateOf(workout.prepareTime) }
        var currentCycle by remember { mutableStateOf(1) }
        var currentSet by remember { mutableStateOf(1) }
        var isRunning by remember { mutableStateOf(false) }
        var isPaused by remember { mutableStateOf(false) }

        // Calculate total workout time
        fun calculateTotalWorkoutTime(): Int {
            val prepTime = workout.prepareTime
            val workTimePerSet = workout.workTime * workout.cycles
            val restTimePerSet = workout.restTime * (workout.cycles - 1)
            val singleSetTime = workTimePerSet + restTimePerSet
            val allSetsWorkTime = singleSetTime * workout.sets
            val restBetweenSetsTime = workout.restBetweenSets * (workout.sets - 1)
            return prepTime + allSetsWorkTime + restBetweenSetsTime
        }

        val totalWorkoutTime = remember { calculateTotalWorkoutTime() }
        var elapsedTime by remember { mutableStateOf(0) }

        val scope = rememberCoroutineScope()
        var timerJob: Job? by remember { mutableStateOf(null) }

        fun playTickSound(isWorkPhase: Boolean) {
            try {
                mediaPlayer?.release()
                val soundType = if (isWorkPhase) {
                    RingtoneManager.TYPE_ALARM
                } else {
                    RingtoneManager.TYPE_NOTIFICATION
                }
                val soundUri = RingtoneManager.getDefaultUri(soundType)
                mediaPlayer = MediaPlayer.create(this, soundUri)
                mediaPlayer?.setVolume(0.5f, 0.5f)
                mediaPlayer?.start()
            } catch (e: Exception) {
                // Silently fail if sound can't play
            }
        }

        fun playFinalSecondSound(isWorkPhase: Boolean) {
            try {
                mediaPlayer?.release()
                val soundType = if (isWorkPhase) {
                    RingtoneManager.TYPE_ALARM
                } else {
                    RingtoneManager.TYPE_NOTIFICATION
                }
                val soundUri = RingtoneManager.getDefaultUri(soundType)
                mediaPlayer = MediaPlayer.create(this, soundUri)
                mediaPlayer?.setVolume(1.0f, 1.0f)
                mediaPlayer?.start()
            } catch (e: Exception) {
                // Silently fail if sound can't play
            }
        }

        fun playTransitionSound() {
            try {
                mediaPlayer?.release()
                val soundUri = RingtoneManager.getDefaultUri(RingtoneManager.TYPE_RINGTONE)
                mediaPlayer = MediaPlayer.create(this, soundUri)
                mediaPlayer?.start()
            } catch (e: Exception) {
                // Silently fail if sound can't play
            }
        }

        fun vibrate(pattern: LongArray) {
            if (vibrator.hasVibrator()) {
                vibrator.vibrate(VibrationEffect.createWaveform(pattern, -1))
            }
        }

        fun transitionToNextState() {
            playTransitionSound()

            when (currentState) {
                TimerState.PREPARE -> {
                    currentState = TimerState.WORK
                    timeRemaining = workout.workTime
                    vibrate(longArrayOf(0, 200, 100, 200))
                }
                TimerState.WORK -> {
                    if (currentCycle < workout.cycles) {
                        currentState = TimerState.REST
                        timeRemaining = workout.restTime
                        currentCycle++
                        vibrate(longArrayOf(0, 100))
                    } else if (currentSet < workout.sets) {
                        currentState = TimerState.REST_BETWEEN_SETS
                        timeRemaining = workout.restBetweenSets
                        currentCycle = 1
                        currentSet++
                        vibrate(longArrayOf(0, 300, 100, 300))
                    } else {
                        currentState = TimerState.COMPLETED
                        timeRemaining = 0
                        isRunning = false
                        vibrate(longArrayOf(0, 500, 200, 500, 200, 500))
                    }
                }
                TimerState.REST -> {
                    currentState = TimerState.WORK
                    timeRemaining = workout.workTime
                    vibrate(longArrayOf(0, 200, 100, 200))
                }
                TimerState.REST_BETWEEN_SETS -> {
                    currentState = TimerState.WORK
                    timeRemaining = workout.workTime
                    vibrate(longArrayOf(0, 200, 100, 200))
                }
                TimerState.COMPLETED -> {
                    // Stay completed
                }
            }
        }

        LaunchedEffect(isRunning, isPaused) {
            if (isRunning && !isPaused) {
                timerJob?.cancel()
                timerJob = scope.launch {
                    while (timeRemaining > 0 && isRunning && !isPaused) {
                        delay(1000)
                        timeRemaining--
                        elapsedTime++

                        // Different sounds for last 3 seconds based on work/rest phase
                        val isWorkPhase = currentState == TimerState.WORK

                        when (timeRemaining) {
                            3, 2 -> {
                                playTickSound(isWorkPhase)
                                vibrate(longArrayOf(0, 50))
                            }
                            1 -> {
                                playFinalSecondSound(isWorkPhase)
                                vibrate(longArrayOf(0, 100))
                            }
                        }

                        if (timeRemaining == 0) {
                            transitionToNextState()
                        }
                    }
                }
            } else {
                timerJob?.cancel()
            }
        }

        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(currentState.color)
        ) {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(32.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.Center
            ) {
                // Back button
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(bottom = 32.dp),
                    contentAlignment = Alignment.TopStart
                ) {
                    IconButton(
                        onClick = {
                            isRunning = false
                            timerJob?.cancel()
                            onBack()
                        }
                    ) {
                        Icon(
                            Icons.Default.ArrowBack,
                            contentDescription = "Back",
                            tint = Color.White,
                            modifier = Modifier.size(32.dp)
                        )
                    }
                }

                // Timer display
                Text(
                    text = currentState.label,
                    fontSize = 32.sp,
                    fontWeight = FontWeight.Bold,
                    color = Color.White
                )

                Spacer(modifier = Modifier.height(32.dp))

                Text(
                    text = String.format("%02d:%02d", timeRemaining / 60, timeRemaining % 60),
                    fontSize = 120.sp,
                    fontWeight = FontWeight.Bold,
                    color = Color.White
                )

                Spacer(modifier = Modifier.height(32.dp))

                Text(
                    text = "Set $currentSet/${workout.sets}",
                    fontSize = 28.sp,
                    color = Color.White
                )

                Text(
                    text = "Cycle $currentCycle/${workout.cycles}",
                    fontSize = 24.sp,
                    color = Color.White.copy(alpha = 0.8f)
                )

                Spacer(modifier = Modifier.height(32.dp))

                // Workout time info
                val remainingWorkoutTime = totalWorkoutTime - elapsedTime
                Text(
                    text = "Total: ${String.format("%02d:%02d", totalWorkoutTime / 60, totalWorkoutTime % 60)}",
                    fontSize = 20.sp,
                    color = Color.White.copy(alpha = 0.9f)
                )

                Text(
                    text = "Remaining: ${String.format("%02d:%02d", remainingWorkoutTime / 60, remainingWorkoutTime % 60)}",
                    fontSize = 20.sp,
                    color = Color.White.copy(alpha = 0.9f),
                    fontWeight = FontWeight.Bold
                )

                Spacer(modifier = Modifier.height(32.dp))

                // Control buttons
                Row(
                    horizontalArrangement = Arrangement.spacedBy(16.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    if (!isRunning) {
                        FloatingActionButton(
                            onClick = {
                                isRunning = true
                                isPaused = false
                            },
                            containerColor = Color.White,
                            modifier = Modifier.size(80.dp)
                        ) {
                            Icon(
                                Icons.Default.PlayArrow,
                                contentDescription = "Start",
                                tint = currentState.color,
                                modifier = Modifier.size(48.dp)
                            )
                        }
                    } else {
                        FloatingActionButton(
                            onClick = { isPaused = !isPaused },
                            containerColor = Color.White,
                            modifier = Modifier.size(80.dp)
                        ) {
                            Icon(
                                if (isPaused) Icons.Default.PlayArrow else Icons.Default.Pause,
                                contentDescription = if (isPaused) "Resume" else "Pause",
                                tint = currentState.color,
                                modifier = Modifier.size(48.dp)
                            )
                        }

                        FloatingActionButton(
                            onClick = {
                                isRunning = false
                                isPaused = false
                                timerJob?.cancel()
                                currentState = TimerState.PREPARE
                                timeRemaining = workout.prepareTime
                                currentCycle = 1
                                currentSet = 1
                                elapsedTime = 0
                            },
                            containerColor = Color.White,
                            modifier = Modifier.size(80.dp)
                        ) {
                            Icon(
                                Icons.Default.Stop,
                                contentDescription = "Stop",
                                tint = currentState.color,
                                modifier = Modifier.size(48.dp)
                            )
                        }
                    }
                }
            }
        }
    }
}
