package com.egywarsha.shamaa.admin.data

import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

@Serializable
data class Profile(
    val id: String,
    val role: String? = null,
    @SerialName("full_name") val fullName: String? = null,
    val phone: String? = null,
    val email: String? = null,
)

@Serializable
data class Category(
    val id: Int,
    val slug: String? = null,
    @SerialName("name_ar") val nameAr: String? = null,
)

@Serializable
data class Provider(
    val id: String,
    @SerialName("profile_id") val profileId: String? = null,
    @SerialName("category_id") val categoryId: Int? = null,
    val name: String? = null,
    val city: String? = null,
    val phone: String? = null,
    val email: String? = null,
    val about: String? = null,
    @SerialName("contact_name") val contactName: String? = null,
    @SerialName("working_hours") val workingHours: String? = null,
    @SerialName("price_from") val priceFrom: Double? = null,
    @SerialName("price_to") val priceTo: Double? = null,
    val capacity: Int? = null,
    @SerialName("deposit_pct") val depositPct: Double? = null,
    @SerialName("response_hours") val responseHours: Int? = null,
    val verified: Boolean? = null,
    val suspended: Boolean? = null,
    @SerialName("is_demo") val isDemo: Boolean? = null,
    @SerialName("sub_days") val subDays: Int? = null,
    @SerialName("subs_paid") val subsPaid: Int? = null,
    @SerialName("sub_started_at") val subStartedAt: String? = null,
    @SerialName("sub_paid_until") val subPaidUntil: String? = null,
    @SerialName("since_year") val sinceYear: Int? = null,
    @SerialName("cover_url") val coverUrl: String? = null,
    @SerialName("created_at") val createdAt: String? = null,
) {
    val subActive: Boolean
        get() {
            val until = com.egywarsha.shamaa.admin.core.Fmt.parseDate(subPaidUntil) ?: return false
            return until.toInstant().toEpochMilli() > System.currentTimeMillis()
        }

    val subDaysLeft: Long?
        get() {
            val until = com.egywarsha.shamaa.admin.core.Fmt.parseDate(subPaidUntil) ?: return null
            return ((until.toInstant().toEpochMilli() - System.currentTimeMillis()) / 86_400_000L)
        }
}

@Serializable
data class RequestOrder(
    val id: String,
    val ref: String? = null,
    @SerialName("provider_id") val providerId: String? = null,
    @SerialName("couple_id") val coupleId: String? = null,
    @SerialName("contact_name") val contactName: String? = null,
    @SerialName("contact_phone") val contactPhone: String? = null,
    @SerialName("contact_email") val contactEmail: String? = null,
    @SerialName("event_date") val eventDate: String? = null,
    val guests: Int? = null,
    val notes: String? = null,
    val status: String? = null,
    val subtotal: Double? = null,
    val discount: Double? = null,
    val total: Double? = null,
    val deposit: Double? = null,
    @SerialName("offer_title") val offerTitle: String? = null,
    val contract: String? = null,
    @SerialName("sent_at") val sentAt: String? = null,
    val deadline: String? = null,
    @SerialName("responded_at") val respondedAt: String? = null,
    @SerialName("couple_accepted_at") val coupleAcceptedAt: String? = null,
    @SerialName("provider_accepted_at") val providerAcceptedAt: String? = null,
    @SerialName("completed_at") val completedAt: String? = null,
    @SerialName("cancelled_by") val cancelledBy: String? = null,
    @SerialName("cancelled_at") val cancelledAt: String? = null,
    @SerialName("cancel_reason") val cancelReason: String? = null,
    val kept: Double? = null,
    val refund: Double? = null,
    @SerialName("is_demo") val isDemo: Boolean? = null,
    @SerialName("created_at") val createdAt: String? = null,
)

@Serializable
data class RequestItem(
    val id: String,
    @SerialName("request_id") val requestId: String? = null,
    @SerialName("item_id") val itemId: String? = null,
    val name: String? = null,
    val price: Double? = null,
    val qty: Int? = null,
)

@Serializable
data class Payment(
    val id: String,
    @SerialName("request_id") val requestId: String? = null,
    val kind: String? = null,
    val amount: Double? = null,
    val method: String? = null,
    val ref: String? = null,
    @SerialName("paid_at") val paidAt: String? = null,
    @SerialName("created_by") val createdBy: String? = null,
)

@Serializable
data class DepositClaim(
    val id: String,
    @SerialName("request_id") val requestId: String? = null,
    @SerialName("method_name") val methodName: String? = null,
    val amount: Double? = null,
    val reference: String? = null,
    val state: String? = null,
    @SerialName("created_at") val createdAt: String? = null,
    @SerialName("decided_at") val decidedAt: String? = null,
    @SerialName("reject_reason") val rejectReason: String? = null,
    @SerialName("decided_role") val decidedRole: String? = null,
    @SerialName("proof_path") val proofPath: String? = null,
    @SerialName("proof_name") val proofName: String? = null,
    @SerialName("transfer_date") val transferDate: String? = null,
)

