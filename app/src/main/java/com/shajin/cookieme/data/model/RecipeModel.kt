package com.shajin.cookieme.data.model

import com.google.firebase.firestore.PropertyName
import java.io.Serializable

/**
 * Represents a Recipe entity.
 * * This data class is used for both local processing and as a schema definition
 * for Firebase Firestore documents.
 * * @property id Unique identifier (usually the Firestore Document ID).
 * @property title Descriptive name of the recipe.
 * @property imageUrl URL pointing to the remote storage location of the recipe image.
 * @property category The culinary category (e.g., "Breakfast", "Vegan").
 * @property difficulty Level of expertise required (e.g., "Easy", "Expert").
 * @property time Estimated duration for preparation and cooking.
 * @property calories Nutritional energy value per serving.
 * @property ingredients List of required items for the recipe.
 * @property instructions Step-by-step preparation guide.
 * @property isPremium Flag indicating if the content is restricted to paid users.
 * Mapped specifically for Firestore naming conventions.
 * @property createdAt Epoch timestamp representing the creation time of the record.
 */
data class RecipeModel(
    val id: String = "",
    val title: String = "",
    val imageUrl: String = "",
    val category: String = "",
    val difficulty: String = "",
    val time: String = "",
    val calories: String = "",
    val ingredients: List<String> = emptyList(),
    val instructions: String = "",

    /* * Firestore Field Mapping:
     * Uses @PropertyName to ensure the 'is' prefix is preserved correctly
     * during automated POJO serialization/deserialization.
     */
    @get:PropertyName("isPremium")
    @set:PropertyName("isPremium")
    var isPremium: Boolean = false,

    val createdAt: Long = System.currentTimeMillis()
) : Serializable