package com.example.expensetracker

// Currency data class with symbol and country name
data class CurrencyInfo(
    val code: String,
    val symbol: String,
    val country: String
)

// Currency helper object
object CurrencyHelper {
    val currencies = listOf(
        CurrencyInfo("USD", "$", "United States Dollar"),
        CurrencyInfo("EUR", "€", "Euro"),
        CurrencyInfo("GBP", "£", "Great Britain Pound"),
        CurrencyInfo("INR", "₹", "Indian Rupee"),
        CurrencyInfo("JPY", "¥", "Japanese Yen"),
        CurrencyInfo("AUD", "A$", "Australian Dollar"),
        CurrencyInfo("CAD", "C$", "Canadian Dollar")
    )

    fun getCurrencySymbol(code: String): String {
        return currencies.find { it.code == code }?.symbol ?: "$"
    }

    fun getCurrencyCountry(code: String): String {
        return currencies.find { it.code == code }?.country ?: code
    }
}