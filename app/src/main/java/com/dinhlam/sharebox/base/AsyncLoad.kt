package com.dinhlam.sharebox.base

sealed class AsyncLoad<out T>(
    val data: T?,
    val completed: Boolean,
    val success: Boolean
) {
    data object UnInitialized : AsyncLoad<Nothing>(null, false, false)
    data object Loading : AsyncLoad<Nothing>(null, false, false)
    data class Success<T>(val value: T) : AsyncLoad<T>(value, true, true)
    data class Failed(val error: Throwable) : AsyncLoad<Nothing>(null, true, false)
}