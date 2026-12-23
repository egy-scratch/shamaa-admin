package com.egywarsha.shamaa.admin

import com.egywarsha.shamaa.admin.core.Http
import com.egywarsha.shamaa.admin.data.Category
import com.egywarsha.shamaa.admin.data.CityStat
import com.egywarsha.shamaa.admin.data.DepositClaim
import com.egywarsha.shamaa.admin.data.MonthPoint
import com.egywarsha.shamaa.admin.data.Overview
import com.egywarsha.shamaa.admin.data.Payment
import com.egywarsha.shamaa.admin.data.Profile
import com.egywarsha.shamaa.admin.data.Provider
import com.egywarsha.shamaa.admin.data.ProviderCharge
import com.egywarsha.shamaa.admin.data.ProviderDetail
import com.egywarsha.shamaa.admin.data.ProviderItem
import com.egywarsha.shamaa.admin.data.ProviderStat
import com.egywarsha.shamaa.admin.data.Repo
import com.egywarsha.shamaa.admin.data.Reports
import com.egywarsha.shamaa.admin.data.RequestItem
import com.egywarsha.shamaa.admin.data.RequestMessage
import com.egywarsha.shamaa.admin.data.RequestOrder
import com.egywarsha.shamaa.admin.data.Review
import com.egywarsha.shamaa.admin.data.VerificationDoc

/** بيانات وهمية للرندر بس — مش بتلمس أي سيرفر ولا داتابيز. */
object Fake {

    val profile = Profile(
        id = "u1",
        role = "owner",
        fullName = "صاحب شمعة",
        phone = "01000000000",
        email = "owner@shamaa.example",
    )

    val andalus = Provider(
        id = "p1", profileId = "u2", categoryId = 1, name = "قاعة الأندلس",
        city = "القاهرة", phone = "01012345678", email = "andalus@example.com",
        about = "قاعة أفراح بتشطيب فاخر، حدائق مفتوحة، وباركنج خاص للضيوف.",
        contactName = "محمود عبد الرحمن", workingHours = "١١ ص — ١١ م",
        priceFrom = 45000.0, priceTo = 120000.0, capacity = 450, depositPct = 25.0,
        responseHours = 24, verified = true, suspended = false, isDemo = false,
        subDays = 30, subsPaid = 3, subStartedAt = "2026-10-01T09:00:00Z",
        subPaidUntil = "2026-12-30T09:00:00Z", sinceYear = 2014, createdAt = "2026-10-01T09:00:00Z",
    )
    val nile = Provider(
        id = "p2", profileId = "u3", categoryId = 1, name = "قاعة النيل",
        city = "الجيزة", phone = "01098765432", email = "nile@example.com",
        about = "قاعة على النيل بمساحة داخلية وخارجية.",
        contactName = "سارة فؤاد", workingHours = "١٢ ظ — ١٢ ص",
        priceFrom = 30000.0, priceTo = 75000.0, capacity = 300, depositPct = 30.0,
        responseHours = 48, verified = false, suspended = false, isDemo = false,
        subDays = 30, subsPaid = 1, subPaidUntil = "2026-12-26T09:00:00Z",
        sinceYear = 2021, createdAt = "2026-12-18T11:20:00Z",
    )
    val test100 = Provider(
        id = "p3", profileId = "u4", categoryId = 1, name = "قاعة اختبار ١٠٠",
        city = "المنيا", phone = "01055550000", email = "test100@example.com",
        about = "قاعة تجريبية للاختبار بس.",
        contactName = "اختبار", workingHours = "١٠ ص — ١٠ م",
        priceFrom = 10000.0, priceTo = 20000.0, capacity = 100, depositPct = 20.0,
        responseHours = 24, verified = false, suspended = true, isDemo = true,
        subDays = 30, subsPaid = 0, sinceYear = 2026, createdAt = "2026-12-10T08:00:00Z",
    )

    val providers = listOf(andalus, nile, test100)

