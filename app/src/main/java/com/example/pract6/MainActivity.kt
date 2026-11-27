package com.example.pract6

import android.content.Intent
import android.os.Bundle
import android.view.View
import android.widget.CheckBox
import android.widget.EditText
import android.widget.TextView
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import java.util.Locale

class MainActivity : AppCompatActivity() {

    // Элементы интерфейса первого экрана
    private lateinit var etDegrees: EditText
    private lateinit var cbDirection: CheckBox
    private lateinit var tvResult: TextView

    // Переменные для хранения последнего корректного расчёта
    private var lastSourceValue: Double? = null
    private var lastConvertedValue: Double? = null
    private var lastIsCelsiusToFahrenheit: Boolean = true

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_main) // Подключаем макет первого экрана

        // Находим элементы по идентификаторам
        etDegrees = findViewById(R.id.etDegrees)
        cbDirection = findViewById(R.id.cbDirection)
        tvResult = findViewById(R.id.tvResult)

        // Дополнительное событие: смена состояния флажка
        cbDirection.setOnCheckedChangeListener { _, isChecked ->
            // Меняем подсказку в поле ввода в зависимости от направления
            if (isChecked) {
                etDegrees.setHint(R.string.hint_c_to_f)
            } else {
                etDegrees.setHint(R.string.hint_f_to_c)
            }

            // Если в поле уже есть корректное число, сразу пересчитываем результат
            val currentText = etDegrees.text.toString().trim()
            if (currentText.replace(',', '.').toDoubleOrNull() != null) {
                performCalculation(showToastOnError = false)
            }
        }
    }

    // Публичный метод-обработчик клика для кнопки «Рассчитать» (android:onClick)
    fun onCalculateClick(view: View) {
        performCalculation(showToastOnError = true)
    }

    // Публичный метод-обработчик клика для кнопки «Далее» (android:onClick)
    fun onNextClick(view: View) {
        // Перед переходом пробуем выполнить расчёт, чтобы данные были актуальными
        if (!performCalculation(showToastOnError = true)) {
            return
        }

        val source = lastSourceValue ?: return
        val converted = lastConvertedValue ?: return

        // Формируем явный Intent для перехода на второй экран и передаём данные
        val intent = Intent(this, SecondActivity::class.java).apply {
            putExtra(SecondActivity.EXTRA_SOURCE, source)
            putExtra(SecondActivity.EXTRA_RESULT, converted)
            putExtra(SecondActivity.EXTRA_DIRECTION, lastIsCelsiusToFahrenheit)
        }
        startActivity(intent)
    }

    // Единая функция проверки ввода и расчёта температуры
    private fun performCalculation(showToastOnError: Boolean): Boolean {
        val rawInput = etDegrees.text.toString().trim()

        // Проверка на пустое поле
        if (rawInput.isEmpty()) {
            if (showToastOnError) {
                Toast.makeText(this, R.string.error_empty, Toast.LENGTH_SHORT).show()
            }
            return false
        }

        // Проверка на корректное число (заменяем запятую на точку на случай русской раскладки)
        val inputValue = rawInput.replace(',', '.').toDoubleOrNull()
        if (inputValue == null) {
            if (showToastOnError) {
                Toast.makeText(this, R.string.error_invalid, Toast.LENGTH_SHORT).show()
            }
            return false
        }

        val isCtoF = cbDirection.isChecked
        // Формулы перевода температур
        val calculated = if (isCtoF) {
            inputValue * 9.0 / 5.0 + 32.0
        } else {
            (inputValue - 32.0) * 5.0 / 9.0
        }

        // Округляем до 2 знаков после запятой
        val roundedResult = String.format(Locale.US, "%.2f", calculated).toDouble()

        // Сохраняем значения для передачи на второй экран
        lastSourceValue = inputValue
        lastConvertedValue = roundedResult
        lastIsCelsiusToFahrenheit = isCtoF

        // Форматируем строку результата из ресурсов
        val formattedText = if (isCtoF) {
            getString(R.string.result_format_c_to_f, inputValue, roundedResult)
        } else {
            getString(R.string.result_format_f_to_c, inputValue, roundedResult)
        }
        tvResult.text = formattedText

        return true
    }
}
