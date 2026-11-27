package com.doubtbridge.app

import com.doubtbridge.app.data.ai.AiAnswerSimulator
import com.doubtbridge.app.data.local.entity.UserRole
import com.doubtbridge.app.viewmodel.LoginFormState
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

/** Regression tests for the login rules and the natural-language AI replies. */
class LoginAndAiRulesTest {

    @Test
    fun allowedEmailDomains() {
        for (email in listOf("aarav@lpu.com", "aarav@gmail.com", "aarav@outlook.in")) {
            val form = LoginFormState(
                name = "Aarav Singh",
                department = "CSE",
                email = email,
                rollNumber = "12118043",
                year = "3rd Year"
            )
            assertFalse(email, form.emailValidationError() != null)
            assertFalse(email, form.validationError() != null)
            assertTrue(email, form.canLogin)
        }
    }

    @Test
    fun rejectedEmailDomains() {
        for (email in listOf("aarav@yahoo.com", "aarav@lpu.co.in", "aarav@random.in", "bad-email")) {
            val form = LoginFormState(email = email)
            assertTrue(email, form.emailValidationError() != null)
            assertFalse(email, form.canLogin)
        }
    }

    @Test
    fun allRequiredFieldsAreEnforced() {
        assertFalse(LoginFormState().canLogin)

        val missingYear = LoginFormState(
            name = "Aarav", department = "CSE", email = "aarav@gmail.com", rollNumber = "123"
        )
        assertFalse(missingYear.canLogin)
        assertTrue(missingYear.validationError()!!.contains("year"))

        val missingRegistration = LoginFormState(
            name = "Aarav", department = "CSE", email = "aarav@gmail.com", year = "1st Year"
        )
        assertFalse(missingRegistration.canLogin)
        assertTrue(missingRegistration.validationError()!!.contains("registration"))

        val complete = LoginFormState(
            name = "Aarav", role = UserRole.HOD, department = "CSE",
            email = "aarav@outlook.in", rollNumber = "123", year = "4th Year"
        )
        assertTrue(complete.canLogin)
    }

    @Test
    fun greetingRepliesAreNatural() {
        val expected = "Hello! I am your AI assistant. How may I help you today?"
        for (greeting in listOf("Hi", "Hello", "Hey", "hi!", "Hello!", "hey there")) {
            assertEquals(greeting, expected, AiAnswerSimulator.chatbotReply(greeting))
        }
    }

    @Test
    fun academicRepliesAndSuggestions() {
        assertTrue(AiAnswerSimulator.chatbotReply("Explain DBMS").contains("1NF"))
        assertTrue(AiAnswerSimulator.chatbotReply("What is OS?").contains("Deadlock"))
        assertEquals(4, AiAnswerSimulator.suggestedPrompts().size)
        assertTrue(AiAnswerSimulator.suggestedPrompts().contains("Explain DBMS"))
        assertTrue(AiAnswerSimulator.suggestedPrompts().contains("What is OS?"))
    }
}
