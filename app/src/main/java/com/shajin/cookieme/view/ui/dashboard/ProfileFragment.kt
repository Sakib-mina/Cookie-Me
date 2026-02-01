package com.shajin.cookieme.view.ui.dashboard

import android.annotation.SuppressLint
import android.content.Intent
import android.net.Uri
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
import com.google.android.material.dialog.MaterialAlertDialogBuilder
import com.google.firebase.auth.FirebaseAuth
import com.shajin.cookieme.R
import com.shajin.cookieme.databinding.FragmentProfileBinding
import com.shajin.cookieme.view.ui.hostActivity.MainActivity
import com.shajin.cookieme.view.viewModel.AuthViewModel
import dagger.hilt.android.AndroidEntryPoint
import kotlinx.coroutines.launch
import androidx.core.net.toUri

@AndroidEntryPoint
class ProfileFragment : Fragment() {

    private var _binding: FragmentProfileBinding? = null
    private val binding get() = _binding!!
    private val viewModel: AuthViewModel by viewModels()

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        _binding = FragmentProfileBinding.inflate(inflater, container, false)

        viewModel.fetchUserCoins()

        setupClickListeners()
        observeData()

        return binding.root
    }

    private fun setupClickListeners() {
        binding.apply {
            btnTopUp.setOnClickListener { findNavController().navigate(R.id.action_profileFragment_to_storeFragment)}
            btnSignOut.setOnClickListener { showLogoutDialog() }
            btnWishlist.setOnClickListener { findNavController().navigate(R.id.action_profileFragment_to_favoriteFragment)}
            btnContactUs.setOnClickListener { findNavController().navigate(R.id.action_profileFragment_to_contactUsFragment)}
            btnPrivacy.setOnClickListener {
                val privacyUrl = "https://sites.google.com/view/cookie-me-privicy-policy/home"
                openCustomUrl(privacyUrl)
            }
            btnTerms.setOnClickListener {
                val termsUrl = "https://sites.google.com/view/terms-and-conditions-cookie-me/home"
                openCustomUrl(termsUrl)
            }
        }
    }

    private fun openCustomUrl(url: String) {
        try {
            val intent = Intent(Intent.ACTION_VIEW, url.toUri())
            startActivity(intent)
        } catch (e: Exception) {
            Toast.makeText(requireContext(), "No browser found to open the link", Toast.LENGTH_SHORT).show()
        }
    }

    @SuppressLint("SetTextI18n")
    private fun observeData() {
        // 1. User Info (Name, Initial, Email)
        val user = viewModel.getCurrentUser()
        user?.let {
            val name = when {
                it.isAnonymous -> "Guest Account"
                it.displayName != null -> it.displayName!!
                else -> it.email?.split("@")?.get(0) ?: "User"
            }

            binding.textUserName.text = name
            binding.tvEmailText.text = if (it.isAnonymous) "GUEST LOGIN" else it.email?.lowercase()

            // Avatar Logic: First Letter update
            val initial = name.trim().take(1).uppercase()
            binding.userProfileTop.text = initial
            binding.userProfileMain.text = initial
        }

        // 2. Coin Balance observe
        viewLifecycleOwner.lifecycleScope.launch {
            viewLifecycleOwner.repeatOnLifecycle(Lifecycle.State.STARTED) {
                viewModel.userCoins.collect { coins ->
                    binding.txtCoinBalance.text = "$coins Coins"
                }
            }
        }
    }

    private fun showLogoutDialog() {
        MaterialAlertDialogBuilder(requireContext())
            .setTitle("Sign out")
            .setMessage("Are you sure you want to sign out?")
            .setPositiveButton("Yes") { _, _ ->
                FirebaseAuth.getInstance().signOut()
                val intent = Intent(requireContext(), MainActivity::class.java)
                intent.flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TASK
                startActivity(intent)
            }
            .setNegativeButton("Cancel", null)
            .show()
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}