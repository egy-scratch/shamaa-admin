package com.egywarsha.shamaa.admin.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Description
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import coil.compose.AsyncImage
import com.egywarsha.shamaa.admin.core.Fmt
import com.egywarsha.shamaa.admin.data.ProviderDetail
import com.egywarsha.shamaa.admin.data.VerificationDoc
import com.egywarsha.shamaa.admin.ui.Graph
import com.egywarsha.shamaa.admin.ui.components.EmptyBox
import com.egywarsha.shamaa.admin.ui.components.GhostButton
import com.egywarsha.shamaa.admin.ui.components.Hairline
import com.egywarsha.shamaa.admin.ui.components.KeyValue
import com.egywarsha.shamaa.admin.ui.components.LoadContent
import com.egywarsha.shamaa.admin.ui.components.Panel
import com.egywarsha.shamaa.admin.ui.components.Pill
import com.egywarsha.shamaa.admin.ui.components.PrimaryButton
import com.egywarsha.shamaa.admin.ui.components.ScreenTopBar
import com.egywarsha.shamaa.admin.ui.components.Tone
import com.egywarsha.shamaa.admin.ui.components.rememberAsync
import com.egywarsha.shamaa.admin.ui.theme.LocalShamaaColors
import kotlinx.coroutines.launch

