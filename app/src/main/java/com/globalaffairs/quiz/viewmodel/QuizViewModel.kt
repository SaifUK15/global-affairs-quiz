package com.globalaffairs.quiz.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.globalaffairs.quiz.data.Category
import com.globalaffairs.quiz.data.Question
import com.globalaffairs.quiz.data.QuizRepository
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

data class QuizUiState(
    val currentQuestionIndex: Int = 0,
    val questions: List<Question> = emptyList(),
    val filteredQuestions: List<Question> = emptyList(),
    val userAnswers: Map<Int, Int> = emptyMap(), // QuestionId -> OptionIndex
    val markedQuestions: Set<Int> = emptySet(), // QuestionIds
    val timerSeconds: Long = 90 * 60, // 90 minutes
    val isQuizSubmitted: Boolean = false,
    val currentCategory: Category = Category.ALL,
    val score: Int = 0,
    val correctCount: Int = 0,
    val incorrectCount: Int = 0,
    val unansweredCount: Int = 0,
    val isTimerRunning: Boolean = false
)

class QuizViewModel(private val repository: QuizRepository = QuizRepository()) : ViewModel() {

    private val _uiState = MutableStateFlow(QuizUiState())
    val uiState: StateFlow<QuizUiState> = _uiState.asStateFlow()

    private var timerJob: Job? = null
    private var allQuestions: List<Question> = emptyList()

    init {
        loadQuestions()
    }

    private fun loadQuestions() {
        allQuestions = repository.getAllQuestions()
        _uiState.update { 
            it.copy(
                questions = allQuestions,
                filteredQuestions = allQuestions
            )
        }
    }

    fun startQuiz() {
        _uiState.update {
            QuizUiState(
                questions = allQuestions,
                filteredQuestions = allQuestions,
                isTimerRunning = true,
                timerSeconds = 90 * 60
            )
        }
        startTimer()
    }

    private fun startTimer() {
        timerJob?.cancel()
        timerJob = viewModelScope.launch {
            while (_uiState.value.timerSeconds > 0 && _uiState.value.isTimerRunning) {
                delay(1000)
                _uiState.update { it.copy(timerSeconds = it.timerSeconds - 1) }
            }
            if (_uiState.value.timerSeconds <= 0) {
                submitQuiz()
            }
        }
    }

    fun selectOption(questionId: Int, optionIndex: Int) {
        if (_uiState.value.isQuizSubmitted) return
        
        _uiState.update { state ->
            val newAnswers = state.userAnswers.toMutableMap()
            // Toggle if already selected? No, radio button behavior usually
            newAnswers[questionId] = optionIndex
            state.copy(userAnswers = newAnswers)
        }
    }
    
    fun clearResponse(questionId: Int) {
        if (_uiState.value.isQuizSubmitted) return
        
        _uiState.update { state ->
            val newAnswers = state.userAnswers.toMutableMap()
            newAnswers.remove(questionId)
            state.copy(userAnswers = newAnswers)
        }
    }

    fun toggleMarkForReview(questionId: Int) {
        _uiState.update { state ->
            val newMarked = state.markedQuestions.toMutableSet()
            if (newMarked.contains(questionId)) {
                newMarked.remove(questionId)
            } else {
                newMarked.add(questionId)
            }
            state.copy(markedQuestions = newMarked)
        }
    }

    fun nextQuestion() {
        val currentIndex = _uiState.value.currentQuestionIndex
        val maxIndex = _uiState.value.filteredQuestions.size - 1
        if (currentIndex < maxIndex) {
            _uiState.update { it.copy(currentQuestionIndex = currentIndex + 1) }
        }
    }

    fun previousQuestion() {
        val currentIndex = _uiState.value.currentQuestionIndex
        if (currentIndex > 0) {
            _uiState.update { it.copy(currentQuestionIndex = currentIndex - 1) }
        }
    }
    
    fun jumpToQuestion(index: Int) {
        if (index in _uiState.value.filteredQuestions.indices) {
            _uiState.update { it.copy(currentQuestionIndex = index) }
        }
    }

    fun filterByCategory(category: Category) {
        val filtered = repository.getQuestionsByCategory(category.id)
        _uiState.update { 
            it.copy(
                currentCategory = category,
                filteredQuestions = filtered,
                currentQuestionIndex = 0 // Reset to first question of category
            )
        }
    }

    fun submitQuiz() {
        timerJob?.cancel()
        calculateResults()
        _uiState.update { it.copy(isQuizSubmitted = true, isTimerRunning = false) }
    }

    private fun calculateResults() {
        var correct = 0
        var incorrect = 0
        var unanswered = 0
        
        val answers = _uiState.value.userAnswers
        
        // Calculate based on ALL questions, not just filtered
        allQuestions.forEach { question ->
            val userAnswer = answers[question.id]
            if (userAnswer == null) {
                unanswered++
            } else if (userAnswer == question.correct) {
                correct++
            } else {
                incorrect++
            }
        }
        
        _uiState.update {
            it.copy(
                score = correct,
                correctCount = correct,
                incorrectCount = incorrect,
                unansweredCount = unanswered
            )
        }
    }
    
    fun retakeQuiz() {
        startQuiz()
    }
}
