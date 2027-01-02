package com.example.ui.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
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
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.CloudDone
import androidx.compose.material.icons.filled.Gavel
import androidx.compose.material.icons.filled.LocationOn
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.NotificationsActive
import androidx.compose.material.icons.filled.OpenInNew
import androidx.compose.material.icons.filled.Policy
import androidx.compose.material.icons.filled.Public
import androidx.compose.material.icons.filled.Shield
import androidx.compose.material.icons.filled.VerifiedUser
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalUriHandler
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import com.example.i18n.AppLanguage
import com.example.i18n.L10n
import com.example.ui.theme.AmiriFontFamily
import com.example.ui.theme.AtmosphericSkyCanvas
import com.example.ui.theme.DayTimeAtmosphere

const val MIHRABI_WEBSITE_URL = "https://mihrabi.hamidolit.org/"
const val MIHRABI_PRIVACY_URL = "https://mihrabi.hamidolit.org/privacy"
const val MIHRABI_TERMS_URL = "https://mihrabi.hamidolit.org/terms"

private data class PolicyClause(
    val icon: ImageVector,
    val titleAr: String,
    val titleEn: String,
    val titleFr: String,
    val bodyAr: String,
    val bodyEn: String,
    val bodyFr: String
)

/**
 * Ornamental Islamic "من نحن" (About Us) dialog reflecting the current prayer time-of-day sky.
 */
