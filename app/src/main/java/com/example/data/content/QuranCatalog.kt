package com.example.data.content

import com.example.data.local.CachedSurahEntity
import com.example.data.local.MihrabDao
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import okhttp3.OkHttpClient
import okhttp3.Request
import org.json.JSONArray
import org.json.JSONObject
import java.util.concurrent.TimeUnit

data class SurahInfo(
    val number: Int,
    val nameAr: String,
    val nameEn: String,
    val meaningEn: String,
    val meaningFr: String,
    val ayahCount: Int,
    val revelationType: String, // "Makki" or "Madani"
    val startJuz: Int,
    val startHizb: Int
)

data class QuranAyah(
    val numberInSurah: Int,
    val arabicText: String,
    val tafsirAr: String,
    val translationEn: String,
    val translationFr: String,
    val audioUrl: String = ""
)

data class QariInfo(
    val id: String,
    val nameAr: String,
    val nameEn: String,
    val cdnFolder: String,
    val styleAr: String = "مرتل",
    val styleEn: String = "Murattal",
    val countryAr: String = "",
    val countryEn: String = ""
)

object QuranCatalog {

    val qaris: List<QariInfo> = listOf(
        QariInfo("ar.alafasy", "مشاري راشد العفاسي", "Mishary Rashid Alafasy", "Alafasy_128kbps", "مرتل • عذب", "Murattal • Melodic", "الكويت", "Kuwait"),
        QariInfo("ar.abdulbasitmurattal", "عبد الباسط عبد الصمد", "Abdul Basit (Murattal)", "Abdul_Basit_Murattal_192kbps", "مرتل • كلاسيكي", "Murattal • Classic", "مصر", "Egypt"),
        QariInfo("ar.husary", "محمود خليل الحصري", "Mahmoud Khalil Al-Husary", "Husary_128kbps", "مرتل • متقن التجويد", "Murattal • Tajweed Master", "مصر", "Egypt"),
        QariInfo("ar.minshawi", "محمد صديق المنشاوي", "Mohamed Siddiq Al-Minshawi", "Minshawy_Murattal_128kbps", "مرتل • خاشع", "Murattal • Soulful", "مصر", "Egypt"),
        QariInfo("ar.sudais", "عبد الرحمن السديس", "Abdurrahman As-Sudais", "Abdurrahmaan_As-Sudais_192kbps", "إمام الحرم المكي", "Imam of Masjid Al-Haram", "السعودية", "Saudi Arabia"),
        QariInfo("ar.mahermuaiqly", "ماهر المعيقلي", "Maher Al-Muaiqly", "MaherAlMuaiqly128kbps", "إمام الحرم المكي", "Imam of Masjid Al-Haram", "السعودية", "Saudi Arabia"),
        QariInfo("ar.yasseraldossari", "ياسر الدوسري", "Yasser Al-Dosari", "Yasser_Ad-Dussary_128kbps", "إمام الحرم المكي", "Imam of Masjid Al-Haram", "السعودية", "Saudi Arabia")
    )

    fun qariById(qariId: String): QariInfo {
        return qaris.firstOrNull { it.id == qariId } ?: qaris.first()
    }

    fun ayahAudioUrl(qariId: String, surahNumber: Int, ayahNumber: Int): String {
        val folder = qariById(qariId).cdnFolder
        val s = surahNumber.toString().padStart(3, '0')
        val a = ayahNumber.toString().padStart(3, '0')
        return "https://everyayah.com/data/$folder/$s$a.mp3"
    }

