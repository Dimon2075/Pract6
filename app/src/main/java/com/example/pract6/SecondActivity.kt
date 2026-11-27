package com.example.pract6

import android.content.ActivityNotFoundException
import android.content.Intent
import android.os.Bundle
import android.view.View
import android.widget.TextView
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity

class SecondActivity : AppCompatActivity() {

    // Константы ключей для передачи данных через Intent
    companion object {
        const val EXTRA_SOURCE = "extra_source"
        const val EXTRA_RESULT = "extra_result"
        const val EXTRA_DIRECTION = "extra_direction"
    }

    private var sourceValue: Double = 0.0
    private var resultValue: Double = 0.0
    private var isCtoF: Boolean = true

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_second) // Подключаем макет второго экрана

        // Извлекаем переданные данные из Intent
        sourceValue = intent.getDoubleExtra(EXTRA_SOURCE, 0.0)
        resultValue = intent.getDoubleExtra(EXTRA_RESULT, 0.0)
        isCtoF = intent.getBooleanExtra(EXTRA_DIRECTION, true)

        // Находим текстовые поля для вывода информации
        val tvDirectionInfo: TextView = findViewById(R.id.tvDirectionInfo)
        val tvSourceValue: TextView = findViewById(R.id.tvSourceValue)
        val tvConvertedValue: TextView = findViewById(R.id.tvConvertedValue)

        // Отображаем данные в зависимости от направления конвертации
        if (isCtoF) {
            tvDirectionInfo.setText(R.string.second_direction_c_to_f)
            tvSourceValue.text = getString(R.string.second_source_c, sourceValue)
            tvConvertedValue.text = getString(R.string.second_result_f, resultValue)
        } else {
            tvDirectionInfo.setText(R.string.second_direction_f_to_c)
            tvSourceValue.text = getString(R.string.second_source_f, sourceValue)
            tvConvertedValue.text = getString(R.string.second_result_c, resultValue)
        }
    }

    // Публичный метод-обработчик для кнопки «Поделиться результатом» (неявный Intent)
    fun onShareClick(view: View) {
        val shareText = if (isCtoF) {
            getString(R.string.share_text_c_to_f, sourceValue, resultValue)
        } else {
            getString(R.string.share_text_f_to_c, sourceValue, resultValue)
        }

        val sendIntent = Intent(Intent.ACTION_SEND).apply {
            type = "text/plain"
            putExtra(Intent.EXTRA_TEXT, shareText)
        }

        try {
            startActivity(Intent.createChooser(sendIntent, getString(R.string.share_chooser_title)))
        } catch (e: ActivityNotFoundException) {
            Toast.makeText(this, R.string.error_invalid, Toast.LENGTH_SHORT).show()
        }
    }

    // Публичный метод-обработчик для кнопки «Назад»
    fun onBackClick(view: View) {
        finish() // Закрываем второй экран и возвращаемся к первому в стеке
    }
}
