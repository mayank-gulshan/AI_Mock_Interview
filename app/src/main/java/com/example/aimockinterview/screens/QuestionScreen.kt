package com.example.aimockinterview.screens

import android.Manifest
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment

import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.border
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll

import androidx.compose.ui.draw.clip

import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.aimockinterview.R
import com.example.aimockinterview.data.models.QuestionAnswer
import com.example.aimockinterview.data.speech.SpeechRecognizerManager
import com.example.aimockinterview.ui.theme.AIMockInterviewTheme
import com.example.aimockinterview.viewmodel.InterviewState
import com.example.aimockinterview.viewmodel.InterviewViewModel

@Composable
fun QuestionScreen(
    interviewViewModel: InterviewViewModel,
    role: String,
    difficulty: String,
    onFinish: () -> Unit,
    onBackClick: () -> Unit
) {
    val context = LocalContext.current
    val speechManager = remember { SpeechRecognizerManager(context) }

    val interviewState by interviewViewModel.state.collectAsState()
    val currentIndex by interviewViewModel.currentIndex.collectAsState()
    val isRecording by interviewViewModel.isRecording.collectAsState()
    val transcript by interviewViewModel.currentTranscript.collectAsState()
    val finalTranscript by interviewViewModel.finalTranscript.collectAsState()

    // Mic permission launcher
    val permissionLauncher = rememberLauncherForActivityResult(
        ActivityResultContracts.RequestPermission()
    ) { granted ->
        if (granted) {
            interviewViewModel.onRecordingStart()
            speechManager.startListening(
                onResult = { interviewViewModel.onRecordingResult(it) },
                onError = { interviewViewModel.onRecordingError(it) },
                onPartialResult = { interviewViewModel.onPartialTranscript(it) }
            )
        }
    }

    // Load questions on first enter
    LaunchedEffect(Unit) {
        interviewViewModel.loadQuestions(role, difficulty)
    }

    // Cleanup on exit
    DisposableEffect(Unit) {
        onDispose { speechManager.destroy() }
    }

    QuestionScreenContent(
        role = role,
        difficulty = difficulty,
        interviewState = interviewState,
        currentIndex = currentIndex,
        isRecording = isRecording,
        transcript = transcript,
        finalTranscript = finalTranscript,
        onStartRecording = {
            permissionLauncher.launch(Manifest.permission.RECORD_AUDIO)
        },
        onStopRecording = {
            speechManager.stopListening()
        },
        onSkip = { currentQuestion ->
            speechManager.stopListening()
            interviewViewModel.skipQuestion(currentQuestion)
            val totalQuestions = (interviewState as? InterviewState.Success)?.questions?.size ?: 0
            if (currentIndex + 1 >= totalQuestions) {
                onFinish()
            } else {
                interviewViewModel.nextQuestion()
            }
        },
        onSubmit = { currentQuestion ->
            speechManager.stopListening()
            interviewViewModel.submitCurrentAnswer(currentQuestion)
            val totalQuestions = (interviewState as? InterviewState.Success)?.questions?.size ?: 0
            if (currentIndex + 1 >= totalQuestions) {
                onFinish()
            } else {
                interviewViewModel.nextQuestion()
            }
        },
        onFinish = onFinish,
        onBackClick = onBackClick
    )
}

