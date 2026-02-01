package com.shajin.cookieme.view.ui.auth

import android.content.Intent
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Toast
import androidx.fragment.app.Fragment
import androidx.fragment.app.viewModels
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.lifecycleScope
import androidx.lifecycle.repeatOnLifecycle
import androidx.navigation.fragment.findNavController
import com.shajin.cookieme.view.ui.hostActivity.DashboardActivity
import com.shajin.cookieme.R
import com.shajin.cookieme.core.utils.Resource
import com.shajin.cookieme.databinding.FragmentSignUpBinding
import com.shajin.cookieme.view.viewModel.AuthViewModel
import dagger.hilt.android.AndroidEntryPoint
import kotlinx.coroutines.launch

@AndroidEntryPoint
class SignUpFragment : Fragment() {
    private var _binding: FragmentSignUpBinding? = null
    private val binding get() = _binding!!
    private val viewModel: AuthViewModel by viewModels()

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        _binding = FragmentSignUpBinding.inflate(inflater, container, false)

        setupListeners()
        observeViewModel()

        return binding.root
    }

    private fun setupListeners() {
        binding.apply {
            // Existing Email Sign Up
            btnSignUp.setOnClickListener {
                val email = etEmail.text.toString()
                val password = etPassword.text.toString()
                viewModel.register(email, password)
            }

            // Guest Login
            btnGuest.setOnClickListener {
                viewModel.loginAsGuest()
            }

            // Google Login
            btnGoogle.setOnClickListener {
                triggerGoogleSignIn()
            }

            loginBtnText.setOnClickListener {
                findNavController().navigate(R.id.action_signUpFragment_to_loginFragment)
            }
        }
    }

    private fun triggerGoogleSignIn() {
        val credentialManager = androidx.credentials.CredentialManager.create(requireContext())

        // Create the Google ID Option
        val googleIdOption = com.google.android.libraries.identity.googleid.GetGoogleIdOption.Builder()
            .setFilterByAuthorizedAccounts(false)
            .setServerClientId(getString(R.string.default_web_client_id)) // Get this from Firebase Console
            .setAutoSelectEnabled(true)
            .build()

        val request = androidx.credentials.GetCredentialRequest.Builder()
            .addCredentialOption(googleIdOption)
            .build()

        lifecycleScope.launch {
            try {
                val result = credentialManager.getCredential(requireContext(), request)
                val credential = result.credential

                if (credential is com.google.android.libraries.identity.googleid.GoogleIdTokenCredential) {
                    viewModel.signInWithGoogle(credential.idToken)
                }
            } catch (e: Exception) {
                Toast.makeText(requireContext(), "Google Sign In Failed", Toast.LENGTH_SHORT).show()
            }
        }
    }

    private fun observeViewModel() {
        viewLifecycleOwner.lifecycleScope.launch {
            repeatOnLifecycle(Lifecycle.State.STARTED) {
                viewModel.signupState.collect { resource ->
                    updateUI(resource)

                    if (resource is Resource.Success) {
                        startActivity(Intent(requireContext(), DashboardActivity::class.java))
                        requireActivity().finish()
                    } else if (resource is Resource.Error) {
                        Toast.makeText(requireContext(), resource.message, Toast.LENGTH_LONG).show()
                    }
                }
            }
        }
    }

    private fun updateUI(resource: Resource<*>) {
        val isLoading = resource is Resource.Loading
        binding.progressbar.visibility = if (isLoading) View.VISIBLE else View.GONE
        binding.btnSignUp.isEnabled = !isLoading
        binding.btnGoogle.isEnabled = !isLoading
        binding.btnGuest.isEnabled = !isLoading
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}