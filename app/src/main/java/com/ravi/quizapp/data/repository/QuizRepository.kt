package com.ravi.quizapp.data.repository

import com.ravi.quizapp.data.api.QuizApiService
import com.ravi.quizapp.model.Question
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

class QuizRepository(private val apiService: QuizApiService) {

    suspend fun fetchQuestions(): Result<List<Question>> = withContext(Dispatchers.IO) {
        try {
            val questions = apiService.getQuestions()
            if (questions.isNotEmpty()) {
                Result.success(questions)
            } else {
                Result.failure(Exception("No questions found"))
            }
        } catch (e: Exception) {
            Result.failure(e)
        }
    }
}

