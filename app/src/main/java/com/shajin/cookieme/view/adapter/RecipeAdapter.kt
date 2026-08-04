package com.shajin.cookieme.view.adapter

import android.annotation.SuppressLint
import android.graphics.Color
import android.util.Base64
import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.recyclerview.widget.RecyclerView
import androidx.swiperefreshlayout.widget.CircularProgressDrawable
import com.bumptech.glide.Glide
import com.shajin.cookieme.R
import com.shajin.cookieme.data.model.RecipeModel
import com.shajin.cookieme.databinding.ItemRecipeBinding
import jp.wasabeef.glide.transformations.BlurTransformation
import androidx.core.graphics.toColorInt

class RecipeAdapter(
    private var recipeList: List<RecipeModel>,
    private var favoriteIds: Set<String> = emptySet(),
    private val onRecipeClick: (RecipeModel) -> Unit,
    private val onFavoriteClick: (RecipeModel, Boolean) -> Unit
) : RecyclerView.Adapter<RecipeAdapter.RecipeViewHolder>() {

    inner class RecipeViewHolder(val binding: ItemRecipeBinding) : RecyclerView.ViewHolder(binding.root)

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): RecipeViewHolder {
        val binding = ItemRecipeBinding.inflate(LayoutInflater.from(parent.context), parent, false)
        return RecipeViewHolder(binding)
    }

    @SuppressLint("SetTextI18n")
    override fun onBindViewHolder(holder: RecipeViewHolder, position: Int) {
        val recipe = recipeList[position]
        val binding = holder.binding

        binding.apply {
            txtTitle.text = recipe.title
            txtCategory.text = recipe.category.uppercase()
            txtTime.text = "${recipe.time} Mins"
            txtDifficulty.text = recipe.difficulty

            // Status Badge Logic
            if (recipe.isPremium) {
                paidOpt.text = "PREMIUM"
                cardPremiumBadge.setCardBackgroundColor(Color.parseColor("#CC0A0A0A"))
            } else {
                paidOpt.text = "FREE"
                cardPremiumBadge.setCardBackgroundColor(Color.parseColor("#CC2E7D32"))
            }

            val loader = CircularProgressDrawable(holder.itemView.context).apply {
                strokeWidth = 5f
                centerRadius = 30f
                setColorSchemeColors(Color.parseColor("#FFB900"))
                start()
            }

            val imageSource: Any = try {
                val imageUrl = recipe.imageUrl
                if (imageUrl.startsWith("data:image") || imageUrl.length > 500) {
                    val cleanBase64 = if (imageUrl.contains(",")) imageUrl.substringAfter(",") else imageUrl
                    Base64.decode(cleanBase64, Base64.DEFAULT)
                } else {
                    imageUrl
                }
            } catch (e: Exception) { recipe.imageUrl }

            // Glide with Blur for Premium
            val glideRequest = Glide.with(holder.itemView.context)
                .asBitmap()
                .load(imageSource)
                .placeholder(loader)
                .error(R.drawable.logo)
                .centerCrop()

            if (recipe.isPremium) {
                glideRequest.transform(BlurTransformation(25, 3)).into(imgRecipe)
            } else {
                glideRequest.into(imgRecipe)
            }

            // Favorite Logic
            val isFav = favoriteIds.contains(recipe.id)
            btnFavorite.setColorFilter(if (isFav) "#D2042D".toColorInt() else "#60FFFFFF".toColorInt())

            btnFavorite.setOnClickListener {
                it.performHapticFeedback(android.view.HapticFeedbackConstants.VIRTUAL_KEY)
                onFavoriteClick(recipe, !isFav)
            }

            root.setOnClickListener { onRecipeClick(recipe) }
        }
    }

    override fun getItemCount(): Int = recipeList.size
    fun updateData(newList: List<RecipeModel>, newFavIds: Set<String>) {
        recipeList = newList
        favoriteIds = newFavIds
        notifyDataSetChanged()
    }
    fun getRecipeList() = recipeList
}