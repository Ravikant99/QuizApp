package com.ravi.quizapp.ui

import android.os.Bundle
import android.os.Handler
import android.os.Looper
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.view.animation.AnimationUtils
import androidx.core.content.ContextCompat
import androidx.fragment.app.Fragment
import androidx.fragment.app.viewModels
import androidx.navigation.fragment.findNavController
import com.google.android.material.button.MaterialButton
import com.ravi.quizapp.R
import com.ravi.quizapp.data.api.RetrofitClient
import com.ravi.quizapp.data.repository.QuizRepository
import com.ravi.quizapp.databinding.FragmentQuizBinding
import com.ravi.quizapp.model.Question
import com.ravi.quizapp.viewmodel.QuizViewModel
import com.ravi.quizapp.viewmodel.QuizViewModelFactory

class QuizFragment : Fragment() {

    private var _binding: FragmentQuizBinding? = null
    private val binding get() = _binding!!
    
    private val viewModel: QuizViewModel by viewModels {
        QuizViewModelFactory(QuizRepository(RetrofitClient.apiService))
    }
    
    private val handler = Handler(Looper.getMainLooper())
    private var autoSkipTimerRunnable: Runnable? = null
    private var currentQuestionIndex = -1  // Track current question index

    companion object {
        private const val AUTO_SKIP_TIMER_DELAY = 2000L // 2 seconds
    }

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        _binding = FragmentQuizBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        
        setupObservers()
        setupClickListeners()
    }

    private fun setupObservers() {
        viewModel.loadingState.observe(viewLifecycleOwner) { isLoading ->
            binding.loadingContainer.visibility = if (isLoading) View.VISIBLE else View.GONE
        }

        viewModel.errorState.observe(viewLifecycleOwner) { error ->
            if (error != null) {
                binding.errorContainer.visibility = View.VISIBLE
                binding.tvError.text = error
            } else {
                binding.errorContainer.visibility = View.GONE
            }
        }

        viewModel.quizState.observe(viewLifecycleOwner) { state ->
            state?.let {
                if (it.isQuizCompleted) {
                    navigateToResults()
                } else {
                    val isNewQuestion = it.currentQuestionIndex != currentQuestionIndex
                    currentQuestionIndex = it.currentQuestionIndex
                    
                    updateUI(it.currentQuestionIndex, isNewQuestion)
                    updateProgress(it.currentQuestionIndex, it.totalQuestions)
                    updateStreakBadge(it.currentStreak)
                }
            }
        }
    }

    private fun setupClickListeners() {
        binding.btnSkip.setOnClickListener {
            cancelAutoSkipTimer()
            viewModel.skipQuestion()
        }

        binding.btnRetry.setOnClickListener {
            viewModel.retryFetchQuestions()
        }
    }

    private fun updateUI(questionIndex: Int, isNewQuestion: Boolean = true) {
        val question = viewModel.getCurrentQuestion() ?: return
        val state = viewModel.quizState.value ?: return

        // Update question number
        binding.tvQuestionNumber.text = getString(
            R.string.question_number,
            questionIndex + 1,
            state.totalQuestions
        )

        // Update question text
        binding.tvQuestion.text = question.question
        
        // Only animate question card when loading NEW question
        if (isNewQuestion) {
            animateView(binding.questionCard)
        }

        // Create option buttons (with animation only for new questions)
        createOptionButtons(question, state.isAnswerRevealed, state.selectedOptionIndex, shouldAnimate = isNewQuestion)
    }

    private fun createOptionButtons(
        question: Question,
        isAnswerRevealed: Boolean,
        selectedOptionIndex: Int?,
        shouldAnimate: Boolean = true
    ) {
        binding.optionsContainer.removeAllViews()

        question.options.forEachIndexed { index, option ->
            val optionButton = layoutInflater.inflate(
                R.layout.item_option_button,
                binding.optionsContainer,
                false
            ) as MaterialButton

            optionButton.text = option
            optionButton.tag = index

            // Set background based on state
            when {
                isAnswerRevealed && index == question.correctOptionIndex -> {
                    optionButton.setBackgroundResource(R.drawable.option_correct_background)
                    optionButton.setTextColor(ContextCompat.getColor(requireContext(), R.color.quiz_correct))
                    optionButton.isEnabled = false
                }
                isAnswerRevealed && index == selectedOptionIndex && index != question.correctOptionIndex -> {
                    optionButton.setBackgroundResource(R.drawable.option_wrong_background)
                    optionButton.setTextColor(ContextCompat.getColor(requireContext(), R.color.quiz_wrong))
                    optionButton.isEnabled = false
                }
                isAnswerRevealed -> {
                    optionButton.setBackgroundResource(R.drawable.option_default_background)
                    optionButton.setTextColor(ContextCompat.getColor(requireContext(), R.color.quiz_text_secondary))
                    optionButton.isEnabled = false
                }
                else -> {
                    optionButton.setBackgroundResource(R.drawable.option_default_background)
                    optionButton.setTextColor(ContextCompat.getColor(requireContext(), R.color.quiz_text_primary))
                    optionButton.isEnabled = true
                }
            }

            optionButton.setOnClickListener {
                onOptionSelected(index)
            }

            binding.optionsContainer.addView(optionButton)

            // Only animate option buttons when loading new question
            if (shouldAnimate && !isAnswerRevealed) {
                val animation = AnimationUtils.loadAnimation(requireContext(), R.anim.slide_in_bottom)
                animation.startOffset = index * 100L
                optionButton.startAnimation(animation)
            }
        }
    }

    private fun onOptionSelected(optionIndex: Int) {
        viewModel.selectOption(optionIndex)
        
        // Recreate buttons to show correct/wrong state WITHOUT animation
        val question = viewModel.getCurrentQuestion() ?: return
        val state = viewModel.quizState.value ?: return
        createOptionButtons(question, state.isAnswerRevealed, state.selectedOptionIndex, shouldAnimate = false)

        // Animate streak badge if streak >= 3
        if (state.currentStreak >= 3) {
            animateStreakBadge()
        }

        // Schedule auto-advance
        scheduleTimer()
    }

    private fun scheduleTimer() {
        cancelAutoSkipTimer()
        autoSkipTimerRunnable = Runnable {
            viewModel.moveToNextQuestion()
        }
        handler.postDelayed(autoSkipTimerRunnable!!, AUTO_SKIP_TIMER_DELAY)
    }

    private fun cancelAutoSkipTimer() {
        autoSkipTimerRunnable?.let {
            handler.removeCallbacks(it)
        }
        autoSkipTimerRunnable = null
    }

    private fun updateProgress(current: Int, total: Int) {
        val progress = ((current + 1).toFloat() / total.toFloat() * 100).toInt()
        binding.progressBar.progress = progress
    }

    private fun updateStreakBadge(streak: Int) {
        if (streak > 0) {
            binding.tvStreakBadge.text = "🔥 $streak"
            binding.tvStreakBadge.visibility = View.VISIBLE
        } else {
            binding.tvStreakBadge.text = "🔥 $streak"
        }
    }

    private fun animateStreakBadge() {
        val scaleUp = AnimationUtils.loadAnimation(requireContext(), R.anim.scale_up)
        binding.tvStreakBadge.startAnimation(scaleUp)
    }

    private fun animateView(view: View) {
        val fadeIn = AnimationUtils.loadAnimation(requireContext(), R.anim.fade_in)
        view.startAnimation(fadeIn)
    }

    private fun navigateToResults() {
        val state = viewModel.quizState.value ?: return
        val action = QuizFragmentDirections.actionQuizFragmentToResultsFragment(
            correctAnswers = state.correctAnswers,
            totalQuestions = state.totalQuestions,
            skippedQuestions = state.skippedQuestions,
            longestStreak = state.longestStreak
        )
        findNavController().navigate(action)
    }

    override fun onDestroyView() {
        super.onDestroyView()
        cancelAutoSkipTimer()
        _binding = null
    }
}

