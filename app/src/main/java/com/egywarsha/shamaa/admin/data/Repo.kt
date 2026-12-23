package com.egywarsha.shamaa.admin.data

import com.egywarsha.shamaa.admin.core.ApiException
import com.egywarsha.shamaa.admin.core.Config
import com.egywarsha.shamaa.admin.core.Fmt
import com.egywarsha.shamaa.admin.core.Http
import com.egywarsha.shamaa.admin.core.Session
import com.egywarsha.shamaa.admin.core.SessionStore
import kotlinx.serialization.json.Json
import kotlinx.serialization.json.JsonObject
import kotlinx.serialization.json.buildJsonObject
import kotlinx.serialization.json.jsonArray
import kotlinx.serialization.json.jsonObject
import kotlinx.serialization.json.jsonPrimitive
import kotlinx.serialization.json.put
import java.net.URLEncoder

class NotOwnerException : Exception("مش حساب إدارة")

private const val PROVIDER_COLS =
    "id,profile_id,category_id,name,city,phone,email,about,contact_name,working_hours,price_from,price_to," +
        "capacity,deposit_pct,response_hours,verified,suspended,is_demo,sub_days,subs_paid,sub_started_at," +
        "sub_paid_until,since_year,cover_url,created_at"

private const val ORDER_COLS =
    "id,ref,provider_id,couple_id,contact_name,contact_phone,contact_email,event_date,guests,notes,status," +
        "subtotal,discount,total,deposit,offer_title,contract,sent_at,deadline,responded_at,couple_accepted_at," +
        "provider_accepted_at,completed_at,cancelled_by,cancelled_at,cancel_reason,kept,refund,is_demo,created_at"

open class Repo(val http: Http, private val sessionStore: SessionStore?) {

    // --- الجلسة (بتتخزّن في الخزنة المشفّرة؛ null في الاختبارات) ---
    fun loadSession(): Session? = sessionStore?.load()
    open fun persist(s: Session) { sessionStore?.save(s) }
    open fun clearSession() { sessionStore?.clear() }

    /** المالك بس: الدور في profiles لازم يكون owner */
    fun isOwner(profile: Profile?): Boolean = profile?.role == Config.OWNER_ROLE

    val json: Json get() = http.json

    // ---------- المصادقة ----------

    open suspend fun signIn(email: String, password: String): Session {
        val body = buildJsonObject {
            put("email", email.trim())
            put("password", password)
        }.toString()
        val r = http.send("POST", "/auth/v1/token?grant_type=password", body)
        if (!r.ok) {
            val msg = when {
                r.body.contains("Invalid login credentials") -> "الإيميل أو كلمة السر غلط."
                r.body.contains("Email not confirmed") -> "الإيميل مش متأكد منه. أكّد الإيميل الأول."
                r.code == 0 -> "مش قادرين نوصل للسيرفر. اتأكد من النت."
                else -> Http.friendly(r.code, r.body)
            }
            throw ApiException(r.code, msg, r.body)
        }
        return sessionFromAuthJson(r.body)
    }

    suspend fun refresh(s: Session): Session? {
        val body = buildJsonObject { put("refresh_token", s.refreshToken) }.toString()
        val r = http.send("POST", "/auth/v1/token?grant_type=refresh_token", body)
        if (!r.ok) return null
        return sessionFromAuthJson(r.body).copy(email = s.email, fullName = s.fullName)
    }

    private fun sessionFromAuthJson(raw: String): Session {
        val o = json.parseToJsonElement(raw).jsonObject
        val user = o["user"]?.jsonObject
        val uid = user?.get("id")?.jsonPrimitive?.content ?: ""
        val email = user?.get("email")?.jsonPrimitive?.content ?: ""
        val name = runCatching {
            user?.get("user_metadata")?.jsonObject?.get("full_name")?.jsonPrimitive?.content
        }.getOrNull()
        val expiresIn = o["expires_in"]?.jsonPrimitive?.content?.toLongOrNull() ?: 3600L
        return Session(
            accessToken = o["access_token"]?.jsonPrimitive?.content ?: "",
            refreshToken = o["refresh_token"]?.jsonPrimitive?.content ?: "",
            userId = uid,
            email = email,
            fullName = name,
            expiresAtMillis = System.currentTimeMillis() + expiresIn * 1000L,
        )
    }

