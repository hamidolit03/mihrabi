package com.example.ui.components

import androidx.activity.compose.BackHandler
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.CloudDone
import androidx.compose.material.icons.filled.ErrorOutline
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.LockReset
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.Visibility
import androidx.compose.material.icons.filled.VisibilityOff
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.credentials.CredentialManager
import com.example.R
import com.example.auth.onEmailSignInSubmitted
import com.example.auth.onEmailSignUpSubmitted
import com.example.auth.onFacebookSignInClicked
import com.example.auth.onGoogleSignInClicked
import com.example.auth.onPasswordResetRequested
import com.example.i18n.AppLanguage
import com.example.i18n.L10n
import com.example.ui.theme.AmiriFontFamily
import com.example.ui.theme.AtmosphericSkyCanvas
import com.example.ui.theme.DayTimeAtmosphere

private enum class AuthScreenMode {
    SIGN_IN,
    SIGN_UP,
    RESET_PASSWORD
}

private enum class ActiveAuthAction {
    NONE,
    EMAIL,
    GOOGLE,
    FACEBOOK
}

/**
 * Full Islamic-styled authentication experience supporting:
 * - Sign In (Email & Password, Google, Facebook)
 * - Create Account / Sign Up (Full Name, Email, Password, Confirm Password, Google, Facebook)
 * - Reset Password (Forgot Password email recovery flow)
 * With crisp platform brand icons for Google, Facebook, and Email.
 */
