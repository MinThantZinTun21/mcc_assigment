package uk.ncc.wellfitness.presentation.auth

import android.os.Bundle
import android.util.Patterns
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Toast
import androidx.core.view.isVisible
import androidx.fragment.app.Fragment
import androidx.fragment.app.viewModels
import androidx.lifecycle.lifecycleScope
import androidx.navigation.fragment.findNavController
import com.google.android.material.textfield.TextInputLayout
import dagger.hilt.android.AndroidEntryPoint
import kotlinx.coroutines.launch
import uk.ncc.wellfitness.R
import uk.ncc.wellfitness.databinding.FragmentLoginBinding

@AndroidEntryPoint
class LoginFragment : Fragment() {
    private var _binding: FragmentLoginBinding? = null
    private val binding get() = _binding!!
    private val viewModel by viewModels<LoginViewModel>()

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        _binding = FragmentLoginBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        binding.btnLogin.setOnClickListener {
            if (!validateLoginInputs()) return@setOnClickListener

            viewModel.login(
                email = binding.etEmail.text.toString().trim(),
                password = binding.etPassword.text.toString()
            )
        }
        binding.btnGoRegister.setOnClickListener {
            findNavController().navigate(R.id.action_loginFragment_to_registerFragment)
        }

        viewLifecycleOwner.lifecycleScope.launch {
            viewModel.uiState.collect { state ->
                binding.progressBar.isVisible = state.isLoading
                state.error?.let { Toast.makeText(requireContext(), it, Toast.LENGTH_SHORT).show() }
                if (state.data != null) {
                    findNavController().navigate(R.id.action_loginFragment_to_homeFragment)
                }
            }
        }
    }

    override fun onDestroyView() {
        _binding = null
        super.onDestroyView()
    }

    private fun validateLoginInputs(): Boolean {
        val email = binding.etEmail.text?.toString()?.trim().orEmpty()
        val isEmailRequiredValid = validateRequired(
            input = email,
            layout = binding.tilEmail
        )
        val isEmailFormatValid = if (isEmailRequiredValid) {
            validateEmailFormat(email, binding.tilEmail)
        } else {
            false
        }
        val isPasswordValid = validateRequired(
            input = binding.etPassword.text?.toString().orEmpty(),
            layout = binding.tilPassword
        )
        return isEmailFormatValid && isPasswordValid
    }

    private fun validateRequired(input: String, layout: TextInputLayout): Boolean {
        return if (input.isBlank()) {
            layout.error = getString(R.string.required_field)
            false
        } else {
            layout.error = null
            true
        }
    }

    private fun validateEmailFormat(email: String, layout: TextInputLayout): Boolean {
        return if (!Patterns.EMAIL_ADDRESS.matcher(email).matches()) {
            layout.error = getString(R.string.invalid_email)
            false
        } else {
            layout.error = null
            true
        }
    }
}