    /** توكن صالح — بيجدّد لو قرب يخلص */
    open suspend fun token(): String? {
        val s = loadSession() ?: return null
        if (s.expiresAtMillis - System.currentTimeMillis() > 60_000L) return s.accessToken
        val fresh = refresh(s) ?: run { clearSession(); return null }
        persist(fresh)
        return fresh.accessToken
    }

    /** بيتأكد إن الحساب مالك؛ لو الدور مش owner بيجرّب claim_owner_role ويرجع يقرأ */
    open suspend fun requireOwner(): Profile {
        val s = loadSession() ?: throw NotOwnerException()
        var profile = profileOf(s.userId, s.accessToken)
        if (!isOwner(profile)) {
            runCatching {
                http.send("POST", "/rest/v1/rpc/claim_owner_role", "{}", token = s.accessToken)
            }
            profile = profileOf(s.userId, s.accessToken)
        }
        if (profile == null || !isOwner(profile)) {
            clearSession()
            throw NotOwnerException()
        }
        if (profile.fullName.isNullOrBlank() && !s.fullName.isNullOrBlank()) {
            profile = profile.copy(fullName = s.fullName)
        }
        return profile
    }

    private suspend fun profileOf(uid: String, token: String): Profile? {
        val raw = http.getJson("/rest/v1/profiles?select=id,role,full_name,phone,email&id=eq.$uid", token)
        return json.decodeFromString<List<Profile>>(raw).firstOrNull()
    }

    // ---------- مساعدات ----------

    private fun enc(v: String): String = URLEncoder.encode(v, "UTF-8")

    private suspend fun <T> listOf(path: String, token: String?, de: (String) -> List<T>): List<T> =
        de(http.getJson(path, token))

    private suspend fun rpc(name: String, args: JsonObject): String? {
        val t = token() ?: return null
        val r = http.send("POST", "/rest/v1/rpc/$name", args.toString(), token = t)
        return if (r.ok) r.body else null
    }

    // ---------- المزوّدين ----------

    open suspend fun categories(): List<Category> {
        val raw = http.getJson("/rest/v1/categories?select=id,slug,name_ar&order=sort.asc", token())
        return json.decodeFromString(raw)
    }

    open suspend fun providers(
        search: String = "",
        categoryId: Int? = null,
        city: String? = null,
        verifiedOnly: Boolean? = null,
        activeOnly: Boolean? = null,
    ): List<Provider> {
        val q = StringBuilder("/rest/v1/providers?select=$PROVIDER_COLS&order=created_at.desc&limit=500")
        if (categoryId != null) q.append("&category_id=eq.$categoryId")
        if (!city.isNullOrBlank()) q.append("&city=eq.${enc(city)}")
        if (verifiedOnly == true) q.append("&verified=is.true")
        if (verifiedOnly == false) q.append("&verified=is.false")
        if (activeOnly == true) q.append("&suspended=is.false")
        if (activeOnly == false) q.append("&suspended=is.true")
        if (search.isNotBlank()) {
            val s = enc("*${search.trim()}*")
            q.append("&or=(name.ilike.$s,city.ilike.$s,phone.ilike.$s,email.ilike.$s)")
        }
        return json.decodeFromString(http.getJson(q.toString(), token()))
    }

    open suspend fun provider(id: String): Provider? {
        val raw = http.getJson("/rest/v1/providers?select=$PROVIDER_COLS&id=eq.$id", token())
        return json.decodeFromString<List<Provider>>(raw).firstOrNull()
    }

