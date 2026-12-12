package com.codex.remote

import android.Manifest
import android.content.Intent
import android.content.pm.PackageManager
import android.net.Uri
import android.os.Build
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.viewModels
import androidx.core.content.ContextCompat
import com.codex.remote.ui.CodexRemoteApp

class MainActivity : ComponentActivity() {
    private val appViewModel: AppViewModel by viewModels()
    private val padExtension: PadExtension? by lazy(::loadPadExtension)

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        handleIntent(intent)
        requestNotificationPermission()
        enableEdgeToEdge()
        setContent {
            CodexRemoteApp(appViewModel, padExtension)
        }
    }

    override fun onNewIntent(intent: Intent) {
        super.onNewIntent(intent)
        setIntent(intent)
        handleIntent(intent)
    }

    override fun onResume() {
        super.onResume()
        appViewModel.onAppResumed()
    }

    override fun onStop() {
        appViewModel.onAppBackgrounded()
        super.onStop()
    }

    private fun requestNotificationPermission() {
        if (Build.VERSION.SDK_INT < Build.VERSION_CODES.TIRAMISU) return
        if (ContextCompat.checkSelfPermission(this, Manifest.permission.POST_NOTIFICATIONS) ==
            PackageManager.PERMISSION_GRANTED
        ) {
            return
        }
        val preferences = getSharedPreferences("codex_remote_runtime", MODE_PRIVATE)
        if (preferences.getBoolean(KEY_NOTIFICATION_PERMISSION_ASKED, false)) return
        preferences.edit().putBoolean(KEY_NOTIFICATION_PERMISSION_ASKED, true).apply()
        requestPermissions(arrayOf(Manifest.permission.POST_NOTIFICATIONS), REQUEST_NOTIFICATIONS)
    }

    private fun handleIntent(intent: Intent?) {
        intent ?: return
        intent.getStringExtra(RemoteNotifier.EXTRA_THREAD_ID)
            ?.takeIf(String::isNotBlank)
            ?.let(appViewModel::openThreadFromNotification)

        if (intent.getBooleanExtra(EXTRA_SHARE_HANDLED, false)) return
        val text = intent.getCharSequenceExtra(Intent.EXTRA_TEXT)?.toString().orEmpty()
        val uris = when (intent.action) {
            Intent.ACTION_SEND, Intent.ACTION_SEND_MULTIPLE -> intent.sharedUris()
            Intent.ACTION_VIEW -> listOfNotNull(intent.data)
            else -> emptyList()
        }
        if (text.isBlank() && uris.isEmpty()) return
        appViewModel.acceptInboundShare(text, uris.map(Uri::toString))
        intent.putExtra(EXTRA_SHARE_HANDLED, true)
    }

    private fun Intent.sharedUris(): List<Uri> {
        val values = buildList<Uri> {
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
                getParcelableExtra(Intent.EXTRA_STREAM, Uri::class.java)?.let { add(it) }
                getParcelableArrayListExtra(Intent.EXTRA_STREAM, Uri::class.java)?.let { addAll(it) }
            } else {
                @Suppress("DEPRECATION")
                (getParcelableExtra(Intent.EXTRA_STREAM) as? Uri)?.let { add(it) }
                @Suppress("DEPRECATION")
                val streamList: ArrayList<Uri>? = getParcelableArrayListExtra(Intent.EXTRA_STREAM)
                streamList?.let { addAll(it) }
            }
            clipData?.let { clip ->
                for (index in 0 until clip.itemCount) {
                    clip.getItemAt(index).uri?.let { add(it) }
                }
            }
        }
        return values.distinct()
    }

    private fun loadPadExtension(): PadExtension? {
        if (!BuildConfig.PAD_EDITION) return null
        return runCatching {
            Class.forName("com.codex.remote.pad.PadExtensionImpl")
                .getDeclaredConstructor()
                .newInstance() as PadExtension
        }.getOrNull()
    }

    private companion object {
        const val EXTRA_SHARE_HANDLED = "com.codex.remote.extra.SHARE_HANDLED"
        const val KEY_NOTIFICATION_PERMISSION_ASKED = "notification_permission_asked"
        const val REQUEST_NOTIFICATIONS = 401
    }
}