    val orders = listOf(
        RequestOrder(
            id = "o1", ref = "SH-2026-0082", providerId = "p1", coupleId = "c1",
            contactName = "أحمد و منة", contactPhone = "01234567890",
            contactEmail = "ahmed@example.com", eventDate = "2027-02-14T18:00:00Z",
            guests = 320, status = "accepted", subtotal = 92000.0, discount = 7000.0,
            total = 85000.0, deposit = 21250.0, offerTitle = "عرض الشتاء",
            createdAt = "2026-12-22T20:15:00Z", sentAt = "2026-12-22T20:15:00Z",
            providerAcceptedAt = "2026-12-22T21:05:00Z", coupleAcceptedAt = "2026-12-22T21:40:00Z",
        ),
        RequestOrder(
            id = "o2", ref = "SH-2026-0083", providerId = "p2", coupleId = "c2",
            contactName = "كريم و نور", contactPhone = "01122334455",
            eventDate = "2027-01-30T19:00:00Z", guests = 180, status = "new",
            subtotal = 42000.0, discount = 0.0, total = 42000.0, deposit = 12600.0,
            createdAt = "2026-12-23T10:40:00Z", sentAt = "2026-12-23T10:40:00Z",
        ),
        RequestOrder(
            id = "o3", ref = "SH-2026-0084", providerId = "p1", coupleId = "c3",
            contactName = "هشام و دينا", contactPhone = "01099887766",
            eventDate = "2026-12-05T18:00:00Z", guests = 250, status = "cancelled",
            subtotal = 61000.0, total = 61000.0, deposit = 18300.0, kept = 18300.0,
            cancelledBy = "couple", cancelledAt = "2026-11-28T12:00:00Z",
            cancelReason = "تأجيل الفرح", createdAt = "2026-11-10T09:00:00Z",
        ),
        RequestOrder(
            id = "o4", ref = "SH-2026-0079", providerId = "p2", coupleId = "c4",
            contactName = "مصطفى و سلمى", contactPhone = "01555667788",
            eventDate = "2026-11-20T18:00:00Z", guests = 220, status = "completed",
            subtotal = 58000.0, discount = 3000.0, total = 55000.0, deposit = 16500.0,
            completedAt = "2026-11-20T23:00:00Z", createdAt = "2026-10-28T14:00:00Z",
        ),
    )

    val docs = listOf(
        VerificationDoc(
            id = "d1", providerId = "p2", kind = "commercial_registry", label = "السجل التجاري",
            path = "u3/p2/reg.pdf", fileName = "reg.pdf", mime = "application/pdf",
            sizeBytes = 480_000, status = "pending", createdAt = "2026-12-22T13:00:00Z",
        ),
        VerificationDoc(
            id = "d2", providerId = "p2", kind = "owner_id", label = "بطاقة الرقم القومي",
            path = "u3/p2/id.jpg", fileName = "id.jpg", mime = "image/jpeg",
            sizeBytes = 220_000, status = "pending", createdAt = "2026-12-22T13:02:00Z",
        ),
        VerificationDoc(
            id = "d3", providerId = "p1", kind = "tax_card", label = "البطاقة الضريبية",
            path = "u2/p1/tax.pdf", fileName = "tax.pdf", mime = "application/pdf",
            sizeBytes = 310_000, status = "approved", createdAt = "2026-10-02T10:00:00Z",
            reviewedAt = "2026-10-03T09:00:00Z",
        ),
    )

    val detail = ProviderDetail(
        provider = andalus,
        category = "قاعات",
        orders = orders.filter { it.providerId == "p1" },
        charges = listOf(
            ProviderCharge(
                id = "ch1", providerId = "p1", requestId = "o4", bookingTotal = 55000.0,
                pct = 5.0, amount = 2750.0, confirmedAt = "2026-11-21T09:00:00Z", periodMonth = "2026-11",
            ),
        ),
        reviews = listOf(
            Review(
                id = "rv1", providerId = "p1", requestId = "o4", authorName = "مصطفى و سلمى",
                stars = 5, body = "القاعة كانت أحسن من الصور، والتنظيم ممتاز.", createdAt = "2026-11-22T10:00:00Z",
            ),
        ),
        items = listOf(
            ProviderItem(id = "it1", providerId = "p1", name = "قاعة + ديكور أساسي", price = 45000.0, unit = "ليلة"),
            ProviderItem(id = "it2", providerId = "p1", name = "بوفيه عشاء (للفرد)", price = 350.0, unit = "فرد"),
        ),
        docs = docs.filter { it.providerId == "p1" },
        revenue = 85000.0,
        commission = 4250.0,
        ordersCount = 2,
    )

    val bundle = Repo.OrderBundle(
        order = orders.first(),
        provider = andalus,
        items = listOf(
            RequestItem(id = "ri1", requestId = "o1", name = "قاعة + ديكور أساسي", price = 75000.0, qty = 1),
            RequestItem(id = "ri2", requestId = "o1", name = "بوفيه عشاء", price = 350.0, qty = 320),
        ),
        payments = listOf(
            Payment(id = "pm1", requestId = "o1", kind = "عربون", amount = 21250.0, method = "InstaPay", paidAt = "2026-12-22T22:10:00Z"),
        ),
        claims = listOf(
            DepositClaim(
                id = "dc1", requestId = "o1", methodName = "InstaPay", amount = 21250.0,
                reference = "4829137", state = "confirmed", createdAt = "2026-12-22T22:05:00Z",
                decidedAt = "2026-12-22T22:30:00Z", decidedRole = "provider",
                proofName = "transfer.jpg", transferDate = "2026-12-22T22:00:00Z",
            ),
        ),
        messages = listOf(
            RequestMessage(id = "m1", requestId = "o1", senderRole = "couple", body = "السلام عليكم، عايزين نعرف لو ينفع نزوّد ٢٠ فرد؟", createdAt = "2026-12-22T21:00:00Z"),
            RequestMessage(id = "m2", requestId = "o1", senderRole = "provider", body = "أهلاً بيكم، ينفع طبعاً بفرق ٣٥٠ للفرد.", createdAt = "2026-12-22T21:10:00Z"),
        ),
    )

