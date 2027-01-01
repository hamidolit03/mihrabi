# موقع تطبيق محرابي (Mihrabi Official Website)

موقع إلكتروني تعريفي وقانوني متكامل لتطبيق **محرابي (Mihrabi)** مبني وفق معايير الويب الحديثة بدون أي مكتبات ثقيلة.

## محتويات المجلد (`.aistudio/website/`)

- `index.html` — الصفحة الرئيسية التعريفية مع معاينة تفاعلية حية للتطبيق، مبدّل اللغات (AR/EN/FR)، المظهر الفاتح/الداكن، واللوحات اللونية الأربع.
- `privacy.html` — صفحة سياسة الخصوصية المتوافقة مع متطلبات Google Play Data Safety وطلبات حذف الحساب.
- `terms.html` — صفحة شروط الاستخدام.
- `styles.css` — نظام تصميم متجاوب يدعم RTL/LTR بالكامل ومعايير التباين WCAG 2.1 AA وتقليل الحركة `prefers-reduced-motion`.
- `app.js` — منطق التفاعل والترجمة الفورية والعدّاد التنازلي وشريط الوقت المتبقي بشكل آمن (`textContent`).
- `manifest.webmanifest` — ملف PWA Web App Manifest.
- `robots.txt` و `sitemap.xml` — ملفات تحسين محركات البحث (SEO).
- `assets/logo.svg` و `assets/pattern.svg` — الهوية البصرية والشعار بنسق SVG عالي الدقة.

## النشر السريع

يمكن رفع مجلد `.aistudio/website` مباشرةً دون الحاجة لأي خطوة بناء (Zero-Build) إلى:
- **Firebase Hosting** (`"public": ".aistudio/website"`)
- **GitHub Pages** / **Cloudflare Pages** / **Netlify** / **Vercel**
