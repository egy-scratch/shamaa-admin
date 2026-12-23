package com.egywarsha.shamaa.admin.core

import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import kotlinx.serialization.json.Json
import okhttp3.MediaType.Companion.toMediaType
import okhttp3.OkHttpClient
import okhttp3.Request
import okhttp3.RequestBody.Companion.toRequestBody
import java.util.concurrent.TimeUnit

class ApiException(
    val code: Int,
    message: String,
    val body: String? = null,
) : Exception(message)

/**
 * عميل Supabase REST/Auth. كل الطلبات بتمشي بالمفتاح العام + توكن جلسة المالك.
 */
class Http(
    private val base: String = Config.SUPABASE_URL,
    private val key: String = Config.SUPABASE_KEY,
) {
    val json = Json {
        ignoreUnknownKeys = true
        isLenient = true
        explicitNulls = false
        coerceInputValues = true
    }

    private val mediaJson = "application/json; charset=utf-8".toMediaType()
    private val client = OkHttpClient.Builder()
        .connectTimeout(15, TimeUnit.SECONDS)
        .readTimeout(30, TimeUnit.SECONDS)
        .writeTimeout(30, TimeUnit.SECONDS)
        .retryOnConnectionFailure(true)
        .build()

    data class Resp(val code: Int, val body: String, val contentRange: String?) {
        val ok: Boolean get() = code in 200..299
        val total: Int? get() = contentRange?.substringAfter('/')?.trim()?.toIntOrNull()
    }

    suspend fun send(
        method: String,
        path: String,
        body: String? = null,
        token: String? = null,
        headers: Map<String, String> = emptyMap(),
    ): Resp = withContext(Dispatchers.IO) {
        val b = Request.Builder()
            .url(if (path.startsWith("http")) path else base + path)
            .header("apikey", key)
            .header("Authorization", "Bearer " + (token ?: key))
            .header("Accept", "application/json")
        headers.forEach { (k, v) -> b.header(k, v) }
        when (method.uppercase()) {
            "GET" -> b.get()
            "POST" -> b.post((body ?: "{}").toRequestBody(mediaJson))
            "PATCH" -> b.patch((body ?: "{}").toRequestBody(mediaJson))
            "DELETE" -> b.delete()
            else -> b.method(method.uppercase(), body?.toRequestBody(mediaJson))
        }
        try {
            client.newCall(b.build()).execute().use { r ->
                Resp(r.code, r.body?.string().orEmpty(), r.header("Content-Range"))
            }
        } catch (e: Exception) {
            throw ApiException(0, "مش قادرين نوصل للسيرفر. اتأكد من النت وجرّب تاني.", e.message)
        }
    }

    suspend fun getJson(path: String, token: String?): String {
        val r = send("GET", path, token = token)
        if (!r.ok) throw ApiException(r.code, friendly(r.code, r.body), r.body)
        return r.body
    }

    companion object {
        fun friendly(code: Int, body: String?): String = when {
            code == 0 -> "مش قادرين نوصل للسيرفر. اتأكد من النت وجرّب تاني."
            code == 401 || code == 403 -> "الجلسة انتهت أو مفيش صلاحية. سجّل دخول تاني بحساب المالك."
            code == 404 -> "الحاجة المطلوبة مش موجودة على السيرفر."
            code == 409 -> "العملية اتعارضت مع تغيير تاني. حدّث وجرّب تاني."
            code >= 500 -> "السيرفر عليه مشكلة دلوقتي. جرّب بعد شوية."
            body?.contains("permission denied") == true -> "مفيش صلاحية للحساب ده على البيانات دي."
            else -> "حصلت مشكلة في الطلب. جرّب تاني."
        }
    }
}
