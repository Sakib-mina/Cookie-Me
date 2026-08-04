package com.shajin.cookieme.view.adapter

import android.annotation.SuppressLint
import android.graphics.Color
import android.text.format.DateUtils
import android.util.Base64
import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.core.content.ContextCompat
import androidx.recyclerview.widget.RecyclerView
import androidx.swiperefreshlayout.widget.CircularProgressDrawable
import com.bumptech.glide.Glide
import com.bumptech.glide.load.resource.drawable.DrawableTransitionOptions
import com.shajin.cookieme.R
import com.shajin.cookieme.data.model.GiftHistoryModel
import com.shajin.cookieme.data.model.RecipeModel
import com.shajin.cookieme.databinding.ItemGiftHistoryBinding
import com.shajin.cookieme.databinding.ItemHistoryBinding

class HistoryAdapter(
    private var items: List<Any>,
    private val currentUserId: String,
    private val onRecipeClick: (RecipeModel) -> Unit
) : RecyclerView.Adapter<RecyclerView.ViewHolder>() {

    companion object {
        private const val TYPE_RECIPE = 1
        private const val TYPE_GIFT = 2
    }

    override fun getItemViewType(position: Int): Int {
        return when (items[position]) {
            is RecipeModel -> TYPE_RECIPE
            is GiftHistoryModel -> TYPE_GIFT
            else -> throw IllegalArgumentException("Unknown item type")
        }
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): RecyclerView.ViewHolder {
        return when (viewType) {
            TYPE_RECIPE -> {
                val binding = ItemHistoryBinding.inflate(LayoutInflater.from(parent.context), parent, false)
                RecipeViewHolder(binding)
            }
            TYPE_GIFT -> {
                val binding = ItemGiftHistoryBinding.inflate(LayoutInflater.from(parent.context), parent, false)
                GiftViewHolder(binding)
            }
            else -> throw IllegalArgumentException("Unknown view type")
        }
    }

    override fun onBindViewHolder(holder: RecyclerView.ViewHolder, position: Int) {
        when (val item = items[position]) {
            is RecipeModel -> (holder as RecipeViewHolder).bind(item)
            is GiftHistoryModel -> (holder as GiftViewHolder).bind(item)
        }
    }

    override fun getItemCount() = items.size

    @SuppressLint("NotifyDataSetChanged")
    fun updateData(newList: List<Any>) {
        items = newList
        notifyDataSetChanged()
    }

    inner class RecipeViewHolder(private val binding: ItemHistoryBinding) : RecyclerView.ViewHolder(binding.root) {
        @SuppressLint("SetTextI18n")
        fun bind(recipe: RecipeModel) {
            binding.apply {
                txtRecipeNameHistory.text = recipe.title
                txtTimeHistory.text = "${recipe.time} MINS"
                txtStatusTag.text = "MASTERED"

                val loader = CircularProgressDrawable(root.context).apply {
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
    }

    inner class GiftViewHolder(private val binding: ItemGiftHistoryBinding) : RecyclerView.ViewHolder(binding.root) {
        @SuppressLint("SetTextI18n")
        fun bind(gift: GiftHistoryModel) {
            binding.apply {
                val isSent = gift.senderUid == currentUserId
                if (isSent) {
                    txtGiftTitle.text = "Sent to ${gift.recipientEmail}"
                    txtGiftAmount.text = "- ${gift.amount} CPS"
                    txtGiftAmount.setTextColor(ContextCompat.getColor(root.context, R.color.white))
                    imgGiftIcon.setImageResource(R.drawable.ic_gift)
                } else {
                    txtGiftTitle.text = "Received from ${gift.senderEmail}"
                    txtGiftAmount.text = "+ ${gift.amount} CPS"
                    txtGiftAmount.setTextColor(ContextCompat.getColor(root.context, R.color.yellow_primary))
                    imgGiftIcon.setImageResource(R.drawable.ic_coin_pack)
                }

                txtGiftTime.text = DateUtils.getRelativeTimeSpanString(
                    gift.timestamp,
                    System.currentTimeMillis(),
                    DateUtils.MINUTE_IN_MILLIS
                )
            }
        }
    }
}