    val surahs: List<SurahInfo> = listOf(
        SurahInfo(1, "الفاتحة", "Al-Fatihah", "The Opening", "L'Ouverture", 7, "Makki", 1, 1),
        SurahInfo(2, "البقرة", "Al-Baqarah", "The Cow", "La Vache", 286, "Madani", 1, 1),
        SurahInfo(3, "آل عمران", "Aal-E-Imran", "Family of Imran", "La Famille d'Imran", 200, "Madani", 3, 5),
        SurahInfo(4, "النساء", "An-Nisa", "The Women", "Les Femmes", 176, "Madani", 4, 8),
        SurahInfo(5, "المائدة", "Al-Ma'idah", "The Table Spread", "La Table Servie", 120, "Madani", 6, 11),
        SurahInfo(6, "الأنعام", "Al-An'am", "The Cattle", "Les Bestiaux", 165, "Makki", 7, 13),
        SurahInfo(7, "الأعراف", "Al-A'raf", "The Heights", "Al-A'raf", 206, "Makki", 8, 16),
        SurahInfo(8, "الأنفال", "Al-Anfal", "The Spoils of War", "Le Butin", 75, "Madani", 9, 18),
        SurahInfo(9, "التوبة", "At-Tawbah", "The Repentance", "Le Repentir", 129, "Madani", 10, 19),
        SurahInfo(10, "يونس", "Yunus", "Jonah", "Jonas", 109, "Makki", 11, 21),
        SurahInfo(11, "هود", "Hud", "Hud", "Houd", 123, "Makki", 11, 22),
        SurahInfo(12, "يوسف", "Yusuf", "Joseph", "Joseph", 111, "Makki", 12, 24),
        SurahInfo(13, "الرعد", "Ar-Ra'd", "The Thunder", "Le Tonnerre", 43, "Madani", 13, 25),
        SurahInfo(14, "إبراهيم", "Ibrahim", "Abraham", "Abraham", 52, "Makki", 13, 26),
        SurahInfo(15, "الحجر", "Al-Hijr", "The Rocky Tract", "Al-Hijr", 99, "Makki", 14, 27),
        SurahInfo(16, "النحل", "An-Nahl", "The Bee", "Les Abeilles", 128, "Makki", 14, 27),
        SurahInfo(17, "الإسراء", "Al-Isra", "The Night Journey", "Le Voyage Nocturne", 111, "Makki", 15, 29),
        SurahInfo(18, "الكهف", "Al-Kahf", "The Cave", "La Caverne", 110, "Makki", 15, 30),
        SurahInfo(19, "مريم", "Maryam", "Mary", "Marie", 98, "Makki", 16, 31),
        SurahInfo(20, "طه", "Taha", "Ta-Ha", "Ta-Ha", 135, "Makki", 16, 32),
        SurahInfo(21, "الأنبياء", "Al-Anbiya", "The Prophets", "Les Prophètes", 112, "Makki", 17, 33),
        SurahInfo(22, "الحج", "Al-Hajj", "The Pilgrimage", "Le Pèlerinage", 78, "Madani", 17, 34),
        SurahInfo(23, "المؤمنون", "Al-Mu'minun", "The Believers", "Les Croyants", 118, "Makki", 18, 35),
        SurahInfo(24, "النور", "An-Nur", "The Light", "La Lumière", 64, "Madani", 18, 36),
        SurahInfo(25, "الفرقان", "Al-Furqan", "The Criterion", "Le Discernement", 77, "Makki", 18, 36),
        SurahInfo(26, "الشعراء", "Ash-Shu'ara", "The Poets", "Les Poètes", 227, "Makki", 19, 37),
        SurahInfo(27, "النمل", "An-Naml", "The Ant", "Les Fourmis", 93, "Makki", 19, 38),
        SurahInfo(28, "القصص", "Al-Qasas", "The Stories", "Le Récit", 88, "Makki", 20, 39),
        SurahInfo(29, "العنكبوت", "Al-Ankabut", "The Spider", "L'Araignée", 69, "Makki", 20, 40),
        SurahInfo(30, "الروم", "Ar-Rum", "The Romans", "Les Romains", 60, "Makki", 21, 41),
        SurahInfo(31, "لقمان", "Luqman", "Luqman", "Luqman", 34, "Makki", 21, 41),
        SurahInfo(32, "السجدة", "As-Sajdah", "The Prostration", "La Prosternation", 30, "Makki", 21, 42),
        SurahInfo(33, "الأحزاب", "Al-Ahzab", "The Combined Forces", "Les Coalisés", 73, "Madani", 21, 42),
        SurahInfo(34, "سبأ", "Saba", "Sheba", "Saba", 54, "Makki", 22, 43),
        SurahInfo(35, "فاطر", "Fatir", "Originator", "Le Créateur", 45, "Makki", 22, 44),
        SurahInfo(36, "يس", "Ya-Sin", "Ya-Sin", "Ya-Sin", 83, "Makki", 22, 44),
        SurahInfo(37, "الصافات", "As-Saffat", "Those Ranged in Ranks", "Les Rangés", 182, "Makki", 23, 45),
        SurahInfo(38, "ص", "Sad", "Sad", "Sad", 88, "Makki", 23, 46),
        SurahInfo(39, "الزمر", "Az-Zumar", "The Troops", "Les Groupes", 75, "Makki", 23, 46),
        SurahInfo(40, "غافر", "Ghafir", "The Forgiver", "Le Pardonneur", 85, "Makki", 24, 47),
        SurahInfo(41, "فصلت", "Fussilat", "Explained in Detail", "Les Versets Détaillés", 54, "Makki", 24, 48),
        SurahInfo(42, "الشورى", "Ash-Shura", "The Consultation", "La Consultation", 53, "Makki", 25, 49),
        SurahInfo(43, "الزخرف", "Az-Zukhruf", "Ornaments of Gold", "L'Ornement", 89, "Makki", 25, 49),
        SurahInfo(44, "الدخان", "Ad-Dukhan", "The Smoke", "La Fumée", 59, "Makki", 25, 50),
        SurahInfo(45, "الجاثية", "Al-Jathiyah", "The Crouching", "L'Agenouillée", 37, "Makki", 25, 50),
        SurahInfo(46, "الأحقاف", "Al-Ahqaf", "Wind-Curved Sandhills", "Al-Ahqaf", 35, "Makki", 26, 51),
        SurahInfo(47, "محمد", "Muhammad", "Muhammad", "Muhammad", 38, "Madani", 26, 51),
        SurahInfo(48, "الفتح", "Al-Fath", "The Victory", "La Victoire", 29, "Madani", 26, 51),
        SurahInfo(49, "الحجرات", "Al-Hujurat", "The Rooms", "Les Appartements", 18, "Madani", 26, 52),
        SurahInfo(50, "ق", "Qaf", "Qaf", "Qaf", 45, "Makki", 26, 52),
        SurahInfo(51, "الذاريات", "Adh-Dhariyat", "The Winnowing Winds", "Qui Éparpillent", 60, "Makki", 26, 52),
        SurahInfo(52, "الطور", "At-Tur", "The Mount", "At-Tour", 49, "Makki", 27, 53),
        SurahInfo(53, "النجم", "An-Najm", "The Star", "L'Étoile", 62, "Makki", 27, 53),
        SurahInfo(54, "القمر", "Al-Qamar", "The Moon", "La Lune", 55, "Makki", 27, 53),
        SurahInfo(55, "الرحمن", "Ar-Rahman", "The Beneficent", "Le Tout Miséricordieux", 78, "Madani", 27, 53),
        SurahInfo(56, "الواقعة", "Al-Waqi'ah", "The Inevitable", "L'Événement", 96, "Makki", 27, 54),
        SurahInfo(57, "الحديد", "Al-Hadid", "The Iron", "Le Fer", 29, "Madani", 27, 54),
        SurahInfo(58, "المجادلة", "Al-Mujadila", "The Pleading Woman", "La Discussion", 22, "Madani", 28, 55),
        SurahInfo(59, "الحشر", "Al-Hashr", "The Exile", "L'Exode", 24, "Madani", 28, 55),
        SurahInfo(60, "الممتحنة", "Al-Mumtahanah", "She That Is Examined", "L'Éprouvée", 13, "Madani", 28, 55),
        SurahInfo(61, "الصف", "As-Saff", "The Ranks", "Le Rang", 14, "Madani", 28, 55),
        SurahInfo(62, "الجمعة", "Al-Jumu'ah", "Friday", "Le Vendredi", 11, "Madani", 28, 56),
        SurahInfo(63, "المنافقون", "Al-Munafiqun", "The Hypocrites", "Les Hypocrites", 11, "Madani", 28, 56),
        SurahInfo(64, "التغابن", "At-Taghabun", "Mutual Disillusion", "La Grande Perte", 18, "Madani", 28, 56),
        SurahInfo(65, "الطلاق", "At-Talaq", "The Divorce", "Le Divorce", 12, "Madani", 28, 56),
        SurahInfo(66, "التحريم", "At-Tahrim", "The Prohibition", "L'Interdiction", 12, "Madani", 28, 56),
        SurahInfo(67, "الملك", "Al-Mulk", "The Sovereignty", "La Royauté", 30, "Makki", 29, 57),
        SurahInfo(68, "القلم", "Al-Qalam", "The Pen", "La Plume", 52, "Makki", 29, 57),
        SurahInfo(69, "الحاقة", "Al-Haqqah", "The Reality", "Celle Qui Montre la Vérité", 52, "Makki", 29, 57),
        SurahInfo(70, "المعارج", "Al-Ma'arij", "Ascending Stairways", "Les Voies d'Ascension", 44, "Makki", 29, 57),
        SurahInfo(71, "نوح", "Nuh", "Noah", "Noé", 28, "Makki", 29, 57),
        SurahInfo(72, "الجن", "Al-Jinn", "The Jinn", "Les Djinns", 28, "Makki", 29, 58),
        SurahInfo(73, "المزمل", "Al-Muzzammil", "The Enshrouded One", "L'Enveloppé", 20, "Makki", 29, 58),
        SurahInfo(74, "المدثر", "Al-Muddaththir", "The Cloaked One", "Le Revêtu d'un Manteau", 56, "Makki", 29, 58),
        SurahInfo(75, "القيامة", "Al-Qiyamah", "The Resurrection", "La Résurrection", 40, "Makki", 29, 58),
        SurahInfo(76, "الإنسان", "Al-Insan", "The Man", "L'Homme", 31, "Madani", 29, 58),
        SurahInfo(77, "المرسلات", "Al-Mursalat", "The Emissaries", "Les Envoyés", 50, "Makki", 29, 58),
        SurahInfo(78, "النبأ", "An-Naba", "The Tidings", "La Nouvelle", 40, "Makki", 30, 59),
        SurahInfo(79, "النازعات", "An-Nazi'at", "Those Who Drag Forth", "Les Anges Qui Arrachent", 46, "Makki", 30, 59),
        SurahInfo(80, "عبس", "Abasa", "He Frowned", "Il S'est Renfrogné", 42, "Makki", 30, 59),
        SurahInfo(81, "التكوير", "At-Takwir", "The Overthrowing", "L'Obscurcissement", 29, "Makki", 30, 59),
        SurahInfo(82, "الانفطار", "Al-Infitar", "The Cleaving", "La Rupture", 19, "Makki", 30, 59),
        SurahInfo(83, "المطففين", "Al-Mutaffifin", "The Defrauding", "Les Fraudeurs", 36, "Makki", 30, 59),
        SurahInfo(84, "الانشقاق", "Al-Inshiqaq", "The Sundering", "La Déchirure", 25, "Makki", 30, 59),
        SurahInfo(85, "البروج", "Al-Buruj", "Mansions of the Stars", "Les Constellations", 22, "Makki", 30, 59),
        SurahInfo(86, "الطارق", "At-Tariq", "The Nightcomer", "L'Astre Nocturne", 17, "Makki", 30, 59),
        SurahInfo(87, "الأعلى", "Al-A'la", "The Most High", "Le Très-Haut", 19, "Makki", 30, 60),
        SurahInfo(88, "الغاشية", "Al-Ghashiyah", "The Overwhelming", "L'Enveloppante", 26, "Makki", 30, 60),
        SurahInfo(89, "الفجر", "Al-Fajr", "The Dawn", "L'Aube", 30, "Makki", 30, 60),
        SurahInfo(90, "البلد", "Al-Balad", "The City", "La Cité", 20, "Makki", 30, 60),
        SurahInfo(91, "الشمس", "Ash-Shams", "The Sun", "Le Soleil", 15, "Makki", 30, 60),
        SurahInfo(92, "الليل", "Al-Layl", "The Night", "La Nuit", 21, "Makki", 30, 60),
        SurahInfo(93, "الضحى", "Ad-Duha", "The Morning Hours", "Le Jour Montant", 11, "Makki", 30, 60),
        SurahInfo(94, "الشرح", "Ash-Sharh", "The Relief", "L'Ouverture", 8, "Makki", 30, 60),
        SurahInfo(95, "التين", "At-Tin", "The Fig", "Le Figuier", 8, "Makki", 30, 60),
        SurahInfo(96, "العلق", "Al-Alaq", "The Clot", "L'Adhérence", 19, "Makki", 30, 60),
        SurahInfo(97, "القدر", "Al-Qadr", "The Power", "La Destinée", 5, "Makki", 30, 60),
        SurahInfo(98, "البينة", "Al-Bayyinah", "The Clear Proof", "La Preuve", 8, "Madani", 30, 60),
        SurahInfo(99, "الزلزلة", "Az-Zalzalah", "The Earthquake", "La Secousse", 8, "Madani", 30, 60),
        SurahInfo(100, "العاديات", "Al-Adiyat", "The Courser", "Les Coursiers", 11, "Makki", 30, 60),
        SurahInfo(101, "القارعة", "Al-Qari'ah", "The Calamity", "Le Fracas", 11, "Makki", 30, 60),
        SurahInfo(102, "التكاثر", "At-Takathur", "Rivalry in World Increase", "La Course aux Richesses", 8, "Makki", 30, 60),
        SurahInfo(103, "العصر", "Al-Asr", "The Declining Day", "Le Temps", 3, "Makki", 30, 60),
        SurahInfo(104, "الهمزة", "Al-Humazah", "The Traducer", "Les Calomniateurs", 9, "Makki", 30, 60),
        SurahInfo(105, "الفيل", "Al-Fil", "The Elephant", "L'Éléphant", 5, "Makki", 30, 60),
        SurahInfo(106, "قريش", "Quraysh", "Quraysh", "Qoraïch", 4, "Makki", 30, 60),
        SurahInfo(107, "الماعون", "Al-Ma'un", "Small Kindnesses", "L'Ustensile", 7, "Makki", 30, 60),
        SurahInfo(108, "الكوثر", "Al-Kawthar", "Abundance", "L'Abondance", 3, "Makki", 30, 60),
        SurahInfo(109, "الكافرون", "Al-Kafirun", "The Disbelievers", "Les Infidèles", 6, "Makki", 30, 60),
        SurahInfo(110, "النصر", "An-Nasr", "Divine Support", "Les Secours", 3, "Madani", 30, 60),
        SurahInfo(111, "المسد", "Al-Masad", "The Palm Fiber", "Les Fibres", 5, "Makki", 30, 60),
        SurahInfo(112, "الإخلاص", "Al-Ikhlas", "Sincerity", "Le Monothéisme Pur", 4, "Makki", 30, 60),
        SurahInfo(113, "الفلق", "Al-Falaq", "The Daybreak", "L'Aube Naissante", 5, "Makki", 30, 60),
        SurahInfo(114, "الناس", "An-Nas", "Mankind", "Les Hommes", 6, "Makki", 30, 60)
    )

