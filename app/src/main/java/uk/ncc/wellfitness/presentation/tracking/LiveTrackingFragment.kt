package uk.ncc.wellfitness.presentation.tracking

import android.Manifest
import android.content.pm.PackageManager
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Toast
import androidx.activity.result.contract.ActivityResultContracts
import android.widget.LinearLayout
import androidx.core.content.ContextCompat
import androidx.core.view.isGone
import androidx.core.view.isVisible
import androidx.fragment.app.Fragment
import androidx.fragment.app.viewModels
import androidx.lifecycle.lifecycleScope
import androidx.navigation.fragment.findNavController
import androidx.constraintlayout.widget.ConstraintLayout
import com.google.android.gms.maps.CameraUpdateFactory
import com.google.android.gms.maps.GoogleMap
import com.google.android.gms.maps.OnMapReadyCallback
import com.google.android.gms.maps.SupportMapFragment
import com.google.android.gms.maps.model.LatLng
import com.google.android.gms.maps.model.PolylineOptions
import dagger.hilt.android.AndroidEntryPoint
import kotlinx.coroutines.launch
import uk.ncc.wellfitness.R
import uk.ncc.wellfitness.databinding.FragmentLiveTrackingBinding
import java.util.Locale
import java.util.concurrent.TimeUnit

@AndroidEntryPoint
class LiveTrackingFragment : Fragment(), OnMapReadyCallback {
    private var _binding: FragmentLiveTrackingBinding? = null
    private val binding get() = _binding!!
    private val viewModel by viewModels<LiveTrackingViewModel>()
    private var googleMap: GoogleMap? = null
    private var currentActivityType: String = "Running"

    private val locationPermissionLauncher =
        registerForActivityResult(ActivityResultContracts.RequestPermission()) { granted ->
            if (granted) viewModel.startTracking(currentActivityType)
        }

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        _binding = FragmentLiveTrackingBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        val activityType = arguments?.getString(ARG_ACTIVITY_TYPE).orEmpty().ifBlank { "Running" }
        currentActivityType = activityType
        val activityTitle = arguments?.getString(ARG_ACTIVITY_TITLE).orEmpty().ifBlank { "Morning Run" }
        val goalCalories = arguments?.getDouble(ARG_GOAL_CALORIES, DEFAULT_GOAL_CALORIES) ?: DEFAULT_GOAL_CALORIES
        val weightliftingHint = arguments?.getString(ARG_WEIGHTLIFTING_HINT)
            .orEmpty()
            .ifBlank { getString(R.string.weightlifting_hint_default) }
        val weightliftingSet = arguments?.getInt(ARG_WEIGHTLIFTING_SET, DEFAULT_WEIGHTLIFTING_SET)
            ?: DEFAULT_WEIGHTLIFTING_SET
        val weightliftingLbs = arguments?.getInt(ARG_WEIGHTLIFTING_LBS, DEFAULT_WEIGHTLIFTING_LBS)
            ?: DEFAULT_WEIGHTLIFTING_LBS
        val weightliftingReps = arguments?.getInt(ARG_WEIGHTLIFTING_REPS, DEFAULT_WEIGHTLIFTING_REPS)
            ?: DEFAULT_WEIGHTLIFTING_REPS
        val isWeightlifting = activityType.equals("weightlifting", ignoreCase = true)
        val isYoga = activityType.equals("yoga", ignoreCase = true)
        val isBoxing = activityType.equals("boxing", ignoreCase = true)
        val isGymStyleTracking = isWeightlifting || isYoga || isBoxing
        val hintText = if (isYoga) {
            getString(R.string.yoga_hint_default)
        } else if (isBoxing) {
            getString(R.string.boxing_hint_default)
        } else {
            weightliftingHint
        }
        binding.tvActivityTitle.text = activityTitle
        binding.tvGoal.text = getString(R.string.goal_display_format, goalCalories.toInt(), activityType)
        binding.btnStart.text = getString(R.string.start_activity, activityType)
        binding.mapFragment.isVisible = viewModel.requiresLocation(activityType)
        binding.weightliftingPanel.isVisible = isGymStyleTracking
        binding.tvDistance.isVisible = !isGymStyleTracking
        binding.tvSpeed.isVisible = !isGymStyleTracking
        binding.tvDuration.isVisible = !isGymStyleTracking
        binding.tvWeightliftingTitle.text = activityType
        binding.tvWeightliftingHint.text = hintText
        binding.tvWeightliftingSetNumber.text = weightliftingSet.toString()
        binding.tvWeightliftingLbsValue.text = weightliftingLbs.toString()
        binding.tvWeightliftingRepsValue.text = weightliftingReps.toString()
        binding.cardGoalTime.isVisible = !isGymStyleTracking
        binding.cardWeightliftingDetails.isVisible = isWeightlifting
        binding.weightliftingStatsHeaderRow.isVisible = isWeightlifting
        binding.weightliftingStatsValuesRow.isVisible = isWeightlifting
        binding.tvWeightliftingExerciseTitle.text = if (isYoga) {
            getString(R.string.default_yoga_title)
        } else if (isBoxing) {
            getString(R.string.default_boxing_title)
        } else {
            getString(R.string.default_weightlifting_exercise)
        }
        applyTrackingLayoutMode(isGymStyleTracking)

        if (viewModel.requiresLocation(activityType)) {
            (childFragmentManager.findFragmentById(R.id.map_fragment) as? SupportMapFragment)
                ?.getMapAsync(this)
        }

