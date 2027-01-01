package com.example.match55plus

// Exempelkod från projektmallen. Det som varje telefon ska kunna svara på.
interface Platform {
    val name: String
}

// expect betyder att Android och iPhone har varsin egen version av funktionen
expect fun getPlatform(): Platform
