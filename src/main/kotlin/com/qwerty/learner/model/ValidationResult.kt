package com.qwerty.learner.model

data class ValidationResult(
    val isCorrect: Boolean,
    val isComplete: Boolean,
    val userInput: String,
    val remaining: String,
    val errorIndex: Int? = null
) {
    companion object {
        fun correct(userInput: String, remaining: String) =
            ValidationResult(isCorrect = true, isComplete = false, userInput, remaining)

        fun complete(userInput: String) =
            ValidationResult(isCorrect = true, isComplete = true, userInput, "")

        fun wrong(userInput: String, errorIndex: Int) =
            ValidationResult(isCorrect = false, isComplete = false, userInput, "", errorIndex)
    }
}
