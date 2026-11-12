package com.example.myrecipeapp.presentation.utils

import java.text.DecimalFormat

object IngredientScaler {

    private val decimalFormat = DecimalFormat("#.##")

    /**
     * Scales an ingredient string based on original and current servings.
     * Examples:
     * - "2 cups flour" (servings 4 -> 2) => "1 cups flour"
     * - "1/2 cup sugar" (servings 4 -> 8) => "1 cup sugar"
     */
    fun scale(ingredient: String, originalServings: Int, currentServings: Int): String {
        if (originalServings <= 0 || currentServings <= 0 || originalServings == currentServings) {
            return ingredient
        }

        val factor = currentServings.toDouble() / originalServings.toDouble()

        // Match leading fractions like "1 1/2" or "1/2" or "0.5" or "2"
        val mixedFractionRegex = Regex("""^(\d+)\s+(\d+)/(\d+)\s*(.*)""")
        val fractionRegex = Regex("""^(\d+)/(\d+)\s*(.*)""")
        val decimalOrIntRegex = Regex("""^(\d+(\.\d+)?)\s*(.*)""")

        val mixedMatch = mixedFractionRegex.find(ingredient.trim())
        if (mixedMatch != null) {
            val whole = mixedMatch.groupValues[1].toDoubleOrNull() ?: 0.0
            val num = mixedMatch.groupValues[2].toDoubleOrNull() ?: 0.0
            val den = mixedMatch.groupValues[3].toDoubleOrNull() ?: 1.0
            val rest = mixedMatch.groupValues[4]
            val total = (whole + (num / den)) * factor
            return "${formatQuantity(total)} $rest".trim()
        }

        val fracMatch = fractionRegex.find(ingredient.trim())
        if (fracMatch != null) {
            val num = fracMatch.groupValues[1].toDoubleOrNull() ?: 0.0
            val den = fracMatch.groupValues[2].toDoubleOrNull() ?: 1.0
            val rest = fracMatch.groupValues[3]
            val total = (num / den) * factor
            return "${formatQuantity(total)} $rest".trim()
        }

        val decMatch = decimalOrIntRegex.find(ingredient.trim())
        if (decMatch != null) {
            val value = decMatch.groupValues[1].toDoubleOrNull() ?: return ingredient
            val rest = decMatch.groupValues[3]
            val total = value * factor
            return "${formatQuantity(total)} $rest".trim()
        }

        return ingredient
    }

    private fun formatQuantity(value: Double): String {
        // Format cleanly: if close to integer, show integer
        val rounded = Math.round(value * 100.0) / 100.0
        if (rounded % 1.0 == 0.0) {
            return rounded.toInt().toString()
        }
        // Handle common fractions
        val intPart = rounded.toInt()
        val fracPart = rounded - intPart
        val fracString = when {
            Math.abs(fracPart - 0.5) < 0.05 -> "1/2"
            Math.abs(fracPart - 0.25) < 0.05 -> "1/4"
            Math.abs(fracPart - 0.75) < 0.05 -> "3/4"
            Math.abs(fracPart - 0.33) < 0.05 -> "1/3"
            Math.abs(fracPart - 0.67) < 0.05 -> "2/3"
            else -> decimalFormat.format(rounded)
        }

        return if (fracString.contains("/")) {
            if (intPart > 0) "$intPart $fracString" else fracString
        } else {
            decimalFormat.format(rounded)
        }
    }
}
