package com.egywarsha.shamaa.admin

import androidx.compose.runtime.Composable
import app.cash.paparazzi.DeviceConfig
import app.cash.paparazzi.Paparazzi
import com.android.ide.common.rendering.api.SessionParams
import com.egywarsha.shamaa.admin.ui.AppVm
import com.egywarsha.shamaa.admin.ui.Graph
import com.egywarsha.shamaa.admin.ui.components.AppBackground
import com.egywarsha.shamaa.admin.ui.screens.NotificationsScreen
import com.egywarsha.shamaa.admin.ui.screens.OverviewScreen
import com.egywarsha.shamaa.admin.ui.screens.ProviderDetailScreen
import com.egywarsha.shamaa.admin.ui.screens.ProvidersScreen
import com.egywarsha.shamaa.admin.ui.screens.ReportsScreen
import com.egywarsha.shamaa.admin.ui.screens.RequestDetailScreen
import com.egywarsha.shamaa.admin.ui.screens.RequestsScreen
import com.egywarsha.shamaa.admin.ui.screens.SettingsScreen
import com.egywarsha.shamaa.admin.ui.screens.VerificationScreen
import com.egywarsha.shamaa.admin.ui.theme.ShamaaTheme
import org.junit.Before
import org.junit.Rule
import org.junit.Test

class ScreensTest {

    @get:Rule
    val paparazzi = Paparazzi(
        deviceConfig = DeviceConfig.PIXEL_5.copy(softButtons = false),
        renderingMode = SessionParams.RenderingMode.SHRINK,
        showSystemUi = false,
    )

    @Before
    fun setUp() {
        val fake = FakeRepo()
        Graph.repo = fake
        Graph.app = AppVm(fake)
    }

    private fun shot(night: Boolean, content: @Composable () -> Unit) {
        paparazzi.snapshot {
            ShamaaTheme(night = night) { AppBackground { content() } }
        }
    }

    private val overview: @Composable () -> Unit = {
        OverviewScreen(Fake.profile, {}, {}, {}, {})
    }
    private val providers: @Composable () -> Unit = { ProvidersScreen({}) }
    private val providerDetail: @Composable () -> Unit = { ProviderDetailScreen("p1", {}, {}) }
    private val verification: @Composable () -> Unit = { VerificationScreen({}, {}) }
    private val requests: @Composable () -> Unit = { RequestsScreen({}) }
    private val requestDetail: @Composable () -> Unit = { RequestDetailScreen("o1", {}, {}) }
    private val reports: @Composable () -> Unit = { ReportsScreen() }
    private val notifications: @Composable () -> Unit = { NotificationsScreen({}) }
    private val settings: @Composable () -> Unit = { SettingsScreen(Fake.profile) }

    @Test fun overview_night() = shot(true, overview)
    @Test fun overview_day() = shot(false, overview)
    @Test fun providers_night() = shot(true, providers)
    @Test fun providers_day() = shot(false, providers)
    @Test fun provider_detail_night() = shot(true, providerDetail)
    @Test fun provider_detail_day() = shot(false, providerDetail)
    @Test fun verification_night() = shot(true, verification)
    @Test fun verification_day() = shot(false, verification)
    @Test fun requests_night() = shot(true, requests)
    @Test fun requests_day() = shot(false, requests)
    @Test fun request_detail_night() = shot(true, requestDetail)
    @Test fun request_detail_day() = shot(false, requestDetail)
    @Test fun reports_night() = shot(true, reports)
    @Test fun reports_day() = shot(false, reports)
    @Test fun notifications_night() = shot(true, notifications)
    @Test fun notifications_day() = shot(false, notifications)
    @Test fun settings_night() = shot(true, settings)
    @Test fun settings_day() = shot(false, settings)
}
