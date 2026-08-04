package com.shajin.cookieme.view.ui.dashboard

import android.os.Bundle
import android.util.TypedValue
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.LinearLayout
import android.widget.TextView
import android.widget.Toast
import androidx.core.content.ContextCompat
import androidx.core.view.setPadding
import androidx.fragment.app.Fragment
import androidx.fragment.app.viewModels
import androidx.lifecycle.lifecycleScope
import com.google.android.material.card.MaterialCardView
import com.shajin.cookieme.R
import com.shajin.cookieme.core.utils.Resource
import com.shajin.cookieme.databinding.FragmentGiftBinding
import com.shajin.cookieme.view.viewModel.AuthViewModel
import dagger.hilt.android.AndroidEntryPoint
import kotlinx.coroutines.flow.collectLatest
import kotlinx.coroutines.launch

@AndroidEntryPoint
class GiftFragment : Fragment() {

    private var _binding: FragmentGiftBinding? = null
    private val binding get() = _binding!!

    private val viewModel: AuthViewModel by viewModels()

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        _binding = FragmentGiftBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        setupGiftLogic()
        setupKitchenHacks()
        viewModel.fetchUserCoins()
    }

    private fun setupGiftLogic() {
        binding.btnSendGift.setOnClickListener {
            val email = binding.etRecipientEmail.text.toString().trim()
            val amountStr = binding.etCoinAmount.text.toString().trim()

            if (email.isEmpty()) {
                binding.tlRecipientEmail.error = "Enter recipient email"
                return@setOnClickListener
            }
            binding.tlRecipientEmail.error = null

            if (amountStr.isEmpty()) {
                binding.tlCoinAmount.error = "Enter coin amount"
                return@setOnClickListener
            }
            val amount = amountStr.toIntOrNull() ?: 0
            if (amount <= 0) {
                binding.tlCoinAmount.error = "Amount must be greater than 0"
                return@setOnClickListener
            }
            binding.tlCoinAmount.error = null

            if (amount > viewModel.userCoins.value) {
                Toast.makeText(requireContext(), "Insufficient coins! You have ${viewModel.userCoins.value} CPS", Toast.LENGTH_SHORT).show()
                return@setOnClickListener
            }

            viewModel.giftCoins(email, amount)
        }

        viewLifecycleOwner.lifecycleScope.launch {
            viewModel.giftState.collectLatest { resource ->
                when (resource) {
                    is Resource.Loading -> {
                        binding.btnSendGift.isEnabled = false
                        binding.giftProgressBar.visibility = View.VISIBLE
                    }
                    is Resource.Success -> {
                        binding.btnSendGift.isEnabled = true
                        binding.giftProgressBar.visibility = View.GONE
                        binding.etRecipientEmail.text?.clear()
                        binding.etCoinAmount.text?.clear()
                        Toast.makeText(requireContext(), "Coins gifted successfully!", Toast.LENGTH_LONG).show()
                        viewModel.resetGiftState()
                        viewModel.fetchUserCoins() // Refresh balance
                    }
                    is Resource.Error -> {
                        binding.btnSendGift.isEnabled = true
                        binding.giftProgressBar.visibility = View.GONE
                        Toast.makeText(requireContext(), resource.message, Toast.LENGTH_LONG).show()
                        viewModel.resetGiftState()
                    }
                    else -> {}
                }
            }
        }
    }

    private fun setupKitchenHacks() {
        val hacks = listOf(
            "১. ঝোল তরকারিতে লবণ বেশি হলে আলু কেটে দিয়ে দিন।",
            "২. ঝাল বেশি হলে সামান্য টক দই বা লেবুর রস মেশান।",
            "৩. সুপ বা দালে লবণ বেশি হলে আটা গোল্লা করে দিন।",
            "৪. অতিরিক্ত ঝাল কমাতে সামান্য চিনি বা গুড় যোগ করুন।",
            "৫. ভুনা মাংস বা ভাজিতে লবণ বেশি হলে ব্রেড ক্রাম্বস বা টোস্ট বিস্কুটের গুঁড়ো দিন।",
            "৬. ঝাল কমাতে নারিকেলের দুধ ব্যবহার করুন।",
            "৭. লবণের কড়া ভাব কমাতে একটু দুধ মেশাতে পারেন।",
            "৮. ঝাল বেশি হলে টমেটো কেচাপ বা পিউরি যোগ করুন।",
            "৯. লবণ কমাতে সবজির পরিমাণ বাড়িয়ে দিন।",
            "১০. ঝাল কমাতে সামান্য ঘি বা মাখন যোগ করুন।",
            "১১. ঝোল তরকারিতে লবণ বেশি হলে ভাজা পেঁয়াজ (বেরেস্তা) দিন।",
            "১২. ঝাল বেশি হলে মটরশুঁটি বা পনিরের টুকরো দিন।",
            "১৩. মাছের তরকারিতে লবণ বেশি হলে একটু কাঁচা দুধ দিন।",
            "১৪. মাংসের ঝাল কমাতে বড় টুকরো করে কাটা পেঁপে দিন।",
            "১৫. অতিরিক্ত লবণ কমাতে সামান্য ভিনেগার ও চিনি মিশিয়ে দিন।"
        )

        val margin = dpToPx(8f)
        val corner = dpToPx(12f).toFloat()
        val stroke = dpToPx(1f)
        val paddingVal = dpToPx(16f)

        hacks.forEach { hack ->
            val card = MaterialCardView(requireContext()).apply {
                val params = LinearLayout.LayoutParams(
                    LinearLayout.LayoutParams.MATCH_PARENT,
                    LinearLayout.LayoutParams.WRAP_CONTENT
                )
                params.setMargins(0, 0, 0, margin)
                layoutParams = params
                radius = corner
                setCardBackgroundColor(ContextCompat.getColor(requireContext(), R.color.dark_surface))
                strokeWidth = stroke
                strokeColor = ContextCompat.getColor(requireContext(), R.color.input_bg)
                elevation = 0f
            }

            val textView = TextView(requireContext()).apply {
                layoutParams = LinearLayout.LayoutParams(
                    LinearLayout.LayoutParams.MATCH_PARENT,
                    LinearLayout.LayoutParams.WRAP_CONTENT
                )
                setPadding(paddingVal)
                text = hack
                setTextColor(ContextCompat.getColor(requireContext(), R.color.white))
                textSize = 14f
            }

            card.addView(textView)
            binding.hacksContainer.addView(card)
        }
    }

    private fun dpToPx(dp: Float): Int {
        return TypedValue.applyDimension(
            TypedValue.COMPLEX_UNIT_DIP,
            dp,
            resources.displayMetrics
        ).toInt()
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}