@Composable
fun MihrabAuthScreen(
    lang: AppLanguage,
    atmosphere: DayTimeAtmosphere,
    onAuthSuccess: (providerLabel: String) -> Unit
) {
    val context = LocalContext.current
    val focusManager = LocalFocusManager.current
    val scope = rememberCoroutineScope()
    val credentialManager = remember(context) { CredentialManager.create(context) }

    var mode by rememberSaveable { mutableStateOf(AuthScreenMode.SIGN_IN) }
    var activeAction by remember { mutableStateOf(ActiveAuthAction.NONE) }
    var authError by remember { mutableStateOf<String?>(null) }
    var resetSuccessEmail by remember { mutableStateOf<String?>(null) }

    var fullName by rememberSaveable { mutableStateOf("") }
    var email by rememberSaveable { mutableStateOf("") }
    var password by remember { mutableStateOf("") }
    var confirmPassword by remember { mutableStateOf("") }
    var showPassword by remember { mutableStateOf(false) }
    var showConfirmPassword by remember { mutableStateOf(false) }

    val isBusy = activeAction != ActiveAuthAction.NONE

    fun switchMode(next: AuthScreenMode) {
        if (isBusy) return
        mode = next
        authError = null
        resetSuccessEmail = null
        password = ""
        confirmPassword = ""
        showPassword = false
        showConfirmPassword = false
    }

    BackHandler(enabled = mode != AuthScreenMode.SIGN_IN) {
        switchMode(AuthScreenMode.SIGN_IN)
    }

    fun launchGoogleSignIn() {
        focusManager.clearFocus()
        activeAction = ActiveAuthAction.GOOGLE
        authError = null
        onGoogleSignInClicked(
            context = context,
            credentialManager = credentialManager,
            onAuthSuccess = {
                activeAction = ActiveAuthAction.NONE
                onAuthSuccess("Google")
            },
            onAuthError = { msg ->
                activeAction = ActiveAuthAction.NONE
                authError = msg
            },
            scope = scope,
            onAuthCancelled = {
                activeAction = ActiveAuthAction.NONE
            }
        )
    }

    fun launchFacebookSignIn() {
        focusManager.clearFocus()
        activeAction = ActiveAuthAction.FACEBOOK
        authError = null
        onFacebookSignInClicked(
            context = context,
            lang = lang,
            scope = scope,
            onAuthSuccess = {
                activeAction = ActiveAuthAction.NONE
                onAuthSuccess("Facebook")
            },
            onAuthError = { msg ->
                activeAction = ActiveAuthAction.NONE
                authError = msg
            },
            onAuthCancelled = {
                activeAction = ActiveAuthAction.NONE
            }
        )
    }

    fun submitEmailSignIn() {
        focusManager.clearFocus()
        activeAction = ActiveAuthAction.EMAIL
        authError = null
        onEmailSignInSubmitted(
            email = email,
            password = password,
            lang = lang,
            scope = scope,
            onSuccess = {
                activeAction = ActiveAuthAction.NONE
                password = ""
                onAuthSuccess(L10n.tr(lang, "البريد الإلكتروني", "Email", "E-mail"))
            },
            onError = { msg ->
                activeAction = ActiveAuthAction.NONE
                authError = msg
            }
        )
    }

    fun submitEmailSignUp() {
        focusManager.clearFocus()
        activeAction = ActiveAuthAction.EMAIL
        authError = null
        onEmailSignUpSubmitted(
            fullName = fullName,
            email = email,
            password = password,
            confirmPassword = confirmPassword,
            lang = lang,
            scope = scope,
            onSuccess = {
                activeAction = ActiveAuthAction.NONE
                password = ""
                confirmPassword = ""
                onAuthSuccess(L10n.tr(lang, "البريد الإلكتروني", "Email", "E-mail"))
            },
            onError = { msg ->
                activeAction = ActiveAuthAction.NONE
                authError = msg
            }
        )
    }

    fun submitPasswordReset() {
        focusManager.clearFocus()
        activeAction = ActiveAuthAction.EMAIL
        authError = null
        resetSuccessEmail = null
        onPasswordResetRequested(
            email = email,
            lang = lang,
            scope = scope,
            onSuccess = {
                activeAction = ActiveAuthAction.NONE
                resetSuccessEmail = email.trim()
            },
            onError = { msg ->
                activeAction = ActiveAuthAction.NONE
                authError = msg
            }
        )
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .imePadding()
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 18.dp, vertical = 12.dp),
        contentAlignment = Alignment.TopCenter
    ) {
        Card(
            shape = RoundedCornerShape(26.dp),
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceContainer),
            border = BorderStroke(1.dp, atmosphere.borderGlow.copy(alpha = 0.45f)),
            modifier = Modifier
                .fillMaxWidth()
                .widthIn(max = 480.dp)
                .testTag("mihrab_auth_card")
        ) {
            Column(modifier = Modifier.fillMaxWidth()) {
                // Ornamental Time-of-Day Sky Header
                AuthHeroHeader(
                    mode = mode,
                    lang = lang,
                    atmosphere = atmosphere
                )

                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 20.dp, vertical = 18.dp),
                    verticalArrangement = Arrangement.spacedBy(14.dp)
                ) {
                    // Mode Switcher between Sign In and Create Account (hidden in Reset Password view)
                    if (mode != AuthScreenMode.RESET_PASSWORD) {
                        MihrabSegmentedSwitch(
                            options = listOf(
                                MihrabSegmentOption(
                                    label = L10n.tr(lang, "تسجيل الدخول", "Sign In", "Connexion"),
                                    testTag = "auth_tab_sign_in"
                                ),
                                MihrabSegmentOption(
                                    label = L10n.tr(lang, "إنشاء حساب", "Sign Up", "Inscription"),
                                    testTag = "auth_tab_sign_up"
                                )
                            ),
                            selectedIndex = if (mode == AuthScreenMode.SIGN_IN) 0 else 1,
                            onSelect = { idx ->
                                switchMode(if (idx == 0) AuthScreenMode.SIGN_IN else AuthScreenMode.SIGN_UP)
                            },
                            enabled = !isBusy
                        )
                    }

                    // Animated Content between Sign In / Sign Up / Reset Password
                    AnimatedContent(
                        targetState = mode,
                        transitionSpec = { fadeIn() togetherWith fadeOut() },
                        label = "auth_mode_transition"
                    ) { currentMode ->
                        Column(
                            modifier = Modifier.fillMaxWidth(),
                            verticalArrangement = Arrangement.spacedBy(12.dp)
                        ) {
                            when (currentMode) {
                                AuthScreenMode.SIGN_IN -> {
                                    EmailField(
                                        value = email,
                                        onValueChange = { email = it; authError = null },
                                        lang = lang,
                                        enabled = !isBusy,
                                        imeAction = ImeAction.Next,
                                        testTag = "auth_signin_email_input"
                                    )

                                    PasswordField(
                                        value = password,
                                        onValueChange = { password = it; authError = null },
                                        label = L10n.tr(lang, "كلمة المرور", "Password", "Mot de passe"),
                                        visible = showPassword,
                                        onToggleVisibility = { showPassword = !showPassword },
                                        enabled = !isBusy,
                                        imeAction = ImeAction.Done,
                                        onDone = { submitEmailSignIn() },
                                        testTag = "auth_signin_password_input"
                                    )

                                    Box(modifier = Modifier.fillMaxWidth()) {
                                        TextButton(
                                            onClick = { switchMode(AuthScreenMode.RESET_PASSWORD) },
                                            enabled = !isBusy,
                                            modifier = Modifier
                                                .align(Alignment.CenterEnd)
                                                .testTag("auth_forgot_password_button")
                                        ) {
                                            Text(
                                                text = L10n.tr(
                                                    lang,
                                                    "نسيت كلمة المرور؟",
                                                    "Forgot Password?",
                                                    "Mot de passe oublié ?"
                                                ),
                                                style = MaterialTheme.typography.labelLarge,
                                                color = MaterialTheme.colorScheme.primary
                                            )
                                        }
                                    }

                                    AuthFeedbackBanner(error = authError, success = null)

                                    Button(
                                        onClick = { submitEmailSignIn() },
                                        enabled = !isBusy,
                                        shape = RoundedCornerShape(16.dp),
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .height(52.dp)
                                            .testTag("email_sign_in_submit_button")
                                    ) {
                                        if (activeAction == ActiveAuthAction.EMAIL) {
                                            CircularProgressIndicator(
                                                modifier = Modifier.size(20.dp),
                                                color = MaterialTheme.colorScheme.onPrimary,
                                                strokeWidth = 2.dp
                                            )
                                        } else {
                                            Text(
                                                text = L10n.tr(lang, "تسجيل الدخول بالبريد", "Sign In with Email", "Connexion par e-mail"),
                                                style = MaterialTheme.typography.titleSmall,
                                                fontWeight = FontWeight.Bold
                                            )
                                        }
                                    }

                                    SocialAuthDivider(
                                        label = L10n.tr(lang, "أو المتابعة عبر المنصات", "Or continue with", "Ou continuer avec")
                                    )

                                    SocialProviderButtons(
                                        lang = lang,
                                        activeAction = activeAction,
                                        isSignUp = false,
                                        onGoogleClick = { launchGoogleSignIn() },
                                        onFacebookClick = { launchFacebookSignIn() }
                                    )
                                }

                                AuthScreenMode.SIGN_UP -> {
                                    OutlinedTextField(
                                        value = fullName,
                                        onValueChange = { fullName = it; authError = null },
                                        label = { Text(L10n.tr(lang, "الاسم الكامل", "Full Name", "Nom complet")) },
                                        leadingIcon = {
                                            Icon(
                                                imageVector = Icons.Filled.Person,
                                                contentDescription = null,
                                                tint = MaterialTheme.colorScheme.primary
                                            )
                                        },
                                        singleLine = true,
                                        enabled = !isBusy,
                                        keyboardOptions = KeyboardOptions(
                                            keyboardType = KeyboardType.Text,
                                            imeAction = ImeAction.Next
                                        ),
                                        shape = RoundedCornerShape(14.dp),
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .testTag("auth_signup_name_input")
                                    )

                                    EmailField(
                                        value = email,
                                        onValueChange = { email = it; authError = null },
                                        lang = lang,
                                        enabled = !isBusy,
                                        imeAction = ImeAction.Next,
                                        testTag = "auth_signup_email_input"
                                    )

                                    PasswordField(
                                        value = password,
                                        onValueChange = { password = it; authError = null },
                                        label = L10n.tr(lang, "كلمة المرور (8 أحرف فأكثر)", "Password (8+ chars)", "Mot de passe (8+ car.)"),
                                        visible = showPassword,
                                        onToggleVisibility = { showPassword = !showPassword },
                                        enabled = !isBusy,
                                        imeAction = ImeAction.Next,
                                        onDone = {},
                                        testTag = "auth_signup_password_input"
                                    )

                                    PasswordField(
                                        value = confirmPassword,
                                        onValueChange = { confirmPassword = it; authError = null },
                                        label = L10n.tr(lang, "تأكيد كلمة المرور", "Confirm Password", "Confirmer le mot de passe"),
                                        visible = showConfirmPassword,
                                        onToggleVisibility = { showConfirmPassword = !showConfirmPassword },
                                        enabled = !isBusy,
                                        imeAction = ImeAction.Done,
                                        onDone = { submitEmailSignUp() },
                                        testTag = "auth_signup_confirm_password_input"
                                    )

                                    AuthFeedbackBanner(error = authError, success = null)

                                    Button(
                                        onClick = { submitEmailSignUp() },
                                        enabled = !isBusy,
                                        shape = RoundedCornerShape(16.dp),
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .height(52.dp)
                                            .testTag("email_sign_up_submit_button")
                                    ) {
                                        if (activeAction == ActiveAuthAction.EMAIL) {
                                            CircularProgressIndicator(
                                                modifier = Modifier.size(20.dp),
                                                color = MaterialTheme.colorScheme.onPrimary,
                                                strokeWidth = 2.dp
                                            )
                                        } else {
                                            Text(
                                                text = L10n.tr(lang, "إنشاء حساب جديد", "Create Account", "Créer un compte"),
                                                style = MaterialTheme.typography.titleSmall,
                                                fontWeight = FontWeight.Bold
                                            )
                                        }
                                    }

                                    SocialAuthDivider(
                                        label = L10n.tr(lang, "أو التسجيل السريع عبر", "Or sign up quickly with", "Ou s'inscrire via")
                                    )

                                    SocialProviderButtons(
                                        lang = lang,
                                        activeAction = activeAction,
                                        isSignUp = true,
                                        onGoogleClick = { launchGoogleSignIn() },
                                        onFacebookClick = { launchFacebookSignIn() }
                                    )
                                }

                                AuthScreenMode.RESET_PASSWORD -> {
                                    Text(
                                        text = L10n.tr(
                                            lang,
                                            "أدخل بريدك الإلكتروني المسجّل وسنرسل إليك رابطاً آمناً لإعادة تعيين كلمة المرور واستعادة حسابك.",
                                            "Enter your registered email address and we'll send you a secure link to reset your password.",
                                            "Saisissez votre adresse e-mail enregistrée pour recevoir un lien sécurisé de réinitialisation."
                                        ),
                                        style = MaterialTheme.typography.bodyMedium,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                                        textAlign = TextAlign.Center,
                                        modifier = Modifier.fillMaxWidth()
                                    )

                                    EmailField(
                                        value = email,
                                        onValueChange = { email = it; authError = null; resetSuccessEmail = null },
                                        lang = lang,
                                        enabled = !isBusy,
                                        imeAction = ImeAction.Done,
                                        onDone = { submitPasswordReset() },
                                        testTag = "auth_reset_email_input"
                                    )

                                    val successText = resetSuccessEmail?.let { sentTo ->
                                        L10n.tr(
                                            lang,
                                            "تم إرسال رابط إعادة تعيين كلمة المرور إلى $sentTo. تفقد بريدك الوارد أو مجلد الرسائل غير المرغوب فيها.",
                                            "A password reset link was sent to $sentTo. Please check your inbox or spam folder.",
                                            "Un lien de réinitialisation a été envoyé à $sentTo. Vérifiez votre boîte de réception."
                                        )
                                    }
                                    AuthFeedbackBanner(error = authError, success = successText)

                                    Button(
                                        onClick = { submitPasswordReset() },
                                        enabled = !isBusy,
                                        shape = RoundedCornerShape(16.dp),
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .height(52.dp)
                                            .testTag("auth_send_reset_link_button")
                                    ) {
                                        if (activeAction == ActiveAuthAction.EMAIL) {
                                            CircularProgressIndicator(
                                                modifier = Modifier.size(20.dp),
                                                color = MaterialTheme.colorScheme.onPrimary,
                                                strokeWidth = 2.dp
                                            )
                                        } else {
                                            Icon(
                                                imageVector = Icons.Filled.LockReset,
                                                contentDescription = null,
                                                modifier = Modifier.size(20.dp)
                                            )
                                            Spacer(Modifier.width(8.dp))
                                            Text(
                                                text = L10n.tr(
                                                    lang,
                                                    "إرسال رابط إعادة التعيين",
                                                    "Send Reset Link",
                                                    "Envoyer le lien"
                                                ),
                                                style = MaterialTheme.typography.titleSmall,
                                                fontWeight = FontWeight.Bold
                                            )
                                        }
                                    }

                                    OutlinedButton(
                                        onClick = { switchMode(AuthScreenMode.SIGN_IN) },
                                        enabled = !isBusy,
                                        shape = RoundedCornerShape(16.dp),
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .height(48.dp)
                                            .testTag("auth_back_to_signin_button")
                                    ) {
                                        Icon(
                                            imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                                            contentDescription = null,
                                            modifier = Modifier.size(18.dp)
                                        )
                                        Spacer(Modifier.width(8.dp))
                                        Text(
                                            text = L10n.tr(
                                                lang,
                                                "العودة إلى تسجيل الدخول",
                                                "Back to Sign In",
                                                "Retour à la connexion"
                                            )
                                        )
                                    }
                                }
                            }
                        }
                    }

                    // Subtle Offline Assurance Note
                    Text(
                        text = L10n.tr(
                            lang,
                            "جميع الخدمات الأساسية في محرابي تبقى مجانية ومتاحة دون تسجيل. تسجيل الدخول اختياري للمزامنة السحابية ومجموعات الختم.",
                            "All core Mihrabi worship tools remain free offline without an account. Sign in optionally for cloud sync and family Khatm circles.",
                            "Toutes les fonctions de base restent gratuites hors ligne. La connexion est optionnelle pour la synchronisation Cloud."
                        ),
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        textAlign = TextAlign.Center,
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(top = 4.dp)
                    )
                }
            }
        }
    }
}

