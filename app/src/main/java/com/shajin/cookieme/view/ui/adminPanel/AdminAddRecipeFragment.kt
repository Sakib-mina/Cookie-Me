package com.shajin.cookieme.view.ui.adminPanel

import android.annotation.SuppressLint
import android.app.Activity
import android.content.Intent
import android.content.res.ColorStateList
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.graphics.Color
import android.net.Uri
import android.os.Bundle
import android.util.Base64
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.ArrayAdapter
import android.widget.Toast
import androidx.activity.result.contract.ActivityResultContracts
import androidx.fragment.app.Fragment
import androidx.fragment.app.viewModels
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.lifecycleScope
import androidx.lifecycle.repeatOnLifecycle
import androidx.navigation.fragment.findNavController
import com.shajin.cookieme.R
import com.shajin.cookieme.core.utils.Resource
import com.shajin.cookieme.data.model.RecipeModel
import com.shajin.cookieme.databinding.FragmentAdminAddRecipeBinding
import com.shajin.cookieme.databinding.ItemIngredientInputBinding
import com.shajin.cookieme.view.viewModel.AdminRecipeViewModel
import dagger.hilt.android.AndroidEntryPoint
import kotlinx.coroutines.launch
import java.io.ByteArrayOutputStream

@AndroidEntryPoint
class AdminAddRecipeFragment : Fragment() {

    private var _binding: FragmentAdminAddRecipeBinding? = null
    private val binding get() = _binding!!
    private val viewModel: AdminRecipeViewModel by viewModels()

    private val ingredientBindings = mutableListOf<ItemIngredientInputBinding>()
    private var existingRecipe: RecipeModel? = null
    private var base64Image: String? = null

    private val imagePickerLauncher = registerForActivityResult(ActivityResultContracts.StartActivityForResult()) { result ->
        if (result.resultCode == Activity.RESULT_OK) {
            val uri = result.data?.data
            uri?.let {
                binding.imgPreview.setImageURI(it)
                binding.imgPreview.alpha = 1.0f
                binding.btnUpload.visibility = View.GONE
                base64Image = uriToBase64(it)
            }
        }
    }

    override fun onCreateView(inflater: LayoutInflater, container: ViewGroup?, savedInstanceState: Bundle?): View {
        _binding = FragmentAdminAddRecipeBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        setupSpinners()
        observeViewModel()
        setupListeners()

        @Suppress("DEPRECATION")
        existingRecipe = arguments?.getSerializable("recipe_data") as? RecipeModel

        if (existingRecipe != null) {
            setupEditMode(existingRecipe!!)
        } else {
            if (ingredientBindings.isEmpty()) addNewIngredientField()
        }
    }

    private fun setupListeners() {
        binding.apply {
            cardSelectImage.setOnClickListener {
                val intent = Intent(Intent.ACTION_PICK).apply { type = "image/*" }
                imagePickerLauncher.launch(intent)
            }
            btnAddIngredient.setOnClickListener { addNewIngredientField() }
            btnPublish.setOnClickListener { validateAndPublish() }

            switchPremium.setOnCheckedChangeListener { _, isChecked ->
                updatePremiumUI(isChecked)
            }
        }
    }

    private fun updatePremiumUI(isPremium: Boolean) {
        val color = if (isPremium) "#FAE20C" else "#50FFFFFF"
        binding.icPremium.imageTintList = ColorStateList.valueOf(Color.parseColor(color))
    }

    @SuppressLint("SetTextI18n")
    private fun setupEditMode(recipe: RecipeModel) {
        binding.apply {
            etTitle.setText(recipe.title)
            etTime.setText(recipe.time)
            etCalories.setText(recipe.calories)
            etDescription.setText(recipe.instructions)

            switchPremium.isChecked = recipe.isPremium
            updatePremiumUI(recipe.isPremium)

            btnPublish.text = "Update Recipe"

            // Spinners
            val catAdapter = spinnerCategory.adapter as? ArrayAdapter<String>
            catAdapter?.let { spinnerCategory.setSelection(it.getPosition(recipe.category)) }

            val diffAdapter = spinnerDifficulty.adapter as? ArrayAdapter<String>
            diffAdapter?.let { spinnerDifficulty.setSelection(it.getPosition(recipe.difficulty)) }

            base64Image = recipe.imageUrl
            if (!base64Image.isNullOrEmpty()) {
                decodeBase64ToImage(base64Image!!)
            }
            recipe.ingredients.forEach { addNewIngredientField(it) }
        }
    }

