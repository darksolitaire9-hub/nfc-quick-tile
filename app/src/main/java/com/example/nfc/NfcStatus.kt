package com.example.nfc

/** Represents the current NFC hardware and adapter state on the device. */
sealed interface NfcStatus {
  data object Enabled : NfcStatus

  data object Disabled : NfcStatus

  data object Available : NfcStatus

  data object Unavailable : NfcStatus
}

/** Represents the outcome of requesting Android to add the Quick Settings tile. */
sealed interface TilePlacementState {
  data object Idle : TilePlacementState

  data object Requesting : TilePlacementState

  data object Added : TilePlacementState

  data object AlreadyAdded : TilePlacementState

  data object Declined : TilePlacementState

  data object Unsupported : TilePlacementState

  data class Error(val reason: PlacementErrorReason) : TilePlacementState
}

enum class PlacementErrorReason {
  ServiceUnavailable,
  RequestFailed,
}

/** Represents the outcome of opening system NFC settings. */
sealed interface SettingsLaunchResult {
  data object Launched : SettingsLaunchResult

  data object SettingsUnavailable : SettingsLaunchResult

  data object UnexpectedFailure : SettingsLaunchResult
}
