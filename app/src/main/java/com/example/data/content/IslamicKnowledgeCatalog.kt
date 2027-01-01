package com.example.data.content

data class HadithItem(
    val number: Int,
    val titleAr: String,
    val titleEn: String,
    val arabicText: String,
    val narratorAr: String,
    val sourceAr: String,
    val gradeAr: String,
    val sharhAr: String,
    val summaryEn: String,
    val summaryFr: String,
    val category: String
)

data class AllahNameItem(
    val number: Int,
    val arabic: String,
    val transliteration: String,
    val meaningAr: String,
    val meaningEn: String,
    val meaningFr: String
)

data class LearningGuide(
    val id: String,
    val categoryAr: String,
    val titleAr: String,
    val titleEn: String,
    val titleFr: String,
    val stepsAr: List<String>,
    val stepsEn: List<String>,
    val referenceAr: String
)

data class FaithLesson(
    val id: String,
    val pillarBadgeAr: String,
    val titleAr: String,
    val titleEn: String,
    val titleFr: String,
    val ayahOrHadithAr: String,
    val ayahSourceAr: String,
    val pointsAr: List<String>,
    val pointsEn: List<String>,
    val reflectionAr: String,
    val reflectionEn: String
)

object IslamicKnowledgeCatalog {

    val nawawiHadiths: List<HadithItem> = listOf(
        HadithItem(
            1, "إنما الأعمال بالنيات", "Actions are by Intentions",
            "إِنَّمَا الْأَعْمَالُ بِالنِّيَّاتِ، وَإِنَّمَا لِكُلِّ امْرِئٍ مَا نَوَى، فَمَنْ كَانَتْ هِجْرَتُهُ إِلَى اللَّهِ وَرَسُولِهِ فَهِجْرَتُهُ إِلَى اللَّهِ وَرَسُولِهِ، وَمَنْ كَانَتْ هِجْرَتُهُ لِدُنْيَا يُصِيبُهَا أَوْ امْرَأَةٍ يَنْكِحُهَا فَهِجْرَتُهُ إِلَى مَا هَاجَرَ إِلَيْهِ.",
            "عمر بن الخطاب رضي الله عنه", "متفق عليه (البخاري ومسلم)", "صحيح",
            "أصل عظيم من أصول الإسلام؛ يبيّن أن قبول الأعمال وثوابها مرتبطان بإخلاص النية لله وحده.",
            "Deeds are judged strictly by their sincerity and intention before Allah.",
            "Les actes ne valent que par les intentions sincères envers Allah.",
            "الإيمان والنية"
        ),
        HadithItem(
            2, "مراتب الدين (حديث جبريل)", "Islam, Iman, and Ihsan",
            "الْإِسْلَامُ أَنْ تَشْهَدَ أَنْ لَا إِلَٰهَ إِلَّا اللَّهُ وَأَنَّ مُحَمَّدًا رَسُولُ اللَّهِ، وَتُقِيمَ الصَّلَاةَ، وَتُؤْتِيَ الزَّكَاةَ، وَتَصُومَ رَمَضَانَ، وَتَحُجَّ الْبَيْتَ إِنِ اسْتَطَعْتَ إِلَيْهِ سَبِيلًا... وَالْإِيمَانُ أَنْ تُؤْمِنَ بِاللَّهِ وَمَلَائِكَتِهِ وَكُتُبِهِ وَرُسُلِهِ وَالْيَوْمِ الْآخِرِ وَتُؤْمِنَ بِالْقَدَرِ خَيْرِهِ وَشَرِّهِ... وَالْإِحْسَانُ أَنْ تَعْبُدَ اللَّهَ كَأَنَّكَ تَرَاهُ، فَإِنْ لَمْ تَكُنْ تَرَاهُ فَإِنَّهُ يَرَاكَ.",
            "عمر بن الخطاب رضي الله عنه", "صحيح مسلم", "صحيح",
            "يجمع الحديث أركان الإسلام الخمسة وأركان الإيمان الستة وحقيقة الإحسان ومراقبة الله.",
            "Defines the five pillars of Islam, six articles of faith, and spiritual excellence (Ihsan).",
            "Définit les piliers de l'Islam, de la foi (Iman) et de l'excellence spirituelle (Ihsan).",
            "الإيمان والعقيدة"
        ),
        HadithItem(
            3, "بني الإسلام على خمس", "Islam is Built on Five Pillars",
            "بُنِيَ الْإِسْلَامُ عَلَى خَمْسٍ: شَهَادَةِ أَنْ لَا إِلَٰهَ إِلَّا اللَّهُ وَأَنَّ مُحَمَّدًا رَسُولُ اللَّهِ، وَإِقَامِ الصَّلَاةِ، وَإِيتَاءِ الزَّكَاةِ، وَالْحَجِّ، وَصَوْمِ رَمَضَانَ.",
            "عبد الله بن عمر رضي الله عنهما", "متفق عليه (البخاري ومسلم)", "صحيح",
            "بيان الدعائم الكبرى التي يقوم عليها بناء الإسلام الظاهر والتي بها تستقيم حياة المسلم.",
            "Islam stands upon five foundational pillars: testimony of faith, prayer, zakat, fasting, and pilgrimage.",
            "L'Islam repose sur cinq piliers : l'attestation de foi, la prière, la zakat, le jeûne et le pèlerinage.",
            "الإيمان والعقيدة"
        ),
        HadithItem(
            4, "حلاوة الإيمان", "The Sweetness of Faith",
            "ثَلَاثٌ مَنْ كُنَّ فِيهِ وَجَدَ حَلَاوَةَ الْإِيمَانِ: أَنْ يَكُونَ اللَّهُ وَرَسُولُهُ أَحَبَّ إِلَيْهِ مِمَّا سِوَاهُمَا، وَأَنْ يُحِبَّ الْمَرْءَ لَا يُحِبُّهُ إِلَّا لِلَّهِ، وَأَنْ يَكْرَهَ أَنْ يَعُودَ فِي الْكُفْرِ كَمَا يَكْرَهُ أَنْ يُقْذَفَ فِي النَّارِ.",
            "أنس بن مالك رضي الله عنه", "متفق عليه (البخاري ومسلم)", "صحيح",
            "للإيمان لذة وطمأنينة في القلب لا يذوقها إلا من قدم محبة الله ورسوله وأحب الصالحين لله.",
            "Three qualities bring the true sweetness of faith: loving Allah and His Messenger above all, loving others for Allah's sake, and hating disbelief.",
            "Trois qualités font goûter la douceur de la foi : aimer Allah et Son Messager par-dessus tout, aimer pour Allah et détester la mécréance.",
            "الإيمان والعقيدة"
        ),
        HadithItem(
            5, "الحلال بيّن والحرام بيّن", "The Lawful and the Unlawful",
            "إِنَّ الْحَلَالَ بَيِّنٌ وَإِنَّ الْحَرَامَ بَيِّنٌ، وَبَيْنَهُمَا مُشْتَبِهَاتٌ لَا يَعْلَمُهُنَّ كَثِيرٌ مِنَ النَّاسِ، فَمَنِ اتَّقَى الشُّبُهَاتِ اسْتَبْرَأَ لِدِينِهِ وَعِرْضِهِ... أَلَا وَإِنَّ فِي الْجَسَدِ مُضْغَةً إِذَا صَلَحَتْ صَلَحَ الْجَسَدُ كُلُّهُ وَإِذَا فَسَدَتْ فَسَدَ الْجَسَدُ كُلُّهُ أَلَا وَهِيَ الْقَلْبُ.",
            "النعمان بن بشير رضي الله عنهما", "متفق عليه (البخاري ومسلم)", "صحيح",
            "يرشد المسلم إلى الورع واجتناب الشبهات، ويؤكد أن صلاح الجوارح ثمرة لصلاح القلب ونقائه.",
            "Avoiding doubtful matters protects one's religion and honor, and righteousness begins with a sound heart.",
            "Éviter les choses douteuses protège la foi et l'honneur; la droiture commence par la pureté du cœur.",
            "الفقه والورع"
        ),
        HadithItem(
            6, "الدين النصيحة", "Religion is Sincere Advice",
            "الدِّينُ النَّصِيحَةُ. قُلْنَا: لِمَنْ؟ قَالَ: لِلَّهِ، وَلِكِتَابِهِ، وَلِرَسُولِهِ، وَلِأَئِمَّةِ الْمُسْلِمِينَ وَعَامَّتِهِمْ.",
            "تميم الداري رضي الله عنه", "صحيح مسلم", "صحيح",
            "النصيحة هي إرادة الخير وإخلاص القصد في علاقة المسلم بربه وبالمجتمع.",
            "Sincerity and wishing good for Allah's book, His Messenger, and all people.",
            "La religion est le bon conseil sincère envers Allah, Son Livre et la communauté.",
            "الأخلاق والمعاملات"
        ),
        HadithItem(
            7, "المسلم من سلم المسلمون من لسانه ويده", "The True Muslim",
            "الْمُسْلِمُ مَنْ سَلِمَ الْمُسْلِمُونَ مِنْ لِسَانِهِ وَيَدِهِ، وَالْمُهَاجِرُ مَنْ هَجَرَ مَا نَهَى اللَّهُ عَنْهُ.",
            "عبد الله بن عمرو رضي الله عنهما", "صحيح البخاري", "صحيح",
            "من أعظم علامات كمال الإسلام كف الأذى بالقول والفعل وهجر المعاصي والذنوب.",
            "A true Muslim is one from whose tongue and hand people are safe, and true migration is abandoning what Allah forbade.",
            "Le vrai musulman est celui dont la langue et les mains ne nuisent à personne.",
            "الأخلاق والمعاملات"
        ),
        HadithItem(
            8, "من حسن إسلام المرء", "Leaving What Does Not Concern One",
            "مِنْ حُسْنِ إِسْلَامِ الْمَرْءِ تَرْكُهُ مَا لَا يَعْنِيهِ.",
            "أبو هريرة رضي الله عنه", "سنن الترمذي وابن ماجه", "حسن صحيح",
            "حفظ الوقت واللسان عن الفضول والاشتغال بما ينفع في الدين والدنيا.",
            "Part of perfecting one's Islam is leaving aside what does not concern them.",
            "Parmi la perfection de l'Islam d'une personne figure le fait de délaisser ce qui ne la concerne pas.",
            "الأخلاق والآداب"
        ),
        HadithItem(
            9, "الأخوة الإيمانية", "Loving for One's Brother",
            "لَا يُؤْمِنُ أَحَدُكُمْ حَتَّى يُحِبَّ لِأَخِيهِ مَا يُحِبُّ لِنَفْسِهِ.",
            "أنس بن مالك رضي الله عنه", "متفق عليه (البخاري ومسلم)", "صحيح",
            "كمال الإيمان يثمر سلامة الصدر ومحبة الخير للناس والبعد عن الحسد والأنانية.",
            "True faith means desiring for your fellow believer the good you desire for yourself.",
            "Nul n'a la foi complète tant qu'il n'aime pas pour son frère ce qu'il aime pour lui-même.",
            "الأخلاق والمعاملات"
        ),
        HadithItem(
            10, "آداب اللسان والجوار", "Good Speech and Generosity",
            "مَنْ كَانَ يُؤْمِنُ بِاللَّهِ وَالْيَوْمِ الْآخِرِ فَلْيَقُلْ خَيْرًا أَوْ لِيَصْمُتْ، وَمَنْ كَانَ يُؤْمِنُ بِاللَّهِ وَالْيَوْمِ الْآخِرِ فَلْيُكْرِمْ جَارَهُ، وَمَنْ كَانَ يُؤْمِنُ بِاللَّهِ وَالْيَوْمِ الْآخِرِ فَلْيُكْرِمْ ضَيْفَهُ.",
            "أبو هريرة رضي الله عنه", "متفق عليه (البخاري ومسلم)", "صحيح",
            "يربط النبي ﷺ بين صدق الإيمان وحفظ اللسان وإكرام الجار والضيف.",
            "Speak good or remain silent, honor your neighbor, and be generous to your guest.",
            "Dis du bien ou tais-toi, honore ton voisin et sois généreux envers ton invité.",
            "الأخلاق والآداب"
        ),
        HadithItem(
            11, "لا تغضب", "Do Not Become Angry",
            "أَنَّ رَجُلًا قَالَ لِلنَّبِيِّ ﷺ: أَوْصِنِي. قَالَ: لَا تَغْضَبْ. فَرَدَّدَ مِرَارًا، قَالَ: لَا تَغْضَبْ.",
            "أبو هريرة رضي الله عنه", "صحيح البخاري", "صحيح",
            "ضبط النفس عند الغضب يقي الإنسان من الظلم والندم ويحفظ المودة بين الناس.",
            "Restraining anger protects relationships, justice, and inner serenity.",
            "Maîtriser sa colère préserve la sagesse, la justice et la sérénité.",
            "تزكية النفس"
        ),
        HadithItem(
            12, "التقوى وحسن الخلق", "Taqwa and Good Character",
            "اتَّقِ اللَّهَ حَيْثُمَا كُنْتَ، وَأَتْبِعِ السَّيِّئَةَ الْحَسَنَةَ تَمْحُهَا، وَخَالِقِ النَّاسَ بِخُلُقٍ حَسَنٍ.",
            "أبو ذر ومعاذ بن جبل رضي الله عنهما", "سنن الترمذي", "حسن صحيح",
            "وصية جامعة لحق الله بالتقوى وحق النفس بالتوبة وحق الناس بحسن الخلق.",
            "Be mindful of Allah wherever you are, follow a bad deed with a good one, and treat people kindly.",
            "Crains Allah où que tu sois, fais suivre une mauvaise action d'une bonne et comporte-toi avec bonté.",
            "التقوى والأخلاق"
        ),
        HadithItem(
            13, "احفظ الله يحفظك", "Be Mindful of Allah",
            "يَا غُلَامُ إِنِّي أُعَلِّمُكَ كَلِمَاتٍ: احْفَظِ اللَّهَ يَحْفَظْكَ، احْفَظِ اللَّهَ تَجِدْهُ تُجَاهَكَ، إِذَا سَأَلْتَ فَاسْأَلِ اللَّهَ، وَإِذَا اسْتَعَنْتَ فَاسْتَعِنْ بِاللَّهِ.",
            "عبد الله بن عباس رضي الله عنهما", "سنن الترمذي", "حسن صحيح",
            "يرسخ التوكل الكامل على الله والاستعانة به وحفظ حدوده وأوامره.",
            "Guard Allah's commands and He will guard you; rely solely upon Him in all affairs.",
            "Préserve les commandements d'Allah et Il te préservera; place ta confiance en Lui seul.",
            "الإيمان والعقيدة"
        ),
        HadithItem(
            14, "الاستقامة على الإيمان", "Say I Believe in Allah and Be Steadfast",
            "قُلْتُ: يَا رَسُولَ اللَّهِ، قُلْ لِي فِي الْإِسْلَامِ قَوْلًا لَا أَسْأَلُ عَنْهُ أَحَدًا بَعْدَكَ. قَالَ: قُلْ آمَنْتُ بِاللَّهِ ثُمَّ اسْتَقِمْ.",
            "سفيان بن عبد الله الثقفي رضي الله عنه", "صحيح مسلم", "صحيح",
            "جماع الدين كله في كلمتين: تجديد الإيمان بالقلب والاستقامة على طاعة الله بالعمل.",
            "The essence of Islam summarized: affirm faith in Allah sincerely and remain steadfast upon it.",
            "L'essence de l'Islam : affirme ta foi en Allah puis demeure droit et constant.",
            "الإيمان والعقيدة"
        ),
        HadithItem(
            15, "الطهور شطر الإيمان", "Purity is Half of Faith",
            "الطُّهُورُ شَطْرُ الْإِيمَانِ، وَالْحَمْدُ لِلَّهِ تَمْلَأُ الْمِيزَانَ، وَسُبْحَانَ اللَّهِ وَالْحَمْدُ لِلَّهِ تَمْلَآَنِ مَا بَيْنَ السَّمَاءِ وَالْأَرْضِ، وَالصَّلَاةُ نُورٌ، وَالصَّدَقَةُ بُرْهَانٌ، وَالصَّبْرُ ضِيَاءٌ، وَالْقُرْآنُ حُجَّةٌ لَكَ أَوْ عَلَيْكَ.",
            "أبو مالك الأشعري رضي الله عنه", "صحيح مسلم", "صحيح",
            "بيان فضل الطهارة والذكر والصلاة والصدقة والصبر وتلاوة القرآن.",
            "Highlights the light of prayer, the proof of charity, the radiance of patience, and the weight of dhikr.",
            "Souligne la lumière de la prière, la preuve de l'aumône, l'éclat de la patience et la valeur du dhikr.",
            "العبادات والذكر"
        ),
        HadithItem(
            16, "أحب الأعمال إلى الله أدومها", "Most Beloved Deeds to Allah",
            "أَحَبُّ الْأَعْمَالِ إِلَى اللَّهِ تَعَالَى أَدْوَمُهَا وَإِنْ قَلَّ.",
            "عائشة رضي الله عنها", "متفق عليه (البخاري ومسلم)", "صحيح",
            "الاستمرارية في الطاعة والورد اليومي القليل خير من الإجهاد المؤقت ثم الانقطاع.",
            "The most beloved deeds to Allah are those done consistently, even if small.",
            "Les œuvres les plus aimées d'Allah sont les plus régulières, même si elles sont peu nombreuses.",
            "العبادات والذكر"
        ),
        HadithItem(
            17, "عجباً لأمر المؤمن", "Wondrous is the Affair of the Believer",
            "عَجَبًا لِأَمْرِ الْمُؤْمِنِ إِنَّ أَمْرَهُ كُلَّهُ خَيْرٌ، وَلَيْسَ ذَاكَ لِأَحَدٍ إِلَّا لِلْمُؤْمِنِ: إِنْ أَصَابَتْهُ سَرَّاءُ شَكَرَ فَكَانَ خَيْرًا لَهُ، وَإِنْ أَصَابَتْهُ ضَرَّاءُ صَبَرَ فَكَانَ خَيْرًا لَهُ.",
            "صهيب الرومي رضي الله عنه", "صحيح مسلم", "صحيح",
            "المؤمن رابح في كل أحواله؛ يرتقي بالشكر في الرخاء، ويُؤجر بالصبر والرضا في الشدة.",
            "Every condition of a believer is good: gratitude in ease and patience in hardship.",
            "Toute situation du croyant est un bien : reconnaissance dans l'aisance et patience dans l'épreuve.",
            "الإيمان والعقيدة"
        ),
        HadithItem(
            18, "كلمتان خفيفتان على اللسان", "Two Light Words Heavy on the Scale",
            "كَلِمَتَانِ خَفِيفَتَانِ عَلَى اللِّسَانِ، ثَقِيلَتَانِ فِي الْمِيزَانِ، حَبِيبَتَانِ إِلَى الرَّحْمَٰنِ: سُبْحَانَ اللَّهِ وَبِحَمْدِهِ، سُبْحَانَ اللَّهِ الْعَظِيمِ.",
            "أبو هريرة رضي الله عنه", "متفق عليه (البخاري ومسلم)", "صحيح",
            "فضل الذكر اليسير وعظم ثوابه ومحبته عند الله الرحمن.",
            "Two phrases easy on the tongue yet heavy on the scales and beloved to the Most Merciful.",
            "Deux paroles légères sur la langue, lourdes dans la balance et aimées du Tout Miséricordieux.",
            "العبادات والذكر"
        ),
        HadithItem(
            19, "خيركم من تعلم القرآن وعلمه", "The Best Among You Learn & Teach Quran",
            "خَيْرُكُمْ مَنْ تَعَلَّمَ الْقُرْآنَ وَعَلَّمَهُ.",
            "عثمان بن عفان رضي الله عنه", "صحيح البخاري", "صحيح",
            "أشرف العلوم وأرفعها قدراً تعلم كتاب الله تلاوة وفهماً وعملاً وتعليمه للناس.",
            "The best of people are those who learn the Noble Quran and teach it to others.",
            "Les meilleurs d'entre vous sont ceux qui apprennent le Coran et l'enseignent.",
            "العلم والقرآن"
        ),
        HadithItem(
            20, "الراحمون يرحمهم الرحمن", "The Merciful Receive Allah's Mercy",
            "الرَّاحِمُونَ يَرْحَمُهُمُ الرَّحْمَٰنُ، ارْحَمُوا مَنْ فِي الْأَرْضِ يَرْحَمْكُمْ مَنْ فِي السَّمَاءِ.",
            "عبد الله بن عمرو رضي الله عنهما", "سنن أبي داود والترمذي", "صحيح",
            "الرحمة بالناس والضعفاء والحيوان سبب عظيم لاستجلاب رحمة الله ولطفه.",
            "Show mercy to those on earth, and the One above the heavens will show mercy to you.",
            "Faites miséricorde à ceux qui sont sur terre, et Celui qui est au ciel vous fera miséricorde.",
            "الأخلاق والمعاملات"
        ),
        HadithItem(
            21, "يسّروا ولا تعسّروا", "Make Things Easy and Give Glad Tidings",
            "يَسِّرُوا وَلَا تُعَسِّرُوا، وَبَشِّرُوا وَلَا تُنَفِّرُوا.",
            "أنس بن مالك رضي الله عنه", "متفق عليه (البخاري ومسلم)", "صحيح",
            "منهج الإسلام في الدعوة والتربية يقوم على التيسير والرفق وبث الأمل والرحمة.",
            "Facilitate matters rather than making them hard, and give glad tidings rather than driving people away.",
            "Facilitez et ne rendez pas les choses difficiles, annoncez la bonne nouvelle et ne faites pas fuir.",
            "الأخلاق والآداب"
        ),
        HadithItem(
            22, "المؤمن القوي خير وأحب إلى الله", "The Strong Believer",
            "الْمُؤْمِنُ الْقَوِيُّ خَيْرٌ وَأَحَبُّ إِلَى اللَّهِ مِنَ الْمُؤْمِنِ الضَّعِيفِ، وَفِي كُلٍّ خَيْرٌ، احْرِصْ عَلَى مَا يَنْفَعُكَ، وَاسْتَعِنْ بِاللَّهِ وَلَا تَعْجَزْ.",
            "أبو هريرة رضي الله عنه", "صحيح مسلم", "صحيح",
            "القوة في الإيمان والعزيمة والعمل النافع مع الاستعانة بالله وترك العجز والندم.",
            "Be eager for what benefits you, seek Allah's help, and never give in to helplessness.",
            "Veille à ce qui t'est utile, demande l'aide d'Allah et ne faiblis jamais.",
            "تزكية النفس"
        ),
        HadithItem(
            23, "إن الله لا ينظر إلى صوركم", "Allah Looks at Your Hearts & Deeds",
            "إِنَّ اللَّهَ لَا يَنْظُرُ إِلَى صُوَرِكُمْ وَأَمْوَالِكُمْ، وَلَكِنْ يَنْظُرُ إِلَى قُلُوبِكُمْ وَأَعْمَالِكُمْ.",
            "أبو هريرة رضي الله عنه", "صحيح مسلم", "صحيح",
            "ميزان الكرامة عند الله هو الإخلاص والتقوى وصلاح القلب والعمل، لا المظاهر والأموال.",
            "Allah does not judge by appearance or wealth, but by the sincerity of hearts and righteousness of deeds.",
            "Allah ne regarde ni vos apparences ni vos biens, mais Il regarde vos cœurs et vos œuvres.",
            "تزكية النفس"
        ),
        HadithItem(
            24, "البر حسن الخلق", "Righteousness is Good Character",
            "الْبِرُّ حُسْنُ الْخُلُقِ، وَالْإِثْمُ مَا حَاكَ فِي صَدْرِكَ وَكَرِهْتَ أَنْ يَطَّلِعَ عَلَيْهِ النَّاسُ.",
            "النواس بن سمعان رضي الله عنه", "صحيح مسلم", "صحيح",
            "حسن الخلق هو جماع البر، والفطرة السليمة تستشعر الإثم وتنفر منه.",
            "Righteousness is noble character, and sin is what wavers in your chest and you hate for people to see.",
            "La piété est le bon comportement, et le péché est ce qui trouble ta conscience.",
            "الأخلاق والمعاملات"
        ),
        HadithItem(
            25, "تبسمك في وجه أخيك صدقة", "Smiling is Charity",
            "تَبَسُّمُكَ فِي وَجْهِ أَخِيكَ لَكَ صَدَقَةٌ، وَأَمْرُكَ بِالْمَعْرُوفِ وَنَهْيُكَ عَنِ الْمُنْكَرِ صَدَقَةٌ، وَإِرْشَادُكَ الرَّجُلَ فِي أَرْضِ الضَّلَالِ لَكَ صَدَقَةٌ، وَإِمَاطَتُكَ الْأَذَى عَنِ الطَّرِيقِ لَكَ صَدَقَةٌ.",
            "أبو ذر الغفاري رضي الله عنه", "سنن الترمذي", "صحيح",
            "أبواب الصدقة والإحسان واسعة لا تقتصر على المال، بل تشمل البسمة والكلمة الطيبة والنفع العام.",
            "Charity extends beyond wealth to a warm smile, guiding the lost, and removing harm from the road.",
            "L'aumône ne se limite pas à l'argent : un sourire, un bon conseil ou ôter un obstacle du chemin sont des aumônes.",
            "الأخلاق والمعاملات"
        ),
        HadithItem(
            26, "الدعاء هو العبادة", "Supplication is the Essence of Worship",
            "الدُّعَاءُ هُوَ الْعِبَادَةُ، ثُمَّ قَرَأَ: {وَقَالَ رَبُّكُمُ ادْعُونِي أَسْتَجِبْ لَكُمْ}.",
            "النعمان بن بشير رضي الله عنهما", "سنن أبي داود والترمذي", "صحيح",
            "الدعاء يظهر صدق الافتقار إلى الله والتوكل عليه، وهو من أعظم أسباب الإجابة والفرج.",
            "Supplication is the very heart of worship, expressing complete humility and trust in Allah.",
            "L'invocation est l'essence même de l'adoration et l'expression de la confiance en Allah.",
            "العبادات والذكر"
        ),
        HadithItem(
            27, "لا ضرر ولا ضرار", "Neither Harm Nor Reciprocate Harm",
            "لَا ضَرَرَ وَلَا ضِرَارَ.",
            "أبو سعيد الخدري رضي الله عنه", "سنن ابن ماجه والدارقطني", "حسن صحيح",
            "قاعدة فقهية كبرى تمنع إلحاق الأذى بالنفس أو بالآخرين في كل المعاملات.",
            "A foundational principle of Islamic jurisprudence forbidding causing or reciprocating harm.",
            "Principe fondamental interdisant de nuire à soi-même ou aux autres.",
            "الفقه والورع"
        ),
        HadithItem(
            28, "الصدقة لا تنقص مالاً", "Charity Never Decreases Wealth",
            "مَا نَقَصَتْ صَدَقَةٌ مِنْ مَالٍ، وَمَا زَادَ اللَّهُ عَبْدًا بِعَفْوٍ إِلَّا عِزًّا، وَمَا تَوَاضَعَ أَحَدٌ لِلَّهِ إِلَّا رَفَعَهُ اللَّهُ.",
            "أبو هريرة رضي الله عنه", "صحيح مسلم", "صحيح",
            "ثلاث سنن ربانية عظيمة: البركة في الصدقة، والعزة في العفو، والرفعة في التواضع.",
            "Charity never diminishes wealth, forgiving increases honor, and humility for Allah elevates a person.",
            "L'aumône ne diminue jamais un bien, le pardon accroît l'honneur et l'humilité élève le croyant.",
            "الأخلاق والمعاملات"
        ),
        HadithItem(
            29, "تفريج الكرب وطلب العلم", "Relieving Hardship & Seeking Knowledge",
            "مَنْ نَفَّسَ عَنْ مُؤْمِنٍ كُرْبَةً مِنْ كُرَبِ الدُّنْيَا نَفَّسَ اللَّهُ عَنْهُ كُرْبَةً مِنْ كُرَبِ يَوْمِ الْقِيَامَةِ، وَمَنْ يَسَّرَ عَلَى مُعْسِرٍ يَسَّرَ اللَّهُ عَلَيْهِ فِي الدُّنْيَا وَالْآخِرَةِ، وَمَنْ سَلَكَ طَرِيقًا يَلْتَمِسُ فِيهِ عِلْمًا سَهَّلَ اللَّهُ لَهُ بِهِ طَرِيقًا إِلَى الْجَنَّةِ.",
            "أبو هريرة رضي الله عنه", "صحيح مسلم", "صحيح",
            "الحث على قضاء حوائج الناس والتيسير عليهم وطلب العلم النافع والاجتماع على القرآن.",
            "Helping those in distress and walking the path of knowledge lead to Allah's mercy and Paradise.",
            "Soulager la détresse d'autrui et rechercher la science utile ouvrent le chemin vers le Paradis.",
            "العلم والقرآن"
        ),
        HadithItem(
            30, "إن الله يبسط يده بالتوبة", "Allah's Vast Mercy & Repentance",
            "إِنَّ اللَّهَ عَزَّ وَجَلَّ يَبْسُطُ يَدَهُ بِاللَّيْلِ لِيَتُوبَ مُسِيءُ النَّهَارِ، وَيَبْسُطُ يَدَهُ بِالنَّهَارِ لِيَتُوبَ مُسِيءُ اللَّيْلِ حَتَّى تَطْلُعَ الشَّمْسُ مِنْ مَغْرِبِهَا.",
            "أبو موسى الأشعري رضي الله عنه", "صحيح مسلم", "صحيح",
            "بشرى عظيمة بفتح باب التوبة ليلاً ونهاراً، فلا يقنط العبد من رحمة الله أبداً.",
            "Allah continually welcomes the repentance of His servants night and day; never despair of His mercy.",
            "Allah accueille le repentir de Ses serviteurs nuit et jour; ne désespérez jamais de Sa miséricorde.",
            "تزكية النفس"
        )
    )

