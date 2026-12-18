package co.dailyclassical.app.ui.account

import android.content.Context
import android.util.Log
import androidx.annotation.StringRes
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.unit.dp
import androidx.credentials.ClearCredentialStateRequest
import androidx.credentials.CredentialManager
import androidx.credentials.CustomCredential
import androidx.credentials.GetCredentialRequest
import androidx.credentials.exceptions.GetCredentialCancellationException
import androidx.credentials.exceptions.GetCredentialException
import androidx.credentials.exceptions.NoCredentialException
import co.dailyclassical.app.BuildConfig
import co.dailyclassical.app.R
import co.dailyclassical.app.data.ApiError
import co.dailyclassical.app.ui.theme.DC
import co.dailyclassical.app.ui.theme.Palette
import co.dailyclassical.app.ui.theme.Typography
import com.google.android.libraries.identity.googleid.GetSignInWithGoogleOption
import com.google.android.libraries.identity.googleid.GoogleIdTokenCredential
import kotlinx.coroutines.launch

/**
 * "Continue with Google" and the "or" under it, in the place iOS has Sign in with Apple. One button
 * for sign-up and sign-in: the server creates the account the first time and links an existing one
 * with the same address. Colours, the mark and the title follow Google's button guidelines.
 */
@Composable
fun GoogleSignInButton(
    enabled: Boolean,
    signIn: suspend (idToken: String) -> Unit,
    onStart: () -> Unit,
    onError: (Int) -> Unit,
) {
    if (BuildConfig.GOOGLE_CLIENT_ID.isEmpty()) return
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    var busy by remember { mutableStateOf(false) }
    // The in-app theme, which may differ from the system's.
    val dark = DC.palette === Palette.Dark
    val ink = if (dark) Color(0xFFE3E3E3) else Color(0xFF1F1F1F)
    Column(verticalArrangement = Arrangement.spacedBy(18.dp)) {
        Surface(
            onClick = {
                if (busy) return@Surface
                busy = true
                onStart()
                scope.launch {
                    try {
                        signIn(googleIdToken(context))
                    } catch (_: GetCredentialCancellationException) {
                    } catch (_: NoCredentialException) {
                        onError(R.string.auth_google_error_noAccount)
                    } catch (e: GetCredentialException) {
                        Log.w("GoogleSignIn", "no credential: ${e.type}")
                        onError(R.string.auth_google_error_failed)
                    } catch (e: ApiError) {
                        onError(googleMessage(e))
                    } finally { busy = false }
                }
            },
            enabled = enabled,
            shape = CircleShape,
            color = if (dark) Color(0xFF131314) else Color.White,
            border = BorderStroke(1.dp, if (dark) Color(0xFF8E918F) else Color(0xFF747775)),
            modifier = Modifier.fillMaxWidth().height(52.dp),
        ) {
            Box(contentAlignment = Alignment.Center) {
                Row(
                    Modifier.alpha(if (busy) 0f else 1f),
                    horizontalArrangement = Arrangement.spacedBy(10.dp), verticalAlignment = Alignment.CenterVertically,
                ) {
                    Image(painterResource(R.drawable.ic_google), null, Modifier.size(20.dp))
                    Text(stringResource(R.string.auth_google_continue), style = Typography.button, color = ink)
                }
                if (busy) CircularProgressIndicator(Modifier.size(22.dp), color = ink, strokeWidth = 2.dp)
            }
        }
        Row(
            Modifier.fillMaxWidth().clearAndSetSemantics {},
            horizontalArrangement = Arrangement.spacedBy(12.dp), verticalAlignment = Alignment.CenterVertically,
        ) {
            val p = DC.palette
            Box(Modifier.weight(1f).height(0.5.dp).background(p.rule))
            Text(stringResource(R.string.auth_or), style = Typography.caption, color = p.ink3)
            Box(Modifier.weight(1f).height(0.5.dp).background(p.rule))
        }
    }
}

/** Google's account sheet; the ID token is issued for our Web client, which the backend checks. */
private suspend fun googleIdToken(context: Context): String {
    val request = GetCredentialRequest(listOf(GetSignInWithGoogleOption.Builder(BuildConfig.GOOGLE_CLIENT_ID).build()))
    val credential = CredentialManager.create(context).getCredential(context, request).credential
    if (credential !is CustomCredential || credential.type != GoogleIdTokenCredential.TYPE_GOOGLE_ID_TOKEN_CREDENTIAL) {
        throw ApiError.Decoding
    }
    return try {
        GoogleIdTokenCredential.createFrom(credential.data).idToken
    } catch (_: Exception) { throw ApiError.Decoding }
}

/** After signing out, the next "Continue with Google" asks which account again. */
suspend fun forgetGoogleChoice(context: Context) {
    runCatching { CredentialManager.create(context).clearCredentialState(ClearCredentialStateRequest()) }
}

@StringRes
internal fun googleMessage(e: ApiError): Int = when {
    e is ApiError.Server && e.status == 409 && e.code == "email_has_account" -> R.string.auth_google_error_hasAccount
    e is ApiError.Server && e.status == 409 -> R.string.auth_google_error_otherAccount
    e is ApiError.Server && e.status == 400 && e.code == "google_email_missing" -> R.string.auth_google_error_noEmail
    e is ApiError.Offline || (e is ApiError.Server && e.status == 429) -> authMessage(e)
    else -> R.string.auth_google_error_failed
}
