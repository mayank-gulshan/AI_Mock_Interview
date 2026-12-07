package com.example.aimockinterview.data.models

import retrofit2.Response
import retrofit2.http.Body
import retrofit2.http.GET
import retrofit2.http.POST
import retrofit2.http.Query



interface InterviewApi {
    @GET("api/interview/questions")
    suspend fun getQuestions(
        @Query("role") role: String,
        @Query("difficulty") difficulty: String
    ): List<QuestionAnswer>

    @POST("api/interview/evaluate")
    suspend fun evaluateAnswer(@Body request: EvaluationRequest): Response<EvaluationResponse>
}