@Composable
fun AboutUsDialog(
    lang: AppLanguage,
    atmosphere: DayTimeAtmosphere,
    onOpenPolicies: () -> Unit,
    onDismiss: () -> Unit
) {
    val uriHandler = LocalUriHandler.current
    val pillars = remember {
        listOf(
            PolicyClause(
                icon = Icons.Filled.AutoAwesome,
                titleAr = "رسالتنا ورؤيتنا",
                titleEn = "Our Mission & Vision",
                titleFr = "Notre mission",
                bodyAr = "نهدف في «محرابي» إلى تقديم رفيق يومي هادئ وموثوق يُعين المسلم على المحافظة على صلواته، تلاوة القرآن الكريم، الأذكار اليومية، وتتبع عباداته بيسر وطمأنينة.",
                bodyEn = "Mihrabi is crafted to be a calm, trustworthy daily companion that helps Muslims preserve their prayers, read the Holy Quran, practice daily Adhkar, and track worship effortlessly.",
                bodyFr = "Mihrabi a été conçu comme un compagnon quotidien apaisant et fiable pour préserver vos prières, lire le Coran, pratiquer les Adhkar et suivre vos adorations."
            ),
            PolicyClause(
                icon = Icons.Filled.Public,
                titleAr = "دقة فلكية وتخصيص مرن",
                titleEn = "Astronomical Accuracy & Flexibility",
                titleFr = "Précision astronomique",
                bodyAr = "حساب دقيق لمواقيت الصلاة وفق أشهر الهيئات الفلكية العالمية (أم القرى، رابطة العالم الإسلامي، الهيئة المصرية، إيسنا وغيرها) مع دعم المذهبين الشافعي والحنفي وتعديل الدقائق والهلال.",
                bodyEn = "Precise prayer calculations across major global methods (Umm Al-Qura, MWL, Egyptian, ISNA & more), Shafi'i/Hanafi Asr schools, manual minute offsets, and Hijri crescent adjustments.",
                bodyFr = "Calculs précis selon les principales méthodes mondiales (Oum Al-Qura, LMW, ISNA, etc.), écoles Chafiite/Hanafite et réglages manuels."
            ),
            PolicyClause(
                icon = Icons.Filled.Shield,
                titleAr = "مجاني بالكامل وبدون إعلانات",
                titleEn = "100% Free & Ad-Free",
                titleFr = "100 % gratuit et sans publicité",
                bodyAr = "نلتزم بتجربة خالية تماماً من الإعلانات المزعجة أو النوافذ المنبثقة حفاظاً على الخشوع والسكينة أثناء العبادة وتلاوة القرآن.",
                bodyEn = "We are committed to an experience completely free of distracting ads or trackers to preserve serenity and focus during worship and Quran recitation.",
                bodyFr = "Nous nous engageons à offrir une expérience totalement sans publicité afin de préserver la sérénité et la concentration pendant l'adoration."
            ),
            PolicyClause(
                icon = Icons.Filled.VerifiedUser,
                titleAr = "يعمل دون إنترنت ويحترم خصوصيتك",
                titleEn = "Offline-First & Privacy-Respecting",
                titleFr = "Hors ligne et respectueux de la vie privée",
                bodyAr = "تعمل الخدمات الأساسية دون الحاجة للاتصال بالإنترنت أو إنشاء حساب إجباري، مع إتاحة المزامنة السحابية الاختيارية لحفظ سجل عباداتك ومجموعات الختم العائلية.",
                bodyEn = "Core worship tools work offline with no mandatory login, while optional cloud sync lets you securely back up worship logs and join family Khatm circles.",
                bodyFr = "Les fonctions essentielles fonctionnent hors ligne sans inscription obligatoire, avec une synchronisation cloud optionnelle pour vos sauvegardes."
            )
        )
    }

    Dialog(
        onDismissRequest = onDismiss,
        properties = DialogProperties(usePlatformDefaultWidth = false)
    ) {
        Card(
            shape = RoundedCornerShape(26.dp),
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceContainerHigh),
            border = BorderStroke(1.25.dp, atmosphere.borderGlow.copy(alpha = 0.7f)),
            modifier = Modifier
                .fillMaxWidth(0.92f)
                .widthIn(max = 460.dp)
                .heightIn(max = 640.dp)
                .testTag("about_us_dialog")
        ) {
            Column(modifier = Modifier.fillMaxWidth()) {
                LegalDialogHeroHeader(
                    title = L10n.tr(lang, "من نحن", "About Us", "Qui sommes-nous"),
                    subtitle = L10n.tr(
                        lang,
                        "تطبيق محرابي • رفيقك اليومي للعبادة والسكينة",
                        "Mihrabi • Your Daily Worship Companion",
                        "Mihrabi • Votre compagnon quotidien"
                    ),
                    icon = Icons.Filled.AutoAwesome,
                    atmosphere = atmosphere,
                    onClose = onDismiss
                )

                Column(
                    modifier = Modifier
                        .weight(1f, fill = false)
                        .verticalScroll(rememberScrollState())
                        .padding(horizontal = 18.dp, vertical = 16.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Surface(
                        color = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.55f),
                        shape = RoundedCornerShape(16.dp),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Text(
                            text = L10n.tr(
                                lang,
                                "«محرابي» مبادرة تقنية إسلامية متكاملة تجمع مواقيت الصلاة والأذان، القرآن الكريم والتلاوات، بوصلة القبلة، المساجد القريبة، الأذكار، المسبحة، تتبع العبادات، رمضان، التقويم الهجري، والحديث الشريف في مكان واحد.",
                                "Mihrabi is an all-in-one Islamic sanctuary uniting Prayer Times & Adhan, Holy Quran & recitations, Qibla compass, nearby mosques, Adhkar, Tasbih, Worship Tracker, Ramadan, Hijri Calendar, and Hadith in one serene app.",
                                "Mihrabi est une application islamique complète réunissant horaires de prière, Saint Coran, boussole Qibla, mosquées proches, Adhkar, Tasbih, Ramadan, calendrier hégirien et Hadiths."
                            ),
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onPrimaryContainer,
                            textAlign = TextAlign.Center,
                            modifier = Modifier.padding(14.dp)
                        )
                    }

                    pillars.forEach { pillar ->
                        PolicyClauseCard(clause = pillar, lang = lang)
                    }

                    Surface(
                        color = MaterialTheme.colorScheme.surfaceContainer,
                        shape = RoundedCornerShape(14.dp),
                        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.2f)),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 14.dp, vertical = 10.dp),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = L10n.tr(lang, "إصدار التطبيق", "App Version", "Version"),
                                style = MaterialTheme.typography.labelLarge,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                            Text(
                                text = L10n.tr(lang, "محرابي 2.0", "Mihrabi 2.0", "Mihrabi 2.0"),
                                style = MaterialTheme.typography.labelLarge,
                                fontWeight = FontWeight.Bold,
                                color = MaterialTheme.colorScheme.primary
                            )
                        }
                    }

                    Surface(
                        onClick = { runCatching { uriHandler.openUri(MIHRABI_WEBSITE_URL) } },
                        color = MaterialTheme.colorScheme.surfaceContainer,
                        shape = RoundedCornerShape(14.dp),
                        border = BorderStroke(1.dp, MaterialTheme.colorScheme.primary.copy(alpha = 0.28f)),
                        modifier = Modifier
                            .fillMaxWidth()
                            .heightIn(min = 48.dp)
                            .testTag("about_us_website_link")
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 14.dp, vertical = 12.dp),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = L10n.tr(lang, "الموقع الرسمي", "Official Website", "Site officiel"),
                                style = MaterialTheme.typography.labelLarge,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(6.dp)
                            ) {
                                Text(
                                    text = "mihrabi.hamidolit.org",
                                    style = MaterialTheme.typography.labelLarge,
                                    fontWeight = FontWeight.Bold,
                                    color = MaterialTheme.colorScheme.primary,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                                Icon(
                                    imageVector = Icons.Filled.OpenInNew,
                                    contentDescription = L10n.tr(
                                        lang,
                                        "فتح الموقع الرسمي",
                                        "Open official website",
                                        "Ouvrir le site officiel"
                                    ),
                                    tint = MaterialTheme.colorScheme.primary,
                                    modifier = Modifier.size(16.dp)
                                )
                            }
                        }
                    }
                }

                HorizontalDivider(color = MaterialTheme.colorScheme.outline.copy(alpha = 0.18f))

                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp, vertical = 12.dp),
                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Surface(
                        onClick = onOpenPolicies,
                        shape = RoundedCornerShape(14.dp),
                        color = MaterialTheme.colorScheme.secondaryContainer.copy(alpha = 0.65f),
                        modifier = Modifier
                            .weight(1f)
                            .height(48.dp)
                            .testTag("about_us_open_policies_button")
                    ) {
                        Box(contentAlignment = Alignment.Center) {
                            Text(
                                text = L10n.tr(lang, "السياسات والخصوصية", "Privacy & Terms", "Confidentialité"),
                                style = MaterialTheme.typography.labelLarge,
                                color = MaterialTheme.colorScheme.onSecondaryContainer,
                                fontWeight = FontWeight.SemiBold,
                                maxLines = 1
                            )
                        }
                    }
                    Button(
                        onClick = onDismiss,
                        shape = RoundedCornerShape(14.dp),
                        modifier = Modifier
                            .weight(0.8f)
                            .height(48.dp)
                            .testTag("about_us_close_button")
                    ) {
                        Text(L10n.tr(lang, "إغلاق", "Close", "Fermer"))
                    }
                }
            }
        }
    }
}