        binding.btnStart.setOnClickListener {
            if (!viewModel.requiresLocation(activityType)) {
                viewModel.startTracking(activityType)
            } else {
                if (ContextCompat.checkSelfPermission(
                        requireContext(),
                        Manifest.permission.ACCESS_FINE_LOCATION
                    ) == PackageManager.PERMISSION_GRANTED
                ) {
                    viewModel.startTracking(activityType)
                } else {
                    locationPermissionLauncher.launch(Manifest.permission.ACCESS_FINE_LOCATION)
                }
            }
        }

        binding.btnStopSave.setOnClickListener {
            viewModel.stopAndSave(
                title = activityTitle,
                activityType = activityType,
                expectedGoalCalories = goalCalories
            )
        }

        viewLifecycleOwner.lifecycleScope.launch {
            viewModel.snapshot.collect { state ->
                binding.tvDistance.text = getString(R.string.distance_format, state.distanceKm)
                binding.tvSpeed.text = getString(R.string.speed_format, state.speedKmh)
                binding.tvCalories.text = getString(R.string.calories_format, state.caloriesKcal)
                binding.tvDuration.text = formatDuration(state.elapsedMillis)
                if (isGymStyleTracking) {
                    binding.tvEstBurnValue.text = getString(R.string.kcal_short, state.caloriesKcal)
                    binding.tvWeightliftingCountdownLarge.text = formatDuration(state.elapsedMillis)
                }
                drawRoute(state.routePoints)
            }
        }

        viewLifecycleOwner.lifecycleScope.launch {
            viewModel.saveState.collect { state ->
                state.error?.let { Toast.makeText(requireContext(), it, Toast.LENGTH_SHORT).show() }
                if (state.data != null) {
                    Toast.makeText(requireContext(), "Activity saved", Toast.LENGTH_SHORT).show()
                    findNavController().navigate(R.id.activityLogsFragment)
                }
            }
        }
    }

    private fun drawRoute(route: List<Pair<Double, Double>>) {
        val map = googleMap ?: return
        if (route.isEmpty()) return
        map.clear()
        val points = route.map { LatLng(it.first, it.second) }
        val routeWidthPx = resources.getDimension(R.dimen.route_polyline_width)
        val routeColor = ContextCompat.getColor(requireContext(), R.color.map_route)
        map.addPolyline(
            PolylineOptions()
                .addAll(points)
                .width(routeWidthPx)
                .color(routeColor)
        )
        map.animateCamera(CameraUpdateFactory.newLatLngZoom(points.last(), 16f))
    }

    private fun formatDuration(ms: Long): String {
        val h = TimeUnit.MILLISECONDS.toHours(ms)
        val m = TimeUnit.MILLISECONDS.toMinutes(ms) % 60
        val s = TimeUnit.MILLISECONDS.toSeconds(ms) % 60
        return String.format(Locale.getDefault(), "%02d:%02d:%02d", h, m, s)
    }

    override fun onMapReady(map: GoogleMap) {
        googleMap = map
        if (viewModel.requiresLocation(currentActivityType)) {
            val defaultLocation = LatLng(DEFAULT_MOCK_LATITUDE, DEFAULT_MOCK_LONGITUDE)
            map.moveCamera(CameraUpdateFactory.newLatLngZoom(defaultLocation, 16f))
        }
    }

    private fun applyTrackingLayoutMode(isWeightlifting: Boolean) {
        val params = binding.statsCard.layoutParams as ConstraintLayout.LayoutParams
        val panelParams = binding.weightliftingPanel.layoutParams as LinearLayout.LayoutParams
        if (isWeightlifting) {
            binding.mapFragment.isGone = true
            params.topToTop = ConstraintLayout.LayoutParams.PARENT_ID
            params.topToBottom = ConstraintLayout.LayoutParams.UNSET
            params.bottomToBottom = ConstraintLayout.LayoutParams.PARENT_ID
            params.height = 0
            params.topMargin = 0
            panelParams.height = 0
            panelParams.weight = 1f
        } else {
            params.topToTop = ConstraintLayout.LayoutParams.UNSET
            params.topToBottom = R.id.map_fragment
            params.bottomToBottom = ConstraintLayout.LayoutParams.PARENT_ID
            params.height = ConstraintLayout.LayoutParams.WRAP_CONTENT
            params.topMargin = resources.getDimensionPixelSize(R.dimen.space_md)
            panelParams.height = LinearLayout.LayoutParams.WRAP_CONTENT
            panelParams.weight = 0f
        }
        binding.statsCard.layoutParams = params
        binding.weightliftingPanel.layoutParams = panelParams
    }

    override fun onDestroyView() {
        _binding = null
        super.onDestroyView()
    }

    companion object {
        const val ARG_ACTIVITY_TYPE = "activityType"
        const val ARG_ACTIVITY_TITLE = "activityTitle"
        const val ARG_GOAL_CALORIES = "goalCalories"
        const val ARG_WEIGHTLIFTING_HINT = "weightliftingHint"
        const val ARG_WEIGHTLIFTING_SET = "weightliftingSet"
        const val ARG_WEIGHTLIFTING_LBS = "weightliftingLbs"
        const val ARG_WEIGHTLIFTING_REPS = "weightliftingReps"
        private const val DEFAULT_GOAL_CALORIES = 500.0
        private const val DEFAULT_WEIGHTLIFTING_SET = 1
        private const val DEFAULT_WEIGHTLIFTING_LBS = 185
        private const val DEFAULT_WEIGHTLIFTING_REPS = 10
        private const val DEFAULT_MOCK_LATITUDE = 16.776459
        private const val DEFAULT_MOCK_LONGITUDE = 96.15855
    }
}
