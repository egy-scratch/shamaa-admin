package com.egywarsha.shamaa.admin.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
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
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.unit.dp
import com.egywarsha.shamaa.admin.core.Config
import com.egywarsha.shamaa.admin.data.Profile
import com.egywarsha.shamaa.admin.ui.Graph
import com.egywarsha.shamaa.admin.ui.components.GhostButton
import com.egywarsha.shamaa.admin.ui.components.InitialsAvatar
import com.egywarsha.shamaa.admin.ui.components.Panel
import com.egywarsha.shamaa.admin.ui.components.Pill
import com.egywarsha.shamaa.admin.ui.components.Tone
import com.egywarsha.shamaa.admin.ui.theme.LocalShamaaColors

@Composable
fun SettingsScreen(profile: Profile) {
    val c = LocalShamaaColors.current
    val night by Graph.app.night.collectAsState()
    Column(Modifier.fillMaxSize()) {
        Row(
            Modifier.fillMaxWidth().padding(start = 18.dp, end = 18.dp, top = 14.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) { Text("الإعدادات", style = MaterialTheme.typography.headlineMedium) }
        LazyColumn(
            Modifier.fillMaxSize(),
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            item {
                Panel {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        InitialsAvatar(profile.fullName ?: profile.email, size = 52)
                        Spacer(Modifier.padding(6.dp))
                        Column(Modifier.weight(1f)) {
                            Text(profile.fullName ?: "حساب المالك", style = MaterialTheme.typography.titleMedium)
                            Text(profile.email ?: "—", style = MaterialTheme.typography.bodySmall, color = c.text3)
                        }
                        Pill("مالك", Tone.Gold)
                    }
                    Spacer(Modifier.height(10.dp))
                    Text(
                        "الدخول بحساب المالك بس، وكل عملية إدارية بتمر على صلاحيات السيرفر.",
                        style = MaterialTheme.typography.bodySmall,
                        color = c.text3,
                    )
                }
            }
            item {
                Panel {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Column(Modifier.weight(1f)) {
                            Text("الوضع الليلي", style = MaterialTheme.typography.titleMedium)
                            Text("زي هوية شمعة الأساسية", style = MaterialTheme.typography.bodySmall, color = c.text3)
                        }
                        Switch(
                            checked = night,
                            onCheckedChange = { Graph.app.toggleTheme() },
                            colors = SwitchDefaults.colors(
                                checkedThumbColor = c.onGold,
                                checkedTrackColor = c.gold,
                                uncheckedThumbColor = c.text3,
                                uncheckedTrackColor = c.raised2,
                            ),
                        )
                    }
                }
            }
            item {
                Panel {
                    Text("عن التطبيق", style = MaterialTheme.typography.titleMedium)
                    Spacer(Modifier.height(6.dp))
                    Row(Modifier.fillMaxWidth()) {
                        Text("النسخة", style = MaterialTheme.typography.bodyMedium, color = c.text3, modifier = Modifier.weight(1f))
                        Text(Config.APP_VERSION + " (" + Config.VERSION_CODE + ")", style = MaterialTheme.typography.labelMedium)
                    }
                    Row(Modifier.fillMaxWidth().padding(top = 6.dp)) {
                        Text("الباكدج", style = MaterialTheme.typography.bodyMedium, color = c.text3, modifier = Modifier.weight(1f))
                        Text("com.egywarsha.shamaa.admin", style = MaterialTheme.typography.labelSmall)
                    }
                    Row(Modifier.fillMaxWidth().padding(top = 6.dp)) {
                        Text("قاعدة البيانات", style = MaterialTheme.typography.bodyMedium, color = c.text3, modifier = Modifier.weight(1f))
                        Text("شمعة على Supabase", style = MaterialTheme.typography.labelMedium)
                    }
                }
            }
            item {
                Panel {
                    Text("الإشعارات", style = MaterialTheme.typography.titleMedium)
                    Spacer(Modifier.height(6.dp))
                    Text(
                        "إشعار محلي بيطلع لما يوصل طلب جديد والتطبيق مفتوح. للتنبيه والتطبيق مقفول لازم FCM من السيرفر.",
                        style = MaterialTheme.typography.bodySmall,
                        color = c.text3,
                    )
                }
            }
            item {
                GhostButton("تسجيل خروج", { Graph.app.signOut() }, fillWidth = true)
            }
            item { Spacer(Modifier.height(20.dp)) }
        }
    }
}