    open suspend fun providerDetail(id: String): ProviderDetail {
        val t = token()
        val p = provider(id) ?: throw ApiException(404, "المزوّد مش موجود.")
        val cats = runCatching { categories() }.getOrDefault(emptyList())
        val orders = runCatching { orders(providerId = id, limit = 200) }.getOrDefault(emptyList())
        val charges = runCatching {
            json.decodeFromString<List<ProviderCharge>>(
                http.getJson(
                    "/rest/v1/provider_charges?select=id,provider_id,request_id,booking_total,pct,amount,confirmed_at,period_month,kind,voided_at&provider_id=eq.$id&order=confirmed_at.desc&limit=200",
                    t,
                ),
            )
        }.getOrDefault(emptyList())
        val reviews = runCatching {
            json.decodeFromString<List<Review>>(
                http.getJson(
                    "/rest/v1/reviews?select=id,provider_id,request_id,author_name,stars,body,hidden,flagged,created_at&provider_id=eq.$id&order=created_at.desc&limit=50",
                    t,
                ),
            )
        }.getOrDefault(emptyList())
        val items = runCatching {
            json.decodeFromString<List<ProviderItem>>(
                http.getJson(
                    "/rest/v1/provider_items?select=id,provider_id,name,price,unit,group_name,active&provider_id=eq.$id&limit=200",
                    t,
                ),
            )
        }.getOrDefault(emptyList())
        val docs = runCatching { verification.list(t, id) }.getOrDefault(emptyList())
        val confirmed = orders.filter { it.status == "accepted" || it.status == "completed" }
        val revenue = confirmed.sumOf { it.total ?: 0.0 }
        val commission = charges.filter { it.voidedAt == null }.sumOf { it.amount ?: 0.0 }
            .takeIf { it > 0.0 } ?: (revenue * Config.COMMISSION_PCT)
        return ProviderDetail(
            provider = p,
            category = cats.firstOrNull { it.id == p.categoryId }?.nameAr,
            orders = orders,
            charges = charges,
            reviews = reviews,
            items = items,
            docs = docs,
            revenue = revenue,
            commission = commission,
            ordersCount = orders.size,
        )
    }

    open suspend fun setVerified(providerId: String, verified: Boolean): Boolean {
        val r = rpc("set_provider_verified", buildJsonObject {
            put("p_provider", providerId)
            put("p_verified", verified)
        }) ?: rpc("set_provider_verified", buildJsonObject {
            put("provider_id", providerId)
            put("verified", verified)
        })
        if (r == null) return false
        // تأكيد فعلي بعد الاستدعاء
        return provider(providerId)?.verified == verified
    }

    open suspend fun setSuspended(providerId: String, suspended: Boolean): Boolean {
        val t = token() ?: return false
        val body = buildJsonObject { put("suspended", suspended) }.toString()
        val r = http.send("PATCH", "/rest/v1/providers?id=eq.$providerId", body, t,
            mapOf("Prefer" to "return=representation"))
        if (!r.ok) return false
        return provider(providerId)?.suspended == suspended
    }

    // ---------- الطلبات ----------

    open suspend fun orders(
        status: String? = null,
        providerId: String? = null,
        fromIso: String? = null,
        toIso: String? = null,
        search: String = "",
        limit: Int = 300,
    ): List<RequestOrder> {
        val q = StringBuilder("/rest/v1/requests?select=$ORDER_COLS&order=created_at.desc&limit=$limit")
        if (!status.isNullOrBlank() && status != "all") q.append("&status=eq.$status")
        if (!providerId.isNullOrBlank()) q.append("&provider_id=eq.$providerId")
        if (!fromIso.isNullOrBlank()) q.append("&created_at=gte.${enc(fromIso)}")
        if (!toIso.isNullOrBlank()) q.append("&created_at=lte.${enc(toIso)}")
        if (search.isNotBlank()) {
            val s = enc("*${search.trim()}*")
            q.append("&or=(ref.ilike.$s,contact_name.ilike.$s,contact_phone.ilike.$s)")
        }
        return json.decodeFromString(http.getJson(q.toString(), token()))
    }

    data class OrderBundle(
        val order: RequestOrder,
        val provider: Provider?,
        val items: List<RequestItem>,
        val payments: List<Payment>,
        val claims: List<DepositClaim>,
        val messages: List<RequestMessage>,
    )

