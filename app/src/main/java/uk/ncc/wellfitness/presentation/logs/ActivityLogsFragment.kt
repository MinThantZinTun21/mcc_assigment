package uk.ncc.wellfitness.presentation.logs

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.fragment.app.Fragment
import androidx.fragment.app.viewModels
import androidx.lifecycle.lifecycleScope
import dagger.hilt.android.AndroidEntryPoint
import kotlinx.coroutines.launch
import uk.ncc.wellfitness.databinding.FragmentActivityLogsBinding

@AndroidEntryPoint
class ActivityLogsFragment : Fragment() {
    private var _binding: FragmentActivityLogsBinding? = null
    private val binding get() = _binding!!
    private val viewModel by viewModels<ActivityLogsViewModel>()
    private val adapter by lazy { LogsAdapter() }

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        _binding = FragmentActivityLogsBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        binding.recyclerLogs.adapter = adapter
        viewLifecycleOwner.lifecycleScope.launch {
            viewModel.logs.collect { adapter.submitList(it) }
        }
    }

    override fun onDestroyView() {
        _binding = null
        super.onDestroyView()
    }
}