@Serializable
data class SubscriptionClaim(
    val id: String,
    @SerialName("provider_id") val providerId: String? = null,
    @SerialName("period_start") val periodStart: String? = null,
    @SerialName("period_end") val periodEnd: String? = null,
    @SerialName("sub_amount") val subAmount: Double? = null,
    @SerialName("commission_amount") val commissionAmount: Double? = null,
    @SerialName("total_amount") val totalAmount: Double? = null,
    val reference: String? = null,
    @SerialName("proof_note") val proofNote: String? = null,
    val state: String? = null,
    @SerialName("created_at") val createdAt: String? = null,
    @SerialName("plan_months") val planMonths: Int? = null,
)

@Serializable
data class ProviderCharge(
    val id: String,
    @SerialName("provider_id") val providerId: String? = null,
    @SerialName("request_id") val requestId: String? = null,
    @SerialName("booking_total") val bookingTotal: Double? = null,
    val pct: Double? = null,
    val amount: Double? = null,
    @SerialName("confirmed_at") val confirmedAt: String? = null,
    @SerialName("period_month") val periodMonth: String? = null,
    val kind: String? = null,
    @SerialName("voided_at") val voidedAt: String? = null,
)

@Serializable
data class Review(
    val id: String,
    @SerialName("provider_id") val providerId: String? = null,
    @SerialName("request_id") val requestId: String? = null,
    @SerialName("author_name") val authorName: String? = null,
    val stars: Int? = null,
    val body: String? = null,
    val hidden: Boolean? = null,
    val flagged: Boolean? = null,
    @SerialName("created_at") val createdAt: String? = null,
)

@Serializable
data class ProviderItem(
    val id: String,
    @SerialName("provider_id") val providerId: String? = null,
    val name: String? = null,
    val price: Double? = null,
    val unit: String? = null,
    @SerialName("group_name") val groupName: String? = null,
    val active: Boolean? = null,
)

/**
 * ورقة توثيق مقدّم خدمة.
 * الجدول النهائي لسه بيتحدد من وكيل «حزمة الثقة» — الأسماء البديلة في [VerificationAdapter].
 */
@Serializable
data class VerificationDoc(
    val id: String,
    @SerialName("provider_id") val providerId: String? = null,
    val kind: String? = null,
    val label: String? = null,
    val path: String? = null,
    @SerialName("file_name") val fileName: String? = null,
    val mime: String? = null,
    @SerialName("size_bytes") val sizeBytes: Long? = null,
    val note: String? = null,
    val status: String? = null,
    @SerialName("review_note") val reviewNote: String? = null,
    @SerialName("reviewed_at") val reviewedAt: String? = null,
    @SerialName("created_at") val createdAt: String? = null,
) {
    val docState: String get() = status ?: "pending"
    val kindAr: String
        get() = when (kind) {
            "commercial_registry" -> "سجل تجاري"
            "tax_card" -> "بطاقة ضريبية"
            "hall_license" -> "ترخيص القاعة"
            "owner_id" -> "بطاقة الرقم القومي"
            else -> "ورقة تانية"
        }
}

@Serializable
data class RequestMessage(
    val id: String,
    @SerialName("request_id") val requestId: String? = null,
    @SerialName("sender_role") val senderRole: String? = null,
    @SerialName("sender_id") val senderId: String? = null,
    val body: String? = null,
    @SerialName("created_at") val createdAt: String? = null,
)

/** ملخص الشاشة الأولى */
data class Overview(
    val providersTotal: Int = 0,
    val providersVerified: Int = 0,
    val providersPendingDocs: Int = 0,
    val ordersToday: Int = 0,
    val ordersWeek: Int = 0,
    val ordersMonth: Int = 0,
    val confirmedValue: Double = 0.0,
    val commission: Double = 0.0,
    val depositsConfirmed: Int = 0,
    val depositsWaiting: Int = 0,
    val subsExpiring: List<Provider> = emptyList(),
    val latestOrders: List<RequestOrder> = emptyList(),
    val newProviders: List<Provider> = emptyList(),
    val ordersNew: Int = 0,
    val isDemoData: Boolean = false,
)

data class MonthPoint(val key: String, val label: String, val revenue: Double, val commission: Double, val orders: Int)

data class CityStat(val city: String, val orders: Int, val revenue: Double)

data class ProviderStat(val id: String, val name: String, val orders: Int, val revenue: Double, val commission: Double)

data class Reports(
    val months: List<MonthPoint> = emptyList(),
    val totalRevenue: Double = 0.0,
    val totalCommission: Double = 0.0,
    val confirmedCount: Int = 0,
    val declinedCount: Int = 0,
    val cancelledCount: Int = 0,
    val acceptanceRate: Double = 0.0,
    val topProviders: List<ProviderStat> = emptyList(),
    val topCities: List<CityStat> = emptyList(),
)

data class ProviderDetail(
    val provider: Provider,
    val category: String?,
    val orders: List<RequestOrder>,
    val charges: List<ProviderCharge>,
    val reviews: List<Review>,
    val items: List<ProviderItem>,
    val docs: List<VerificationDoc>,
    val revenue: Double,
    val commission: Double,
    val ordersCount: Int,
)
