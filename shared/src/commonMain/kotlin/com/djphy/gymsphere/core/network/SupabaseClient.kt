package com.djphy.gymsphere.core.network

import io.github.jan.supabase.createSupabaseClient
import io.github.jan.supabase.auth.Auth
import io.github.jan.supabase.postgrest.Postgrest
import io.github.jan.supabase.storage.Storage
import io.github.jan.supabase.serializer.KotlinXSerializer
import kotlinx.serialization.json.Json

// You will need to replace these with your actual Supabase URL and Public Key (formerly Anon Key)
const val SUPABASE_URL = "https://gardycvsvpyblwetiswq.supabase.co"
const val SUPABASE_ANON_KEY = "eyJhbGciOiJIUzI1NiIsInR5cCI6IkpXVCJ9.eyJpc3MiOiJzdXBhYmFzZSIsInJlZiI6ImdhcmR5Y3ZzdnB5Ymx3ZXRpc3dxIiwicm9sZSI6ImFub24iLCJpYXQiOjE3ODkwMjg3MDIsImV4cCI6MjEwNDYwNDcwMn0.JA8lHg9Wp_zHffONKy0KJmQfJ2NCRNGgUVR_ABSpnCw"

val supabase = createSupabaseClient(
    supabaseUrl = SUPABASE_URL,
    supabaseKey = SUPABASE_ANON_KEY
) {
    install(Postgrest)
    install(Auth)
    install(Storage)
    
    defaultSerializer = KotlinXSerializer(Json {
        ignoreUnknownKeys = true
        coerceInputValues = true
        encodeDefaults = true
    })
}
