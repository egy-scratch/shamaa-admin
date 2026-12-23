package com.egywarsha.shamaa.admin.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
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
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.ChevronLeft
import androidx.compose.material.icons.outlined.Notifications
import androidx.compose.material.icons.outlined.Refresh
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.egywarsha.shamaa.admin.core.Fmt
import com.egywarsha.shamaa.admin.data.Overview
import com.egywarsha.shamaa.admin.data.Profile
import com.egywarsha.shamaa.admin.data.RequestOrder
import com.egywarsha.shamaa.admin.ui.Graph
import com.egywarsha.shamaa.admin.ui.components.LoadContent
import com.egywarsha.shamaa.admin.ui.components.LoadState
import com.egywarsha.shamaa.admin.ui.components.Panel
import com.egywarsha.shamaa.admin.ui.components.Pill
import com.egywarsha.shamaa.admin.ui.components.StatTile
import com.egywarsha.shamaa.admin.ui.components.Tone
import com.egywarsha.shamaa.admin.ui.components.rememberAsync
import com.egywarsha.shamaa.admin.ui.theme.LocalShamaaColors

@Composable
fun OverviewScreen(
    profile: Profile,
    onOpenNotifications: () -> Unit,
    onOpenVerification: () -> Unit,
    onOpenRequest: (String) -> Unit,
    onOpenProviders: () -> Unit,
) {
    val c = LocalShamaaColors.current
    val async = rememberAsync("overview") { Graph.repo.overview() }

    Column(Modifier.fillMaxSize()) {
        Row(
            Modifier.fillMaxWidth().padding(start = 18.dp, end = 8.dp, top = 14.dp, bottom = 6.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Column(Modifier.weight(1f)) {
                Text(
                    "أهلاً، " + (profile.fullName?.split(" ")?.firstOrNull() ?: "يا صاحب شمعة"),
                    style = MaterialTheme.typography.headlineMedium,
                )
                Text(
                    "ملخص شمعة النهاردة · " + Fmt.day(java.time.OffsetDateTime.now().toString()),
                    style = MaterialTheme.typography.bodySmall,
                    color = c.text3,
                )
            }
            IconButton(onClick = { async.reload() }) {
                Icon(Icons.Outlined.Refresh, "تحديث", tint = c.gold)
            }
            IconButton(onClick = onOpenNotifications) {
                Icon(Icons.Outlined.Notifications, "الإشعارات", tint = c.text2)
            }
        }

        LoadContent(async.value, async.reload) { o ->
            LazyColumn(
                Modifier.fillMaxSize(),
                contentPadding = androidx.compose.foundation.layout.PaddingValues(horizontal = 16.dp, vertical = 10.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp),
            ) {
                if (o.isDemoData) {
                    item {
                        Row(
                            Modifier.fillMaxWidth().clip(RoundedCornerShape(14.dp))
                                .background(c.warnWash).padding(12.dp),
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            Text(
                                "كل المزوّدين المسجّلين دلوقتي بيانات تجريبية. الأرقام دي مش حقيقية.",
                                style = MaterialTheme.typography.bodySmall,
                                color = c.warn,
                            )
                        }
                    }
                }

                item {
                    Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                        StatTile(
                            "طلبات النهاردة",
                            Fmt.num(o.ordersToday),
                            "الأسبوع " + Fmt.num(o.ordersWeek) + " · الشهر " + Fmt.num(o.ordersMonth),
                            Tone.Gold,
                            Modifier.weight(1f),
                        )
                        StatTile(
                            "قيمة الحجوزات المؤكدة",
                            Fmt.egpShort(o.confirmedValue),
                            "ج.م · " + Fmt.num(o.ordersNew) + " طلب مستني رد",
                            Tone.Success,
                            Modifier.weight(1f),
                        )
                    }
                }
                item {
                    Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                        StatTile(
                            "عمولة شمعة",
                            Fmt.egpShort(o.commission),
                            "٥٪ من المؤكد",
                            Tone.Gold,
                            Modifier.weight(1f),
                        )
                        StatTile(
                            "المزوّدين",
                            Fmt.num(o.providersTotal),
                            "موثّق " + Fmt.num(o.providersVerified) + " · غير موثّق " + Fmt.num(o.providersTotal - o.providersVerified),
                            Tone.Neutral,
                            Modifier.weight(1f),
                        )
                    }
                }
                item {
                    Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                        StatTile(
                            "عربون اتأكد",
                            Fmt.num(o.depositsConfirmed),
                            "مستني تأكيد " + Fmt.num(o.depositsWaiting),
                            Tone.Success,
                            Modifier.weight(1f),
                        )
                        StatTile(
                            "أوراق توثيق مستنية",
                            Fmt.num(o.providersPendingDocs),
                            if (o.providersPendingDocs > 0) "افتحها وقرر" else "مفيش حاجة مستنية",
                            if (o.providersPendingDocs > 0) Tone.Warn else Tone.Neutral,
                            Modifier.weight(1f),
                        )
                    }
                }

                item { Spacer(Modifier.height(2.dp)) }

                if (o.providersPendingDocs > 0) {
                    item {
                        Panel(onClick = onOpenVerification) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Column(Modifier.weight(1f)) {
                                    Text("طلبات توثيق مستنية قرارك", style = MaterialTheme.typography.titleMedium)
                                    Spacer(Modifier.height(2.dp))
                                    Text(
                                        Fmt.num(o.providersPendingDocs) + " ورقة مرفوعة من مزوّدين.",
                                        style = MaterialTheme.typography.bodySmall,
                                        color = c.text3,
                                    )
                                }
                                Icon(Icons.Outlined.ChevronLeft, null, tint = c.gold)
                            }
                        }
                    }
                }

                if (o.subsExpiring.isNotEmpty()) {
                    item {
                        Panel {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Text("اشتراكات قربت تخلص", style = MaterialTheme.typography.titleMedium, modifier = Modifier.weight(1f))
                                Pill(Fmt.num(o.subsExpiring.size) + " مزوّد", Tone.Warn)
                            }
                            Spacer(Modifier.height(8.dp))
                            o.subsExpiring.take(4).forEach { p ->
                                Row(
                                    Modifier.fillMaxWidth().padding(vertical = 6.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                ) {
                                    Text(
                                        p.name ?: "بدون اسم",
                                        style = MaterialTheme.typography.bodyMedium,
                                        modifier = Modifier.weight(1f),
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis,
                                    )
                                    Text(
                                        (p.subDaysLeft ?: 0).toString() + " يوم",
                                        style = MaterialTheme.typography.labelMedium,
                                        color = if ((p.subDaysLeft ?: 0) <= 3) c.danger else c.warn,
                                    )
                                }
                            }
                        }
                    }
                }

                item {
                    Row(
                        Modifier.fillMaxWidth().padding(top = 6.dp),
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Text("آخر الطلبات", style = MaterialTheme.typography.headlineSmall, modifier = Modifier.weight(1f))
                        Text(
                            "كل الطلبات",
                            style = MaterialTheme.typography.labelMedium,
                            color = c.gold,
                            modifier = Modifier.clickable { onOpenProviders() },
                        )
                    }
                }

                if (o.latestOrders.isEmpty()) {
                    item {
                        Panel {
                            Text("مفيش طلبات لسه.", style = MaterialTheme.typography.bodyMedium, color = c.text3)
                        }
                    }
                } else {
                    items(o.latestOrders) { order ->
                        OrderRow(order) { onOpenRequest(order.id) }
                    }
                }

                item { Spacer(Modifier.height(20.dp)) }
            }
        }
    }
}