    private fun validateAndPublish() {
        val title = binding.etTitle.text.toString().trim()
        val time = binding.etTime.text.toString().trim()
        val calories = binding.etCalories.text.toString().trim()
        val instructions = binding.etDescription.text.toString().trim()
        val isPremiumValue = binding.switchPremium.isChecked

        val ingredients = ingredientBindings.map { it.etIngredientName.text.toString().trim() }
            .filter { it.isNotEmpty() }

        if (title.isEmpty() || ingredients.isEmpty() || base64Image == null || instructions.isEmpty()) {
            Toast.makeText(requireContext(), "Please fill all fields", Toast.LENGTH_SHORT).show()
            return
        }

        val recipe = RecipeModel(
            id = existingRecipe?.id ?: "",
            title = title,
            imageUrl = base64Image!!,
            category = binding.spinnerCategory.selectedItem.toString(),
            difficulty = binding.spinnerDifficulty.selectedItem.toString(),
            time = time,
            calories = calories,
            isPremium = isPremiumValue,
            ingredients = ingredients,
            instructions = instructions,
            createdAt = existingRecipe?.createdAt ?: System.currentTimeMillis()
        )

        viewModel.publishRecipe(recipe)
    }

    private fun addNewIngredientField(data: String = "") {
        val itemBinding = ItemIngredientInputBinding.inflate(LayoutInflater.from(requireContext()), binding.ingredientsContainer, false)
        if (data.isNotEmpty()) itemBinding.etIngredientName.setText(data)

        itemBinding.btnRemoveItem.setOnClickListener {
            if (ingredientBindings.size > 1) {
                binding.ingredientsContainer.removeView(itemBinding.root)
                ingredientBindings.remove(itemBinding)
            }
        }
        binding.ingredientsContainer.addView(itemBinding.root)
        ingredientBindings.add(itemBinding)
    }

    private fun decodeBase64ToImage(base64Str: String) {
        try {
            val imageBytes = Base64.decode(base64Str, Base64.DEFAULT)
            val bitmap = BitmapFactory.decodeByteArray(imageBytes, 0, imageBytes.size)
            binding.imgPreview.setImageBitmap(bitmap)
            binding.imgPreview.alpha = 1.0f
            binding.btnUpload.visibility = View.GONE
        } catch (e: Exception) { e.printStackTrace() }
    }

    private fun uriToBase64(uri: Uri): String? {
        return try {
            val inputStream = requireContext().contentResolver.openInputStream(uri)
            val bitmap = BitmapFactory.decodeStream(inputStream)
            val outputStream = ByteArrayOutputStream()
            bitmap.compress(Bitmap.CompressFormat.JPEG, 50, outputStream)
            val bytes = outputStream.toByteArray()
            Base64.encodeToString(bytes, Base64.DEFAULT)
        } catch (e: Exception) { null }
    }

    @SuppressLint("SetTextI18n")
    private fun observeViewModel() {
        viewLifecycleOwner.lifecycleScope.launch {
            repeatOnLifecycle(Lifecycle.State.STARTED) {
                viewModel.saveState.collect { resource ->
                    when (resource) {
                        is Resource.Loading -> {
                            binding.btnPublish.isEnabled = false
                            binding.btnPublish.text = "Processing..."
                        }
                        is Resource.Success -> {
                            Toast.makeText(requireContext(), "Recipe Saved!", Toast.LENGTH_SHORT).show()
                            viewModel.resetSaveState()
                            findNavController().popBackStack()
                        }
                        is Resource.Error -> {
                            binding.btnPublish.isEnabled = true
                            binding.btnPublish.text = if (existingRecipe != null) "Update" else "Publish"
                            Toast.makeText(requireContext(), resource.message, Toast.LENGTH_LONG).show()
                        }
                        else -> Unit
                    }
                }
            }
        }
    }

    private fun setupSpinners() {
        val categories = arrayOf("Breakfast", "Lunch", "Dinner", "Snacks", "Drinks")
        binding.spinnerCategory.adapter = ArrayAdapter(requireContext(), android.R.layout.simple_spinner_dropdown_item, categories)
        val levels = arrayOf("Easy", "Medium", "Hard")
        binding.spinnerDifficulty.adapter = ArrayAdapter(requireContext(), android.R.layout.simple_spinner_dropdown_item, levels)
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
        ingredientBindings.clear()
    }
}