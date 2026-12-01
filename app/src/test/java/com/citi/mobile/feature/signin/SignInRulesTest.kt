package com.citi.mobile.feature.signin

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class SignInRulesTest {
    @Test
    fun submitRequiresBothFields() {
        assertTrue(SignInRules.canSubmit("jordan.alvarez", "secret", loading = false))
        assertFalse(SignInRules.canSubmit("", "secret", loading = false))
        assertFalse(SignInRules.canSubmit("   ", "secret", loading = false))
        assertFalse(SignInRules.canSubmit("jordan.alvarez", "", loading = false))
    }

    @Test
    fun submitDisabledWhileLoading() {
        assertFalse(SignInRules.canSubmit("jordan.alvarez", "secret", loading = true))
    }

    @Test
    fun greetingFollowsTimeOfDay() {
        assertEquals("Good morning.", SignInRules.greeting(5))
        assertEquals("Good morning.", SignInRules.greeting(11))
        assertEquals("Good afternoon.", SignInRules.greeting(12))
        assertEquals("Good afternoon.", SignInRules.greeting(16))
        assertEquals("Good evening.", SignInRules.greeting(17))
        assertEquals("Good evening.", SignInRules.greeting(0))
        assertEquals("Good evening.", SignInRules.greeting(4))
    }
}
