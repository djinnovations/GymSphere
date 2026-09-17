package com.djphy.gymsphere.core.network

import io.github.jan.supabase.auth.auth
import io.github.jan.supabase.auth.providers.builtin.Email

class AuthRepository {
    val sessionStatus
        get() = supabase.auth.sessionStatus
    suspend fun signUp(email: String, password: String) {
        supabase.auth.signUpWith(Email, redirectUrl = "com.djphy.gymsphere://callback") {
            this.email = email
            this.password = password
        }
    }

    suspend fun signIn(email: String, password: String) {
        supabase.auth.signInWith(Email) {
            this.email = email
            this.password = password
        }
    }

    fun getCurrentUser() = supabase.auth.currentUserOrNull()

    fun getCurrentSession() = supabase.auth.currentSessionOrNull()
}
