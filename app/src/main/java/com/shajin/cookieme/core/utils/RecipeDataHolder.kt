package com.shajin.cookieme.core.utils

import com.shajin.cookieme.data.model.RecipeModel

/**
 * A centralized data holder for managing the currently selected recipe state.
 * * This object serves as a bridge for data transfer across the application's
 * navigation graph.
 * * TODO: Consider migrating to a ViewModel-based approach or a Navigation
 * BackStack entry state if persistence across process death is required.
 */
object RecipeDataHolder {

    /**
     * Holds the reference to the [RecipeModel] selected by the user.
     * * @property selectedRecipe The active recipe instance.
     * Nullable to represent a "no selection" state.
     */
    var selectedRecipe: RecipeModel? = null

    /**
     * Clears the current selection to prevent memory leaks or
     * stale data being displayed in subsequent sessions.
     */
    fun clear() {
        selectedRecipe = null
    }
}