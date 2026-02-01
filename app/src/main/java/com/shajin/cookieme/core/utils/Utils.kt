package com.shajin.cookieme.core.utils

import android.widget.EditText

/**
 * Extension function for [EditText] to check if the field is empty.
 *
 * If empty, it sets an error message on the EditText.
 *
 * Usage:
 * ```
 * if (editText.isEmpty()) {
 *     // Handle empty input
 * }
 * ```
 *
 * @param errorMessage Optional custom error message. Default: "This field is required."
 * @return true if the EditText is empty, false otherwise.
 */
fun EditText.isEmpty(errorMessage: String = "This field is required."): Boolean {
    return if (this.text.toString().trim().isEmpty()) {
        this.error = errorMessage
        true
    } else {
        false
    }
}
