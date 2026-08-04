package com.shajin.cookieme.core.utils

/**
 * Centralized object for defining Firebase/Database node names.
 *
 * This object helps avoid hardcoded string values across the app,
 * reduces typo-related bugs, and ensures consistency when
 * referencing database paths.
 *
 * Usage:
 * ```
 * FirebaseDatabase.getInstance()
 *     .getReference(Nodes.USER)
 * ```
 *
 * Best Practices:
 * - Keep all database node names in this object
 * - Use UPPER_SNAKE_CASE for constants
 * - Do not modify node names without database migration consideration
 */
object Nodes {

    /**
     * Root node for storing user-related data.
     *
     * Example structure:
     * User
     *  └── userId
     *      ├── name
     *      ├── email
     *      └── profileImage
     */
    const val USER = "User"
    const val GIFT_HISTORY = "GiftHistory"
}
