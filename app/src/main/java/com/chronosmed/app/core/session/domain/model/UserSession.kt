package com.chronosmed.app.core.session.domain.model

enum class UserRole {
    DOCTOR,
    PACIENTE;

    companion object {
        fun fromRaw(value: String?): UserRole? =
            entries.firstOrNull { it.name.equals(value?.trim(), ignoreCase = true) }
    }
}

data class UserSession(
    val userId: String,
    val fullName: String,
    val email: String,
    val role: UserRole,
    val accessToken: String
)
