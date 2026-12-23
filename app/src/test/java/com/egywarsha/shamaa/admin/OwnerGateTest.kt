package com.egywarsha.shamaa.admin

import com.egywarsha.shamaa.admin.core.Http
import com.egywarsha.shamaa.admin.core.Session
import com.egywarsha.shamaa.admin.data.NotOwnerException
import com.egywarsha.shamaa.admin.data.Profile
import com.egywarsha.shamaa.admin.data.Repo
import com.egywarsha.shamaa.admin.ui.AppVm
import com.egywarsha.shamaa.admin.ui.SessionState
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.test.StandardTestDispatcher
import kotlinx.coroutines.test.advanceUntilIdle
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.runTest
import kotlinx.coroutines.test.setMain
import org.junit.After
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test

/** إثبات إن الدخول للمالك بس: أي دور تاني بيترفض والجلسة بتتقفل. */
@OptIn(ExperimentalCoroutinesApi::class)
class OwnerGateTest {

    private val dispatcher = StandardTestDispatcher()

    @Before
    fun setUp() = Dispatchers.setMain(dispatcher)

    @After
    fun tearDown() = Dispatchers.resetMain()

    @Test
    fun roleMustBeOwner() {
        val repo = Repo(Http(), null)
        assertTrue(repo.isOwner(Profile(id = "u", role = "owner")))
        assertFalse(repo.isOwner(Profile(id = "u", role = "couple")))
        assertFalse(repo.isOwner(Profile(id = "u", role = "provider")))
        assertFalse(repo.isOwner(Profile(id = "u", role = null)))
        assertFalse(repo.isOwner(null))
    }

    @Test
    fun nonOwnerIsRejectedAndSessionCleared() = runTest(dispatcher) {
        var cleared = false
        val fake = object : Repo(Http(), null) {
            override suspend fun signIn(email: String, password: String) = Session(
                accessToken = "a", refreshToken = "r", userId = "u1",
                email = email, fullName = null, expiresAtMillis = Long.MAX_VALUE,
            )
            override suspend fun requireOwner(): Profile = throw NotOwnerException()
            override fun clearSession() {
                cleared = true
            }
        }
        val vm = AppVm(fake)
        vm.signIn("provider@example.com", "pw")
        advanceUntilIdle()

        assertTrue("الحالة لازم تكون خروج", vm.state.value is SessionState.LoggedOut)
        assertTrue(
            "الرسالة لازم توضح إنه مش حساب إدارة",
            vm.loginError.value?.contains("مش حساب إدارة") == true,
        )
        assertTrue("الجلسة لازم تتقفل", cleared)
    }

    @Test
    fun ownerIsAccepted() = runTest(dispatcher) {
        val fake = object : Repo(Http(), null) {
            override suspend fun signIn(email: String, password: String) = Session(
                accessToken = "a", refreshToken = "r", userId = "u1",
                email = email, fullName = null, expiresAtMillis = Long.MAX_VALUE,
            )
            override suspend fun requireOwner(): Profile = Fake.profile
        }
        val vm = AppVm(fake)
        vm.signIn("owner@shamaa.example", "pw")
        advanceUntilIdle()

        val state = vm.state.value
        assertTrue("المالك لازم يدخل", state is SessionState.SignedIn)
        assertTrue((state as SessionState.SignedIn).profile.role == "owner")
    }
}
