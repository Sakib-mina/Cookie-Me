package com.shajin.cookieme.core.utils

import com.shajin.cookieme.data.model.RecipeModel

/**
 * A centralized data holder for managing the currently selected recipe state.
 */
object RecipeDataHolder {

    /**
     * Holds the reference to the [RecipeModel] selected by the user.
     */
    var selectedRecipe: RecipeModel? = null

    /**
     * Clears the current selection.
     */
    fun clear() {
        selectedRecipe = null
    }
}