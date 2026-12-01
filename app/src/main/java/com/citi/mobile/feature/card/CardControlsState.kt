package com.citi.mobile.feature.card

import com.citi.mobile.data.CardSetting
import com.citi.mobile.data.MockBank
import java.text.NumberFormat
import java.util.Locale
import kotlin.math.roundToInt

/** Screen-local state for card controls. Pure so it can be unit tested. */
data class CardControlsState(
    val locked: Boolean = false,
    val showDetails: Boolean = false,
    val settings: Map<String, Boolean> = MockBank.cardSettings.associate { it.id to it.enabled },
    val limit: Double = MockBank.CARD_LIMIT_DEFAULT,
    val reporting: Boolean = false,
    val reported: Boolean = false,
    val cancelled: Boolean = false,
) {
    /** Switches read as off while the card is locked, matching the mockup. */
    fun isOn(setting: CardSetting): Boolean = !locked && settings[setting.id] == true

    fun toggleLock(): CardControlsState = if (cancelled) this else copy(locked = !locked)

    fun toggleDetails(): CardControlsState = copy(showDetails = !showDetails)

    fun flip(id: String): CardControlsState =
        if (locked) this else copy(settings = settings + (id to (settings[id] != true)))

    fun openReport(): CardControlsState = copy(reporting = true)

    fun closeReport(): CardControlsState = copy(reporting = false)

    fun confirmReport(): CardControlsState =
        copy(reporting = false, reported = true, cancelled = true, locked = true, showDetails = false)

    fun dismissReported(): CardControlsState = copy(reported = false)

    fun withLimit(value: Double): CardControlsState = if (cancelled) this else copy(limit = snapLimit(value))

    val cardNumber: String get() = if (showDetails) MockBank.CARD_FULL_NUMBER else "•••• •••• •••• ${MockBank.card.last4}"
    val expiry: String get() = if (showDetails) MockBank.CARD_EXPIRY else "••/••"
    val cvv: String get() = if (showDetails) MockBank.CARD_CVV else "•••"
    val lockLabel: String
        get() = when {
            cancelled -> "Card cancelled"
            locked -> "Unlock card"
            else -> "Lock card"
        }
    val detailsLabel: String get() = if (showDetails) "Hide details" else "Show details"
    val limitBelowSpent: Boolean get() = limit < MockBank.CARD_MONTH_SPENT

    companion object {
        const val LIMIT_STEP = 100.0

        /** Discrete slider steps between min and max (exclusive of the endpoints). */
        val sliderSteps: Int =
            ((MockBank.CARD_LIMIT_MAX - MockBank.CARD_LIMIT_MIN) / LIMIT_STEP).roundToInt() - 1

        fun snapLimit(value: Double): Double {
            val min = MockBank.CARD_LIMIT_MIN
            val clamped = value.coerceIn(min, MockBank.CARD_LIMIT_MAX)
            return min + ((clamped - min) / LIMIT_STEP).roundToInt() * LIMIT_STEP
        }

        private val wholeUsd: NumberFormat = NumberFormat.getCurrencyInstance(Locale.US).apply {
            maximumFractionDigits = 0
        }

        /** $2,500 */
        fun wholeDollars(amount: Double): String = wholeUsd.format(amount)
    }
}
