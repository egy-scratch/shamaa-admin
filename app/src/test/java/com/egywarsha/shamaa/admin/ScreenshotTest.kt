package com.egywarsha.shamaa.admin

import androidx.compose.foundation.layout.padding
import androidx.compose.ui.unit.dp
import app.cash.paparazzi.DeviceConfig
import app.cash.paparazzi.Paparazzi
import com.android.ide.common.rendering.api.SessionParams
import com.egywarsha.shamaa.admin.ui.components.AppBackground
import com.egywarsha.shamaa.admin.ui.components.EmptyBox
import com.egywarsha.shamaa.admin.ui.components.ErrorBox
import com.egywarsha.shamaa.admin.ui.screens.LoginScreen
import com.egywarsha.shamaa.admin.ui.theme.ShamaaTheme
import org.junit.Rule
import org.junit.Test

class ScreenshotTest {

    @get:Rule
    val paparazzi = Paparazzi(
        deviceConfig = DeviceConfig.PIXEL_5.copy(softButtons = false),
        renderingMode = SessionParams.RenderingMode.SHRINK,
        showSystemUi = false,
    )

    @Test
    fun login_night() {
        paparazzi.snapshot {
            ShamaaTheme(night = true) { AppBackground { LoginScreen(false, null) { _, _ -> } } }
        }
    }

    @Test
    fun login_day() {
        paparazzi.snapshot {
            ShamaaTheme(night = false) { AppBackground { LoginScreen(false, null) { _, _ -> } } }
        }
    }

    @Test
    fun login_error() {
        paparazzi.snapshot {
            ShamaaTheme(night = true) {
                AppBackground { LoginScreen(false, "الإيميل أو كلمة السر غلط.") { _, _ -> } }
            }
        }
    }

    @Test
    fun buttons_day() {
        paparazzi.snapshot {
            ShamaaTheme(night = false) {
                AppBackground {
                    androidx.compose.foundation.layout.Column(
                        androidx.compose.ui.Modifier.padding(16.dp),
                        verticalArrangement = androidx.compose.foundation.layout.Arrangement.spacedBy(12.dp),
                    ) {
                        com.egywarsha.shamaa.admin.ui.components.PrimaryButton("مفعّل", {}, fillWidth = true)
                        com.egywarsha.shamaa.admin.ui.components.PrimaryButton("مش مفعّل", {}, enabled = false, fillWidth = true)
                        com.egywarsha.shamaa.admin.ui.components.GhostButton("زر ثانوي", {}, fillWidth = true)
                    }
                }
            }
        }
    }

    @Test
    fun buttons_night() {
        paparazzi.snapshot {
            ShamaaTheme(night = true) {
                AppBackground {
                    androidx.compose.foundation.layout.Column(
                        androidx.compose.ui.Modifier.padding(16.dp),
                        verticalArrangement = androidx.compose.foundation.layout.Arrangement.spacedBy(12.dp),
                    ) {
                        com.egywarsha.shamaa.admin.ui.components.PrimaryButton("مفعّل", {}, fillWidth = true)
                        com.egywarsha.shamaa.admin.ui.components.PrimaryButton("مش مفعّل", {}, enabled = false, fillWidth = true)
                        com.egywarsha.shamaa.admin.ui.components.GhostButton("زر ثانوي", {}, fillWidth = true)
                    }
                }
            }
        }
    }

    @Test
    fun states_night() {
        paparazzi.snapshot {
            ShamaaTheme(night = true) {
                AppBackground {
                    androidx.compose.foundation.layout.Column {
                        EmptyBox("مفيش طلبات بالفلتر ده", "جرّب تشيل الفلتر.")
                        ErrorBox("مش قادرين نوصل للسيرفر. اتأكد من النت.") { }
                    }
                }
            }
        }
    }
}
