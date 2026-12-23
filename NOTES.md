# حالة الشغل — تطبيق شمعة الإداري

## خلص
- سورس كامل (29 ملف Kotlin) + الثيم + الشاشات السبع، بيبني debug وrelease.
- `app-release-unsigned.apk` 12.1MB + `app-debug.apk` 20.6MB (في build/outputs/apk).
- **Paparazzi شغال**: `gradle :app:recordPaparazziDebug` بيرندر على الـJVM.
  لقطات حالية: login night/day/error + empty/error states في `app/src/test/snapshots/images/`.
- README + .gitignore + NOTES + git repo محلي + bundle في /downloads.
- الـAPK اتفحص بـaapt2: الباكدج/الإصدار/الاسم/minSdk سليمين.

## الخطوة الجاية بالترتيب
1. **تجهيز الشاشات للرندر ببيانات**: فكّل كل شاشة لـ`XScreen` (بتجيب البيانات) + `XContent(data, callbacks)`
   (بترسم بس). بعدها في `ScreenshotTest` حط بيانات وهمية (providers/orders/reports/feed) وارندر
   الشاشات السبعة نهار وليل. **مفيش أي لمس للسيرفر أو الداتابيز في المسار ده.**
2. **إصلاح العيوب اللي بانة**: زرار «دخول» يبقى بعرض الكارت · أيقونة الشمعة في الوضع النهاري
   محتاجة نسخة فاتحة أو هالة أهدى.
3. **تشغيل فعلي قراءة-بس** (موافقة من main): جلسة مالك من المتصفح السحابي على shamaa.pages.dev
   (الخزنة بتملّي الباسورد)، وبعدها REST بنفس استعلامات `Repo.kt` للتأكد من الأعمدة/الحالات.
   **ممنوع أي كتابة.**
4. **إعادة بناء** الـAPK بعد الإصلاحات + إرسال الـunsigned لوكيل تطبيق شمعة يوقّع/يرفع/يعمل الريبو
   (main قال: متعملش انت حاجة في مسار التوقيع/الريبو).

## ملاحظات تقنية
- البناء: JDK17 في ~/jdk-17*, SDK في ~/android-sdk, Gradle في ~/gradle-8.7.
- لازم `org.gradle.jvmargs=-Xmx1150m` + `--no-daemon` + `org.gradle.workers.max=1` وإلا الـdaemon بيتقتل (OOM).
- بناء كامل ~1:40 · Paparazzi ~3:00. شغّلهم nohup + log وpoll.
- `provider_documents` موجود (401 للزائر = موجود). `deposit_claims` فيها proof_path/proof_name/transfer_date.
- حالات الطلب: new/accepted/declined/cancelled/completed (+queued). حالات العربون: waiting/confirmed/rejected.
- RPCs: set_provider_verified{p_provider,p_verified} · review_provider_verification{p_provider,p_ok,p_reason}
  · decide_deposit{p_claim,p_ok,p_reason} · claim_owner_role{}.
