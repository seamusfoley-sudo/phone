package ie.spnvoip.phone

import android.Manifest
import android.annotation.SuppressLint
import android.content.Context
import android.content.Intent
import android.net.Uri
import android.os.PowerManager
import android.provider.Settings
import android.os.Build
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.safeDrawingPadding
import ie.spnvoip.phone.ui.AccountHeader
import ie.spnvoip.phone.ui.BatteryBanner
import ie.spnvoip.phone.ui.BottomBar
import ie.spnvoip.phone.ui.ContactsScreen
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Modifier
import ie.spnvoip.phone.ui.CallScreen
import ie.spnvoip.phone.ui.RecentsScreen
import ie.spnvoip.phone.ui.Tab
import ie.spnvoip.phone.ui.SpnvoipTheme
import ie.spnvoip.phone.ui.DialScreen
import ie.spnvoip.phone.ui.SettingsScreen

class MainActivity : ComponentActivity() {

    private var batteryExempt by mutableStateOf(true)
    private var bannerDismissed by mutableStateOf(false)

    private val permissions = registerForActivityResult(
        ActivityResultContracts.RequestMultiplePermissions()
    ) { /* the app works with whatever is granted; mic is needed for calls */ }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        requestPermissions()
        handleIntent(intent)
        batteryExempt = isBatteryExempt()
        bannerDismissed = getSharedPreferences("ui", Context.MODE_PRIVATE).getBoolean("banner_dismissed", false)

        setContent {
            SpnvoipTheme {
                val reg by SipManager.registration.collectAsStateWithLifecycle()
                val call by SipManager.call.collectAsStateWithLifecycle()
                val account by SipManager.account.collectAsStateWithLifecycle()
                // While a call is up, let the service hold mic access in the background.
                LaunchedEffect(call.phase) {
                    if (call.phase == CallPhase.Active || call.phase == CallPhase.Outgoing) {
                        SipService.start(this@MainActivity, SipService.ACTION_IN_CALL)
                    }
                }

                when {
                    call.phase != CallPhase.Idle -> CallScreen(call)

                    // First run: full-screen sign-in card, no header or tabs.
                    account == null -> Box(
                        Modifier.fillMaxSize().background(MaterialTheme.colorScheme.surfaceVariant)
                            .safeDrawingPadding(),
                    ) {
                        SettingsScreen(
                            current = null,
                            onSave = { SipManager.saveAccount(it); SipService.start(this@MainActivity) },
                            onRemove = {},
                        )
                    }

                    else -> {
                        val recents by SipManager.recents.collectAsStateWithLifecycle()
                        var tab by rememberSaveable { mutableStateOf(Tab.Keypad) }
                        var number by rememberSaveable { mutableStateOf("") }
                        var seenRecents by rememberSaveable { mutableStateOf(0L) }
                        val missed = recents.count { it.missed && it.startMs > seenRecents }
                        LaunchedEffect(tab, recents.size) {
                            if (tab == Tab.Recents) seenRecents = System.currentTimeMillis()
                        }
                        val showBanner = !batteryExempt && !bannerDismissed

                        Scaffold(
                            topBar = { AccountHeader(reg, account?.username) },
                            bottomBar = { BottomBar(tab, { tab = it }, missed) },
                            containerColor = MaterialTheme.colorScheme.background,
                        ) { pad ->
                            Column(Modifier.padding(pad).fillMaxSize()) {
                                if (showBanner && tab == Tab.Keypad) {
                                    BatteryBanner(
                                        onTap = { requestBatteryExemption() },
                                        onDismiss = { dismissBanner() },
                                    )
                                }
                                Box(Modifier.weight(1f).fillMaxWidth()) {
                                    when (tab) {
                                        Tab.Keypad -> DialScreen(reg, number) { number = it }
                                        Tab.Recents -> RecentsScreen(
                                            recents,
                                            onPick = { number = it; tab = Tab.Keypad },
                                            onCall = { SipManager.dial(it) },
                                        )
                                        Tab.Contacts -> ContactsScreen(
                                            onPick = { number = it.filter { c -> c.isDigit() || c in "+*#" }; tab = Tab.Keypad },
                                            onCall = { SipManager.dial(it.filter { c -> c.isDigit() || c in "+*#" }) },
                                        )
                                        Tab.Settings -> SettingsScreen(
                                            current = account,
                                            onSave = {
                                                SipManager.saveAccount(it)
                                                SipService.start(this@MainActivity)
                                                tab = Tab.Keypad
                                            },
                                            onRemove = {
                                                SipManager.removeAccount()
                                                SipService.stop(this@MainActivity)
                                            },
                                        )
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }
    }

    override fun onResume() {
        super.onResume()
        batteryExempt = isBatteryExempt()   // re-check after returning from the system dialog
    }

    override fun onNewIntent(intent: Intent) {
        super.onNewIntent(intent)
        handleIntent(intent)
    }

    private fun handleIntent(intent: Intent?) {
        if (intent?.action == SipService.ACTION_ANSWER) {
            SipManager.answer()
            SipService.start(this, SipService.ACTION_IN_CALL)
        }
    }

    private fun isBatteryExempt(): Boolean =
        getSystemService(PowerManager::class.java).isIgnoringBatteryOptimizations(packageName)

    private fun dismissBanner() {
        bannerDismissed = true
        getSharedPreferences("ui", Context.MODE_PRIVATE).edit().putBoolean("banner_dismissed", true).apply()
    }

    @SuppressLint("BatteryLife") // VoIP apps that must receive calls are an allowed use case.
    private fun requestBatteryExemption() {
        runCatching {
            startActivity(
                Intent(Settings.ACTION_REQUEST_IGNORE_BATTERY_OPTIMIZATIONS, Uri.parse("package:$packageName"))
            )
        }
    }

    private fun requestPermissions() {
        val list = mutableListOf(Manifest.permission.RECORD_AUDIO)
        if (Build.VERSION.SDK_INT >= 33) list += Manifest.permission.POST_NOTIFICATIONS
        if (Build.VERSION.SDK_INT >= 31) list += Manifest.permission.BLUETOOTH_CONNECT
        permissions.launch(list.toTypedArray())
    }
}
