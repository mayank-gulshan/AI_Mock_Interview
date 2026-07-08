package com.example.aimockinterview.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.aimockinterview.data.models.EvaluationRequest
import com.example.aimockinterview.data.models.QuestionAnswer
import com.example.aimockinterview.data.models.QuestionResult
import com.example.aimockinterview.data.repository.InterviewRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

// ─── UI State ────────────────────────────────────────────────────────────────

sealed class InterviewState {
    object Idle : InterviewState()
    object Loading : InterviewState()
    data class Success(val questions: List<QuestionAnswer>) : InterviewState()
    data class Error(val message: String) : InterviewState()
}

sealed class EvaluationState {
    object Idle : EvaluationState()
    object Loading : EvaluationState()
    object Success : EvaluationState()
    data class Error(val message: String) : EvaluationState()
}

// ─── ViewModel ───────────────────────────────────────────────────────────────

class InterviewViewModel(
    private val repository: InterviewRepository
) : ViewModel() {

    // ── Interview state ──────────────────────────────────────────────────────

    private val _state = MutableStateFlow<InterviewState>(InterviewState.Idle)
    val state: StateFlow<InterviewState> = _state.asStateFlow()

    // ── Question navigation ──────────────────────────────────────────────────

    private val _currentIndex = MutableStateFlow(0)
    val currentIndex: StateFlow<Int> = _currentIndex.asStateFlow()

    // ── Speech / transcript state ────────────────────────────────────────────

    private val _isRecording = MutableStateFlow(false)
    val isRecording: StateFlow<Boolean> = _isRecording.asStateFlow()

    private val _currentTranscript = MutableStateFlow("")
    val currentTranscript: StateFlow<String> = _currentTranscript.asStateFlow()

    private val _finalTranscript = MutableStateFlow("")
    val finalTranscript: StateFlow<String> = _finalTranscript.asStateFlow()

    // ── Evaluation state (Gemini) ────────────────────────────────────────────

    private val _evaluationState = MutableStateFlow<EvaluationState>(EvaluationState.Idle)
    val evaluationState: StateFlow<EvaluationState> = _evaluationState.asStateFlow()

    // ── Results storage ──────────────────────────────────────────────────────

    private val _results = mutableListOf<QuestionResult>()
    val results: List<QuestionResult> get() = _results.toList()

    // Raw (question, userAnswer) pairs collected during the interview,
    // evaluated later in one batch on the Result screen.
    private val pendingAnswers = mutableListOf<Pair<QuestionAnswer, String>>()

    private val userAnswers = mutableMapOf<Int, String>()

    // Needed to build EvaluationRequest later
    private var currentRole: String = ""
    private var currentDifficulty: String = ""

    // ─────────────────────────────────────────────────────────────────────────
    // Public API
    // ─────────────────────────────────────────────────────────────────────────

    fun loadQuestions(role: String, difficulty: String) {
        currentRole = role
        currentDifficulty = difficulty

        if (_state.value is InterviewState.Success) return

        viewModelScope.launch {
            _state.value = InterviewState.Loading
            val result = repository.getQuestions(role, difficulty)
            _state.value = if (result.isSuccess) {
                InterviewState.Success(result.getOrNull() ?: emptyList())
            } else {
                InterviewState.Error(result.exceptionOrNull()?.message ?: "Failed to load questions")
            }
        }
    }

    fun retryLoad(role: String, difficulty: String) {
        _state.value = InterviewState.Idle
        loadQuestions(role, difficulty)
    }

    // ─── Speech callbacks ────────────────────────────────────────────────────

    fun onRecordingStart() {
        _isRecording.value = true
        _currentTranscript.value = ""
    }

    fun updateTranscript(text: String) {
        _finalTranscript.value = text
    }

    fun onPartialTranscript(text: String) {
        _currentTranscript.value = text
    }

    fun onRecordingResult(text: String) {
        _isRecording.value = false
        _finalTranscript.value = text
        _currentTranscript.value = text
    }

    fun onRecordingError(error: String) {
        _isRecording.value = false
        _currentTranscript.value = ""
    }

    // ─── Answer submission (collect only — no scoring yet) ──────────────────

    fun submitCurrentAnswer(question: QuestionAnswer) {
        val answer = _finalTranscript.value.trim()
        collectAnswer(question, answer)
        clearTranscripts()
    }

    fun skipQuestion(question: QuestionAnswer) {
        collectAnswer(question, "Skipped")
        clearTranscripts()
    }

    fun nextQuestion() {
        _currentIndex.value++
    }

    fun isLastQuestion(questions: List<QuestionAnswer>): Boolean {
        if (questions.isEmpty()) return true
        return _currentIndex.value >= questions.size - 1
    }

        private fun collectAnswer(question: QuestionAnswer, userAnswer: String) {
        val index = _currentIndex.value
        userAnswers[index] = userAnswer
        pendingAnswers.add(question to userAnswer)
    }

    // ─── Gemini-based batch evaluation ───────────────────────────────────────

    /**
     * Call this on the Result screen (e.g. inside LaunchedEffect(Unit)).
     * Evaluates every collected answer against Gemini one by one and
     * populates _results. Falls back to keyword scoring per-question
     * if that specific Gemini call fails, so one bad call doesn't
     * wipe out the whole result screen.
     */
    fun evaluateAllAnswers() {
        if (_evaluationState.value == EvaluationState.Loading) return
        if (_results.isNotEmpty()) {
            _evaluationState.value = EvaluationState.Success
            return
        }

        viewModelScope.launch {
            _evaluationState.value = EvaluationState.Loading
            _results.clear()

            for ((question, userAnswer) in pendingAnswers) {
                if (userAnswer == "Skipped") {
                    _results.add(
                        QuestionResult(
                            question = question.question,
                            correctAnswer = question.answer,
                            userAnswer = userAnswer,
                            score = 0,
                            feedback = "Question skipped."
                        )
                    )
                    continue
                }

                val request = EvaluationRequest(
                    question = question.question,
                    answer = userAnswer,
                    role = currentRole,
                    difficulty = currentDifficulty
                )

                val evalResult = repository.evaluateAnswer(request)

                if (evalResult.isSuccess) {
                    val eval = evalResult.getOrNull()!!
                    _results.add(
                        QuestionResult(
                            question = question.question,
                            correctAnswer = question.answer,
                            userAnswer = userAnswer,
                            score = eval.score, // 0–100 scale from Gemini
                            feedback = eval.feedback
                        )
                    )
                } else {
                    // Fallback: local keyword scoring, scaled to 0–100
                    // so it stays consistent with Gemini's scale.
                    val fallbackScore = calculateScore(userAnswer, question.answer) * 10
                    _results.add(
                        QuestionResult(
                            question = question.question,
                            correctAnswer = question.answer,
                            userAnswer = userAnswer,
                            score = fallbackScore,
                            feedback = "Could not reach evaluator — score estimated locally."
                        )
                    )
                }
            }

            _evaluationState.value = EvaluationState.Success
        }
    }

    // ─── Result helpers ──────────────────────────────────────────────────────

    fun averageScore(): Double {
        if (_results.isEmpty()) return 0.0
        return _results.map { it.score }.average()
    }

    fun totalScore(): Int = _results.sumOf { it.score }

    // Gemini scores are 0–100 per question now, not 0–10
    fun maxPossibleScore(): Int = _results.size * 100

    fun resetSession() {
        _state.value = InterviewState.Idle
        _evaluationState.value = EvaluationState.Idle
        _currentIndex.value = 0
        _results.clear()
        pendingAnswers.clear()
        userAnswers.clear()
        clearTranscripts()
    }

    // ─────────────────────────────────────────────────────────────────────────
    // Private helpers
    // ─────────────────────────────────────────────────────────────────────────

    private fun clearTranscripts() {
        _finalTranscript.value = ""
        _currentTranscript.value = ""
    }

    /**
     * Kept as a fallback only — used when the Gemini evaluation call fails,
     * so the user still gets a rough score instead of the app breaking.
     * Returns 0–10, caller scales it to match Gemini's 0–100 range.
     */
    private fun calculateScore(userAnswer: String, correctAnswer: String): Int {
        if (userAnswer.isBlank()) return 0

        val stopWords = setOf(
            "the", "and", "that", "this", "with", "from",
            "have", "will", "which", "they", "their"
        )

        val correctWords = correctAnswer
            .lowercase()
            .split(Regex("\\W+"))
            .filter { it.length > 4 && it !in stopWords }
            .toSet()

        if (correctWords.isEmpty()) return 5

        val userWords = userAnswer
            .lowercase()
            .split(Regex("\\W+"))
            .toSet()

        val matched = correctWords.intersect(userWords).size
        val percentage = matched.toDouble() / correctWords.size

        return (percentage * 10).toInt().coerceIn(1, 10)
    }
}