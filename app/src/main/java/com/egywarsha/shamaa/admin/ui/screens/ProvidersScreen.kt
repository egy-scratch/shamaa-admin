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
import androidx.compose.foundation.shape.CircleShape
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
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.egywarsha.shamaa.admin.core.Fmt
import com.egywarsha.shamaa.admin.data.Provider
import com.egywarsha.shamaa.admin.ui.Graph
import com.egywarsha.shamaa.admin.ui.components.EmptyBox
import com.egywarsha.shamaa.admin.ui.components.LoadContent
import com.egywarsha.shamaa.admin.ui.components.Pill
import com.egywarsha.shamaa.admin.ui.components.Tone
import com.egywarsha.shamaa.admin.ui.components.rememberAsync
import com.egywarsha.shamaa.admin.ui.theme.LocalShamaaColors

private enum class ProviderFilter(val label: String) {
    All("الكل"),
    Verified("موثّق"),
    Unverified("غير موثّق"),
    Suspended("موقوف"),
}

@Composable
fun ProvidersScreen(onOpen: (String) -> Unit) {
    val c = LocalShamaaColors.current
    var search by remember { mutableStateOf("") }
    var filter by remember { mutableStateOf(ProviderFilter.All) }

    val async = rememberAsync(search, filter) {
        val verifiedOnly = when (filter) {
            ProviderFilter.Verified -> true
            ProviderFilter.Unverified -> false
            else -> null
        }
        val activeOnly = when (filter) {
            ProviderFilter.Suspended -> false
            else -> null
        }
        Graph.repo.providers(search = search, verifiedOnly = verifiedOnly, activeOnly = activeOnly)
    }

    Column(Modifier.fillMaxSize()) {
        Row(
            Modifier.fillMaxWidth().padding(start = 18.dp, end = 18.dp, top = 14.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Text("المزوّدين", style = MaterialTheme.typography.headlineMedium, modifier = Modifier.weight(1f))
            Pill("قاعات وخدمات", Tone.Gold)
        }
        OutlinedTextField(
            value = search,
            onValueChange = { search = it },
            placeholder = { Text("دوّر بالاسم أو المدينة أو الموبايل") },
            leadingIcon = { Icon(Icons.Outlined.Search, null, tint = c.text3) },
            trailingIcon = {
                if (search.isNotEmpty()) {
                    IconButton(onClick = { search = "" }) { Icon(Icons.Outlined.Clear, "مسح", tint = c.text3) }
                }
            },
            singleLine = true,
            shape = RoundedCornerShape(14.dp),
            colors = fieldColors(),
            textStyle = MaterialTheme.typography.bodyMedium,
            keyboardOptions = KeyboardOptions(imeAction = ImeAction.Search),
            modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 10.dp),
        )
        Row(
            Modifier.fillMaxWidth().padding(horizontal = 16.dp),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            ProviderFilter.entries.forEach { f ->
                val selected = filter == f
                Box(
                    Modifier
                        .clip(RoundedCornerShape(999.dp))
                        .background(if (selected) c.wash else c.card)
                        .border(1.dp, if (selected) c.gold.copy(alpha = 0.4f) else c.line, RoundedCornerShape(999.dp))
                        .clickable { filter = f }
                        .padding(horizontal = 12.dp, vertical = 6.dp),
                ) {
                    Text(
                        f.label,
                        style = MaterialTheme.typography.labelMedium,
                        color = if (selected) c.gold else c.text2,
                    )
                }
            }
        }

        LoadContent(async.value, async.reload) { list ->
            if (list.isEmpty()) {
                EmptyBox(
                    "مفيش مزوّدين بالفلتر ده",
                    "جرّب تشيل الفلتر أو تدوّر باسم تاني.",
                )
            } else {
                LazyColumn(
                    Modifier.fillMaxSize(),
                    contentPadding = PaddingValues(16.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp),
                ) {
                    items(list) { p -> ProviderCard(p) { onOpen(p.id) } }
                }
            }
        }
    }
}

@Composable
fun ProviderCard(p: Provider, onClick: () -> Unit) {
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
            Modifier.size(42.dp).clip(CircleShape).background(c.wash),
            contentAlignment = Alignment.Center,
        ) {
            Text(
                (p.name ?: "؟").trim().firstOrNull()?.toString() ?: "؟",
                style = MaterialTheme.typography.titleMedium,
                color = c.gold,
            )
        }
        Spacer(Modifier.width(12.dp))
        Column(Modifier.weight(1f)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Text(
                    p.name ?: "بدون اسم",
                    style = MaterialTheme.typography.titleSmall,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                    modifier = Modifier.weight(1f, fill = false),
                )
                if (p.isDemo == true) {
                    Spacer(Modifier.width(6.dp))
                    Pill("تجريبي", Tone.Neutral)
                }
            }
            Spacer(Modifier.height(3.dp))
            Text(
                listOfNotNull(
                    p.city?.takeIf { it.isNotBlank() },
                    p.priceFrom?.let { "من " + Fmt.egpShort(it) },
                    p.capacity?.let { it.toString() + " فرد" },
                ).joinToString(" · ").ifBlank { "بيانات ناقصة" },
                style = MaterialTheme.typography.bodySmall,
                color = c.text3,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
        }
        Column(horizontalAlignment = Alignment.End) {
            if (p.suspended == true) Pill("موقوف", Tone.Danger)
            else if (p.verified == true) Pill("موثّق", Tone.Success)
            else Pill("مش موثّق", Tone.Warn)
            Spacer(Modifier.height(4.dp))
            Text(
                if (p.subActive) "اشتراك شغال" else "اشتراك منتهي",
                style = MaterialTheme.typography.labelSmall,
                color = if (p.subActive) c.success else c.text3,
            )
        }
    }
}
