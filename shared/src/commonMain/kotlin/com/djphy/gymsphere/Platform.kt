package com.djphy.gymsphere

interface Platform {
    val name: String
}

expect fun getPlatform(): Platform