@Composable
fun QuestionScreenContent(
    role: String,
    difficulty: String,
    interviewState: InterviewState,
    currentIndex: Int,
    isRecording: Boolean,
    transcript: String,
    finalTranscript: String,
    onStartRecording: () -> Unit,
    onStopRecording: () -> Unit,
    onSkip: (QuestionAnswer) -> Unit,
    onSubmit: (QuestionAnswer) -> Unit,
    onFinish: () -> Unit,
    onBackClick: () -> Unit
) {
    // Professional Code-Based Background
    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(Color(0xFF0B0F19)) // Very dark premium navy base
    ) {
        // Subtle, elegant glowing orbs to give it depth
        Canvas(modifier = Modifier.fillMaxSize()) {
            // Top right subtle cyan glow
            drawCircle(
                brush = Brush.radialGradient(
                    colors = listOf(Color(0xFF0072FF).copy(alpha = 0.15f), Color.Transparent),
                    center = Offset(size.width * 0.9f, size.height * 0.1f),
                    radius = size.width * 0.8f
                )
            )
            // Bottom left subtle purple glow
            drawCircle(
                brush = Brush.radialGradient(
                    colors = listOf(Color(0xFF6F4BFF).copy(alpha = 0.15f), Color.Transparent),
                    center = Offset(size.width * 0.1f, size.height * 0.9f),
                    radius = size.width * 0.8f
                )
            )
        }

        when (val state = interviewState) {
            is InterviewState.Loading -> {
                Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        CircularProgressIndicator(color = Color(0xFF00C6FF))
                        Spacer(modifier = Modifier.height(16.dp))
                        Text("Generating questions with AI...", color = Color.White.copy(alpha = 0.8f))
                    }
                }
            }

            is InterviewState.Error -> {
                Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                    Text("Error: ${state.message}", color = Color.Red)
                }
            }

            is InterviewState.Success -> {
                val questions = state.questions

                if (currentIndex >= questions.size) {
                    LaunchedEffect(Unit) { onFinish() }
                    return@Box
                }

                val currentQuestion = questions[currentIndex]
                val totalQuestions = questions.size

                AppTopBar(title = "AI Mock Interview", onBackClick = onBackClick)

                Column(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(top = 100.dp, start = 20.dp, end = 20.dp)
                ) {
                    // Progress text
                    Text(
                        text = "Question ${currentIndex + 1} of $totalQuestions",
                        style = TextStyle(
                            brush = Brush.horizontalGradient(
                                colors = listOf(Color.White, Color.LightGray)
                            ),
                            fontSize = 20.sp,
                            fontWeight = FontWeight.Bold,
                            fontFamily = FontFamily.Serif
                        )
                    )

                    Spacer(modifier = Modifier.height(12.dp))

                    // Progress bar - modernized
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(12.dp)
                            .clip(RoundedCornerShape(16.dp))
                            .background(Color.White.copy(alpha = 0.1f))
                            .border(1.dp, Color(0xFF00C6FF).copy(alpha = 0.3f), RoundedCornerShape(16.dp))
                    ) {
                        AppLoadingBar(progress = (currentIndex + 1).toFloat() / totalQuestions)
                    }

                    Spacer(modifier = Modifier.height(16.dp))

                    // Question card
                    QuestionCard(
                        question = currentQuestion,
                        role = role,
                        difficulty = difficulty
                    )

                    Spacer(modifier = Modifier.height(24.dp))

                    Text(
                        text = "Your Answer",
                        style = TextStyle(
                            brush = Brush.horizontalGradient(
                                colors = listOf(Color(0xFF00C6FF), Color(0xFF0072FF))
                            ),
                            fontSize = 20.sp,
                            fontWeight = FontWeight.Bold,
                            fontFamily = FontFamily.Serif
                        )
                    )

                    Spacer(modifier = Modifier.height(12.dp))

                    // Live transcript while speaking
                    if (transcript.isNotBlank() || finalTranscript.isNotBlank()) {
                        val scrollState = rememberScrollState()

                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .heightIn(max = 120.dp)
                                .clip(RoundedCornerShape(16.dp))
                                .background(Color.White.copy(alpha = 0.05f))
                                .border(1.dp, Color(0xFF00C6FF).copy(alpha = 0.4f), RoundedCornerShape(16.dp))
                        ) {
                            Text(
                                text = transcript.ifBlank { finalTranscript },
                                color = if (isRecording) Color(0xFF00C6FF) else Color.White,
                                modifier = Modifier
                                    .padding(16.dp)
                                    .verticalScroll(scrollState),
                                fontSize = 15.sp,
                                lineHeight = 22.sp
                            )
                        }
                        Spacer(modifier = Modifier.height(12.dp))
                    }

                    Spacer(modifier = Modifier.height(16.dp))

                    // Voice recording UI with new Engaging Visualizer
                    VoiceRecording(
                        isRecording = isRecording,
                        time = if (isRecording) "Recording..." else "00:00",
                        modifier = Modifier.fillMaxWidth()
                    )

                    Spacer(modifier = Modifier.height(24.dp))

                    // Controls row
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceAround,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        // Skip button
                        Column(horizontalAlignment = Alignment.CenterHorizontally) {
                            IconButton(onClick = {
                                onSkip(currentQuestion)
                            }) {
                                Icon(
                                    modifier = Modifier.size(36.dp),
                                    painter = painterResource(R.drawable.baseline_refresh_24),
                                    contentDescription = "Skip",
                                    tint = Color.White.copy(alpha = 0.7f)
                                )
                            }
                            Text(
                                text = "Skip",
                                color = Color.White.copy(alpha = 0.7f),
                                fontSize = 14.sp,
                                fontWeight = FontWeight.Medium
                            )
                        }

                        // Mic button — tap to start/stop
                        val micIcon = if (isRecording) R.drawable.ic_micoff else R.drawable.ic_mic
                        Box(
                            modifier = Modifier
                                .size(96.dp)
                                .background(
                                    Brush.radialGradient(
                                        listOf(Color(0xFF00C6FF), Color(0xFF0072FF))
                                    ),
                                    androidx.compose.foundation.shape.CircleShape
                                ),
                            contentAlignment = Alignment.Center
                        ) {
                            IconButton(onClick = {
                                if (isRecording) {
                                    onStopRecording()
                                } else {
                                    onStartRecording()
                                }
                            }) {
                                Icon(
                                    painter = painterResource(micIcon),
                                    contentDescription = "Mic",
                                    tint = if (isRecording) Color.Red else Color.White,
                                    modifier = Modifier.size(48.dp)
                                )
                            }
                        }

                        // Next button
                        Column(horizontalAlignment = Alignment.CenterHorizontally) {
                            IconButton(
                                onClick = {
                                    onSubmit(currentQuestion)
                                },
                                enabled = finalTranscript.isNotBlank()
                            ) {
                                Icon(
                                    modifier = Modifier.size(36.dp),
                                    painter = painterResource(R.drawable.ic_arrow_forward),
                                    contentDescription = "Next",
                                    tint = if (finalTranscript.isNotBlank()) Color.White else Color.White.copy(alpha = 0.3f)
                                )
                            }
                            Text(
                                text = if (currentIndex + 1 >= totalQuestions) "Finish" else "Next",
                                color = if (finalTranscript.isNotBlank()) Color.White else Color.White.copy(alpha = 0.3f),
                                fontSize = 14.sp,
                                fontWeight = FontWeight.Medium
                            )
                        }
                    }
                }
            }

            else -> {}
        }
    }
}

