package com.example.tile

import android.content.ActivityNotFoundException
import android.graphics.drawable.Icon
import android.os.Build
import android.service.quicksettings.Tile
import android.service.quicksettings.TileService
import android.widget.Toast
import com.example.R
import com.example.nfc.NfcStatus
import com.example.nfc.NfcSystemController

/**
 * Official Android Quick Settings TileService for NFC Quick Tile.
 *
 * Reflects the current NFC adapter state where supported and opens system NFC settings
 * when tapped, without falsely claiming to toggle NFC directly.
 */
class NfcQuickTileService : TileService() {

  override fun onTileAdded() {
    super.onTileAdded()
    refreshTileState()
  }

  override fun onStartListening() {
    super.onStartListening()
    refreshTileState()
  }

  override fun onClick() {
    super.onClick()
    refreshTileState()

    if (isLocked) {
      unlockAndRun { launchSystemNfcSettings() }
    } else {
      launchSystemNfcSettings()
    }
  }

  private fun refreshTileState() {
    val tile = qsTile ?: return
    val status = NfcSystemController.getNfcStatus(this)

    tile.label = getString(R.string.tile_label)
    tile.icon = Icon.createWithResource(this, R.drawable.ic_nfc_tile)

    val (tileState, subtitleText, stateDescriptionText) =
      when (status) {
        NfcStatus.Enabled ->
          Triple(
            Tile.STATE_ACTIVE,
            getString(R.string.tile_subtitle_on),
            getString(R.string.tile_state_desc_on),
          )
        NfcStatus.Disabled ->
          Triple(
            Tile.STATE_INACTIVE,
            getString(R.string.tile_subtitle_off),
            getString(R.string.tile_state_desc_off),
          )
        NfcStatus.Available ->
          Triple(
            Tile.STATE_INACTIVE,
            getString(R.string.tile_subtitle_available),
            getString(R.string.tile_state_desc_available),
          )
        NfcStatus.Unavailable ->
          Triple(
            Tile.STATE_UNAVAILABLE,
            getString(R.string.tile_subtitle_unavailable),
            getString(R.string.tile_state_desc_unavailable),
          )
      }

    tile.state = tileState
    tile.contentDescription = stateDescriptionText

    if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
      tile.subtitle = subtitleText
    }
    if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.R) {
      tile.stateDescription = stateDescriptionText
    }

    tile.updateTile()
  }

  private fun launchSystemNfcSettings() {
    val intent = NfcSystemController.createPreferredNfcIntent(this, forNewTask = true)
    if (intent == null) {
      showErrorToast(R.string.error_nfc_settings_unavailable)
      return
    }

    try {
      if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.UPSIDE_DOWN_CAKE) {
        val pendingIntent = NfcSystemController.createNfcSettingsPendingIntent(this)
        if (pendingIntent == null) {
          showErrorToast(R.string.error_nfc_settings_unavailable)
          return
        }
        startActivityAndCollapse(pendingIntent)
      } else {
        @Suppress("DEPRECATION")
        startActivityAndCollapse(intent)
      }
    } catch (_: ActivityNotFoundException) {
      showErrorToast(R.string.error_nfc_settings_unavailable)
    } catch (_: SecurityException) {
      showErrorToast(R.string.error_nfc_settings_unavailable)
    } catch (_: Exception) {
      showErrorToast(R.string.error_unexpected_launch)
    }
  }

  private fun showErrorToast(messageResId: Int) {
    Toast.makeText(this, getString(messageResId), Toast.LENGTH_LONG).show()
  }
}