@Composable
fun ProviderDetailScreen(id: String, onBack: () -> Unit, onOpenRequest: (String) -> Unit) {
    val c = LocalShamaaColors.current
    val scope = rememberCoroutineScope()
    val async = rememberAsync(id) { Graph.repo.providerDetail(id) }
    var busy by remember { mutableStateOf(false) }

    Column(Modifier.fillMaxSize()) {
        ScreenTopBar("صفحة المزوّد", onBack = onBack)
        LoadContent(async.value, async.reload) { d ->
            val p = d.provider
            LazyColumn(
                Modifier.fillMaxSize(),
                contentPadding = PaddingValues(16.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp),
            ) {
                item {
                    Column(
                        Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(18.dp))
                            .background(c.card)
                            .border(1.dp, c.line, RoundedCornerShape(18.dp)),
                    ) {
                        if (!p.coverUrl.isNullOrBlank()) {
                            AsyncImage(
                                model = p.coverUrl,
                                contentDescription = null,
                                contentScale = ContentScale.Crop,
                                modifier = Modifier.fillMaxWidth().height(150.dp).clip(
                                    RoundedCornerShape(topStart = 18.dp, topEnd = 18.dp),
                                ),
                            )
                        }
                        Column(Modifier.padding(16.dp)) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Text(
                                    p.name ?: "بدون اسم",
                                    style = MaterialTheme.typography.headlineSmall,
                                    modifier = Modifier.weight(1f),
                                )
                                if (p.verified == true) Pill("موثّق", Tone.Success)
                                else Pill("مش موثّق", Tone.Warn)
                            }
                            Spacer(Modifier.height(4.dp))
                            Text(
                                listOfNotNull(
                                    d.category,
                                    p.city?.takeIf { it.isNotBlank() },
                                    p.phone,
                                ).joinToString(" · "),
                                style = MaterialTheme.typography.bodySmall,
                                color = c.text3,
                            )
                            Spacer(Modifier.height(12.dp))
                            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                PrimaryButton(
                                    if (p.verified == true) "شيل التوثيق" else "وثّق المزوّد",
                                    {
                                        if (busy) return@PrimaryButton
                                        busy = true
                                        scope.launch {
                                            val ok = runCatching {
                                                Graph.repo.setVerified(p.id, p.verified != true)
                                            }.getOrDefault(false)
                                            busy = false
                                            Graph.app.say(if (ok) "اتحفظ." else "التوثيق ماتحفظش. جرّب تاني.")
                                            async.reload()
                                        }
                                    },
                                    enabled = !busy,
                                )
                                GhostButton(
                                    if (p.suspended == true) "رجّع التفعيل" else "إيقاف",
                                    {
                                        if (busy) return@GhostButton
                                        busy = true
                                        scope.launch {
                                            val ok = runCatching {
                                                Graph.repo.setSuspended(p.id, p.suspended != true)
                                            }.getOrDefault(false)
                                            busy = false
                                            Graph.app.say(if (ok) "اتحفظ." else "الإيقاف ماتحفظش. جرّب تاني.")
                                            async.reload()
                                        }
                                    },
                                    enabled = !busy,
                                )
                            }
                        }
                    }
                }

                item {
                    Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                        MiniStat("حجوزات", Fmt.num(d.ordersCount), Modifier.weight(1f))
                        MiniStat("إيراد", Fmt.egpShort(d.revenue), Modifier.weight(1f))
                        MiniStat("عمولة", Fmt.egpShort(d.commission), Modifier.weight(1f))
                    }
                }

                item {
                    Panel {
                        Text("البيانات", style = MaterialTheme.typography.titleMedium)
                        Spacer(Modifier.height(6.dp))
                        KeyValue("الإيميل", p.email ?: "—")
                        KeyValue("الموبايل", p.phone ?: "—")
                        KeyValue("المسؤول", p.contactName ?: "—")
                        KeyValue("العنوان", p.city ?: "—")
                        KeyValue("السعر", (p.priceFrom?.let { Fmt.egp(it) } ?: "—") + " — " + (p.priceTo?.let { Fmt.egp(it) } ?: "—"))
                        KeyValue("السعة", p.capacity?.toString() ?: "—")
                        KeyValue("العربون", p.depositPct?.let { it.toInt().toString() + "%" } ?: "—")
                        KeyValue("الرد خلال", p.responseHours?.let { it.toString() + " ساعة" } ?: "—")
                        KeyValue("مواعيد العمل", p.workingHours ?: "—")
                        KeyValue("الاشتراك", if (p.subActive) "شغال لحد " + Fmt.day(p.subPaidUntil) else "منتهي")
                        if (!p.about.isNullOrBlank()) {
                            Spacer(Modifier.height(8.dp))
                            Text("نبذة", style = MaterialTheme.typography.labelMedium, color = c.text3)
                            Text(p.about, style = MaterialTheme.typography.bodyMedium)
                        }
                    }
                }

                item {
                    Panel {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Text("الأوراق", style = MaterialTheme.typography.titleMedium, modifier = Modifier.weight(1f))
                            Pill(Fmt.num(d.docs.size) + " ورقة", Tone.Neutral)
                        }
                        Spacer(Modifier.height(10.dp))
                        if (d.docs.isEmpty()) {
                            Text("المزوّد مرفعش أوراق لسه.", style = MaterialTheme.typography.bodySmall, color = c.text3)
                        } else {
                            d.docs.forEach { doc ->
                                DocRow(doc)
                                Spacer(Modifier.height(8.dp))
                            }
                        }
                    }
                }

                item {
                    Panel {
                        Text("آخر الحجوزات", style = MaterialTheme.typography.titleMedium)
                        Spacer(Modifier.height(8.dp))
                        if (d.orders.isEmpty()) {
                            Text("مفيش حجوزات.", style = MaterialTheme.typography.bodySmall, color = c.text3)
                        } else {
                            d.orders.take(8).forEach { o ->
                                Row(
                                    Modifier.fillMaxWidth().clickable { onOpenRequest(o.id) }.padding(vertical = 8.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                ) {
                                    Column(Modifier.weight(1f)) {
                                        Text(
                                            (o.contactName ?: "بدون اسم") + " · " + (o.ref ?: ""),
                                            style = MaterialTheme.typography.titleSmall,
                                            maxLines = 1,
                                            overflow = TextOverflow.Ellipsis,
                                        )
                                        Text(
                                            Fmt.egp(o.total) + " · " + Fmt.day(o.eventDate ?: o.createdAt),
                                            style = MaterialTheme.typography.bodySmall,
                                            color = c.text3,
                                        )
                                    }
                                    StatusPill(o.status)
                                }
                                Hairline()
                            }
                        }
                    }
                }

                if (d.reviews.isNotEmpty()) {
                    item {
                        Panel {
                            Text("التقييمات", style = MaterialTheme.typography.titleMedium)
                            Spacer(Modifier.height(8.dp))
                            d.reviews.take(5).forEach { r ->
                                Row(Modifier.fillMaxWidth().padding(vertical = 6.dp)) {
                                    Column(Modifier.weight(1f)) {
                                        Text(
                                            (r.authorName ?: "عميل") + " · " + (r.stars ?: 0) + "★",
                                            style = MaterialTheme.typography.titleSmall,
                                        )
                                        Text(
                                            r.body ?: "",
                                            style = MaterialTheme.typography.bodySmall,
                                            color = c.text3,
                                            maxLines = 3,
                                            overflow = TextOverflow.Ellipsis,
                                        )
                                    }
                                    if (r.hidden == true) Pill("مخفي", Tone.Danger)
                                }
                            }
                        }
                    }
                }

                if (d.items.isNotEmpty()) {
                    item {
                        Panel {
                            Text("الخدمات والأسعار", style = MaterialTheme.typography.titleMedium)
                            Spacer(Modifier.height(8.dp))
                            d.items.take(10).forEach { it ->
                                Row(Modifier.fillMaxWidth().padding(vertical = 5.dp)) {
                                    Text(it.name ?: "—", style = MaterialTheme.typography.bodyMedium, modifier = Modifier.weight(1f))
                                    Text(Fmt.egp(it.price), style = MaterialTheme.typography.labelMedium, color = c.gold)
                                }
                            }
                        }
                    }
                }
                item { Spacer(Modifier.height(16.dp)) }
            }
        }
    }
}

