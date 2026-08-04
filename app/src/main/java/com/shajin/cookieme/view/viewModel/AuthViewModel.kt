package com.shajin.cookieme.view.viewModel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.google.firebase.auth.FirebaseUser
import com.shajin.cookieme.core.utils.Resource
import com.shajin.cookieme.data.repository.AuthRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class AuthViewModel @Inject constructor(
    private val repository: AuthRepository
) : ViewModel() {

    private val _signupState = MutableStateFlow<Resource<FirebaseUser>>(Resource.Idle)
    val signupState: StateFlow<Resource<FirebaseUser>> = _signupState

    private val _loginState = MutableStateFlow<Resource<FirebaseUser>>(Resource.Idle)
    val loginState: StateFlow<Resource<FirebaseUser>> = _loginState

    private val _currentUser = MutableStateFlow<FirebaseUser?>(null)
    val currentUser: StateFlow<FirebaseUser?> = _currentUser

    private val _userCoins = MutableStateFlow(0)
    val userCoins: StateFlow<Int> = _userCoins

    private val _giftState = MutableStateFlow<Resource<Unit>>(Resource.Idle)
    val giftState: StateFlow<Resource<Unit>> = _giftState

    private val _giftHistory = MutableStateFlow<Resource<List<com.shajin.cookieme.data.model.GiftHistoryModel>>>(Resource.Idle)
    val giftHistory = _giftHistory.asStateFlow()

    init {
        _currentUser.value = repository.getCurrentUser()
    }

    fun fetchGiftHistory() {
        val user = repository.getCurrentUser() ?: return
        viewModelScope.launch {
            _giftHistory.value = Resource.Loading()
            repository.getGiftHistory(user.uid).collect { _giftHistory.value = it }
        }
    }

    fun giftCoins(email: String, amount: Int) {
        viewModelScope.launch {
            _giftState.value = Resource.Loading()
            _giftState.value = repository.giftCoins(email, amount)
        }
    }

    fun resetGiftState() {
        _giftState.value = Resource.Idle
    }

    fun updateUserCoins(newAmount: Int) {
        val user = repository.getCurrentUser() ?: return
        viewModelScope.launch {
            repository.getUserData(user.uid).update("coins", newAmount)
        }
    }

    fun register(email: String, password: String) {
        if (email.isBlank() || password.isBlank()) {
            _signupState.value = Resource.Error("Fields cannot be empty")
            return
        }
        viewModelScope.launch {
            _signupState.value = Resource.Loading()
            val result = repository.registerUser(email, password)
            _signupState.value = result
        }
    }

    fun login(email: String, password: String) {
        if (email.isBlank() || password.isBlank()) {
            _loginState.value = Resource.Error("Email and password cannot be empty.")
            return
        }
        viewModelScope.launch {
            _loginState.value = Resource.Loading()
            val result = repository.loginUser(email, password)
            _loginState.value = result
        }
    }

    fun loginAsGuest() {
        viewModelScope.launch {
            _signupState.value = Resource.Loading()
            _signupState.value = repository.loginAsGuest()
        }
    }

    fun signInWithGoogle(idToken: String) {
        viewModelScope.launch {
            _loginState.value = Resource.Loading()
            _signupState.value = Resource.Loading()

            val result = repository.signInWithGoogle(idToken)

            _loginState.value = result
            _signupState.value = result
        }
    }

    fun fetchUserCoins() {
        val user = repository.getCurrentUser() ?: return
        val uid = user.uid

        viewModelScope.launch {
            repository.getUserData(uid).addSnapshotListener { snapshot, error ->
                if (error != null) return@addSnapshotListener

                if (snapshot != null && snapshot.exists()) {
                    val coins = snapshot.getLong("coins")?.toInt() ?: 0
                    _userCoins.value = coins
                } else {
                    _userCoins.value = 50
                    repository.getUserData(uid).set(mapOf("coins" to 50), com.google.firebase.firestore.SetOptions.merge())
                }
            }
        }
    }

    fun deductCoins(amount: Int, onComplete: (Boolean) -> Unit) {
        val user = repository.getCurrentUser() ?: return
        val newBalance = _userCoins.value - amount

        if (newBalance < 0) {
            onComplete(false)
            return
        }

        viewModelScope.launch {
            repository.getUserData(user.uid).update("coins", newBalance)
                .addOnSuccessListener { onComplete(true) }
                .addOnFailureListener { onComplete(false) }
        }
    }

    fun checkAutoLogin(): Boolean {
        return repository.getCurrentUser() != null
    }

    fun fetchUser() {
        _currentUser.value = repository.getCurrentUser()
    }

    fun getCurrentUser() = repository.getCurrentUser()
}