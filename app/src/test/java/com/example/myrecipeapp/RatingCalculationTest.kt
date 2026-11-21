package com.example.myrecipeapp

import org.junit.Assert.assertEquals
import org.junit.Test

class RatingCalculationTest {

    private fun calculateUpdatedRating(
        currentRating: Double,
        currentReviewCount: Int,
        previousUserRating: Int,
        newUserRating: Int
    ): Pair<Double, Int> {
        val newReviewCount: Int
        val newRatingVal: Double

        if (previousUserRating == 0) {
            newReviewCount = if (currentReviewCount > 0) currentReviewCount + 1 else 1
            val totalScore = (currentRating * currentReviewCount) + newUserRating
            newRatingVal = Math.round((totalScore / newReviewCount) * 10.0) / 10.0
        } else {
            newReviewCount = if (currentReviewCount > 0) currentReviewCount else 1
            val totalScore = (currentRating * newReviewCount) - previousUserRating + newUserRating
            newRatingVal = Math.round((totalScore / newReviewCount) * 10.0) / 10.0
        }

        return Pair(newRatingVal.coerceIn(1.0, 5.0), newReviewCount)
    }

    @Test
    fun testFirstRating_onUnratedRecipe() {
        // Current rating 0.0, 0 reviews. User rates 5 stars
        val (rating, reviews) = calculateUpdatedRating(
            currentRating = 0.0,
            currentReviewCount = 0,
            previousUserRating = 0,
            newUserRating = 5
        )
        assertEquals(5.0, rating, 0.01)
        assertEquals(1, reviews)
    }

    @Test
    fun testFirstRating_weightedAverage() {
        // Recipe currently has 4.0 with 2 reviews. Total score = 8.0.
        // User rates 5 stars.
        // New reviews = 3. New score = 8.0 + 5.0 = 13.0.
        // 13.0 / 3 = 4.333... -> rounded to 4.3
        val (rating, reviews) = calculateUpdatedRating(
            currentRating = 4.0,
            currentReviewCount = 2,
            previousUserRating = 0,
            newUserRating = 5
        )
        assertEquals(4.3, rating, 0.01)
        assertEquals(3, reviews)
    }

    @Test
    fun testUpdateRating_doesNotIncrementReviewCount() {
        // User previously voted 3 stars and now changes their vote to 5 stars.
        // Existing state: rating 4.0, 2 reviews (total score = 8.0).
        // New score = 8.0 - 3 + 5 = 10.0.
        // 10.0 / 2 = 5.0. Review count stays 2.
        val (rating, reviews) = calculateUpdatedRating(
            currentRating = 4.0,
            currentReviewCount = 2,
            previousUserRating = 3,
            newUserRating = 5
        )
        assertEquals(5.0, rating, 0.01)
        assertEquals(2, reviews)
    }

    @Test
    fun testRating_clampedBetweenOneAndFive() {
        val (ratingLow, _) = calculateUpdatedRating(
            currentRating = 1.0,
            currentReviewCount = 1,
            previousUserRating = 0,
            newUserRating = 1
        )
        assertEquals(1.0, ratingLow, 0.01)

        val (ratingHigh, _) = calculateUpdatedRating(
            currentRating = 5.0,
            currentReviewCount = 1,
            previousUserRating = 0,
            newUserRating = 5
        )
        assertEquals(5.0, ratingHigh, 0.01)
    }
}
