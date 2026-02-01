package com.shajin.cookieme.view.ui.intro

import android.content.Intent
import android.os.Bundle
import androidx.fragment.app.Fragment
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.fragment.app.viewModels
import androidx.navigation.fragment.findNavController
import com.shajin.cookieme.R
import com.shajin.cookieme.databinding.FragmentFirstIntroBinding
import com.shajin.cookieme.view.ui.hostActivity.DashboardActivity
import com.shajin.cookieme.view.viewModel.AuthViewModel
import dagger.hilt.android.AndroidEntryPoint

@AndroidEntryPoint
class FirstIntroFragment : Fragment() {
    private lateinit var binding: FragmentFirstIntroBinding
    private val viewModel: AuthViewModel by viewModels()

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View? {
        // Inflate the layout for this fragment
        binding = FragmentFirstIntroBinding.inflate(inflater, container, false)

        if (viewModel.checkAutoLogin()) {
            val intent = Intent(requireContext(), DashboardActivity::class.java)
            intent.flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TASK
            startActivity(intent)
            return binding.root
        }

        binding.apply {
            tvSkip.setOnClickListener { findNavController().navigate(R.id.action_firstIntroFragment_to_signUpFragment) }
            btnNext.setOnClickListener { findNavController().navigate(R.id.action_firstIntroFragment_to_secondIntroFragment) }
        }

        return binding.root
    }
}