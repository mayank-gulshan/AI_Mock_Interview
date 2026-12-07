package com.example.aimockinterview.data.repository


import com.example.aimockinterview.data.models.EvaluationRequest
import com.example.aimockinterview.data.models.EvaluationResponse
import com.example.aimockinterview.data.models.InterviewApi
import com.example.aimockinterview.data.models.QuestionAnswer

class InterviewRepository(private val interviewApi: InterviewApi) {

    suspend fun getQuestions(role: String, difficulty: String): Result<List<QuestionAnswer>> {
        return try {
            val questions = interviewApi.getQuestions(role, difficulty)
            if (questions.isEmpty()) {
                Result.failure(Exception("No questions received from server"))
            } else {
                Result.success(questions)
            }
        } catch (e: retrofit2.HttpException) {
            val errorMsg = when (e.code()) {
                401 -> "Session expired, please login again"
                500 -> "Server error, try again later"
                else -> "HTTP error: ${e.code()}"
            }
            Result.failure(Exception(errorMsg))
        } catch (e: java.net.SocketTimeoutException) {
            Result.failure(Exception("Request timed out, check your connection"))
        } catch (e: java.io.IOException) {
            Result.failure(Exception("No internet connection"))
        } catch (e: Exception) {
            Result.failure(Exception(e.message ?: "Unknown error"))
        }
    }
    suspend fun evaluateAnswer(request: EvaluationRequest): Result<EvaluationResponse> {
        return try {
            val response = interviewApi.evaluateAnswer(request)
            if (response.isSuccessful && response.body() != null) {
                Result.success(response.body()!!)
            } else {
                Result.failure(Exception("Evaluation failed: ${response.code()}"))
            }
        } catch (e: Exception) {
            Result.failure(e)
        }
    }
}