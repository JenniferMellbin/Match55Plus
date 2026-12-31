package com.example.match55plus

import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.NonCancellable
import kotlinx.coroutines.withContext

// Lösenordet stämmer inte
class WrongPasswordException(cause: Throwable? = null) : Exception(cause)

// För många försök på kort tid
class TooManyAttemptsException(cause: Throwable? = null) : Exception(cause)

// Allt som är sparat om en användare, både på kontot och på telefonen
interface AccountDataStore {

    // Tar bort allt
    suspend fun deleteAll(userId: String)

    // Hämtar en kopia av allt
    suspend fun loadAll(userId: String): DataExport
}

// Hur det gick att radera kontot
internal enum class DeleteResult(val message: String) {
    Done(""),
    Cancelled(""),
    WrongPassword("Lösenordet stämmer inte. Försök igen."),
    TooManyAttempts("Det blev för många försök. Vänta en stund och försök igen."),
    NoConnection("Ingen internetanslutning. Inget är raderat. Försök igen när du har nät."),
    NotConfirmed("Vi kunde inte bekräfta att det är du. Inget är raderat. Försök igen."),
    NotFinished("Allt kunde inte raderas. Försök igen, så tar vi bort resten.")
}

// Raderar i säker ordning: först bekräftar vi personen, sedan tas uppgifterna bort och sist kontot.
// Kontot måste finnas kvar tills uppgifterna är borta, annars har ingen rätt att ta bort dem.
internal suspend fun deleteMyAccount(
    userId: String,
    auth: AuthService,
    data: AccountDataStore,
    confirmIdentity: suspend () -> Unit
): DeleteResult {
    try {
        confirmIdentity()
    } catch (cancelled: CancellationException) {
        throw cancelled
    } catch (_: SocialLoginCancelledException) {
        return DeleteResult.Cancelled
    } catch (_: WrongPasswordException) {
        return DeleteResult.WrongPassword
    } catch (_: TooManyAttemptsException) {
        return DeleteResult.TooManyAttempts
    } catch (_: NoConnectionException) {
        return DeleteResult.NoConnection
    } catch (_: Exception) {
        return DeleteResult.NotConfirmed
    }

    // Härifrån avbryts inget, även om användaren lämnar sidan
    return withContext(NonCancellable) {
        try {
            data.deleteAll(userId)
            auth.deleteAccount().getOrThrow()
            DeleteResult.Done
        } catch (_: Exception) {
            DeleteResult.NotFinished
        }
    }
}
