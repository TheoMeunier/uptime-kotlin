package tmenier.fr.users.services

import tmenier.fr.common.enums.users.AdminPasswordResetDecision

object AdminPasswordResetPolicy {
    fun decide(
        requestedEmail: String?,
        lastResetEmail: String?,
        accountFound: Boolean,
        accountIsAdmin: Boolean,
        passwordChangePending: Boolean,
    ): AdminPasswordResetDecision {
        val requested = requestedEmail?.trim()?.lowercase()?.takeIf { it.isNotEmpty() }

        return when {
            requested == null -> if (lastResetEmail != null) AdminPasswordResetDecision.CLEAR_MARKER else AdminPasswordResetDecision.NOTHING
            !accountFound -> AdminPasswordResetDecision.UNKNOWN_ACCOUNT
            !accountIsAdmin -> AdminPasswordResetDecision.NOT_ADMIN

            requested == lastResetEmail?.lowercase() && !passwordChangePending -> AdminPasswordResetDecision.ALREADY_APPLIED
            else -> AdminPasswordResetDecision.RESET
        }
    }
}
