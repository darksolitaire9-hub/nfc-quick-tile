package com.example

import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.content.IntentFilter
import android.nfc.NfcAdapter
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.viewModels
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.getValue
import androidx.core.content.ContextCompat
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import androidx.lifecycle.compose.LocalLifecycleOwner
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.ui.NfcQuickTileScreen
import com.example.ui.NfcTileViewModel
import com.example.ui.theme.NfcQuickTileTheme

class MainActivity : ComponentActivity() {

  private val viewModel: NfcTileViewModel by viewModels()

  override fun onCreate(savedInstanceState: Bundle?) {
    super.onCreate(savedInstanceState)
    enableEdgeToEdge()

    setContent {
      NfcQuickTileTheme {
        val uiState by viewModel.uiState.collectAsStateWithLifecycle()
        val lifecycleOwner = LocalLifecycleOwner.current

        DisposableEffect(lifecycleOwner) {
          val observer = LifecycleEventObserver { _, event ->
            if (event == Lifecycle.Event.ON_RESUME) {
              viewModel.refreshStatus(this@MainActivity)
            }
          }
          lifecycleOwner.lifecycle.addObserver(observer)

          val receiver =
            object : BroadcastReceiver() {
              override fun onReceive(context: Context?, intent: Intent?) {
                if (intent?.action == NfcAdapter.ACTION_ADAPTER_STATE_CHANGED) {
                  viewModel.refreshStatus(this@MainActivity)
                }
              }
            }
          val filter = IntentFilter(NfcAdapter.ACTION_ADAPTER_STATE_CHANGED)
          ContextCompat.registerReceiver(
            this@MainActivity,
            receiver,
            filter,
            ContextCompat.RECEIVER_NOT_EXPORTED,
          )

          onDispose {
            lifecycleOwner.lifecycle.removeObserver(observer)
            unregisterReceiver(receiver)
          }
        }

        NfcQuickTileScreen(
          uiState = uiState,
          onAddToQuickSettings = { viewModel.onAddToQuickSettingsClicked(this@MainActivity) },
          onOpenNfcSettings = { viewModel.onOpenNfcSettingsClicked(this@MainActivity) },
        )
      }
    }
  }
}
