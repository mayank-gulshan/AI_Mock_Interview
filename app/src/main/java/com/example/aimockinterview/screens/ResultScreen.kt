package com.example.aimockinterview.screens

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.aimockinterview.data.models.QuestionResult
import com.example.aimockinterview.viewmodel.EvaluationState
import com.example.aimockinterview.viewmodel.InterviewViewModel

@Composable
fun ResultScreen(
    interviewViewModel: InterviewViewModel,
    onHomeClick: () -> Unit
) {
    val evaluationState by interviewViewModel.evaluationState.collectAsState()

    // Trigger Gemini evaluation the moment this screen appears
    LaunchedEffect(Unit) {
        interviewViewModel.evaluateAllAnswers()
    }

    // Professional Code-Based Background Box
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

        when (evaluationState) {
            is EvaluationState.Idle, is EvaluationState.Loading -> {
                Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        CircularProgressIndicator(color = Color(0xFF00C6FF)) // Updated color
                        Spacer(modifier = Modifier.height(16.dp))
                        Text(
                            text = "Evaluating your answers...",
                            color = Color.White.copy(alpha = 0.8f),
                            fontSize = 16.sp
                        )
                    }
                }
            }

            is EvaluationState.Error -> {
                val message = (evaluationState as EvaluationState.Error).message
                Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        Text("Something went wrong", color = Color.White, fontSize = 20.sp, fontWeight = FontWeight.Bold)
                        Spacer(modifier = Modifier.height(8.dp))
                        Text(message, color = Color.White.copy(alpha = 0.6f), fontSize = 15.sp)
                        Spacer(modifier = Modifier.height(24.dp))
                        Button(
                            onClick = { interviewViewModel.evaluateAllAnswers() },
                            colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF0072FF)),
                            shape = RoundedCornerShape(12.dp)
                        ) {
                            Text("Retry", fontWeight = FontWeight.Bold)
                        }
                    }
                }
            }

            is EvaluationState.Success -> {
                val results = interviewViewModel.results
                val averageScore = interviewViewModel.averageScore() // 0–100 scale

                LazyColumn(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(horizontal = 24.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    item {
                        Spacer(modifier = Modifier.height(60.dp))
                        Text(
                            text = "Interview",
                            color = Color.White,
                            fontSize = 42.sp,
                            fontWeight = FontWeight.ExtraBold,
                            fontFamily = FontFamily.Serif
                        )
                        Text(
                            text = "Results",
                            style = TextStyle(
                                brush = Brush.horizontalGradient(
                                    colors = listOf(Color(0xFF00C6FF), Color(0xFF0072FF))
                                ),
                                fontSize = 36.sp,
                                fontWeight = FontWeight.Black,
                                letterSpacing = 1.sp
                            )
                        )
                        Spacer(modifier = Modifier.height(32.dp))

                        // Score circle - Glassmorphism style
                        Box(
                            modifier = Modifier
                                .size(160.dp)
                                .clip(RoundedCornerShape(80.dp))
                                .background(Color.White.copy(alpha = 0.05f))
                                .border(
                                    width = 3.dp,
                                    brush = Brush.linearGradient(listOf(Color(0xFF00C6FF), Color(0xFF0072FF))),
                                    shape = RoundedCornerShape(80.dp)
                                ),
                            contentAlignment = Alignment.Center
                        ) {
                            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                Text(
                                    text = "${averageScore.toInt()}/100",
                                    color = Color.White,
                                    fontSize = 32.sp,
                                    fontWeight = FontWeight.ExtraBold
                                )
                                Spacer(modifier = Modifier.height(4.dp))
                                Text(
                                    text = scoreLabel(averageScore),
                                    color = scoreColor(averageScore.toInt()),
                                    fontSize = 16.sp,
                                    fontWeight = FontWeight.Medium
                                )
                            }
                        }
                        Spacer(modifier = Modifier.height(40.dp))
                        Text(
                            text = "Question Breakdown",
                            color = Color.White,
                            fontSize = 22.sp,
                            fontWeight = FontWeight.Bold
                        )
                        Spacer(modifier = Modifier.height(16.dp))
                    }

                    itemsIndexed(results) { index, result ->
                        ResultCard(index = index + 1, result = result)
                        Spacer(modifier = Modifier.height(16.dp))
                    }

                    item {
                        Spacer(modifier = Modifier.height(24.dp))
                        // Gradient Back to Home Button
                        Button(
                            onClick = onHomeClick,
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(56.dp)
                                .shadow(12.dp, RoundedCornerShape(16.dp), spotColor = Color(0xFF00C6FF)),
                            shape = RoundedCornerShape(16.dp),
                            contentPadding = PaddingValues(),
                            colors = ButtonDefaults.buttonColors(containerColor = Color.Transparent)
                        ) {
                            Box(
                                modifier = Modifier
                                    .fillMaxSize()
                                    .background(
                                        brush = Brush.horizontalGradient(
                                            colors = listOf(Color(0xFF00C6FF), Color(0xFF0072FF))
                                        ),
                                        shape = RoundedCornerShape(16.dp)
                                    ),
                                contentAlignment = Alignment.Center
                            ) {
                                Text(
                                    text = "Back to Home",
                                    color = Color.White,
                                    fontSize = 17.sp,
                                    fontWeight = FontWeight.Bold,
                                    letterSpacing = 0.5.sp
                                )
                            }
                        }
                        Spacer(modifier = Modifier.height(40.dp))
                    }
                }
            }
        }
    }
}

