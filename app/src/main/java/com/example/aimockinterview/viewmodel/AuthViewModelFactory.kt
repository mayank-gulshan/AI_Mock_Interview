package com.example.aimockinterview.viewmodel

// AuthViewModelFactory.kt

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import com.example.aimockinterview.data.repository.AuthRepository
import com.example.aimockinterview.data.repository.InterviewRepository

class AuthViewModelFactory(private val repo: AuthRepository) : ViewModelProvider.Factory {
    override fun <T : ViewModel> create(modelClass: Class<T>): T {
        @Suppress("UNCHECKED_CAST")
        return AuthViewModel(repo) as T
    }
}

// InterviewViewModelFactory.kt
class InterviewViewModelFactory(private val repo: InterviewRepository) : ViewModelProvider.Factory {
    override fun <T : ViewModel> create(modelClass: Class<T>): T {
        @Suppress("UNCHECKED_CAST")
        return InterviewViewModel(repo) as T
    }
}