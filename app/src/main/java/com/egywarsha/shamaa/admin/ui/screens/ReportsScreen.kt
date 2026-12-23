package com.egywarsha.shamaa.admin.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.unit.dp
import com.egywarsha.shamaa.admin.core.Fmt
import com.egywarsha.shamaa.admin.ui.Graph
import com.egywarsha.shamaa.admin.ui.components.EmptyBox
import com.egywarsha.shamaa.admin.ui.components.LoadContent
import com.egywarsha.shamaa.admin.ui.components.MiniBars
import com.egywarsha.shamaa.admin.ui.components.Panel
import com.egywarsha.shamaa.admin.ui.components.Pill
import com.egywarsha.shamaa.admin.ui.components.ProgressRow
import com.egywarsha.shamaa.admin.ui.components.StatTile
import com.egywarsha.shamaa.admin.ui.components.Tone
import com.egywarsha.shamaa.admin.ui.components.rememberAsync
import com.egywarsha.shamaa.admin.ui.theme.LocalShamaaColors

@Composable
fun ReportsScreen() {
    val c = LocalShamaaColors.current
    val async = rememberAsync("reports") { Graph.repo.reports() }

    Column(Modifier.fillMaxSize()) {
        Row(
            Modifier.fillMaxWidth().padding(start = 18.dp, end = 18.dp, top = 14.dp, bottom = 6.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Text("التقارير", style = MaterialTheme.typography.headlineMedium, modifier = Modifier.weight(1f))
            Pill("آخر ٦ شهور", Tone.Gold)
        }
        LoadContent(async.value, async.reload) { r ->
            if (r.months.isEmpty() && r.confirmedCount == 0) {
                EmptyBox("مفيش أرقام لسه", "أول ما يبقى فيه حجوزات مؤكدة، التقارير هتتكوّن.")
            } else {
                LazyColumn(
                    Modifier.fillMaxSize(),
                    contentPadding = PaddingValues(16.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp),
                ) {
                    item {
                        Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                            StatTile("إيراد مؤكد", Fmt.egpShort(r.totalRevenue), "من الحجوزات المؤكدة", Tone.Success, Modifier.weight(1f))
                            StatTile("عمولة شمعة", Fmt.egpShort(r.totalCommission), "5% من المؤكد", Tone.Gold, Modifier.weight(1f))
                        }
                    }
                    item {
                        Panel {
                            Text("الإيراد بالشهر", style = MaterialTheme.typography.titleMedium)
                            Spacer(Modifier.height(12.dp))
                            MiniBars(r.months.map { it.label to it.revenue })
                            Spacer(Modifier.height(10.dp))
                            r.months.forEach { m ->
                                Row(Modifier.fillMaxWidth().padding(vertical = 3.dp)) {
                                    Text(m.label, style = MaterialTheme.typography.bodySmall, color = c.text3, modifier = Modifier.weight(1f))
                                    Text(Fmt.num(m.orders) + " طلب", style = MaterialTheme.typography.labelSmall, color = c.text3)
                                    Spacer(Modifier.height(0.dp))
                                    Text("   " + Fmt.egpShort(m.revenue), style = MaterialTheme.typography.labelMedium, color = c.gold)
                                }
                            }
                        }
                    }
                    item {
                        Panel {
                            Text("الطلبات", style = MaterialTheme.typography.titleMedium)
                            Spacer(Modifier.height(8.dp))
                            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                Pill("مؤكد " + Fmt.num(r.confirmedCount), Tone.Success)
                                Pill("معتذر " + Fmt.num(r.declinedCount), Tone.Danger)
                                Pill("ملغي " + Fmt.num(r.cancelledCount), Tone.Neutral)
                            }
                            Spacer(Modifier.height(10.dp))
                            Text("معدل القبول", style = MaterialTheme.typography.bodySmall, color = c.text3)
                            Spacer(Modifier.height(6.dp))
                            androidx.compose.foundation.layout.Box(
                                Modifier.fillMaxWidth().height(8.dp).clip(RoundedCornerShape(999.dp)).background(c.raised),
                            ) {
                                androidx.compose.foundation.layout.Box(
                                    Modifier
                                        .fillMaxWidth(r.acceptanceRate.toFloat().coerceIn(0f, 1f))
                                        .height(8.dp)
                                        .clip(RoundedCornerShape(999.dp))
                                        .background(c.success),
                                )
                            }
                            Spacer(Modifier.height(6.dp))
                            Text(
                                (Math.round(r.acceptanceRate * 100)).toString() + "% من الطلبات اللي اتقررت اتقبلت",
                                style = MaterialTheme.typography.labelMedium,
                                color = c.text2,
                            )
                        }
                    }
                    if (r.topProviders.isNotEmpty()) {
                        item {
                            Panel {
                                Text("أفضل المزوّدين", style = MaterialTheme.typography.titleMedium)
                                Spacer(Modifier.height(6.dp))
                                r.topProviders.forEach { p ->
                                    ProgressRow(p.name, p.revenue, r.topProviders.first().revenue)
                                }
                            }
                        }
                    }
                    if (r.topCities.isNotEmpty()) {
                        item {
                            Panel {
                                Text("أفضل المدن", style = MaterialTheme.typography.titleMedium)
                                Spacer(Modifier.height(6.dp))
                                r.topCities.forEach { city ->
                                    ProgressRow(city.city, city.revenue, r.topCities.first().revenue)
                                }
                            }
                        }
                    }
                    item { Spacer(Modifier.height(16.dp)) }
                }
            }
        }
    }
}
