package com.example.myrecipeapp.presentation.viewmodels

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.myrecipeapp.data.remote.RecipeAPIService
import com.example.myrecipeapp.data.remote.dto.RecipeDTO
import com.example.myrecipeapp.data.remote.ktorClient
import com.example.myrecipeapp.data.repository.RecipeRepositoryImpl
import com.example.myrecipeapp.domain.repository.RecipeRepository
import com.example.myrecipeapp.presentation.utils.IngredientScaler
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

class CookingModeViewModel : ViewModel() {

    private val repository: RecipeRepository =
        RecipeRepositoryImpl(apiService = RecipeAPIService(ktorClient.client))

    var recipe by mutableStateOf<RecipeDTO?>(null)
        private set

    var scaledServings by mutableIntStateOf(4)
        private set

    var currentStepIndex by mutableIntStateOf(0)
        private set

    val originalServings: Int
        get() = if ((recipe?.servings ?: 0) > 0) recipe!!.servings else 4

    val scaledIngredients: List<String>
        get() {
            val r = recipe ?: return emptyList()
            return r.ingredients.map {
                IngredientScaler.scale(it, originalServings, scaledServings)
            }
        }

    var isLoading by mutableStateOf(true)
        private set

    // Timer state
    var timerSecondsRemaining by mutableIntStateOf(0)
        private set

    var initialTimerSeconds by mutableIntStateOf(0)
        private set

    var isTimerRunning by mutableStateOf(false)
        private set

    var isTimerFinished by mutableStateOf(false)
        private set

    private var timerJob: Job? = null

    fun loadRecipe(recipeId: Int, targetServings: Int = 4) {
        scaledServings = targetServings
        viewModelScope.launch {
            isLoading = true
            try {
                val fetched = repository.getRecipeById(recipeId)
                recipe = fetched
                currentStepIndex = 0
                setupTimerForCurrentStep(fetched)
            } catch (e: Exception) {
                e.printStackTrace()
            } finally {
                isLoading = false
            }
        }
    }

    private fun setupTimerForCurrentStep(r: RecipeDTO) {
        pauseTimer()
        isTimerFinished = false
        val currentInstruction = r.instructions.getOrNull(currentStepIndex) ?: ""
        val detectedMinutes = extractMinutes(currentInstruction) ?: if (r.cookTimeMinutes > 0) r.cookTimeMinutes else 5
        initialTimerSeconds = detectedMinutes * 60
        timerSecondsRemaining = initialTimerSeconds
    }

    private fun extractMinutes(text: String): Int? {
        val regex = Regex("""(\d+)\s*(?:-|to)?\s*(?:\d+)?\s*(?:min|minute|mins)""", RegexOption.IGNORE_CASE)
        val match = regex.find(text)
        return match?.groupValues?.get(1)?.toIntOrNull()
    }

    fun nextStep() {
        val r = recipe ?: return
        if (currentStepIndex < r.instructions.size - 1) {
            currentStepIndex++
            setupTimerForCurrentStep(r)
        }
    }

    fun previousStep() {
        val r = recipe ?: return
        if (currentStepIndex > 0) {
            currentStepIndex--
            setupTimerForCurrentStep(r)
        }
    }

    fun startTimer() {
        if (timerSecondsRemaining <= 0) return
        isTimerRunning = true
        isTimerFinished = false
        timerJob?.cancel()
        timerJob = viewModelScope.launch {
            while (timerSecondsRemaining > 0 && isTimerRunning) {
                delay(1000L)
                timerSecondsRemaining--
            }
            if (timerSecondsRemaining <= 0) {
                isTimerRunning = false
                isTimerFinished = true
            }
        }
    }

    fun pauseTimer() {
        isTimerRunning = false
        timerJob?.cancel()
    }

    fun resetTimer() {
        pauseTimer()
        timerSecondsRemaining = initialTimerSeconds
        isTimerFinished = false
    }

    fun dismissTimerAlert() {
        isTimerFinished = false
    }

    fun addMoreTimeAndResume(minutes: Int) {
        isTimerFinished = false
        addTimerMinutes(minutes)
        startTimer()
    }

    fun addTimerMinutes(minutes: Int) {
        timerSecondsRemaining += minutes * 60
        initialTimerSeconds = maxOf(initialTimerSeconds, timerSecondsRemaining)
    }

    override fun onCleared() {
        super.onCleared()
        timerJob?.cancel()
    }
}