    open suspend fun orderDetail(id: String): OrderBundle {
        val t = token()
        val raw = http.getJson("/rest/v1/requests?select=$ORDER_COLS&id=eq.$id", t)
        val order = json.decodeFromString<List<RequestOrder>>(raw).firstOrNull()
            ?: throw ApiException(404, "الطلب مش موجود.")
        val items = runCatching {
            json.decodeFromString<List<RequestItem>>(
                http.getJson("/rest/v1/request_items?select=id,request_id,item_id,name,price,qty&request_id=eq.$id", t),
            )
        }.getOrDefault(emptyList())
        val payments = runCatching {
            json.decodeFromString<List<Payment>>(
                http.getJson("/rest/v1/payments?select=id,request_id,kind,amount,method,ref,paid_at,created_by&request_id=eq.$id&order=paid_at.desc", t),
            )
        }.getOrDefault(emptyList())
        val claims = runCatching {
            json.decodeFromString<List<DepositClaim>>(
                http.getJson(
                    "/rest/v1/deposit_claims?select=id,request_id,method_name,amount,reference,state,created_at,decided_at,reject_reason,decided_role&request_id=eq.$id&order=created_at.desc",
                    t,
                ),
            )
        }.getOrDefault(emptyList())
        val messages = runCatching {
            json.decodeFromString<List<RequestMessage>>(
                http.getJson(
                    "/rest/v1/request_messages?select=id,request_id,sender_role,sender_id,body,created_at&request_id=eq.$id&order=created_at.asc&limit=200",
                    t,
                ),
            )
        }.getOrDefault(emptyList())
        val provider = order.providerId?.let { runCatching { provider(it) }.getOrNull() }
        return OrderBundle(order, provider, items, payments, claims, messages)
    }

    open suspend fun decideDeposit(claimId: String, accept: Boolean, reason: String?): Boolean {
        val args = buildJsonObject {
            put("p_claim", claimId)
            put("p_ok", accept)
            put("p_reason", reason)
        }
        return rpc("decide_deposit", args) != null
    }

    // ---------- التوثيق ----------

    open val verification: VerificationAdapter = VerificationAdapter(http)

    /**
     * أوراق التوثيق: provider_documents + RPC review_provider_verification (للمالك بس).
     * الأوراق في بكت خاص provider-docs، فبنقراها بروابط موقّعة قصيرة الأجل.
     */
    open class VerificationAdapter(private val http: Http) {
        open suspend fun list(token: String?, providerId: String? = null): List<VerificationDoc> {
            val filter = if (providerId != null) "&provider_id=eq.$providerId" else ""
            val raw = http.getJson(
                "/rest/v1/provider_documents?select=*&order=created_at.desc&limit=300$filter",
                token,
            )
            return http.json.decodeFromString(raw)
        }

        open suspend fun decide(token: String?, providerId: String, approve: Boolean, reason: String?): Boolean {
            val body = buildJsonObject {
                put("p_provider", providerId)
                put("p_ok", approve)
                put("p_reason", reason)
            }.toString()
            val r = http.send("POST", "/rest/v1/rpc/review_provider_verification", body, token)
            return r.ok
        }

        /** رابط موقّع مؤقت لملف في بكت خاص */
        open suspend fun signedUrl(token: String?, bucket: String, path: String?): String? {
            if (path.isNullOrBlank()) return null
            val body = buildJsonObject { put("expiresIn", 900) }.toString()
            val clean = path.trimStart('/')
            val r = http.send("POST", "/storage/v1/object/sign/$bucket/$clean", body, token)
            if (!r.ok) return null
            val signed = runCatching {
                http.json.parseToJsonElement(r.body).jsonObject["signedURL"]?.jsonPrimitive?.content
            }.getOrNull() ?: return null
            return Config.SUPABASE_URL + "/storage/v1" + signed
        }

        companion object {
            const val DOC_BUCKET = "provider-docs"
            const val PROOF_BUCKET = "deposit-proofs"
        }
    }

    // ---------- النظرة العامة ----------

