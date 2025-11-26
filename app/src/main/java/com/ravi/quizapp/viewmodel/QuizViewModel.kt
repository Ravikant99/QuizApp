package com.ravi.quizapp.viewmodel

import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.ravi.quizapp.data.repository.QuizRepository
import com.ravi.quizapp.model.Question
import com.ravi.quizapp.model.QuizState
import kotlinx.coroutines.launch

class QuizViewModel(private val repository: QuizRepository) : ViewModel() {

    private val _questions = MutableLiveData<List<Question>>()
    val questions: LiveData<List<Question>> = _questions

    private val _quizState = MutableLiveData<QuizState>()
    val quizState: LiveData<QuizState> = _quizState

    private val _loadingState = MutableLiveData<Boolean>()
    val loadingState: LiveData<Boolean> = _loadingState

    private val _errorState = MutableLiveData<String?>()
    val errorState: LiveData<String?> = _errorState

    init {
        fetchQuestions()
    }

    private fun fetchQuestions() {
        _loadingState.value = true
        viewModelScope.launch {
            repository.fetchQuestions()
                .onSuccess { questionList ->
                    _questions.value = questionList
                    _quizState.value = QuizState(
                        currentQuestionIndex = 0,
                        totalQuestions = questionList.size,
                        correctAnswers = 0,
                        skippedQuestions = 0,
                        currentStreak = 0,
                        longestStreak = 0,
                        isAnswerRevealed = false,
                        selectedOptionIndex = null,
                        isQuizCompleted = false
                    )
                    _loadingState.value = false
                }
                .onFailure { exception ->
                    _errorState.value = exception.message ?: "Unknown error occurred"
                    _loadingState.value = false
                }
        }
    }

    fun getCurrentQuestion(): Question? {
        val currentIndex = _quizState.value?.currentQuestionIndex ?: 0
        return _questions.value?.getOrNull(currentIndex)
    }

    fun selectOption(optionIndex: Int) {
        val currentState = _quizState.value ?: return
        if (currentState.isAnswerRevealed) return

        val currentQuestion = getCurrentQuestion() ?: return
        val isCorrect = optionIndex == currentQuestion.correctOptionIndex

        var newStreak = currentState.currentStreak
        var newCorrectAnswers = currentState.correctAnswers

        if (isCorrect) {
            newStreak++
            newCorrectAnswers++
        } else {
            newStreak = 0
        }

        val newLongestStreak = maxOf(currentState.longestStreak, newStreak)

        _quizState.value = currentState.copy(
            isAnswerRevealed = true,
            selectedOptionIndex = optionIndex,
            correctAnswers = newCorrectAnswers,
            currentStreak = newStreak,
            longestStreak = newLongestStreak
        )
    }

    fun moveToNextQuestion() {
        val currentState = _quizState.value ?: return
        val nextIndex = currentState.currentQuestionIndex + 1

        if (nextIndex >= currentState.totalQuestions) {
            _quizState.value = currentState.copy(isQuizCompleted = true)
        } else {
            _quizState.value = currentState.copy(
                currentQuestionIndex = nextIndex,
                isAnswerRevealed = false,
                selectedOptionIndex = null
            )
        }
    }

    fun skipQuestion() {
        val currentState = _quizState.value ?: return
        val newSkippedCount = currentState.skippedQuestions + 1
        val nextIndex = currentState.currentQuestionIndex + 1

        // Reset streak on skip
        val newStreak = 0

        if (nextIndex >= currentState.totalQuestions) {
            _quizState.value = currentState.copy(
                skippedQuestions = newSkippedCount,
                currentStreak = newStreak,
                isQuizCompleted = true
            )
        } else {
            _quizState.value = currentState.copy(
                currentQuestionIndex = nextIndex,
                skippedQuestions = newSkippedCount,
                currentStreak = newStreak,
                isAnswerRevealed = false,
                selectedOptionIndex = null
            )
        }
    }

    fun restartQuiz() {
        _quizState.value = QuizState(
            currentQuestionIndex = 0,
            totalQuestions = _questions.value?.size ?: 0,
            correctAnswers = 0,
            skippedQuestions = 0,
            currentStreak = 0,
            longestStreak = 0,
            isAnswerRevealed = false,
            selectedOptionIndex = null,
            isQuizCompleted = false
        )
    }

    fun retryFetchQuestions() {
        _errorState.value = null
        fetchQuestions()
    }
}