@Composable
private fun AuthHeroHeader(
    mode: AuthScreenMode,
    lang: AppLanguage,
    atmosphere: DayTimeAtmosphere
) {
    val (title, subtitle, icon) = when (mode) {
        AuthScreenMode.SIGN_IN -> Triple(
            L10n.tr(lang, "تسجيل الدخول", "Welcome Back", "Connexion"),
            L10n.tr(lang, "مزامنة عباداتك ومجموعات ختم القرآن بأمان", "Sync your worship logs & family Khatm circles", "Synchronisez vos adorations et cercles Khatm"),
            Icons.Filled.CloudDone
        )
        AuthScreenMode.SIGN_UP -> Triple(
            L10n.tr(lang, "إنشاء حساب جديد", "Create Account", "Créer un compte"),
            L10n.tr(lang, "احفظ سجل عباداتك وعلاماتك القرآنية في السحابة", "Keep your bookmarks & worship progress backed up", "Sauvegardez vos favoris et progrès dans le Cloud"),
            Icons.Filled.Person
        )
        AuthScreenMode.RESET_PASSWORD -> Triple(
            L10n.tr(lang, "إعادة تعيين كلمة المرور", "Reset Password", "Mot de passe oublié"),
            L10n.tr(lang, "استعد الوصول الآمن إلى حسابك بسهولة", "Recover secure access to your account", "Récupérez l'accès à votre compte en toute sécurité"),
            Icons.Filled.LockReset
        )
    }

    Box(
        modifier = Modifier
            .fillMaxWidth()
            .background(atmosphere.skyBrush)
    ) {
        AtmosphericSkyCanvas(
            period = atmosphere.period,
            modifier = Modifier.matchParentSize()
        )
        Canvas(modifier = Modifier.matchParentSize()) {
            val archPath = Path().apply {
                moveTo(size.width * 0.24f, size.height)
                lineTo(size.width * 0.24f, size.height * 0.42f)
                quadraticTo(
                    size.width * 0.5f,
                    -size.height * 0.08f,
                    size.width * 0.76f,
                    size.height * 0.42f
                )
                lineTo(size.width * 0.76f, size.height)
            }
            drawPath(
                archPath,
                color = atmosphere.accent.copy(alpha = 0.22f),
                style = Stroke(width = 2.4f)
            )
        }
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 20.dp, vertical = 22.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Box(
                modifier = Modifier
                    .size(56.dp)
                    .clip(CircleShape)
                    .background(atmosphere.badgeBg),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = icon,
                    contentDescription = null,
                    tint = atmosphere.accent,
                    modifier = Modifier.size(30.dp)
                )
            }
            Text(
                text = title,
                fontFamily = AmiriFontFamily,
                fontSize = 26.sp,
                fontWeight = FontWeight.Bold,
                color = Color(0xFFFFF5DC),
                textAlign = TextAlign.Center
            )
            Text(
                text = subtitle,
                style = MaterialTheme.typography.bodySmall,
                color = Color(0xE0F4E4C1),
                textAlign = TextAlign.Center
            )
        }
    }
}

