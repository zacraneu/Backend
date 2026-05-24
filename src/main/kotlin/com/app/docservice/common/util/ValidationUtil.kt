package com.app.docservice.common.util

import com.app.docservice.common.exception.ValidationException

object ValidationUtil {
    private val emailRegex = Regex("^[A-Za-z0-9+_.-]+@[A-Za-z0-9.-]+\\.[A-Za-z]{2,}$")
    private val phoneRegex = Regex("^\\+7-\\d{3}-\\d{3}-\\d{2}-\\d{2}$")

    fun validateEmail(email: String) {
        if (email.isBlank() || !emailRegex.matches(email)) {
            throw ValidationException("Invalid email format")
        }
    }

    fun validatePassword(password: String) {
        if (password.length < 8) {
            throw ValidationException("Password must be at least 8 characters")
        }
    }

    fun validatePhone(phone: String) {
        if (!phoneRegex.matches(phone)) {
            throw ValidationException("Phone must match format +7-XXX-XXX-XX-XX")
        }
    }

    fun validateFullName(fullName: String, maxLength: Int = 255) {
        if (fullName.isBlank() || fullName.length > maxLength) {
            throw ValidationException("Full name is required and must be at most $maxLength characters")
        }
    }

    fun validateSubmissionReason(reason: String) {
        if (reason.isBlank() || reason.length > 500) {
            throw ValidationException("Submission reason is required and must be at most 500 characters")
        }
    }

    fun validateAdditionalInfo(info: String?) {
        if (info != null && info.length > 1000) {
            throw ValidationException("Additional info must be at most 1000 characters")
        }
    }
}
