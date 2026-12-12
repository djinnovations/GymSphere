package com.djphy.gymsphere.util

import io.github.jan.supabase.auth.exception.AuthRestException
import io.github.jan.supabase.exceptions.HttpRequestException
import io.github.jan.supabase.exceptions.RestException
import io.github.jan.supabase.postgrest.exception.PostgrestRestException
import io.ktor.client.plugins.HttpRequestTimeoutException

/**
 * Turns any exception into one short line for the user, e.g.
 *   "Missing required field: payment date"
 *   "You don't have access to this gym's data"
 */
fun Throwable.toUserMessage(fallback: String = "Something went wrong. Please try again."): String {
    return when (this) {
        is PostgrestRestException -> postgresMessage(code, firstLine())
        is AuthRestException -> "Login problem: ${firstLine()}"
        is RestException -> if (statusCode == 401) SESSION_EXPIRED else firstLine().ifBlank { fallback }
        is HttpRequestTimeoutException -> "Server is taking too long. Check your internet and try again."
        is HttpRequestException -> "No internet connection. Please check and try again."
        else -> firstLine().ifBlank { fallback }
    }.take(140)
}

/** Short one-line text for Logcat. Never logs headers (they contain the login token). */
fun Throwable.toLogLine(): String {
    val code = (this as? PostgrestRestException)?.code?.let { " [$it]" } ?: ""
    return "${this::class.simpleName}$code: ${firstLine()}"
}

private const val SESSION_EXPIRED = "Your session expired. Please log in again."

private fun Throwable.firstLine(): String =
    (message ?: "").lineSequence().firstOrNull()?.trim().orEmpty()

private fun postgresMessage(code: String?, text: String): String {
    val column = Regex("column \"([a-z_]+)\"").find(text)?.groupValues?.get(1)?.replace('_', ' ')
    return when (code) {
        "42501" -> "You don't have access to this gym's data"
        "23502" -> if (column != null) "Missing required field: $column" else "A required field is missing"
        "23505" -> "This record already exists"
        "23503" -> "Linked gym or member was not found"
        "23514" -> if (text.contains("amount")) "Amount must be greater than 0" else "One of the values is not allowed"
        "22P02", "22007", "22008" -> if (column != null) "Invalid value for $column" else "One of the values has the wrong format"
        "PGRST301", "PGRST302" -> SESSION_EXPIRED
        else -> text.ifBlank { "Database error${code?.let { " ($it)" } ?: ""}" }
    }
}