@Composable
fun OrderRow(order: RequestOrder, onClick: () -> Unit) {
    val c = LocalShamaaColors.current
    Row(
        Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(16.dp))
            .background(c.card)
            .border(1.dp, c.line, RoundedCornerShape(16.dp))
            .clickable { onClick() }
            .padding(14.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Box(
            Modifier.size(38.dp).clip(CircleShape).background(c.wash),
            contentAlignment = Alignment.Center,
        ) {
            Text(
                (order.contactName ?: "؟").firstOrNull()?.toString() ?: "؟",
                style = MaterialTheme.typography.titleMedium,
                color = c.gold,
            )
        }
        Spacer(Modifier.width(12.dp))
        Column(Modifier.weight(1f)) {
            Text(
                (order.contactName ?: "بدون اسم") + " · " + (order.ref ?: ""),
                style = MaterialTheme.typography.titleSmall,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
            Spacer(Modifier.height(2.dp))
            Text(
                Fmt.egp(order.total) + " · " + Fmt.day(order.eventDate ?: order.createdAt),
                style = MaterialTheme.typography.bodySmall,
                color = c.text3,
                maxLines = 1,
            )
        }
        StatusPill(order.status)
    }
}

@Composable
fun StatusPill(status: String?) {
    val (text, tone) = when (status) {
        "new" -> "مستني رد" to Tone.Warn
        "accepted" -> "مؤكد" to Tone.Success
        "declined" -> "معتذر عنه" to Tone.Danger
        "cancelled" -> "ملغي" to Tone.Danger
        "completed" -> "تم" to Tone.Gold
        "queued" -> "في الانتظار" to Tone.Neutral
        else -> (status ?: "—") to Tone.Neutral
    }
    Pill(text, tone)
}