/**
 * Structured, scrollable "سياسات الاستخدام والخصوصية" (Terms of Use & Privacy Policy) dialog
 * with dedicated tabs for Privacy Policy and Terms of Use.
 */
@Composable
fun TermsAndPrivacyDialog(
    lang: AppLanguage,
    atmosphere: DayTimeAtmosphere,
    initialTab: Int = 0, // 0 = Privacy Policy, 1 = Terms of Use
    onDismiss: () -> Unit
) {
    val uriHandler = LocalUriHandler.current
    var selectedTab by remember { mutableIntStateOf(initialTab) }

    val privacyClauses = remember {
        listOf(
            PolicyClause(
                icon = Icons.Filled.Lock,
                titleAr = "١. لا إعلانات ولا بيع للبيانات",
                titleEn = "1. No Ads & No Data Selling",
                titleFr = "1. Sans publicité ni vente de données",
                bodyAr = "تطبيق «محرابي» مجاني بالكامل وخالٍ من الإعلانات وشبكات التتبع التجاري. لا نبيع ولا نشارك بياناتك الشخصية مع أي أطراف تسويقية.",
                bodyEn = "Mihrabi is completely free of ads and commercial ad trackers. We never sell or share your personal data with marketing third parties.",
                bodyFr = "Mihrabi ne contient aucune publicité ni traceur commercial. Nous ne vendons ni ne partageons jamais vos données personnelles."
            ),
            PolicyClause(
                icon = Icons.Filled.LocationOn,
                titleAr = "٢. استخدام الموقع الجغرافي (GPS)",
                titleEn = "2. Location Data (GPS)",
                titleFr = "2. Données de localisation (GPS)",
                bodyAr = "يُطلب إذن الموقع فقط لحساب مواقيت الصلاة بدقة لمدينتك، تحديد اتجاه القبلة، وإظهار المساجد القريبة من موقعك. يمكنك دائماً رفض الإذن واختيار مدينتك يدوياً.",
                bodyEn = "Location permission is used solely to compute accurate prayer times, Qibla direction, and nearby mosques around you. You may decline GPS at any time and choose a city manually.",
                bodyFr = "La localisation sert uniquement aux horaires de prière, à la Qibla et aux mosquées proches. Vous pouvez choisir votre ville manuellement à tout moment."
            ),
            PolicyClause(
                icon = Icons.Filled.CloudDone,
                titleAr = "٣. التخزين المحلي والمزامنة السحابية الاختيارية",
                titleEn = "3. Local Storage & Optional Cloud Sync",
                titleFr = "3. Stockage local et Cloud optionnel",
                bodyAr = "تُحفظ إعداداتك وعلاماتك القرآنية وسجل عباداتك محلياً على جهازك أولاً. عند اختيارك تسجيل الدخول بحساب Google، تُحفظ نسخة متزامنة وآمنة مرتبطة بحسابك فقط لمجموعات الختم والنسخ الاحتياطي، ويمكنك تسجيل الخروج في أي وقت.",
                bodyEn = "Your preferences, Quran bookmarks, and worship logs are stored locally on your device first. If you optionally sign in with Google, your data syncs securely to your private account and Khatm groups, and you can sign out anytime.",
                bodyFr = "Vos préférences et journaux sont stockés localement. La connexion Google optionnelle synchronise vos données de manière sécurisée et reste révocable."
            ),
            PolicyClause(
                icon = Icons.Filled.NotificationsActive,
                titleAr = "٤. الإشعارات والتنبيهات المحلية",
                titleEn = "4. Local Prayer Notifications",
                titleFr = "4. Notifications locales",
                bodyAr = "تُجدول إشعارات دخول أوقات الصلاة والتذكير بالأذكار محلياً بالكامل داخل جهازك دون إرسال جدولك أو نشاطك إلى خوادم خارجية.",
                bodyEn = "Prayer time alerts and Adhkar reminders are scheduled entirely on-device without transmitting your schedule or activity to external servers.",
                bodyFr = "Les alertes de prière et rappels sont programmés localement sur votre appareil sans transmission externe."
            ),
            PolicyClause(
                icon = Icons.Filled.Public,
                titleAr = "٥. الخدمات الشبكية عند الطلب فقط",
                titleEn = "5. On-Demand Network Services",
                titleFr = "5. Services réseau à la demande",
                bodyAr = "يتصل التطبيق بالإنترنت فقط عند استخدامك لميزات مثل البحث عن المدن، جلب المساجد القريبة، تحميل التلاوات الصوتية، أو مزامنة الختمات الجماعية.",
                bodyEn = "Network requests occur only when you actively use features such as worldwide city search, nearby mosques lookup, Quran audio recitations, or collaborative Khatm sync.",
                bodyFr = "Les requêtes réseau ont lieu uniquement lors de la recherche de villes, des mosquées proches, des récitations audio ou de la synchronisation Khatm."
            )
        )
    }

    val termsClauses = remember {
        listOf(
            PolicyClause(
                icon = Icons.Filled.CheckCircle,
                titleAr = "١. نطاق استخدام التطبيق",
                titleEn = "1. Scope of Use",
                titleFr = "1. Champ d'utilisation",
                bodyAr = "يُقدَّم تطبيق «محرابي» كخدمة إسلامية مجانية للاستخدام الشخصي والعائلي غير التجاري لتيسير العبادات اليومية ومعرفة المواقيت وتلاوة القرآن.",
                bodyEn = "Mihrabi is provided as a free Islamic companion for personal and family non-commercial use to assist with daily worship, prayer schedules, and Quran reading.",
                bodyFr = "Mihrabi est fourni gratuitement pour un usage personnel et familial non commercial afin de faciliter les adorations quotidiennes."
            ),
            PolicyClause(
                icon = Icons.Filled.Gavel,
                titleAr = "٢. دقة المواقيت والقبلة والتقويم الهجري",
                titleEn = "2. Prayer Times, Qibla & Hijri Accuracy",
                titleFr = "2. Précision des horaires et de la Qibla",
                bodyAr = "نحرص على تطبيق أدق المعادلات الفلكية لحساب المواقيت واتجاه القبلة، ومع ذلك قد تختلف الرؤية الشرعية للهلال أو التوقيت الرسمي ببعض الدقائق؛ لذا يوفّر التطبيق أدوات التعديل اليدوي، ويُنصح بالتحقق من الجهات الشرعية المحلية.",
                bodyEn = "We use rigorous astronomical algorithms for prayer times and Qibla bearing. Because local crescent sightings or official timetables may vary slightly, manual offset tools are provided and local authorities should be consulted when needed.",
                bodyFr = "Nous utilisons des formules astronomiques précises, mais des ajustements manuels sont fournis car les calendriers officiels ou l'observation lunaire peuvent varier localement."
            ),
            PolicyClause(
                icon = Icons.Filled.Policy,
                titleAr = "٣. حاسبة الزكاة والمحتوى التعليمي",
                titleEn = "3. Zakat Calculator & Educational Content",
                titleFr = "3. Calculateur Zakat et contenu éducatif",
                bodyAr = "تُعد حاسبة الزكاة وأدلة الوضوء والصلاة والحج أدوات إرشادية وتثقيفية للتيسير، ولا تُغني عن استشارة العلماء المختصين في النوازل والمسائل المالية الخاصة.",
                bodyEn = "The Zakat calculator and learning guides are provided for general educational assistance and do not replace qualified scholarly advice for complex financial or juristic cases.",
                bodyFr = "Le calculateur de Zakat et les guides éducatifs sont fournis à titre indicatif et ne remplacent pas l'avis d'un savant qualifié."
            ),
            PolicyClause(
                icon = Icons.Filled.VerifiedUser,
                titleAr = "٤. مجموعات الختم الجماعي والمسؤولية",
                titleEn = "4. Collaborative Khatm Groups",
                titleFr = "4. Cercles de Khatm collaboratifs",
                bodyAr = "عند إنشاء مجموعة ختم أو الانضمام إليها، يُرجى مشاركة رمز الدعوة فقط مع أفراد عائلتك أو من تثق بهم، والحفاظ على التسمية اللائقة والاحترام المتبادل.",
                bodyEn = "When creating or joining a Quran Khatm circle, share invite codes only with family or trusted participants and maintain respectful naming and conduct.",
                bodyFr = "Lors de la création d'un cercle de Khatm, partagez le code d'invitation uniquement avec vos proches de confiance."
            ),
            PolicyClause(
                icon = Icons.Filled.AutoAwesome,
                titleAr = "٥. تحديث السياسات والتطوير المستمر",
                titleEn = "5. Policy Updates & Improvements",
                titleFr = "5. Mises à jour des politiques",
                bodyAr = "نعمل باستمرار على تحسين دقة الخدمات وأدائها، وقد نُحدّث هذه السياسات عند إضافة ميزات جديدة مع توضيح أي تغيير داخل هذه الصفحة بشفافية كاملة.",
                bodyEn = "We continuously improve service accuracy and reliability and may update these policies as new features are introduced, always keeping disclosures transparent right here.",
                bodyFr = "Nous améliorons continuellement l'application et pouvons mettre à jour ces politiques en toute transparence lors de l'ajout de nouvelles fonctions."
            )
        )
    }

    Dialog(
        onDismissRequest = onDismiss,
        properties = DialogProperties(usePlatformDefaultWidth = false)
    ) {
        Card(
            shape = RoundedCornerShape(26.dp),
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceContainerHigh),
            border = BorderStroke(1.25.dp, atmosphere.borderGlow.copy(alpha = 0.7f)),
            modifier = Modifier
                .fillMaxWidth(0.92f)
                .widthIn(max = 480.dp)
                .heightIn(max = 680.dp)
                .testTag("terms_privacy_dialog")
        ) {
            Column(modifier = Modifier.fillMaxWidth()) {
                LegalDialogHeroHeader(
                    title = L10n.tr(
                        lang,
                        "سياسات الاستخدام والخصوصية",
                        "Terms of Use & Privacy Policy",
                        "Conditions & Confidentialité"
                    ),
                    subtitle = L10n.tr(
                        lang,
                        "شفافية كاملة في حماية بياناتك وحقوق استخدامك",
                        "Full transparency in protecting your data & rights",
                        "Transparence totale sur vos données et droits"
                    ),
                    icon = Icons.Filled.Policy,
                    atmosphere = atmosphere,
                    onClose = onDismiss
                )

                // RTL-safe pill switcher between Privacy Policy and Terms of Use
                MihrabSegmentedSwitch(
                    options = listOf(
                        MihrabSegmentOption(
                            label = L10n.tr(lang, "سياسة الخصوصية", "Privacy Policy", "Confidentialité"),
                            icon = Icons.Filled.Shield,
                            testTag = "policy_tab_privacy"
                        ),
                        MihrabSegmentOption(
                            label = L10n.tr(lang, "شروط الاستخدام", "Terms of Use", "Conditions"),
                            icon = Icons.Filled.Gavel,
                            testTag = "policy_tab_terms"
                        )
                    ),
                    selectedIndex = selectedTab,
                    onSelect = { selectedTab = it },
                    modifier = Modifier.padding(horizontal = 16.dp, vertical = 12.dp)
                )

                Column(
                    modifier = Modifier
                        .weight(1f, fill = false)
                        .verticalScroll(rememberScrollState())
                        .padding(horizontal = 16.dp, vertical = 4.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    val activeClauses = if (selectedTab == 0) privacyClauses else termsClauses
                    activeClauses.forEach { clause ->
                        PolicyClauseCard(clause = clause, lang = lang)
                    }

                    Text(
                        text = L10n.tr(
                            lang,
                            "آخر تحديث: الإصدار 2.0 • تطبيق محرابي",
                            "Last updated: Version 2.0 • Mihrabi App",
                            "Dernière mise à jour : Version 2.0 • Mihrabi"
                        ),
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        textAlign = TextAlign.Center,
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(vertical = 8.dp)
                    )
                }

                HorizontalDivider(color = MaterialTheme.colorScheme.outline.copy(alpha = 0.18f))

                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp, vertical = 12.dp),
                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    val activePolicyUrl = if (selectedTab == 0) MIHRABI_PRIVACY_URL else MIHRABI_TERMS_URL
                    Surface(
                        onClick = { runCatching { uriHandler.openUri(activePolicyUrl) } },
                        shape = RoundedCornerShape(14.dp),
                        color = MaterialTheme.colorScheme.secondaryContainer.copy(alpha = 0.65f),
                        modifier = Modifier
                            .weight(1f)
                            .height(48.dp)
                            .testTag("terms_privacy_open_web_button")
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 10.dp),
                            horizontalArrangement = Arrangement.Center,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Icon(
                                imageVector = Icons.Filled.OpenInNew,
                                contentDescription = null,
                                tint = MaterialTheme.colorScheme.onSecondaryContainer,
                                modifier = Modifier.size(16.dp)
                            )
                            Spacer(Modifier.width(6.dp))
                            Text(
                                text = L10n.tr(
                                    lang,
                                    "فتح على الويب",
                                    "Open Web Page",
                                    "Ouvrir en ligne"
                                ),
                                style = MaterialTheme.typography.labelLarge,
                                color = MaterialTheme.colorScheme.onSecondaryContainer,
                                fontWeight = FontWeight.SemiBold,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                    }
                    Button(
                        onClick = onDismiss,
                        shape = RoundedCornerShape(14.dp),
                        modifier = Modifier
                            .weight(0.9f)
                            .height(48.dp)
                            .testTag("terms_privacy_close_button")
                    ) {
                        Text(L10n.tr(lang, "حسناً، فهمت", "Got It", "Compris"))
                    }
                }
            }
        }
    }
}

