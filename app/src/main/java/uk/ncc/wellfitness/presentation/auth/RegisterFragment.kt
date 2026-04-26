package uk.ncc.wellfitness.presentation.auth

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Toast
import androidx.core.view.isVisible
import androidx.fragment.app.Fragment
import androidx.fragment.app.viewModels
import androidx.lifecycle.lifecycleScope
import androidx.navigation.fragment.findNavController
import dagger.hilt.android.AndroidEntryPoint
import kotlinx.coroutines.launch
import uk.ncc.wellfitness.R
import uk.ncc.wellfitness.databinding.FragmentRegisterBinding

@AndroidEntryPoint
class RegisterFragment : Fragment() {
    private var _binding: FragmentRegisterBinding? = null
    private val binding get() = _binding!!
    private val viewModel by viewModels<RegisterViewModel>()

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        _binding = FragmentRegisterBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        binding.btnRegister.setOnClickListener {
            viewModel.register(
                name = binding.etName.text.toString().trim(),
                email = binding.etEmail.text.toString().trim(),
                password = binding.etPassword.text.toString(),
                gender = binding.etGender.text.toString().trim(),
                age = binding.etAge.text.toString().toIntOrNull() ?: 0,
                weight = binding.etWeight.text.toString().toDoubleOrNull() ?: 0.0,
                height = binding.etHeight.text.toString().toDoubleOrNull() ?: 0.0,
                goal = binding.etGoal.text.toString().trim()
            )
        }

        viewLifecycleOwner.lifecycleScope.launch {
            viewModel.uiState.collect { state ->
                binding.progressBar.isVisible = state.isLoading
                state.error?.let { Toast.makeText(requireContext(), it, Toast.LENGTH_SHORT).show() }
                if (state.data != null) {
                    findNavController().navigate(R.id.action_registerFragment_to_homeFragment)
                }
            }
        }
    }

    override fun onDestroyView() {
        _binding = null
        super.onDestroyView()
    }
}