    val faithPillarsAndTopics: List<FaithLesson> = listOf(
        FaithLesson(
            id = "faith_overview",
            pillarBadgeAr = "أساس العقيدة",
            titleAr = "حقيقة الإيمان وأركانه الستة",
            titleEn = "The Essence & Six Pillars of Faith (Iman)",
            titleFr = "L'essence et les six piliers de la Foi (Iman)",
            ayahOrHadithAr = "﴿آمَنَ الرَّسُولُ بِمَا أُنزِلَ إِلَيْهِ مِن رَّبِّهِ وَالْمُؤْمِنُونَ ۚ كُلٌّ آمَنَ بِاللَّهِ وَمَلَائِكَتِهِ وَكُتُبِهِ وَرُسُلِهِ﴾",
            ayahSourceAr = "سورة البقرة: 285",
            pointsAr = listOf(
                "• الإيمان هو تصديق جازم بالقلب، وإقرار باللسان، وعمل صادق بالجوارح؛ يزيد بالطاعة وينقص بالمعصية.",
                "• أركان الإيمان الستة: الإيمان بالله، وملائكته، وكتبه، ورسله، واليوم الآخر، والقدر خيره وشره.",
                "• يثمر الإيمان الصادق طمأنينة القلب، والشجاعة في الحق، والرضا بقضاء الله، وحسن الخلق مع الناس."
            ),
            pointsEn = listOf(
                "• Iman is firm conviction in the heart, affirmation on the tongue, and righteous action with the limbs.",
                "• The six articles of faith are belief in Allah, His angels, His books, His messengers, the Last Day, and Divine Decree.",
                "• True faith produces serenity, moral courage, gratitude, and compassion."
            ),
            reflectionAr = "جدّد إيمانك يومياً بذكر (لا إله إلا الله)، وتأمل آيات الله في نفسك وفي الكون من حولك.",
            reflectionEn = "Renew your faith daily through remembrance of Allah and reflection on His signs."
        ),
        FaithLesson(
            id = "faith_allah",
            pillarBadgeAr = "الركن الأول",
            titleAr = "الإيمان بالله وتوحيده",
            titleEn = "1. Belief in Allah & Tawhid",
            titleFr = "1. La foi en Allah et Son Unicité",
            ayahOrHadithAr = "﴿قُلْ هُوَ اللَّهُ أَحَدٌ ۝ اللَّهُ الصَّمَدُ ۝ لَمْ يَلِدْ وَلَمْ يُولَدْ ۝ وَلَمْ يَكُن لَّهُ كُفُوًا أَحَدٌ﴾",
            ayahSourceAr = "سورة الإخلاص: 1-4",
            pointsAr = listOf(
                "• توحيد الربوبية: الإقرار بأن الله وحده الخالق والرازق والمدبر للكون كله لا شريك له.",
                "• توحيد الألوهية: إفراد الله وحده بجميع العبادات من صلاة ودعاء وخوف ورجاء وتوكل واستعانة.",
                "• توحيد الأسماء والصفات: الإيمان بما سمى الله به نفسه ووصف به نفسه في كتابه وسنة نبيه ﷺ من غير تشبيه ولا تعطيل."
            ),
            pointsEn = listOf(
                "• Lordship (Rububiyyah): Allah alone is the Creator, Sustainer, and Sovereign of the universe.",
                "• Worship (Uluhiyyah): Directing all acts of worship—prayer, supplication, trust, and love—exclusively to Allah.",
                "• Beautiful Names & Attributes: Knowing and calling upon Allah by His sublime Names."
            ),
            reflectionAr = "ادعُ الله بأسمائه الحسنى المناسبة لحاجتك: يا رزاق ارزقني، يا شافي اشفني، يا هادي اهدني.",
            reflectionEn = "Call upon Allah using His Beautiful Names that match your need."
        ),
        FaithLesson(
            id = "faith_angels",
            pillarBadgeAr = "الركن الثاني",
            titleAr = "الإيمان بالملائكة الكرام",
            titleEn = "2. Belief in the Angels",
            titleFr = "2. La foi aux Anges",
            ayahOrHadithAr = "﴿لَّا يَعْصُونَ اللَّهَ مَا أَمَرَهُمْ وَيَفْعَلُونَ مَا يُؤْمَرُونَ﴾",
            ayahSourceAr = "سورة التحريم: 6",
            pointsAr = listOf(
                "• الملائكة مخلوقات نورانية كريمة خُلِقوا من نور، يعبدون الله ولا يعصونه أبداً.",
                "• من أشهرهم: جبريل عليه السلام (أمين الوحي)، وميكائيل (الموكل بالقطر والنبات)، وإسرافيل (الموكل بالنفخ في الصور)، وملك الموت.",
                "• ومنهم الكرام الكاتبون الذين يكتبون أعمال العباد، والملائكة الحفظة، وحملة العرش، والملائكة الذين يحضرون مجالس الذكر والقرآن."
            ),
            pointsEn = listOf(
                "• Angels are noble beings created from light who constantly worship and obey Allah.",
                "• Notable angels include Jibril (revelation), Mika'il (rain and sustenance), Israfil (the Trumpet), and the Angel of Death.",
                "• Noble scribes record our deeds, guardian angels protect us by Allah's command, and angels surround gatherings of dhikr."
            ),
            reflectionAr = "استشعر حضور الملائكة في صلاتك ومجالس ذكرك، واجعل لسانك عامراً بالكلمة الطيبة.",
            reflectionEn = "Be mindful of the noble recording angels by keeping your speech pure and filling your home with Quran."
        ),
        FaithLesson(
            id = "faith_books",
            pillarBadgeAr = "الركن الثالث",
            titleAr = "الإيمان بالكتب السماوية",
            titleEn = "3. Belief in the Revealed Books",
            titleFr = "3. La foi aux Livres Révélés",
            ayahOrHadithAr = "﴿إِنَّا نَحْنُ نَزَّلْنَا الذِّكْرَ وَإِنَّا لَهُ لَحَافِظُونَ﴾",
            ayahSourceAr = "سورة الحجر: 9",
            pointsAr = listOf(
                "• نؤمن بأن الله أنزل كتباً على رسله لهداية البشرية إلى الحق والتوحيد.",
                "• مما عُرِف منها: صحف إبراهيم وموسى، والتوراة على موسى، والزبور على داود، والإنجيل على عيسى عليهم السلام.",
                "• والقرآن الكريم هو كلام الله الخاتم والمهيمن على الكتب السابقة، المحفوظ من التحريف والتبديل إلى يوم القيامة."
            ),
            pointsEn = listOf(
                "• Allah revealed scriptures to guide humanity to truth and justice.",
                "• Known scriptures include the Scrolls of Ibrahim, Torah (Musa), Psalms (Dawud), Gospel (Isa), and the Final Revelation: the Noble Quran.",
                "• The Quran is preserved verbatim by Allah as the final guidance for all mankind."
            ),
            reflectionAr = "اجعل لك ورداً يومياً من القرآن تلاوةً وتدبراً وعملاً، فالقرآن ربيع القلوب ونور الصدور.",
            reflectionEn = "Dedicate a daily portion for reading and reflecting upon the Quran."
        ),
        FaithLesson(
            id = "faith_messengers",
            pillarBadgeAr = "الركن الرابع",
            titleAr = "الإيمان بالأنبياء والرسل",
            titleEn = "4. Belief in the Messengers",
            titleFr = "4. La foi aux Prophètes et Messagers",
            ayahOrHadithAr = "﴿وَلَقَدْ بَعَثْنَا فِي كُلِّ أُمَّةٍ رَّسُولًا أَنِ اعْبُدُوا اللَّهَ وَاجْتَنِبُوا الطَّاغُوتَ﴾",
            ayahSourceAr = "سورة النحل: 36",
            pointsAr = listOf(
                "• نؤمن بجميع الأنبياء والرسل دون تفريق، فهم صفوة الخلق المبلّغون لرسالة التوحيد.",
                "• أولو العزم من الرسل خمسة: نوح، وإبراهيم، وموسى، وعيسى، ومحمد عليهم الصلاة والسلام.",
                "• خاتم الأنبياء والمرسلين هو نبينا محمد ﷺ، أرسله الله رحمة للعالمين وقدوة حسنة في الأخلاق والعبادة."
            ),
            pointsEn = listOf(
                "• We believe in and respect all Prophets sent by Allah without distinction.",
                "• The five Messengers of Steadfast Resolve are Nuh, Ibrahim, Musa, Isa, and Muhammad (peace be upon them all).",
                "• Prophet Muhammad ﷺ is the final Messenger, sent as a mercy to all worlds."
            ),
            reflectionAr = "أكثر من الصلاة على النبي ﷺ واقتدِ بسنّته في الرحمة والصدق والأمانة وبر الأهل.",
            reflectionEn = "Send abundant salutations upon the Prophet ﷺ and embody his mercy and honesty."
        ),
        FaithLesson(
            id = "faith_last_day",
            pillarBadgeAr = "الركن الخامس",
            titleAr = "الإيمان باليوم الآخر",
            titleEn = "5. Belief in the Day of Judgment",
            titleFr = "5. La foi au Jour Dernier",
            ayahOrHadithAr = "﴿فَمَن يَعْمَلْ مِثْقَالَ ذَرَّةٍ خَيْرًا يَرَهُ ۝ وَمَن يَعْمَلْ مِثْقَالَ ذَرَّةٍ شَرًّا يَرَهُ﴾",
            ayahSourceAr = "سورة الزلزلة: 7-8",
            pointsAr = listOf(
                "• الإيمان بكل ما أخبر الله به ورسوله ﷺ مما يكون بعد الموت: حياة البرزخ، والبعث، والحشر، والحساب، والميزان، والصراط.",
                "• الإيمان بالجنة دار النعيم المقيم للمؤمنين الصالحين، وبالنار دار العدل والعقوبة.",
                "• تذكّر الآخرة يوقظ الضمير، ويمنع الظلم، ويشجع على المسارعة في الخيرات والصدقات."
            ),
            pointsEn = listOf(
                "• Encompasses life after death, resurrection, accountability, the Scales of justice, Paradise, and Hellfire.",
                "• Remembering the Hereafter nurtures accountability, prevents injustice, and inspires generosity and hope."
            ),
            reflectionAr = "حاسب نفسك قبل أن تُحاسب، ولا تحقرن من المعروف شيئاً ولو كان كلمة طيبة أو بسمة صادقة.",
            reflectionEn = "Reflect on your deeds each night and never belittle even the smallest act of kindness."
        ),
        FaithLesson(
            id = "faith_qadar",
            pillarBadgeAr = "الركن السادس",
            titleAr = "الإيمان بالقدر خيره وشره",
            titleEn = "6. Belief in Divine Decree (Al-Qadar)",
            titleFr = "6. La foi au Destin (Al-Qadar)",
            ayahOrHadithAr = "﴿إِنَّا كُلَّ شَيْءٍ خَلَقْنَاهُ بِقَدَرٍ﴾",
            ayahSourceAr = "سورة القمر: 49",
            pointsAr = listOf(
                "• مراتب القدر الأربع: علم الله الشامل بكل شيء، وكتابته في اللوح المحفوظ، ومشيئته النافذة، وخلقه لكل شيء.",
                "• الإيمان بالقدر لا يعني ترك العمل؛ بل الأخذ بالأسباب المشروعة مع التوكل الكامل على الله.",
                "• ثمرته: راحة البال، وزوال الجزع عند المصائب، والشكر والتواضع عند النعم."
            ),
            pointsEn = listOf(
                "• Four levels of Qadar: Allah's all-encompassing Knowledge, Writing in the Preserved Tablet, Sovereign Will, and Creation.",
                "• Belief in Qadar pairs striving and taking wise means with complete reliance (Tawakkul) on Allah.",
                "• Brings deep inner peace during trials and gratitude during blessings."
            ),
            reflectionAr = "اعمل بالأسباب بإتقان ثم فوض النتائج لله؛ فما أصابك لم يكن ليخطئك وما أخطأك لم يكن ليصيبك.",
            reflectionEn = "Take every wise step diligently, then entrust the outcome peacefully to Allah."
        ),
        FaithLesson(
            id = "faith_ihsan",
            pillarBadgeAr = "مقام الإحسان",
            titleAr = "الإحسان ومراقبة الله",
            titleEn = "Ihsan: Worshipping Allah with Presence",
            titleFr = "Al-Ihsan : L'excellence spirituelle",
            ayahOrHadithAr = "«الإِحْسَانُ أَنْ تَعْبُدَ اللَّهَ كَأَنَّكَ تَرَاهُ، فَإِنْ لَمْ تَكُنْ تَرَاهُ فَإِنَّهُ يَرَاكَ»",
            ayahSourceAr = "صحيح مسلم",
            pointsAr = listOf(
                "• الإحسان أعلى مراتب الدين؛ وهو إتقان العبادة والعمل مع استحضار نظر الله وقربه.",
                "• له درجتان: درجة المشاهدة (عبادة الشوق والمحبة)، ودرجة المراقبة (الحياء من الله في السر والعلن).",
                "• ويشمل الإحسان للوالدين والجيران والضعفاء وإتقان العمل اليومي."
            ),
            pointsEn = listOf(
                "• Ihsan is the highest station of faith: worshipping Allah as though you see Him, knowing He always sees you.",
                "• Extends beyond ritual worship into excellence in work, mercy toward creation, and honoring parents."
            ),
            reflectionAr = "اجعل لك خبيئة عمل صالح بينك وبين الله لا يعلمها أحد سواه؛ فهي أعظم ما يثبت الإيمان.",
            reflectionEn = "Keep a secret good deed known only to Allah to purify sincerity and strengthen your heart."
        ),
        FaithLesson(
            id = "faith_renewal",
            pillarBadgeAr = "تزكية الإيمان",
            titleAr = "أسباب زيادة الإيمان وتجديده",
            titleEn = "How to Strengthen & Renew Faith",
            titleFr = "Comment fortifier et renouveler sa foi",
            ayahOrHadithAr = "«إِنَّ الإِيمَانَ لَيَخْلَقُ فِي جَوْفِ أَحَدِكُمْ كَمَا يَخْلَقُ الثَّوْبُ، فَاسْأَلُوا اللَّهَ أَنْ يُجَدِّدَ الإِيمَانَ فِي قُلُوبِكُمْ»",
            ayahSourceAr = "المستدرك والطبراني (حسن)",
            pointsAr = listOf(
                "• تدبّر القرآن الكريم وتلاوته بتأنٍّ وخشوع.",
                "• المحافظة على الصلوات الخمس في أوقاتها وقيام الليل ولو بركعتين.",
                "• الإكثار من ذكر الله والاستغفار، ومصاحبة الصالحين، وتفريج كرب المحتاجين.",
                "• الدعاء الدائم: (يا مقلب القلوب ثبت قلبي على دينك، اللهم حبب إلينا الإيمان وزينه في قلوبنا)."
            ),
            pointsEn = listOf(
                "• Reflecting thoughtfully on the Noble Quran.",
                "• Guarding the five daily prayers on time and praying even two quiet rak'ahs at night.",
                "• Abundant remembrance of Allah, good company, charity, and praying for steadfastness."
            ),
            reflectionAr = "كلما شعرت بفتور في قلبك، اقرأ صفحة من القرآن بتمعن وادعُ الله بتجديد الإيمان في صدرك.",
            reflectionEn = "Whenever your heart feels distant, read a page of Quran slowly and ask Allah to renew your faith."
        ),
        FaithLesson(
            id = "faith_tawbah",
            pillarBadgeAr = "الرجاء والتوبة",
            titleAr = "التوبة النصوح وحسن الظن بالله",
            titleEn = "Sincere Repentance & Hope in Allah",
            titleFr = "Le Repentir sincère et l'Espoir en Allah",
            ayahOrHadithAr = "﴿قُلْ يَا عِبَادِيَ الَّذِينَ أَسْرَفُوا عَلَىٰ أَنفُسِهِمْ لَا تَقْنَطُوا مِن رَّحْمَةِ اللَّهِ ۚ إِنَّ اللَّهَ يَغْفِرُ الذُّنُوبَ جَمِيعًا﴾",
            ayahSourceAr = "سورة الزمر: 53",
            pointsAr = listOf(
                "• شروط التوبة النصوح: الإقلاع عن الذنب، والندم الصادق، والعزم على عدم العودة، ورد الحقوق لأصحابها إن تعلقت بمخلوق.",
                "• التائب من الذنب كمن لا ذنب له، والله يفرح بتوبة عبده ويبدل سيئاته حسنات.",
                "• الجمع بين الرجاء في رحمة الله والخوف من عقابه يحفظ توازن القلب واستقامته."
            ),
            pointsEn = listOf(
                "• Conditions of sincere repentance: ceasing the sin, feeling genuine remorse, resolving not to return, and restoring others' rights.",
                "• Allah rejoices in the repentance of His servant and transforms sincere turning back into forgiveness and peace."
            ),
            reflectionAr = "اختم يومك بسيد الاستغفار وركعتي توبة، واعلم أن رحمة الله أوسع من كل خطأ.",
            reflectionEn = "End every day with sincere istighfar, trusting that Allah's mercy encompasses everything."
        )
    )

