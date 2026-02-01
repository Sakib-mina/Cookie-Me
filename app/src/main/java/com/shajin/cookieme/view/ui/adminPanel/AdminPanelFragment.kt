package com.shajin.cookieme.view.ui.adminPanel

import android.content.Intent
import android.os.Bundle
import android.text.Editable
import android.text.TextWatcher
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Toast
import androidx.appcompat.app.AlertDialog
import androidx.fragment.app.Fragment
import androidx.fragment.app.viewModels
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.lifecycleScope
import androidx.lifecycle.repeatOnLifecycle
import androidx.navigation.fragment.findNavController
import androidx.recyclerview.widget.LinearLayoutManager
import com.shajin.cookieme.R
import com.shajin.cookieme.core.utils.RecipeDataHolder
import com.shajin.cookieme.core.utils.Resource
import com.shajin.cookieme.data.model.RecipeModel
import com.shajin.cookieme.databinding.FragmentAdminPanelBinding
import com.shajin.cookieme.view.adapter.AdminRecipeAdapter
import com.shajin.cookieme.view.ui.hostActivity.DashboardActivity
import com.shajin.cookieme.view.viewModel.AdminRecipeViewModel
import dagger.hilt.android.AndroidEntryPoint
import kotlinx.coroutines.flow.collectLatest
import kotlinx.coroutines.launch

@AndroidEntryPoint
class AdminPanelFragment : Fragment() {

    private var _binding: FragmentAdminPanelBinding? = null
    private val binding get() = _binding!!

    private val viewModel: AdminRecipeViewModel by viewModels()
    private lateinit var recipeAdapter: AdminRecipeAdapter
    private var fullRecipeList = listOf<RecipeModel>()

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        _binding = FragmentAdminPanelBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        setupRecyclerView()
        setupSearch()
        observeViewModel()

        viewModel.getAllRecipes()

        binding.fabAddRecipe.setOnClickListener {
            findNavController().navigate(R.id.action_adminPanelFragment_to_adminAddRecipeFragment)
        }
    }

    private fun setupRecyclerView() {
        recipeAdapter = AdminRecipeAdapter(
            recipes = mutableListOf(),
            onItemClick = { recipe ->
                RecipeDataHolder.selectedRecipe = recipe
                val intent = Intent(requireContext(), DashboardActivity::class.java)
                startActivity(intent)
            },
            onEditClick = { recipe ->
                val bundle = Bundle().apply { putSerializable("recipe_data", recipe) }
                findNavController().navigate(R.id.action_adminPanelFragment_to_adminAddRecipeFragment, bundle)
            },
            onDeleteClick = { recipe -> showDeleteConfirmation(recipe) }
        )
        binding.rvRecipes.apply {
            layoutManager = LinearLayoutManager(requireContext())
            adapter = recipeAdapter
        }
    }

    private fun showDeleteConfirmation(recipe: RecipeModel) {
        AlertDialog.Builder(requireContext())
            .setTitle("Delete Recipe")
            .setMessage("Are you sure you want to delete ${recipe.title}?")
            .setPositiveButton("Delete") { _, _ ->
                viewModel.deleteRecipe(recipe.id)
            }
            .setNegativeButton("Cancel", null)
            .show()
    }

    private fun observeViewModel() {
        viewLifecycleOwner.lifecycleScope.launch {
            viewLifecycleOwner.repeatOnLifecycle(Lifecycle.State.STARTED) {
                launch {
                    viewModel.recipes.collectLatest { resource ->
                        when (resource) {
                            is Resource.Success -> {
                                val list = resource.data ?: emptyList()
                                fullRecipeList = list
                                recipeAdapter.updateList(list)
                                binding.txtTotalRecipes.text = list.size.toString()
                            }
                            is Resource.Error -> {
                                Toast.makeText(requireContext(), resource.message, Toast.LENGTH_SHORT).show()
                            }
                            else -> Unit
                        }
                    }
                }

                launch {
                    viewModel.deleteState.collectLatest { resource ->
                        when (resource) {
                            is Resource.Loading -> {

                            }
                            is Resource.Success -> {
                                Toast.makeText(requireContext(), "Recipe Deleted!", Toast.LENGTH_SHORT).show()
                                viewModel.resetDeleteState()
                            }
                            is Resource.Error -> {
                                Toast.makeText(requireContext(), resource.message, Toast.LENGTH_SHORT).show()
                                viewModel.resetDeleteState()
                            }
                            else -> Unit
                        }
                    }
                }
            }
        }
    }

    private fun setupSearch() {
        binding.searchRecipes.addTextChangedListener(object : TextWatcher {
            override fun beforeTextChanged(s: CharSequence?, start: Int, count: Int, after: Int) {}
            override fun onTextChanged(s: CharSequence?, start: Int, before: Int, count: Int) {
                filterRecipes(s.toString())
            }
            override fun afterTextChanged(s: Editable?) {}
        })
    }

    private fun filterRecipes(query: String) {
        val filteredList = if (query.isEmpty()) {
            fullRecipeList
        } else {
            fullRecipeList.filter {
                it.title.contains(query, ignoreCase = true) ||
                        it.category.contains(query, ignoreCase = true)
            }
        }
        recipeAdapter.updateList(filteredList)
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}