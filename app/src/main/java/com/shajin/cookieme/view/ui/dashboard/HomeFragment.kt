package com.shajin.cookieme.view.ui.dashboard

import android.app.AlertDialog
import android.os.Bundle
import android.text.Editable
import android.text.TextWatcher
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
import androidx.recyclerview.widget.LinearLayoutManager
import com.shajin.cookieme.R
import com.shajin.cookieme.core.utils.Resource
import com.shajin.cookieme.data.model.RecipeModel
import com.shajin.cookieme.databinding.FragmentHomeBinding
import com.shajin.cookieme.view.adapter.RecipeAdapter
import com.shajin.cookieme.view.viewModel.AdminRecipeViewModel
import com.shajin.cookieme.view.viewModel.AuthViewModel
import dagger.hilt.android.AndroidEntryPoint
import kotlinx.coroutines.launch

@AndroidEntryPoint
class HomeFragment : Fragment() {

    private var _binding: FragmentHomeBinding? = null
    private val binding get() = _binding!!

    private val authViewModel: AuthViewModel by viewModels()
    private val recipeViewModel: AdminRecipeViewModel by viewModels()
    private lateinit var recipeAdapter: RecipeAdapter

    private var allRecipesList = emptyList<RecipeModel>()
    private var currentFavIds = emptySet<String>()

    private val currentUserId: String
        get() = authViewModel.getCurrentUser()?.uid ?: ""

    override fun onCreateView(inflater: LayoutInflater, container: ViewGroup?, savedInstanceState: Bundle?): View {
        _binding = FragmentHomeBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        setupRecyclerView()
        observeData()
        updateHeaderUserInfo()
        setupCategoryFilter()
        setupSearch()

        authViewModel.fetchUserCoins()
        recipeViewModel.getAllRecipes()

        if (currentUserId.isNotEmpty()) {
            recipeViewModel.getFavoriteRecipes(currentUserId)
        }

        binding.topUpBtn.setOnClickListener {
            findNavController().navigate(R.id.action_homeFragment_to_storeFragment)
        }
    }

    private fun setupRecyclerView() {
        recipeAdapter = RecipeAdapter(
            recipeList = emptyList(),
            favoriteIds = emptySet(),
            onRecipeClick = { recipe ->
                if (recipe.isPremium) {
                    handlePremiumUnlock(recipe)
                } else {
                    navigateToDetails(recipe)
                }
            },
            onFavoriteClick = { recipe, isFav ->
                if (currentUserId.isNotEmpty()) {
                    recipeViewModel.toggleFavorite(currentUserId, recipe, isFav)
                } else {
                    Toast.makeText(context, "Please Login", Toast.LENGTH_SHORT).show()
                }
            }
        )

        binding.recipeRecyclerView.apply {
            layoutManager = LinearLayoutManager(requireContext())
            adapter = recipeAdapter
            setHasFixedSize(true)
        }
    }

    private fun handlePremiumUnlock(recipe: RecipeModel) {
        val currentCoins = authViewModel.userCoins.value
        val unlockCost = 25
        val userId = authViewModel.getCurrentUser()?.uid ?: ""

        if (userId.isEmpty()) {
            Toast.makeText(context, "Please login first", Toast.LENGTH_SHORT).show()
            return
        }

        AlertDialog.Builder(requireContext())
            .setTitle("Unlock Premium Recipe")
            .setMessage("This recipe costs $unlockCost coins. You currently have $currentCoins coins. Do you want to unlock it?")
            .setPositiveButton("Unlock") { _, _ ->
                if (currentCoins >= unlockCost) {
                    authViewModel.deductCoins(unlockCost) { success ->
                        if (success) {
                            recipeViewModel.unlockRecipePermanently(userId, recipe.id)
                            Toast.makeText(context, "Successfully Unlocked!", Toast.LENGTH_SHORT).show()
                            navigateToDetails(recipe)
                        } else {
                            Toast.makeText(context, "Error updating coins", Toast.LENGTH_SHORT).show()
                        }
                    }
                } else {
                    showLowBalanceDialog()
                }
            }
            .setNegativeButton("Cancel", null)
            .show()
    }

