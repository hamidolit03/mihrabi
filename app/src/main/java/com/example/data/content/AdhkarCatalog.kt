package com.example.data.content

enum class DhikrCategory(
    val key: String,
    val titleAr: String,
    val titleEn: String,
    val titleFr: String
) {
    MORNING("MORNING", "أذكار الصباح", "Morning Adhkar", "Invocations du Matin"),
    EVENING("EVENING", "أذكار المساء", "Evening Adhkar", "Invocations du Soir"),
    AFTER_PRAYER("AFTER_PRAYER", "بعد الصلاة", "After Prayer", "Après la Prière"),
    SLEEP("SLEEP", "أذكار النوم", "Before Sleep", "Avant de Dormir"),
    WAKING("WAKING", "الاستيقاظ", "Waking Up", "Au Réveil"),
    TRAVEL("TRAVEL", "السفر والمنزل", "Travel & Home", "Voyage & Maison"),
    QURAN_DUAS("QURAN_DUAS", "أدعية القرآن", "Quranic Duas", "Douas du Coran"),
    SUNNAH_DUAS("SUNNAH_DUAS", "أدعية السنة", "Prophetic Duas", "Douas Prophétiques"),
    HEALING_RELIEF("HEALING_RELIEF", "الشفاء والفرج", "Healing & Relief", "Guérison & Soulagement"),
    PARENTS_FAMILY("PARENTS_FAMILY", "الوالدين والذرية", "Parents & Family", "Parents & Famille"),
    RAIN_WEATHER("RAIN_WEATHER", "المطر والغيث", "Rain & Weather", "Pluie & Météo"),
    OCCASIONS("OCCASIONS", "رمضان والمناسبات", "Ramadan & Occasions", "Ramadan & Occasions")
}

data class DhikrItem(
    val id: String,
    val category: DhikrCategory,
    val titleAr: String,
    val arabicText: String,
    val translationEn: String,
    val translationFr: String,
    val referenceAr: String,
    val repeatCount: Int
)

data class TasbihPreset(
    val id: String,
    val arabic: String,
    val transliteration: String,
    val meaningEn: String,
    val meaningFr: String,
    val defaultTarget: Int
)

object AdhkarCatalog {
    val tasbihPresets: List<TasbihPreset> = listOf(
        TasbihPreset("subhanallah", "سُبْحَانَ اللَّهِ", "SubhanAllah", "Glory be to Allah", "Gloire à Allah", 33),
        TasbihPreset("alhamdulillah", "الْحَمْدُ لِلَّهِ", "Alhamdulillah", "All praise is due to Allah", "Louange à Allah", 33),
        TasbihPreset("allahuakbar", "اللَّهُ أَكْبَرُ", "Allahu Akbar", "Allah is the Greatest", "Allah est le Plus Grand", 34),
        TasbihPreset("istighfar", "أَسْتَغْفِرُ اللَّهَ الْعَظِيمَ وَأَتُوبُ إِلَيْهِ", "Astaghfirullah", "I seek Allah's forgiveness", "Je demande pardon à Allah", 100),
        TasbihPreset("tahlil", "لَا إِلَٰهَ إِلَّا اللَّهُ وَحْدَهُ لَا شَرِيكَ لَهُ", "La ilaha illAllah", "None has the right to be worshipped except Allah", "Nulle divinité digne d'adoration sauf Allah", 100),
        TasbihPreset("salawat", "اللَّهُمَّ صَلِّ وَسَلِّمْ عَلَى نَبِيِّنَا مُحَمَّدٍ", "Salawat", "Peace and blessings upon Prophet Muhammad", "Paix et bénédictions sur le Prophète Muhammad", 100),
        TasbihPreset("hawqala", "لَا حَوْلَ وَلَا قُوَّةَ إِلَّا بِاللَّهِ", "La hawla wa la quwwata illa billah", "There is no power nor strength except through Allah", "Il n'y a de force ni de puissance qu'en Allah", 33),
        TasbihPreset("subhan_bihamdihi", "سُبْحَانَ اللَّهِ وَبِحَمْدِهِ، سُبْحَانَ اللَّهِ الْعَظِيمِ", "SubhanAllahi wa bihamdihi", "Glory and praise to Allah, Glory to Allah the Supreme", "Gloire et louange à Allah, Gloire à Allah l'Immense", 100),
        TasbihPreset("hasbiallah", "حَسْبِيَ اللَّهُ وَنِعْمَ الْوَكِيلُ", "HasbiyAllahu wa ni'mal Wakil", "Allah is sufficient for me, and He is the best Disposer of affairs", "Allah me suffit, Quel excellent Garant", 33),
        TasbihPreset("yunus", "لَا إِلَٰهَ إِلَّا أَنْتَ سُبْحَانَكَ إِنِّي كُنْتُ مِنَ الظَّالِمِينَ", "Dua of Prophet Yunus", "There is no deity except You; exalted are You. Indeed, I have been of the wrongdoers", "Nulle divinité sauf Toi, Gloire à Toi, j'ai été parmi les injustes", 33)
    )