    open suspend fun overview(): Overview {
        val t = token()
        val providers = json.decodeFromString<List<Provider>>(
            http.getJson("/rest/v1/providers?select=$PROVIDER_COLS&order=created_at.desc&limit=1000", t),
        )
        val orders = json.decodeFromString<List<RequestOrder>>(
            http.getJson("/rest/v1/requests?select=$ORDER_COLS&order=created_at.desc&limit=1000", t),
        )
        val claims = runCatching {
            json.decodeFromString<List<DepositClaim>>(
                http.getJson(
                    "/rest/v1/deposit_claims?select=id,request_id,method_name,amount,reference,state,created_at,decided_at,reject_reason,decided_role&order=created_at.desc&limit=300",
                    t,
                ),
            )
        }.getOrDefault(emptyList())
        val docs = runCatching { verification.list(t) }.getOrDefault(emptyList())
        val charges = runCatching {
            json.decodeFromString<List<ProviderCharge>>(
                http.getJson(
                    "/rest/v1/provider_charges?select=id,provider_id,request_id,booking_total,pct,amount,confirmed_at,period_month,kind,voided_at&order=confirmed_at.desc&limit=1000",
                    t,
                ),
            )
        }.getOrDefault(emptyList())

        val now = System.currentTimeMillis()
        fun within(iso: String?, days: Long): Boolean {
            val d = Fmt.parseDate(iso) ?: return false
            return now - d.toInstant().toEpochMilli() <= days * 86_400_000L
        }
        val confirmed = orders.filter { it.status == "accepted" || it.status == "completed" }
        val revenue = confirmed.sumOf { it.total ?: 0.0 }
        val commission = charges.filter { it.voidedAt == null }.sumOf { it.amount ?: 0.0 }
            .takeIf { it > 0.0 } ?: (revenue * Config.COMMISSION_PCT)

        return Overview(
            providersTotal = providers.size,
            providersVerified = providers.count { it.verified == true },
            providersPendingDocs = docs.count { it.docState == "pending" || it.docState == "waiting" },
            ordersToday = orders.count { within(it.createdAt, 1) },
            ordersWeek = orders.count { within(it.createdAt, 7) },
            ordersMonth = orders.count { within(it.createdAt, 30) },
            confirmedValue = revenue,
            commission = commission,
            depositsConfirmed = claims.count { it.state == "confirmed" },
            depositsWaiting = claims.count { it.state == "waiting" || it.state == "pending" },
            subsExpiring = providers.filter { p ->
                val left = p.subDaysLeft
                left != null && left in 0..14 && !p.isDemo.orFalse()
            }.sortedBy { it.subDaysLeft },
            latestOrders = orders.take(6),
            newProviders = providers.take(5),
            ordersNew = orders.count { it.status == "new" },
            isDemoData = providers.isNotEmpty() && providers.all { it.isDemo.orFalse() },
        )
    }

    // ---------- التقارير ----------

    open suspend fun reports(monthsBack: Int = 6): Reports {
        val t = token()
        val orders = json.decodeFromString<List<RequestOrder>>(
            http.getJson("/rest/v1/requests?select=$ORDER_COLS&order=created_at.desc&limit=2000", t),
        )
        val providers = json.decodeFromString<List<Provider>>(
            http.getJson("/rest/v1/providers?select=$PROVIDER_COLS&limit=1000", t),
        )
        val charges = runCatching {
            json.decodeFromString<List<ProviderCharge>>(
                http.getJson(
                    "/rest/v1/provider_charges?select=id,provider_id,request_id,booking_total,pct,amount,confirmed_at,period_month,kind,voided_at&limit=2000",
                    t,
                ),
            )
        }.getOrDefault(emptyList())

        val confirmed = orders.filter { it.status == "accepted" || it.status == "completed" }
        val byMonth = LinkedHashMap<String, MutableList<RequestOrder>>()
        for (o in confirmed) {
            val k = Fmt.monthKey(o.createdAt)
            if (k.isNotEmpty()) byMonth.getOrPut(k) { mutableListOf() }.add(o)
        }
        val months = byMonth.entries.sortedBy { it.key }.takeLast(monthsBack).map { (k, list) ->
            val rev = list.sumOf { it.total ?: 0.0 }
            val com = charges.filter { Fmt.monthKey(it.confirmedAt) == k && it.voidedAt == null }
                .sumOf { it.amount ?: 0.0 }.takeIf { it > 0.0 } ?: (rev * Config.COMMISSION_PCT)
            MonthPoint(
                key = k,
                label = runCatching {
                    java.time.YearMonth.parse(k)
                        .format(java.time.format.DateTimeFormatter.ofPattern("MMM", java.util.Locale("ar", "EG")))
                }.getOrDefault(k),
                revenue = rev,
                commission = com,
                orders = list.size,
            )
        }

        val nameOf = providers.associate { it.id to (it.name ?: "بدون اسم") }
        val cityOf = providers.associate { it.id to (it.city?.takeIf { c -> c.isNotBlank() } ?: "غير محدد") }

        val topProviders = confirmed.groupBy { it.providerId ?: "" }.map { (pid, list) ->
            val rev = list.sumOf { it.total ?: 0.0 }
            ProviderStat(
                id = pid,
                name = nameOf[pid] ?: "مزوّد محذوف",
                orders = list.size,
                revenue = rev,
                commission = rev * Config.COMMISSION_PCT,
            )
        }.sortedByDescending { it.revenue }.take(6)

        val topCities = confirmed.groupBy { cityOf[it.providerId ?: ""] ?: "غير محدد" }
            .map { (city, list) -> CityStat(city, list.size, list.sumOf { it.total ?: 0.0 }) }
            .sortedByDescending { it.revenue }.take(6)

        val accepted = orders.count { it.status == "accepted" || it.status == "completed" }
        val declined = orders.count { it.status == "declined" }
        val cancelled = orders.count { it.status == "cancelled" }
        val decided = accepted + declined
        return Reports(
            months = months,
            totalRevenue = confirmed.sumOf { it.total ?: 0.0 },
            totalCommission = confirmed.sumOf { it.total ?: 0.0 } * Config.COMMISSION_PCT,
            confirmedCount = accepted,
            declinedCount = declined,
            cancelledCount = cancelled,
            acceptanceRate = if (decided == 0) 0.0 else accepted.toDouble() / decided,
            topProviders = topProviders,
            topCities = topCities,
        )
    }