@Composable
fun QuestionCard(
    question: QuestionAnswer,
    role: String,
    difficulty: String
) {
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .height(210.dp)
            .clip(RoundedCornerShape(20.dp))
            .background(Color.White.copy(alpha = 0.05f))
            .border(1.dp, Color.White.copy(alpha = 0.15f), RoundedCornerShape(20.dp))
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(16.dp)
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(bottom = 12.dp),
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                // Role badge
                Box(
                    modifier = Modifier
                        .weight(1f)
                        .height(36.dp)
                        .clip(RoundedCornerShape(12.dp))
                        .background(Color.White.copy(alpha = 0.08f))
                        .border(1.dp, Color.White.copy(alpha = 0.1f), RoundedCornerShape(12.dp)),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = role,
                        color = Color(0xFF00C6FF),
                        fontSize = 13.sp,
                        fontWeight = FontWeight.Bold,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
                Spacer(modifier = Modifier.width(12.dp))
                // Difficulty badge
                Box(
                    modifier = Modifier
                        .weight(1f)
                        .height(36.dp)
                        .clip(RoundedCornerShape(12.dp))
                        .background(Color.White.copy(alpha = 0.08f))
                        .border(1.dp, Color.White.copy(alpha = 0.1f), RoundedCornerShape(12.dp)),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = difficulty.replaceFirstChar { it.uppercase() },
                        color = Color(0xFF00C6FF),
                        fontSize = 13.sp,
                        fontWeight = FontWeight.Bold
                    )
                }
            }

            Spacer(modifier = Modifier.height(8.dp))

            Text(
                modifier = Modifier.padding(horizontal = 4.dp),
                text = question.question,
                fontSize = 17.sp,
                lineHeight = 26.sp,
                fontWeight = FontWeight.SemiBold,
                fontFamily = FontFamily.Serif,
                color = Color.White,
                maxLines = 4,
                overflow = TextOverflow.Ellipsis
            )
        }
    }
}

@Composable
fun AppTopBar(
    title: String,
    onBackClick: () -> Unit
) {
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .height(110.dp)
            .padding(horizontal = 16.dp),
        contentAlignment = Alignment.Center
    ) {
        IconButton(
            onClick = onBackClick,
            modifier = Modifier.align(Alignment.CenterStart)
        ) {
            Icon(
                painter = painterResource(id = R.drawable.ic_arrow_backward),
                contentDescription = "Back",
                tint = Color.White
            )
        }

        Text(
            text = title,
            style = TextStyle(
                brush = Brush.horizontalGradient(
                    colors = listOf(Color(0xFF00C6FF), Color(0xFF0072FF))
                ),
                fontSize = 20.sp,
                fontWeight = FontWeight.Bold,
                fontFamily = FontFamily.Serif
            ),
            modifier = Modifier.align(Alignment.Center)
        )
    }
}