    private fun showLowBalanceDialog() {
        AlertDialog.Builder(requireContext())
            .setTitle("Insufficient Coins")
            .setMessage("You don't have enough coins to unlock this recipe. Go to store to get more coins?")
            .setPositiveButton("Go to Store") { _, _ ->
                findNavController().navigate(R.id.action_homeFragment_to_storeFragment)
            }
            .setNegativeButton("Maybe Later", null)
            .show()
    }

    private fun navigateToDetails(recipe: RecipeModel) {
        val bundle = Bundle().apply { putSerializable("recipe", recipe) }
        findNavController().navigate(R.id.action_homeFragment_to_recipeDetailsFragment, bundle)
    }

    private fun setupSearch() {
        binding.edtSearch.addTextChangedListener(object : TextWatcher {
            override fun beforeTextChanged(s: CharSequence?, start: Int, count: Int, after: Int) {}
            override fun onTextChanged(s: CharSequence?, start: Int, before: Int, count: Int) {
                applyFilters()
            }
            override fun afterTextChanged(s: Editable?) {}
        })
    }

    private fun setupCategoryFilter() {
        binding.categoryChipGroup.setOnCheckedStateChangeListener { _, _ ->
            applyFilters()
        }
    }

    private fun applyFilters() {
        val searchQuery = binding.edtSearch.text.toString().trim().lowercase()
        val checkedChipId = binding.categoryChipGroup.checkedChipId

        var filteredList = if (checkedChipId == View.NO_ID || checkedChipId == R.id.chipAll) {
            allRecipesList
        } else {
            val selectedChip = binding.categoryChipGroup.findViewById<com.google.android.material.chip.Chip>(checkedChipId)
            val category = selectedChip.text.toString()
            allRecipesList.filter { it.category.equals(category, ignoreCase = true) }
        }

        if (searchQuery.isNotEmpty()) {
            filteredList = filteredList.filter {
                it.title.lowercase().contains(searchQuery)
            }
        }

        recipeAdapter.updateData(filteredList, currentFavIds)
        handleEmptyState(filteredList.isEmpty())
    }

    private fun handleEmptyState(isEmpty: Boolean) {
        if (isEmpty) {
            binding.txtNoRecipe.visibility = View.VISIBLE
            binding.recipeRecyclerView.visibility = View.GONE
        } else {
            binding.txtNoRecipe.visibility = View.GONE
            binding.recipeRecyclerView.visibility = View.VISIBLE
        }
    }

    private fun updateHeaderUserInfo() {
        val user = authViewModel.getCurrentUser()
        user?.let {
            val name = when {
                it.isAnonymous -> "Guest Account"
                it.displayName != null && it.displayName!!.isNotEmpty() -> it.displayName!!
                else -> it.email?.split("@")?.get(0) ?: "User"
            }
            binding.txtUserName.text = "$name 👋"
        }
    }

    private fun observeData() {
        viewLifecycleOwner.lifecycleScope.launch {
            viewLifecycleOwner.repeatOnLifecycle(Lifecycle.State.STARTED) {
                authViewModel.userCoins.collect { binding.userCoins.text = it.toString() }
            }
        }

        viewLifecycleOwner.lifecycleScope.launch {
            viewLifecycleOwner.repeatOnLifecycle(Lifecycle.State.STARTED) {
                recipeViewModel.favorites.collect { resource ->
                    if (resource is Resource.Success) {
                        currentFavIds = resource.data?.map { it.id }?.toSet() ?: emptySet()
                        recipeAdapter.updateData(recipeAdapter.getRecipeList(), currentFavIds)
                    }
                }
            }
        }

        viewLifecycleOwner.lifecycleScope.launch {
            viewLifecycleOwner.repeatOnLifecycle(Lifecycle.State.STARTED) {
                recipeViewModel.recipes.collect { resource ->
                    when (resource) {
                        is Resource.Loading -> {
                            binding.homeProgressBar.visibility = View.VISIBLE
                            binding.txtNoRecipe.visibility = View.GONE
                        }
                        is Resource.Success -> {
                            binding.homeProgressBar.visibility = View.GONE
                            resource.data?.let { list ->
                                allRecipesList = list
                                applyFilters()
                            }
                        }
                        is Resource.Error -> {
                            binding.homeProgressBar.visibility = View.GONE
                            Toast.makeText(context, resource.message, Toast.LENGTH_SHORT).show()
                        }
                        else -> Unit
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