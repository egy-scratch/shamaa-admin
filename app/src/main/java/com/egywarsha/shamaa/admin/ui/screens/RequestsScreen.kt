package com.egywarsha.shamaa.admin.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Clear
import androidx.compose.material.icons.outlined.Search
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.unit.dp
import com.egywarsha.shamaa.admin.core.Fmt
import com.egywarsha.shamaa.admin.ui.Graph
import com.egywarsha.shamaa.admin.ui.components.EmptyBox
import com.egywarsha.shamaa.admin.ui.components.LoadContent
import com.egywarsha.shamaa.admin.ui.components.Pill
import com.egywarsha.shamaa.admin.ui.components.Tone
import com.egywarsha.shamaa.admin.ui.components.rememberAsync
import com.egywarsha.shamaa.admin.ui.theme.LocalShamaaColors

private val statusFilters = listOf(
    "all" to "الكل",
    "new" to "مستني رد",
    "accepted" to "مؤكد",
    "declined" to "معتذر",
    "cancelled" to "ملغي",
    "completed" to "تم",
)

@Composable
fun RequestsScreen(onOpen: (String) -> Unit) {
    val c = LocalShamaaColors.current
    var status by remember { mutableStateOf("all") }
    var search by remember { mutableStateOf("") }
    val async = rememberAsync(status, search) { Graph.repo.orders(status = status, search = search) }

    Column(Modifier.fillMaxSize()) {
        Row(
            Modifier.fillMaxWidth().padding(start = 18.dp, end = 18.dp, top = 14.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Text("الطلبات", style = MaterialTheme.typography.headlineMedium, modifier = Modifier.weight(1f))
        }
        OutlinedTextField(
            value = search,
            onValueChange = { search = it },
            placeholder = { Text("دوّر بكود الطلب أو اسم العميل") },
            leadingIcon = { Icon(Icons.Outlined.Search, null, tint = c.text3) },
            trailingIcon = {
                if (search.isNotEmpty()) IconButton(onClick = { search = "" }) {
                    Icon(Icons.Outlined.Clear, "مسح", tint = c.text3)
                }
            },
            singleLine = true,
            shape = RoundedCornerShape(14.dp),
            colors = fieldColors(),
            textStyle = MaterialTheme.typography.bodyMedium,
            keyboardOptions = KeyboardOptions(imeAction = ImeAction.Search),
            modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 10.dp),
        )
        androidx.compose.foundation.lazy.LazyRow(
            Modifier.fillMaxWidth(),
            contentPadding = PaddingValues(horizontal = 16.dp),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            items(statusFilters.size) { i ->
                val (key, label) = statusFilters[i]
                val selected = status == key
                Box(
                    Modifier
                        .clip(RoundedCornerShape(999.dp))
                        .background(if (selected) c.wash else c.card)
                        .border(1.dp, if (selected) c.gold.copy(alpha = 0.4f) else c.line, RoundedCornerShape(999.dp))
                        .clickable { status = key }
                        .padding(horizontal = 12.dp, vertical = 6.dp),
                ) {
                    Text(label, style = MaterialTheme.typography.labelMedium, color = if (selected) c.gold else c.text2)
                }
            }
        }
        LoadContent(async.value, async.reload) { list ->
            if (list.isEmpty()) {
                EmptyBox("مفيش طلبات بالفلتر ده", "جرّب حالة تانية أو امسح البحث.")
            } else {
                LazyColumn(
                    Modifier.fillMaxSize(),
                    contentPadding = PaddingValues(16.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp),
                ) {
                    item {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Text(
                                Fmt.num(list.size) + " طلب",
                                style = MaterialTheme.typography.labelMedium,
                                color = c.text3,
                                modifier = Modifier.weight(1f),
                            )
                            Pill("إجمالي " + Fmt.egpShort(list.sumOf { it.total ?: 0.0 }), Tone.Gold)
                        }
                    }
                    items(list) { o -> OrderRow(o) { onOpen(o.id) } }
                }
            }
        }
    }
}
