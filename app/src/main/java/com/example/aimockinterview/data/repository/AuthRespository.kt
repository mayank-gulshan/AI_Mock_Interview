package com.example.aimockinterview.data.repository

// AuthRepository.kt
import  android.util.Log
import com.example.aimockinterview.data.models.*
import com.example.aimockinterview.data.network.TokenManager

class AuthRepository(
    private val authApi: AuthApi,
    private val tokenManager: TokenManager
) {
    suspend fun login(email: String, password: String): Result<AuthResponse> {
        return try {
            val response = authApi.login(LoginRequest(email, password))
            tokenManager.saveTokens(response.accessToken, response.refreshToken)

            Result.success(response)
        } catch (e: Exception) {
            Log.e("LOGIN_ERROR", "Login failed", e)
            Result.failure(e)
        }
    }

    suspend fun register(name: String, email: String, password: String): Result<AuthResponse> {
        return try {
            val response = authApi.register(RegisterRequest(name, email, password))
            tokenManager.saveTokens(response.accessToken, response.refreshToken)

            Result.success(response)
        } catch (e: Exception) {
            Log.e("LOGIN_ERROR", "Login failed", e)
            Result.failure(e)
        }
    }
    fun logout() = tokenManager.clearTokens()
    fun isLoggedIn() = tokenManager.isLoggedIn()
}



