package co.dailyclassical.app.ui.account

import android.content.Intent
import androidx.annotation.StringRes
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.withStyle
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import co.dailyclassical.app.R
import co.dailyclassical.app.data.ApiError
import co.dailyclassical.app.data.Session
import co.dailyclassical.app.ui.theme.DC
import co.dailyclassical.app.ui.theme.Typography
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

enum class AuthStart { CreateAccount, SignIn }

private sealed interface Step {
    data object CreateAccount : Step
    data object SignIn : Step
    data object Reset : Step
    data class CheckEmail(val address: String) : Step
    data class Verify(val address: String) : Step
}

const val MIN_PASSWORD = 8

fun isPlausibleEmail(s: String): Boolean {
    val parts = s.trim().split("@")
    if (parts.size != 2 || parts[0].isEmpty()) return false
    val host = parts[1]
    return host.contains('.') && !host.startsWith('.') && !host.endsWith('.') && !s.contains(' ')
}

/** API failures → copy (iOS AuthValidation.message). */
@StringRes
fun authMessage(e: Throwable): Int = when {
    e is ApiError.Server && e.status == 409 && e.code == "email_taken" -> R.string.auth_error_emailInUse
    e is ApiError.Server && e.status == 400 && e.code == "invalid_code" -> R.string.auth_error_invalidCode
    e is ApiError.Server && e.status == 400 && e.code == "expired" -> R.string.auth_error_codeExpired
    e is ApiError.Server && e.status == 400 && e.code == "too_many_attempts" -> R.string.auth_error_codeTooManyAttempts
    e is ApiError.Server && e.status == 400 && e.code == "wrong_password" -> R.string.auth_error_wrongPassword
    e is ApiError.Unauthorized -> R.string.auth_error_wrongCredentials
    e is ApiError.Offline -> R.string.auth_error_offline
    e is ApiError.Server && e.status == 400 -> R.string.auth_error_invalidEmail
    e is ApiError.Server && e.status == 429 -> R.string.auth_error_tooManyAttempts
    else -> R.string.state_error_generic
}

/**
 * Create account / sign in / reset / verify (iOS Features/Account/AuthSheet.swift), with Google where
 * iOS has Apple (GoogleSignIn.kt).
 */
