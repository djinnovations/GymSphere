package com.djphy.gymsphere.features.renewals.ui.components

import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.ui.platform.LocalUriHandler
import androidx.compose.ui.platform.UriHandler
import com.djphy.gymsphere.features.renewals.RenewalMember

/**
 * Opens the phone dialer or the email app.
 * Uses Compose's UriHandler, so it works on Android AND iOS with no extra code.
 */
class ReminderActions(
    private val uriHandler: UriHandler,
    private val onError: (String) -> Unit
) {
    fun call(member: RenewalMember) {
        val uri = ReminderLinks.callUri(member)
            ?: return onError("No phone number saved for ${member.name}")
        open(uri)
    }

    fun email(member: RenewalMember) {
        val uri = ReminderLinks.emailUri(member)
            ?: return onError("No email saved for ${member.name}")
        open(uri)
    }

    private fun open(uri: String) {
        try {
            uriHandler.openUri(uri)
        } catch (e: Exception) {
            onError("No app found to open this")
        }
    }
}

@Composable
fun rememberReminderActions(onError: (String) -> Unit): ReminderActions {
    val uriHandler = LocalUriHandler.current
    val currentOnError by rememberUpdatedState(onError)
    return remember(uriHandler) { ReminderActions(uriHandler) { currentOnError(it) } }
}

/** Builds tel: and mailto: links with a ready-made reminder message. */
object ReminderLinks {

    fun callUri(member: RenewalMember): String? =
        member.phone
            ?.filter { it.isDigit() || it == '+' }
            ?.takeIf { it.isNotEmpty() }
            ?.let { "tel:$it" }

    fun emailUri(member: RenewalMember): String? {
        val email = member.email ?: return null
        val subject = "Membership renewal reminder - ${member.gymName}"
        return "mailto:$email?subject=${subject.urlEncode()}&body=${emailBody(member).urlEncode()}"
    }

    private fun emailBody(member: RenewalMember): String {
        val status = when {
            member.daysLeft == 0 -> "expires today"
            member.daysLeft == 1 -> "expires tomorrow"
            member.daysLeft > 1 -> "expires in ${member.daysLeft} days"
            member.daysLeft == -1 -> "expired yesterday"
            else -> "expired ${-member.daysLeft} days ago"
        }
        val nudge = if (member.isExpired) {
            "Renew today to get back to your training."
        } else {
            "Please renew to keep training without a break."
        }
        return """
            |Hi ${member.name},
            |
            |This is a friendly reminder that your ${member.gymName} membership $status. $nudge
            |
            |See you at the gym!
            |${member.gymName}
        """.trimMargin()
    }

    /** Percent-encodes text for use inside a link (pure Kotlin, works on all platforms). */
    private fun String.urlEncode(): String = buildString {
        for (byte in this@urlEncode.encodeToByteArray()) {
            val code = byte.toInt() and 0xFF
            val char = code.toChar()
            if (char in 'A'..'Z' || char in 'a'..'z' || char in '0'..'9' || char in "-._~") {
                append(char)
            } else {
                append('%')
                append(HEX[code shr 4])
                append(HEX[code and 0x0F])
            }
        }
    }

    private const val HEX = "0123456789ABCDEF"
}