@Composable
private fun EmailField(
    value: String,
    onValueChange: (String) -> Unit,
    lang: AppLanguage,
    enabled: Boolean,
    imeAction: ImeAction,
    onDone: () -> Unit = {},
    testTag: String
) {
    OutlinedTextField(
        value = value,
        onValueChange = onValueChange,
        label = { Text(L10n.tr(lang, "البريد الإلكتروني", "Email Address", "Adresse e-mail")) },
        leadingIcon = {
            Image(
                painter = painterResource(R.drawable.ic_provider_email),
                contentDescription = L10n.tr(lang, "أيقونة البريد الإلكتروني", "Email icon", "Icône e-mail"),
                modifier = Modifier.size(20.dp)
            )
        },
        singleLine = true,
        enabled = enabled,
        keyboardOptions = KeyboardOptions(
            keyboardType = KeyboardType.Email,
            imeAction = imeAction
        ),
        keyboardActions = KeyboardActions(onDone = { onDone() }),
        shape = RoundedCornerShape(14.dp),
        modifier = Modifier
            .fillMaxWidth()
            .testTag(testTag)
    )
}

@Composable
private fun PasswordField(
    value: String,
    onValueChange: (String) -> Unit,
    label: String,
    visible: Boolean,
    onToggleVisibility: () -> Unit,
    enabled: Boolean,
    imeAction: ImeAction,
    onDone: () -> Unit,
    testTag: String
) {
    OutlinedTextField(
        value = value,
        onValueChange = onValueChange,
        label = { Text(label) },
        leadingIcon = {
            Icon(
                imageVector = Icons.Filled.Lock,
                contentDescription = null,
                tint = MaterialTheme.colorScheme.primary
            )
        },
        trailingIcon = {
            IconButton(
                onClick = onToggleVisibility,
                enabled = enabled
            ) {
                Icon(
                    imageVector = if (visible) Icons.Filled.VisibilityOff else Icons.Filled.Visibility,
                    contentDescription = if (visible) "Hide password" else "Show password"
                )
            }
        },
        visualTransformation = if (visible) VisualTransformation.None else PasswordVisualTransformation(),
        singleLine = true,
        enabled = enabled,
        keyboardOptions = KeyboardOptions(
            keyboardType = KeyboardType.Password,
            imeAction = imeAction
        ),
        keyboardActions = KeyboardActions(onDone = { onDone() }),
        shape = RoundedCornerShape(14.dp),
        modifier = Modifier
            .fillMaxWidth()
            .testTag(testTag)
    )
}

