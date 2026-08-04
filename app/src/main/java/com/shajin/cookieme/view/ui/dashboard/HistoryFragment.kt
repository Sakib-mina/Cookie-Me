package com.shajin.cookieme.view.ui.dashboard

import android.annotation.SuppressLint
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.core.content.ContextCompat
import androidx.fragment.app.Fragment
import androidx.fragment.app.viewModels
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.lifecycleScope
import androidx.lifecycle.repeatOnLifecycle
import androidx.navigation.fragment.findNavController
import androidx.recyclerview.widget.LinearLayoutManager
import com.shajin.cookieme.R
import com.shajin.cookieme.core.utils.Resource
import com.shajin.cookieme.data.model.RecipeModel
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

    private var currentTab = "Recipes"

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        _binding = FragmentHistoryBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        val currentUserId = authViewModel.getCurrentUser()?.uid ?: ""
        setupRecyclerView(currentUserId)
        setupTabs()
        observeData(currentUserId)

        recipeViewModel.getAllRecipes()
        if (currentUserId.isNotEmpty()) {
            recipeViewModel.fetchUnlockedRecipes(currentUserId)
            authViewModel.fetchGiftHistory()
        }
    }

    private fun setupTabs() {
        binding.btnRecipesTab.setOnClickListener {
            if (currentTab == "Recipes") return@setOnClickListener
            currentTab = "Recipes"
            updateTabUI()
            authViewModel.getCurrentUser()?.uid?.let { observeData(it) }
        }

        binding.btnGiftsTab.setOnClickListener {
            if (currentTab == "Gifts") return@setOnClickListener
            currentTab = "Gifts"
            updateTabUI()
            authViewModel.getCurrentUser()?.uid?.let { observeData(it) }
        }
    }

    private fun updateTabUI() {
        if (currentTab == "Recipes") {
            binding.btnRecipesTab.background = ContextCompat.getDrawable(requireContext(), R.drawable.bg_primary_button)
            binding.btnRecipesTab.backgroundTintList = ContextCompat.getColorStateList(requireContext(), R.color.yellow_primary)
            binding.btnRecipesTab.setTextColor(ContextCompat.getColor(requireContext(), R.color.black_bg))

            binding.btnGiftsTab.background = null
            binding.btnGiftsTab.setTextColor(ContextCompat.getColor(requireContext(), R.color.white))
        } else {
            binding.btnGiftsTab.background = ContextCompat.getDrawable(requireContext(), R.drawable.bg_primary_button)
            binding.btnGiftsTab.backgroundTintList = ContextCompat.getColorStateList(requireContext(), R.color.yellow_primary)
            binding.btnGiftsTab.setTextColor(ContextCompat.getColor(requireContext(), R.color.black_bg))

            binding.btnRecipesTab.background = null
            binding.btnRecipesTab.setTextColor(ContextCompat.getColor(requireContext(), R.color.white))
        }
    }

    private fun setupRecyclerView(currentUserId: String) {
        historyAdapter = HistoryAdapter(emptyList(), currentUserId) { recipe ->
            val bundle = Bundle().apply { putSerializable("recipe_data", recipe) }
            findNavController().navigate(R.id.action_historyFragment_to_recipeDetailsFragment, bundle)
        }
        binding.historyRecyclerView.apply {
            layoutManager = LinearLayoutManager(requireContext())
            adapter = historyAdapter
        }
    }

    @SuppressLint("SetTextI18n")
    private fun observeData(currentUserId: String) {
        viewLifecycleOwner.lifecycleScope.launch {
            viewLifecycleOwner.repeatOnLifecycle(Lifecycle.State.STARTED) {
                if (currentTab == "Recipes") {
                    combine(recipeViewModel.recipes, recipeViewModel.unlockedRecipes) { recipes, ids ->
                        if (recipes is Resource.Success) {
                            recipes.data?.filter { ids.contains(it.id) } ?: emptyList()
                        } else emptyList()
                    }.collect { filteredList ->
                        historyAdapter.updateData(filteredList)
                        binding.txtNoHistory.visibility = if (filteredList.isEmpty()) View.VISIBLE else View.GONE
                        binding.txtNoHistory.text = "No unlocked recipes found."
                    }
                } else {
                    authViewModel.giftHistory.collect { resource ->
                        when (resource) {
                            is Resource.Loading -> {
                                binding.historyProgressBar.visibility = View.VISIBLE
                                binding.txtNoHistory.visibility = View.GONE
                            }
                            is Resource.Success -> {
                                binding.historyProgressBar.visibility = View.GONE
                                val list = resource.data ?: emptyList()
                                historyAdapter.updateData(list)
                                binding.txtNoHistory.visibility = if (list.isEmpty()) View.VISIBLE else View.GONE
                                binding.txtNoHistory.text = "No gift transactions found."
                            }
                            is Resource.Error -> {
                                binding.historyProgressBar.visibility = View.GONE
                                binding.txtNoHistory.visibility = View.VISIBLE
                                binding.txtNoHistory.text = resource.message
                            }
                            else -> {}
                        }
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