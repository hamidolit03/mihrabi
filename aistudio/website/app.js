"use strict";

(() => {
  const STORAGE_KEYS = {
    lang: "mihrabi_site_lang",
    theme: "mihrabi_site_theme",
    palette: "mihrabi_site_palette"
  };

  const PAGE_TITLES = {
    home: {
      ar: "محرابي — تطبيق الصلاة والخدمات الإسلامية المتكاملة بدون إعلانات",
      en: "Mihrabi — Ad-Free Prayer Times, Quran, Qibla & Islamic Companion",
      fr: "Mihrabi — Horaires de prière, Coran, Qibla & Compagnon Islamique sans publicité"
    },
    privacy: {
      ar: "سياسة الخصوصية — تطبيق محرابي (Mihrabi)",
      en: "Privacy Policy — Mihrabi App",
      fr: "Politique de confidentialité — Mihrabi"
    },
    terms: {
      ar: "شروط الاستخدام — تطبيق محرابي (Mihrabi)",
      en: "Terms of Use — Mihrabi App",
      fr: "Conditions d'utilisation — Mihrabi"
    }
  };

  const TRANSLATIONS = {
    ar: {
      skip_content: "تخطي إلى المحتوى الرئيسي",
      brand_name: "محرابي",
      brand_tagline: "رفيقك اليومي للعبادة",
      nav_home: "الرئيسية",
      nav_features: "المميزات",
      nav_alerts: "التنبيهات الذكية",
      nav_themes: "الهوية والألوان",
      nav_faq: "الأسئلة الشائعة",
      nav_privacy: "سياسة الخصوصية",
      nav_terms: "شروط الاستخدام",
      cta_download: "احصل على التطبيق",
      hero_eyebrow: "إصدار 2.0 • مجاني بالكامل وبدون إعلانات",
      hero_title_1: "تطبيق",
      hero_title_2: "— رفيقك الهادئ للعبادة ومواقيت الصلاة",
      hero_desc: "تجربة إسلامية متكاملة تجمع مواقيت الصلاة الفلكية الدقيقة، التنبيهات التكيفية بملء الشاشة، شريط الوقت المتبقي المباشر، القرآن الكريم والتلاوات، بوصلة القبلة، المساجد القريبة، الأذكار، وتتبع العبادات — بتصميم أندلسي هادئ يحترم خصوصيتك ويعمل دون إنترنت.",
      cta_download_android: "تحميل تطبيق أندرويد",
      cta_explore: "استكشف جميع الخدمات",
      badge_adfree: "خالٍ تماماً من الإعلانات",
      badge_offline: "يعمل دون إنترنت",
      badge_privacy: "خصوصية كاملة",
      badge_langs: "عربي • English • Français",
      mock_app_label: "محرابي • مكة المكرمة",
      mock_next_prayer: "الصلاة القادمة: المغرب",
      mock_bar_label: "شريط الوقت المتبقي للأذان",
      tab_prayers: "المواقيت",
      tab_alert: "تنبيه الأذان",
      tab_quran: "القرآن",
      tab_qibla: "القبلة",
      stat_ads: "إعلانات أو نوافذ مزعجة",
      stat_tools: "خدمة وأداة إسلامية متكاملة",
      stat_surahs: "سورة مع التلاوات والختم الجماعي",
      stat_langs: "لغات مدعومة بالكامل",
      features_eyebrow: "كل ما يحتاجه المسلم في مكان واحد",
      features_title: "منظومة عبادة متكاملة بتصميم هادئ ومتقن",
      features_lead: "صُمم محرابي بعناية ليجمع الدقة الفلكية والبساطة اليومية، مع أداء سريع يعمل حتى دون اتصال بالإنترنت.",
      feat_1_title: "مواقيت صلاة فلكية دقيقة",
      feat_1_desc: "دعم أشهر الهيئات العالمية (أم القرى، رابطة العالم الإسلامي، الهيئة المصرية، إيسنا والمغرب)، المذهبين الشافعي والحنفي، تعديل الدقائق اليدوي، ووضع السفر ورخصة القصر.",
      feat_2_title: "القرآن الكريم والختم العائلي",
      feat_2_desc: "قراءة مريحة بخط أميري واضح مع البحث الفوري، العلامات المرجعية، التلاوات الصوتية لعدة قراء، وإمكانية إنشاء مجموعات ختم جماعي مع العائلة والأصدقاء.",
      feat_3_title: "بوصلة القبلة والمساجد القريبة",
      feat_3_desc: "تحديد اتجاه الكعبة المشرفة بحسابات الجيروسكوب والانحراف المغناطيسي الدقيق، مع خريطة وقائمة بالمساجد القريبة منك ومسافتها.",
      feat_4_title: "الأذكار والمسبحة الإلكترونية",
      feat_4_desc: "أذكار الصباح والمساء والنوم وما بعد الصلاة مع عدّادات تفاعلية واهتزاز لطيف ومسبحة رقمية مخصصة لتكرار الذكر بسكينة.",
      feat_5_title: "متتبع العبادات وركن رمضان",
      feat_5_desc: "توثيق الصلوات اليومية في المسجد أو في وقتها، متابعة الصيام والسنن والقيام، وإمساكية رمضان ومواقيت السحور والإفطار مع مزامنة سحابية اختيارية.",
      feat_6_title: "التقويم الهجري، الحديث والزكاة",
      feat_6_desc: "تقويم هجري وميلادي قابل لتعديل الهلال، مكتبة أحاديث نبوية مختارة، أسماء الله الحسنى، وأداة حاسبة الزكاة الإرشادية.",
      alerts_eyebrow: "إشعارات مصممة بهوية محرابي",
      alerts_title: "تنبيهات أذان ذكية وشريط حيّ للوقت المتبقي",
      alerts_lead: "تتكيّف تنبيهات محرابي بذكاء مع حالة هاتفك لترافقك دون إزعاج وبنفس جمال تصميم التطبيق حتى عند إغلاقه.",
      alert_pt_1_t: "عرض ذكي وتكيّفي تلقائي:",
      alert_pt_1_d: "يفتح التنبيه بملء الشاشة عند قفل الهاتف أو عدم استخدام أي تطبيق، ويظهر كإشعار أنيق مصغّر أثناء استخدام التطبيقات الأخرى مع زر فوري للفتح بملء الشاشة.",
      alert_pt_2_t: "عدّاد حيّ يتحدث تلقائياً:",
      alert_pt_2_d: "يعرض الوقت المتبقي بالثواني والدقائق دون توقف في التذكير المسبق قبل الصلاة وفي الإشعار المستمر على شريط التنبيهات.",
      alert_pt_3_t: "شريط بصري للوقت المتبقي:",
      alert_pt_3_d: "شريط تقدم ذهبي يوضّح نسبة الوقت المتبقي حتى دخول وقت الصلاة القادمة مع إمكانية التحكم الكامل به من الإعدادات.",
      notif_pre_eyebrow: "استعد للصلاة • محرابي",
      notif_pre_badge: "متبقي 14:32",
      notif_pre_title: "اقترب أذان صلاة المغرب (18:12)",
      notif_pre_sub: "بادر بالوضوء والسكينة قبل دخول الوقت",
      notif_ongoing_eyebrow: "محرابي • الشريط المستمر",
      notif_ongoing_badge: "صامت • تحديث تلقائي",
      notif_ongoing_title: "الصلاة القادمة: العشاء (19:38)",
      notif_ongoing_prev: "المغرب 18:12",
      notif_ongoing_next: "العشاء 19:38",
      themes_eyebrow: "تخصيص يعكس ذوقك ووقتك",
      themes_title: "أربع لوحات لونية مستوحاة من العمارة الإسلامية",
      themes_lead: "جرّب التبديل المباشر بين لوحات محرابي اللونية الأربعة والمظهرين الفاتح والداكن مباشرةً على هذه الصفحة.",
      pal_emerald: "الزمرد الأندلسي",
      pal_gold: "الذهب الصحراوي",
      pal_sapphire: "الياقوت الملكي",
      pal_olive: "الزيتون المبارك",
      faq_eyebrow: "إجابات واضحة وشفافة",
      faq_title: "الأسئلة الشائعة حول محرابي",
      faq_1_q: "هل تطبيق محرابي مجاني حقاً وهل يحتوي على إعلانات؟",
      faq_1_a: "نعم، محرابي مجاني بالكامل وخالٍ تماماً من الإعلانات أو شبكات التتبع التجاري حفاظاً على الخشوع والسكينة أثناء العبادة وتلاوة القرآن.",
      faq_2_q: "هل يعمل التطبيق بدون اتصال بالإنترنت أو تسجيل دخول؟",
      faq_2_a: "جميع الميزات الأساسية (حساب مواقيت الصلاة، الأذان، القرآن، الأذكار، المسبحة، والقبلة) تعمل محلياً دون إنترنت أو حساب. تسجيل الدخول بحساب Google اختياري فقط للمزامنة السحابية ومجموعات الختم العائلية.",
      faq_3_q: "كيف يتعامل التطبيق مع بيانات الموقع الجغرافي (GPS)؟",
      faq_3_a: "يُستخدم الموقع الجغرافي حصراً لحساب مواقيت الصلاة واتجاه القبلة وإظهار المساجد القريبة، ولا يُباع أو يُشارك مع أي طرف تسويقي. ويمكنك دائماً اختيار مدينتك يدوياً دون منح إذن GPS.",
      faq_4_q: "هل يمكنني التحكم في فتح التنبيه بملء الشاشة أو كإشعار مصغّر؟",
      faq_4_a: "نعم، يوفّر التطبيق ثلاثة أوضاع مرنة داخل الإعدادات: الوضع الذكي التكيّفي، العرض الدائم بملء الشاشة، أو الإشعار المصغّر فقط، مع إمكانية اختيار تطبيق ذلك على الأذان والتذكير المسبق وشريط الوقت المتبقي.",
      cta_eyebrow: "متاح لأجهزة أندرويد (Android 7.0+)",
      cta_title: "اجعل «محرابي» رفيقك الهادئ في كل صلاة",
      cta_desc: "تطبيق خفيف، سريع، مصمم بمعايير Material 3 الحديثة، ويمنحك السكينة الكاملة دون إعلانات أو تشتيت.",
      cta_privacy_review: "اطّلع على التزام الخصوصية",
      cta_contact: "تواصل مع فريق محرابي",
      footer_about: "مبادرة تقنية إسلامية متكاملة تجمع مواقيت الصلاة، القرآن الكريم، القبلة، الأذكار، وتتبع العبادات في تجربة مجانية خالية من الإعلانات.",
      footer_col_app: "التطبيق",
      footer_col_legal: "الشفافية والسياسات",
      footer_col_contact: "التواصل والدعم",
      footer_data_safety: "أمان البيانات وحذف الحساب",
      footer_version: "الإصدار 2.0 • Android",
      footer_copy: "© 2026 تطبيق محرابي (Mihrabi). جميع الحقوق محفوظة.",
      footer_ayah: "﴿إِنَّ الصَّلَاةَ كَانَتْ عَلَى الْمُؤْمِنِينَ كِتَابًا مَوْقُوتًا﴾",
      legal_updated: "آخر تحديث: الإصدار 2.0 • ديسمبر 2026",
      privacy_h1: "سياسة الخصوصية وأمان البيانات",
      privacy_sub: "شفافية كاملة في حماية بياناتك أثناء استخدام تطبيق محرابي (Mihrabi).",
      priv_1_t: "١. لا إعلانات ولا بيع للبيانات",
      priv_1_b: "تطبيق «محرابي» مجاني بالكامل وخالٍ من الإعلانات وشبكات التتبع التجاري. لا نبيع ولا نشارك بياناتك الشخصية مع أي أطراف تسويقية.",
      priv_2_t: "٢. استخدام الموقع الجغرافي (GPS)",
      priv_2_b: "يُطلب إذن الموقع فقط لحساب مواقيت الصلاة بدقة لمدينتك، تحديد اتجاه القبلة، وإظهار المساجد القريبة من موقعك. يمكنك دائماً رفض الإذن واختيار مدينتك يدوياً.",
      priv_3_t: "٣. التخزين المحلي والمزامنة السحابية الاختيارية",
      priv_3_b: "تُحفظ إعداداتك وعلاماتك القرآنية وسجل عباداتك محلياً على جهازك أولاً. عند اختيارك تسجيل الدخول بحساب Google، تُحفظ نسخة متزامنة وآمنة مرتبطة بحسابك فقط لمجموعات الختم والنسخ الاحتياطي، ويمكنك تسجيل الخروج في أي وقت.",
      priv_4_t: "٤. الإشعارات والتنبيهات المحلية",
      priv_4_b: "تُجدول إشعارات دخول أوقات الصلاة والتذكير بالأذكار وشريط الوقت المتبقي محلياً بالكامل داخل جهازك دون إرسال جدولك أو نشاطك إلى خوادم خارجية.",
      priv_5_t: "٥. الخدمات الشبكية عند الطلب فقط",
      priv_5_b: "يتصل التطبيق بالإنترنت فقط عند استخدامك لميزات مثل البحث عن المدن، جلب المساجد القريبة، تحميل التلاوات الصوتية، أو مزامنة الختمات الجماعية.",
      priv_table_t: "ملخص أمان البيانات وحذف الحساب (Google Play Data Safety)",
      tbl_col_type: "نوع البيانات",
      tbl_col_purpose: "الغرض",
      tbl_col_share: "المشاركة التجارية",
      tbl_r1_c1: "الموقع الجغرافي التقريبي/الدقيق (اختياري)",
      tbl_r1_c2: "مواقيت الصلاة، القبلة، المساجد القريبة",
      tbl_r2_c1: "معلومات حساب Google (اختياري)",
      tbl_r2_c2: "المزامنة السحابية ومجموعات الختم العائلية",
      tbl_r3_c1: "التفضيلات وسجل العبادات والعلامات",
      tbl_r3_c2: "حفظ محلي على الجهاز + نسخ احتياطي اختياري",
      tbl_no_share: "لا تُشارك مطلقاً",
      priv_delete_b: "لطلب حذف حسابك أو بياناتك المتزامنة في أي وقت، يمكنك تسجيل الخروج ومسح البيانات من داخل التطبيق أو مراسلتنا مباشرة على البريد الإلكتروني:",
      terms_h1: "شروط الاستخدام",
      terms_sub: "القواعد الإرشادية العادلة لاستخدام تطبيق محرابي ومجموعات الختم الجماعي.",
      term_1_t: "١. نطاق استخدام التطبيق",
      term_1_b: "يُقدَّم تطبيق «محرابي» كخدمة إسلامية مجانية للاستخدام الشخصي والعائلي غير التجاري لتيسير العبادات اليومية ومعرفة المواقيت وتلاوة القرآن.",
      term_2_t: "٢. دقة المواقيت والقبلة والتقويم الهجري",
      term_2_b: "نحرص على تطبيق أدق المعادلات الفلكية لحساب المواقيت واتجاه القبلة، ومع ذلك قد تختلف الرؤية الشرعية للهلال أو التوقيت الرسمي ببعض الدقائق؛ لذا يوفّر التطبيق أدوات التعديل اليدوي، ويُنصح بالتحقق من الجهات الشرعية المحلية.",
      term_3_t: "٣. حاسبة الزكاة والمحتوى التعليمي",
      term_3_b: "تُعد حاسبة الزكاة وأدلة الوضوء والصلاة والحج أدوات إرشادية وتثقيفية للتيسير، ولا تُغني عن استشارة العلماء المختصين في النوازل والمسائل المالية الخاصة.",
      term_4_t: "٤. مجموعات الختم الجماعي والمسؤولية",
      term_4_b: "عند إنشاء مجموعة ختم أو الانضمام إليها، يُرجى مشاركة رمز الدعوة فقط مع أفراد عائلتك أو من تثق بهم، والحفاظ على التسمية اللائقة والاحترام المتبادل.",
      term_5_t: "٥. تحديث السياسات والتطوير المستمر",
      term_5_b: "نعمل باستمرار على تحسين دقة الخدمات وأدائها، وقد نُحدّث هذه السياسات عند إضافة ميزات جديدة مع توضيح أي تغيير داخل هذه الصفحة بشفافية كاملة."
    },
    en: {
      skip_content: "Skip to main content",
      brand_name: "Mihrabi",
      brand_tagline: "Your Daily Worship Companion",
      nav_home: "Home",
      nav_features: "Features",
      nav_alerts: "Smart Alerts",
      nav_themes: "Themes",
      nav_faq: "FAQ",
      nav_privacy: "Privacy Policy",
      nav_terms: "Terms of Use",
      cta_download: "Get the App",
      hero_eyebrow: "Version 2.0 • 100% Free & Ad-Free",
      hero_title_1: "Meet",
      hero_title_2: "— Your Calm Daily Worship & Prayer Companion",
      hero_desc: "An all-in-one Islamic sanctuary uniting astronomical prayer times, adaptive full-screen Adhan alerts, live remaining-time progress bar, Holy Quran & recitations, Qibla compass, nearby mosques, Adhkar, and worship tracking — offline-first and completely ad-free.",
      cta_download_android: "Get Android App",
      cta_explore: "Explore All Features",
      badge_adfree: "Zero Ads Forever",
      badge_offline: "Offline-First",
      badge_privacy: "Privacy-Respecting",
      badge_langs: "AR • EN • FR",
      mock_app_label: "Mihrabi • Makkah",
      mock_next_prayer: "Next Prayer: Maghrib",
      mock_bar_label: "Remaining time until Adhan",
      tab_prayers: "Prayers",
      tab_alert: "Adhan Alert",
      tab_quran: "Quran",
      tab_qibla: "Qibla",
      stat_ads: "Ads or commercial trackers",
      stat_tools: "Integrated Islamic worship tools",
      stat_surahs: "Surahs with audio & family Khatm",
      stat_langs: "Languages supported natively",
      features_eyebrow: "Everything You Need in One Sanctuary",
      features_title: "Complete Daily Worship with Serene Craftsmanship",
      features_lead: "Mihrabi combines rigorous astronomical calculations with calm Material 3 design — fast, private, and built to work offline.",
      feat_1_title: "Astronomical Prayer Times",
      feat_1_desc: "Supports major global calculation methods (Umm Al-Qura, MWL, Egyptian, ISNA, Morocco), Shafi'i/Hanafi Asr schools, manual minute offsets, and Travel Qasr mode.",
      feat_2_title: "Holy Quran & Family Khatm",
      feat_2_desc: "Clear Amiri Quran script, instant search, bookmarks, audio recitations, and collaborative family Khatm circles synced optionally to the cloud.",
      feat_3_title: "Qibla Compass & Nearby Mosques",
      feat_3_desc: "Accurate Kaaba bearing with magnetic declination compensation plus a list and distance view of nearby mosques around your city.",
      feat_4_title: "Daily Adhkar & Digital Tasbih",
      feat_4_desc: "Morning, evening, sleep, and post-prayer remembrances with tactile counters and a distraction-free custom Tasbih counter.",
      feat_5_title: "Worship Tracker & Ramadan Hub",
      feat_5_desc: "Log daily prayers (mosque, on-time, or late), track fasting and Sunnah habits, and follow Ramadan Suhoor/Iftar schedules with optional cloud backup.",
      feat_6_title: "Hijri Calendar, Hadith & Zakat",
      feat_6_desc: "Dual Hijri-Gregorian calendar with crescent offset, curated prophetic Hadith collection, 99 Names of Allah, and a practical Zakat calculator.",
      alerts_eyebrow: "Notifications Crafted in Mihrabi's Identity",
      alerts_title: "Adaptive Adhan Alerts & Live Remaining-Time Bar",
      alerts_lead: "Mihrabi alerts adapt gracefully to how you use your phone while preserving the app's warm emerald & gold sanctuary aesthetic even when closed.",
      alert_pt_1_t: "Smart Adaptive Display:",
      alert_pt_1_d: "Opens full-screen automatically when your phone is locked or idle, and appears as a refined compact banner with a one-tap Full Screen button while using other apps.",
      alert_pt_2_t: "Live Ticking Countdown:",
      alert_pt_2_d: "Updates remaining minutes and seconds automatically inside both pre-prayer alerts and the optional persistent notification shade bar.",
      alert_pt_3_t: "Visual Remaining-Time Progress Bar:",
      alert_pt_3_d: "A golden progress indicator showing the exact percentage remaining until the next Adhan, fully configurable from Settings.",
      notif_pre_eyebrow: "Prepare for Prayer • Mihrabi",
      notif_pre_badge: "In 14:32",
      notif_pre_title: "Maghrib Adhan Approaching (18:12)",
      notif_pre_sub: "Prepare with Wudu & tranquility before prayer time",
      notif_ongoing_eyebrow: "Mihrabi • Live Countdown Bar",
      notif_ongoing_badge: "Silent • Auto-Updating",
      notif_ongoing_title: "Next Prayer: Isha (19:38)",
      notif_ongoing_prev: "Maghrib 18:12",
      notif_ongoing_next: "Isha 19:38",
      themes_eyebrow: "Personalize Your Sanctuary",
      themes_title: "Four Palettes Inspired by Islamic Architecture",
      themes_lead: "Try switching between Mihrabi's four accent palettes and Light/Dark modes right here on this page.",
      pal_emerald: "Sacred Emerald",
      pal_gold: "Desert Gold",
      pal_sapphire: "Royal Sapphire",
      pal_olive: "Olive Sanctuary",
      faq_eyebrow: "Clear & Honest Answers",
      faq_title: "Frequently Asked Questions",
      faq_1_q: "Is Mihrabi truly free and completely ad-free?",
      faq_1_a: "Yes. Mihrabi is 100% free with zero advertisements or commercial ad trackers so your worship and Quran reading remain serene and uninterrupted.",
      faq_2_q: "Does it work offline without creating an account?",
      faq_2_a: "All core features (prayer calculations, Adhan alerts, Quran, Adhkar, Tasbih, Qibla) work locally offline with no mandatory login. Google Sign-In is completely optional for cloud backup and family Khatm groups.",
      faq_3_q: "How is my GPS location handled?",
      faq_3_a: "Location permission is used solely to calculate local prayer times, Qibla direction, and nearby mosques. It is never sold or shared for marketing, and you can always select your city manually.",
      faq_4_q: "Can I control full-screen vs. compact notification behavior?",
      faq_4_a: "Yes. Settings gives you three flexible modes — Smart Adaptive, Always Full Screen, or Compact Banner Only — plus toggles for Adhan, Pre-Prayer reminders, and the ongoing Remaining Time Bar.",
      cta_eyebrow: "Built for Android 7.0+",
      cta_title: "Make Mihrabi Your Calm Companion for Every Prayer",
      cta_desc: "Lightweight, fast, crafted with Material 3 precision, and completely free of ads or distractions.",
      cta_privacy_review: "Read Our Privacy Commitment",
      cta_contact: "Contact Mihrabi Team",
      footer_about: "An all-in-one Islamic companion uniting prayer times, Holy Quran, Qibla, Adhkar, and worship tracking in a calm, ad-free experience.",
      footer_col_app: "Application",
      footer_col_legal: "Legal & Transparency",
      footer_col_contact: "Contact & Support",
      footer_data_safety: "Data Safety & Account Deletion",
      footer_version: "Version 2.0 • Android",
      footer_copy: "© 2026 Mihrabi App. All rights reserved.",
      footer_ayah: "“Indeed, prayer has been decreed upon the believers a decree of specified times.”",
      legal_updated: "Last updated: Version 2.0 • December 2026",
      privacy_h1: "Privacy Policy & Data Safety",
      privacy_sub: "Full transparency in protecting your personal data while using Mihrabi.",
      priv_1_t: "1. No Ads & No Data Selling",
      priv_1_b: "Mihrabi is completely free of ads and commercial ad trackers. We never sell or share your personal data with marketing third parties.",
      priv_2_t: "2. Location Data (GPS)",
      priv_2_b: "Location permission is used solely to compute accurate prayer times, Qibla direction, and nearby mosques around you. You may decline GPS at any time and choose a city manually.",
      priv_3_t: "3. Local Storage & Optional Cloud Sync",
      priv_3_b: "Your preferences, Quran bookmarks, and worship logs are stored locally on your device first. If you optionally sign in with Google, your data syncs securely to your private account and Khatm groups, and you can sign out anytime.",
      priv_4_t: "4. Local Prayer Notifications",
      priv_4_b: "Prayer time alerts, Adhkar reminders, and the remaining-time bar are scheduled entirely on-device without transmitting your schedule or activity to external servers.",
      priv_5_t: "5. On-Demand Network Services",
      priv_5_b: "Network requests occur only when you actively use features such as worldwide city search, nearby mosques lookup, Quran audio recitations, or collaborative Khatm sync.",
      priv_table_t: "Google Play Data Safety & Deletion Summary",
      tbl_col_type: "Data Type",
      tbl_col_purpose: "Purpose",
      tbl_col_share: "Commercial Sharing",
      tbl_r1_c1: "Approximate / Precise Location (Optional)",
      tbl_r1_c2: "Prayer times, Qibla bearing, nearby mosques",
      tbl_r2_c1: "Google Account Info (Optional)",
      tbl_r2_c2: "Cloud backup & family Khatm sync",
      tbl_r3_c1: "Preferences, bookmarks & worship logs",
      tbl_r3_c2: "Local storage + optional private backup",
      tbl_no_share: "Never shared",
      priv_delete_b: "To delete your account or synced cloud records at any time, sign out and clear data in the app or email us directly at:",
      terms_h1: "Terms of Use",
      terms_sub: "Fair guidelines for personal, family, and Khatm group usage of Mihrabi.",
      term_1_t: "1. Scope of Use",
      term_1_b: "Mihrabi is provided as a free Islamic companion for personal and family non-commercial use to assist with daily worship, prayer schedules, and Quran reading.",
      term_2_t: "2. Prayer Times, Qibla & Hijri Accuracy",
      term_2_b: "We use rigorous astronomical algorithms for prayer times and Qibla bearing. Because local crescent sightings or official timetables may vary slightly, manual offset tools are provided and local authorities should be consulted when needed.",
      term_3_t: "3. Zakat Calculator & Educational Content",
      term_3_b: "The Zakat calculator and learning guides are provided for general educational assistance and do not replace qualified scholarly advice for complex financial or juristic cases.",
      term_4_t: "4. Collaborative Khatm Groups",
      term_4_b: "When creating or joining a Quran Khatm circle, share invite codes only with family or trusted participants and maintain respectful naming and conduct.",
      term_5_t: "5. Policy Updates & Improvements",
      term_5_b: "We continuously improve service accuracy and reliability and may update these policies as new features are introduced, always keeping disclosures transparent right here."
    },
    fr: {
      skip_content: "Aller au contenu principal",
      brand_name: "Mihrabi",
      brand_tagline: "Votre compagnon quotidien",
      nav_home: "Accueil",
      nav_features: "Fonctionnalités",
      nav_alerts: "Alertes intelligentes",
      nav_themes: "Thèmes",
      nav_faq: "FAQ",
      nav_privacy: "Confidentialité",
      nav_terms: "Conditions",
      cta_download: "Obtenir l'application",
      hero_eyebrow: "Version 2.0 • 100 % gratuit et sans publicité",
      hero_title_1: "Découvrez",
      hero_title_2: "— Votre compagnon apaisant de prière et d'adoration",
      hero_desc: "Une application islamique complète réunissant horaires astronomiques précis, alertes Adhan plein écran adaptatives, barre de temps restant en direct, Saint Coran, boussole Qibla, mosquées proches, Adhkar et suivi des adorations — hors ligne et sans publicité.",
      cta_download_android: "Télécharger pour Android",
      cta_explore: "Explorer les services",
      badge_adfree: "Zéro publicité",
      badge_offline: "Hors ligne",
      badge_privacy: "Vie privée respectée",
      badge_langs: "AR • EN • FR",
      mock_app_label: "Mihrabi • La Mecque",
      mock_next_prayer: "Prochaine prière : Maghrib",
      mock_bar_label: "Temps restant avant l'Adhan",
      tab_prayers: "Horaires",
      tab_alert: "Alerte Adhan",
      tab_quran: "Coran",
      tab_qibla: "Qibla",
      stat_ads: "Publicités ou traceurs",
      stat_tools: "Outils islamiques intégrés",
      stat_surahs: "Sourates avec audio & Khatm",
      stat_langs: "Langues prises en charge",
      features_eyebrow: "Tout en un seul sanctuaire numérique",
      features_title: "Une expérience complète, sereine et soignée",
      features_lead: "Mihrabi associe précision astronomique et design Material 3 apaisant, conçu pour fonctionner même sans connexion.",
      feat_1_title: "Horaires de prière précis",
      feat_1_desc: "Méthodes mondiales (Oum Al-Qura, LMW, Égyptienne, ISNA, Maroc), écoles Chafiite/Hanafite, ajustements manuels et mode Voyage.",
      feat_2_title: "Saint Coran et Khatm familial",
      feat_2_desc: "Lecture claire en police Amiri, recherche rapide, signets, récitations audio et cercles de Khatm partagés avec vos proches.",
      feat_3_title: "Boussole Qibla & Mosquées proches",
      feat_3_desc: "Direction exacte de la Kaaba avec compensation magnétique et découverte des mosquées à proximité.",
      feat_4_title: "Adhkar quotidiens & Tasbih",
      feat_4_desc: "Invocations du matin, du soir et d'après prière avec compteurs tactiles et Tasbih numérique.",
      feat_5_title: "Suivi des adorations & Ramadan",
      feat_5_desc: "Suivez vos prières, jeûnes, horaires de Suhoor et d'Iftar, avec sauvegarde cloud optionnelle.",
      feat_6_title: "Calendrier hégirien, Hadiths & Zakat",
      feat_6_desc: "Calendrier hégirien ajustable, recueil de Hadiths authentiques, 99 Noms d'Allah et calculateur de Zakat.",
      alerts_eyebrow: "Notifications à l'image de Mihrabi",
      alerts_title: "Alertes adaptatives et barre de temps restant",
      alerts_lead: "Les alertes s'adaptent intelligemment à votre téléphone tout en conservant le design émeraude et or de l'application.",
      alert_pt_1_t: "Affichage intelligent adaptatif :",
      alert_pt_1_d: "S'ouvre en plein écran lorsque le téléphone est verrouillé ou inactif, et en bannière compacte avec bouton Plein Écran dans une autre application.",
      alert_pt_2_t: "Compte à rebours en direct :",
      alert_pt_2_d: "Met à jour automatiquement le temps restant dans les rappels avant prière et la barre persistante.",
      alert_pt_3_t: "Barre visuelle de progression :",
      alert_pt_3_d: "Une barre dorée indique le pourcentage de temps restant jusqu'à la prochaine prière, configurable dans les paramètres.",
      notif_pre_eyebrow: "Préparez-vous • Mihrabi",
      notif_pre_badge: "Dans 14:32",
      notif_pre_title: "Adhan du Maghrib imminent (18:12)",
      notif_pre_sub: "Préparez-vous avec sérénité avant l'heure de la prière",
      notif_ongoing_eyebrow: "Mihrabi • Barre en direct",
      notif_ongoing_badge: "Silencieux • Mise à jour auto",
      notif_ongoing_title: "Prochaine prière : Isha (19:38)",
      notif_ongoing_prev: "Maghrib 18:12",
      notif_ongoing_next: "Isha 19:38",
      themes_eyebrow: "Personnalisez votre espace",
      themes_title: "Quatre palettes inspirées de l'architecture islamique",
      themes_lead: "Testez en direct les quatre thèmes de Mihrabi ainsi que les modes Clair et Sombre directement sur cette page.",
      pal_emerald: "Émeraude Andalouse",
      pal_gold: "Or du Désert",
      pal_sapphire: "Saphir Royal",
      pal_olive: "Olivier Sacré",
      faq_eyebrow: "Réponses claires et transparentes",
      faq_title: "Questions fréquentes",
      faq_1_q: "Mihrabi est-il vraiment gratuit et sans publicité ?",
      faq_1_a: "Oui, Mihrabi est 100 % gratuit et totalement exempt de publicités ou de traceurs commerciaux afin de préserver votre recueillement.",
      faq_2_q: "L'application fonctionne-t-elle hors ligne sans compte ?",
      faq_2_a: "Toutes les fonctions principales fonctionnent hors ligne sans inscription. La connexion Google est uniquement optionnelle pour la sauvegarde cloud et les groupes Khatm.",
      faq_3_q: "Comment mes données GPS sont-elles utilisées ?",
      faq_3_a: "La localisation sert uniquement aux horaires de prière, à la Qibla et aux mosquées proches. Vous pouvez choisir votre ville manuellement à tout moment.",
      faq_4_q: "Puis-je choisir entre plein écran et bannière compacte ?",
      faq_4_a: "Oui, trois modes sont disponibles dans les paramètres : Adaptatif intelligent, Plein écran prioritaire ou Bannière compacte uniquement.",
      cta_eyebrow: "Conçu pour Android 7.0+",
      cta_title: "Faites de Mihrabi votre compagnon à chaque prière",
      cta_desc: "Léger, rapide, pensé en Material 3 et totalement sans publicité ni distraction.",
      cta_privacy_review: "Consulter notre engagement confidentialité",
      cta_contact: "Contacter l'équipe Mihrabi",
      footer_about: "Un compagnon islamique complet réunissant horaires de prière, Saint Coran, Qibla, Adhkar et suivi des adorations sans publicité.",
      footer_col_app: "Application",
      footer_col_legal: "Mentions & Politiques",
      footer_col_contact: "Contact & Support",
      footer_data_safety: "Sécurité des données & suppression",
      footer_version: "Version 2.0 • Android",
      footer_copy: "© 2026 Application Mihrabi. Tous droits réservés.",
      footer_ayah: "« La prière demeure, pour les croyants, une prescription à des temps déterminés. »",
      legal_updated: "Dernière mise à jour : Version 2.0 • Décembre 2026",
      privacy_h1: "Politique de confidentialité",
      privacy_sub: "Transparence totale sur la protection de vos données dans Mihrabi.",
      priv_1_t: "1. Sans publicité ni vente de données",
      priv_1_b: "Mihrabi ne contient aucune publicité ni traceur commercial. Nous ne vendons ni ne partageons jamais vos données personnelles.",
      priv_2_t: "2. Données de localisation (GPS)",
      priv_2_b: "La localisation sert uniquement aux horaires de prière, à la Qibla et aux mosquées proches. Vous pouvez choisir votre ville manuellement à tout moment.",
      priv_3_t: "3. Stockage local et Cloud optionnel",
      priv_3_b: "Vos préférences et journaux sont stockés localement. La connexion Google optionnelle synchronise vos données de manière sécurisée et reste révocable.",
      priv_4_t: "4. Notifications locales",
      priv_4_b: "Les alertes de prière, rappels et la barre de temps restant sont programmés localement sur votre appareil sans transmission externe.",
      priv_5_t: "5. Services réseau à la demande",
      priv_5_b: "Les requêtes réseau ont lieu uniquement lors de la recherche de villes, des mosquées proches, des récitations audio ou de la synchronisation Khatm.",
      priv_table_t: "Résumé Sécurité des données (Google Play)",
      tbl_col_type: "Type de données",
      tbl_col_purpose: "Finalité",
      tbl_col_share: "Partage commercial",
      tbl_r1_c1: "Localisation approximative/précise (optionnelle)",
      tbl_r1_c2: "Horaires de prière, Qibla, mosquées proches",
      tbl_r2_c1: "Compte Google (optionnel)",
      tbl_r2_c2: "Sauvegarde cloud et cercles de Khatm",
      tbl_r3_c1: "Préférences, signets et journaux",
      tbl_r3_c2: "Stockage local + sauvegarde privée optionnelle",
      tbl_no_share: "Jamais partagé",
      priv_delete_b: "Pour demander la suppression de votre compte ou de vos données synchronisées à tout moment, déconnectez-vous dans l'application ou écrivez-nous à :",
      terms_h1: "Conditions d'utilisation",
      terms_sub: "Règles claires pour l'utilisation personnelle et familiale de Mihrabi.",
      term_1_t: "1. Champ d'utilisation",
      term_1_b: "Mihrabi est fourni gratuitement pour un usage personnel et familial non commercial afin de faciliter les adorations quotidiennes.",
      term_2_t: "2. Précision des horaires et de la Qibla",
      term_2_b: "Nous utilisons des formules astronomiques précises, mais des ajustements manuels sont fournis car les calendriers officiels ou l'observation lunaire peuvent varier localement.",
      term_3_t: "3. Calculateur Zakat et contenu éducatif",
      term_3_b: "Le calculateur de Zakat et les guides éducatifs sont fournis à titre indicatif et ne remplacent pas l'avis d'un savant qualifié.",
      term_4_t: "4. Cercles de Khatm collaboratifs",
      term_4_b: "Lors de la création d'un cercle de Khatm, partagez le code d'invitation uniquement avec vos proches de confiance.",
      term_5_t: "5. Mises à jour des politiques",
      term_5_b: "Nous améliorons continuellement l'application et pouvons mettre à jour ces politiques en toute transparence lors de l'ajout de nouvelles fonctions."
    }
  };

  let currentLang = "ar";
  let currentPreview = "prayers";
  let remainingSeconds = 5058; // 01:24:18 demo live countdown

  function safeStorageGet(key) {
    try {
      return window.localStorage.getItem(key);
    } catch {
      return null;
    }
  }

  function safeStorageSet(key, value) {
    try {
      window.localStorage.setItem(key, value);
    } catch {
      // Ignore storage quota or private mode restrictions
    }
  }

  function applyLanguage(lang) {
    if (!TRANSLATIONS[lang]) return;
    currentLang = lang;
    safeStorageSet(STORAGE_KEYS.lang, lang);

    const html = document.documentElement;
    html.lang = lang;
    html.dir = lang === "ar" ? "rtl" : "ltr";

    const dict = TRANSLATIONS[lang];
    document.querySelectorAll("[data-i18n]").forEach((el) => {
      const key = el.getAttribute("data-i18n");
      if (key && Object.prototype.hasOwnProperty.call(dict, key)) {
        el.textContent = dict[key];
      }
    });

    const page = document.body.getAttribute("data-page") || "home";
    if (PAGE_TITLES[page] && PAGE_TITLES[page][lang]) {
      document.title = PAGE_TITLES[page][lang];
    }

    document.querySelectorAll(".lang-btn").forEach((btn) => {
      btn.setAttribute("aria-pressed", btn.getAttribute("data-lang") === lang ? "true" : "false");
    });

    renderPhonePreview(currentPreview);
  }

  function applyTheme(theme) {
    const resolved = theme === "dark" ? "dark" : "light";
    document.documentElement.setAttribute("data-theme", resolved);
    safeStorageSet(STORAGE_KEYS.theme, resolved);
    const toggle = document.getElementById("theme-toggle");
    if (toggle) {
      toggle.setAttribute("aria-pressed", resolved === "dark" ? "true" : "false");
    }
  }

  function applyPalette(palette) {
    const allowed = ["emerald", "gold", "sapphire", "olive"];
    const resolved = allowed.includes(palette) ? palette : "emerald";
    document.documentElement.setAttribute("data-palette", resolved);
    safeStorageSet(STORAGE_KEYS.palette, resolved);
    document.querySelectorAll("[data-palette-choice]").forEach((btn) => {
      btn.setAttribute(
        "aria-pressed",
        btn.getAttribute("data-palette-choice") === resolved ? "true" : "false"
      );
    });
  }

  function el(tag, className, text) {
    const node = document.createElement(tag);
    if (className) node.className = className;
    if (typeof text === "string") node.textContent = text;
    return node;
  }

  function renderPhonePreview(tab) {
    const panel = document.getElementById("phone-panel");
    if (!panel) return;
    currentPreview = tab;

    document.querySelectorAll(".phone-tab-btn").forEach((btn) => {
      btn.setAttribute("aria-selected", btn.getAttribute("data-preview") === tab ? "true" : "false");
    });

    panel.replaceChildren();

    if (tab === "prayers") {
      const prayers = {
        ar: [
          ["الفجر", "05:18", false],
          ["الظهر", "12:24", false],
          ["العصر", "15:46", false],
          ["المغرب", "18:12", true],
          ["العشاء", "19:38", false]
        ],
        en: [
          ["Fajr", "05:18", false],
          ["Dhuhr", "12:24", false],
          ["Asr", "15:46", false],
          ["Maghrib", "18:12", true],
          ["Isha", "19:38", false]
        ],
        fr: [
          ["Fajr", "05:18", false],
          ["Dhuhr", "12:24", false],
          ["Asr", "15:46", false],
          ["Maghrib", "18:12", true],
          ["Isha", "19:38", false]
        ]
      }[currentLang];

      const list = el("div", "prayer-list-mini phone-panel-enter");
      prayers.forEach(([name, time, active]) => {
        const row = el("div", active ? "prayer-row-mini active" : "prayer-row-mini");
        row.appendChild(el("span", "", name));
        row.appendChild(el("span", "", time));
        list.appendChild(row);
      });
      panel.appendChild(list);
      return;
    }

    if (tab === "alert") {
      const copy = {
        ar: {
          eyebrow: "محرابي • تنبيه الأذان",
          title: "حان الآن موعد صلاة المغرب",
          sub: "حَيَّ عَلَى الصَّلَاةِ • حَيَّ عَلَى الْفَلَاحِ",
          b1: "فتح بملء الشاشة",
          b2: "إيقاف الصوت"
        },
        en: {
          eyebrow: "Mihrabi • Prayer Alert",
          title: "Time for Maghrib Prayer",
          sub: "Come to Prayer • Come to Success",
          b1: "Open Full Screen",
          b2: "Stop Audio"
        },
        fr: {
          eyebrow: "Mihrabi • Alerte Adhan",
          title: "Heure de la prière du Maghrib",
          sub: "Venez à la prière • Venez à la réussite",
          b1: "Plein écran",
          b2: "Arrêter l'audio"
        }
      }[currentLang];

      const box = el("div", "phone-alert-card phone-panel-enter");
      box.appendChild(el("div", "phone-eyebrow", copy.eyebrow));
      box.appendChild(el("div", "notif-mock-title", copy.title));
      box.appendChild(el("div", "notif-mock-sub", copy.sub));
      const actions = el("div", "phone-alert-actions");
      actions.appendChild(el("div", "phone-chip-gold", copy.b1));
      actions.appendChild(el("div", "phone-chip-ghost", copy.b2));
      box.appendChild(actions);
      panel.appendChild(box);
      return;
    }

    if (tab === "quran") {
      const copy = {
        ar: {
          eyebrow: "سورة الفاتحة • مكية • ٧ آيات",
          ayah: "بِسْمِ اللَّهِ الرَّحْمَٰنِ الرَّحِيمِ ۝ الْحَمْدُ لِلَّهِ رَبِّ الْعَالَمِينَ",
          sub: "متابعة الختم العائلي • الجزء ١٤"
        },
        en: {
          eyebrow: "Surah Al-Fatihah • 7 Ayahs",
          ayah: "بِسْمِ اللَّهِ الرَّحْمَٰنِ الرَّحِيمِ ۝ الْحَمْدُ لِلَّهِ رَبِّ الْعَالَمِينَ",
          sub: "Family Khatm Circle • Juz 14"
        },
        fr: {
          eyebrow: "Sourate Al-Fatiha • 7 Versets",
          ayah: "بِسْمِ اللَّهِ الرَّحْمَٰنِ الرَّحِيمِ ۝ الْحَمْدُ لِلَّهِ رَبِّ الْعَالَمِينَ",
          sub: "Cercle de Khatm familial • Juz 14"
        }
      }[currentLang];

      const box = el("div", "phone-alert-card phone-panel-enter");
      box.appendChild(el("div", "phone-eyebrow", copy.eyebrow));
      const ayah = el("div", "quran-serif phone-quran-ayah", copy.ayah);
      box.appendChild(ayah);
      box.appendChild(el("div", "notif-mock-sub", copy.sub));
      panel.appendChild(box);
      return;
    }

    if (tab === "qibla") {
      const copy = {
        ar: {
          eyebrow: "بوصلة القبلة الدقيقة",
          deg: "اتجاه الكعبة المشرفة: 94.6° شرقاً",
          sub: "أقرب مسجد: مسجد النور — 320 متر"
        },
        en: {
          eyebrow: "Precision Qibla Compass",
          deg: "Kaaba Bearing: 94.6° East",
          sub: "Nearest Mosque: Al-Noor Mosque — 320m"
        },
        fr: {
          eyebrow: "Boussole Qibla précise",
          deg: "Direction de la Kaaba : 94,6° Est",
          sub: "Mosquée la plus proche : Al-Noor — 320 m"
        }
      }[currentLang];

      const box = el("div", "phone-alert-card phone-panel-enter");
      box.appendChild(el("div", "phone-eyebrow", copy.eyebrow));

      const dial = el("div", "qibla-dial");
      const svgNS = "http://www.w3.org/2000/svg";
      const svg = document.createElementNS(svgNS, "svg");
      svg.setAttribute("width", "38");
      svg.setAttribute("height", "38");
      svg.setAttribute("viewBox", "0 0 24 24");
      svg.setAttribute("aria-hidden", "true");
      svg.setAttribute("class", "qibla-needle");
      const poly = document.createElementNS(svgNS, "polygon");
      poly.setAttribute("points", "12 2 15.5 14 12 11.5 8.5 14 12 2");
      poly.setAttribute("fill", "#F4D891");
      const tail = document.createElementNS(svgNS, "polygon");
      tail.setAttribute("points", "12 22 14.5 14 12 15.5 9.5 14 12 22");
      tail.setAttribute("fill", "rgba(74, 210, 164, 0.7)");
      svg.appendChild(poly);
      svg.appendChild(tail);
      dial.appendChild(svg);
      box.appendChild(dial);

      box.appendChild(el("div", "notif-mock-title", copy.deg));
      box.appendChild(el("div", "notif-mock-sub", copy.sub));
      panel.appendChild(box);
    }
  }

  function startLivePreviewClock() {
    const countdownEl = document.getElementById("mock-countdown");
    const clockEl = document.getElementById("mock-clock");
    const barFill = document.getElementById("mock-bar-fill");
    const barPct = document.getElementById("mock-bar-percent");
    const progressEl = document.getElementById("mock-progressbar");
    if (!countdownEl) return;

    const totalIntervalSec = 7440; // ~2h04m demo prayer window

    const tick = () => {
      const now = new Date();
      if (clockEl) {
        clockEl.textContent = now.toLocaleTimeString([], { hour: "2-digit", minute: "2-digit", hour12: false });
      }
      remainingSeconds = remainingSeconds > 1 ? remainingSeconds - 1 : 5058;
      const hrs = String(Math.floor(remainingSeconds / 3600)).padStart(2, "0");
      const mins = String(Math.floor((remainingSeconds % 3600) / 60)).padStart(2, "0");
      const secs = String(remainingSeconds % 60).padStart(2, "0");
      countdownEl.textContent = `${hrs}:${mins}:${secs}`;

      const pct = Math.max(5, Math.min(98, Math.round((remainingSeconds / totalIntervalSec) * 100)));
      if (barFill) barFill.style.width = `${pct}%`;
      if (barPct) barPct.textContent = `${pct}%`;
      if (progressEl) progressEl.setAttribute("aria-valuenow", String(pct));
    };

    tick();
    window.setInterval(tick, 1000);
  }

  function initFaqAccordion() {
    document.querySelectorAll(".faq-trigger").forEach((trigger) => {
      trigger.addEventListener("click", () => {
        const expanded = trigger.getAttribute("aria-expanded") === "true";
        const panelId = trigger.getAttribute("aria-controls");
        const panel = panelId ? document.getElementById(panelId) : null;
        trigger.setAttribute("aria-expanded", expanded ? "false" : "true");
        if (panel) panel.hidden = expanded;
      });
    });
  }

  function initMobileDrawer() {
    const drawer = document.getElementById("mobile-drawer");
    const openBtn = document.getElementById("menu-open");
    const closeBtn = document.getElementById("menu-close");
    const backdrop = document.getElementById("menu-backdrop");
    if (!drawer || !openBtn) return;

    const setOpen = (isOpen) => {
      drawer.classList.toggle("open", isOpen);
      drawer.setAttribute("aria-hidden", isOpen ? "false" : "true");
      openBtn.setAttribute("aria-expanded", isOpen ? "true" : "false");
      if (isOpen && closeBtn) closeBtn.focus();
      if (!isOpen) openBtn.focus();
    };

    openBtn.addEventListener("click", () => setOpen(true));
    if (closeBtn) closeBtn.addEventListener("click", () => setOpen(false));
    if (backdrop) backdrop.addEventListener("click", () => setOpen(false));
    drawer.querySelectorAll("a").forEach((link) => {
      link.addEventListener("click", () => setOpen(false));
    });
    document.addEventListener("keydown", (event) => {
      if (event.key === "Escape" && drawer.classList.contains("open")) {
        setOpen(false);
      }
    });
  }

  function prefersReducedMotion() {
    return Boolean(window.matchMedia && window.matchMedia("(prefers-reduced-motion: reduce)").matches);
  }

  function initScrollProgressAndHeader() {
    const header = document.querySelector(".site-header");
    if (!header) return;

    const progress = el("div", "scroll-progress");
    progress.setAttribute("aria-hidden", "true");
    header.appendChild(progress);

    let ticking = false;
    const update = () => {
      const scrollTop = window.scrollY || document.documentElement.scrollTop || 0;
      header.classList.toggle("is-scrolled", scrollTop > 20);
      const maxScroll = document.documentElement.scrollHeight - window.innerHeight;
      const ratio = maxScroll > 0 ? Math.min(1, Math.max(0, scrollTop / maxScroll)) : 0;
      progress.style.transform = `scaleX(${ratio.toFixed(4)})`;
      ticking = false;
    };

    const onScroll = () => {
      if (!ticking) {
        ticking = true;
        window.requestAnimationFrame(update);
      }
    };

    update();
    window.addEventListener("scroll", onScroll, { passive: true });
    window.addEventListener("resize", onScroll, { passive: true });
  }

  function initScrollReveals() {
    if (prefersReducedMotion() || typeof IntersectionObserver === "undefined") {
      return;
    }

    document.documentElement.classList.add("reveal-ready");

    const groups = [
      { selector: ".section-header", className: "reveal", stagger: false },
      { selector: ".stat-item", className: "reveal", stagger: true },
      { selector: ".features-grid .card", className: "reveal", stagger: true },
      { selector: ".checklist li", className: "reveal", stagger: true },
      { selector: ".notif-mock", className: "reveal-scale", stagger: true },
      { selector: ".palette-btn", className: "reveal", stagger: true },
      { selector: ".faq-item", className: "reveal", stagger: true },
      { selector: ".cta-banner", className: "reveal-scale", stagger: false },
      { selector: ".legal-card", className: "reveal", stagger: true }
    ];

    const targets = [];
    groups.forEach(({ selector, className, stagger }) => {
      document.querySelectorAll(selector).forEach((node, idx) => {
        node.classList.add(className);
        if (stagger) {
          const delayStep = (idx % 6) + 1;
          node.classList.add(`reveal-delay-${delayStep}`);
        }
        targets.push(node);
      });
    });

    const observer = new IntersectionObserver(
      (entries) => {
        entries.forEach((entry) => {
          if (entry.isIntersecting) {
            entry.target.classList.add("is-visible");
            observer.unobserve(entry.target);
          }
        });
      },
      { threshold: 0.12, rootMargin: "0px 0px -36px 0px" }
    );

    targets.forEach((node) => observer.observe(node));
  }

  function initStatCounters() {
    if (prefersReducedMotion() || typeof IntersectionObserver === "undefined") {
      return;
    }
    const ribbon = document.querySelector(".stats-ribbon");
    if (!ribbon) return;

    const counters = Array.from(ribbon.querySelectorAll(".stat-value"))
      .map((node) => {
        const raw = (node.textContent || "").trim();
        const match = raw.match(/^([+]?)(\d+)([%]?)$/);
        if (!match) return null;
        return {
          node,
          prefix: match[1],
          target: parseInt(match[2], 10),
          suffix: match[3]
        };
      })
      .filter(Boolean);

    if (!counters.length) return;

    const animateAll = () => {
      const duration = 900;
      const start = performance.now();
      const step = (now) => {
        const t = Math.min(1, (now - start) / duration);
        const eased = 1 - Math.pow(1 - t, 3);
        counters.forEach(({ node, prefix, target, suffix }) => {
          const val = Math.round(target * eased);
          node.textContent = `${prefix}${val}${suffix}`;
        });
        if (t < 1) window.requestAnimationFrame(step);
      };
      window.requestAnimationFrame(step);
    };

    const observer = new IntersectionObserver(
      (entries) => {
        if (entries.some((e) => e.isIntersecting)) {
          animateAll();
          observer.disconnect();
        }
      },
      { threshold: 0.35 }
    );
    observer.observe(ribbon);
  }

  document.addEventListener("DOMContentLoaded", () => {
    const savedTheme = safeStorageGet(STORAGE_KEYS.theme);
    const prefersDark = window.matchMedia && window.matchMedia("(prefers-color-scheme: dark)").matches;
    applyTheme(savedTheme || (prefersDark ? "dark" : "light"));

    const savedPalette = safeStorageGet(STORAGE_KEYS.palette) || "emerald";
    applyPalette(savedPalette);

    const savedLang = safeStorageGet(STORAGE_KEYS.lang) || "ar";
    applyLanguage(savedLang);

    document.querySelectorAll(".lang-btn").forEach((btn) => {
      btn.addEventListener("click", () => {
        const lang = btn.getAttribute("data-lang");
        if (lang) applyLanguage(lang);
      });
    });

    const themeToggle = document.getElementById("theme-toggle");
    if (themeToggle) {
      themeToggle.addEventListener("click", () => {
        const next = document.documentElement.getAttribute("data-theme") === "dark" ? "light" : "dark";
        applyTheme(next);
      });
    }

    document.querySelectorAll("[data-palette-choice]").forEach((btn) => {
      btn.addEventListener("click", () => {
        const choice = btn.getAttribute("data-palette-choice");
        if (choice) applyPalette(choice);
      });
    });

    document.querySelectorAll(".phone-tab-btn").forEach((btn) => {
      btn.addEventListener("click", () => {
        const preview = btn.getAttribute("data-preview");
        if (preview) renderPhonePreview(preview);
      });
    });

    initFaqAccordion();
    initMobileDrawer();
    startLivePreviewClock();
    initScrollProgressAndHeader();
    initScrollReveals();
    initStatCounters();
  });
})();
