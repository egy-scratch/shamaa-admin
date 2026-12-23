package com.egywarsha.shamaa.admin.core

/**
 * ثوابت الاتصال بهوية شمعة.
 * المفتاح المستخدم هو المفتاح العام (publishable) فقط — لا مفاتيح سيرفر داخل التطبيق.
 */
object Config {
    const val SUPABASE_URL = "https://yrbnlwybvqqqxyippfur.supabase.co"
    const val SUPABASE_KEY = "sb_publishable_j21gLfw2BmOhQQPFEL2ebA_mn07fjKf"

    /** نسبة عمولة شمعة على الحجوزات المؤكدة */
    /** الدور اللي لازم يكون في profiles.role */
    const val OWNER_ROLE = "owner"

    /** نسبة عمولة شمعة على الحجوزات المؤكدة */
    const val COMMISSION_PCT = 0.05

    const val APP_VERSION = "1.0.0"
    const val VERSION_CODE = 1
    const val BRAND = "شمعة"
    const val ADMIN_TITLE = "شمعة — الإدارة"
}
