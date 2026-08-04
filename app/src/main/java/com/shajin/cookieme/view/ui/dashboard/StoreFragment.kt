package com.shajin.cookieme.view.ui.dashboard

import android.annotation.SuppressLint
import android.os.Bundle
import android.util.Log
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Toast
import androidx.fragment.app.Fragment
import androidx.fragment.app.viewModels
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.lifecycleScope
import androidx.lifecycle.repeatOnLifecycle
import com.android.billingclient.api.*
import com.shajin.cookieme.databinding.FragmentStoreBinding
import com.shajin.cookieme.view.viewModel.AuthViewModel
import dagger.hilt.android.AndroidEntryPoint
import kotlinx.coroutines.launch

@AndroidEntryPoint
class StoreFragment : Fragment() {
    private var _binding: FragmentStoreBinding? = null
    private val binding get() = _binding!!
    private val viewModel: AuthViewModel by viewModels()

    private lateinit var billingClient: BillingClient

    override fun onCreateView(inflater: LayoutInflater, container: ViewGroup?, savedInstanceState: Bundle?): View {
        _binding = FragmentStoreBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        setupBillingClient()
        setupUserInfo()
        observeCoins()
        setupClickListeners()
        viewModel.fetchUserCoins()
    }

    private fun setupBillingClient() {
        billingClient = BillingClient.newBuilder(requireContext())
            .setListener { billingResult, purchases ->
                if (billingResult.responseCode == BillingClient.BillingResponseCode.OK && purchases != null) {
                    for (purchase in purchases) {
                        if (purchase.purchaseState == Purchase.PurchaseState.PURCHASED) {
                            handlePurchase(purchase)
                        }
                    }
                } else if (billingResult.responseCode == BillingClient.BillingResponseCode.USER_CANCELED) {
                    Toast.makeText(context, "Purchase Cancelled", Toast.LENGTH_SHORT).show()
                }
            }
            .enablePendingPurchases(PendingPurchasesParams.newBuilder().enableOneTimeProducts().build())
            .enableAutoServiceReconnection()
            .build()

        connectToGooglePlay()
    }

    private fun connectToGooglePlay() {
        billingClient.startConnection(object : BillingClientStateListener {
            override fun onBillingSetupFinished(billingResult: BillingResult) {
                if (billingResult.responseCode == BillingClient.BillingResponseCode.OK) {
                    Log.d("Billing", "Successfully connected to Google Play")
                } else {
                    Log.e("Billing", "Failed to connect: ${billingResult.debugMessage}")
                }
            }
            override fun onBillingServiceDisconnected() {
                Log.w("Billing", "Billing service disconnected")
            }
        })
    }

    private fun setupClickListeners() {
        binding.apply {
            btn50coins.setOnClickListener { launchPurchaseFlow("coin_pack_52") }
            btn100coins.setOnClickListener { launchPurchaseFlow("coin_pack_100") }
            btn120coins.setOnClickListener { launchPurchaseFlow("coin_pack_120") }
            btn200coins.setOnClickListener { launchPurchaseFlow("coin_pack_200") }
            btn225coins.setOnClickListener { launchPurchaseFlow("coin_pack_225") }
            btn300coins.setOnClickListener { launchPurchaseFlow("coin_pack_300") }
            btn320coins.setOnClickListener { launchPurchaseFlow("coin_pack_320") }
            btn400coins.setOnClickListener { launchPurchaseFlow("coin_pack_400") }
            btn500coins.setOnClickListener { launchPurchaseFlow("coin_pack_500") }
            btn1000coins.setOnClickListener { launchPurchaseFlow("coin_pack_1000") }
        }
    }

    private fun launchPurchaseFlow(productId: String) {
        if (!billingClient.isReady) {
            connectToGooglePlay()
            Toast.makeText(context, "Billing not ready. Try again.", Toast.LENGTH_SHORT).show()
            return
        }

        val productList = listOf(
            QueryProductDetailsParams.Product.newBuilder()
                .setProductId(productId)
                .setProductType(BillingClient.ProductType.INAPP)
                .build()
        )

        val params = QueryProductDetailsParams.newBuilder().setProductList(productList).build()

        billingClient.queryProductDetailsAsync(params) { billingResult, queryProductDetailsResult ->
            val productDetailsList = queryProductDetailsResult.productDetailsList
            activity?.runOnUiThread {
                if (billingResult.responseCode == BillingClient.BillingResponseCode.OK && productDetailsList.isNotEmpty()) {
                    val billingFlowParams = BillingFlowParams.newBuilder()
                        .setProductDetailsParamsList(listOf(
                            BillingFlowParams.ProductDetailsParams.newBuilder()
                                .setProductDetails(productDetailsList[0])
                                .build()
                        )).build()

                    billingClient.launchBillingFlow(requireActivity(), billingFlowParams)
                } else {
                    Log.e("Billing", "Error fetching products: ${billingResult.debugMessage}")
                    Toast.makeText(context, "Item not found in Google Play Store!", Toast.LENGTH_SHORT).show()
                }
            }
        }
    }

    private fun handlePurchase(purchase: Purchase) {
        val consumeParams = ConsumeParams.newBuilder()
            .setPurchaseToken(purchase.purchaseToken)
            .build()

        billingClient.consumeAsync(consumeParams) { billingResult, _ ->
            if (billingResult.responseCode == BillingClient.BillingResponseCode.OK) {
                val productId = purchase.products[0]
                val coinsToAdd = getCoinsFromId(productId)

                activity?.runOnUiThread {
                    updateUserCoins(coinsToAdd)
                }
            }
        }
    }

    private fun getCoinsFromId(productId: String): Int {
        return when (productId) {
            "coin_pack_52" -> 50
            "coin_pack_100" -> 100
            "coin_pack_120" -> 120
            "coin_pack_200" -> 200
            "coin_pack_225" -> 225
            "coin_pack_300" -> 300
            "coin_pack_320" -> 320
            "coin_pack_400" -> 400
            "coin_pack_500" -> 500
            "coin_pack_1000" -> 1000
            else -> 0
        }
    }

    private fun updateUserCoins(addedCoins: Int) {
        val currentBalance = viewModel.userCoins.value
        viewModel.updateUserCoins(currentBalance + addedCoins)
        Toast.makeText(requireContext(), "Success! $addedCoins coins added.", Toast.LENGTH_LONG).show()
    }

    private fun setupUserInfo() {
        val user = viewModel.getCurrentUser()
        user?.let {
            val name = if (it.isAnonymous) "Guest" else it.displayName ?: it.email?.split("@")?.get(0) ?: "User"
            binding.userProfile.text = name.trim().take(1).uppercase()
        }
    }

    @SuppressLint("SetTextI18n")
    private fun observeCoins() {
        viewLifecycleOwner.lifecycleScope.launch {
            viewLifecycleOwner.repeatOnLifecycle(Lifecycle.State.STARTED) {
                viewModel.userCoins.collect { coinBalance ->
                    binding.txtCoinBalance.text = "$coinBalance CPS"
                }
            }
        }
    }

    override fun onDestroyView() {
        super.onDestroyView()
        if (::billingClient.isInitialized) {
            billingClient.endConnection()
        }
        _binding = null
    }
}