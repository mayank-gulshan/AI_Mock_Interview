package com.example.aimockinterview.data.models

// AuthModels.kt

data class LoginRequest(val email: String, val password: String)
data class RegisterRequest(val name: String, val email: String, val password: String)
data class RefreshRequest(val refreshToken: String)
data class AuthResponse(
    val accessToken: String,
    val refreshToken: String,
    val name: String? = null  // agar backend bhejta hai to
)

data class ErrorResponse(val message: String)

// InterviewModels.kt
data class QuestionAnswer(
    val question: String,
    val answer: String
)

// ResultModels.kt

data class QuestionResult(
    val question: String,
    val correctAnswer: String,
    val userAnswer: String,
    val score: Int,
    val feedback: String = "" // NEW — Gemini's feedback text
)
data class EvaluationRequest(
    val question: String,
    val answer: String,
    val role: String,
    val difficulty: String
)

data class EvaluationResponse(
    val score: Int,
    val feedback: String,
    val idealAnswerSummary: String
)
sealed class EvaluationState {
    object Idle : EvaluationState()
    object Loading : EvaluationState()
    data class Success(val evaluations: List<QuestionEvaluation>) : EvaluationState()
    data class Error(val message: String) : EvaluationState()
}
data class QuestionEvaluation(
    val question: String,
    val answer: String,
    val score: Int,
    val feedback: String,
    val idealAnswerSummary: String
)