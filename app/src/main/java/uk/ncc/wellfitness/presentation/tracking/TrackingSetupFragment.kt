package uk.ncc.wellfitness.presentation.tracking

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.core.view.isVisible
import androidx.core.os.bundleOf
import androidx.fragment.app.Fragment
import androidx.navigation.fragment.findNavController
import uk.ncc.wellfitness.R
import uk.ncc.wellfitness.databinding.FragmentTrackingSetupBinding

class TrackingSetupFragment : Fragment() {
    private var _binding: FragmentTrackingSetupBinding? = null
    private val binding get() = _binding!!

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        _binding = FragmentTrackingSetupBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        val activityType = arguments?.getString(ARG_ACTIVITY_TYPE).orEmpty().ifBlank { "Cycling" }
        val isWeightlifting = activityType.equals("weightlifting", ignoreCase = true)
        binding.tvSessionType.text = activityType.uppercase()
        binding.btnStartActivity.text = getString(R.string.start_activity, activityType)
        binding.etActivityTitle.setText(getDefaultTitle(activityType))
        binding.etGoalCalories.setText(DEFAULT_GOAL.toString())
        binding.ivActivityIcon.setImageResource(getIcon(activityType))
        binding.tilWeightliftingHint.isVisible = isWeightlifting
        binding.weightliftingSetInputs.isVisible = isWeightlifting
        if (isWeightlifting) {
            binding.etWeightliftingSet.setText(DEFAULT_SET.toString())
            binding.etWeightliftingLbs.setText(DEFAULT_LBS.toString())
            binding.etWeightliftingReps.setText(DEFAULT_REPS.toString())
        }

        binding.btnMinus.setOnClickListener {
            val current = binding.etGoalCalories.text?.toString()?.toIntOrNull() ?: DEFAULT_GOAL
            val next = (current - GOAL_STEP).coerceAtLeast(MIN_GOAL)
            binding.etGoalCalories.setText(next.toString())
        }

        binding.btnPlus.setOnClickListener {
            val current = binding.etGoalCalories.text?.toString()?.toIntOrNull() ?: DEFAULT_GOAL
            val next = (current + GOAL_STEP).coerceAtMost(MAX_GOAL)
            binding.etGoalCalories.setText(next.toString())
        }

        binding.btnStartActivity.setOnClickListener {
            val title = binding.etActivityTitle.text?.toString().orEmpty().trim()
                .ifBlank { getDefaultTitle(activityType) }
            val goal = binding.etGoalCalories.text?.toString()?.toDoubleOrNull() ?: DEFAULT_GOAL.toDouble()
            val weightliftingHint = binding.etWeightliftingHint.text?.toString().orEmpty().trim()
                .ifBlank { getString(R.string.weightlifting_hint_default) }
            val weightliftingSet = binding.etWeightliftingSet.text?.toString()?.toIntOrNull() ?: DEFAULT_SET
            val weightliftingLbs = binding.etWeightliftingLbs.text?.toString()?.toIntOrNull() ?: DEFAULT_LBS
            val weightliftingReps = binding.etWeightliftingReps.text?.toString()?.toIntOrNull() ?: DEFAULT_REPS
            findNavController().navigate(
                R.id.action_trackingSetupFragment_to_liveTrackingFragment,
                bundleOf(
                    LiveTrackingFragment.ARG_ACTIVITY_TYPE to activityType,
                    LiveTrackingFragment.ARG_ACTIVITY_TITLE to title,
                    LiveTrackingFragment.ARG_GOAL_CALORIES to goal,
                    LiveTrackingFragment.ARG_WEIGHTLIFTING_HINT to weightliftingHint,
                    LiveTrackingFragment.ARG_WEIGHTLIFTING_SET to weightliftingSet,
                    LiveTrackingFragment.ARG_WEIGHTLIFTING_LBS to weightliftingLbs,
                    LiveTrackingFragment.ARG_WEIGHTLIFTING_REPS to weightliftingReps
                )
            )
        }
    }

    private fun getDefaultTitle(activityType: String): String {
        return when (activityType.lowercase()) {
            "running" -> "Morning Run"
            "weightlifting" -> "Strength Session"
            "yoga" -> "Yoga Flow"
            "boxing" -> "Boxing Session"
            else -> "Morning Ride"
        }
    }

    private fun getIcon(activityType: String): Int {
        return when (activityType.lowercase()) {
            "running" -> android.R.drawable.ic_media_play
            "weightlifting" -> android.R.drawable.ic_menu_manage
            "yoga" -> android.R.drawable.ic_menu_compass
            "boxing" -> android.R.drawable.ic_menu_compass
            else -> android.R.drawable.ic_menu_compass
        }
    }

    override fun onDestroyView() {
        _binding = null
        super.onDestroyView()
    }

    companion object {
        const val ARG_ACTIVITY_TYPE = "activityType"
        private const val DEFAULT_GOAL = 500
        private const val GOAL_STEP = 50
        private const val MIN_GOAL = 100
        private const val MAX_GOAL = 5000
        private const val DEFAULT_SET = 1
        private const val DEFAULT_LBS = 185
        private const val DEFAULT_REPS = 10
    }
}
