# شمعة — الإدارة (Shamaa Admin)

تطبيق أندرويد إداري منفصل لشمعة، للمالك فقط. Kotlin + Jetpack Compose، بيقرأ ويكتب على نفس
قاعدة بيانات شمعة (Supabase) من خلال صلاحيات السيرفر (RLS + RPCs) — مفيش أي مفتاح سيرفر جوه التطبيق.

- **الباكدج:** `com.egywarsha.shamaa.admin`
- **الاسم الظاهر:** شمعة — الإدارة
- **أقل إصدار مدعوم:** أندرويد 8.0 (API 26) · **الهدف:** API 34
- **الإصدار:** 1.0.0 (versionCode 1)
- **نفس توقيع تطبيق العرسان** (نفس الـkeystore) — التوقيع بيتم بره الريبو.

## الشاشات

| الشاشة | إيه فيها |
| --- | --- |
| نظرة عامة | طلبات النهاردة/الأسبوع/الشهر، قيمة الحجوزات المؤكدة، عمولة شمعة ٥٪، العربون المؤكد والمستني، اشتراكات قربت تخلص، آخر الطلبات |
| المزوّدين | قايمة بحث وفلترة (موثّق/غير موثّق/موقوف)، صفحة مزوّد: بياناته، أوراقه، حجوزاته، إيراداته، تقييماته، خدماتة + توثيق/إلغاء توثيق وإيقاف/تفعيل |
| طلبات التوثيق | أوراق `provider_documents` مجمّعة بالمزوّد، معاينة الصور (روابط موقّعة من بكت خاص)، اعتماد أو رفض بسبب عبر `review_provider_verification` |
| الطلبات | كل الطلبات بفلترة حالة + بحث، صفحة طلب: البنود، الإجمالي والعربون والعمولة، تحويلات العربون (تأكيد/رفض عبر `decide_deposit`)، المدفوعات، المحادثة |
| التقارير | إيراد شهري ومخطط، عمولة، معدل القبول/الرفض، أفضل المزوّدين، أفضل المدن |
| الإشعارات | خلاصة النشاط (طلبات/مزوّدين/تحويلات) + إشعار محلي مع المزامنة |
| الإعدادات | حساب المالك، الوضع الليلي/النهاري، نسخة التطبيق، تسجيل خروج |

## البيانات (Supabase)

- المشروع: `yrbnlwybvqqqxyippfur.supabase.co` — المفتاح العام (publishable) بس.
- الدخول: `/auth/v1/token?grant_type=password`، وبعدها بيتأكد إن `profiles.role = owner`
  (ولو مش مالك بيجرّب `claim_owner_role` وبعدها يقفل الجلسة ويقول «مش حساب إدارة»).
- جداول مستخدمة: `profiles, providers, categories, provider_items, requests, request_items,
  payments, deposit_claims, provider_charges, reviews, provider_documents, request_messages`.
- RPCs إدارية: `set_provider_verified, review_provider_verification, decide_deposit,
  claim_owner_role, expire_stale_requests`.
- بكتات خاصة: `provider-docs` (أوراق التوثيق)، `deposit-proofs` (إثبات تحويل العربون) —
  بتتقرا بروابط موقّعة ١٥ دقيقة.

## البناء

محتاج **JDK 17** + **Android SDK 34** (build-tools 34.0.0) + **Gradle 8.7**.

```bash
# 1) سجّل مسار الـSDK
echo "sdk.dir=/path/to/android-sdk" > local.properties

# 2) نسخة تجريبية (بتتثبّت على أي جهاز)
gradle assembleDebug
# app/build/outputs/apk/debug/app-debug.apk

# 3) نسخة الإصدار (غير موقّعة — لازم تتوقّع قبل التثبيت)
gradle assembleRelease
# app/build/outputs/apk/release/app-release-unsigned.apk
```

## التوقيع

التوقيع بنفس مفتاح تطبيق العرسان. المفتاح وكلمات السر **مش في الريبو** ومش في أي رسالة.
لو حطيت `keystore.properties` في جذر المشروع بالشكل ده، الـbuild هيوقّع تلقائي:

```properties
storeFile=/absolute/path/to/shamaa-release.jks
storePassword=…
keyAlias=…
keyPassword=…
```

أو يدوي بعد البناء:

```bash
zipalign -f 4 app-release-unsigned.apk app-release-aligned.apk
apksigner sign --ks shamaa-release.jks --ks-key-alias <alias> \
  --out shamaa-admin-1.0.0.apk app-release-aligned.apk
apksigner verify --print-certs shamaa-admin-1.0.0.apk
```

## ملاحظات معروفة

- **الإشعارات:** تنبيه محلي مع مزامنة كل ٣٠ ثانية والتطبيق مفتوح. الإشعار والتطبيق مقفول
  محتاج FCM من السيرفر (مش مفعّل) — التفاصيل في تقرير التسليم.
- **الوضع النهاري:** ألوان مشتقة من هوية شمعة، محتاجة مراجعة بصرية على الجهاز.
- **إثبات العربون:** بيتعرض من `deposit_claims.proof_path` في بكت `deposit-proofs`.