    val offlineSurahs: Map<Int, List<QuranAyah>> = mapOf(
        1 to listOf(
            QuranAyah(1, "بِسْمِ اللَّهِ الرَّحْمَٰنِ الرَّحِيمِ", "أبتدئ قراءة القرآن باسم الله مستعيناً به، والرحمن ذو الرحمة العامة والرحيم بالمؤمنين.", "In the name of Allah, the Entirely Merciful, the Especially Merciful.", "Au nom d'Allah, le Tout Miséricordieux, le Très Miséricordieux."),
            QuranAyah(2, "الْحَمْدُ لِلَّهِ رَبِّ الْعَالَمِينَ", "الثناء الكامل لله وحده خالق الخلق ومدبّر أمورهم ومربيهم بنعمه.", "[All] praise is [due] to Allah, Lord of the worlds.", "Louange à Allah, Seigneur de l'univers."),
            QuranAyah(3, "الرَّحْمَٰنِ الرَّحِيمِ", "ذو الرحمة الواسعة التي وسعت كل شيء والرحمة الخاصة بالمؤمنين.", "The Entirely Merciful, the Especially Merciful.", "Le Tout Miséricordieux, le Très Miséricordieux."),
            QuranAyah(4, "مَالِكِ يَوْمِ الدِّينِ", "المتصرف وحده يوم القيامة يوم الحساب والجزاء.", "Sovereign of the Day of Recompense.", "Maître du Jour de la rétribution."),
            QuranAyah(5, "إِيَّاكَ نَعْبُدُ وَإِيَّاكَ نَسْتَعِينُ", "نخصك وحدك بالعبادة ونطلب منك وحدك العون في كل أمورنا.", "It is You we worship and You we ask for help.", "C'est Toi [Seul] que nous adorons, et c'est Toi [Seul] dont nous implorons secours."),
            QuranAyah(6, "اهْدِنَا الصِّرَاطَ الْمُسْتَقِيمَ", "دلّنا وأرشدنا ووفّقنا إلى الطريق الواضح القويم الذي لا اعوجاج فيه.", "Guide us to the straight path.", "Guide-nous dans le droit chemin."),
            QuranAyah(7, "صِرَاطَ الَّذِينَ أَنْعَمْتَ عَلَيْهِمْ غَيْرِ الْمَغْضُوبِ عَلَيْهِمْ وَلَا الضَّالِّينَ", "طريق الذين أنعمت عليهم من النبيين والصديقين والشهداء والصالحين، غير طريق المغضوب عليهم ولا الضالين.", "The path of those upon whom You have bestowed favor, not of those who have evoked [Your] anger or of those who are astray.", "Le chemin de ceux que Tu as comblés de faveurs, non pas de ceux qui ont encouru Ta colère, ni des égarés.")
        ),
        94 to listOf(
            QuranAyah(1, "أَلَمْ نَشْرَحْ لَكَ صَدْرَكَ", "ألم نوسع لك صدرك يا محمد بالإيمان والحكمة والرسالة؟", "Did We not expand for you, [O Muhammad], your breast?", "N'avons-Nous pas ouvert pour toi ta poitrine?"),
            QuranAyah(2, "وَوَضَعْنَا عَنكَ وِزْرَكَ", "وحططنا عنك حملك وثقلك.", "And We removed from you your burden", "Et ne t'avons-Nous pas déchargé du fardeau"),
            QuranAyah(3, "الَّذِي أَنقَضَ ظَهْرَكَ", "الذي أثقل ظهرك.", "Which had weighed upon your back", "Qui accablait ton dos?"),
            QuranAyah(4, "وَرَفَعْنَا لَكَ ذِكْرَكَ", "وجعلناك في منزلة رفيعة عالية يُذكر اسمك مع اسم الله.", "And raised high for you your repute.", "Et exalté pour toi ta renommée?"),
            QuranAyah(5, "فَإِنَّ مَعَ الْعُسْرِ يُسْرًا", "إن مع الضيق والشدة فرجاً وسعة.", "For indeed, with hardship [will be] ease.", "A côté de la difficulté est, certes, une facilité!"),
            QuranAyah(6, "إِنَّ مَعَ الْعُسْرِ يُسْرًا", "تأكيد لبشرى اليسر بعد كل عسر.", "Indeed, with hardship [will be] ease.", "A côté de la difficulté est, certes, une facilité!"),
            QuranAyah(7, "فَإِذَا فَرَغْتَ فَانصَبْ", "فإذا فرغت من شغلك فاجتهد في العبادة والدعاء.", "So when you have finished [your duties], then stand up [for worship].", "Quand tu te libères, donc, lève-toi,"),
            QuranAyah(8, "وَإِلَىٰ رَبِّكَ فَارْغَب", "وإلى ربك وحده اجعل رغبتك وتوكلك.", "And to your Lord direct [your] longing.", "Et à ton Seigneur aspire.")
        ),
        97 to listOf(
            QuranAyah(1, "إِنَّا أَنزَلْنَاهُ فِي لَيْلَةِ الْقَدْرِ", "إنا أنزلنا القرآن في ليلة الشرف والفضل من شهر رمضان.", "Indeed, We sent the Qur'an down during the Night of Decree.", "Nous l'avons certes fait descendre pendant la nuit d'Al-Qadr."),
            QuranAyah(2, "وَمَا أَدْرَاكَ مَا لَيْلَةُ الْقَدْرِ", "تعظيم لشأن هذه الليلة المباركة وفضلها العظيم.", "And what can make you know what is the Night of Decree?", "Et qui te dira ce qu'est la nuit d'Al-Qadr?"),
            QuranAyah(3, "لَيْلَةُ الْقَدْرِ خَيْرٌ مِّنْ أَلْفِ شَهْرٍ", "العمل الصالح فيها خير من العمل في ألف شهر ليس فيها ليلة القدر.", "The Night of Decree is better than a thousand months.", "La nuit d'Al-Qadr est meilleure que mille mois."),
            QuranAyah(4, "تَنَزَّلُ الْمَلَائِكَةُ وَالرُّوحُ فِيهَا بِإِذْنِ رَبِّهِم مِّن كُلِّ أَمْرٍ", "يكثر نزول الملائكة وجبريل عليه السلام فيها بكل خير وبركة بأمر الله.", "The angels and the Spirit descend therein by permission of their Lord for every matter.", "Durant celle-ci descendent les Anges ainsi que l'Esprit, par permission de leur Seigneur pour tout ordre."),
            QuranAyah(5, "سَلَامٌ هِيَ حَتَّىٰ مَطْلَعِ الْفَجْرِ", "هي سلام وأمان وخير كلها حتى طلوع الفجر.", "Peace it is until the emergence of dawn.", "Elle est paix et salut jusqu'à l'apparition de l'aube.")
        ),
        103 to listOf(
            QuranAyah(1, "وَالْعَصْرِ", "أقسم الله تعالى بالدهر والزمن لعظيم ما فيه من العبر.", "By time,", "Par le Temps!"),
            QuranAyah(2, "إِنَّ الْإِنسَانَ لَفِي خُسْرٍ", "إن جنس الإنسان لفي هلاك وخسارة.", "Indeed, mankind is in loss,", "L'homme est certes, en perdition,"),
            QuranAyah(3, "إِلَّا الَّذِينَ آمَنُوا وَعَمِلُوا الصَّالِحَاتِ وَتَوَاصَوْا بِالْحَقِّ وَتَوَاصَوْا بِالصَّبْرِ", "إلا أهل الإيمان والعمل الصالح والتناصح بالحق والصبر على طاعة الله.", "Except for those who have believed and done righteous deeds and advised each other to truth and advised each other to patience.", "Sauf ceux qui croient et accomplissent les bonnes œuvres, s'enjoignent mutuellement la vérité et s'enjoignent mutuellement l'endurance.")
        ),
        108 to listOf(
            QuranAyah(1, "إِنَّا أَعْطَيْنَاكَ الْكَوْثَرَ", "إنا أعطيناك يا محمد الخير الكثير، ومنه نهر الكوثر في الجنة.", "Indeed, We have granted you, [O Muhammad], al-Kawthar.", "Nous t'avons certes accordé l'Abondance."),
            QuranAyah(2, "فَصَلِّ لِرَبِّكَ وَانْحَرْ", "فأخلص صلاتك ونسكك لربك وحده شكراً له.", "So pray to your Lord and sacrifice [to Him alone].", "Accomplis la Salat pour ton Seigneur et sacrifie."),
            QuranAyah(3, "إِنَّ شَانِئَكَ هُوَ الْأَبْتَرُ", "إن مبغضك هو المقطوع من كل خير.", "Indeed, your enemy is the one cut off.", "Celui qui te hait sera certes sans postérité.")
        ),
        109 to listOf(
            QuranAyah(1, "قُلْ يَا أَيُّهَا الْكَافِرُونَ", "قل يا محمد للجاحدين بربهم.", "Say, 'O disbelievers,'", "Dis: 'Ô vous les infidèles!"),
            QuranAyah(2, "لَا أَعْبُدُ مَا تَعْبُدُونَ", "لا أعبد ما تعبدون من الأصنام والآلهة الباطلة.", "I do not worship what you worship.", "Je n'adore pas ce que vous adorez."),
            QuranAyah(3, "وَلَا أَنتُمْ عَابِدُونَ مَا أَعْبُدُ", "ولا أنتم عابدون الله وحده الذي أعبده.", "Nor are you worshippers of what I worship.", "Et vous n'êtes pas adorateurs de ce que j'adore."),
            QuranAyah(4, "وَلَا أَنَا عَابِدٌ مَّا عَبَدتُّمْ", "براءة تامة دائمة من الشرك.", "Nor will I be a worshipper of what you worship.", "Je ne suis pas adorateur de ce que vous adorez."),
            QuranAyah(5, "وَلَا أَنتُمْ عَابِدُونَ مَا أَعْبُدُ", "تأكيد للبراءة والمفاصلة في العقيدة.", "Nor will you be worshippers of what I worship.", "Et vous n'êtes pas adorateurs de ce que j'adore."),
            QuranAyah(6, "لَكُمْ دِينُكُمْ وَلِيَ دِينِ", "لكم دينكم الذي أصررتم عليه، ولي ديني الذي لا أبغي غيره.", "For you is your religion, and for me is my religion.", "A vous votre religion, et à moi ma religion.'")
        ),
        112 to listOf(
            QuranAyah(1, "قُلْ هُوَ اللَّهُ أَحَدٌ", "قل يا محمد: الله هو الواحد الأحد المتفرد بالكمال والألوهية.", "Say, 'He is Allah, [who is] One,", "Dis: 'Il est Allah, Unique."),
            QuranAyah(2, "اللَّهُ الصَّمَدُ", "السيد الكامل الذي تقصده الخلائق كلها في حوائجها.", "Allah, the Eternal Refuge.", "Allah, Le Seul à être imploré pour ce que nous désirons."),
            QuranAyah(3, "لَمْ يَلِدْ وَلَمْ يُولَدْ", "منزه عن الولد والوالد والصاحبة.", "He neither begets nor is born,", "Il n'a jamais engendré, n'a pas été engendré non plus."),
            QuranAyah(4, "وَلَمْ يَكُن لَّهُ كُفُوًا أَحَدٌ", "وليس له مثيل ولا نظير ولا شبيه في أسمائه وصفاته وأفعاله.", "Nor is there to Him any equivalent.'", "Et nul n'est égal à Lui.'")
        ),
        113 to listOf(
            QuranAyah(1, "قُلْ أَعُوذُ بِرَبِّ الْفَلَقِ", "قل ألتجئ وأعتصم برب الصبح الذي يفلق الظلام بنوره.", "Say, 'I seek refuge in the Lord of daybreak", "Dis: 'Je cherche protection auprès du Seigneur de l'aube naissante,"),
            QuranAyah(2, "مِن شَرِّ مَا خَلَقَ", "من شر جميع المخلوقات وأذاها.", "From the evil of that which He created", "contre le mal des êtres qu'Il a créés,"),
            QuranAyah(3, "وَمِن شَرِّ غَاسِقٍ إِذَا وَقَبَ", "ومن شر الليل شديد الظلمة إذا دخل وانتشر فيه الأذى.", "And from the evil of darkness when it settles", "contre le mal de l'obscurité quand elle s'approfondit,"),
            QuranAyah(4, "وَمِن شَرِّ النَّفَّاثَاتِ فِي الْعُقَدِ", "ومن شر السواحر اللاتي ينفثن في عقد السحر.", "And from the evil of the blowers in knots", "contre le mal de celles qui soufflent sur les nœuds,"),
            QuranAyah(5, "وَمِن شَرِّ حَاسِدٍ إِذَا حَسَدَ", "ومن شر الحاسد الذي يتمنى زوال النعمة عن غيره.", "And from the evil of an envier when he envies.'", "et contre le mal de l'envieux quand il envie.'")
        ),
        114 to listOf(
            QuranAyah(1, "قُلْ أَعُوذُ بِرَبِّ النَّاسِ", "قل ألتجئ وأعتصم برب الناس خالقهم ومدبّر أمورهم.", "Say, 'I seek refuge in the Lord of mankind,", "Dis: 'Je cherche protection auprès du Seigneur des hommes."),
            QuranAyah(2, "مَلِكِ النَّاسِ", "المتصرف في شؤونهم القادر عليهم.", "The Sovereign of mankind,", "Le Souverain des hommes,"),
            QuranAyah(3, "إِلَٰهِ النَّاسِ", "المعبود بحق وحده لا شريك له.", "The God of mankind,", "Dieu des hommes,"),
            QuranAyah(4, "مِن شَرِّ الْوَسْوَاسِ الْخَنَّاسِ", "من شر الشيطان الذي يوسوس عند الغفلة ويخنس عند ذكر الله.", "From the evil of the retreating whisperer", "contre le mal du mauvais conseiller, furtif,"),
            QuranAyah(5, "الَّذِي يُوَسْوِسُ فِي صُدُورِ النَّاسِ", "يلقي الشكوك والشرور في قلوب الناس.", "Who whispers [evil] into the breasts of mankind", "qui souffle le mal dans les poitrines des hommes,"),
            QuranAyah(6, "مِنَ الْجِنَّةِ وَالنَّاسِ", "من شياطين الجن وشياطين الإنس.", "From among the jinn and mankind.'", "qu'il (le conseiller) soit un djinn, ou un être humain.'")
        )
    )
}

