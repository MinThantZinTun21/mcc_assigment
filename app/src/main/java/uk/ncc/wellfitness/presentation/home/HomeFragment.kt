package uk.ncc.wellfitness.presentation.home

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.core.view.isVisible
import androidx.core.os.bundleOf
import androidx.fragment.app.Fragment
import androidx.fragment.app.viewModels
import androidx.lifecycle.lifecycleScope
import androidx.navigation.fragment.findNavController
import dagger.hilt.android.AndroidEntryPoint
import kotlinx.coroutines.launch
import uk.ncc.wellfitness.R
import uk.ncc.wellfitness.databinding.FragmentHomeBinding
import uk.ncc.wellfitness.domain.model.ActivityLog
import uk.ncc.wellfitness.presentation.tracking.TrackingSetupFragment
import kotlin.math.roundToInt

@AndroidEntryPoint
class HomeFragment : Fragment() {
    private var _binding: FragmentHomeBinding? = null
    private val binding get() = _binding!!
    private val viewModel by viewModels<HomeViewModel>()
    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        _binding = FragmentHomeBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        binding.btnStartRunning.setOnClickListener {
            openTrackingSetup("Running")
        }
        binding.btnStartCycling.setOnClickListener {
            openTrackingSetup("Cycling")
        }
        binding.btnStartWeightlifting.setOnClickListener {
            openTrackingSetup("Weightlifting")
        }
        binding.btnStartYoga.setOnClickListener {
            openTrackingSetup("Yoga")
        }
        binding.btnStartBoxing.setOnClickListener {
            openTrackingSetup("Boxing")
        }

        viewLifecycleOwner.lifecycleScope.launch {
            viewModel.uiState.collect { state ->
                binding.tvWeeklyRunningCalories.text = getString(
                    R.string.home_weekly_activity_kcal,
                    state.weeklyCaloriesByActivity["Running"] ?: 0
                )
                binding.tvWeeklyCyclingCalories.text = getString(
                    R.string.home_weekly_activity_kcal,
                    state.weeklyCaloriesByActivity["Cycling"] ?: 0
                )
                binding.tvWeeklyWeightliftingCalories.text = getString(
                    R.string.home_weekly_activity_kcal,
                    state.weeklyCaloriesByActivity["Weightlifting"] ?: 0
                )
                binding.tvWeeklyYogaCalories.text = getString(
                    R.string.home_weekly_activity_kcal,
                    state.weeklyCaloriesByActivity["Yoga"] ?: 0
                )
                binding.tvWeeklyBoxingCalories.text = getString(
                    R.string.home_weekly_activity_kcal,
                    state.weeklyCaloriesByActivity["Boxing"] ?: 0
                )

                val first = state.recentLogs.getOrNull(0)
                val second = state.recentLogs.getOrNull(1)

                if (first != null) {
                    binding.cardRecentRun.isVisible = true
                    binding.tvRecentOneTitle.text = first.activityTitle
                    binding.tvRecentOneStats.text = getString(
                        R.string.home_recent_stats,
                        first.durationTime,
                        first.distance,
                        first.burnCalories
                    )
                    bindProgress(
                        log = first,
                        goalInfoView = binding.tvRecentOneGoalInfo,
                        progressView = binding.progressRecentOne,
                        percentView = binding.tvRecentOnePercent
                    )
                } else {
                    binding.tvRecentOneTitle.text = getString(R.string.no_recent_workouts)
                    binding.tvRecentOneStats.text = ""
                    binding.tvRecentOneGoalInfo.text = ""
                    binding.progressRecentOne.progress = 0
                    binding.tvRecentOnePercent.text = ""
                }

                if (second != null) {
                    binding.cardRecentTwo.isVisible = true
                    binding.tvRecentTwoTitle.text = second.activityTitle
                    binding.tvRecentTwoStats.text = getString(
                        R.string.home_recent_stats,
                        second.durationTime,
                        second.distance,
                        second.burnCalories
                    )
                    bindProgress(
                        log = second,
                        goalInfoView = binding.tvRecentTwoGoalInfo,
                        progressView = binding.progressRecentTwo,
                        percentView = binding.tvRecentTwoPercent
                    )
                } else {
                    binding.cardRecentTwo.isVisible = false
                }
            }
        }
    }

    private fun openTrackingSetup(activityType: String) {
        findNavController().navigate(
            R.id.action_homeFragment_to_trackingSetupFragment,
            bundleOf(TrackingSetupFragment.ARG_ACTIVITY_TYPE to activityType)
        )
    }

    private fun bindProgress(
        log: ActivityLog,
        goalInfoView: android.widget.TextView,
        progressView: com.google.android.material.progressindicator.LinearProgressIndicator,
        percentView: android.widget.TextView
    ) {
        val progressPercent = if (log.expectedGoalCalories <= 0.0) {
            0
        } else {
            ((log.burnCalories / log.expectedGoalCalories) * 100.0).roundToInt().coerceIn(0, 100)
        }
        goalInfoView.text = getString(
            R.string.home_goal_burn,
            log.expectedGoalCalories.toInt(),
            log.burnCalories.toInt()
        )
        progressView.max = 100
        progressView.progress = progressPercent
        percentView.text = "$progressPercent%"
    }

    override fun onDestroyView() {
        _binding = null
        super.onDestroyView()
    }
}
