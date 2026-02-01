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
import com.shajin.cookieme.R
import com.shajin.cookieme.core.utils.Resource
import com.shajin.cookieme.databinding.BottomsheetAdminLoginBinding
import com.shajin.cookieme.databinding.FragmentLoginBinding
import com.shajin.cookieme.view.ui.hostActivity.DashboardActivity
import com.shajin.cookieme.view.viewModel.AuthViewModel
import dagger.hilt.android.AndroidEntryPoint
import kotlinx.coroutines.launch

@AndroidEntryPoint
class LoginFragment : Fragment() {

    private var _binding: FragmentLoginBinding? = null
    private val binding get() = _binding!!
    private val viewModel: AuthViewModel by viewModels()

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        _binding = FragmentLoginBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        setupListeners()
        observeViewModel()
        adminPanel()
    }

    private fun setupListeners() {
        binding.apply {
            btnLogin.setOnClickListener {
                val email = etEmail.text.toString().trim()
                val password = etPassword.text.toString().trim()
                viewModel.login(email, password)
            }

            btnGoogle.setOnClickListener {
                triggerGoogleSignIn()
            }

            alreadyLoginTxt.setOnClickListener {
                findNavController().navigate(R.id.action_loginFragment_to_signUpFragment)
            }
        }
    }

    private fun triggerGoogleSignIn() {
        val credentialManager = androidx.credentials.CredentialManager.create(requireContext())

        // Web Client ID must be exactly as in your Firebase Console
        val googleIdOption = com.google.android.libraries.identity.googleid.GetGoogleIdOption.Builder()
            .setFilterByAuthorizedAccounts(false)
            .setServerClientId(getString(R.string.default_web_client_id))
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
                    // This calls AuthRepository.signInWithGoogle via ViewModel
                    viewModel.signInWithGoogle(credential.idToken)
                }
            } catch (e: Exception) {
                // Specific errors can be logged here
                Toast.makeText(requireContext(), "Google Sign-In Failed: ${e.message}", Toast.LENGTH_SHORT).show()
            }
        }
    }

    private fun observeViewModel() {
        viewLifecycleOwner.lifecycleScope.launch {
            viewLifecycleOwner.repeatOnLifecycle(Lifecycle.State.STARTED) {
                launch {
                    viewModel.loginState.collect { handleResource(it) }
                }
                launch {
                    viewModel.signupState.collect { handleResource(it) }
                }
            }
        }
    }

    private fun handleResource(resource: Resource<*>) {
        when (resource) {
            is Resource.Loading -> toggleLoading(true)
            is Resource.Success -> {
                toggleLoading(false)
                navigateToDashboard()
            }
            is Resource.Error -> {
                toggleLoading(false)
                Toast.makeText(requireContext(), resource.message, Toast.LENGTH_LONG).show()
            }
            else -> toggleLoading(false)
        }
    }

    private fun toggleLoading(isLoading: Boolean) {
        binding.progressbar.visibility = if (isLoading) View.VISIBLE else View.GONE
        binding.btnLogin.isEnabled = !isLoading
        binding.btnGoogle.isEnabled = !isLoading
    }

    private fun navigateToDashboard() {
        val intent = Intent(requireContext(), DashboardActivity::class.java).apply {
            flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TASK
        }
        startActivity(intent)
        requireActivity().finish()
    }

    private fun adminPanel() {
        binding.adminText.setOnClickListener {
            val builder = com.google.android.material.dialog.MaterialAlertDialogBuilder(requireContext(), R.style.CustomAlertDialogTheme)
            val adminBinding = BottomsheetAdminLoginBinding.inflate(layoutInflater)
            builder.setView(adminBinding.root)

            val dialog = builder.create()
            dialog.window?.setBackgroundDrawableResource(android.R.color.transparent)

            adminBinding.btnAdminLogin.setOnClickListener {
                val email = adminBinding.etAdminEmail.text.toString().trim()
                val password = adminBinding.etAdminPassword.text.toString().trim()

                if (email == "adminshajin@gmail.com" && password == "helloworld") {
                    dialog.dismiss()
                    findNavController().navigate(R.id.action_loginFragment_to_adminPanelFragment)
                } else {
                    Toast.makeText(requireContext(), "Invalid Admin Credentials", Toast.LENGTH_SHORT).show()
                }
            }
            dialog.show()
        }
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}