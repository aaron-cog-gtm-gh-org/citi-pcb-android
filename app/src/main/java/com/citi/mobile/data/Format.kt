package com.citi.mobile.data

import java.text.NumberFormat
import java.util.Locale
import kotlin.math.abs

private val usd: NumberFormat = NumberFormat.getCurrencyInstance(Locale.US)

/** $1,234.56 (always positive). */
fun money(amount: Double): String = usd.format(abs(amount))

/** +$1,234.56 / -$1,234.56. */
fun signedMoney(amount: Double): String = (if (amount < 0) "-" else "+") + money(amount)

/** -$1,234.56 for negatives, $1,234.56 otherwise. */
fun balanceMoney(amount: Double): String = (if (amount < 0) "-" else "") + money(amount)

fun masked(last4: String, dots: Int = 4): String = "•".repeat(dots) + " " + last4
