package com.shajin.cookieme.view.ui.dashboard

import android.annotation.SuppressLint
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
import androidx.recyclerview.widget.LinearLayoutManager
import com.google.firebase.auth.FirebaseAuth
import com.shajin.cookieme.core.utils.Resource
import com.shajin.cookieme.databinding.FragmentFavoriteBinding
import com.shajin.cookieme.view.adapter.RecipeAdapter
import com.shajin.cookieme.view.viewModel.AdminRecipeViewModel
import dagger.hilt.android.AndroidEntryPoint
import kotlinx.coroutines.launch

@AndroidEntryPoint
class FavoriteFragment : Fragment() {

    private var _binding: FragmentFavoriteBinding? = null
    private val binding get() = _binding!!

    private val recipeViewModel: AdminRecipeViewModel by viewModels()
    private lateinit var recipeAdapter: RecipeAdapter

    private val currentUserId: String
        get() = FirebaseAuth.getInstance().currentUser?.uid ?: ""

    override fun onCreateView(inflater: LayoutInflater, container: ViewGroup?, savedInstanceState: Bundle?): View {
        _binding = FragmentFavoriteBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        setupRecyclerView()
        if (currentUserId.isNotEmpty()) {
            recipeViewModel.getFavoriteRecipes(currentUserId)
        }
        observeFavorites()
    }

    private fun setupRecyclerView() {
        recipeAdapter = RecipeAdapter(
            recipeList = emptyList(),
            favoriteIds = emptySet(),
            onRecipeClick = { recipe ->
                val bundle = Bundle().apply { putSerializable("recipe", recipe) }
            },
            onFavoriteClick = { recipe, isFav ->
                recipeViewModel.toggleFavorite(currentUserId, recipe, isFav)
            }
        )

        binding.rvFavorites.apply {
            layoutManager = LinearLayoutManager(requireContext())
            adapter = recipeAdapter
        }
    }

    @SuppressLint("SetTextI18n")
    private fun observeFavorites() {
        viewLifecycleOwner.lifecycleScope.launch {
            viewLifecycleOwner.repeatOnLifecycle(Lifecycle.State.STARTED) {
                recipeViewModel.favorites.collect { resource ->
                    when (resource) {
                        is Resource.Loading -> binding.favProgressBar.visibility = View.VISIBLE
                        is Resource.Success -> {
                            binding.favProgressBar.visibility = View.GONE
                            val list = resource.data ?: emptyList()

                            if (list.isEmpty()) {
                                binding.layoutEmpty.visibility = View.VISIBLE
                                binding.rvFavorites.visibility = View.GONE
                            } else {
                                binding.layoutEmpty.visibility = View.GONE
                                binding.rvFavorites.visibility = View.VISIBLE
                                val favIds = list.map { it.id }.toSet()
                                recipeAdapter.updateData(list, favIds)
                            }
                            binding.txtFavCount.text = "${list.size} recipes saved"
                        }
                        is Resource.Error -> {
                            binding.favProgressBar.visibility = View.GONE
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