package com.example.match55plus

import androidx.compose.runtime.staticCompositionLocalOf
import kotlinx.datetime.LocalDate

// Lägsta ålder för att bli medlem i Match55+
const val MINIMUM_AGE = 55

// Kontrollerar om personen har fyllt 55 år
fun isOldEnough(birthDate: LocalDate, today: LocalDate): Boolean =
    birthDate <= today && calculateAge(birthDate, today) >= MINIMUM_AGE

// Sparar födelsedatumet privat på användarens konto
interface BirthDateStore {

    // Hämtar datumet, eller null om användaren inte har angett något
    suspend fun load(userId: String): LocalDate?

    // Sparar datumet en gång. Ett redan sparat datum ändras inte.
    suspend fun save(userId: String, birthDate: LocalDate)
}

// Gör datumlagringen tillgänglig för registreringsskärmen
val LocalBirthDateStore = staticCompositionLocalOf<BirthDateStore?> {
    null
}