@Composable
private fun MiniStat(label: String, value: String, modifier: Modifier = Modifier) {
    val c = LocalShamaaColors.current
    Column(
        modifier
            .clip(RoundedCornerShape(14.dp))
            .background(c.card)
            .border(1.dp, c.line, RoundedCornerShape(14.dp))
            .padding(12.dp),
    ) {
        Text(label, style = MaterialTheme.typography.labelSmall, color = c.text3)
        Spacer(Modifier.height(4.dp))
        Text(value, style = MaterialTheme.typography.titleLarge, color = c.gold, maxLines = 1)
    }
}

@Composable
fun DocRow(doc: VerificationDoc, onOpen: ((String) -> Unit)? = null) {
    val c = LocalShamaaColors.current
    val urlState = rememberAsync(doc.id) {
        Graph.repo.verification.signedUrl(Graph.repo.token(), com.egywarsha.shamaa.admin.data.Repo.VerificationAdapter.DOC_BUCKET, doc.path)
    }
    val url = (urlState.value as? com.egywarsha.shamaa.admin.ui.components.LoadState.Ready)?.value
    Row(
        Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(12.dp))
            .background(c.raised)
            .then(if (url != null && onOpen != null) Modifier.clickable { onOpen(url) } else Modifier)
            .padding(10.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        if (url != null) {
            AsyncImage(
                model = url,
                contentDescription = doc.label,
                contentScale = ContentScale.Crop,
                modifier = Modifier.size(48.dp).clip(RoundedCornerShape(8.dp)),
            )
        } else {
            Box(
                Modifier.size(48.dp).clip(RoundedCornerShape(8.dp)).background(c.raised2),
                contentAlignment = Alignment.Center,
            ) {
                Icon(
                    Icons.Outlined.Description,
                    null,
                    tint = c.text3,
                    modifier = Modifier.size(20.dp),
                )
            }
        }
        Spacer(Modifier.width(10.dp))
        Column(Modifier.weight(1f)) {
            Text(doc.label ?: doc.kindAr, style = MaterialTheme.typography.titleSmall, maxLines = 1)
            Text(
                Fmt.timeAgo(doc.createdAt) + (doc.fileName?.let { " · " + it } ?: ""),
                style = MaterialTheme.typography.bodySmall,
                color = c.text3,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
            if (!doc.reviewNote.isNullOrBlank()) {
                Text(doc.reviewNote, style = MaterialTheme.typography.bodySmall, color = c.danger, maxLines = 2)
            }
        }
        when (doc.docState) {
            "approved" -> Pill("معتمدة", Tone.Success)
            "rejected" -> Pill("مرفوضة", Tone.Danger)
            else -> Pill("مستنية", Tone.Warn)
        }
    }
}