    val allahNames: List<AllahNameItem> = listOf(
        AllahNameItem(1, "الرَّحْمَٰن", "Ar-Rahman", "ذو الرحمة الواسعة التي شملت جميع الخلائق", "The Entirely Merciful", "Le Tout Miséricordieux"),
        AllahNameItem(2, "الرَّحِيم", "Ar-Rahim", "الرحيم بعباده المؤمنين في الدنيا والآخرة", "The Especially Merciful", "Le Très Miséricordieux"),
        AllahNameItem(3, "الْمَلِك", "Al-Malik", "المالك المتصرف في الكون كله بلا منازع", "The Sovereign", "Le Souverain"),
        AllahNameItem(4, "الْقُدُّوس", "Al-Quddus", "المنزه عن كل نقص وعيب", "The Most Sacred", "Le Pur / Le Saint"),
        AllahNameItem(5, "السَّلَام", "As-Salam", "السالم من كل نقص والمانح للسلام والأمان", "The Source of Peace", "La Paix"),
        AllahNameItem(6, "الْمُؤْمِن", "Al-Mu'min", "المصدّق لرسله والمؤمّن لعباده من الخوف", "The Granter of Security", "Le Sécurisant"),
        AllahNameItem(7, "الْمُهَيْمِن", "Al-Muhaymin", "الرقيب الحافظ المطلع على كل شيء", "The Guardian", "Le Préservateur"),
        AllahNameItem(8, "الْعَزِيز", "Al-Aziz", "الغالب القوي الذي لا يُغلب", "The Almighty", "Le Tout-Puissant"),
        AllahNameItem(9, "الْجَبَّار", "Al-Jabbar", "العظيم القاهر الذي يجبر كسر الضعفاء", "The Compeller & Restorer", "Le Contraignant"),
        AllahNameItem(10, "الْمُتَكَبِّر", "Al-Mutakabbir", "المتعالي عن صفات الخلق صاحب العظمة", "The Supreme", "Le Superbe"),
        AllahNameItem(11, "الْخَالِق", "Al-Khaliq", "الموجد للأشياء من العدم على غير مثال سابق", "The Creator", "Le Créateur"),
        AllahNameItem(12, "الْبَارِئ", "Al-Bari'", "المبدع للخلق المميز بين صورهم", "The Evolver", "Le Producteur"),
        AllahNameItem(13, "الْمُصَوِّر", "Al-Musawwir", "المعطي لكل مخلوق صورته الخاصة", "The Fashioner", "Le Formateur"),
        AllahNameItem(14, "الْغَفَّار", "Al-Ghaffar", "كثير المغفرة والستر لذنوب عباده", "The Repeatedly Forgiving", "Le Grand Pardonneur"),
        AllahNameItem(15, "الْقَهَّار", "Al-Qahhar", "الغالب الذي خضعت له كل المخلوقات", "The Subduer", "Le Dominateur"),
        AllahNameItem(16, "الْوَهَّاب", "Al-Wahhab", "كثير العطاء والهبات بغير عوض", "The Bestower", "Le Très Généreux"),
        AllahNameItem(17, "الرَّزَّاق", "Ar-Razzaq", "المتكفل بأرزاق جميع المخلوقات", "The Provider", "Le Pourvoyeur"),
        AllahNameItem(18, "الْفَتَّاح", "Al-Fattah", "الذي يفتح أبواب الرحمة والرزق ويحكم بالحق", "The Opener", "L'Ouvreur"),
        AllahNameItem(19, "الْعَلِيم", "Al-Alim", "المحيط علمه بكل ظاهر وباطن", "The All-Knowing", "L'Omniscient"),
        AllahNameItem(20, "الْقَابِض", "Al-Qabid", "الممسك للرزق والأرواح بحكمته", "The Withholder", "Celui qui retient"),
        AllahNameItem(21, "الْبَاسِط", "Al-Basit", "الموسع للرزق والرحمة لمن يشاء", "The Extender", "Celui qui étend"),
        AllahNameItem(22, "الْخَافِض", "Al-Khafid", "الذي يخفض الجبارين بعدله", "The Abaser", "Celui qui abaisse"),
        AllahNameItem(23, "الرَّافِع", "Ar-Rafi'", "الذي يرفع أهل الإيمان والعلم", "The Exalter", "Celui qui élève"),
        AllahNameItem(24, "الْمُعِزّ", "Al-Mu'izz", "الواهب للعزة لمن أطاعه", "The Honorer", "Celui qui honore"),
        AllahNameItem(25, "الْمُذِلّ", "Al-Mudhill", "الذي يذل من طغى وتكبر", "The Humiliator", "Celui qui humilie"),
        AllahNameItem(26, "السَّمِيع", "As-Sami'", "الذي يسمع كل الأصوات والنجوى", "The All-Hearing", "L'Audient"),
        AllahNameItem(27, "الْبَصِير", "Al-Basir", "الذي يرى كل شيء مهما دقّ وخفي", "The All-Seeing", "Le Clairvoyant"),
        AllahNameItem(28, "الْحَكَم", "Al-Hakam", "الحاكم العدل الذي لا رادّ لحكمه", "The Judge", "L'Arbitre"),
        AllahNameItem(29, "الْعَدْل", "Al-Adl", "المنزه عن الظلم في قضائه وقدره", "The Utterly Just", "Le Juste"),
        AllahNameItem(30, "اللَّطِيف", "Al-Latif", "الرفيق بعباده المدبر لأمورهم بلطف خفي", "The Subtle One", "Le Subtil"),
        AllahNameItem(31, "الْخَبِير", "Al-Khabir", "العالم ببواطن الأمور وخفاياها", "The All-Aware", "Le Parfaitement Connaisseur"),
        AllahNameItem(32, "الْحَلِيم", "Al-Halim", "الذي لا يعاجل العصاة بالعقوبة مع قدرته", "The Forbearing", "Le Longanime"),
        AllahNameItem(33, "الْعَظِيم", "Al-Azim", "البالغ أقصى مراتب العظمة والجلال", "The Magnificent", "L'Immense"),
        AllahNameItem(34, "الْغَفُور", "Al-Ghafur", "الواسع المغفرة لمن تاب وأناب", "The Great Forgiver", "Le Pardonneur"),
        AllahNameItem(35, "الشَّكُور", "Ash-Shakur", "الذي يجازي على العمل القليل بالأجر العظيم", "The Appreciative", "Le Reconnaissant"),
        AllahNameItem(36, "الْعَلِيّ", "Al-Aliyy", "الرفيع الشأن العالي بذاته وصفاته", "The Most High", "Le Très-Haut"),
        AllahNameItem(37, "الْكَبِير", "Al-Kabir", "العظيم الذي كل شيء دونه صغير", "The Greatest", "Le Grand"),
        AllahNameItem(38, "الْحَفِيظ", "Al-Hafiz", "الحافظ للسماوات والأرض وعباده الصالحين", "The Preserver", "Le Gardien"),
        AllahNameItem(39, "الْمُقِيت", "Al-Muqit", "المتكفل بأقوات الخلائق والمقتدر عليهم", "The Sustainer", "Le Nourricier"),
        AllahNameItem(40, "الْحَسِيب", "Al-Hasib", "الكافي لعباده والمحاسب على أعمالهم", "The Reckoner", "Celui qui suffit"),
        AllahNameItem(41, "الْجَلِيل", "Al-Jalil", "المتصف بصفات الجلال والكمال", "The Majestic", "Le Majestueux"),
        AllahNameItem(42, "الْكَرِيم", "Al-Karim", "الجواد كثير الخير والعطاء", "The Generous", "Le Généreux"),
        AllahNameItem(43, "الرَّقِيب", "Ar-Raqib", "المطلع الذي لا يغيب عنه شيء", "The Watchful", "L'Observateur"),
        AllahNameItem(44, "الْمُجِيب", "Al-Mujib", "الذي يستجيب دعاء المضطرين والسائلين", "The Responsive", "Celui qui exauce"),
        AllahNameItem(45, "الْوَاسِع", "Al-Wasi'", "الذي وسع علمه ورحمته وفضله كل شيء", "The All-Encompassing", "L'Immense"),
        AllahNameItem(46, "الْحَكِيم", "Al-Hakim", "المتقن لأفعاله الواضع لكل شيء في موضعه", "The All-Wise", "Le Sage"),
        AllahNameItem(47, "الْوَدُود", "Al-Wadud", "المحب لعباده الصالحين والمحبوب في قلوبهم", "The Most Loving", "Le Bien-Aimant"),
        AllahNameItem(48, "الْمَجِيد", "Al-Majid", "العظيم الشرف والكرم والفضل", "The Glorious", "Le Glorieux"),
        AllahNameItem(49, "الْبَاعِث", "Al-Ba'ith", "الباعث للخلق يوم القيامة والمرسل للرسل", "The Resurrector", "Celui qui ressuscite"),
        AllahNameItem(50, "الشَّهِيد", "Ash-Shahid", "الحاضر المطلع الشاهد على كل شيء", "The Witness", "Le Témoin"),
        AllahNameItem(51, "الْحَقّ", "Al-Haqq", "الموجود حقاً الثابت الذي لا يزول", "The Truth", "La Vérité"),
        AllahNameItem(52, "الْوَكِيل", "Al-Wakil", "المتكفل بأمور المتوكلين عليه", "The Trustee", "Le Garant"),
        AllahNameItem(53, "الْقَوِيّ", "Al-Qawiyy", "صاحب القوة الكاملة التي لا يعتريها ضعف", "The Most Strong", "Le Fort"),
        AllahNameItem(54, "الْمَتِين", "Al-Matin", "الشديد القوة الذي لا يشق عليه أمر", "The Firm", "Le Robuste"),
        AllahNameItem(55, "الْوَلِيّ", "Al-Waliyy", "الناصر المحب المتولي لأمور عباده", "The Protecting Friend", "L'Allié"),
        AllahNameItem(56, "الْحَمِيد", "Al-Hamid", "المستحق لكل حمد وثناء", "The Praiseworthy", "Le Digne de Louange"),
        AllahNameItem(57, "الْمُحْصِي", "Al-Muhsi", "الذي أحصى كل شيء عدداً وعلماً", "The Accounter", "Celui qui dénombre"),
        AllahNameItem(58, "الْمُبْدِئ", "Al-Mubdi'", "الذي أنشأ الخلق ابتداءً", "The Originator", "L'Initiateur"),
        AllahNameItem(59, "الْمُعِيد", "Al-Mu'id", "الذي يعيد الخلق بعد الموت للبعث", "The Restorer", "Celui qui réitère"),
        AllahNameItem(60, "الْمُحْيِي", "Al-Muhyi", "واهب الحياة لكل حي", "The Giver of Life", "Celui qui donne la vie"),
        AllahNameItem(61, "الْمُمِيت", "Al-Mumit", "مقدر الموت على كل مخلوق", "The Bringer of Death", "Celui qui donne la mort"),
        AllahNameItem(62, "الْحَيّ", "Al-Hayy", "الباقي الذي لا يموت له الحياة الكاملة", "The Ever-Living", "Le Vivant"),
        AllahNameItem(63, "الْقَيُّوم", "Al-Qayyum", "القائم بنفسه المقيم لغيره", "The Sustainer", "L'Immuable"),
        AllahNameItem(64, "الْوَاجِد", "Al-Wajid", "الغني الذي لا يفتقر إلى شيء", "The Perceiver", "Celui qui trouve"),
        AllahNameItem(65, "الْمَاجِد", "Al-Majid", "الكريم الجواد عظيم القدر", "The Illustrious", "Le Noble"),
        AllahNameItem(66, "الْوَاحِد", "Al-Wahid", "المنفرد بالوحدانية لا شريك له", "The One", "L'Unique"),
        AllahNameItem(67, "الْأَحَد", "Al-Ahad", "المتفرد في ذاته وصفاته وأفعاله", "The Indivisible One", "L'Un"),
        AllahNameItem(68, "الصَّمَد", "As-Samad", "المقصود في جميع الحوائج المستغني عن كل أحد", "The Eternal Refuge", "Le Soutien Universel"),
        AllahNameItem(69, "الْقَادِر", "Al-Qadir", "المتمكن من كل شيء بقدرته", "The Omnipotent", "Le Capable"),
        AllahNameItem(70, "الْمُقْتَدِر", "Al-Muqtadir", "التام القدرة الذي لا يعجزه شيء", "The Creator of All Power", "Le Tout-Puissant"),
        AllahNameItem(71, "الْمُقَدِّم", "Al-Muqaddim", "الذي يقدم ما يشاء بحكمته", "The Expediter", "Celui qui avance"),
        AllahNameItem(72, "الْمُؤَخِّر", "Al-Mu'akhkhir", "الذي يؤخر ما يشاء بحكمته", "The Delayer", "Celui qui retarde"),
        AllahNameItem(73, "الْأَوَّل", "Al-Awwal", "الذي ليس قبله شيء", "The First", "Le Premier"),
        AllahNameItem(74, "الْآخِر", "Al-Akhir", "الباقي الذي ليس بعده شيء", "The Last", "Le Dernier"),
        AllahNameItem(75, "الظَّاهِر", "Az-Zahir", "العالي فوق كل شيء الظاهر بآياته", "The Manifest", "L'Apparent"),
        AllahNameItem(76, "الْبَاطِن", "Al-Batin", "المحيط بكل شيء الذي لا تدركه الأبصار في الدنيا", "The Hidden", "Le Caché"),
        AllahNameItem(77, "الْوَالِي", "Al-Wali", "المالك المتصرف المدبر للأمور", "The Governor", "Le Maître"),
        AllahNameItem(78, "الْمُتَعَالِي", "Al-Muta'ali", "المتنزه عن صفات المخلوقين", "The Most Exalted", "Le Très-Élevé"),
        AllahNameItem(79, "الْبَرّ", "Al-Barr", "العطوف المحسن واسع البر بعباده", "The Source of Goodness", "Le Bienfaisant"),
        AllahNameItem(80, "التَّوَّاب", "At-Tawwab", "الذي يقبل التوبة ويعفو عن السيئات", "The Acceptor of Repentance", "L'Accueillant au Repentir"),
        AllahNameItem(81, "الْمُنْتَقِم", "Al-Muntaqim", "الذي يقتص من الظالمين بعدله", "The Avenger", "Le Vengeur"),
        AllahNameItem(82, "الْعَفُوّ", "Al-Afuww", "الذي يمحو الذنوب ويتجاوز عنها", "The Pardoner", "L'Indulgent"),
        AllahNameItem(83, "الرَّؤُوف", "Ar-Ra'uf", "شديد الرحمة والشفقة بعباده", "The Compassionate", "Le Compatissant"),
        AllahNameItem(84, "مَالِكُ الْمُلْك", "Malik-ul-Mulk", "المتصرف في ملكه كيف يشاء", "Owner of All Sovereignty", "Possesseur de la Royauté"),
        AllahNameItem(85, "ذُو الْجَلَالِ وَالْإِكْرَام", "Dhul-Jalali wal-Ikram", "صاحب العظمة والفضل والإحسان", "Lord of Majesty and Generosity", "Détenteur de Majesté et de Générosité"),
        AllahNameItem(86, "الْمُقْسِط", "Al-Muqsit", "العادل المنصف في حكمه وقضائه", "The Equitable", "L'Équitable"),
        AllahNameItem(87, "الْجَامِع", "Al-Jami'", "الذي يجمع الخلائق ليوم لا ريب فيه", "The Gatherer", "Le Rassembleur"),
        AllahNameItem(88, "الْغَنِيّ", "Al-Ghaniyy", "المستغني عن جميع خلقه", "The Self-Sufficient", "Le Riche"),
        AllahNameItem(89, "الْمُغْنِي", "Al-Mughni", "الذي يغني من يشاء من عباده", "The Enricher", "Celui qui enrichit"),
        AllahNameItem(90, "الْمَانِع", "Al-Mani'", "الذي يمنع الأذى ويحفظ أولياءه", "The Preventer", "Le Protecteur"),
        AllahNameItem(91, "الضَّارّ", "Ad-Darr", "المقدر للابتلاء بحكمته البالغة", "The Distresser (by wisdom)", "Celui qui éprouve"),
        AllahNameItem(92, "النَّافِع", "An-Nafi'", "الموصل للخير والنفع لعباده", "The Propitious", "Le Bénéfique"),
        AllahNameItem(93, "النُّور", "An-Nur", "منوّر السماوات والأرض وهادي القلوب", "The Light", "La Lumière"),
        AllahNameItem(94, "الْهَادِي", "Al-Hadi", "المرشد لعباده إلى طريق الحق والرشاد", "The Guide", "Le Guide"),
        AllahNameItem(95, "الْبَدِيع", "Al-Badi'", "المبدع للخلق بلا مثال سابق", "The Incomparable Originator", "L'Inventeur"),
        AllahNameItem(96, "الْبَاقِي", "Al-Baqi", "الدائم وجوده الذي لا يفنى أبداً", "The Everlasting", "Le Permanent"),
        AllahNameItem(97, "الْوَارِث", "Al-Warith", "الباقي بعد فناء الخلق وإليه يرجع الملك", "The Inheritor", "L'Héritier"),
        AllahNameItem(98, "الرَّشِيد", "Ar-Rashid", "الذي أرشد الخلق إلى مصالحهم بحكمته", "The Guide to the Right Path", "Le Droit"),
        AllahNameItem(99, "الصَّبُور", "As-Sabur", "الذي لا يعاجل بالعقوبة ويمهل العباد ليتوبوا", "The Most Patient", "Le Très Patient")
    )

