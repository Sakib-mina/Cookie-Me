package com.shajin.cookieme.view.ui.dashboard

import android.annotation.SuppressLint
import android.os.Bundle
import android.util.Base64
import android.view.View
import android.widget.Toast
import androidx.fragment.app.Fragment
import androidx.recyclerview.widget.LinearLayoutManager
import com.bumptech.glide.Glide
import com.bumptech.glide.load.resource.drawable.DrawableTransitionOptions
import com.shajin.cookieme.R
import com.shajin.cookieme.data.model.RecipeModel
import com.shajin.cookieme.databinding.FragmentRecipeDetailsBinding
import com.shajin.cookieme.view.adapter.IngredientsAdapter
import com.shajin.cookieme.view.adapter.StepsAdapter
import com.shajin.cookieme.view.ui.bottomSheet.CookingModeBottomSheet
import dagger.hilt.android.AndroidEntryPoint

@AndroidEntryPoint
class RecipeDetailsFragment : Fragment(R.layout.fragment_recipe_details) {

    private var _binding: FragmentRecipeDetailsBinding? = null
    private val binding get() = _binding!!

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        _binding = FragmentRecipeDetailsBinding.bind(view)

        @Suppress("DEPRECATION")
        val recipe = (arguments?.getSerializable("recipe") as? RecipeModel)
            ?: (arguments?.getSerializable("recipe_history") as? RecipeModel)
            ?: (arguments?.getSerializable("recipe_data") as? RecipeModel)

        if (recipe != null) {
            setupToolbar()
            bindRecipeData(recipe)
            setupStartCookingButton(recipe)
            binding.btnStartCooking.visibility = View.VISIBLE
        } else {
            Toast.makeText(requireContext(), "Recipe data not found!", Toast.LENGTH_SHORT).show()
        }
    }

    @SuppressLint("SetTextI18n")
    private fun bindRecipeData(recipe: RecipeModel) {
        binding.apply {
            // Image Loading Logic (Base64/URL)
            val imageSource: Any = if (recipe.imageUrl.startsWith("data:image") || recipe.imageUrl.length > 200) {
                try {
                    val cleanBase64 = if (recipe.imageUrl.contains(",")) {
                        recipe.imageUrl.substringAfter(",")
                    } else { recipe.imageUrl }
                    Base64.decode(cleanBase64, Base64.DEFAULT)
                } catch (e: Exception) { recipe.imageUrl }
            } else { recipe.imageUrl }

            Glide.with(requireContext())
                .load(imageSource)
                .transition(DrawableTransitionOptions.withCrossFade())
                .error(R.drawable.logo)
                .centerCrop()
                .into(imgRecipeCover)

            txtRecipeTitle.text = recipe.title
            txtCategoryBadge.text = recipe.category.uppercase()
            txtTime.text = "${recipe.time} Mins"
            txtDifficulty.text = recipe.difficulty
            txtCalories.text = "${recipe.calories} Cal"

            rvIngredients.apply {
                layoutManager = LinearLayoutManager(requireContext(), LinearLayoutManager.VERTICAL, false)
                adapter = IngredientsAdapter(recipe.ingredients)
                isNestedScrollingEnabled = false
            }

            val stepsList = recipe.instructions.split("\n").filter { it.isNotBlank() }
            rvSteps.apply {
                layoutManager = LinearLayoutManager(requireContext())
                adapter = StepsAdapter(stepsList)
                isNestedScrollingEnabled = false
            }
        }
    }

    private fun setupStartCookingButton(recipe: RecipeModel) {
        binding.btnStartCooking.setOnClickListener {
            it.performHapticFeedback(android.view.HapticFeedbackConstants.VIRTUAL_KEY)
            val stepsList = recipe.instructions.split("\n").filter { it.isNotBlank() }
            if (stepsList.isNotEmpty()) {
                val cookingSheet = CookingModeBottomSheet.newInstance(ArrayList(stepsList))
                cookingSheet.show(childFragmentManager, "CookingMode")
            } else {
                Toast.makeText(context, "No instructions available", Toast.LENGTH_SHORT).show()
            }
        }
    }

    private fun setupToolbar() {
        binding.toolbar.setNavigationOnClickListener {
            requireActivity().onBackPressedDispatcher.onBackPressed()
        }
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}