package com.example.match55plus

interface Platform {
    val name: String
}

expect fun getPlatform(): Platform