    val learningGuides: List<LearningGuide> = listOf(
        LearningGuide(
            "islam_pillars", "أصول الدين", "أركان الإسلام الخمسة ومعنى الشهادتين", "Five Pillars of Islam & Shahadah", "Les Cinq Piliers de l'Islam",
            listOf(
                "1. الشهادتان: (أشهد أن لا إله إلا الله وأن محمداً رسول الله) — أي لا معبود بحق إلا الله، وطاعة النبي ﷺ فيما أمر به واتباع سنته.",
                "2. إقام الصلاة: خمس صلوات مفروضة في اليوم والليلة بشروطها وأركانها وخشوعها، وهي عمود الدين.",
                "3. إيتاء الزكاة: حق معلوم في مال الأغنياء يُصرف للمصارف الثمانية تطهيراً للمال وتكافلاً للمجتمع.",
                "4. صوم رمضان: الإمساك عن المفطرات من الفجر إلى الغروب طاعةً لله وتهذيباً للنفس.",
                "5. حج بيت الله الحرام: قصد مكة المكرمة لأداء المناسك مرة في العمر لمن استطاع إليه سبيلاً."
            ),
            listOf(
                "1. Shahadah: Bearing witness that none is worthy of worship except Allah and Muhammad ﷺ is His Messenger.",
                "2. Salah: Establishing the five daily prayers with humility and mindfulness.",
                "3. Zakat: Giving the obligatory annual alms to purify wealth and support the community.",
                "4. Sawm: Fasting the month of Ramadan from dawn to sunset.",
                "5. Hajj: Pilgrimage to Makkah once in a lifetime for those who are able."
            ),
            "متفق عليه (حديث ابن عمر رضي الله عنهما)"
        ),
        LearningGuide(
            "wudu", "الطهارة", "صفة الوضوء الصحيح ونواقضه", "How to Perform Wudu", "Comment faire les ablutions",
            listOf(
                "1. النية في القلب والتسمية بقول: بسم الله.",
                "2. غسل الكفين ثلاث مرات مع تخليل الأصابع.",
                "3. المضمضة والاستنشاق ثلاث مرات.",
                "4. غسل الوجه كاملاً ثلاث مرات من منبت الشعر إلى الذقن ومن الأذن إلى الأذن.",
                "5. غسل اليدين إلى المرفقين ثلاث مرات بدءاً باليمين ثم اليسار.",
                "6. مسح الرأس مرة واحدة من الأمام إلى الخلف ثم العودة، ومسح الأذنين ظاهراً وباطناً.",
                "7. غسل الرجلين إلى الكعبين ثلاث مرات بدءاً باليمين.",
                "8. الدعاء بعد الوضوء: أشهد أن لا إله إلا الله وحده لا شريك له، وأشهد أن محمداً عبده ورسوله، اللهم اجعلني من التوابين واجعلني من المتطهرين."
            ),
            listOf(
                "1. Form intention in the heart and say Bismillah.",
                "2. Wash both hands up to the wrists three times.",
                "3. Rinse the mouth and sniff water into the nostrils three times.",
                "4. Wash the entire face three times.",
                "5. Wash right arm then left arm up to the elbows three times.",
                "6. Wipe over the head once and clean the ears.",
                "7. Wash right foot then left foot up to the ankles three times.",
                "8. Recite the Shahadah and dua after Wudu."
            ),
            "صحيح البخاري ومسلم"
        ),
        LearningGuide(
            "ghusl_tayammum", "الطهارة", "الغسل الشرعي والتيمم والمسح على الخفين", "Ghusl, Tayammum & Wiping Over Socks", "Ghusl et Tayammum",
            listOf(
                "• الغسل الكامل: النية، التسمية، غسل الكفين، الاستنجاء، الوضوء، إفاضة الماء على الرأس ثلاثاً حتى يروي أصول الشعر، ثم تعميم سائر الجسد بالماء بدءاً باليمين.",
                "• الغسل المجزئ: النية وتعميم جميع البدن بالماء مع المضمضة والاستنشاق.",
                "• التيمم (عند فقد الماء أو العجز عن استعماله): النية، ضرب الصعيد الطاهر بالكفين ضربة واحدة، ومسح الوجه ثم الكفين.",
                "• المسح على الخفين والجوربين: يُشترط لبسهما على طهارة كاملة، ويمسح المقيم يوماً وليلة والمسافر ثلاثة أيام بلياليها."
            ),
            listOf(
                "• Complete Ghusl: Intention, Bismillah, wash hands and private parts, perform Wudu, pour water over head 3 times, then wash the right and left sides of the body.",
                "• Tayammum (when water is unavailable or harmful): Intention, lightly strike clean earth with palms, wipe the face and hands.",
                "• Wiping over socks: Allowed when put on in full Wudu—1 day/night for residents and 3 days/nights for travelers."
            ),
            "صحيح البخاري ومسلم - كتاب الطهارة"
        ),
        LearningGuide(
            "salah", "الصلاة", "صفة الصلاة النبوية وأركانها", "Step-by-Step Salah Guide", "Guide de la Prière",
            listOf(
                "1. استقبال القبلة والنية في القلب ثم تكبيرة الإحرام (الله أكبر) مع رفع اليدين.",
                "2. قراءة دعاء الاستفتاح ثم سورة الفاتحة وما تيسر من القرآن.",
                "3. الركوع مطمئناً وقول: سبحان ربي العظيم (ثلاثاً).",
                "4. الرفع من الركوع وقول: سمع الله لمن حمده، ربنا ولك الحمد.",
                "5. السجود على الأعضاء السبعة وقول: سبحان ربي الأعلى (ثلاثاً).",
                "6. الجلوس بين السجدتين وقول: رب اغفر لي (مرتين)، ثم السجدة الثانية.",
                "7. التشهد الأوسط والأخير مع الصلاة الإبراهيمية والاستعاذة من الأربع.",
                "8. التسليم عن اليمين وعن اليسار: السلام عليكم ورحمة الله."
            ),
            listOf(
                "1. Face the Qibla, make intention, raise hands and say Allahu Akbar.",
                "2. Recite opening dua, Al-Fatihah, and a short Surah.",
                "3. Bow in Ruku calmly saying Subhana Rabbiyal-Azim (3x).",
                "4. Stand upright saying Sami'Allahu liman hamidah, Rabbana wa lakal-hamd.",
                "5. Prostrate in Sujud saying Subhana Rabbiyal-A'la (3x).",
                "6. Sit between prostrations saying Rabbighfir li, then prostrate again.",
                "7. Recite Tashahhud and Salawat in the final sitting.",
                "8. Conclude with Taslim to the right and left."
            ),
            "صفة صلاة النبي ﷺ - متفق عليه"
        ),
        LearningGuide(
            "sunnah_prayers", "الصلاة", "السنن الرواتب والوتر وصلاة الضحى والاستخارة", "Sunnah Prayers: Rawatib, Witr, Duha & Istikharah", "Les Prières Surérogatoires",
            listOf(
                "• السنن الرواتب (١٢ ركعة يومياً يُبنى بها بيت في الجنة): ركعتان قبل الفجر، ٤ قبل الظهر و٢ بعدها، ٢ بعد المغرب، و٢ بعد العشاء.",
                "• صلاة الوتر: سنة مؤكدة بعد صلاة العشاء إلى طلوع الفجر، أقلها ركعة واحدة وأدنى الكمال ثلاث ركعات.",
                "• صلاة الضحى (صلاة الأوابين): من ارتفاع الشمس قدر رمح حتى قبيل الظهر، أقلها ركعتان وتجزئ عن صدقة جميع المفاصل.",
                "• صلاة الاستخارة: ركعتان من غير الفريضة ثم قراءة دعاء الاستخارة المأثور عند الهمّ بأمر مباح."
            ),
            listOf(
                "• 12 Daily Sunnah Rawatib: 2 before Fajr, 4 before & 2 after Dhuhr, 2 after Maghrib, 2 after Isha.",
                "• Witr Prayer: Strongly emphasized night prayer (1 or 3 odd rak'ahs) between Isha and Fajr.",
                "• Duha Prayer: Forenoon prayer (minimum 2 rak'ahs) after sunrise until shortly before Dhuhr.",
                "• Istikharah Prayer: 2 voluntary rak'ahs followed by the Prophetic Istikharah supplication."
            ),
            "صحيح مسلم وصحيح البخاري"
        ),
        LearningGuide(
            "jummah_guide", "الصلاة", "آداب يوم الجمعة وساعة الاستجابة", "Friday (Jummah) Etiquette & Blessings", "Mérites et règles du Vendredi",
            listOf(
                "1. الاغتسال يوم الجمعة والتطيب ولبس أحسن الثياب والتبكير إلى المسجد.",
                "2. قراءة سورة الكهف؛ فإنها نور ما بين الجمعتين.",
                "3. الإكثار من الصلاة والسلام على النبي محمد ﷺ طوال ليلة ويوم الجمعة.",
                "4. الإنصات التام لخطبة الجمعة وترك اللغو، وأداء صلاة الجمعة ركعتين جماعة.",
                "5. تحرّي ساعة الاستجابة يوم الجمعة، وأرجى أوقاتها آخر ساعة بعد العصر قبل غروب الشمس."
            ),
            listOf(
                "1. Perform Ghusl, wear clean attire, apply perfume, and arrive early to the mosque.",
                "2. Recite Surah Al-Kahf for light between the two Fridays.",
                "3. Send abundant blessings upon Prophet Muhammad ﷺ.",
                "4. Listen attentively to the Khutbah and pray the 2-rak'ah Jummah prayer.",
                "5. Seek the blessed hour of accepted supplication, especially in the last hour before Maghrib."
            ),
            "صحيح البخاري ومسلم وسنن أبي داود"
        ),
        LearningGuide(
            "quran_etiquette", "القرآن الكريم", "آداب تلاوة القرآن الكريم وتدبره", "Etiquette of Reciting & Reflecting on the Quran", "Éthique de la récitation du Coran",
            listOf(
                "1. إخلاص النية لله وحده والطهارة عند مس المصحف وتنظيف الفم بالسواك.",
                "2. الاستعاذة بالله من الشيطان الرجيم والبسملة في أوائل السور (ما عدا التوبة).",
                "3. الترتيل وتحسين الصوت وتعلم أحكام التجويد ومخارج الحروف.",
                "4. التدبر والخشوع: الوقوف عند آيات الرحمة بالسؤال وعند آيات الوعيد بالاستعاذة.",
                "5. العمل بالقرآن وتخلّق المسلم بأخلاقه، والمحافظة على ورد يومي ثابت."
            ),
            listOf(
                "1. Begin with sincerity and Wudu when touching the Mushaf.",
                "2. Seek refuge in Allah and say Bismillah at the start of Surahs.",
                "3. Recite calmly with Tajwid and a measured voice.",
                "4. Reflect on meanings, ask Allah when reading verses of mercy, and seek refuge at warnings.",
                "5. Live by its teachings and maintain a steady daily reading habit."
            ),
            "التبيان في آداب حملة القرآن للنووي"
        ),
        LearningGuide(
            "islamic_character", "الأخلاق والآداب", "أخلاق المسلم: بر الوالدين وصلة الرحم وحفظ اللسان", "Islamic Character, Parents & Kinship", "Éthique islamique et lien familial",
            listOf(
                "• بر الوالدين: الإحسان إليهما بالقول اللين والخدمة والدعاء لهما في حياتهما وبعد مماتهما، وهو من أحب الأعمال إلى الله بعد الصلاة.",
                "• صلة الرحم: تفقد الأقارب وزيارتهم والإحسان إليهم؛ فهي سبب لبسط الرزق والبركة في العمر.",
                "• الصدق والأمانة: الوفاء بالعهود والبعد عن الغش والكذب، فالصدق يهدي إلى البر.",
                "• حفظ اللسان: اجتناب الغيبة والنميمة والسخرية، وإشاعة السلام والكلمة الطيبة."
            ),
            listOf(
                "• Honoring Parents: Kind speech, care, obedience in good, and constant dua—among the highest deeds.",
                "• Upholding Kinship: Staying connected with relatives brings barakah in provision and lifespan.",
                "• Honesty & Trustworthiness: Keeping promises and avoiding deceit in word and trade.",
                "• Guarding the Tongue: Avoiding backbiting and harshness, spreading peace and kindness."
            ),
            "رياض الصالحين - كتاب الأدب"
        ),
        LearningGuide(
            "umrah", "الحج والعمرة", "مناسك العمرة خطوة بخطوة", "Umrah Step-by-Step Guide", "Guide de la Omra",
            listOf(
                "1. الإحرام من الميقات: الاغتسال ولبس الإحرام والتلبية: لبيك اللهم عمرة، لبيك اللهم لبيك...",
                "2. الطواف حول الكعبة سبعة أشواط بدءاً من الحجر الأسود، مع الدعاء والذكر.",
                "3. صلاة ركعتين خلف مقام إبراهيم عليه السلام والشرب من ماء زمزم.",
                "4. السعي بين الصفا والمروة سبعة أشواط تبدأ بالصفا وتنتهي بالمروة.",
                "5. الحلق أو التقصير للرجل وتقصير قدر أنملة للمرأة، وبذلك تتحلل العمرة."
            ),
            listOf(
                "1. Enter Ihram at the Miqat and recite Talbiyah: Labbayk Allahumma Umrah.",
                "2. Perform Tawaf (7 circuits counter-clockwise around the Kaaba).",
                "3. Pray 2 rak'ahs behind Maqam Ibrahim and drink Zamzam water.",
                "4. Perform Sa'i (7 laps between Safa and Marwah).",
                "5. Shave or trim hair to complete Umrah."
            ),
            "صحيح البخاري ومسلم"
        ),
        LearningGuide(
            "hajj", "الحج والعمرة", "ملخص مناسك الحج", "Hajj Pillars & Days", "Les étapes du Hajj",
            listOf(
                "1. يوم التروية (٨ ذي الحجة): الإحرام بالحج والتوجه إلى منى والمبيت بها.",
                "2. يوم عرفة (٩ ذي الحجة): الوقوف بعرفة من الزوال حتى الغروب مع الإكثار من الدعاء، ثم المبيت بمزدلفة.",
                "3. يوم النحر (١٠ ذي الحجة): رمي جمرة العقبة، ذبح الهدي، الحلق أو التقصير، وطواف الإفاضة والسعي.",
                "4. أيام التشريق (١١-١٣ ذي الحجة): المبيت بمنى ورمي الجمرات الثلاث بعد الزوال.",
                "5. طواف الوداع عند مغادرة مكة المكرمة."
            ),
            listOf(
                "1. 8th Dhul-Hijjah (Tarwiyah): Enter Ihram and stay in Mina.",
                "2. 9th Dhul-Hijjah (Arafah): Stand at Arafah in supplication, then overnight in Muzdalifah.",
                "3. 10th Dhul-Hijjah (Eid): Stone Jamarat al-Aqabah, sacrifice, trim/shave, Tawaf al-Ifadah.",
                "4. 11th-13th Dhul-Hijjah: Stay in Mina and stone the three Jamarat.",
                "5. Farewell Tawaf before departing Makkah."
            ),
            "أركان وواجبات الحج - صحيح مسلم"
        ),
        LearningGuide(
            "seerah", "السيرة النبوية", "محطات من السيرة النبوية وقصص الأنبياء", "Prophetic Seerah & Prophets", "Sira et Histoires des Prophètes",
            listOf(
                "• مولد النبي محمد ﷺ في عام الفيل بمكة المكرمة ونشأته بالصدق والأمانة حتى لُقّب بالصادق الأمين.",
                "• بدء الوحي في غار حراء بنزول سورة العلق وعمر النبي ﷺ أربعون عاماً.",
                "• الهجرة المباركة إلى المدينة المنورة وبناء المسجد النبوي والمؤاخاة ووثيقة المدينة.",
                "• دروس من قصص الأنبياء: صبر أيوب، ثبات إبراهيم، عفة يوسف، وتوكل موسى عليهم السلام.",
                "• فتح مكة والعفو العام وحجة الوداع وإكمال الدين."
            ),
            listOf(
                "• Birth in Makkah (Year of the Elephant) and early reputation as Al-Amin.",
                "• First revelation in Cave Hira (Surah Al-Alaq) at age 40.",
                "• The Hijrah to Madinah, building Masjid an-Nabawi, and brotherhood charter.",
                "• Lessons from Prophets: Patience of Ayyub, devotion of Ibrahim, integrity of Yusuf, trust of Musa.",
                "• Peaceful opening of Makkah and the Farewell Pilgrimage."
            ),
            "الرحيق المختوم وصحيح السيرة النبوية"
        ),
        LearningGuide(
            "fiqh_pillars", "أحكام العبادات", "أحكام الصيام والزكاة ورخص السفر", "Fasting, Zakat & Travel Rulings", "Règles du Jeûne et de la Zakat",
            listOf(
                "• الصيام: تبييت النية ليلاً لصيام الفرض، والإمساك عن المفطرات من طلوع الفجر الصادق إلى غروب الشمس، مع رخصة الفطر للمريض والمسافر والقضاء لاحقاً.",
                "• الزكاة: تجب في المال الذي بلغ النصاب (ما يعادل ٨٥ غراماً من الذهب عيار ٢٤) وحال عليه الحول الهجري بمقدار ٢.٥٪ (ربع العشر).",
                "• زكاة الفطر: صاع من غالب قوت البلد عن كل فرد تُخرج قبل صلاة عيد الفطر.",
                "• رخص السفر: يجوز للمسافر قصر الصلاة الرباعية إلى ركعتين والجمع بين الظهر والعصر وبين المغرب والعشاء."
            ),
            listOf(
                "• Fasting: Intention before Fajr, abstaining from dawn to sunset; travelers and the ill make up missed days.",
                "• Zakat: 2.5% annually on savings/gold/assets reaching Nisab (85g of 24k gold) held for one lunar year.",
                "• Zakat al-Fitr: Obligatory charity per household member given before Eid al-Fitr prayer.",
                "• Travel Rulings: Shortening 4-rak'ah prayers to 2 (Qasr) and combining Dhuhr/Asr or Maghrib/Isha."
            ),
            "فقه العبادات الميسر"
        )
    )
}