@Composable
fun AppLoadingBar(
    progress: Float? = null
) {
    if (progress == null) {
        LinearProgressIndicator(
            modifier = Modifier
                .fillMaxSize()
                .clip(RoundedCornerShape(50.dp)),
            color = Color(0xFF00C6FF),
            trackColor = Color.Transparent
        )
    } else {
        LinearProgressIndicator(
            progress = { progress },
            modifier = Modifier
                .fillMaxSize()
                .clip(RoundedCornerShape(50.dp)),
            color = Color(0xFF00C6FF),
            trackColor = Color.Transparent
        )
    }
}

@Composable
fun VoiceRecording(
    isRecording: Boolean,
    time: String,
    modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier.fillMaxWidth(),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {

        // Custom Siri/AI style pulsating voice visualizer
        AIVoiceVisualizer(isRecording = isRecording)

        Spacer(modifier = Modifier.height(16.dp))

        Text(
            text = time,
            color = Color(0xFF00C6FF),
            fontSize = 28.sp,
            fontWeight = FontWeight.Bold
        )

        Spacer(modifier = Modifier.height(4.dp))

        Text(
            text = if (isRecording) "Recording..." else "Tap to Record",
            color = Color.White,
            fontSize = 18.sp,
            fontWeight = FontWeight.Medium
        )

        Spacer(modifier = Modifier.height(4.dp))

        Text(
            text = if (isRecording) "Tap the microphone to stop"
            else "Tap the microphone to start",
            color = Color.White.copy(alpha = 0.5f),
            fontSize = 14.sp
        )
    }
}

// Highly Engaging Custom AI Voice Visualizer
@Composable
fun AIVoiceVisualizer(isRecording: Boolean) {
    val infiniteTransition = rememberInfiniteTransition(label = "pulse")

    // Ripple 1
    val pulseScale1 by infiniteTransition.animateFloat(
        initialValue = 0.5f,
        targetValue = if (isRecording) 1.8f else 0.5f,
        animationSpec = infiniteRepeatable(
            animation = tween(1500),
            repeatMode = RepeatMode.Restart
        ),
        label = "pulse1"
    )

    val pulseAlpha1 by infiniteTransition.animateFloat(
        initialValue = if (isRecording) 0.6f else 0f,
        targetValue = 0f,
        animationSpec = infiniteRepeatable(
            animation = tween(1500),
            repeatMode = RepeatMode.Restart
        ),
        label = "alpha1"
    )

    // Ripple 2 (Staggered)
    val pulseScale2 by infiniteTransition.animateFloat(
        initialValue = 0.5f,
        targetValue = if (isRecording) 1.8f else 0.5f,
        animationSpec = infiniteRepeatable(
            animation = tween(1500, delayMillis = 500),
            repeatMode = RepeatMode.Restart
        ),
        label = "pulse2"
    )

    val pulseAlpha2 by infiniteTransition.animateFloat(
        initialValue = if (isRecording) 0.6f else 0f,
        targetValue = 0f,
        animationSpec = infiniteRepeatable(
            animation = tween(1500, delayMillis = 500),
            repeatMode = RepeatMode.Restart
        ),
        label = "alpha2"
    )

    // Ripple 3 (Staggered)
    val pulseScale3 by infiniteTransition.animateFloat(
        initialValue = 0.5f,
        targetValue = if (isRecording) 1.8f else 0.5f,
        animationSpec = infiniteRepeatable(
            animation = tween(1500, delayMillis = 1000),
            repeatMode = RepeatMode.Restart
        ),
        label = "pulse3"
    )

    val pulseAlpha3 by infiniteTransition.animateFloat(
        initialValue = if (isRecording) 0.6f else 0f,
        targetValue = 0f,
        animationSpec = infiniteRepeatable(
            animation = tween(1500, delayMillis = 1000),
            repeatMode = RepeatMode.Restart
        ),
        label = "alpha3"
    )

    // Core breathing effect
    val coreScale by infiniteTransition.animateFloat(
        initialValue = 0.9f,
        targetValue = 1.1f,
        animationSpec = infiniteRepeatable(
            animation = tween(1000),
            repeatMode = RepeatMode.Reverse
        ),
        label = "coreScale"
    )


}

@Preview(showBackground = true, showSystemUi = true)
@Composable
fun QuestionScreenPreview() {
    AIMockInterviewTheme {
        QuestionScreenContent(
            role = "Android Developer",
            difficulty = "medium",
            interviewState = InterviewState.Success(
                listOf(
                    QuestionAnswer(
                        question = "What are the key differences between StateFlow and SharedFlow in Kotlin Coroutines?",
                        answer = ""
                    )
                )
            ),
            currentIndex = 0,
            isRecording = false,
            transcript = "",
            finalTranscript = "",
            onStartRecording = {},
            onStopRecording = {},
            onSkip = {},
            onSubmit = {},
            onFinish = {},
            onBackClick = {}
        )
    }
}