@Composable
private fun LegalDialogHeroHeader(
    title: String,
    subtitle: String,
    icon: ImageVector,
    atmosphere: DayTimeAtmosphere,
    onClose: () -> Unit
) {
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
                color = atmosphere.accent.copy(alpha = 0.22f),
                style = Stroke(width = 2.4f)
            )
        }
        IconButton(
            onClick = onClose,
            modifier = Modifier
                .align(Alignment.TopEnd)
                .padding(6.dp)
                .testTag("legal_dialog_top_close")
        ) {
            Icon(
                imageVector = Icons.Filled.Close,
                contentDescription = "Close",
                tint = atmosphere.accent
            )
        }
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 24.dp, vertical = 20.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            Box(
                modifier = Modifier
                    .size(46.dp)
                    .clip(CircleShape)
                    .background(atmosphere.badgeBg),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = icon,
                    contentDescription = null,
                    tint = atmosphere.accent,
                    modifier = Modifier.size(24.dp)
                )
            }
            Text(
                text = title,
                fontFamily = AmiriFontFamily,
                fontSize = 24.sp,
                fontWeight = FontWeight.Bold,
                color = Color(0xFFFFF5DC),
                textAlign = TextAlign.Center
            )
            Text(
                text = subtitle,
                style = MaterialTheme.typography.labelMedium,
                color = Color(0xDDF4E4C1),
                textAlign = TextAlign.Center
            )
        }
    }
}

