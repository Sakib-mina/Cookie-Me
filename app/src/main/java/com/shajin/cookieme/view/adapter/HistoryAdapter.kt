package com.shajin.cookieme.view.adapter

import android.annotation.SuppressLint
import android.graphics.Color
import android.util.Base64
import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.recyclerview.widget.RecyclerView
import androidx.swiperefreshlayout.widget.CircularProgressDrawable
import com.bumptech.glide.Glide
import com.bumptech.glide.load.resource.drawable.DrawableTransitionOptions
import com.shajin.cookieme.R
import com.shajin.cookieme.data.model.RecipeModel
import com.shajin.cookieme.databinding.ItemHistoryBinding

class HistoryAdapter(
    private var list: List<RecipeModel>,
    private val onRecipeClick: (RecipeModel) -> Unit
) : RecyclerView.Adapter<HistoryAdapter.ViewHolder>() {

    inner class ViewHolder(val binding: ItemHistoryBinding) : RecyclerView.ViewHolder(binding.root)

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): ViewHolder {
        val binding = ItemHistoryBinding.inflate(LayoutInflater.from(parent.context), parent, false)
        return ViewHolder(binding)
    }

    @SuppressLint("SetTextI18n")
    override fun onBindViewHolder(holder: ViewHolder, position: Int) {
        val recipe = list[position]
        holder.binding.apply {
            txtRecipeNameHistory.text = recipe.title
            txtTimeHistory.text = "${recipe.time} MINS"
            txtStatusTag.text = "MASTERED"

            val loader = CircularProgressDrawable(holder.itemView.context).apply {
                strokeWidth = 5f
                centerRadius = 30f
                setColorSchemeColors(Color.parseColor("#A678FF"))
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
            } catch (e: Exception) {
                recipe.imageUrl
            }

            Glide.with(root.context)
                .load(imageSource)
                .placeholder(loader)
                .transition(DrawableTransitionOptions.withCrossFade())
                .error(R.drawable.logo)
                .centerCrop()
                .into(imgRecipeHistory)

            root.setOnClickListener {
                it.performHapticFeedback(android.view.HapticFeedbackConstants.VIRTUAL_KEY)
                onRecipeClick(recipe)
            }
        }
    }

    override fun getItemCount() = list.size

    fun updateData(newList: List<RecipeModel>) {
        list = newList
        notifyDataSetChanged()
    }
}