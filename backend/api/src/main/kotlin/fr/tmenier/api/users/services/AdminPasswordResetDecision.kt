package fr.tmenier.api.users.services

enum class AdminPasswordResetDecision {
    CLEAR_MARKER,
    NOTHING,
    UNKNOWN_ACCOUNT,
    NOT_ADMIN,
    RESET,
    ALREADY_APPLIED,
}
