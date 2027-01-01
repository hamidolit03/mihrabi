package com.example.auth

import android.content.Context
import android.util.Log
import android.util.Patterns
import com.example.i18n.AppLanguage
import com.example.i18n.L10n
import com.google.firebase.Firebase
import com.google.firebase.auth.EmailAuthProvider
import com.google.firebase.auth.FirebaseAuthException
import com.google.firebase.auth.OAuthProvider
import com.google.firebase.auth.auth
import com.google.firebase.auth.userProfileChangeRequest
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.launch
import kotlinx.coroutines.tasks.await

fun isValidEmailAddress(email: String): Boolean {
    val clean = email.trim()
    return clean.isNotEmpty() && Patterns.EMAIL_ADDRESS.matcher(clean).matches()
}

/**
 * Signs in an existing user using Firebase EmailAuthProvider credentials.
 */
fun onEmailSignInSubmitted(
    email: String,
    password: String,
    lang: AppLanguage,
    scope: CoroutineScope,
    onSuccess: () -> Unit,
    onError: (String) -> Unit
) {
    val cleanEmail = email.trim()
    if (!isValidEmailAddress(cleanEmail)) {
        onError(
            L10n.tr(
                lang,
                "يرجى إدخال بريد إلكتروني صحيح.",
                "Please enter a valid email address.",
                "Veuillez saisir une adresse e-mail valide."
            )
        )
        return
    }
    if (password.length < 6) {
        onError(
            L10n.tr(
                lang,
                "يجب أن تتكون كلمة المرور من 6 أحرف على الأقل.",
                "Password must be at least 6 characters.",
                "Le mot de passe doit contenir au moins 6 caractères."
            )
        )
        return
    }

    scope.launch {
        try {
            val credential = EmailAuthProvider.getCredential(cleanEmail, password)
            Firebase.auth.signInWithCredential(credential).await()
            onSuccess()
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            Log.w("Auth", "Email sign-in failed: ${e.javaClass.simpleName}")
            onError(mapFirebaseAuthError(e, lang, isFacebook = false))
        }
    }
}

/**
 * Registers a new user account via Firebase Auth with display name, email, and password.
 */
fun onEmailSignUpSubmitted(
    fullName: String,
    email: String,
    password: String,
    confirmPassword: String,
    lang: AppLanguage,
    scope: CoroutineScope,
    onSuccess: () -> Unit,
    onError: (String) -> Unit
) {
    val cleanName = fullName.trim().take(80)
    val cleanEmail = email.trim()

    if (cleanName.length < 2) {
        onError(
            L10n.tr(
                lang,
                "يرجى إدخال الاسم الكامل (حرفين على الأقل).",
                "Please enter your full name (at least 2 characters).",
                "Veuillez saisir votre nom complet."
            )
        )
        return
    }
    if (!isValidEmailAddress(cleanEmail)) {
        onError(
            L10n.tr(
                lang,
                "يرجى إدخال بريد إلكتروني صحيح.",
                "Please enter a valid email address.",
                "Veuillez saisir une adresse e-mail valide."
            )
        )
        return
    }
    if (password.length < 8) {
        onError(
            L10n.tr(
                lang,
                "لأمان حسابك، يجب أن تتكون كلمة المرور من 8 أحرف على الأقل.",
                "For account security, password must be at least 8 characters.",
                "Pour votre sécurité, le mot de passe doit contenir au moins 8 caractères."
            )
        )
        return
    }
    if (password != confirmPassword) {
        onError(
            L10n.tr(
                lang,
                "كلمتا المرور غير متطابقتين.",
                "Passwords do not match.",
                "Les mots de passe ne correspondent pas."
            )
        )
        return
    }

    scope.launch {
        try {
            val authResult = Firebase.auth.createUserWithEmailAndPassword(cleanEmail, password).await()
            val user = authResult.user
            if (user != null) {
                try {
                    user.updateProfile(
                        userProfileChangeRequest {
                            displayName = cleanName
                        }
                    ).await()
                } catch (e: CancellationException) {
                    throw e
                } catch (_: Exception) {
                    // Display name update is best-effort after account creation
                }
            }
            onSuccess()
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            Log.w("Auth", "Email sign-up failed: ${e.javaClass.simpleName}")
            onError(mapFirebaseAuthError(e, lang, isFacebook = false))
        }
    }
}

/**
 * Sends a password reset link via Firebase Authentication.
 */
fun onPasswordResetRequested(
    email: String,
    lang: AppLanguage,
    scope: CoroutineScope,
    onSuccess: () -> Unit,
    onError: (String) -> Unit
) {
    val cleanEmail = email.trim()
    if (!isValidEmailAddress(cleanEmail)) {
        onError(
            L10n.tr(
                lang,
                "يرجى إدخال البريد الإلكتروني المسجّل لديك بشكل صحيح.",
                "Please enter a valid registered email address.",
                "Veuillez saisir une adresse e-mail valide."
            )
        )
        return
    }

    scope.launch {
        try {
            Firebase.auth.sendPasswordResetEmail(cleanEmail).await()
            onSuccess()
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            Log.w("Auth", "Password reset failed: ${e.javaClass.simpleName}")
            onError(mapFirebaseAuthError(e, lang, isFacebook = false))
        }
    }
}

