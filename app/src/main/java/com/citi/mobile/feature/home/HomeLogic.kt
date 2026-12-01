package com.citi.mobile.feature.home

import com.citi.mobile.data.Account
import com.citi.mobile.data.money

/** Fraction of the credit limit used, clamped to 0..1; 0 when there is no limit. */
fun creditUtilization(account: Account): Float {
    val limit = account.creditLimit ?: return 0f
    if (limit <= 0.0) return 0f
    return (account.balance / limit).toFloat().coerceIn(0f, 1f)
}

/** "$1,152.40 of $5,000 limit". Whole-dollar limits drop the cents. */
fun creditLimitLine(account: Account): String {
    val limit = account.creditLimit ?: return ""
    val limitText = if (limit % 1.0 == 0.0) money(limit).removeSuffix(".00") else money(limit)
    return "${money(account.balance)} of $limitText limit"
}