@Composable
private fun SocialAuthDivider(label: String) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 2.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        HorizontalDivider(
            modifier = Modifier.weight(1f),
            color = MaterialTheme.colorScheme.outline.copy(alpha = 0.3f)
        )
        Text(
            text = label,
            style = MaterialTheme.typography.labelSmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
        HorizontalDivider(
            modifier = Modifier.weight(1f),
            color = MaterialTheme.colorScheme.outline.copy(alpha = 0.3f)
        )
    }
}

@Composable
private fun SocialProviderButtons(
    lang: AppLanguage,
    activeAction: ActiveAuthAction,
    isSignUp: Boolean,
    onGoogleClick: () -> Unit,
    onFacebookClick: () -> Unit
) {
    val isBusy = activeAction != ActiveAuthAction.NONE

    Column(
        modifier = Modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        // Google Sign-In Button with official multi-color Google G icon
        OutlinedButton(
            onClick = onGoogleClick,
            enabled = !isBusy,
            shape = RoundedCornerShape(16.dp),
            border = BorderStroke(1.2.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.45f)),
            colors = ButtonDefaults.outlinedButtonColors(
                containerColor = MaterialTheme.colorScheme.surfaceContainerHigh,
                contentColor = MaterialTheme.colorScheme.onSurface
            ),
            modifier = Modifier
                .fillMaxWidth()
                .height(52.dp)
                .testTag("google_sign_in_button")
        ) {
            if (activeAction == ActiveAuthAction.GOOGLE) {
                CircularProgressIndicator(
                    modifier = Modifier.size(20.dp),
                    strokeWidth = 2.dp
                )
            } else {
                Image(
                    painter = painterResource(R.drawable.ic_provider_google),
                    contentDescription = "Google",
                    modifier = Modifier.size(22.dp)
                )
                Spacer(Modifier.width(12.dp))
                Text(
                    text = if (isSignUp) {
                        L10n.tr(lang, "التسجيل بحساب Google", "Sign up with Google", "S'inscrire avec Google")
                    } else {
                        L10n.tr(lang, "تسجيل الدخول بحساب Google", "Continue with Google", "Continuer avec Google")
                    },
                    style = MaterialTheme.typography.titleSmall,
                    fontWeight = FontWeight.SemiBold
                )
            }
        }

        // Facebook Sign-In Button with authentic Facebook brand icon
        Button(
            onClick = onFacebookClick,
            enabled = !isBusy,
            shape = RoundedCornerShape(16.dp),
            colors = ButtonDefaults.buttonColors(
                containerColor = Color(0xFF1877F2),
                contentColor = Color.White,
                disabledContainerColor = Color(0xFF1877F2).copy(alpha = 0.5f),
                disabledContentColor = Color.White.copy(alpha = 0.7f)
            ),
            modifier = Modifier
                .fillMaxWidth()
                .height(52.dp)
                .testTag("facebook_sign_in_button")
        ) {
            if (activeAction == ActiveAuthAction.FACEBOOK) {
                CircularProgressIndicator(
                    modifier = Modifier.size(20.dp),
                    color = Color.White,
                    strokeWidth = 2.dp
                )
            } else {
                Surface(
                    shape = CircleShape,
                    color = Color.White,
                    modifier = Modifier.size(24.dp)
                ) {
                    Box(contentAlignment = Alignment.Center) {
                        Image(
                            painter = painterResource(R.drawable.ic_provider_facebook),
                            contentDescription = "Facebook",
                            modifier = Modifier.size(22.dp)
                        )
                    }
                }
                Spacer(Modifier.width(12.dp))
                Text(
                    text = if (isSignUp) {
                        L10n.tr(lang, "التسجيل بحساب Facebook", "Sign up with Facebook", "S'inscrire avec Facebook")
                    } else {
                        L10n.tr(lang, "تسجيل الدخول بحساب Facebook", "Continue with Facebook", "Continuer avec Facebook")
                    },
                    style = MaterialTheme.typography.titleSmall,
                    fontWeight = FontWeight.SemiBold
                )
            }
        }
    }
}