    val overview = Overview(
        providersTotal = 3,
        providersVerified = 1,
        providersPendingDocs = 2,
        ordersToday = 1,
        ordersWeek = 3,
        ordersMonth = 4,
        confirmedValue = 140000.0,
        commission = 7000.0,
        depositsConfirmed = 1,
        depositsWaiting = 1,
        subsExpiring = listOf(nile.copy(subPaidUntil = "2026-12-26T09:00:00Z")),
        latestOrders = orders.take(3),
        newProviders = providers.take(3),
        ordersNew = 1,
    )

    val reports = Reports(
        months = listOf(
            MonthPoint("2026-10", "أكتوبر", 55000.0, 2750.0, 1),
            MonthPoint("2026-11", "نوفمبر", 96000.0, 4800.0, 2),
            MonthPoint("2026-12", "ديسمبر", 140000.0, 7000.0, 3),
        ),
        totalRevenue = 291000.0,
        totalCommission = 14550.0,
        confirmedCount = 6,
        declinedCount = 2,
        cancelledCount = 1,
        acceptanceRate = 0.75,
        topProviders = listOf(
            ProviderStat("p1", "قاعة الأندلس", 3, 146000.0, 7300.0),
            ProviderStat("p2", "قاعة النيل", 3, 97000.0, 4850.0),
        ),
        topCities = listOf(
            CityStat("القاهرة", 3, 146000.0),
            CityStat("الجيزة", 3, 97000.0),
        ),
    )

    val feed = listOf(
        Repo.FeedItem("order-o2", "order", "طلب جديد SH-2026-0083", "كريم و نور · 42,000 ج.م · 23 ديسمبر", "2026-12-23T10:40:00Z"),
        Repo.FeedItem("provider-p2", "provider", "مزوّد جديد: قاعة النيل", "الجيزة · لسه مش موثّق", "2026-12-18T11:20:00Z"),
        Repo.FeedItem("claim-dc1", "deposit", "تحويل عربون اتأكد", "21,250 ج.م · InstaPay · 4829137", "2026-12-22T22:05:00Z"),
        Repo.FeedItem("order-o1", "order", "طلب مؤكد SH-2026-0082", "أحمد و منة · 85,000 ج.م · 22 ديسمبر", "2026-12-22T20:15:00Z"),
    )

    val categories = listOf(Category(1, "halls", "قاعات"), Category(2, "photography", "تصوير"))
}

class FakeRepo : Repo(Http(), null) {
    override suspend fun token(): String? = "fake-token"
    override suspend fun categories(): List<Category> = Fake.categories
    override suspend fun providers(
        search: String,
        categoryId: Int?,
        city: String?,
        verifiedOnly: Boolean?,
        activeOnly: Boolean?,
    ): List<Provider> {
        var list = Fake.providers
        if (!search.isBlank()) list = list.filter { it.name?.contains(search) == true }
        if (verifiedOnly == true) list = list.filter { it.verified == true }
        if (verifiedOnly == false) list = list.filter { it.verified != true }
        if (activeOnly == false) list = list.filter { it.suspended == true }
        if (activeOnly == true) list = list.filter { it.suspended != true }
        return list
    }

    override suspend fun provider(id: String): Provider? = Fake.providers.firstOrNull { it.id == id }
    override suspend fun providerDetail(id: String): ProviderDetail = Fake.detail
    override suspend fun orders(
        status: String?,
        providerId: String?,
        fromIso: String?,
        toIso: String?,
        search: String,
        limit: Int,
    ): List<RequestOrder> {
        var list = Fake.orders
        if (!status.isNullOrBlank() && status != "all") list = list.filter { it.status == status }
        if (!search.isBlank()) list = list.filter { it.ref?.contains(search) == true }
        return list
    }

    override suspend fun orderDetail(id: String): Repo.OrderBundle = Fake.bundle
    override suspend fun overview(): Overview = Fake.overview
    override suspend fun reports(monthsBack: Int): Reports = Fake.reports
    override suspend fun feed(): List<Repo.FeedItem> = Fake.feed
    override suspend fun setVerified(providerId: String, verified: Boolean): Boolean = true
    override suspend fun setSuspended(providerId: String, suspended: Boolean): Boolean = true
    override suspend fun decideDeposit(claimId: String, accept: Boolean, reason: String?): Boolean = true

    override val verification: VerificationAdapter = object : VerificationAdapter(Http()) {
        override suspend fun list(token: String?, providerId: String?): List<VerificationDoc> =
            if (providerId == null) Fake.docs else Fake.docs.filter { it.providerId == providerId }
        override suspend fun decide(token: String?, providerId: String, approve: Boolean, reason: String?): Boolean = true
        override suspend fun signedUrl(token: String?, bucket: String, path: String?): String? = null
    }
}
