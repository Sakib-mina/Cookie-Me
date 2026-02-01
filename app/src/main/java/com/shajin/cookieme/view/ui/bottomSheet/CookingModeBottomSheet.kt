package com.shajin.cookieme.view.ui.bottomSheet

import android.annotation.SuppressLint
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Toast
import com.google.android.material.bottomsheet.BottomSheetDialogFragment
import com.shajin.cookieme.R
import com.shajin.cookieme.databinding.FragmentCookingModeBinding

class CookingModeBottomSheet : BottomSheetDialogFragment() {

    private var _binding: FragmentCookingModeBinding? = null
    private val binding get() = _binding!!

    private var currentStep = 0
    private var stepsList = listOf<String>()

    companion object {
        fun newInstance(steps: List<String>): CookingModeBottomSheet {
            val fragment = CookingModeBottomSheet()
            fragment.arguments = Bundle().apply {
                putStringArrayList("steps", ArrayList(steps))
            }
            return fragment
        }
    }

    override fun onCreateView(inflater: LayoutInflater, container: ViewGroup?, savedInstanceState: Bundle?): View {
        _binding = FragmentCookingModeBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        stepsList = arguments?.getStringArrayList("steps") ?: listOf()

        if (stepsList.isNotEmpty()) {
            updateStepUI()
        }

        binding.btnNext.setOnClickListener {
            if (currentStep < stepsList.size - 1) {
                currentStep++
                updateStepUI()
            } else {
                Toast.makeText(context, "Cooking Complete! Enjoy your meal!", Toast.LENGTH_LONG).show()
                dismiss()
            }
        }

        binding.btnBack.setOnClickListener {
            if (currentStep > 0) {
                currentStep--
                updateStepUI()
            }
        }

        binding.btnClose.setOnClickListener { dismiss() }
    }

    @SuppressLint("SetTextI18n")
    private fun updateStepUI() {
        val totalSteps = stepsList.size

        binding.txtStepDesc.text = stepsList[currentStep]
        binding.txtStepCount.text = "Step ${currentStep + 1} of $totalSteps"

        binding.cookingProgress.progress = ((currentStep + 1) * 100 / totalSteps)

        if (currentStep == totalSteps - 1) {
            binding.btnNext.text = "COMPLETE"
            binding.btnNext.setIconResource(R.drawable.ic_arrow_back_24)
        } else {
            binding.btnNext.text = "NEXT"
            binding.btnNext.setIconResource(R.drawable.ic_right_arrow)
        }

        binding.btnBack.visibility = if (currentStep == 0) View.GONE else View.VISIBLE
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}