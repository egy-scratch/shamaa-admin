# حالة الشغل — تطبيق شمعة الإداري

## خلص
- سورس كامل (28 ملف Kotlin) + الثيم + الشاشات السبع، بيبني debug وrelease.
- `app-debug.apk` (20.6MB) و`app-release-unsigned.apk` (12.1MB) في build/outputs/apk.
- README + .gitignore + git repo محلي + bundle في /downloads.
- الـAPK اتفحص بـaapt2: الباكدج/الإصدار/الاسم/minSdk سليمين.

## الخطوة الجاية (بالأولوية)
1. **فحص بصري:** مفيش إمولاتور (2GB RAM، 1 CPU). جرّب Paparazzi أو Robolectric NATIVE graphics
   في **نسخة منفصلة** من المشروع عشان الشجرة الأساسية تفضل سليمة. الشاشات المطلوب رندرها:
   الدخول، نظرة عامة، المزوّدين، صفحة مزوّد، طلبات التوثيق، الطلبات، تفاصيل طلب، التقارير،
   الإعدادات — نهار وليل، 390×844.
2. **تشغيل فعلي قراءة-بس:** جلسة مالك من المتصفح السحابي على shamaa.pages.dev (الخزنة بتملّي
   الباسورد)، وبعدها استدعاء REST بنفس الاستعلامات اللي في Repo.kt للتأكد إن الأعمدة والحالات
   مطابقة. **مفيش أي كتابة.**
3. **إصلاح أي عيب يطلع من (1) و(2).**
4. **التوقيع والرفع** عند وكيل تطبيق شمعة + الريبو egy-scratch/shamaa-admin.

## ملاحظات تقنية
- البناء على الجهاز: JDK17 في ~/jdk-17*, SDK في ~/android-sdk, Gradle في ~/gradle-8.7.
- لازم `org.gradle.jvmargs=-Xmx1150m` + `--no-daemon` + `org.gradle.workers.max=1` وإلا الـdaemon بيتقتل (OOM).
- البناء الكامل بياخد ~1:40. شغّله nohup + log واعمل poll بدل ما تستنى في نفس الكول.
- `provider_documents` موجود على السيرفر (401 للزائر = موجود). `deposit_claims` فيها proof_path/proof_name/transfer_date.
- حالات الطلب: new/accepted/declined/cancelled/completed (+queued). حالات العربون: waiting/confirmed/rejected.
- RPCs: set_provider_verified{p_provider,p_verified} · review_provider_verification{p_provider,p_ok,p_reason}
  · decide_deposit{p_claim,p_ok,p_reason} · claim_owner_role{}.
