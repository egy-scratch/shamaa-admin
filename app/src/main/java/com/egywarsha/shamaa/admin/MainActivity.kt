package com.egywarsha.shamaa.admin

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import com.egywarsha.shamaa.admin.ui.Graph
import com.egywarsha.shamaa.admin.ui.SessionState
import com.egywarsha.shamaa.admin.ui.components.AppBackground
import com.egywarsha.shamaa.admin.ui.components.ErrorBox
import com.egywarsha.shamaa.admin.ui.components.LoadingBox
import com.egywarsha.shamaa.admin.ui.nav.AppNav
import com.egywarsha.shamaa.admin.ui.screens.LoginScreen
import com.egywarsha.shamaa.admin.notify.Notifier
import com.egywarsha.shamaa.admin.ui.theme.ShamaaTheme
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.ui.platform.LocalContext
import android.Manifest
import android.os.Build

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        Graph.init(this)
        setContent {
            val night by Graph.app.night.collectAsState()
            ShamaaTheme(night = night) {
                AppBackground {
                    Root()
                }
            }
        }
    }
}

@Composable
private fun Root() {
    val state by Graph.app.state.collectAsState()
    val signingIn by Graph.app.signingIn.collectAsState()
    val error by Graph.app.loginError.collectAsState()

    LaunchedEffect(Unit) {
        if (state is SessionState.Booting) Graph.app.boot()
    }

    Box(Modifier.fillMaxSize()) {
        when (val s = state) {
            is SessionState.Booting -> LoadingBox("بنتأكد من حساب المالك…")
            is SessionState.LoggedOut -> LoginScreen(
                signingIn = signingIn,
                error = error,
                onSignIn = { email, password -> Graph.app.signIn(email, password) },
            )
            is SessionState.Failed -> ErrorBox(s.message) { Graph.app.boot() }
            is SessionState.SignedIn -> {
                NotifierLauncher()
                AppNav(profile = s.profile)
            }
        }
    }
}

@Composable
private fun NotifierLauncher() {
    val context = LocalContext.current
    val permission = rememberLauncherForActivityResult(ActivityResultContracts.RequestPermission()) { }
    LaunchedEffect(Unit) {
        Notifier.ensureChannel(context)
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU && !Notifier.canPost(context)) {
            permission.launch(Manifest.permission.POST_NOTIFICATIONS)
        }
        Notifier.watch(Graph.repo, context)
    }
}
