package com.citi.mobile.navigation

object Routes {
    const val SIGN_IN = "sign_in"
    const val VERIFY = "verify"
    const val HOME = "home"
    const val ACCOUNT = "account/{accountId}"
    const val SPENDING = "spending"
    const val TRANSFER = "transfer?payee={payeeId}"
    const val CARD = "card"
    const val DEPOSIT = "deposit"
    const val PROFILE = "profile"

    fun account(accountId: String) = "account/$accountId"
    fun transfer(payeeId: String? = null) = if (payeeId == null) "transfer" else "transfer?payee=$payeeId"
}
