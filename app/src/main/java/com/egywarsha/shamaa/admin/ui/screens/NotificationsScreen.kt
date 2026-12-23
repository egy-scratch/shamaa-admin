package com.egywarsha.shamaa.admin.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.border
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
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.egywarsha.shamaa.admin.core.Fmt
import com.egywarsha.shamaa.admin.ui.Graph
import com.egywarsha.shamaa.admin.ui.components.EmptyBox
import com.egywarsha.shamaa.admin.ui.components.LoadContent
import com.egywarsha.shamaa.admin.ui.components.Panel
import com.egywarsha.shamaa.admin.ui.components.Pill
import com.egywarsha.shamaa.admin.ui.components.ScreenTopBar
import com.egywarsha.shamaa.admin.ui.components.Tone
import com.egywarsha.shamaa.admin.ui.components.rememberAsync
import com.egywarsha.shamaa.admin.ui.theme.LocalShamaaColors

@Composable
fun NotificationsScreen(onBack: () -> Unit) {
    val c = LocalShamaaColors.current
    val async = rememberAsync("feed") { Graph.repo.feed() }
    Column(Modifier.fillMaxSize()) {
        ScreenTopBar("الإشعارات", "طلبات ومزوّدين وتحويلات عربون", onBack = onBack)
        LoadContent(async.value, async.reload) { feed ->
            if (feed.isEmpty()) {
                EmptyBox("مفيش نشاط لسه", "أول طلب أو مزوّد جديد هيظهر هنا.")
            } else {
                LazyColumn(
                    Modifier.fillMaxSize(),
                    contentPadding = PaddingValues(16.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    item {
                        Row(
                            Modifier.fillMaxWidth().clip(RoundedCornerShape(14.dp)).background(c.wash).padding(12.dp),
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            Text(
                                "الإشعار بيوصل والجهاز مفتوح على التطبيق. الإشعار والتطبيق مقفول محتاج تفعيل FCM من السيرفر.",
                                style = MaterialTheme.typography.bodySmall,
                                color = c.text2,
                            )
                        }
                    }
                    items(feed) { item ->
                        Row(
                            Modifier
                                .fillMaxWidth()
                                .clip(RoundedCornerShape(14.dp))
                                .background(c.card)
                                .border(1.dp, c.line, RoundedCornerShape(14.dp))
                                .padding(12.dp),
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            Box(
                                Modifier.size(34.dp).clip(CircleShape).background(
                                    when (item.kind) {
                                        "deposit" -> c.successWash
                                        "provider" -> c.warnWash
                                        else -> c.wash
                                    },
                                ),
                                contentAlignment = Alignment.Center,
                            ) {
                                Text(
                                    when (item.kind) {
                                        "deposit" -> "₤"
                                        "provider" -> "م"
                                        else -> "ط"
                                    },
                                    style = MaterialTheme.typography.labelLarge,
                                    color = c.gold,
                                )
                            }
                            Spacer(Modifier.width(10.dp))
                            Column(Modifier.weight(1f)) {
                                Text(item.title, style = MaterialTheme.typography.titleSmall, maxLines = 1, overflow = TextOverflow.Ellipsis)
                                Text(item.body, style = MaterialTheme.typography.bodySmall, color = c.text3, maxLines = 2, overflow = TextOverflow.Ellipsis)
                            }
                            Text(Fmt.timeAgo(item.ts), style = MaterialTheme.typography.labelSmall, color = c.text3)
                        }
                    }
                }
            }
        }
    }
}