@Composable
fun ResultCard(index: Int, result: QuestionResult) {
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(20.dp))
            .background(Color.White.copy(alpha = 0.05f))
            .border(1.dp, Color.White.copy(alpha = 0.15f), RoundedCornerShape(20.dp))
            .padding(20.dp)
    ) {
        Column(
            modifier = Modifier.fillMaxWidth()
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "Q$index",
                    color = Color(0xFF00C6FF),
                    fontWeight = FontWeight.ExtraBold,
                    fontSize = 18.sp
                )
                Text(
                    text = "${result.score}/100",
                    color = scoreColor(result.score),
                    fontWeight = FontWeight.Bold,
                    fontSize = 16.sp
                )
            }
            Spacer(modifier = Modifier.height(12.dp))
            Text(
                text = result.question,
                color = Color.White,
                fontSize = 15.sp,
                fontWeight = FontWeight.SemiBold,
                lineHeight = 22.sp
            )

            Spacer(modifier = Modifier.height(16.dp))
            Text("Your answer:", color = Color.White.copy(alpha = 0.5f), fontSize = 13.sp)
            Spacer(modifier = Modifier.height(4.dp))
            Text(
                text = result.userAnswer.ifBlank { "No answer given" },
                color = Color.White.copy(alpha = 0.85f),
                fontSize = 14.sp,
                lineHeight = 20.sp
            )

            if (result.feedback.isNotBlank()) {
                Spacer(modifier = Modifier.height(16.dp))
                Text("Feedback:", color = Color.White.copy(alpha = 0.5f), fontSize = 13.sp)
                Spacer(modifier = Modifier.height(4.dp))
                Text(
                    text = result.feedback,
                    color = Color(0xFFFCAF45), // Kept feedback orange for emphasis
                    fontSize = 14.sp,
                    lineHeight = 20.sp
                )
            }

            Spacer(modifier = Modifier.height(16.dp))
            Text("Ideal Answer:", color = Color.White.copy(alpha = 0.5f), fontSize = 13.sp)
            Spacer(modifier = Modifier.height(4.dp))
            Text(
                text = result.correctAnswer,
                color = Color(0xFF00E676), // Bright vibrant green for the ideal answer
                fontSize = 14.sp,
                lineHeight = 20.sp
            )
        }
    }
}

private fun scoreLabel(score: Double) = when {
    score >= 80 -> "Excellent!"
    score >= 60 -> "Good"
    score >= 40 -> "Average"
    else -> "Needs Work"
}

private fun scoreColor(score: Int) = when {
    score >= 80 -> Color(0xFF00E676) // Modern vibrant green
    score >= 50 -> Color(0xFFFCAF45) // Modern orange/yellow
    else -> Color(0xFFFF5252) // Modern vibrant red
}