    // ---------- خلاصة النشاط (للإشعارات) ----------

    data class FeedItem(
        val id: String,
        val kind: String,
        val title: String,
        val body: String,
        val ts: String?,
    )

    open suspend fun feed(): List<FeedItem> {
        val t = token()
        val orders = json.decodeFromString<List<RequestOrder>>(
            http.getJson("/rest/v1/requests?select=$ORDER_COLS&order=created_at.desc&limit=40", t),
        )
        val providers = json.decodeFromString<List<Provider>>(
            http.getJson("/rest/v1/providers?select=$PROVIDER_COLS&order=created_at.desc&limit=20", t),
        )
        val claims = runCatching {
            json.decodeFromString<List<DepositClaim>>(
                http.getJson(
                    "/rest/v1/deposit_claims?select=id,request_id,method_name,amount,reference,state,created_at,decided_at,reject_reason,decided_role&order=created_at.desc&limit=30",
                    t,
                ),
            )
        }.getOrDefault(emptyList())

        val out = mutableListOf<FeedItem>()
        for (o in orders.take(25)) {
            out += FeedItem(
                id = "order-" + o.id,
                kind = "order",
                title = when (o.status) {
                    "new" -> "طلب جديد " + (o.ref ?: "")
                    "accepted" -> "طلب مؤكد " + (o.ref ?: "")
                    "declined" -> "طلب معتذر عنه " + (o.ref ?: "")
                    "cancelled" -> "طلب ملغي " + (o.ref ?: "")
                    "completed" -> "طلب تم " + (o.ref ?: "")
                    else -> "طلب " + (o.ref ?: "")
                },
                body = (o.contactName ?: "بدون اسم") + " · " + Fmt.egp(o.total) + " · " + Fmt.day(o.createdAt),
                ts = o.createdAt,
            )
        }
        for (p in providers.take(12)) {
            out += FeedItem(
                id = "provider-" + p.id,
                kind = "provider",
                title = "مزوّد جديد: " + (p.name ?: ""),
                body = (p.city ?: "بدون مدينة") + " · " + (if (p.verified == true) "موثّق" else "لسه مش موثّق"),
                ts = p.createdAt,
            )
        }
        for (c in claims.take(12)) {
            out += FeedItem(
                id = "claim-" + c.id,
                kind = "deposit",
                title = "تحويل عربون " + when (c.state) {
                    "confirmed" -> "اتأكد"
                    "rejected" -> "مرفوض"
                    else -> "مستني تأكيد"
                },
                body = Fmt.egp(c.amount) + " · " + (c.methodName ?: "") + (c.reference?.let { " · " + it } ?: ""),
                ts = c.createdAt,
            )
        }
        return out.sortedByDescending { it.ts ?: "" }
    }
}

internal fun Boolean?.orFalse(): Boolean = this == true
