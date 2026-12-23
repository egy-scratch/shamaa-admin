package com.egywarsha.shamaa.admin.ui.components

sealed interface LoadState<out T> {
    data object Loading : LoadState<Nothing>
    data class Failed(val message: String) : LoadState<Nothing>
    data class Ready<T>(val value: T) : LoadState<T>
}
