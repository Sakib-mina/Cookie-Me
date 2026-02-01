package com.shajin.cookieme.view.ui.dashboard

import android.annotation.SuppressLint
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.fragment.app.Fragment
import androidx.fragment.app.viewModels
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.lifecycleScope
import androidx.lifecycle.repeatOnLifecycle
import androidx.navigation.fragment.findNavController
import androidx.recyclerview.widget.LinearLayoutManager
import com.shajin.cookieme.R
import com.shajin.cookieme.core.utils.Resource
import com.shajin.cookieme.databinding.FragmentHistoryBinding
import com.shajin.cookieme.view.adapter.HistoryAdapter
import com.shajin.cookieme.view.viewModel.AdminRecipeViewModel
import com.shajin.cookieme.view.viewModel.AuthViewModel
import dagger.hilt.android.AndroidEntryPoint
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.launch

@AndroidEntryPoint
class HistoryFragment : Fragment() {
    private var _binding: FragmentHistoryBinding? = null
    private val binding get() = _binding!!
    private val authViewModel: AuthViewModel by viewModels()
    private val recipeViewModel: AdminRecipeViewModel by viewModels()
    private lateinit var historyAdapter: HistoryAdapter

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        _binding = FragmentHistoryBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        setupRecyclerView()
        setupUserInfo()
        observeData()

        val uid = authViewModel.getCurrentUser()?.uid ?: ""
        authViewModel.fetchUserCoins()
        recipeViewModel.getAllRecipes()
        if (uid.isNotEmpty()) recipeViewModel.fetchUnlockedRecipes(uid)

        binding.topUpBtn.setOnClickListener {
            findNavController().navigate(R.id.action_historyFragment_to_storeFragment)
        }
    }

    private fun setupUserInfo() {
        val user = authViewModel.getCurrentUser()
        user?.let {
            val name = if (it.isAnonymous) "Guest" else it.displayName ?: it.email?.split("@")?.get(0) ?: "User"
            binding.userProfileTop.text = name.trim().take(1).uppercase()
        }
    }

    private fun setupRecyclerView() {
        historyAdapter = HistoryAdapter(emptyList()) { recipe ->
            val bundle = Bundle().apply { putSerializable("recipe_history", recipe) }
            findNavController().navigate(R.id.action_historyFragment_to_recipeDetailsFragment, bundle)
        }
        binding.historyRecyclerView.apply {
            layoutManager = LinearLayoutManager(requireContext())
            adapter = historyAdapter
        }
    }

    @SuppressLint("SetTextI18n")
    private fun observeData() {
        viewLifecycleOwner.lifecycleScope.launch {
            viewLifecycleOwner.repeatOnLifecycle(Lifecycle.State.STARTED) {

                launch {
                    authViewModel.userCoins.collect { binding.txtCoinBalance.text = "$it Coins" }
                }

                launch {
                    combine(recipeViewModel.recipes, recipeViewModel.unlockedRecipes) { recipes, ids ->
                        if (recipes is Resource.Success) {
                            recipes.data?.filter { ids.contains(it.id) } ?: emptyList()
                        } else emptyList()
                    }.collect { filteredList ->
                        historyAdapter.updateData(filteredList)

                        binding.txtMasteredCount.text = "YOU'VE MASTERED ${filteredList.size} RECIPES"
                        binding.txtNoHistory.visibility = if (filteredList.isEmpty()) View.VISIBLE else View.GONE
                    }
                }
            }
        }
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}