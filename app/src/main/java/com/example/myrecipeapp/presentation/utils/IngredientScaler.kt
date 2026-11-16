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
        val trimmed = ingredient.trim()

        // Handle ingredients formatted like "Flour: 2 cups" or "Sugar - 1/2 cup"
        val prefixRegex = Regex("""^([^0-9]+?[:\-])\s*(.*)$""")
        val prefixMatch = prefixRegex.find(trimmed)
        if (prefixMatch != null) {
            val prefix = prefixMatch.groupValues[1]
            val remainder = prefixMatch.groupValues[2]
            val scaledRemainder = scale(remainder, originalServings, currentServings)
            return "$prefix $scaledRemainder".trim()
        }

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

    /**
     * Scales quantities mentioned inside instruction sentences.
     * Only scales ingredient measurements (cups, tbsp, tsp, g, kg, ml, eggs, onions, etc.)
     * and strictly ignores cooking time (mins, hours) and temperatures (degrees, C, F).
     */
    fun scaleInstruction(instruction: String, originalServings: Int, currentServings: Int): String {
        if (originalServings <= 0 || currentServings <= 0 || originalServings == currentServings) {
            return instruction
        }
        val factor = currentServings.toDouble() / originalServings.toDouble()

        // Measurement units & countable items that should be scaled
        val unitsPattern = """(?i)\b(cups?|tbsp|tablespoons?|tsp|teaspoons?|grams?|g|kg|kilograms?|ml|milliliters?|liters?|l|cloves?|pinch(?:es)?|pieces?|slices?|bunches?|can(?:s)?|packets?|drops?|onions?|potatoes?|eggs?|chillies?|chilis?|tomatoes?|carrots?|lemons?)\b"""

        // 1. Mixed fractions: e.g. "1 1/2 cups"
        val mixedRegex = Regex("""(\b\d+\s+\d+/\d+)\s*($unitsPattern)""")
        var result = mixedRegex.replace(instruction) { match ->
            val numStr = match.groupValues[1]
            val unit = match.groupValues[2]
            val parts = numStr.split(" ")
            val whole = parts[0].toDoubleOrNull() ?: 0.0
            val fracParts = parts[1].split("/")
            val num = fracParts[0].toDoubleOrNull() ?: 0.0
            val den = fracParts[1].toDoubleOrNull() ?: 1.0
            val scaledVal = (whole + (num / den)) * factor
            "${formatQuantity(scaledVal)} $unit"
        }

        // 2. Simple fractions: e.g. "1/4 cup", "1/2 tsp"
        val fracRegex = Regex("""(\b\d+/\d+)\s*($unitsPattern)""")
        result = fracRegex.replace(result) { match ->
            val numStr = match.groupValues[1]
            val unit = match.groupValues[2]
            val fracParts = numStr.split("/")
            val num = fracParts[0].toDoubleOrNull() ?: 0.0
            val den = fracParts[1].toDoubleOrNull() ?: 1.0
            val scaledVal = (num / den) * factor
            "${formatQuantity(scaledVal)} $unit"
        }

        // 3. Whole or decimal numbers: e.g. "2 cups", "2.5 tbsp", "200g"
        val decimalRegex = Regex("""(\b\d+(?:\.\d+)?)\s*($unitsPattern)""")
        result = decimalRegex.replace(result) { match ->
            val valStr = match.groupValues[1]
            val unit = match.groupValues[2]
            val value = valStr.toDoubleOrNull() ?: return@replace match.value
            val scaledVal = value * factor
            "${formatQuantity(scaledVal)} $unit"
        }

        return result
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
