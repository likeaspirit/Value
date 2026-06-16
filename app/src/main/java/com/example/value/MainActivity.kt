package com.example.currencyconverter

import androidx.appcompat.app.AppCompatActivity
import android.os.Bundle
import android.view.View
import android.widget.AdapterView
import android.widget.ArrayAdapter
import android.widget.Button
import android.widget.EditText
import android.widget.Spinner
import android.widget.TextView

class MainActivity : AppCompatActivity() {

    // Компоненты интерфейса
    private lateinit var etAmount: EditText
    private lateinit var spinnerFrom: Spinner
    private lateinit var spinnerTo: Spinner
    private lateinit var btnConvert: Button
    private lateinit var tvResult: TextView
    private lateinit var tvError: TextView
    private lateinit var etUsdRate: EditText
    private lateinit var etEurRate: EditText

    // Список валют
    private val currencies = arrayOf("RUB", "USD", "EUR")

    // Выбранные валюты
    private var selectedFrom = "RUB"
    private var selectedTo = "RUB"

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_main)

        // Инициализация компонентов
        etAmount = findViewById(R.id.etAmount)
        spinnerFrom = findViewById(R.id.spinnerFrom)
        spinnerTo = findViewById(R.id.spinnerTo)
        btnConvert = findViewById(R.id.btnConvert)
        tvResult = findViewById(R.id.tvResult)
        tvError = findViewById(R.id.tvError)
        etUsdRate = findViewById(R.id.etUsdRate)
        etEurRate = findViewById(R.id.etEurRate)

        // Настройка спиннеров
        setupSpinners()

        // Обработчик кнопки
        btnConvert.setOnClickListener {
            convertCurrency()
        }
    }

    private fun setupSpinners() {
        // Адаптер для спиннеров
        val adapter = ArrayAdapter(this, android.R.layout.simple_spinner_item, currencies)
        adapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item)

        spinnerFrom.adapter = adapter
        spinnerTo.adapter = adapter

        // Обработчики выбора валюты
        spinnerFrom.onItemSelectedListener = object : AdapterView.OnItemSelectedListener {
            override fun onItemSelected(parent: AdapterView<*>?, view: View?, position: Int, id: Long) {
                selectedFrom = currencies[position]
            }

            override fun onNothingSelected(parent: AdapterView<*>?) {}
        }

        spinnerTo.onItemSelectedListener = object : AdapterView.OnItemSelectedListener {
            override fun onItemSelected(parent: AdapterView<*>?, view: View?, position: Int, id: Long) {
                selectedTo = currencies[position]
            }

            override fun onNothingSelected(parent: AdapterView<*>?) {}
        }
    }

    private fun convertCurrency() {
        // Очищаем предыдущие сообщения об ошибках
        tvError.text = ""

        // Получаем сумму из поля ввода
        val amountStr = etAmount.text.toString()

        // Проверка на пустое поле
        if (amountStr.isEmpty()) {
            tvError.text = "Ошибка: поле суммы не может быть пустым"
            tvResult.text = "Результат: "
            return
        }

        // Проверка на число
        val amount = amountStr.toDoubleOrNull()
        if (amount == null) {
            tvError.text = "Ошибка: введите корректное число"
            tvResult.text = "Результат: "
            return
        }

        // Проверка на отрицательное число
        if (amount < 0) {
            tvError.text = "Ошибка: сумма не может быть отрицательной"
            tvResult.text = "Результат: "
            return
        }

        // Получаем курсы валют
        val usdRate = etUsdRate.text.toString().toDoubleOrNull()
        val eurRate = etEurRate.text.toString().toDoubleOrNull()

        // Проверка курсов
        if (usdRate == null || usdRate <= 0) {
            tvError.text = "Ошибка: введите корректный курс USD (положительное число)"
            tvResult.text = "Результат: "
            return
        }

        if (eurRate == null || eurRate <= 0) {
            tvError.text = "Ошибка: введите корректный курс EUR (положительное число)"
            tvResult.text = "Результат: "
            return
        }

        // Если выбрана одна и та же валюта - возвращаем исходную сумму
        if (selectedFrom == selectedTo) {
            val result = String.format("%.2f", amount)
            tvResult.text = "Результат: $result $selectedTo"
            return
        }

        // Конвертация через рубль
        var result = 0.0

        when (selectedFrom) {
            "RUB" -> {
                // RUB → целевая валюта
                result = when (selectedTo) {
                    "USD" -> amount / usdRate
                    "EUR" -> amount / eurRate
                    else -> amount
                }
            }
            "USD" -> {
                // USD → RUB → целевая валюта
                val rubAmount = amount * usdRate
                result = when (selectedTo) {
                    "RUB" -> rubAmount
                    "EUR" -> rubAmount / eurRate
                    else -> amount
                }
            }
            "EUR" -> {
                // EUR → RUB → целевая валюта
                val rubAmount = amount * eurRate
                result = when (selectedTo) {
                    "RUB" -> rubAmount
                    "USD" -> rubAmount / usdRate
                    else -> amount
                }
            }
        }

        // Вывод результата
        val formattedResult = String.format("%.2f", result)
        tvResult.text = "Результат: $formattedResult $selectedTo"
    }
}