@Composable
fun AuthSheet(start: AuthStart, session: Session, language: String, onClose: () -> Unit, onSignedIn: () -> Unit) {
    var step by remember { mutableStateOf<Step>(if (start == AuthStart.SignIn) Step.SignIn else Step.CreateAccount) }
    var email by rememberSaveable { mutableStateOf("") }
    var password by rememberSaveable { mutableStateOf("") }
    var error by remember { mutableStateOf<Int?>(null) }
    var busy by remember { mutableStateOf(false) }
    val scope = rememberCoroutineScope()
    val focus = LocalFocusManager.current
    val trimmed = email.trim()

    fun go(s: Step) { error = null; step = s }
    fun submit(block: suspend () -> Unit) {
        if (busy) return
        error = null; busy = true
        scope.launch {
            try { block() } catch (e: ApiError) { error = authMessage(e) } finally { busy = false }
        }
    }
    fun create() {
        if (!isPlausibleEmail(trimmed)) { error = R.string.auth_error_invalidEmail; return }
        if (password.length < MIN_PASSWORD) { error = R.string.auth_error_passwordTooShort; return }
        submit { session.register(trimmed, password, language); focus.clearFocus(); go(Step.Verify(trimmed)) }
    }
    fun signIn() {
        if (!isPlausibleEmail(trimmed)) { error = R.string.auth_error_invalidEmail; return }
        if (password.length < MIN_PASSWORD) { error = R.string.auth_error_wrongCredentials; return }
        submit {
            try {
                session.signIn(trimmed, password, language); focus.clearFocus(); onSignedIn()
            } catch (e: ApiError.Server) {
                if (e.status == 403 && e.code == "email_not_verified") { focus.clearFocus(); go(Step.Verify(trimmed)) } else throw e
            }
        }
    }
    val google: @Composable () -> Unit = {
        GoogleSignInButton(
            enabled = !busy,
            signIn = { token -> session.signInWithGoogle(token, language); focus.clearFocus(); onSignedIn() },
            onStart = { error = null; focus.clearFocus() },
            onError = { error = it },
        )
    }
    fun reset() {
        if (!isPlausibleEmail(trimmed)) { error = R.string.auth_error_invalidEmail; return }
        submit { session.requestPasswordReset(trimmed, language); focus.clearFocus(); go(Step.CheckEmail(trimmed)) }
    }

    Column(
        Modifier.fillMaxWidth().verticalScroll(rememberScrollState()).imePadding().navigationBarsPadding()
            .padding(horizontal = 24.dp).padding(top = 8.dp, bottom = 16.dp),
    ) {
        AnimatedContent(step, transitionSpec = { fadeIn() togetherWith fadeOut() }, label = "auth") { s ->
            Column(verticalArrangement = Arrangement.spacedBy(22.dp)) {
                when (s) {
                    Step.CreateAccount -> {
                        Header(stringResource(R.string.auth_create_title), stringResource(R.string.auth_create_subtitle), onClose)
                        google()
                        Column(verticalArrangement = Arrangement.spacedBy(14.dp)) {
                            FormCard {
                                EmailRow(email, { email = it }, ImeAction.Next) { focus.moveFocus(androidx.compose.ui.focus.FocusDirection.Down) }
                                PasswordRow(password, { password = it }) { create() }
                            }
                            FormMessage(stringResource(error ?: R.string.auth_password_hint), isError = error != null)
                        }
                        Column(verticalArrangement = Arrangement.spacedBy(14.dp)) {
                            SolidButton(stringResource(R.string.auth_create_cta), busy) { create() }
                            LegalText(language)
                        }
                        InlineLink(R.string.auth_haveAccount, R.string.auth_signInLink) { go(Step.SignIn) }
                    }
                    Step.SignIn -> {
                        Header(stringResource(R.string.auth_signIn_title), stringResource(R.string.auth_signIn_subtitle), onClose)
                        google()
                        Column(verticalArrangement = Arrangement.spacedBy(14.dp)) {
                            FormCard {
                                EmailRow(email, { email = it }, ImeAction.Next) { focus.moveFocus(androidx.compose.ui.focus.FocusDirection.Down) }
                                PasswordRow(password, { password = it }) { signIn() }
                            }
                            error?.let { FormMessage(stringResource(it), isError = true) }
                        }
                        Column(verticalArrangement = Arrangement.spacedBy(6.dp), horizontalAlignment = Alignment.CenterHorizontally) {
                            SolidButton(stringResource(R.string.auth_signIn_cta), busy) { signIn() }
                            TextLink(stringResource(R.string.auth_forgotPassword)) { go(Step.Reset) }
                        }
                        InlineLink(R.string.auth_newHere, R.string.auth_createAccountLink) { go(Step.CreateAccount) }
                    }
                    Step.Reset -> {
                        Header(stringResource(R.string.auth_reset_title), stringResource(R.string.auth_reset_subtitle), onClose)
                        Column(verticalArrangement = Arrangement.spacedBy(14.dp)) {
                            FormCard { EmailRow(email, { email = it }, ImeAction.Send, autoFocus = email.isEmpty()) { reset() } }
                            error?.let { FormMessage(stringResource(it), isError = true) }
                        }
                        Column(verticalArrangement = Arrangement.spacedBy(6.dp), horizontalAlignment = Alignment.CenterHorizontally) {
                            SolidButton(stringResource(R.string.auth_reset_cta), busy) { reset() }
                            TextLink(stringResource(R.string.auth_reset_backToSignIn)) { go(Step.SignIn) }
                        }
                    }
                    is Step.CheckEmail -> {
                        Header(stringResource(R.string.auth_checkEmail_title), null, onClose)
                        CheckEmail(s.address) { runCatching { session.requestPasswordReset(s.address, language) }.isSuccess }
                    }
                    is Step.Verify -> {
                        Header(stringResource(R.string.auth_verify_title), null, onClose)
                        Text(stringResource(R.string.auth_verify_subtitle, s.address), style = Typography.body15, color = DC.palette.ink2,
                            modifier = Modifier.padding(top = 0.dp))
                        VerifyCode(
                            verify = { code ->
                                try { session.verify(s.address, code, password, language); onSignedIn(); null } catch (e: ApiError) { authMessage(e) }
                            },
                            resend = { runCatching { session.resendCode(s.address, language) } },
                            changeEmail = { go(Step.CreateAccount) },
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun Header(title: String, subtitle: String?, onClose: () -> Unit) {
    val p = DC.palette
    Column(Modifier.fillMaxWidth().padding(top = 8.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
        Row(verticalAlignment = Alignment.Top) {
            Text(title, style = Typography.titleXL.copy(fontSize = 30.sp, lineHeight = 34.5.sp), color = p.ink, modifier = Modifier.weight(1f).padding(top = 4.dp))
            CloseCircle(onClose)
        }
        subtitle?.let { Text(it, style = Typography.body15, color = p.ink2) }
    }
}

@Composable
fun CloseCircle(onClose: () -> Unit) {
    val p = DC.palette
    Surface(onClick = onClose, shape = CircleShape, color = p.fill, modifier = Modifier.size(36.dp)) {
        Box(contentAlignment = Alignment.Center) {
            Icon(painterResource(R.drawable.ic_close), stringResource(R.string.common_close), Modifier.size(14.dp), tint = p.ink2)
        }
    }
}

@Composable
private fun FormCard(content: @Composable () -> Unit) {
    Column(Modifier.fillMaxWidth().background(DC.palette.surface, RoundedCornerShape(16.dp))) { content() }
}

@Composable
private fun FormRow(label: String, divider: Boolean, field: @Composable (Modifier) -> Unit) {
    val p = DC.palette
    Column {
        if (divider) Box(Modifier.padding(start = 16.dp).fillMaxWidth().height(0.5.dp).background(p.rule))
        Row(Modifier.fillMaxWidth().heightIn(min = 52.dp).padding(horizontal = 16.dp), verticalAlignment = Alignment.CenterVertically) {
            Text(label, style = Typography.body17, color = p.ink, modifier = Modifier.width(92.dp))
            field(Modifier.weight(1f))
        }
    }
}

@Composable
private fun EmailRow(value: String, onChange: (String) -> Unit, ime: ImeAction, autoFocus: Boolean = false, onIme: () -> Unit) {
    val p = DC.palette
    val requester = remember { FocusRequester() }
    if (autoFocus) LaunchedEffect(Unit) { runCatching { requester.requestFocus() } }
    FormRow(stringResource(R.string.auth_field_email), divider = false) { m ->
        BasicTextField(
            value, onChange, m.focusRequester(requester),
            singleLine = true, textStyle = Typography.body17.copy(color = p.ink), cursorBrush = SolidColor(p.accent),
            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Email, imeAction = ime, autoCorrectEnabled = false),
            keyboardActions = KeyboardActions(onAny = { onIme() }),
        )
    }
}

@Composable
private fun PasswordRow(value: String, onChange: (String) -> Unit, onGo: () -> Unit) {
    val p = DC.palette
    var shown by remember { mutableStateOf(false) }
    FormRow(stringResource(R.string.auth_field_password), divider = true) { m ->
        Row(m, verticalAlignment = Alignment.CenterVertically) {
            BasicTextField(
                value, onChange, Modifier.weight(1f),
                singleLine = true, textStyle = Typography.body17.copy(color = p.ink), cursorBrush = SolidColor(p.accent),
                visualTransformation = if (shown) VisualTransformation.None else PasswordVisualTransformation(),
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Password, imeAction = ImeAction.Go, autoCorrectEnabled = false),
                keyboardActions = KeyboardActions(onAny = { onGo() }),
            )
            Box(
                Modifier.size(36.dp).clickable { shown = !shown },
                contentAlignment = Alignment.Center,
            ) {
                Icon(
                    painterResource(R.drawable.ic_eye),
                    stringResource(if (shown) R.string.auth_password_hide_accessibilityLabel else R.string.auth_password_show_accessibilityLabel),
                    Modifier.size(20.dp).alpha(if (shown) 1f else 0.6f), tint = p.ink3,
                )
            }
        }
    }
}

@Composable
private fun FormMessage(text: String, isError: Boolean) {
    Text(text, style = Typography.meta13, color = if (isError) DC.palette.danger else DC.palette.ink3, modifier = Modifier.padding(horizontal = 4.dp))
}

/** TOKENS: solid primary button, 52 dp, full width, capsule. */
@Composable
fun SolidButton(title: String, busy: Boolean = false, onClick: () -> Unit) {
    val p = DC.palette
    Surface(onClick = { if (!busy) onClick() }, shape = CircleShape, color = p.accent, modifier = Modifier.fillMaxWidth().height(52.dp)) {
        Box(contentAlignment = Alignment.Center) {
            Text(title, style = Typography.button, color = p.onTint, modifier = Modifier.alpha(if (busy) 0f else 1f))
            if (busy) CircularProgressIndicator(Modifier.size(22.dp), color = p.onTint, strokeWidth = 2.dp)
        }
    }
}

@Composable
fun TextLink(title: String, onClick: () -> Unit) {
    Text(title, style = Typography.buttonS, color = DC.palette.accent,
        modifier = Modifier.clickable(onClick = onClick).padding(horizontal = 12.dp, vertical = 10.dp))
}

/** "Already have an account? Sign in": ink2 sentence, accent link. */
@Composable
private fun InlineLink(@StringRes sentence: Int, @StringRes link: Int, onClick: () -> Unit) {
    val p = DC.palette
    val linkText = stringResource(link)
    val full = stringResource(sentence, linkText)
    val at = full.indexOf(linkText)
    Text(
        buildAnnotatedString {
            append(full.substring(0, at.coerceAtLeast(0)))
            withStyle(SpanStyle(color = p.accent, fontWeight = androidx.compose.ui.text.font.FontWeight.Medium)) { append(linkText) }
            if (at >= 0) append(full.substring(at + linkText.length))
        },
        style = Typography.body15, color = p.ink2, textAlign = TextAlign.Center,
        modifier = Modifier.fillMaxWidth().clickable(onClick = onClick).padding(vertical = 10.dp),
    )
}

@Composable
private fun CheckEmail(address: String, sendAgain: suspend () -> Boolean) {
    val p = DC.palette
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    var wait by remember { mutableIntStateOf(30) }
    LaunchedEffect(wait > 0) { while (wait > 0) { delay(1000); wait-- } }
    Column(verticalArrangement = Arrangement.spacedBy(14.dp)) {
        Text(stringResource(R.string.auth_checkEmail_body, address), style = Typography.body15, color = p.ink2)
        Text(stringResource(R.string.auth_checkEmail_hint), style = Typography.meta13, color = p.ink3)
        Spacer(Modifier.height(4.dp))
        SolidButton(stringResource(R.string.auth_checkEmail_openMail)) {
            runCatching {
                context.startActivity(Intent.makeMainSelectorActivity(Intent.ACTION_MAIN, Intent.CATEGORY_APP_EMAIL).addFlags(Intent.FLAG_ACTIVITY_NEW_TASK))
            }
        }
        Box(Modifier.fillMaxWidth(), contentAlignment = Alignment.Center) {
            if (wait > 0) Text(stringResource(R.string.auth_checkEmail_sendAgainIn, wait), style = Typography.buttonS, color = p.ink3, modifier = Modifier.padding(10.dp))
            else TextLink(stringResource(R.string.auth_checkEmail_sendAgain)) { scope.launch { if (sendAgain()) wait = 30 } }
        }
    }
}

/** Six boxes over one numeric field; submits on the sixth digit (iOS VerifyCodeView). */
@Composable
private fun VerifyCode(verify: suspend (String) -> Int?, resend: suspend () -> Unit, changeEmail: () -> Unit) {
    val p = DC.palette
    val scope = rememberCoroutineScope()
    var code by remember { mutableStateOf("") }
    var error by remember { mutableStateOf<Int?>(null) }
    var busy by remember { mutableStateOf(false) }
    var wait by remember { mutableIntStateOf(30) }
    val requester = remember { FocusRequester() }
    LaunchedEffect(Unit) { runCatching { requester.requestFocus() } }
    LaunchedEffect(wait > 0) { while (wait > 0) { delay(1000); wait-- } }
    fun submit() {
        if (code.length != 6 || busy) return
        busy = true; error = null
        scope.launch {
            error = verify(code)
            busy = false
            if (error != null) code = ""
        }
    }
    val label = stringResource(R.string.auth_verify_field_accessibilityLabel)
    Column(verticalArrangement = Arrangement.spacedBy(14.dp)) {
        BasicTextField(
            code,
            { v -> val d = v.filter(Char::isDigit).take(6); code = d; if (d.length == 6) submit() },
            Modifier.focusRequester(requester).semantics { contentDescription = label },
            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.NumberPassword, imeAction = ImeAction.Done),
            keyboardActions = KeyboardActions(onDone = { submit() }),
            cursorBrush = SolidColor(androidx.compose.ui.graphics.Color.Transparent),
            textStyle = Typography.body17.copy(color = androidx.compose.ui.graphics.Color.Transparent),
            decorationBox = { inner ->
                Box {
                    Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        repeat(6) { i ->
                            val active = i == code.length
                            Box(
                                Modifier.weight(1f).height(56.dp).background(p.surface, RoundedCornerShape(12.dp))
                                    .border(if (active) 1.5.dp else 0.5.dp, if (active) p.ink else p.rule, RoundedCornerShape(12.dp)),
                                contentAlignment = Alignment.Center,
                            ) {
                                Text(code.getOrNull(i)?.toString() ?: "", style = Typography.titleL, color = p.ink)
                            }
                        }
                    }
                    Box(Modifier.alpha(0f)) { inner() }
                }
            },
        )
        error?.let { FormMessage(stringResource(it), isError = true) } ?: FormMessage(stringResource(R.string.auth_verify_hint), isError = false)
        SolidButton(stringResource(R.string.auth_verify_cta), busy) { submit() }
        Column(Modifier.fillMaxWidth(), horizontalAlignment = Alignment.CenterHorizontally) {
            if (wait > 0) Text(stringResource(R.string.auth_verify_resendIn, wait), style = Typography.buttonS, color = p.ink3, modifier = Modifier.padding(10.dp))
            else TextLink(stringResource(R.string.auth_verify_resend)) { scope.launch { resend(); wait = 30 } }
            TextLink(stringResource(R.string.auth_verify_changeEmail), changeEmail)
        }
    }
}

/** Guest taps the heart (iOS SignInPromptSheet): small sheet with the two ways in. */
@Composable
fun FavouritePrompt(onCreate: () -> Unit, onSignIn: () -> Unit, onNotNow: () -> Unit) {
    val p = DC.palette
    Column(
        Modifier.fillMaxWidth().navigationBarsPadding().padding(horizontal = 24.dp).padding(top = 12.dp, bottom = 16.dp),
        horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.spacedBy(10.dp),
    ) {
        Icon(painterResource(R.drawable.ic_heart), null, Modifier.size(32.dp), tint = p.accent)
        Text(stringResource(R.string.favourites_prompt_title), style = Typography.titleL, color = p.ink, textAlign = TextAlign.Center)
        Text(stringResource(R.string.favourites_prompt_body), style = Typography.body15, color = p.ink2, textAlign = TextAlign.Center)
        Spacer(Modifier.height(10.dp))
        SolidButton(stringResource(R.string.favourites_prompt_createAccount), onClick = onCreate)
        TextLink(stringResource(R.string.favourites_prompt_signIn), onSignIn)
        TextLink(stringResource(R.string.favourites_prompt_notNow), onNotNow)
    }
}

/** "By continuing you agree to the Terms and Privacy Policy", both names linking to the web pages (iOS auth.legal). */
@Composable
private fun LegalText(language: String) {
    val p = DC.palette
    val full = stringResource(R.string.auth_legal)
    val links = listOf(
        stringResource(R.string.auth_legal_terms) to "https://www.dailyclassical.co/terms?locale=$language",
        stringResource(R.string.auth_legal_privacy) to "https://www.dailyclassical.co/privacy?locale=$language",
    )
    val text = buildAnnotatedString {
        append(full)
        links.forEach { (label, url) ->
            val at = full.indexOf(label)
            if (at >= 0) addLink(
                androidx.compose.ui.text.LinkAnnotation.Url(
                    url, androidx.compose.ui.text.TextLinkStyles(androidx.compose.ui.text.SpanStyle(color = p.accent)),
                ),
                at, at + label.length,
            )
        }
    }
    Text(text, style = Typography.caption, color = p.ink3, textAlign = TextAlign.Center, modifier = Modifier.fillMaxWidth())
}
