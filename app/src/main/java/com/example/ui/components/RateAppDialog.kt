package com.example.ui.components

import android.app.Activity
import android.content.ActivityNotFoundException
import android.content.Context
import android.content.ContextWrapper
import android.content.Intent
import android.net.Uri
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Email
import androidx.compose.material.icons.filled.OpenInNew
import androidx.compose.material.icons.filled.Star
import androidx.compose.material.icons.outlined.StarOutline
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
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
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.scale
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import com.example.i18n.AppLanguage
import com.example.i18n.L10n
import com.example.ui.theme.AtmosphericSkyCanvas
import com.example.ui.theme.DayTimeAtmosphere
import com.google.android.play.core.review.ReviewManagerFactory

private const val MIHRABI_SUPPORT_EMAIL = "hamidolit03@gmail.com"

/**
 * Finds the hosting [Activity] from any Compose [Context].
 */
private tailrec fun Context.findActivity(): Activity? = when (this) {
    is Activity -> this
    is ContextWrapper -> baseContext.findActivity()
    else -> null
}

/**
 * Opens Google Play's native In-App Review sheet when available, gracefully falling back
 * to the Google Play Store app or web listing so rating always works on every device.
 */
fun launchPlayStoreReview(context: Context, preferDirectStorePage: Boolean = false) {
    val activity = context.findActivity()
    if (!preferDirectStorePage && activity != null) {
        runCatching {
            val manager = ReviewManagerFactory.create(context)
            manager.requestReviewFlow().addOnCompleteListener { requestTask ->
                if (requestTask.isSuccessful) {
                    val reviewInfo = requestTask.result
                    manager.launchReviewFlow(activity, reviewInfo).addOnFailureListener {
                        openGooglePlayListing(context)
                    }
                } else {
                    openGooglePlayListing(context)
                }
            }
        }.onFailure {
            openGooglePlayListing(context)
        }
    } else {
        openGooglePlayListing(context)
    }
}

/**
 * Directly opens the app's Google Play Store listing (with browser fallback).
 */
fun openGooglePlayListing(context: Context) {
    val pkg = context.packageName
    val marketIntent = Intent(Intent.ACTION_VIEW, Uri.parse("market://details?id=$pkg")).apply {
        addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
    }
    try {
        context.startActivity(marketIntent)
    } catch (_: ActivityNotFoundException) {
        val webIntent = Intent(
            Intent.ACTION_VIEW,
            Uri.parse("https://play.google.com/store/apps/details?id=$pkg")
        ).apply {
            addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
        }
        runCatching { context.startActivity(webIntent) }
    }
}

/**
 * Launches the user's email client with their optional feedback and rating for Mihrabi.
 */
private fun sendMihrabiFeedbackEmail(
    context: Context,
    lang: AppLanguage,
    stars: Int,
    feedbackNote: String
) {
    val subject = L10n.tr(
        lang,
        "تقييم وملاحظة حول تطبيق محرابي ($stars/5 ★)",
        "Mihrabi App Rating & Feedback ($stars/5 ★)",
        "Avis sur l'application Mihrabi ($stars/5 ★)"
    )
    val body = buildString {
        appendLine(
            L10n.tr(
                lang,
                "التقييم المختار: $stars من 5 نجوم",
                "Selected Rating: $stars / 5 stars",
                "Note sélectionnée : $stars / 5 étoiles"
            )
        )
        appendLine()
        if (feedbackNote.isNotBlank()) {
            appendLine(feedbackNote.trim())
        } else {
            appendLine(
                L10n.tr(
                    lang,
                    "ملاحظتي أو اقتراحي لتطبيق محرابي:",
                    "My suggestion or feedback for Mihrabi:",
                    "Ma suggestion pour Mihrabi :"
                )
            )
        }
    }
    val emailIntent = Intent(Intent.ACTION_SENDTO).apply {
        data = Uri.parse("mailto:")
        putExtra(Intent.EXTRA_EMAIL, arrayOf(MIHRABI_SUPPORT_EMAIL))
        putExtra(Intent.EXTRA_SUBJECT, subject)
        putExtra(Intent.EXTRA_TEXT, body)
        addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
    }
    runCatching {
        context.startActivity(
            Intent.createChooser(
                emailIntent,
                L10n.tr(lang, "إرسال ملاحظة للفريق", "Send Feedback", "Envoyer un avis")
            )
        )
    }
}

