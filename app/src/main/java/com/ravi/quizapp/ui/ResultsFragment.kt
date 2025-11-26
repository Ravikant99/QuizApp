package com.ravi.quizapp.ui

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.view.animation.AnimationUtils
import androidx.activity.OnBackPressedCallback
import androidx.fragment.app.Fragment
import androidx.navigation.fragment.findNavController
import androidx.navigation.fragment.navArgs
import com.ravi.quizapp.R
import com.ravi.quizapp.databinding.FragmentResultsBinding

class ResultsFragment : Fragment() {

    private var _binding: FragmentResultsBinding? = null
    private val binding get() = _binding!!
    
    private val args: ResultsFragmentArgs by navArgs()

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        _binding = FragmentResultsBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        
        displayResultsUI(
            args.correctAnswers,
            args.totalQuestions,
            args.skippedQuestions,
            args.longestStreak
        )
        setupClickListeners()
        animateResults()
        handleBackPress()
    }

    private fun displayResultsUI(
        correctAnswers: Int,
        totalQuestions: Int,
        skippedQuestions: Int,
        longestStreak: Int
    ) {
        val percentage = (correctAnswers.toFloat() / totalQuestions.toFloat() * 100).toInt()

        binding.tvScore.text = "$correctAnswers/$totalQuestions"
        binding.tvPercentage.text = "$percentage%"
        binding.tvCorrectCount.text = correctAnswers.toString()
        binding.tvSkippedCount.text = skippedQuestions.toString()
        binding.tvStreakCount.text = longestStreak.toString()

        val message = when {
            percentage >= 90 -> getString(R.string.excellent_job)
            percentage >= 70 -> getString(R.string.great_work)
            percentage >= 50 -> getString(R.string.good_effort)
            else -> getString(R.string.keep_practicing)
        }
        binding.tvMessage.text = message

        val icon = when {
            percentage >= 90 -> "🎉"
            percentage >= 70 -> "👏"
            percentage >= 50 -> "😊"
            else -> "💪"
        }
        binding.tvCelebrationIcon.text = icon
    }

    private fun setupClickListeners() {
        binding.btnRestartQuiz.setOnClickListener {
            findNavController().navigate(
                ResultsFragmentDirections.actionResultsFragmentToQuizFragment()
            )
        }

        binding.btnExit.setOnClickListener {
            requireActivity().finishAffinity()
        }
    }

    private fun animateResults() {
        val bounceAnimation = AnimationUtils.loadAnimation(requireContext(), R.anim.bounce)
        binding.tvCelebrationIcon.startAnimation(bounceAnimation)
        val fadeInAnimation = AnimationUtils.loadAnimation(requireContext(), R.anim.fade_in)
        binding.btnRestartQuiz.startAnimation(fadeInAnimation)
    }

    private fun handleBackPress() {
        val callback = object : OnBackPressedCallback(true) {
            override fun handleOnBackPressed() {
                requireActivity().finishAffinity()
            }
        }
        requireActivity().onBackPressedDispatcher.addCallback(viewLifecycleOwner, callback)
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}

