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
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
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
import com.egywarsha.shamaa.admin.data.Repo
import com.egywarsha.shamaa.admin.ui.Graph
import com.egywarsha.shamaa.admin.ui.components.GhostButton
import com.egywarsha.shamaa.admin.ui.components.Hairline
import com.egywarsha.shamaa.admin.ui.components.KeyValue
import com.egywarsha.shamaa.admin.ui.components.LoadContent
import com.egywarsha.shamaa.admin.ui.components.LoadState
import com.egywarsha.shamaa.admin.ui.components.Panel
import com.egywarsha.shamaa.admin.ui.components.Pill
import com.egywarsha.shamaa.admin.ui.components.PrimaryButton
import com.egywarsha.shamaa.admin.ui.components.ScreenTopBar
import com.egywarsha.shamaa.admin.ui.components.Tone
import com.egywarsha.shamaa.admin.ui.components.rememberAsync
import com.egywarsha.shamaa.admin.ui.theme.LocalShamaaColors
import kotlinx.coroutines.launch

@Composable
fun RequestDetailScreen(id: String, onBack: () -> Unit, onOpenProvider: (String) -> Unit) {
    val c = LocalShamaaColors.current
    val scope = rememberCoroutineScope()
    val async = rememberAsync(id) { Graph.repo.orderDetail(id) }
    var busy by remember { mutableStateOf(false) }

    Column(Modifier.fillMaxSize()) {
        ScreenTopBar("تفاصيل الطلب", onBack = onBack)
        LoadContent(async.value, async.reload) { b ->
            val o = b.order
            LazyColumn(
                Modifier.fillMaxSize(),
                contentPadding = PaddingValues(16.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp),
            ) {
                item {
                    Panel {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Column(Modifier.weight(1f)) {
                                Text(o.ref ?: "بدون كود", style = MaterialTheme.typography.headlineSmall)
                                Text(
                                    Fmt.dateTime(o.createdAt),
                                    style = MaterialTheme.typography.bodySmall,
                                    color = c.text3,
                                )
                            }
                            StatusPill(o.status)
                        }
                        Spacer(Modifier.height(10.dp))
                        Hairline()
                        Spacer(Modifier.height(8.dp))
                        KeyValue("العميل", o.contactName ?: "—")
                        KeyValue("الموبايل", o.contactPhone ?: "—")
                        KeyValue("الإيميل", o.contactEmail ?: "—")
                        KeyValue("يوم الفرح", Fmt.day(o.eventDate))
                        KeyValue("عدد الضيوف", o.guests?.toString() ?: "—")
                        KeyValue("المزوّد", b.provider?.name ?: "—")
                        if (!o.notes.isNullOrBlank()) KeyValue("ملاحظات", o.notes)
                    }
                }

                item {
                    Panel {
                        Text("البنود", style = MaterialTheme.typography.titleMedium)
                        Spacer(Modifier.height(8.dp))
                        if (b.items.isEmpty()) {
                            Text("مفيش بنود مسجلة على الطلب.", style = MaterialTheme.typography.bodySmall, color = c.text3)
                        } else {
                            b.items.forEach { it ->
                                Row(Modifier.fillMaxWidth().padding(vertical = 4.dp)) {
                                    Text(
                                        (it.name ?: "—") + (it.qty?.let { q -> " ×" + q } ?: ""),
                                        style = MaterialTheme.typography.bodyMedium,
                                        modifier = Modifier.weight(1f),
                                    )
                                    Text(Fmt.egp(it.price), style = MaterialTheme.typography.labelMedium, color = c.text2)
                                }
                            }
                        }
                        Spacer(Modifier.height(10.dp))
                        Hairline()
                        Spacer(Modifier.height(8.dp))
                        KeyValue("الإجمالي قبل الخصم", Fmt.egp(o.subtotal))
                        KeyValue("الخصم", Fmt.egp(o.discount))
                        KeyValue("الإجمالي", Fmt.egp(o.total), mono = true)
                        KeyValue("العربون", Fmt.egp(o.deposit), mono = true)
                        KeyValue("عمولة شمعة (٥٪)", Fmt.egp((o.total ?: 0.0) * 0.05), mono = true)
                    }
                }

                if (b.claims.isNotEmpty()) {
                    item {
                        Panel {
                            Text("تحويل العربون", style = MaterialTheme.typography.titleMedium)
                            Spacer(Modifier.height(8.dp))
                            b.claims.forEach { claim ->
                                Column(
                                    Modifier.fillMaxWidth().padding(vertical = 6.dp),
                                ) {
                                    Row(verticalAlignment = Alignment.CenterVertically) {
                                        Column(Modifier.weight(1f)) {
                                            Text(
                                                Fmt.egp(claim.amount) + " · " + (claim.methodName ?: "—"),
                                                style = MaterialTheme.typography.titleSmall,
                                            )
                                            Text(
                                                listOfNotNull(
                                                    claim.reference?.let { "رقم العملية " + it },
                                                    claim.transferDate?.let { "تاريخ " + Fmt.day(it) },
                                                ).joinToString(" · "),
                                                style = MaterialTheme.typography.bodySmall,
                                                color = c.text3,
                                            )
                                        }
                                        when (claim.state) {
                                            "confirmed" -> Pill("اتأكد", Tone.Success)
                                            "rejected" -> Pill("مرفوض", Tone.Danger)
                                            else -> Pill("مستني", Tone.Warn)
                                        }
                                    }
                                    if (!claim.proofPath.isNullOrBlank()) {
                                        ProofThumb(claim.proofPath)
                                    }
                                    if (claim.state != "confirmed" && claim.state != "rejected") {
                                        Spacer(Modifier.height(6.dp))
                                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                            PrimaryButton("أكد الاستلام", {
                                                if (busy) return@PrimaryButton
                                                busy = true
                                                scope.launch {
                                                    val ok = runCatching {
                                                        Graph.repo.decideDeposit(claim.id, true, null)
                                                    }.getOrDefault(false)
                                                    busy = false
                                                    Graph.app.say(if (ok) "اتأكد." else "التأكيد ماتحفظش.")
                                                    async.reload()
                                                }
                                            }, enabled = !busy)
                                            GhostButton("مش واصل", {
                                                if (busy) return@GhostButton
                                                busy = true
                                                scope.launch {
                                                    val ok = runCatching {
                                                        Graph.repo.decideDeposit(claim.id, false, "مش واصل")
                                                    }.getOrDefault(false)
                                                    busy = false
                                                    Graph.app.say(if (ok) "اتسجّل." else "ماتحفظش. جرّب تاني.")
                                                    async.reload()
                                                }
                                            }, enabled = !busy)
                                        }
                                    }
                                }
                                Hairline()
                            }
                        }
                    }
                }

                if (b.payments.isNotEmpty()) {
                    item {
                        Panel {
                            Text("المدفوعات المسجلة", style = MaterialTheme.typography.titleMedium)
                            Spacer(Modifier.height(8.dp))
                            b.payments.forEach { p ->
                                Row(Modifier.fillMaxWidth().padding(vertical = 4.dp)) {
                                    Text(p.kind ?: "دفعة", style = MaterialTheme.typography.bodyMedium, modifier = Modifier.weight(1f))
                                    Text(Fmt.egp(p.amount), style = MaterialTheme.typography.labelMedium, color = c.gold)
                                }
                            }
                        }
                    }
                }

                item {
                    Panel(onClick = { o.providerId?.let(onOpenProvider) }) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Column(Modifier.weight(1f)) {
                                Text("المزوّد", style = MaterialTheme.typography.labelSmall, color = c.text3)
                                Text(b.provider?.name ?: "—", style = MaterialTheme.typography.titleMedium)
                            }
                            Pill("افتح", Tone.Gold)
                        }
                    }
                }

                item {
                    Panel {
                        Text("المحادثة", style = MaterialTheme.typography.titleMedium)
                        Spacer(Modifier.height(8.dp))
                        if (b.messages.isEmpty()) {
                            Text("مفيش رسائل على الطلب.", style = MaterialTheme.typography.bodySmall, color = c.text3)
                        } else {
                            b.messages.takeLast(12).forEach { m ->
                                Column(Modifier.fillMaxWidth().padding(vertical = 4.dp)) {
                                    Text(
                                        (if (m.senderRole == "provider") "المزوّد" else "العميل") + " · " + Fmt.timeAgo(m.createdAt),
                                        style = MaterialTheme.typography.labelSmall,
                                        color = c.text3,
                                    )
                                    Text(m.body ?: "", style = MaterialTheme.typography.bodyMedium, maxLines = 4, overflow = TextOverflow.Ellipsis)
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
private fun ProofThumb(path: String) {
    val c = LocalShamaaColors.current
    val state = rememberAsync(path) {
        Graph.repo.verification.signedUrl(Graph.repo.token(), Repo.VerificationAdapter.PROOF_BUCKET, path)
    }
    val url = (state.value as? LoadState.Ready)?.value
    if (url != null) {
        AsyncImage(
            model = url,
            contentDescription = "إثبات التحويل",
            contentScale = ContentScale.Crop,
            modifier = Modifier
                .fillMaxWidth()
                .height(140.dp)
                .clip(RoundedCornerShape(12.dp))
                .padding(top = 6.dp),
        )
    } else {
        Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.padding(top = 6.dp)) {
            Box(Modifier.size(36.dp).clip(RoundedCornerShape(8.dp)).background(c.raised2))
            Spacer(Modifier.width(8.dp))
            Text("إثبات التحويل (بيتحمّل…)", style = MaterialTheme.typography.bodySmall, color = c.text3)
        }
    }
}
