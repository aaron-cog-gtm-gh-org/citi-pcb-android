package com.citi.mobile.feature.signin

/** Pure sign-in form rules, kept out of the composable so they can be unit tested. */
object SignInRules {
    fun canSubmit(userId: String, password: String, loading: Boolean): Boolean =
        !loading && userId.isNotBlank() && password.isNotEmpty()

    fun greeting(hourOfDay: Int): String = when (hourOfDay) {
        in 5..11 -> "Good morning."
        in 12..16 -> "Good afternoon."
        else -> "Good evening."
    }
}