@Composable
private fun PolicyClauseCard(
    clause: PolicyClause,
    lang: AppLanguage
) {
    Surface(
        shape = RoundedCornerShape(16.dp),
        color = MaterialTheme.colorScheme.surfaceContainer,
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.18f)),
        modifier = Modifier.fillMaxWidth()
    ) {
        Row(
            modifier = Modifier.padding(14.dp),
            horizontalArrangement = Arrangement.spacedBy(12.dp),
            verticalAlignment = Alignment.Top
        ) {
            Box(
                modifier = Modifier
                    .size(36.dp)
                    .clip(CircleShape)
                    .background(MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.7f)),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = clause.icon,
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.primary,
                    modifier = Modifier.size(18.dp)
                )
            }
            Column(
                modifier = Modifier.weight(1f),
                verticalArrangement = Arrangement.spacedBy(4.dp)
            ) {
                Text(
                    text = L10n.tr(lang, clause.titleAr, clause.titleEn, clause.titleFr),
                    style = MaterialTheme.typography.titleSmall,
                    fontWeight = FontWeight.SemiBold,
                    color = MaterialTheme.colorScheme.onSurface
                )
                Text(
                    text = L10n.tr(lang, clause.bodyAr, clause.bodyEn, clause.bodyFr),
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    lineHeight = 20.sp
                )
            }
        }
    }
}
