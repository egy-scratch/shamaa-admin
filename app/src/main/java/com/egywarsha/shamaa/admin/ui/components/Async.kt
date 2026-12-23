package com.egywarsha.shamaa.admin.ui.components

import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue

class AsyncState<T>(val value: LoadState<T>, val reload: () -> Unit)

@Composable
fun <T> rememberAsync(vararg keys: Any?, load: suspend () -> T): AsyncState<T> {
    var tick by remember { mutableStateOf(0) }
    val keyList = keys.toList()
    var state by remember(keyList, tick) { mutableStateOf<LoadState<T>>(LoadState.Loading) }
    LaunchedEffect(keyList, tick) {
        state = LoadState.Loading
        state = try {
            LoadState.Ready(load())
        } catch (e: Exception) {
            LoadState.Failed(e.message ?: "حصلت مشكلة غير متوقعة.")
        }
    }
    return AsyncState(state) { tick += 1 }
}

@Composable
fun <T> LoadContent(
    state: LoadState<T>,
    reload: (() -> Unit)? = null,
    loadingText: String = "بنجهّز البيانات…",
    content: @Composable (T) -> Unit,
) {
    when (state) {
        is LoadState.Loading -> LoadingBox(loadingText)
        is LoadState.Failed -> ErrorBox(state.message, reload)
        is LoadState.Ready -> content(state.value)
    }
}
