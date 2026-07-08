package com.example.aimockinterview.data

data class Questions(
    val questions: List<Question>
)

data class Question(
    val id: Int,
    val text: String,
    val category: String,
    val correctAnswer: String
)


data class QuestionResult(
    val question: String,
    val correctAnswer: String,
    val userAnswer: String,
    val score: Int  // 0–10
)