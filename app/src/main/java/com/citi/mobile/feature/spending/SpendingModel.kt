package com.citi.mobile.feature.spending

import androidx.compose.ui.graphics.Color
import com.citi.mobile.data.MockBank
import com.citi.mobile.data.SpendingCategory
import kotlin.math.abs
import kotlin.math.roundToInt

enum class SpendingMonth(val label: String, val previousLabel: String) {
    NOVEMBER(MockBank.SPENDING_MONTH, MockBank.PREVIOUS_MONTH),
    OCTOBER(MockBank.PREVIOUS_MONTH, "September"),
}

data class CategoryRow(
    val name: String,
    val amount: Double,
    val previous: Double,
    val color: Color,
    /** Fraction of the month's total, 0..1. */
    val share: Float,
) {
    val sharePercent: Int get() = (share * 100).roundToInt()
    val change: Double get() = amount - previous
    /** Whole-percent change vs. the previous month, or null when there was no prior spend. */
    val changePercent: Int? get() = if (previous == 0.0) null else ((change / previous) * 100).roundToInt()
}

data class SpendingSummary(
    val month: SpendingMonth,
    val total: Double,
    val previousTotal: Double,
    val rows: List<CategoryRow>,
) {
    val difference: Double get() = total - previousTotal
    val spentLess: Boolean get() = difference < 0
    val differenceLabel: String
        get() = when {
            abs(difference) < 0.005 -> "Same as ${month.previousLabel}"
            spentLess -> "${com.citi.mobile.data.money(difference)} less than ${month.previousLabel}"
            else -> "${com.citi.mobile.data.money(difference)} more than ${month.previousLabel}"
        }
}

/** Demo September amounts (by category name) so October can be compared to a prior month too. */
internal val septemberAmounts = mapOf(
    "Housing" to 650.00,
    "Groceries" to 298.75,
    "Restaurants" to 205.40,
    "Shopping" to 142.60,
    "Transport" to 61.50,
    "Health & pharmacy" to 22.15,
)

fun spendingSummary(
    month: SpendingMonth,
    categories: List<SpendingCategory> = MockBank.spendingCategories,
): SpendingSummary {
    val pairs = categories.map { c ->
        when (month) {
            SpendingMonth.NOVEMBER -> c to (c.amount to c.lastMonth)
            SpendingMonth.OCTOBER -> c to (c.lastMonth to (septemberAmounts[c.name] ?: c.lastMonth))
        }
    }
    val total = pairs.sumOf { it.second.first }
    val previousTotal = pairs.sumOf { it.second.second }
    val rows = pairs.map { (c, values) ->
        CategoryRow(
            name = c.name,
            amount = values.first,
            previous = values.second,
            color = c.color,
            share = if (total == 0.0) 0f else (values.first / total).toFloat(),
        )
    }
    return SpendingSummary(month, total, previousTotal, rows)
}
