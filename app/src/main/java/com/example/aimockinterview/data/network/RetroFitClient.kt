package com.example.aimockinterview.data.network



import com.example.aimockinterview.data.models.AuthApi
import com.example.aimockinterview.data.models.InterviewApi
import okhttp3.OkHttpClient
import okhttp3.logging.HttpLoggingInterceptor
import retrofit2.Retrofit
import retrofit2.converter.gson.GsonConverterFactory

object RetrofitClient {

    // 10.0.2.2 = emulator me localhost ka alias
    // Real device pe apna PC ka local IP daal (e.g. 192.168.1.5:8080)
    private const val BASE_URL = "https://aimockinterviewbackend-production-6011.up.railway.app/"
    fun buildAuthApi(): AuthApi {
        val client = OkHttpClient.Builder()
            .addInterceptor(HttpLoggingInterceptor().apply {
                level = HttpLoggingInterceptor.Level.BODY
            })
            .build()

        return Retrofit.Builder()
            .baseUrl(BASE_URL)
            .client(client)
            .addConverterFactory(GsonConverterFactory.create())
            .build()
            .create(AuthApi::class.java)
    }

    fun buildInterviewApi(tokenManager: TokenManager): InterviewApi {
        val authApi = buildAuthApi()

        val client = OkHttpClient.Builder()
            .addInterceptor(AuthInterceptor(tokenManager))
            .authenticator(TokenAuthenticator(tokenManager, authApi))
            .addInterceptor(HttpLoggingInterceptor().apply {
                level = HttpLoggingInterceptor.Level.BODY
            })
            .build()

        return Retrofit.Builder()
            .baseUrl(BASE_URL)
            .client(client)
            .addConverterFactory(GsonConverterFactory.create())
            .build()
            .create(InterviewApi::class.java)
    }
}