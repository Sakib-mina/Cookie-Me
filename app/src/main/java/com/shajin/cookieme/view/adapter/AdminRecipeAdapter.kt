package com.shajin.cookieme.view.adapter

import android.annotation.SuppressLint
import android.graphics.Color
import android.util.Base64
import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.recyclerview.widget.RecyclerView
import com.bumptech.glide.Glide
import com.shajin.cookieme.R
import com.shajin.cookieme.data.model.RecipeModel
import com.shajin.cookieme.databinding.AdminItemRecipeBinding

class AdminRecipeAdapter(
    private var recipes: List<RecipeModel>,
    private val onItemClick: (RecipeModel) -> Unit,
    private val onEditClick: (RecipeModel) -> Unit,
    private val onDeleteClick: (RecipeModel) -> Unit
) : RecyclerView.Adapter<AdminRecipeAdapter.RecipeViewHolder>() {

    class RecipeViewHolder(val binding: AdminItemRecipeBinding) : RecyclerView.ViewHolder(binding.root)

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): RecipeViewHolder {
        val binding = AdminItemRecipeBinding.inflate(LayoutInflater.from(parent.context), parent, false)
        return RecipeViewHolder(binding)
    }

    @SuppressLint("SetTextI18n")
    override fun onBindViewHolder(holder: RecipeViewHolder, position: Int) {
        val recipe = recipes[position]
        holder.binding.apply {
            txtTitle.text = recipe.title
            txtCategory.text = recipe.category.uppercase()
            txtTime.text = "${recipe.time} min"
            txtDifficulty.text = recipe.difficulty

            // Premium Handle
            if (recipe.isPremium) {
                txtStatus.text = "PREMIUM"
                txtStatus.setBackgroundResource(R.drawable.bg_status_badge_premium)
                txtStatus.setTextColor(Color.WHITE)
            } else {
                txtStatus.text = "FREE"
                txtStatus.setBackgroundResource(R.drawable.bg_status_badge_free)
                txtStatus.setTextColor(Color.WHITE)
            }

            root.setOnClickListener { onItemClick(recipe) }
            btnEdit.setOnClickListener { onEditClick(recipe) }
            btnDelete.setOnClickListener { onDeleteClick(recipe) }

            try {
                if (recipe.imageUrl.isNotEmpty()) {
                    val imageBytes = Base64.decode(recipe.imageUrl, Base64.DEFAULT)
                    Glide.with(root.context)
                        .asBitmap()
                        .load(imageBytes)
                        .placeholder(R.drawable.ic_launcher_background)
                        .centerCrop()
                        .into(imgRecipe)
                }
            } catch (e: Exception) {
                imgRecipe.setImageResource(R.drawable.ic_launcher_background)
            }
        }
    }

    override fun getItemCount() = recipes.size

    @SuppressLint("NotifyDataSetChanged")
    fun updateList(newList: List<RecipeModel>) {
        recipes = newList
        notifyDataSetChanged()
    }
}