class QuranContentRepository(private val dao: MihrabDao) {
    private val client = OkHttpClient.Builder()
        .connectTimeout(12, TimeUnit.SECONDS)
        .readTimeout(15, TimeUnit.SECONDS)
        .build()

    suspend fun loadSurahAyahs(surahNumber: Int): Result<List<QuranAyah>> = withContext(Dispatchers.IO) {
        // 1. Return offline cached Surah from Room if previously downloaded
        val cached = dao.getCachedSurah(surahNumber)
        if (cached != null) {
            val parsed = deserializeAyahs(cached.ayahsPayload)
            if (parsed.isNotEmpty()) return@withContext Result.success(parsed)
        }

        // 2. Return bundled offline Surahs immediately if available
        QuranCatalog.offlineSurahs[surahNumber]?.let { bundled ->
            return@withContext Result.success(bundled)
        }

        // 3. Fetch full authentic Surah from Al-Quran Cloud (Uthmani + Muyassar Tafsir + EN + FR) and cache locally
        try {
            val url = "https://api.alquran.cloud/v1/surah/$surahNumber/editions/quran-uthmani,ar.muyassar,en.sahih,fr.hamidullah"
            val request = Request.Builder().url(url).get().build()
            client.newCall(request).execute().use { response ->
                if (!response.isSuccessful) {
                    return@withContext Result.failure(IllegalStateException("HTTP ${response.code}"))
                }
                val body = response.body?.string().orEmpty()
                val root = JSONObject(body)
                val dataArr = root.getJSONArray("data")
                val uthmani = dataArr.getJSONObject(0).getJSONArray("ayahs")
                val tafsir = dataArr.getJSONObject(1).getJSONArray("ayahs")
                val en = dataArr.getJSONObject(2).getJSONArray("ayahs")
                val fr = dataArr.getJSONObject(3).getJSONArray("ayahs")

                val ayahs = List(uthmani.length()) { idx ->
                    val uObj = uthmani.getJSONObject(idx)
                    QuranAyah(
                        numberInSurah = uObj.getInt("numberInSurah"),
                        arabicText = uObj.getString("text"),
                        tafsirAr = tafsir.getJSONObject(idx).optString("text", ""),
                        translationEn = en.getJSONObject(idx).optString("text", ""),
                        translationFr = fr.getJSONObject(idx).optString("text", "")
                    )
                }
                dao.upsertCachedSurah(
                    CachedSurahEntity(
                        surahNumber = surahNumber,
                        ayahsPayload = serializeAyahs(ayahs)
                    )
                )
                Result.success(ayahs)
            }
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    private fun serializeAyahs(ayahs: List<QuranAyah>): String {
        val arr = JSONArray()
        ayahs.forEach { a ->
            arr.put(
                JSONObject().apply {
                    put("n", a.numberInSurah)
                    put("ar", a.arabicText)
                    put("tf", a.tafsirAr)
                    put("en", a.translationEn)
                    put("fr", a.translationFr)
                }
            )
        }
        return arr.toString()
    }

    private fun deserializeAyahs(payload: String): List<QuranAyah> = try {
        val arr = JSONArray(payload)
        List(arr.length()) { i ->
            val o = arr.getJSONObject(i)
            QuranAyah(
                numberInSurah = o.getInt("n"),
                arabicText = o.getString("ar"),
                tafsirAr = o.optString("tf", ""),
                translationEn = o.optString("en", ""),
                translationFr = o.optString("fr", "")
            )
        }
    } catch (_: Exception) {
        emptyList()
    }
}