/**
 * Initiates federated Facebook Sign-In via Firebase Auth OAuthProvider ("facebook.com").
 */
fun onFacebookSignInClicked(
    context: Context,
    lang: AppLanguage,
    scope: CoroutineScope,
    onAuthSuccess: () -> Unit,
    onAuthError: (String) -> Unit,
    onAuthCancelled: () -> Unit = {}
) {
    val activity = context.findActivity() ?: run {
        onAuthError(
            L10n.tr(
                lang,
                "تعذر فتح نافذة تسجيل الدخول عبر فيسبوك حالياً.",
                "Unable to launch Facebook Sign-In without an Activity context.",
                "Impossible de lancer la connexion Facebook."
            )
        )
        return
    }

    scope.launch {
        try {
            val pending = Firebase.auth.pendingAuthResult
            if (pending != null) {
                pending.await()
                onAuthSuccess()
                return@launch
            }
            val provider = OAuthProvider.newBuilder("facebook.com")
                .setScopes(listOf("email", "public_profile"))
                .build()
            Firebase.auth.startActivityForSignInWithProvider(activity, provider).await()
            onAuthSuccess()
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            val msgLower = e.message.orEmpty().lowercase()
            if (msgLower.contains("cancel") || msgLower.contains("closed")) {
                onAuthCancelled()
            } else {
                Log.w("Auth", "Facebook sign-in failed: ${e.javaClass.simpleName}")
                onAuthError(mapFirebaseAuthError(e, lang, isFacebook = true))
            }
        }
    }
}

private fun mapFirebaseAuthError(
    e: Exception,
    lang: AppLanguage,
    isFacebook: Boolean
): String {
    val code = (e as? FirebaseAuthException)?.errorCode.orEmpty()
    val rawMsg = e.message.orEmpty()

    if (code == "ERROR_OPERATION_NOT_ALLOWED" ||
        rawMsg.contains("CONFIGURATION_NOT_FOUND", ignoreCase = true) ||
        rawMsg.contains("OPERATION_NOT_ALLOWED", ignoreCase = true)
    ) {
        return if (isFacebook) {
            L10n.tr(
                lang,
                "تسجيل الدخول عبر فيسبوك غير مفعّل بعد في لوحة تحكم Firebase (Authentication → Sign-in method → Facebook). يمكنك استخدام حساب Google حالياً.",
                "Facebook Sign-In must be enabled in Firebase Console (Authentication → Sign-in method → Facebook). You can sign in with Google right now.",
                "Activez Facebook dans la console Firebase (Authentication → Sign-in method). Vous pouvez utiliser Google dès maintenant."
            )
        } else {
            L10n.tr(
                lang,
                "تسجيل الدخول بالبريد وكلمة المرور غير مفعّل بعد في لوحة تحكم Firebase (Authentication → Sign-in method → Email/Password). يمكنك الدخول فوراً بحساب Google.",
                "Email/Password sign-in must be enabled in Firebase Console (Authentication → Sign-in method → Email/Password). Google Sign-In is ready right now.",
                "Activez E-mail/Mot de passe dans la console Firebase. La connexion Google est prête dès maintenant."
            )
        }
    }

    return when (code) {
        "ERROR_INVALID_EMAIL" -> L10n.tr(lang, "صيغة البريد الإلكتروني غير صحيحة.", "Invalid email address format.", "Adresse e-mail invalide.")
        "ERROR_WRONG_PASSWORD", "ERROR_INVALID_CREDENTIAL" -> L10n.tr(lang, "البريد الإلكتروني أو كلمة المرور غير صحيحة.", "Incorrect email or password.", "E-mail ou mot de passe incorrect.")
        "ERROR_USER_NOT_FOUND" -> L10n.tr(lang, "لا يوجد حساب مسجّل بهذا البريد الإلكتروني.", "No account found with this email address.", "Aucun compte trouvé avec cet e-mail.")
        "ERROR_EMAIL_ALREADY_IN_USE" -> L10n.tr(lang, "هذا البريد الإلكتروني مسجّل بالفعل. جرّب تسجيل الدخول.", "This email is already registered. Try signing in.", "Cet e-mail est déjà utilisé.")
        "ERROR_WEAK_PASSWORD" -> L10n.tr(lang, "كلمة المرور ضعيفة، يرجى اختيار كلمة مرور أقوى.", "Password is too weak. Please choose a stronger one.", "Mot de passe trop faible.")
        "ERROR_TOO_MANY_REQUESTS" -> L10n.tr(lang, "محاولات كثيرة متتالية، يرجى الانتظار قليلاً ثم المحاولة مجدداً.", "Too many attempts. Please wait a moment and try again.", "Trop de tentatives. Réessayez plus tard.")
        "ERROR_ACCOUNT_EXISTS_WITH_DIFFERENT_CREDENTIAL" -> L10n.tr(lang, "يوجد حساب بهذا البريد عبر وسيلة دخول أخرى (مثل Google).", "An account already exists with this email via another provider (e.g. Google).", "Un compte existe déjà avec cet e-mail via un autre fournisseur.")
        else -> L10n.tr(
            lang,
            "تعذر إتمام العملية حالياً. تحقق من الاتصال بالإنترنت وأعد المحاولة.",
            "Could not complete authentication. Check your internet connection and try again.",
            "Impossible de terminer l'authentification. Vérifiez votre connexion."
        )
    }
}
