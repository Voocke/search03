package com.example.search

import android.os.Bundle
import android.view.View
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import com.example.search.databinding.ActivityMainBinding
import kotlin.random.Random

/**
 * Приложение для поиска ближайшего числа в случайно сгенерированном массиве.
 */
class MainActivity : AppCompatActivity() {

    private lateinit var binding: ActivityMainBinding
    
    // Константы согласно ТЗ
    companion object {
        private const val ARRAY_SIZE = 1000
        private const val RANGE_START = 1
        private const val RANGE_END = 10000
    }

    // Исходный массив для сохранения порядка (правило "выбирается первое найденное")
    private lateinit var originalArray: IntArray
    
    // Отсортированный массив для быстрого поиска
    private lateinit var sortedArray: IntArray

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityMainBinding.inflate(layoutInflater)
        setContentView(binding.root)

        generateNumbers()

        binding.findButton.setOnClickListener {
            handleSearchRequest()
        }
    }

    /**
     * Генерация массива случайных чисел.
     */
    private fun generateNumbers() {
        originalArray = IntArray(ARRAY_SIZE) { Random.nextInt(RANGE_START, RANGE_END + 1) }
        // Создаем копию и сортируем для бинарного поиска
        sortedArray = originalArray.copyOf().apply { sort() }
    }

    /**
     * Обработка нажатия кнопки поиска.
     */
    private fun handleSearchRequest() {
        val inputStr = binding.numberEditText.text.toString()
        val targetNumber = inputStr.toIntOrNull()

        if (targetNumber == null) {
            showError("Пожалуйста, введите целое число")
            return
        }

        val closest = findClosestNumber(targetNumber)
        displayResult(closest)
    }

    /**
     * Оптимизированный поиск ближайшего числа.
     * Использует бинарный поиск для нахождения кандидатов.
     */
    private fun findClosestNumber(target: Int): Int {
        // Находим позицию вставки в отсортированном массиве
        var index = sortedArray.binarySearch(target)

        // Если число найдено точно
        if (index >= 0) return sortedArray[index]

        // Если не найдено, binarySearch возвращает (-(insertion point) - 1)
        val insertionPoint = -(index + 1)

        val candidateLow = if (insertionPoint > 0) sortedArray[insertionPoint - 1] else null
        val candidateHigh = if (insertionPoint < ARRAY_SIZE) sortedArray[insertionPoint] else null

        return resolveWinner(target, candidateLow, candidateHigh)
    }

    /**
     * Выбор победителя из двух ближайших кандидатов.
     * Реализует правило: если расстояние одинаковое, выбирается первое найденное в оригинальном массиве.
     */
    private fun resolveWinner(target: Int, low: Int?, high: Int?): Int {
        if (low == null) return high!!
        if (high == null) return low

        val diffLow = Math.abs(target - low)
        val diffHigh = Math.abs(target - high)

        return when {
            diffLow < diffHigh -> low
            diffHigh < diffLow -> high
            else -> findFirstInOriginal(low, high) // Одинаковое расстояние
        }
    }

    /**
     * Находит, какое из двух чисел встретилось в исходном массиве раньше.
     */
    private fun findFirstInOriginal(val1: Int, val2: Int): Int {
        for (number in originalArray) {
            if (number == val1) return val1
            if (number == val2) return val2
        }
        return val1 // Fallback
    }

    private fun displayResult(result: Int) {
        binding.resultTitleTextView.visibility = View.VISIBLE
        binding.resultTextView.text = result.toString()
    }

    private fun showError(message: String) {
        Toast.makeText(this, message, Toast.LENGTH_SHORT).show()
    }
}
