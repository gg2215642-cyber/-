# Moumou Gardien — نسخة البداية

اسم المؤسسة: المستشفى الجامعي الحكيم ابن باديس – قسنطينة  
اسم التطبيق: Moumou Gardien  
معرّف Android: `dz.chu.constantine.moumougardien`

## ما تحتويه هذه النسخة
- مشروع Android أولي بلغة Kotlin وواجهة Jetpack Compose.
- واجهة عربية أولية.
- تعريف الأفواج الخمسة والمناصب الثمانية.
- نموذج بيانات للأعوان والتعيينات.
- دالة أولية لتوزيع الأعوان على المناصب.

## ما لم يُفعّل بعد
- تسجيل الدخول وإدارة الحسابات والصلاحيات.
- الربط الفعلي مع Firestore والمزامنة بين الهواتف.
- إدارة العطل والغيابات.
- التدوير العادل الكامل اعتماداً على سجل التعيينات.
- تصدير PDF وExcel واللغة الفرنسية.
- لا يوجد APK مبني أو مختبر في هذه الحزمة.

## فتح المشروع
1. افتح Android Studio واختر Open.
2. اختر مجلد `MoumouGardien`.
3. نزّل ملف `google-services.json` من إعدادات تطبيق Android في Firebase.
4. ضعه داخل مجلد `app/` بجانب `build.gradle.kts`.
5. نفّذ Gradle Sync ثم شغّل التطبيق على هاتف أو محاكي.

تنبيه أمني: لا ترسل كلمة مرور Gmail أو Firebase لأي شخص. ملف `google-services.json` لا يحتوي على كلمة مرور حسابك، لكن لا تنشره علناً.


## بناء APK من الهاتف عبر GitHub Actions
1. أنشئ مستودعاً جديداً على GitHub وارفع محتويات هذا المشروع إليه.
2. في المستودع افتح Settings > Secrets and variables > Actions > New repository secret.
3. اسم السر: `FIREBASE_JSON_B64`. القيمة هي محتوى ملف `google-services.json` بعد تحويله إلى Base64. لا تضع كلمة مرور حسابك.
4. افتح Actions ثم سير عمل `Build Moumou Gardien APK` واضغط Run workflow.
5. بعد نجاح البناء، افتح نتيجة التشغيل وحمّل artifact باسم `Moumou-Gardien-debug-apk` ثم فك ضغطه للحصول على APK.

هذا سير عمل بناء أولي؛ قد نحتاج إلى معالجة أخطاء Gradle أو إعدادات Android إذا ظهرت أثناء أول بناء.