@Composable
private fun AuthFeedbackBanner(
    error: String?,
    success: String?
) {
    if (error != null) {
        Surface(
            color = MaterialTheme.colorScheme.errorContainer.copy(alpha = 0.85f),
            shape = RoundedCornerShape(14.dp),
            modifier = Modifier
                .fillMaxWidth()
                .testTag("auth_error_banner")
        ) {
            Row(
                modifier = Modifier.padding(12.dp),
                horizontalArrangement = Arrangement.spacedBy(10.dp),
                verticalAlignment = Alignment.Top
            ) {
                Icon(
                    imageVector = Icons.Filled.ErrorOutline,
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.onErrorContainer,
                    modifier = Modifier.size(20.dp)
                )
                Text(
                    text = error,
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onErrorContainer
                )
            }
        }
    }
    if (success != null) {
        Surface(
            color = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.85f),
            shape = RoundedCornerShape(14.dp),
            modifier = Modifier
                .fillMaxWidth()
                .testTag("auth_success_banner")
        ) {
            Row(
                modifier = Modifier.padding(12.dp),
                horizontalArrangement = Arrangement.spacedBy(10.dp),
                verticalAlignment = Alignment.Top
            ) {
                Icon(
                    imageVector = Icons.Filled.CheckCircle,
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.primary,
                    modifier = Modifier.size(20.dp)
                )
                Text(
                    text = success,
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onPrimaryContainer
                )
            }
        }
    }
}
