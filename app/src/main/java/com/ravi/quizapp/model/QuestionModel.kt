package com.ravi.quizapp.model

import com.google.gson.annotations.SerializedName

data class Question(
    @SerializedName("id")
    val id: Int,
    @SerializedName("question")
    val question: String,
    @SerializedName("options")
    val options: List<String>,
    @SerializedName("correctOptionIndex")
    val correctOptionIndex: Int
)

data class QuizState(
    val currentQuestionIndex: Int = 0,
    val totalQuestions: Int = 0,
    val correctAnswers: Int = 0,
    val skippedQuestions: Int = 0,
    val currentStreak: Int = 0,
    val longestStreak: Int = 0,
    val isAnswerRevealed: Boolean = false,
    val selectedOptionIndex: Int? = null,
    val isQuizCompleted: Boolean = false
)