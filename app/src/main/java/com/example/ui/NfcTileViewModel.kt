package com.example.ui

import android.content.Context
import androidx.lifecycle.ViewModel
import com.example.nfc.NfcStatus
import com.example.nfc.NfcSystemController
import com.example.nfc.SettingsLaunchResult
import com.example.nfc.TilePlacementState
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update

data class NfcTileUiState(
  val nfcStatus: NfcStatus = NfcStatus.Unavailable,
  val isPlacementApiSupported: Boolean = NfcSystemController.isTilePlacementSupported(),
  val isNfcSettingsAvailable: Boolean = true,
  val placementState: TilePlacementState = TilePlacementState.Idle,
  val settingsLaunchResult: SettingsLaunchResult? = null,
)

class NfcTileViewModel : ViewModel() {

  private val _uiState = MutableStateFlow(NfcTileUiState())
  val uiState: StateFlow<NfcTileUiState> = _uiState.asStateFlow()

  fun refreshStatus(context: Context) {
    val status = NfcSystemController.getNfcStatus(context)
    val settingsAvailable = NfcSystemController.isNfcSettingsAvailable(context)
    val placementSupported = NfcSystemController.isTilePlacementSupported()

    _uiState.update { current ->
      current.copy(
        nfcStatus = status,
        isNfcSettingsAvailable = settingsAvailable,
        isPlacementApiSupported = placementSupported,
        placementState =
          if (!placementSupported && current.placementState is TilePlacementState.Idle) {
            TilePlacementState.Unsupported
          } else {
            current.placementState
          },
      )
    }

    NfcSystemController.requestTileListeningRefresh(context)
  }

  fun onAddToQuickSettingsClicked(context: Context) {
    if (!NfcSystemController.isTilePlacementSupported()) {
      _uiState.update {
        it.copy(placementState = TilePlacementState.Unsupported, settingsLaunchResult = null)
      }
      return
    }

    _uiState.update {
      it.copy(placementState = TilePlacementState.Requesting, settingsLaunchResult = null)
    }

    NfcSystemController.requestAddQuickSettingsTile(context) { result ->
      _uiState.update { it.copy(placementState = result) }
    }
  }

  fun onOpenNfcSettingsClicked(context: Context) {
    val result = NfcSystemController.openNfcSettings(context)
    _uiState.update {
      it.copy(
        settingsLaunchResult =
          if (result is SettingsLaunchResult.Launched) null else result,
      )
    }
  }

  fun clearSettingsLaunchError() {
    _uiState.update { it.copy(settingsLaunchResult = null) }
  }
}
