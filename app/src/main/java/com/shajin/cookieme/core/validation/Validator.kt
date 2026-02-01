package com.shajin.cookieme.core.validation

import android.util.Patterns

/**
 * Singleton utility providing business logic validation for user inputs.
 * * NOTE: This utility depends on the Android 'Patterns' class, requiring
 * Instrumented tests or a mock library (like MockK) for unit testing.
 */
object Validator {

    /**
     * Validates that a name string is not blank.
     * @param name The string to be validated.
     * @return [Boolean] true if the name contains at least one non-whitespace character.
     */
    fun isValidName(name: String): Boolean {
        return name.isNotBlank()
    }

    /**
     * Enforces strict email requirements.
     * 1. Must not be empty.
     * 2. Must match standard RFC email patterns.
     * 3. Must belong to the '@gmail.com' domain per current business constraints.
     */
    fun isValidEmail(email: String): Boolean {
        return email.isNotEmpty() &&
                Patterns.EMAIL_ADDRESS.matcher(email).matches() &&
                email.endsWith("@gmail.com", ignoreCase = true)
    }

    /**
     * Validates password strength based on length.
     * @param password The raw password string.
     * @return [Boolean] true if the length meets the minimum requirement of 6 characters.
     */
    fun isValidPassword(password: String): Boolean {
        return password.length >= 6
    }

    /**
     * Ensures a gender selection has been made.
     */
    fun isValidGender(gender: String): Boolean {
        return gender.isNotEmpty()
    }

    /**
     * Integrity check for password confirmation fields.
     */
    fun doPasswordsMatch(password: String, confirmPassword: String): Boolean {
        return password == confirmPassword
    }
}