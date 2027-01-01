package com.example.match55plus

// Exempelkod från projektmallen. Används inte av appen.
class Greeting {
    private val platform = getPlatform()

    // Exempelkod från projektmallen. Hälsar med telefonens system.
    fun greet(): String {
        return sayHello(platform.name)
    }
}
