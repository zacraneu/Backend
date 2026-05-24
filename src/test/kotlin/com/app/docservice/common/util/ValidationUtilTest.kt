package com.app.docservice.common.util

import com.app.docservice.common.exception.ValidationException
import org.junit.jupiter.api.Assertions.assertDoesNotThrow
import org.junit.jupiter.api.Assertions.assertThrows
import org.junit.jupiter.api.Test

class ValidationUtilTest {
    @Test
    fun `valid email passes`() {
        assertDoesNotThrow { ValidationUtil.validateEmail("user@example.com") }
    }

    @Test
    fun `invalid email fails`() {
        assertThrows(ValidationException::class.java) {
            ValidationUtil.validateEmail("not-an-email")
        }
    }

    @Test
    fun `short password fails`() {
        assertThrows(ValidationException::class.java) {
            ValidationUtil.validatePassword("short")
        }
    }

    @Test
    fun `valid phone passes`() {
        assertDoesNotThrow { ValidationUtil.validatePhone("+7-999-123-45-67") }
    }

    @Test
    fun `invalid phone fails`() {
        assertThrows(ValidationException::class.java) {
            ValidationUtil.validatePhone("89991234567")
        }
    }
}
