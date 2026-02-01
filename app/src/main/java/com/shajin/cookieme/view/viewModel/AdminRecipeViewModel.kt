package com.shajin.cookieme.view.viewModel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.shajin.cookieme.core.utils.Resource
import com.shajin.cookieme.data.model.RecipeModel
import com.shajin.cookieme.data.repository.RecipeRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class AdminRecipeViewModel @Inject constructor(
    private val repository: RecipeRepository
) : ViewModel() {

    private val _saveState = MutableStateFlow<Resource<Boolean>>(Resource.Idle)
    val saveState: StateFlow<Resource<Boolean>> = _saveState.asStateFlow()

    private val _recipes = MutableStateFlow<Resource<List<RecipeModel>>>(Resource.Idle)
    val recipes: StateFlow<Resource<List<RecipeModel>>> = _recipes.asStateFlow()

    private val _deleteState = MutableStateFlow<Resource<Boolean>>(Resource.Idle)
    val deleteState: StateFlow<Resource<Boolean>> = _deleteState.asStateFlow()

    private val _favorites = MutableStateFlow<Resource<List<RecipeModel>>>(Resource.Idle)
    val favorites = _favorites.asStateFlow()

    // --- Unlocked Recipes Logic ---
    private val _unlockedRecipes = MutableStateFlow<Set<String>>(emptySet())
    val unlockedRecipes: StateFlow<Set<String>> = _unlockedRecipes.asStateFlow()

    init {
        getAllRecipes()
    }

    fun fetchUnlockedRecipes(userId: String) {
        viewModelScope.launch {
            repository.getUnlockedRecipes(userId).collect { result ->
                if (result is Resource.Success) {
                    _unlockedRecipes.value = result.data?.toSet() ?: emptySet()
                }
            }
        }
    }

    fun unlockRecipePermanently(userId: String, recipeId: String) {
        viewModelScope.launch {
            repository.saveUnlockedRecipe(userId, recipeId)
        }
    }

    // --- General Recipe Logic ---
    fun getAllRecipes() {
        viewModelScope.launch {
            _recipes.value = Resource.Loading()
            repository.getRecipesFlow().collect { result ->
                _recipes.value = result
            }
        }
    }

    fun publishRecipe(recipe: RecipeModel) {
        viewModelScope.launch {
            _saveState.value = Resource.Loading()
            _saveState.value = repository.saveRecipe(recipe)
        }
    }

    fun deleteRecipe(recipeId: String) {
        viewModelScope.launch {
            _deleteState.value = Resource.Loading()
            _deleteState.value = repository.deleteRecipe(recipeId)
        }
    }

    fun getFavoriteRecipes(userId: String) {
        viewModelScope.launch {
            repository.getFavoritesFlow(userId).collect { _favorites.value = it }
        }
    }

    fun toggleFavorite(userId: String, recipe: RecipeModel, isFavorite: Boolean) {
        viewModelScope.launch {
            repository.toggleFavorite(userId, recipe, isFavorite)
        }
    }

    fun resetSaveState() { _saveState.value = Resource.Idle }
    fun resetDeleteState() { _deleteState.value = Resource.Idle }
}