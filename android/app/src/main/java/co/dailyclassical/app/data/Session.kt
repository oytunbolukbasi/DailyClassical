package co.dailyclassical.app.data

import android.content.Context
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.serialization.Serializable
import kotlinx.serialization.decodeFromString
import kotlinx.serialization.encodeToString
import java.io.File

@Serializable
data class AccountUser(
    val id: String,
    val email: String,
    val premium: Boolean = false,
    val apple: Boolean = false,
    val google: Boolean = false,
    val password: Boolean = true,
)

@Serializable private data class AuthResponse(val token: String, val user: AccountUser)
@Serializable private data class UserResponse(val user: AccountUser)
@Serializable private data class FavouriteDTO(val pieceId: String, val createdAt: String)
@Serializable private data class FavouritesResponse(val favourites: List<FavouriteDTO>)
@Serializable private data class Stored(val token: String, val user: AccountUser)

/**
 * Email account and favourites (iOS SessionStore). The token lives in no-backup storage, so a
 * restored phone signs in again rather than carrying a session over.
 */
class Session(context: Context, private val api: ApiClient) {
    private val file = File(context.noBackupFilesDir, "session.json")

    private val _user = MutableStateFlow<AccountUser?>(null)
    val user: StateFlow<AccountUser?> = _user
    private var token: String? = null

    /** pieceId → saved date (yyyy-MM-dd…), newest first. */
    private val _favourites = MutableStateFlow<Map<String, String>>(emptyMap())
    val favourites: StateFlow<Map<String, String>> = _favourites

    init {
        runCatching { api.json.decodeFromString<Stored>(file.readText()) }.getOrNull()?.let {
            token = it.token; _user.value = it.user
        }
    }

    val isSignedIn get() = token != null

    private fun store(auth: AuthResponse) {
        token = auth.token
        _user.value = auth.user
        file.writeText(api.json.encodeToString(Stored(auth.token, auth.user)))
    }

    /** Creates an unverified account and emails a 6-digit code; no session yet. */
    suspend fun register(email: String, password: String, language: String) {
        api.send("v1/auth/register", "POST", mapOf("email" to email, "password" to password), language)
    }

    /**
     * The password typed at sign-up goes along: the server then confirms only that one, even if someone else registered
     * the same address with another password meanwhile.
     */
    suspend fun verify(email: String, code: String, password: String, language: String) {
        store(api.json.decodeFromString(api.send("v1/auth/verify", "POST", mapOf("email" to email, "code" to code, "password" to password), language)))
        refreshFavourites()
    }

    suspend fun resendCode(email: String, language: String) {
        api.send("v1/auth/verify/resend", "POST", mapOf("email" to email), language)
    }

    suspend fun signIn(email: String, password: String, language: String) {
        store(api.json.decodeFromString(api.send("v1/auth/login", "POST", mapOf("email" to email, "password" to password), language)))
        refreshFavourites()
    }

    /** Sign-up and sign-in in one: the server finds, links or creates the account from Google's ID token. */
    suspend fun signInWithGoogle(idToken: String, language: String) {
        store(api.json.decodeFromString(api.send("v1/auth/google", "POST", mapOf("idToken" to idToken), language)))
        refreshFavourites()
    }

    suspend fun requestPasswordReset(email: String, language: String) {
        api.send("v1/auth/password-reset", "POST", mapOf("email" to email), language)
    }

    /** Refreshes the account at launch; a revoked token signs out. */
    suspend fun refresh() {
        val t = token ?: return
        try {
            val user = api.json.decodeFromString<UserResponse>(api.send("v1/me", "GET", token = t)).user
            _user.value = user
            file.writeText(api.json.encodeToString(Stored(t, user)))
            refreshFavourites()
        } catch (e: ApiError.Unauthorized) {
            signOut()
        } catch (_: ApiError) {}
    }

    suspend fun refreshFavourites() {
        val t = token ?: return
        runCatching {
            api.json.decodeFromString<FavouritesResponse>(api.send("v1/favourites", "GET", token = t)).favourites
        }.onSuccess { list -> _favourites.value = list.sortedByDescending { it.createdAt }.associate { it.pieceId to it.createdAt } }
    }

    /** Optimistic; rolls back if the server refuses. */
    suspend fun setFavourite(pieceId: String, on: Boolean) {
        val t = token ?: return
        val before = _favourites.value
        _favourites.value = if (on) mapOf(pieceId to java.time.Instant.now().toString()) + before else before - pieceId
        try {
            api.send("v1/favourites/$pieceId", if (on) "PUT" else "DELETE", token = t)
        } catch (e: ApiError) {
            _favourites.value = before
            if (e is ApiError.Unauthorized) signOut()
        }
    }

    suspend fun deleteAccount() {
        val t = token ?: return
        api.send("v1/me", "DELETE", token = t)
        signOut()
    }

    fun signOut() {
        token = null
        _user.value = null
        _favourites.value = emptyMap()
        file.delete()
    }
}