/**
 * Ornamental Mihrabi "تقييم التطبيق" (Rate Mihrabi) dialog.
 * Fully Google Play policy compliant (zero review gating: Google Play rating is always
 * accessible for every star count 1..5 alongside optional direct team feedback).
 */
@Composable
fun RateAppDialog(
    lang: AppLanguage,
    atmosphere: DayTimeAtmosphere,
    savedStars: Int,
    onSaveRating: (stars: Int, openedStore: Boolean) -> Unit,
    onDismiss: () -> Unit
) {
    val context = LocalContext.current
    var selectedStars by remember(savedStars) {
        mutableIntStateOf(if (savedStars in 1..5) savedStars else 5)
    }
    var feedbackNote by remember { mutableStateOf("") }

    val starGold = Color(0xFFE2BE70)
    val starGoldRich = Color(0xFFD29A2B)

    val sentimentLabel = when (selectedStars) {
        1 -> L10n.tr(lang, "نعتذر عن أي تقصير — أخبرنا كيف نتحسن", "We can do better — tell us how", "Nous pouvons faire mieux")
        2 -> L10n.tr(lang, "يهمنا رأيك لتحسين تجربتك", "Your input helps us improve", "Votre avis nous aide à progresser")
        3 -> L10n.tr(lang, "تجربة جيدة — كيف نجعلها ممتازة؟", "Good — how can we make it great?", "Bien — comment l'améliorer ?")
        4 -> L10n.tr(lang, "سعداء بأن محرابي نال إعجابك!", "Glad you're enjoying Mihrabi!", "Ravi que Mihrabi vous plaise !")
        else -> L10n.tr(lang, "ممتاز! دعمك يُعيننا على نشر الخير", "Wonderful! Your support means a lot", "Excellent ! Merci pour votre soutien")
    }

    Dialog(
        onDismissRequest = onDismiss,
        properties = DialogProperties(usePlatformDefaultWidth = false)
    ) {
        Card(
            shape = RoundedCornerShape(26.dp),
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceContainerHigh),
            border = BorderStroke(1.25.dp, atmosphere.borderGlow.copy(alpha = 0.72f)),
            modifier = Modifier
                .fillMaxWidth(0.92f)
                .widthIn(max = 460.dp)
                .heightIn(max = 680.dp)
                .testTag("rate_app_dialog")
        ) {
            Column(modifier = Modifier.fillMaxWidth()) {
                // Atmospheric Sanctuary Header matching AboutUsDialog & TermsAndPrivacyDialog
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
                            moveTo(size.width * 0.22f, size.height)
                            lineTo(size.width * 0.22f, size.height * 0.44f)
                            quadraticTo(
                                size.width * 0.5f,
                                -size.height * 0.08f,
                                size.width * 0.78f,
                                size.height * 0.44f
                            )
                            lineTo(size.width * 0.78f, size.height)
                        }
                        drawPath(
                            archPath,
                            color = atmosphere.accent.copy(alpha = 0.24f),
                            style = Stroke(width = 2.4f)
                        )
                    }
                    IconButton(
                        onClick = onDismiss,
                        modifier = Modifier
                            .align(Alignment.TopEnd)
                            .padding(6.dp)
                            .testTag("rate_dialog_top_close")
                    ) {
                        Icon(
                            imageVector = Icons.Filled.Close,
                            contentDescription = L10n.tr(lang, "إغلاق", "Close", "Fermer"),
                            tint = atmosphere.accent
                        )
                    }

                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 24.dp, vertical = 22.dp),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Box(
                            modifier = Modifier
                                .size(52.dp)
                                .clip(CircleShape)
                                .background(starGold.copy(alpha = 0.2f)),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                imageVector = Icons.Filled.Star,
                                contentDescription = null,
                                tint = starGold,
                                modifier = Modifier.size(30.dp)
                            )
                        }
                        Text(
                            text = L10n.tr(
                                lang,
                                "تقييم تطبيق محرابي",
                                "Rate Mihrabi App",
                                "Évaluer Mihrabi"
                            ),
                            style = MaterialTheme.typography.titleLarge,
                            fontWeight = FontWeight.Bold,
                            color = Color.White,
                            textAlign = TextAlign.Center
                        )
                        Text(
                            text = L10n.tr(
                                lang,
                                "تقييمك الصادق يساعد المزيد من المسلمين في الوصول إلى محرابي",
                                "Your honest review helps more people discover Mihrabi",
                                "Votre avis sincère aide davantage d'utilisateurs à découvrir Mihrabi"
                            ),
                            style = MaterialTheme.typography.bodySmall,
                            color = Color.White.copy(alpha = 0.86f),
                            textAlign = TextAlign.Center
                        )
                    }
                }

                // Body
                Column(
                    modifier = Modifier
                        .weight(1f, fill = false)
                        .verticalScroll(rememberScrollState())
                        .padding(horizontal = 18.dp, vertical = 16.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    if (savedStars in 1..5) {
                        Surface(
                            shape = RoundedCornerShape(999.dp),
                            color = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.7f)
                        ) {
                            Text(
                                text = L10n.tr(
                                    lang,
                                    "تقييمك المحفوظ حالياً: ★ $savedStars / 5",
                                    "Your saved rating: ★ $savedStars / 5",
                                    "Votre note enregistrée : ★ $savedStars / 5"
                                ),
                                style = MaterialTheme.typography.labelMedium,
                                fontWeight = FontWeight.SemiBold,
                                color = MaterialTheme.colorScheme.onPrimaryContainer,
                                modifier = Modifier.padding(horizontal = 14.dp, vertical = 6.dp)
                            )
                        }
                    }

                    // Interactive 5-Star Rating Row (48.dp touch target on each star IconButton)
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.Center,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        for (star in 1..5) {
                            val isSelected = star <= selectedStars
                            val starScale by animateFloatAsState(
                                targetValue = if (star == selectedStars) 1.18f else if (isSelected) 1.05f else 0.94f,
                                animationSpec = spring(
                                    dampingRatio = Spring.DampingRatioMediumBouncy,
                                    stiffness = Spring.StiffnessMedium
                                ),
                                label = "rate_star_scale_$star"
                            )
                            IconButton(
                                onClick = { selectedStars = star },
                                modifier = Modifier.testTag("rate_star_$star")
                            ) {
                                Icon(
                                    imageVector = if (isSelected) Icons.Filled.Star else Icons.Outlined.StarOutline,
                                    contentDescription = L10n.tr(
                                        lang,
                                        "$star من 5 نجوم",
                                        "$star of 5 stars",
                                        "$star sur 5 étoiles"
                                    ),
                                    tint = if (isSelected) starGoldRich else MaterialTheme.colorScheme.outline,
                                    modifier = Modifier
                                        .size(34.dp)
                                        .scale(starScale)
                                )
                            }
                        }
                    }

                    // Animated Sentiment Badge
                    Surface(
                        color = MaterialTheme.colorScheme.surfaceContainer,
                        shape = RoundedCornerShape(14.dp),
                        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.2f)),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        AnimatedContent(
                            targetState = sentimentLabel,
                            label = "rate_sentiment_label"
                        ) { label ->
                            Text(
                                text = label,
                                style = MaterialTheme.typography.bodyMedium,
                                fontWeight = FontWeight.SemiBold,
                                color = MaterialTheme.colorScheme.primary,
                                textAlign = TextAlign.Center,
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(horizontal = 14.dp, vertical = 10.dp)
                            )
                        }
                    }

                    // Optional Feedback Note Input
                    OutlinedTextField(
                        value = feedbackNote,
                        onValueChange = { if (it.length <= 300) feedbackNote = it },
                        label = {
                            Text(
                                L10n.tr(
                                    lang,
                                    "ملاحظة أو اقتراح (اختياري)",
                                    "Suggestion or note (optional)",
                                    "Suggestion ou remarque (optionnel)"
                                )
                            )
                        },
                        placeholder = {
                            Text(
                                L10n.tr(
                                    lang,
                                    "شاركنا ميزة تتمنى إضافتها في محرابي...",
                                    "Share a feature you'd love in Mihrabi...",
                                    "Partagez une idée pour améliorer Mihrabi..."
                                )
                            )
                        },
                        minLines = 2,
                        maxLines = 3,
                        shape = RoundedCornerShape(14.dp),
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("rate_feedback_input")
                    )

                    // Primary Google Play Rating Action (ALWAYS available regardless of stars — no review gating)
                    Button(
                        onClick = {
                            onSaveRating(selectedStars, true)
                            launchPlayStoreReview(context)
                            onDismiss()
                        },
                        shape = RoundedCornerShape(14.dp),
                        contentPadding = PaddingValues(horizontal = 16.dp, vertical = 12.dp),
                        colors = ButtonDefaults.buttonColors(
                            containerColor = MaterialTheme.colorScheme.primary,
                            contentColor = MaterialTheme.colorScheme.onPrimary
                        ),
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(48.dp)
                            .testTag("rate_play_store_button")
                    ) {
                        Icon(
                            imageVector = Icons.Filled.OpenInNew,
                            contentDescription = null,
                            modifier = Modifier.size(18.dp)
                        )
                        Spacer(Modifier.width(8.dp))
                        Text(
                            text = L10n.tr(
                                lang,
                                "تقييم على Google Play",
                                "Rate on Google Play",
                                "Noter sur Google Play"
                            ),
                            fontWeight = FontWeight.Bold,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }

                    // Secondary Direct Feedback to Team Action
                    OutlinedButton(
                        onClick = {
                            onSaveRating(selectedStars, false)
                            sendMihrabiFeedbackEmail(context, lang, selectedStars, feedbackNote)
                            onDismiss()
                        },
                        shape = RoundedCornerShape(14.dp),
                        contentPadding = PaddingValues(horizontal = 16.dp, vertical = 12.dp),
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(48.dp)
                            .testTag("rate_send_feedback_button")
                    ) {
                        Icon(
                            imageVector = Icons.Filled.Email,
                            contentDescription = null,
                            modifier = Modifier.size(18.dp)
                        )
                        Spacer(Modifier.width(8.dp))
                        Text(
                            text = L10n.tr(
                                lang,
                                "إرسال ملاحظة للفريق",
                                "Send Feedback to Team",
                                "Envoyer un avis à l'équipe"
                            ),
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                }

                HorizontalDivider(color = MaterialTheme.colorScheme.outline.copy(alpha = 0.18f))

                // Bottom Save Locally / Later Row
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp, vertical = 8.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    TextButton(
                        onClick = onDismiss,
                        modifier = Modifier
                            .height(48.dp)
                            .testTag("rate_later_button")
                    ) {
                        Text(L10n.tr(lang, "لاحقاً", "Maybe Later", "Plus tard"))
                    }
                    TextButton(
                        onClick = {
                            onSaveRating(selectedStars, false)
                            onDismiss()
                        },
                        modifier = Modifier
                            .height(48.dp)
                            .testTag("rate_save_only_button")
                    ) {
                        Text(
                            text = L10n.tr(lang, "حفظ التقييم", "Save Rating", "Enregistrer"),
                            fontWeight = FontWeight.Bold
                        )
                    }
                }
            }
        }
    }
}
