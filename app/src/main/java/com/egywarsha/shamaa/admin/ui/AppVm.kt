package com.egywarsha.shamaa.admin.ui

import com.egywarsha.shamaa.admin.data.NotOwnerException
import com.egywarsha.shamaa.admin.data.Profile
import com.egywarsha.shamaa.admin.data.Repo
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.launch

sealed interface SessionState {
    data object Booting : SessionState
    data object LoggedOut : SessionState
    data class SignedIn(val profile: Profile) : SessionState
    data class Failed(val message: String) : SessionState
}

class AppVm(private val repo: Repo) {
    val state = MutableStateFlow<SessionState>(SessionState.Booting)
    val night = MutableStateFlow(true)
    val signingIn = MutableStateFlow(false)
    val loginError = MutableStateFlow<String?>(null)
    val toast = MutableStateFlow<String?>(null)

    private val scope = CoroutineScope(SupervisorJob() + Dispatchers.Main.immediate)

    fun boot() {
        scope.launch {
            val s = repo.loadSession()
            if (s == null) {
                state.value = SessionState.LoggedOut
                return@launch
            }
            state.value = try {
                SessionState.SignedIn(repo.requireOwner())
            } catch (e: NotOwnerException) {
                repo.clearSession()
                SessionState.LoggedOut
            } catch (e: Exception) {
                // مشكلة نت: بيفضل مسجّل لكن الشاشة هتقول المشكلة
                SessionState.Failed(e.message ?: "مش قادرين نتحقق من الحساب.")
            }
        }
    }

    fun signIn(email: String, password: String) {
        if (signingIn.value) return
        signingIn.value = true
        loginError.value = null
        scope.launch {
            try {
                val session = repo.signIn(email, password)
                repo.persist(session)
                val profile = repo.requireOwner()
                state.value = SessionState.SignedIn(profile)
            } catch (e: NotOwnerException) {
                repo.clearSession()
                state.value = SessionState.LoggedOut
                loginError.value = "الحساب ده مش حساب إدارة. الدخول للمالك بس."
            } catch (e: Exception) {
                loginError.value = e.message ?: "الدخول متمّش. جرّب تاني."
            } finally {
                signingIn.value = false
            }
        }
    }

    fun signOut() {
        repo.clearSession()
        state.value = SessionState.LoggedOut
        loginError.value = null
    }

    fun say(msg: String) {
        toast.value = msg
    }

    fun clearToast() {
        toast.value = null
    }

    fun toggleTheme() {
        night.value = !night.value
    }
}
