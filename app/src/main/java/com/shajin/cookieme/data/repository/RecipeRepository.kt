package com.shajin.cookieme.data.repository

import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.Query
import com.shajin.cookieme.core.utils.Resource
import com.shajin.cookieme.data.model.RecipeModel
import kotlinx.coroutines.channels.awaitClose
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.callbackFlow
import kotlinx.coroutines.tasks.await
import javax.inject.Inject

class RecipeRepository @Inject constructor(
    private val firestore: FirebaseFirestore
) {
    suspend fun saveRecipe(recipe: RecipeModel): Resource<Boolean> {
        return try {
            val collection = firestore.collection("Recipes")
            val id = if (recipe.id.isEmpty()) collection.document().id else recipe.id
            val finalRecipe = recipe.copy(id = id)

            collection.document(id).set(finalRecipe).await()
            Resource.Success(true)
        } catch (e: Exception) {
            Resource.Error(e.message ?: "Failed to save recipe")
        }
    }

    fun getRecipesFlow(): Flow<Resource<List<RecipeModel>>> = callbackFlow {
        val listener = firestore.collection("Recipes")
            .orderBy("createdAt", Query.Direction.DESCENDING)
            .addSnapshotListener { snapshot, error ->
                if (error != null) {
                    trySend(Resource.Error(error.message ?: "Unknown Error"))
                    return@addSnapshotListener
                }
                val recipes = snapshot?.toObjects(RecipeModel::class.java) ?: emptyList()
                trySend(Resource.Success(recipes))
            }
        awaitClose { listener.remove() }
    }

    suspend fun deleteRecipe(recipeId: String): Resource<Boolean> {
        return try {
            firestore.collection("Recipes").document(recipeId).delete().await()
            Resource.Success(true)
        } catch (e: Exception) {
            Resource.Error(e.message ?: "Delete failed")
        }
    }

    suspend fun updateRecipe(recipe: RecipeModel): Resource<Boolean> {
        return try {
            firestore.collection("Recipes").document(recipe.id).set(recipe).await()
            Resource.Success(true)
        } catch (e: Exception) {
            Resource.Error(e.message ?: "Failed to update")
        }
    }

    suspend fun toggleFavorite(userId: String, recipe: RecipeModel, isFavorite: Boolean): Resource<Boolean> {
        return try {
            val favRef = firestore.collection("Users").document(userId)
                .collection("Favorites").document(recipe.id)

            if (isFavorite) {
                favRef.set(recipe).await()
            } else {
                favRef.delete().await()
            }
            Resource.Success(true)
        } catch (e: Exception) {
            Resource.Error(e.message ?: "Failed to update favorite")
        }
    }

    fun getFavoritesFlow(userId: String): Flow<Resource<List<RecipeModel>>> = callbackFlow {
        val listener = firestore.collection("Users").document(userId)
            .collection("Favorites")
            .addSnapshotListener { snapshot, _ ->
                val recipes = snapshot?.toObjects(RecipeModel::class.java) ?: emptyList()
                trySend(Resource.Success(recipes))
            }
        awaitClose { listener.remove() }
    }

    fun getUnlockedRecipes(userId: String): Flow<Resource<List<String>>> = callbackFlow {
        val listener = firestore.collection("Users").document(userId)
            .collection("Unlocked")
            .addSnapshotListener { snapshot, error ->
                if (error != null) {
                    trySend(Resource.Error(error.message ?: "Failed to fetch"))
                    return@addSnapshotListener
                }
                val ids = snapshot?.documents?.map { it.id } ?: emptyList()
                trySend(Resource.Success(ids))
            }
        awaitClose { listener.remove() }
    }

    suspend fun saveUnlockedRecipe(userId: String, recipeId: String): Resource<Boolean> {
        return try {
            val data = mapOf("unlockedAt" to com.google.firebase.firestore.FieldValue.serverTimestamp())
            firestore.collection("Users").document(userId)
                .collection("Unlocked").document(recipeId)
                .set(data).await()
            Resource.Success(true)
        } catch (e: Exception) {
            Resource.Error(e.message ?: "Unlock failed")
        }
    }
}