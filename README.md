# عالم الكتب — Books World

<div dir="rtl">

## الفكرة

دفتر قراءة محلي يعينك على الالتزام كل يوم: هدف صفحات يومي، وتسجيل بضغطة واحدة، ونجمة لكل يوم تبلغ فيه هدفك، وسلسلة أيام تُحسب تلقائياً، وأيام راحة شهرية لا تكسر السلسلة. ومكتبة تحفظ كتبك بأغلفتها وتقدّمك فيها، وتقييمات واقتباسات، وبطاقة قراءة تشاركها، وتقويم إنجازات هجري أو ميلادي.

كل شيء يجري على جهازك: لا حساب، ولا خادم، ولا إعلان، ولا تحليلات، ولا صلاحية إنترنت. ويمكنك أخذ نسخة احتياطية بملف واحد تختاره أنت عبر منتقي النظام، واستعادتها متى شئت.

## ما يجده المستخدم

- بطاقة تقدّم دائرية في الرئيسية تُظهر المقروء اليوم من الهدف والمتبقي عليه.
- أزرار سريعة لتسجيل الصفحات، مع اختيار الكتاب عند تعدّد الكتب قيد القراءة.
- سلسلة الأيام وأيام الراحة المتبقية هذا الشهر، وتُحسب من الجلسات لا من أرقام مخزّنة.
- جلسة القراءة قابلة للتصحيح: تراجع فوري بعد التسجيل، وتعديل عدد الصفحات أو تاريخها، وحذف مع إمكانية الاستعادة.
- مكتبة فيها البحث والتصفية حسب الحالة، وغلاف من الكاميرا أو من صور الجهاز.
- تقييم بالنجوم مع معايير اختيارية، واقتباسات لكل كتاب وصفحة اقتباسات جامعة.
- بطاقة قراءة تُشارك عبر قائمة النظام أو تُحفظ في المعرض.
- تقويم إنجازات شهري بعلامات الاكتمال والجزئي والراحة، وسجل قراءة كامل.
- إعدادات الثيم وهدف الصفحات وأيام الراحة ونوع التقويم والتذكير اليومي.
- حصيلة سنة كاملة بأرقامها ورسومها وبطاقة مشاركة، ورفّا «لاحقاً» و«لم أكمله» ووسوم حرّة لكل كتاب.
- ويدجت للشاشة الرئيسية بسلسلتك وكتابك الجاري، ومؤقت جلسة قراءة داخل شاشة الكتاب.

## البيانات والخصوصية

تُخزَّن الكتب والجلسات والاقتباسات والتقييمات في قاعدة بيانات محلية، والأغلفة في ملفات التطبيق الخاصة، والإعدادات في مخزن محلي. لا يغادر شيء جهازك إلا حين تختار أنت مشاركة بطاقة أو حفظ نسخة احتياطية. ملف النسخة غير مشفّر، فاحفظه في مكان آمن.

التفاصيل الكاملة في ملف الخصوصية داخل مجلد الوثائق.

## الرخصة

هذا التطبيق حر ومفتوح المصدر برخصة رخصة جنو العمومية العامة الإصدار الثالث. حقوق النشر محفوظة لصاحب الحساب سنة ألفين وستة وعشرين.

## كيف تبني المشروع من المصدر

تحتاج إلى جافا سبعة عشر، وحزمة تطوير أندرويد تحتوي المنصة السادسة والثلاثين. ثم من مجلد المشروع:

```bash
./gradlew test
./gradlew assembleGithubDebug
```

وتجد الناتج في مجلد مخرجات الوحدة باسم النمط. وللنسخة التي تُنشر على المتجر استخدم المهمة المقابلة للنمط الثاني.

لا يحتوي المستودع أي مفاتيح توقيع؛ التوقيع في الإصدارات الرسمية يتم بملف إعدادات محلي مستثنى من التتبع.

## الدعم

إن أفادك التطبيق ووددت دعم المشروع، فاستخدم رابط الدعم المباشر:
https://paypal.me/Midroid5G

@midroid5G · 2026

</div>

## English

Books World is a fully local reading journal for Android: a daily page goal, one-tap logging, a star for every completed day, a streak with monthly rest days that do not break it, a library with covers, ratings, quotes, a shareable reading card, a Gregorian/Hijri achievements calendar, a year recap with a shareable card, Later/Unfinished shelves with tags, a home-screen widget, a reading timer, and a single-file JSON backup through the system file picker.

Everything stays on the device: no accounts, no server, no ads, no analytics, and no internet permission. Built with Kotlin, Jetpack Compose and Room; Arabic first with a full English fallback.

### Build

Requirements: JDK 17 and an Android SDK with platform 36.

```bash
./gradlew test
./gradlew assembleGithubDebug
```

The debug APK is written under the module build output directory. The `play` flavor ships without the in-app support link; both flavors share the same application id.

### Data and permissions

Books, sessions, quotes and ratings live in a local Room database, covers in the app's private files, settings in DataStore. The camera is used only to photograph a cover, notifications only for the optional daily reminder, and the gallery save uses MediaStore. Backups are written by the user through the system picker and are not encrypted.

### License

GPL-3.0. Copyright (C) 2026 @midroid5G.

### Support

You can support the project directly at https://paypal.me/Midroid5G or via @midroid5G.

Books World · @midroid5G · 2026
