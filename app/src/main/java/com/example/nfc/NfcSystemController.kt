package com.example.nfc

import android.app.Activity
import android.app.PendingIntent
import android.app.StatusBarManager
import android.content.ActivityNotFoundException
import android.content.ComponentName
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.graphics.drawable.Icon
import android.nfc.NfcAdapter
import android.os.Build
import android.provider.Settings
import android.service.quicksettings.TileService
import androidx.core.content.ContextCompat
import com.example.R
import com.example.tile.NfcQuickTileService

/**
 * Pure Android SDK wrapper for querying NFC state, launching Android's floating NFC
 * Settings Panel (Android 10+) or system NFC settings, and requesting Quick Settings
 * tile placement on Android 13+.
 */
object NfcSystemController {

  fun getNfcStatus(context: Context): NfcStatus {
    val adapter =
      try {
        NfcAdapter.getDefaultAdapter(context)
      } catch (_: Exception) {
        null
      }

    if (adapter == null) {
      val hasFeature =
        try {
          context.packageManager.hasSystemFeature(PackageManager.FEATURE_NFC)
        } catch (_: Exception) {
          false
        }
      return if (hasFeature) NfcStatus.Available else NfcStatus.Unavailable
    }

    return try {
      if (adapter.isEnabled) NfcStatus.Enabled else NfcStatus.Disabled
    } catch (_: Exception) {
      NfcStatus.Available
    }
  }

  fun isTilePlacementSupported(): Boolean = Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU

  fun requestAddQuickSettingsTile(
    context: Context,
    onResult: (TilePlacementState) -> Unit,
  ) {
    if (Build.VERSION.SDK_INT < Build.VERSION_CODES.TIRAMISU) {
      onResult(TilePlacementState.Unsupported)
      return
    }

    val statusBarManager =
      try {
        context.getSystemService(StatusBarManager::class.java)
      } catch (_: Exception) {
        null
      }

    if (statusBarManager == null) {
      onResult(TilePlacementState.Error(PlacementErrorReason.ServiceUnavailable))
      return
    }

    val componentName = ComponentName(context, NfcQuickTileService::class.java)
    val label = context.getString(R.string.tile_label)
    val icon = Icon.createWithResource(context, R.drawable.ic_nfc_tile)
    val executor = ContextCompat.getMainExecutor(context)

    try {
      statusBarManager.requestAddTileService(
        componentName,
        label,
        icon,
        executor,
      ) { resultCode ->
        val mapped =
          when (resultCode) {
            StatusBarManager.TILE_ADD_REQUEST_RESULT_TILE_ADDED -> TilePlacementState.Added
            StatusBarManager.TILE_ADD_REQUEST_RESULT_TILE_ALREADY_ADDED ->
              TilePlacementState.AlreadyAdded
            StatusBarManager.TILE_ADD_REQUEST_RESULT_TILE_NOT_ADDED -> TilePlacementState.Declined
            else -> TilePlacementState.Error(PlacementErrorReason.RequestFailed)
          }
        onResult(mapped)
      }
    } catch (_: Exception) {
      onResult(TilePlacementState.Error(PlacementErrorReason.RequestFailed))
    }
  }

  /**
   * Resolves the best available system NFC control intent:
   * 1. On Android 10+ (API 29+), prefers the compact floating NFC Settings Panel.
   * 2. Falls back to full system NFC Settings (`Settings.ACTION_NFC_SETTINGS`).
   * 3. Returns `null` if neither activity exists on the device.
   */
  fun createPreferredNfcIntent(context: Context, forNewTask: Boolean = false): Intent? {
    if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
      val panelIntent =
        Intent(Settings.Panel.ACTION_NFC).apply {
          if (forNewTask) addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
        }
      if (isResolvable(context, panelIntent)) {
        return panelIntent
      }
    }

    val settingsIntent =
      Intent(Settings.ACTION_NFC_SETTINGS).apply {
        if (forNewTask) addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
      }
    return if (isResolvable(context, settingsIntent)) settingsIntent else null
  }

  fun isNfcSettingsAvailable(context: Context): Boolean =
    createPreferredNfcIntent(context, forNewTask = false) != null

  fun openNfcSettings(context: Context): SettingsLaunchResult {
    val intent =
      createPreferredNfcIntent(context, forNewTask = context !is Activity)
        ?: return SettingsLaunchResult.SettingsUnavailable

    return try {
      context.startActivity(intent)
      SettingsLaunchResult.Launched
    } catch (_: ActivityNotFoundException) {
      SettingsLaunchResult.SettingsUnavailable
    } catch (_: SecurityException) {
      SettingsLaunchResult.SettingsUnavailable
    } catch (_: Exception) {
      SettingsLaunchResult.UnexpectedFailure
    }
  }

  fun createNfcSettingsPendingIntent(context: Context): PendingIntent? {
    val intent = createPreferredNfcIntent(context, forNewTask = true) ?: return null
    return PendingIntent.getActivity(
      context,
      0,
      intent,
      PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE,
    )
  }

  fun requestTileListeningRefresh(context: Context) {
    try {
      TileService.requestListeningState(
        context,
        ComponentName(context, NfcQuickTileService::class.java),
      )
    } catch (_: Exception) {
      // Best-effort refresh only; system manages tile lifecycle automatically.
    }
  }

  private fun isResolvable(context: Context, intent: Intent): Boolean =
    try {
      intent.resolveActivity(context.packageManager) != null
    } catch (_: Exception) {
      false
    }
}