    val items: List<DhikrItem> = listOf(
        // ==================== MORNING ADHKAR ====================
        DhikrItem(
            "m1", DhikrCategory.MORNING, "آية الكرسي",
            "اللَّهُ لَا إِلَٰهَ إِلَّا هُوَ الْحَيُّ الْقَيُّومُ ۚ لَا تَأْخُذُهُ سِنَةٌ وَلَا نَوْمٌ ۚ لَّهُ مَا فِي السَّمَاوَاتِ وَمَا فِي الْأَرْضِ ۗ مَن ذَا الَّذِي يَشْفَعُ عِندَهُ إِلَّا بِإِذْنِهِ ۚ يَعْلَمُ مَا بَيْنَ أَيْدِيهِمْ وَمَا خَلْفَهُمْ ۖ وَلَا يُحِيطُونَ بِشَيْءٍ مِّنْ عِلْمِهِ إِلَّا بِمَا شَاءَ ۚ وَسِعَ كُرْسِيُّهُ السَّمَاوَاتِ وَالْأَرْضَ ۖ وَلَا يَئُودُهُ حِفْظُهُمَا ۚ وَهُوَ الْعَلِيُّ الْعَظِيمُ",
            "Allah - there is no deity except Him, the Ever-Living, the Sustainer of all existence...",
            "Allah! Point de divinité à part Lui, le Vivant, Celui qui subsiste par Lui-même...",
            "سورة البقرة: 255", 1
        ),
        DhikrItem(
            "m2", DhikrCategory.MORNING, "سيد الاستغفار",
            "اللَّهُمَّ أَنْتَ رَبِّي لَا إِلَٰهَ إِلَّا أَنْتَ، خَلَقْتَنِي وَأَنَا عَبْدُكَ، وَأَنَا عَلَى عَهْدِكَ وَوَعْدِكَ مَا اسْتَطَعْتُ، أَعُوذُ بِكَ مِنْ شَرِّ مَا صَنَعْتُ، أَبُوءُ لَكَ بِنِعْمَتِكَ عَلَيَّ، وَأَبُوءُ بِذَنْبِي فَاغْفِرْ لِي فَإِنَّهُ لَا يَغْفِرُ الذُّنُوبَ إِلَّا أَنْتَ",
            "O Allah, You are my Lord, none has the right to be worshipped except You. You created me and I am Your servant...",
            "Ô Allah, Tu es mon Seigneur, il n'y a de divinité digne d'adoration que Toi. Tu m'as créé et je suis Ton serviteur...",
            "صحيح البخاري", 1
        ),
        DhikrItem(
            "m3", DhikrCategory.MORNING, "أصبحنا وأصبح الملك لله",
            "أَصْبَحْنَا وَأَصْبَحَ الْمُلْكُ لِلَّهِ، وَالْحَمْدُ لِلَّهِ، لَا إِلَٰهَ إِلَّا اللَّهُ وَحْدَهُ لَا شَرِيكَ لَهُ، لَهُ الْمُلْكُ وَلَهُ الْحَمْدُ وَهُوَ عَلَى كُلِّ شَيْءٍ قَدِيرٌ، رَبِّ أَسْأَلُكَ خَيْرَ مَا فِي هَٰذَا الْيَوْمِ وَخَيْرَ مَا بَعْدَهُ، وَأَعُوذُ بِكَ مِنْ شَرِّ مَا فِي هَٰذَا الْيَوْمِ وَشَرِّ مَا بَعْدَهُ",
            "We have reached the morning and at this very time unto Allah belongs all sovereignty. My Lord, I ask You for the good of this day and what follows it.",
            "Nous voici au matin et le règne appartient à Allah. Seigneur, je Te demande le bien de ce jour et de ce qui le suit.",
            "صحيح مسلم", 1
        ),
        DhikrItem(
            "m4", DhikrCategory.MORNING, "التسبيح المضاعف",
            "سُبْحَانَ اللَّهِ وَبِحَمْدِهِ، عَدَدَ خَلْقِهِ، وَرِضَا نَفْسِهِ، وَزِنَةَ عَرْشِهِ، وَمِدَادَ كَلِمَاتِهِ",
            "Glory is to Allah and praise is to Him, by the multitude of His creation, by His Pleasure, by the weight of His Throne, and by the extent of His Words.",
            "Gloire et louange à Allah autant de fois qu'il existe de créatures, selon Sa satisfaction, le poids de Son Trône et l'encre de Ses paroles.",
            "صحيح مسلم", 3
        ),
        DhikrItem(
            "m5", DhikrCategory.MORNING, "بسم الله الذي لا يضر مع اسمه شيء",
            "بِسْمِ اللَّهِ الَّذِي لَا يَضُرُّ مَعَ اسْمِهِ شَيْءٌ فِي الْأَرْضِ وَلَا فِي السَّمَاءِ وَهُوَ السَّمِيعُ الْعَلِيمُ",
            "In the Name of Allah, with Whose Name nothing on earth or in heaven can cause harm, and He is the All-Hearing, All-Knowing.",
            "Au nom d'Allah, grâce auquel rien sur terre ni dans les cieux ne peut nuire, et Il est l'Audient, l'Omniscient.",
            "سنن أبي داود والترمذي", 3
        ),
        DhikrItem(
            "m6", DhikrCategory.MORNING, "المعوذات والإخلاص في الصباح",
            "قُلْ هُوَ اللَّهُ أَحَدٌ ۝ اللَّهُ الصَّمَدُ ۝ لَمْ يَلِدْ وَلَمْ يُولَدْ ۝ وَلَمْ يَكُن لَّهُ كُفُوًا أَحَدٌ — ثُمَّ سُورَةُ الْفَلَقِ وَسُورَةُ النَّاسِ",
            "Recite Surah Al-Ikhlas, Surah Al-Falaq, and Surah An-Nas three times in the morning; they will suffice you against everything.",
            "Récitez les sourates Al-Ikhlas, Al-Falaq et An-Nas trois fois le matin pour une protection complète.",
            "سنن أبي داود والترمذي", 3
        ),
        DhikrItem(
            "m7", DhikrCategory.MORNING, "اللهم بك أصبحنا",
            "اللَّهُمَّ بِكَ أَصْبَحْنَا، وَبِكَ أَمْسَيْنَا، وَبِكَ نَحْيَا، وَبِكَ نَمُوتُ، وَإِلَيْكَ النُّشُورُ",
            "O Allah, by Your leave we have reached the morning and by Your leave we reach the evening, by You we live and die, and unto You is our resurrection.",
            "Ô Allah, c'est par Toi que nous sommes au matin et au soir, par Toi que nous vivons et mourons, et vers Toi est la résurrection.",
            "سنن الترمذي وابن ماجه", 1
        ),
        DhikrItem(
            "m8", DhikrCategory.MORNING, "دعاء العافية في البدن والسمع والبصر",
            "اللَّهُمَّ عَافِنِي فِي بَدَنِي، اللَّهُمَّ عَافِنِي فِي سَمْعِي، اللَّهُمَّ عَافِنِي فِي بَصَرِي، لَا إِلَٰهَ إِلَّا أَنْتَ، اللَّهُمَّ إِنِّي أَعُوذُ بِكَ مِنَ الْكُفْرِ وَالْفَقْرِ، وَأَعُوذُ بِكَ مِنْ عَذَابِ الْقَبْرِ، لَا إِلَٰهَ إِلَّا أَنْتَ",
            "O Allah, grant my body health, grant my hearing health, grant my sight health. None has the right to be worshipped except You.",
            "Ô Allah, accorde la santé à mon corps, mon ouïe et ma vue. Nulle divinité digne d'adoration sauf Toi.",
            "سنن أبي داود وأحمد", 3
        ),
        DhikrItem(
            "m9", DhikrCategory.MORNING, "الاستغاثة بالحي القيوم",
            "يَا حَيُّ يَا قَيُّومُ بِرَحْمَتِكَ أَسْتَغِيثُ، أَصْلِحْ لِي شَأْنِي كُلَّهُ، وَلَا تَكِلْنِي إِلَى نَفْسِي طَرْفَةَ عَيْنٍ",
            "O Ever-Living, O Self-Subsisting, in Your mercy I seek relief; rectify all my affairs and do not leave me to myself even for the blink of an eye.",
            "Ô Vivant, ô Subsistant par Toi-même, j'implore secours par Ta miséricorde; réforme toutes mes affaires.",
            "المستدرك وسنن النسائي الكبرى", 1
        ),
        DhikrItem(
            "m10", DhikrCategory.MORNING, "حسبي الله لا إله إلا هو",
            "حَسْبِيَ اللَّهُ لَا إِلَٰهَ إِلَّا هُوَ، عَلَيْهِ تَوَكَّلْتُ، وَهُوَ رَبُّ الْعَرْشِ الْعَظِيمِ",
            "Allah is sufficient for me; there is no deity except Him. On Him I rely, and He is the Lord of the Great Throne.",
            "Allah me suffit, point de divinité sauf Lui. En Lui je place ma confiance, et Il est le Seigneur du Trône immense.",
            "سنن أبي داود", 7
        ),
        DhikrItem(
            "m11", DhikrCategory.MORNING, "طلب العلم النافع والرزق الطيب",
            "اللَّهُمَّ إِنِّي أَسْأَلُكَ عِلْمًا نَافِعًا، وَرِزْقًا طَيِّبًا، وَعَمَلًا مُتَقَبَّلًا",
            "O Allah, I ask You for beneficial knowledge, goodly provision, and deeds that are accepted.",
            "Ô Allah, je Te demande une science utile, une subsistance licite et des œuvres agréées.",
            "سنن ابن ماجه وأحمد", 1
        ),
        DhikrItem(
            "m12", DhikrCategory.MORNING, "شكر نعم الصباح",
            "اللَّهُمَّ مَا أَصْبَحَ بِي مِنْ نِعْمَةٍ أَوْ بِأَحَدٍ مِنْ خَلْقِكَ فَمِنْكَ وَحْدَكَ لَا شَرِيكَ لَكَ، فَلَكَ الْحَمْدُ وَلَكَ الشُّكْرُ",
            "O Allah, whatever blessing I or any of Your creation have risen upon this morning is from You alone, without partner, so for You is all praise and thanks.",
            "Ô Allah, tout bienfait dont moi ou l'une de Tes créatures bénéficions ce matin provient de Toi seul; à Toi la louange et la gratitude.",
            "سنن أبي داود وابن حبان", 1
        ),

        // ==================== EVENING ADHKAR ====================
        DhikrItem(
            "e1", DhikrCategory.EVENING, "أمسينا وأمسى الملك لله",
            "أَمْسَيْنَا وَأَمْسَى الْمُلْكُ لِلَّهِ، وَالْحَمْدُ لِلَّهِ، لَا إِلَٰهَ إِلَّا اللَّهُ وَحْدَهُ لَا شَرِيكَ لَهُ، لَهُ الْمُلْكُ وَلَهُ الْحَمْدُ وَهُوَ عَلَى كُلِّ شَيْءٍ قَدِيرٌ، رَبِّ أَسْأَلُكَ خَيْرَ مَا فِي هَٰذِهِ اللَّيْلَةِ وَخَيْرَ مَا بَعْدَهَا",
            "We have reached the evening and unto Allah belongs all sovereignty. My Lord, I ask You for the good of this night and what follows it.",
            "Nous voici au soir et le règne appartient à Allah. Seigneur, je Te demande le bien de cette nuit et de ce qui la suit.",
            "صحيح مسلم", 1
        ),
        DhikrItem(
            "e2", DhikrCategory.EVENING, "التحصين بكلمات الله التامات",
            "أَعُوذُ بِكَلِمَاتِ اللَّهِ التَّامَّاتِ مِنْ شَرِّ مَا خَلَقَ",
            "I seek refuge in the Perfect Words of Allah from the evil of what He has created.",
            "Je cherche refuge auprès des paroles parfaites d'Allah contre le mal de ce qu'Il a créé.",
            "صحيح مسلم", 3
        ),
        DhikrItem(
            "e3", DhikrCategory.EVENING, "الرضا بالله رباً",
            "رَضِيتُ بِاللَّهِ رَبًّا، وَبِالْإِسْلَامِ دِينًا، وَبِمُحَمَّدٍ صَلَّى اللَّهُ عَلَيْهِ وَسَلَّمَ نَبِيًّا",
            "I am pleased with Allah as a Lord, Islam as a religion, and Muhammad (peace be upon him) as a Prophet.",
            "Je suis satisfait d'Allah comme Seigneur, de l'Islam comme religion et de Muhammad comme Prophète.",
            "سنن أبي داود وأحمد", 3
        ),
        DhikrItem(
            "e4", DhikrCategory.EVENING, "اللهم بك أمسينا",
            "اللَّهُمَّ بِكَ أَمْسَيْنَا، وَبِكَ أَصْبَحْنَا، وَبِكَ نَحْيَا، وَبِكَ نَمُوتُ، وَإِلَيْكَ الْمَصِيرُ",
            "O Allah, by Your leave we have reached the evening and by Your leave we reach the morning, by You we live and die, and unto You is our return.",
            "Ô Allah, c'est par Toi que nous sommes au soir et au matin, par Toi que nous vivons et mourons, et vers Toi est le retour.",
            "سنن الترمذي", 1
        ),
        DhikrItem(
            "e5", DhikrCategory.EVENING, "دعاء فاطر السماوات والأرض",
            "اللَّهُمَّ عَالِمَ الْغَيْبِ وَالشَّهَادَةِ فَاطِرَ السَّمَاوَاتِ وَالْأَرْضِ، رَبَّ كُلِّ شَيْءٍ وَمَلِيكَهُ، أَشْهَدُ أَنْ لَا إِلَٰهَ إِلَّا أَنْتَ، أَعُوذُ بِكَ مِنْ شَرِّ نَفْسِي وَمِنْ شَرِّ الشَّيْطَانِ وَشِرْكِهِ",
            "O Allah, Knower of the unseen and the seen, Creator of the heavens and the earth, I seek refuge in You from the evil of my own soul and from Satan.",
            "Ô Allah, Connaisseur du visible et de l'invisible, Créateur des cieux et de la terre, je cherche refuge auprès de Toi contre le mal de mon âme et de Satan.",
            "سنن أبي داود والترمذي", 1
        ),
        DhikrItem(
            "e6", DhikrCategory.EVENING, "شكر نعم المساء",
            "اللَّهُمَّ مَا أَمْسَى بِي مِنْ نِعْمَةٍ أَوْ بِأَحَدٍ مِنْ خَلْقِكَ فَمِنْكَ وَحْدَكَ لَا شَرِيكَ لَكَ، فَلَكَ الْحَمْدُ وَلَكَ الشُّكْرُ",
            "O Allah, whatever blessing I or any of Your creation have reached this evening with is from You alone; to You belong all praise and gratitude.",
            "Ô Allah, tout bienfait que nous recevons ce soir provient de Toi seul; à Toi la louange et la reconnaissance.",
            "سنن أبي داود", 1
        ),
        DhikrItem(
            "e7", DhikrCategory.EVENING, "أمسينا على فطرة الإسلام",
            "أَمْسَيْنَا عَلَى فِطْرَةِ الْإِسْلَامِ، وَعَلَى كَلِمَةِ الْإِخْلَاصِ، وَعَلَى دِينِ نَبِيِّنَا مُحَمَّدٍ ﷺ، وَعَلَى مِلَّةِ أَبِينَا إِبْرَاهِيمَ حَنِيفًا مُسْلِمًا وَمَا كَانَ مِنَ الْمُشْرِكِينَ",
            "We have reached the evening upon the natural religion of Islam, the word of sincerity, the religion of our Prophet Muhammad, and the faith of Ibrahim.",
            "Nous voici au soir sur la saine nature de l'Islam, sur la parole de sincérité et la religion de notre Prophète Muhammad.",
            "مسند أحمد والنسائي", 1
        ),
        DhikrItem(
            "e8", DhikrCategory.EVENING, "المعوذات والإخلاص في المساء",
            "قراءة سورة الإخلاص وسورة الفلق وسورة الناس ثلاث مرات في المساء لتحصين النفس والأهل.",
            "Recite Surah Al-Ikhlas, Al-Falaq, and An-Nas three times in the evening for comprehensive protection.",
            "Récitez les sourates Al-Ikhlas, Al-Falaq et An-Nas trois fois le soir pour la protection.",
            "سنن أبي داود والترمذي", 3
        ),

        // ==================== AFTER PRAYER ====================
        DhikrItem(
            "p1", DhikrCategory.AFTER_PRAYER, "الاستغفار والسلام بعد الصلاة",
            "أَسْتَغْفِرُ اللَّهَ (ثَلَاثًا) اللَّهُمَّ أَنْتَ السَّلَامُ وَمِنْكَ السَّلَامُ، تَبَارَكْتَ يَا ذَا الْجَلَالِ وَالْإِكْرَامِ",
            "I seek the forgiveness of Allah (three times). O Allah, You are Peace and from You comes peace. Blessed are You, O Possessor of majesty and honor.",
            "Je demande pardon à Allah (3 fois). Ô Allah, Tu es la Paix et la paix provient de Toi. Béni sois-Tu.",
            "صحيح مسلم", 1
        ),
        DhikrItem(
            "p2", DhikrCategory.AFTER_PRAYER, "دعاء الإعانة على الذكر",
            "اللَّهُمَّ أَعِنِّي عَلَى ذِكْرِكَ، وَشُكْرِكَ، وَحُسْنِ عِبَادَتِكَ",
            "O Allah, help me to remember You, to give thanks to You, and to worship You in the best of manners.",
            "Ô Allah, aide-moi à T'évoquer, à Te remercier et à T'adorer de la meilleure manière.",
            "سنن أبي داود والنسائي", 1
        ),
        DhikrItem(
            "p3", DhikrCategory.AFTER_PRAYER, "التسبيح دبر كل صلاة",
            "سُبْحَانَ اللَّهِ (٣٣) وَالْحَمْدُ لِلَّهِ (٣٣) وَاللَّهُ أَكْبَرُ (٣٣)، وَتَمَامُ الْمِائَةِ: لَا إِلَٰهَ إِلَّا اللَّهُ وَحْدَهُ لَا شَرِيكَ لَهُ، لَهُ الْمُلْكُ وَلَهُ الْحَمْدُ وَهُوَ عَلَى كُلِّ شَيْءٍ قَدِيرٌ",
            "SubhanAllah (33), Alhamdulillah (33), Allahu Akbar (33), completed with La ilaha illAllah...",
            "SubhanAllah (33), Alhamdulillah (33), Allahu Akbar (33), complété par la parole d'unicité.",
            "صحيح مسلم", 33
        ),
        DhikrItem(
            "p4", DhikrCategory.AFTER_PRAYER, "اللهم لا مانع لما أعطيت",
            "لَا إِلَٰهَ إِلَّا اللَّهُ وَحْدَهُ لَا شَرِيكَ لَهُ، لَهُ الْمُلْكُ وَلَهُ الْحَمْدُ وَهُوَ عَلَى كُلِّ شَيْءٍ قَدِيرٌ، اللَّهُمَّ لَا مَانِعَ لِمَا أَعْطَيْتَ، وَلَا مُعْطِيَ لِمَا مَنَعْتَ، وَلَا يَنْفَعُ ذَا الْجَدِّ مِنْكَ الْجَدُّ",
            "None can withhold what You give, none can give what You withhold, and worldly wealth avails no one against You.",
            "Nul ne peut empêcher ce que Tu donnes, ni donner ce que Tu retiens, et la richesse ne profite à nul autre que par Ta grâce.",
            "متفق عليه (البخاري ومسلم)", 1
        ),
        DhikrItem(
            "p5", DhikrCategory.AFTER_PRAYER, "آية الكرسي دبر كل صلاة مكتوبة",
            "اللَّهُ لَا إِلَٰهَ إِلَّا هُوَ الْحَيُّ الْقَيُّومُ... (من قرأها دبر كل صلاة مكتوبة لم يمنعه من دخول الجنة إلا أن يموت)",
            "Reciting Ayat al-Kursi after every obligatory prayer: nothing stands between the believer and Paradise except death.",
            "Réciter le Verset du Trône après chaque prière obligatoire ouvre les portes du Paradis.",
            "سنن النسائي الكبرى (صحيح)", 1
        ),
        DhikrItem(
            "p6", DhikrCategory.AFTER_PRAYER, "ذكر بعد الفجر والمغرب (١٠ مرات)",
            "لَا إِلَٰهَ إِلَّا اللَّهُ وَحْدَهُ لَا شَرِيكَ لَهُ، لَهُ الْمُلْكُ وَلَهُ الْحَمْدُ يُحْيِي وَيُمِيتُ وَهُوَ عَلَى كُلِّ شَيْءٍ قَدِيرٌ",
            "Recited 10 times after Fajr and Maghrib prayers: brings immense reward, forgiveness, and protection.",
            "Récité 10 fois après les prières du Fajr et du Maghrib pour une grande récompense et protection.",
            "سنن الترمذي وأحمد", 10
        ),

        // ==================== SLEEP ADHKAR ====================
        DhikrItem(
            "s1", DhikrCategory.SLEEP, "دعاء النوم",
            "بِاسْمِكَ اللَّهُمَّ أَمُوتُ وَأَحْيَا",
            "In Your Name, O Allah, I die and I live.",
            "C'est en Ton nom, ô Allah, que je meurs et que je vis.",
            "صحيح البخاري", 1
        ),
        DhikrItem(
            "s2", DhikrCategory.SLEEP, "التوكل قبل النوم",
            "بِاسْمِكَ رَبِّي وَضَعْتُ جَنْبِي، وَبِكَ أَرْفَعُهُ، فَإِنْ أَمْسَكْتَ نَفْسِي فَارْحَمْهَا، وَإِنْ أَرْسَلْتَهَا فَاحْفَظْهَا بِمَا تَحْفَظُ بِهِ عِبَادَكَ الصَّالِحِينَ",
            "In Your Name my Lord, I lie down and in Your Name I rise. If You take my soul then have mercy upon it, and if You return it then protect it.",
            "En Ton nom, mon Seigneur, je me couche et par Toi je me lève. Si Tu reprends mon âme, fais-lui miséricorde, sinon protège-la.",
            "صحيح البخاري ومسلم", 1
        ),
        DhikrItem(
            "s3", DhikrCategory.SLEEP, "آخر آيتين من سورة البقرة",
            "آمَنَ الرَّسُولُ بِمَا أُنزِلَ إِلَيْهِ مِن رَّبِّهِ وَالْمُؤْمِنُونَ ۚ كُلٌّ آمَنَ بِاللَّهِ وَمَلَائِكَتِهِ وَكُتُبِهِ وَرُسُلِهِ لَا نُفَرِّقُ بَيْنَ أَحَدٍ مِّن رُّسُلِهِ ۚ وَقَالُوا سَمِعْنَا وَأَطَعْنَا ۖ غُفْرَانَكَ رَبَّنَا وَإِلَيْكَ الْمَصِيرُ ۝ لَا يُكَلِّفُ اللَّهُ نَفْسًا إِلَّا وُسْعَهَا...",
            "Whoever recites the last two verses of Surah Al-Baqarah at night, they will suffice him.",
            "Quiconque récite les deux derniers versets de la sourate Al-Baqarah la nuit, ils lui suffiront.",
            "متفق عليه (البخاري ومسلم)", 1
        ),
        DhikrItem(
            "s4", DhikrCategory.SLEEP, "الوقاية من العذاب قبل النوم",
            "اللَّهُمَّ قِنِي عَذَابَكَ يَوْمَ تَبْعَثُ عِبَادَكَ",
            "O Allah, protect me from Your punishment on the Day You resurrect Your servants.",
            "Ô Allah, préserve-moi de Ton châtiment le Jour où Tu ressusciteras Tes serviteurs.",
            "سنن أبي داود والترمذي", 3
        ),
        DhikrItem(
            "s5", DhikrCategory.SLEEP, "تسليم النفس وتفويض الأمر لله",
            "اللَّهُمَّ أَسْلَمْتُ نَفْسِي إِلَيْكَ، وَوَجَّهْتُ وَجْهِي إِلَيْكَ، وَفَوَّضْتُ أَمْرِي إِلَيْكَ، وَأَلْجَأْتُ ظَهْرِي إِلَيْكَ رَغْبَةً وَرَهْبَةً إِلَيْكَ، لَا مَلْجَأَ وَلَا مَنْجَا مِنْكَ إِلَّا إِلَيْكَ، آمَنْتُ بِكِتَابِكَ الَّذِي أَنْزَلْتَ وَبِنَبِيِّكَ الَّذِي أَرْسَلْتَ",
            "O Allah, I submit my soul to You, turn my face to You, entrust my affair to You, in hope and awe of You.",
            "Ô Allah, je Te soumets mon âme, je tourne mon visage vers Toi et je m'en remets à Toi par espoir et crainte.",
            "متفق عليه (البخاري ومسلم)", 1
        ),
        DhikrItem(
            "s6", DhikrCategory.SLEEP, "الحمد على الكفاية والإيواء",
            "الْحَمْدُ لِلَّهِ الَّذِي أَطْعَمَنَا وَسَقَانَا، وَكَفَانَا وَآوَانَا، فَكَمْ مِمَّنْ لَا كَافِيَ لَهُ وَلَا مُؤْوِيَ",
            "Praise be to Allah who fed us, gave us drink, sufficed us, and sheltered us; how many have none to suffice or shelter them!",
            "Louange à Allah qui nous a nourris, abreuvés, suffi et abrités.",
            "صحيح مسلم", 1
        ),

        // ==================== WAKING UP ====================
        DhikrItem(
            "w1", DhikrCategory.WAKING, "دعاء الاستيقاظ من النوم",
            "الْحَمْدُ لِلَّهِ الَّذِي أَحْيَانَا بَعْدَ مَا أَمَاتَنَا وَإِلَيْهِ النُّشُورُ",
            "All praise is for Allah who gave us life after having taken it from us, and unto Him is the resurrection.",
            "Louange à Allah qui nous a rendu la vie après nous avoir fait mourir, et c'est vers Lui que se fera la résurrection.",
            "صحيح البخاري", 1
        ),
        DhikrItem(
            "w2", DhikrCategory.WAKING, "الحمد على العافية عند الاستيقاظ",
            "الْحَمْدُ لِلَّهِ الَّذِي عَافَانِي فِي جَسَدِي، وَرَدَّ عَلَيَّ رُوحِي، وَأَذِنَ لِي بِذِكْرِهِ",
            "Praise be to Allah who restored health to my body, returned my soul to me, and permitted me to remember Him.",
            "Louange à Allah qui a préservé mon corps, m'a rendu mon âme et m'a permis de L'évoquer.",
            "سنن الترمذي", 1
        ),
        DhikrItem(
            "w3", DhikrCategory.WAKING, "الذكر عند التقلب في الليل",
            "لَا إِلَٰهَ إِلَّا اللَّهُ وَحْدَهُ لَا شَرِيكَ لَهُ، لَهُ الْمُلْكُ وَلَهُ الْحَمْدُ وَهُوَ عَلَى كُلِّ شَيْءٍ قَدِيرٌ، الْحَمْدُ لِلَّهِ، وَسُبْحَانَ اللَّهِ، وَلَا إِلَٰهَ إِلَّا اللَّهُ، وَاللَّهُ أَكْبَرُ، وَلَا حَوْلَ وَلَا قُوَّةَ إِلَّا بِاللَّهِ، اللَّهُمَّ اغْفِرْ لِي",
            "Whoever wakes during the night and recites this then supplicates or prays, their supplication will be answered.",
            "Quiconque se réveille la nuit, prononce ces paroles puis invoque, son invocation sera exaucée.",
            "صحيح البخاري", 1
        ),

        // ==================== TRAVEL & HOME ====================
        DhikrItem(
            "t1", DhikrCategory.TRAVEL, "دعاء السفر",
            "سُبْحَانَ الَّذِي سَخَّرَ لَنَا هَٰذَا وَمَا كُنَّا لَهُ مُقْرِنِينَ وَإِنَّا إِلَىٰ رَبِّنَا لَمُنقَلِبُونَ، اللَّهُمَّ إِنَّا نَسْأَلُكَ فِي سَفَرِنَا هَٰذَا الْبِرَّ وَالتَّقْوَى، وَمِنَ الْعَمَلِ مَا تَرْضَى، اللَّهُمَّ هَوِّنْ عَلَيْنَا سَفَرَنَا هَٰذَا وَاطْوِ عَنَّا بُعْدَهُ، اللَّهُمَّ أَنْتَ الصَّاحِبُ فِي السَّفَرِ وَالْخَلِيفَةُ فِي الْأَهْلِ",
            "Glory to Him who has subjected this to us. O Allah, we ask You on this journey for righteousness and piety, and make our journey easy.",
            "Gloire à Celui qui a soumis ceci à notre service. Ô Allah, facilite-nous ce voyage et sois notre Compagnon en route.",
            "صحيح مسلم", 1
        ),
        DhikrItem(
            "t2", DhikrCategory.TRAVEL, "دعاء الخروج من المنزل",
            "بِسْمِ اللَّهِ، تَوَكَّلْتُ عَلَى اللَّهِ، وَلَا حَوْلَ وَلَا قُوَّةَ إِلَّا بِاللَّهِ",
            "In the Name of Allah, I place my trust in Allah, and there is no power nor strength except through Allah.",
            "Au nom d'Allah, je place ma confiance en Allah, il n'y a de force ni de puissance qu'en Allah.",
            "سنن أبي داود والترمذي", 1
        ),
        DhikrItem(
            "t3", DhikrCategory.TRAVEL, "دعاء دخول المنزل",
            "بِسْمِ اللَّهِ وَلَجْنَا، وَبِسْمِ اللَّهِ خَرَجْنَا، وَعَلَى رَبِّنَا تَوَكَّلْنَا، ثُمَّ لِيُسَلِّمْ عَلَى أَهْلِهِ",
            "In the Name of Allah we enter, in the Name of Allah we leave, and upon our Lord we rely.",
            "Au nom d'Allah nous entrons, au nom d'Allah nous sortons, et en notre Seigneur nous plaçons notre confiance.",
            "سنن أبي داود", 1
        ),
        DhikrItem(
            "t4", DhikrCategory.TRAVEL, "دعاء دخول المسجد والخروج منه",
            "عند الدخول: اللَّهُمَّ افْتَحْ لِي أَبْوَابَ رَحْمَتِكَ — وعند الخروج: اللَّهُمَّ إِنِّي أَسْأَلُكَ مِنْ فَضْلِكَ",
            "Entering the mosque: O Allah, open for me the gates of Your mercy. Leaving: O Allah, I ask You from Your bounty.",
            "En entrant à la mosquée : Ô Allah, ouvre-moi les portes de Ta miséricorde. En sortant : Je Te demande de Ta grâce.",
            "صحيح مسلم", 1
        ),
        DhikrItem(
            "t5", DhikrCategory.TRAVEL, "دعاء الرجوع من السفر",
            "آيِبُونَ تَائِبُونَ عَابِدُونَ لِرَبِّنَا حَامِدُونَ",
            "Returning safely, repenting, worshipping, and praising our Lord.",
            "De retour sains et saufs, repentants, adorateurs et louant notre Seigneur.",
            "متفق عليه (البخاري ومسلم)", 1
        ),

        // ==================== QURANIC DUAS ====================
        DhikrItem(
            "q1", DhikrCategory.QURAN_DUAS, "دعاء خير الدنيا والآخرة",
            "رَبَّنَا آتِنَا فِي الدُّنْيَا حَسَنَةً وَفِي الْآخِرَةِ حَسَنَةً وَقِنَا عَذَابَ النَّارِ",
            "Our Lord, give us in this world good and in the Hereafter good and protect us from the punishment of the Fire.",
            "Seigneur! Accorde-nous belle part ici-bas, et belle part dans l'au-delà; et protège-nous du Feu!",
            "سورة البقرة: 201", 1
        ),
        DhikrItem(
            "q2", DhikrCategory.QURAN_DUAS, "دعاء الثبات والرحمة",
            "رَبَّنَا لَا تُزِغْ قُلُوبَنَا بَعْدَ إِذْ هَدَيْتَنَا وَهَبْ لَنَا مِن لَّدُنكَ رَحْمَةً ۚ إِنَّكَ أَنتَ الْوَهَّابُ",
            "Our Lord, let not our hearts deviate after You have guided us and grant us from Yourself mercy. Indeed, You are the Bestower.",
            "Seigneur! Ne laisse pas dévier nos cœurs après que Tu nous aies guidés; et accorde-nous Ta miséricorde.",
            "سورة آل عمران: 8", 1
        ),
        DhikrItem(
            "q3", DhikrCategory.QURAN_DUAS, "دعاء شرح الصدر وتيسير الأمر",
            "رَبِّ اشْرَحْ لِي صَدْرِي وَيَسِّرْ لِي أَمْرِي وَاحْلُلْ عُقْدَةً مِّن لِّسَانِي يَفْقَهُوا قَوْلِي",
            "My Lord, expand for me my breast, and ease for me my task, and untie the knot from my tongue that they may understand my speech.",
            "Seigneur, ouvre-moi ma poitrine, facilite ma mission, et dénoue un nœud en ma langue afin qu'ils comprennent.",
            "سورة طه: 25-28", 1
        ),
        DhikrItem(
            "q4", DhikrCategory.QURAN_DUAS, "دعاء نبي الله يونس عليه السلام",
            "لَا إِلَٰهَ إِلَّا أَنتَ سُبْحَانَكَ إِنِّي كُنتُ مِنَ الظَّالِمِينَ",
            "There is no deity except You; exalted are You. Indeed, I have been of the wrongdoers.",
            "Pas de divinité à part Toi! Pureté à Toi! J'ai été vraiment du nombre des injustes.",
            "سورة الأنبياء: 87", 3
        ),
        DhikrItem(
            "q5", DhikrCategory.QURAN_DUAS, "دعاء المغفرة والرحمة",
            "رَبَّنَا ظَلَمْنَا أَنفُسَنَا وَإِن لَّمْ تَغْفِرْ لَنَا وَتَرْحَمْنَا لَنَكُونَنَّ مِنَ الْخَاسِرِينَ",
            "Our Lord, we have wronged ourselves, and if You do not forgive us and have mercy upon us, we will surely be among the losers.",
            "Ô notre Seigneur, nous avons fait du tort à nous-mêmes. Et si Tu ne nous pardonnes pas et ne nous fais pas miséricorde, nous serons perdants.",
            "سورة الأعراف: 23", 1
        ),
        DhikrItem(
            "q6", DhikrCategory.QURAN_DUAS, "دعاء زيادة العلم",
            "رَّبِّ زِدْنِي عِلْمًا",
            "My Lord, increase me in knowledge.",
            "Ô mon Seigneur, accrois mes connaissances!",
            "سورة طه: 114", 3
        ),
        DhikrItem(
            "q7", DhikrCategory.QURAN_DUAS, "دعاء إقامة الصلاة للذرية",
            "رَبِّ اجْعَلْنِي مُقِيمَ الصَّلَاةِ وَمِن ذُرِّيَّتِي ۚ رَبَّنَا وَتَقَبَّلْ دُعَاءِ",
            "My Lord, make me an establisher of prayer, and from my descendants. Our Lord, and accept my supplication.",
            "Ô mon Seigneur! Fais que j'accomplisse assidûment la prière ainsi qu'une partie de ma descendance; exauce ma prière!",
            "سورة إبراهيم: 40", 1
        ),
        DhikrItem(
            "q8", DhikrCategory.QURAN_DUAS, "دعاء الصبر وحسن الخاتمة",
            "رَبَّنَا أَفْرِغْ عَلَيْنَا صَبْرًا وَتَوَفَّنَا مُسْلِمِينَ",
            "Our Lord, pour upon us patience and let us die as Muslims [in submission to You].",
            "Ô notre Seigneur! Déverse sur nous l'endurance et fais nous mourir entièrement soumis.",
            "سورة الأعراف: 126", 1
        ),
        DhikrItem(
            "q9", DhikrCategory.QURAN_DUAS, "دعاء التوكل والإنابة",
            "رَّبَّنَا عَلَيْكَ تَوَكَّلْنَا وَإِلَيْكَ أَنَبْنَا وَإِلَيْكَ الْمَصِيرُ",
            "Our Lord, upon You we have relied, and to You we have returned, and to You is the destination.",
            "Seigneur, c'est en Toi que nous mettons notre confiance et c'est vers Toi que nous revenons repentants.",
            "سورة الممتحنة: 4", 1
        ),

        // ==================== SUNNAH DUAS ====================
        DhikrItem(
            "su1", DhikrCategory.SUNNAH_DUAS, "دعاء العافية في الدنيا والآخرة",
            "اللَّهُمَّ إِنِّي أَسْأَلُكَ الْعَفْوَ وَالْعَافِيَةَ فِي الدُّنْيَا وَالْآخِرَةِ، اللَّهُمَّ إِنِّي أَسْأَلُكَ الْعَفْوَ وَالْعَافِيَةَ فِي دِينِي وَدُنْيَايَ وَأَهْلِي وَمَالِي، اللَّهُمَّ اسْتُرْ عَوْرَاتِي وَآمِنْ رَوْعَاتِي",
            "O Allah, I ask You for pardon and well-being in this life and the next, in my religion, my worldly affairs, my family, and my wealth.",
            "Ô Allah, je Te demande le pardon et la préservation ici-bas et dans l'au-delà, dans ma religion, ma vie, ma famille et mes biens.",
            "سنن أبي داود وابن ماجه", 1
        ),
        DhikrItem(
            "su2", DhikrCategory.SUNNAH_DUAS, "دعاء الهم والحزن والدين",
            "اللَّهُمَّ إِنِّي أَعُوذُ بِكَ مِنَ الْهَمِّ وَالْحَزَنِ، وَالْعَجْزِ وَالْكَسَلِ، وَالْبُخْلِ وَالْجُبْنِ، وَضَلَعِ الدَّيْنِ وَغَلَبَةِ الرِّجَالِ",
            "O Allah, I seek refuge in You from anxiety and sorrow, weakness and laziness, miserliness and cowardice, the burden of debts and oppression.",
            "Ô Allah, je cherche protection auprès de Toi contre les soucis et la tristesse, l'incapacité, la paresse et le poids des dettes.",
            "صحيح البخاري", 1
        ),
        DhikrItem(
            "su3", DhikrCategory.SUNNAH_DUAS, "دعاء ثبات القلب على الدين",
            "يَا مُقَلِّبَ الْقُلُوبِ ثَبِّتْ قَلْبِي عَلَى دِينِكَ",
            "O Turner of hearts, keep my heart firm upon Your religion.",
            "Ô Celui qui retourne les cœurs, affermis mon cœur sur Ta religion.",
            "سنن الترمذي (كان أكثر دعاء النبي ﷺ)", 3
        ),
        DhikrItem(
            "su4", DhikrCategory.SUNNAH_DUAS, "دعاء الهدى والتقى والعفاف والغنى",
            "اللَّهُمَّ إِنِّي أَسْأَلُكَ الْهُدَى وَالتُّقَى وَالْعَفَافَ وَالْغِنَى",
            "O Allah, I ask You for guidance, piety, chastity, and self-sufficiency.",
            "Ô Allah, je Te demande la guidée, la piété, la pudeur et la suffisance.",
            "صحيح مسلم", 1
        ),
        DhikrItem(
            "su5", DhikrCategory.SUNNAH_DUAS, "دعاء صلاح الدين والدنيا والآخرة",
            "اللَّهُمَّ أَصْلِحْ لِي دِينِي الَّذِي هُوَ عِصْمَةُ أَمْرِي، وَأَصْلِحْ لِي دُنْيَايَ الَّتِي فِيهَا مَعَاشِي، وَأَصْلِحْ لِي آخِرَتِي الَّتِي فِيهَا مَعَادِي، وَاجْعَلِ الْحَيَاةَ زِيَادَةً لِي فِي كُلِّ خَيْرٍ",
            "O Allah, rectify my religion which is the safeguard of my affairs, my worldly life, and my Hereafter, and make life an increase in every good.",
            "Ô Allah, réforme ma religion, ma vie d'ici-bas et mon au-delà, et fais de ma vie un accroissement en tout bien.",
            "صحيح مسلم", 1
        ),
        DhikrItem(
            "su6", DhikrCategory.SUNNAH_DUAS, "دعاء صلاة الاستخارة",
            "اللَّهُمَّ إِنِّي أَسْتَخِيرُكَ بِعِلْمِكَ، وَأَسْتَقْدِرُكَ بِقُدْرَتِكَ، وَأَسْأَلُكَ مِنْ فَضْلِكَ الْعَظِيمِ، فَإِنَّكَ تَقْدِرُ وَلَا أَقْدِرُ، وَتَعْلَمُ وَلَا أَعْلَمُ، وَأَنْتَ عَلَّامُ الْغُيُوبِ، اللَّهُمَّ إِنْ كُنْتَ تَعْلَمُ أَنَّ هَٰذَا الْأَمْرَ خَيْرٌ لِي فِي دِينِي وَمَعَاشِي وَعَاقِبَةِ أَمْرِي فَاقْدُرْهُ لِي وَيَسِّرْهُ لِي ثُمَّ بَارِكْ لِي فِيهِ، وَإِنْ كُنْتَ تَعْلَمُ أَنَّ هَٰذَا الْأَمْرَ شَرٌّ لِي فَاصْرِفْهُ عَنِّي وَاصْرِفْنِي عَنْهُ وَاقْدُرْ لِيَ الْخَيْرَ حَيْثُ كَانَ ثُمَّ أَرْضِنِي بِهِ",
            "O Allah, I seek Your counsel by Your knowledge and Your strength by Your power; if this matter is good for my religion, livelihood, and outcome, decree and bless it for me.",
            "Ô Allah, je Te consulte par Ta science et implore Ton pouvoir; si cette affaire est un bien pour moi, facilite-la et bénis-la.",
            "صحيح البخاري", 1
        ),
        DhikrItem(
            "su7", DhikrCategory.SUNNAH_DUAS, "دعاء جوامع الخير",
            "اللَّهُمَّ إِنِّي أَسْأَلُكَ مِنَ الْخَيْرِ كُلِّهِ عَاجِلِهِ وَآجِلِهِ مَا عَلِمْتُ مِنْهُ وَمَا لَمْ أَعْلَمْ، وَأَعُوذُ بِكَ مِنَ الشَّرِّ كُلِّهِ عَاجِلِهِ وَآجِلِهِ مَا عَلِمْتُ مِنْهُ وَمَا لَمْ أَعْلَمْ",
            "O Allah, I ask You for all good, sooner and later, what I know of it and what I do not know; and I seek refuge in You from all evil.",
            "Ô Allah, je Te demande tout le bien présent et futur, ce que j'en connais et ce que j'ignore, et je cherche refuge contre tout mal.",
            "سنن ابن ماجه وأحمد", 1
        ),

        // ==================== HEALING & RELIEF ====================
        DhikrItem(
            "hr1", DhikrCategory.HEALING_RELIEF, "دعاء الكرب العظيم",
            "لَا إِلَٰهَ إِلَّا اللَّهُ الْعَظِيمُ الْحَلِيمُ، لَا إِلَٰهَ إِلَّا اللَّهُ رَبُّ الْعَرْشِ الْعَظِيمِ، لَا إِلَٰهَ إِلَّا اللَّهُ رَبُّ السَّمَاوَاتِ وَرَبُّ الْأَرْضِ وَرَبُّ الْعَرْشِ الْكَرِيمِ",
            "There is no deity except Allah, the Magnificent, the Forbearing; Lord of the Great Throne; Lord of the heavens and the earth.",
            "Nulle divinité sauf Allah, l'Immense, le Longanime, Seigneur du Trône immense et des cieux et de la terre.",
            "متفق عليه (البخاري ومسلم)", 1
        ),
        DhikrItem(
            "hr2", DhikrCategory.HEALING_RELIEF, "دعاء شفاء المريض",
            "اللَّهُمَّ رَبَّ النَّاسِ أَذْهِبِ الْبَاسَ، اشْفِ وَأَنْتَ الشَّافِي، لَا شِفَاءَ إِلَّا شِفَاؤُكَ، شِفَاءً لَا يُغَادِرُ سَقَمًا",
            "O Allah, Lord of mankind, remove the affliction and heal, for You are the Healer; there is no healing except Your healing that leaves no illness behind.",
            "Ô Allah, Seigneur des hommes, éloigne le mal et guéris, Tu es le Guérisseur; point de guérison hors la Tienne.",
            "متفق عليه (البخاري ومسلم)", 3
        ),
        DhikrItem(
            "hr3", DhikrCategory.HEALING_RELIEF, "رقية الألم في الجسد",
            "ضع يدك على موضع الألم وقل: بِسْمِ اللَّهِ (ثَلَاثًا)، أَعُوذُ بِاللَّهِ وَقُدْرَتِهِ مِنْ شَرِّ مَا أَجِدُ وَأُحَاذِرُ (سَبْعَ مَرَّاتٍ)",
            "Place your hand where you feel pain and say Bismillah (3x), then: I seek refuge in Allah and His power from the evil of what I feel and fear (7x).",
            "Posez la main sur la douleur et dites Bismillah (3x), puis cherchez refuge en Allah et Sa puissance contre ce mal (7x).",
            "صحيح مسلم", 7
        ),
        DhikrItem(
            "hr4", DhikrCategory.HEALING_RELIEF, "دعاء تفريج الهم والحزن",
            "اللَّهُمَّ إِنِّي عَبْدُكَ وَابْنُ عَبْدِكَ وَابْنُ أَمَتِكَ، نَاصِيَتِي بِيَدِكَ، مَاضٍ فِيَّ حُكْمُكَ، عَدْلٌ فِيَّ قَضَاؤُكَ، أَسْأَلُكَ بِكُلِّ اسْمٍ هُوَ لَكَ... أَنْ تَجْعَلَ الْقُرْآنَ رَبِيعَ قَلْبِي، وَنُورَ صَدْرِي، وَجَلَاءَ حُزْنِي، وَذَهَابَ هَمِّي",
            "O Allah, make the Noble Quran the spring of my heart, the light of my chest, the banisher of my sadness, and the reliever of my distress.",
            "Ô Allah, fais du Coran le printemps de mon cœur, la lumière de ma poitrine et la dissipation de ma tristesse.",
            "مسند أحمد (صحيح)", 1
        ),
        DhikrItem(
            "hr5", DhikrCategory.HEALING_RELIEF, "دعاء تيسير الأمور الصعبة",
            "اللَّهُمَّ لَا سَهْلَ إِلَّا مَا جَعَلْتَهُ سَهْلًا، وَأَنْتَ تَجْعَلُ الْحَزْنَ إِذَا شِئْتَ سَهْلًا",
            "O Allah, nothing is easy except what You make easy, and You make the difficult easy if You will.",
            "Ô Allah, rien n'est facile sinon ce que Tu rends facile, et Tu rends aisée la difficulté si Tu le veux.",
            "صحيح ابن حبان", 1
        ),
        DhikrItem(
            "hr6", DhikrCategory.HEALING_RELIEF, "دعاء قضاء الدين وسعة الرزق",
            "اللَّهُمَّ اكْفِنِي بِحَلَالِكَ عَنْ حَرَامِكَ، وَأَغْنِنِي بِفَضْلِكَ عَمَّنْ سِوَاكَ",
            "O Allah, suffice me with what You have made lawful against what You have forbidden, and enrich me by Your bounty from needing anyone besides You.",
            "Ô Allah, suffis-moi par Ton licite contre Ton illicite et enrichis-moi par Ta grâce de tout autre que Toi.",
            "سنن الترمذي", 3
        ),

        // ==================== PARENTS & FAMILY ====================
        DhikrItem(
            "pf1", DhikrCategory.PARENTS_FAMILY, "دعاء الرحمة للوالدين",
            "رَّبِّ ارْحَمْهُمَا كَمَا رَبَّيَانِي صَغِيرًا",
            "My Lord, have mercy upon them [my parents] as they brought me up when I was small.",
            "Ô mon Seigneur, fais-leur miséricorde comme ils m'ont élevé tout petit.",
            "سورة الإسراء: 24", 3
        ),
        DhikrItem(
            "pf2", DhikrCategory.PARENTS_FAMILY, "دعاء المغفرة للوالدين وللمؤمنين",
            "رَبَّنَا اغْفِرْ لِي وَلِوَالِدَيَّ وَلِلْمُؤْمِنِينَ يَوْمَ يَقُومُ الْحِسَابُ",
            "Our Lord, forgive me and my parents and the believers the Day the account is established.",
            "Ô notre Seigneur! Pardonne-moi, ainsi qu'à mes père et mère et aux croyants, le Jour de la reddition des comptes.",
            "سورة إبراهيم: 41", 1
        ),
        DhikrItem(
            "pf3", DhikrCategory.PARENTS_FAMILY, "دعاء الأزواج والذرية الصالحة",
            "رَبَّنَا هَبْ لَنَا مِنْ أَزْوَاجِنَا وَذُرِّيَّاتِنَا قُرَّةَ أَعْيُنٍ وَاجْعَلْنَا لِلْمُتَّقِينَ إِمَامًا",
            "Our Lord, grant us from among our spouses and offspring comfort to our eyes and make us an example for the righteous.",
            "Seigneur, donne-nous, en nos épouses et nos descendants, la joie des yeux, et fais de nous un guide pour les pieux.",
            "سورة الفرقان: 74", 1
        ),
        DhikrItem(
            "pf4", DhikrCategory.PARENTS_FAMILY, "تحصين الأبناء والأهل",
            "أُعِيذُكُمَا بِكَلِمَاتِ اللَّهِ التَّامَّةِ، مِنْ كُلِّ شَيْطَانٍ وَهَامَّةٍ، وَمِنْ كُلِّ عَيْنٍ لَامَّةٍ",
            "I seek protection for you in the Perfect Words of Allah from every devil and harmful creature, and from every envious eye.",
            "Je vous place sous la protection des paroles parfaites d'Allah contre tout démon, toute bête nuisible et tout mauvais œil.",
            "صحيح البخاري", 3
        ),

        // ==================== RAIN & WEATHER DUAS ====================
        DhikrItem(
            "rw1", DhikrCategory.RAIN_WEATHER, "دعاء نزول المطر",
            "اللَّهُمَّ صَيِّبًا نَافِعًا",
            "O Allah, make it a beneficial, abundant rain.",
            "Ô Allah, fais que ce soit une pluie bénéfique.",
            "صحيح البخاري", 3
        ),
        DhikrItem(
            "rw2", DhikrCategory.RAIN_WEATHER, "الذكر بعد نزول المطر",
            "مُطِرْنَا بِفَضْلِ اللَّهِ وَرَحْمَتِهِ",
            "We have been given rain by the grace and mercy of Allah.",
            "Nous avons reçu la pluie par la grâce et la miséricorde d'Allah.",
            "متفق عليه (البخاري ومسلم)", 1
        ),
        DhikrItem(
            "rw3", DhikrCategory.RAIN_WEATHER, "دعاء سماع الرعد",
            "سُبْحَانَ الَّذِي يُسَبِّحُ الرَّعْدُ بِحَمْدِهِ وَالْمَلَائِكَةُ مِنْ خِيفَتِهِ",
            "Glory be to Him Whom the thunder glorifies with His praise, and the angels out of awe of Him.",
            "Gloire à Celui que le tonnerre glorifie par Sa louange, ainsi que les anges par crainte de Lui.",
            "موطأ مالك والأدب المفرد", 1
        ),
        DhikrItem(
            "rw4", DhikrCategory.RAIN_WEATHER, "دعاء هبوب الريح",
            "اللَّهُمَّ إِنِّي أَسْأَلُكَ خَيْرَهَا، وَخَيْرَ مَا فِيهَا، وَخَيْرَ مَا أُرْسِلَتْ بِهِ، وَأَعُوذُ بِكَ مِنْ شَرِّهَا، وَشَرِّ مَا فِيهَا، وَشَرِّ مَا أُرْسِلَتْ بِهِ",
            "O Allah, I ask You for its good, the good within it, and the good with which it was sent; and I seek refuge in You from its evil.",
            "Ô Allah, je Te demande le bien de ce vent et de ce qu'il apporte, et je cherche refuge contre son mal.",
            "صحيح مسلم", 1
        ),
        DhikrItem(
            "rw5", DhikrCategory.RAIN_WEATHER, "دعاء الاستسقاء وطلب الغيث",
            "اللَّهُمَّ أَغِثْنَا، اللَّهُمَّ أَغِثْنَا، اللَّهُمَّ أَغِثْنَا، اللَّهُمَّ اسْقِنَا غَيْثًا مُغِيثًا مَرِيئًا نَافِعًا غَيْرَ ضَارٍّ عَاجِلًا غَيْرَ آجِلٍ",
            "O Allah, send us rain; grant us a relieving, wholesome, beneficial, non-harmful rain soon without delay.",
            "Ô Allah, accorde-nous une pluie salvatrice, bienfaisante et abondante sans nuire.",
            "متفق عليه وسنن أبي داود", 1
        ),
        DhikrItem(
            "rw6", DhikrCategory.RAIN_WEATHER, "دعاء شدة المطر والسيول",
            "اللَّهُمَّ حَوَالَيْنَا وَلَا عَلَيْنَا، اللَّهُمَّ عَلَى الْآكَامِ وَالظِّرَابِ، وَبُطُونِ الْأَوْدِيَةِ، وَمَنَابِتِ الشَّجَرِ",
            "O Allah, around us and not upon us; O Allah, upon the hills, mountains, valleys, and where trees grow.",
            "Ô Allah, autour de nous et non sur nous; sur les collines, les vallées et les pâturages.",
            "صحيح البخاري", 1
        ),

        // ==================== RAMADAN & OCCASIONS ====================
        DhikrItem(
            "oc1", DhikrCategory.OCCASIONS, "دعاء الإفطار في رمضان",
            "ذَهَبَ الظَّمَأُ، وَابْتَلَّتِ الْعُرُوقُ، وَثَبَتَ الْأَجْرُ إِنْ شَاءَ اللَّهُ",
            "The thirst is gone, the veins are moistened, and the reward is confirmed, if Allah wills.",
            "La soif est dissipée, les veines sont abreuvées et la récompense demeure, s'il plaît à Allah.",
            "سنن أبي داود", 1
        ),
        DhikrItem(
            "oc2", DhikrCategory.OCCASIONS, "دعاء ليلة القدر",
            "اللَّهُمَّ إِنَّكَ عَفُوٌّ تُحِبُّ الْعَفْوَ فَاعْفُ عَنِّي",
            "O Allah, You are Pardoning and love to pardon, so pardon me.",
            "Ô Allah, Tu es certes Pardonneur et Tu aimes le pardon, alors pardonne-moi.",
            "سنن الترمذي وابن ماجه", 3
        ),
        DhikrItem(
            "oc3", DhikrCategory.OCCASIONS, "دعاء رؤية الهلال",
            "اللَّهُ أَكْبَرُ، اللَّهُمَّ أَهِلَّهُ عَلَيْنَا بِالْأَمْنِ وَالْإِيمَانِ، وَالسَّلَامَةِ وَالْإِسْلَامِ، وَالتَّوْفِيقِ لِمَا تُحِبُّ وَتَرْضَى، رَبُّنَا وَرَبُّكَ اللَّهُ",
            "Allah is the Greatest. O Allah, bring this crescent upon us with security, faith, peace, and Islam.",
            "Allah est le Plus Grand. Ô Allah, fais apparaître ce croissant de lune sur nous avec sécurité, foi, paix et Islam.",
            "سنن الترمذي والدارمي", 1
        ),
        DhikrItem(
            "oc4", DhikrCategory.OCCASIONS, "خير الدعاء يوم عرفة",
            "لَا إِلَٰهَ إِلَّا اللَّهُ وَحْدَهُ لَا شَرِيكَ لَهُ، لَهُ الْمُلْكُ وَلَهُ الْحَمْدُ وَهُوَ عَلَى كُلِّ شَيْءٍ قَدِيرٌ",
            "The best supplication is the supplication on the Day of Arafah: None has the right to be worshipped except Allah alone.",
            "La meilleure invocation est celle du jour d'Arafat : Nulle divinité sauf Allah, Seul sans associé.",
            "سنن الترمذي", 3
        ),
        DhikrItem(
            "oc5", DhikrCategory.OCCASIONS, "الصلاة الإبراهيمية يوم الجمعة",
            "اللَّهُمَّ صَلِّ عَلَى مُحَمَّدٍ وَعَلَى آلِ مُحَمَّدٍ كَمَا صَلَّيْتَ عَلَى إِبْرَاهِيمَ وَعَلَى آلِ إِبْرَاهِيمَ إِنَّكَ حَمِيدٌ مَجِيدٌ، اللَّهُمَّ بَارِكْ عَلَى مُحَمَّدٍ وَعَلَى آلِ مُحَمَّدٍ كَمَا بَارَكْتَ عَلَى إِبْرَاهِيمَ وَعَلَى آلِ إِبْرَاهِيمَ إِنَّكَ حَمِيدٌ مَجِيدٌ",
            "O Allah, send prayers and blessings upon Muhammad and his family as You sent upon Ibrahim and his family.",
            "Ô Allah, prie sur Muhammad et sa famille et bénis-les comme Tu l'as fait pour Ibrahim et sa famille.",
            "متفق عليه (البخاري ومسلم)", 10
        ),
        DhikrItem(
            "oc6", DhikrCategory.OCCASIONS, "الدعاء للمتوفى وزيارة القبور",
            "اللَّهُمَّ اغْفِرْ لَهُ وَارْحَمْهُ، وَعَافِهِ وَاعْفُ عَنْهُ، وَأَكْرِمْ نُزُلَهُ، وَوَسِّعْ مُدْخَلَهُ، وَنَقِّهِ مِنَ الْخَطَايَا كَمَا يُنَقَّى الثَّوْبُ الْأَبْيَضُ مِنَ الدَّنَسِ",
            "O Allah, forgive him, have mercy on him, pardon him, honor his abode, widen his grave, and cleanse him from sins.",
            "Ô Allah, pardonne-lui, fais-lui miséricorde, honore sa demeure et purifie-le de ses péchés.",
            "صحيح مسلم", 1
        )
    )
}
