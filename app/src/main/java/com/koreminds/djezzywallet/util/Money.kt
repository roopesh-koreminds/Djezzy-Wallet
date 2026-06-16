package com.koreminds.djezzywallet.util

import java.text.NumberFormat
import java.util.Locale

object Money {
    private val fmt: NumberFormat = NumberFormat.getNumberInstance(Locale.FRANCE).apply {
        maximumFractionDigits = 0
    }

    fun dzd(amount: Long): String = "${fmt.format(kotlin.math.abs(amount))} DZD"
    fun amount(amount: Long): String = fmt.format(kotlin.math.abs(amount))
    fun signed(amount: Long): String {
        val sign = if (amount < 0) "−" else "+"
        return "$sign ${fmt.format(kotlin.math.abs(amount))}"
    }
}
