package com.ravi.quizapp.data.api

import com.ravi.quizapp.model.Question
import retrofit2.http.GET

interface QuizApiService {
    @GET("dr-samrat/53846277a8fcb034e482906ccc0d12b2/raw")
    suspend fun getQuestions(): List<Question>
}

