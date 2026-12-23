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
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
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
import androidx.compose.ui.unit.dp
import com.egywarsha.shamaa.admin.data.Provider
import com.egywarsha.shamaa.admin.data.VerificationDoc
import com.egywarsha.shamaa.admin.ui.Graph
import com.egywarsha.shamaa.admin.ui.components.EmptyBox
import com.egywarsha.shamaa.admin.ui.components.GhostButton
import com.egywarsha.shamaa.admin.ui.components.LoadContent
import com.egywarsha.shamaa.admin.ui.components.Panel
import com.egywarsha.shamaa.admin.ui.components.Pill
import com.egywarsha.shamaa.admin.ui.components.PrimaryButton
import com.egywarsha.shamaa.admin.ui.components.ScreenTopBar
import com.egywarsha.shamaa.admin.ui.components.Tone
import com.egywarsha.shamaa.admin.ui.components.rememberAsync
import com.egywarsha.shamaa.admin.ui.theme.LocalShamaaColors
import kotlinx.coroutines.launch

private data class Queue(val provider: Provider, val docs: List<VerificationDoc>)

@Composable
fun VerificationScreen(onBack: () -> Unit, onOpenProvider: (String) -> Unit) {
    val c = LocalShamaaColors.current
    val scope = rememberCoroutineScope()
    val async = rememberAsync("verification") {
        val token = Graph.repo.token()
        val docs = Graph.repo.verification.list(token)
        val providers = Graph.repo.providers().associateBy { it.id }
        docs.groupBy { it.providerId ?: "" }
            .mapNotNull { (pid, list) -> providers[pid]?.let { Queue(it, list) } }
            .sortedByDescending { q -> q.docs.any { it.docState == "pending" } }
    }
    var rejectFor by remember { mutableStateOf<Queue?>(null) }
    var reason by remember { mutableStateOf("") }
    var busy by remember { mutableStateOf(false) }

    Column(Modifier.fillMaxSize()) {
        ScreenTopBar("طلبات التوثيق", "أوراق المزوّدين — اعتماد أو رفض بسبب", onBack = onBack)
        LoadContent(async.value, async.reload) { queues ->
            val pending = queues.filter { q -> q.docs.any { it.docState == "pending" } }
            if (queues.isEmpty()) {
                EmptyBox("مفيش أوراق مرفوعة", "لما مزوّد يرفع أوراقه هتظهر هنا للمراجعة.")
            } else {
                LazyColumn(
                    Modifier.fillMaxSize(),
                    contentPadding = PaddingValues(16.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp),
                ) {
                    item {
                        Row(
                            Modifier.fillMaxWidth().clip(RoundedCornerShape(14.dp))
                                .background(c.wash).padding(12.dp),
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            Text(
                                "مستني قرارك: " + pending.size + " مزوّد · الموافقة بتوثّق المزوّد كله وبتظهر البادج.",
                                style = MaterialTheme.typography.bodySmall,
                                color = c.text2,
                            )
                        }
                    }
                    items(queues) { q ->
                        Panel {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Column(Modifier.weight(1f)) {
                                    Text(q.provider.name ?: "بدون اسم", style = MaterialTheme.typography.titleMedium)
                                    Text(
                                        listOfNotNull(q.provider.city, q.provider.phone).joinToString(" · "),
                                        style = MaterialTheme.typography.bodySmall,
                                        color = c.text3,
                                    )
                                }
                                if (q.provider.verified == true) Pill("موثّق", Tone.Success)
                                else Pill("مش موثّق", Tone.Warn)
                            }
                            Spacer(Modifier.height(10.dp))
                            q.docs.forEach { doc ->
                                DocRow(doc)
                                Spacer(Modifier.height(8.dp))
                            }
                            val hasPending = q.docs.any { it.docState == "pending" }
                            if (hasPending) {
                                Spacer(Modifier.height(4.dp))
                                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                    PrimaryButton("اعتمد التوثيق", {
                                        if (busy) return@PrimaryButton
                                        busy = true
                                        scope.launch {
                                            val ok = runCatching {
                                                Graph.repo.verification.decide(Graph.repo.token(), q.provider.id, true, null)
                                            }.getOrDefault(false)
                                            busy = false
                                            Graph.app.say(if (ok) "اتوثّق." else "الموافقة ماتحفظتش. جرّب تاني.")
                                            async.reload()
                                        }
                                    }, enabled = !busy)
                                    GhostButton("رفض", { rejectFor = q; reason = "" }, enabled = !busy)
                                }
                            } else {
                                TextButton(onClick = { onOpenProvider(q.provider.id) }) {
                                    Text("افتح صفحة المزوّد", color = c.gold)
                                }
                            }
                        }
                    }
                }
            }
        }
    }

    val target = rejectFor
    if (target != null) {
        AlertDialog(
            onDismissRequest = { rejectFor = null },
            title = { Text("رفض توثيق " + (target.provider.name ?: "")) },
            text = {
                Column {
                    Text("السبب بيوصل للمزوّد، فاكتبه واضح.", style = MaterialTheme.typography.bodySmall, color = c.text3)
                    Spacer(Modifier.height(10.dp))
                    OutlinedTextField(
                        value = reason,
                        onValueChange = { reason = it },
                        placeholder = { Text("مثال: صورة السجل التجاري مش واضحة") },
                        colors = fieldColors(),
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier.fillMaxWidth(),
                    )
                }
            },
            confirmButton = {
                TextButton(
                    enabled = reason.trim().length >= 3 && !busy,
                    onClick = {
                        busy = true
                        scope.launch {
                            val ok = runCatching {
                                Graph.repo.verification.decide(Graph.repo.token(), target.provider.id, false, reason.trim())
                            }.getOrDefault(false)
                            busy = false
                            rejectFor = null
                            Graph.app.say(if (ok) "اترفض واتبلّغ المزوّد." else "الرفض ماتحفظش. جرّب تاني.")
                            async.reload()
                        }
                    },
                ) { Text("رفض", color = c.danger) }
            },
            dismissButton = { TextButton(onClick = { rejectFor = null }) { Text("إلغاء", color = c.text2) } },
            containerColor = c.card,
        )
    }
}
