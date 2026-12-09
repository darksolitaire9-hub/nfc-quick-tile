package com.example

import android.Manifest
import android.content.ComponentName
import android.content.Context
import android.content.Intent
import android.content.IntentFilter
import android.content.pm.PackageManager
import android.os.Build
import android.provider.Settings
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performScrollTo
import androidx.test.core.app.ApplicationProvider
import com.example.nfc.NfcStatus
import com.example.nfc.NfcSystemController
import com.example.nfc.PlacementErrorReason
import com.example.nfc.SettingsLaunchResult
import com.example.nfc.TilePlacementState
import com.example.tile.NfcQuickTileService
import com.example.ui.NfcQuickTileScreen
import com.example.ui.NfcTileUiState
import com.example.ui.theme.NfcQuickTileTheme
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.Shadows.shadowOf
import org.robolectric.annotation.Config

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [35])
class ExampleRobolectricTest {

  @get:Rule val composeTestRule = createComposeRule()

  @Test
  fun `app name and tile label match specification`() {
    val context = ApplicationProvider.getApplicationContext<Context>()
    assertEquals("NFC Quick Tile", context.getString(R.string.app_name))
    assertEquals("NFC", context.getString(R.string.tile_label))
  }

  @Test
  fun `manifest declares tile service with connectivity category and no internet permission`() {
    val context = ApplicationProvider.getApplicationContext<Context>()
    val pm = context.packageManager

    val packageInfo = pm.getPackageInfo(context.packageName, PackageManager.GET_PERMISSIONS)
    val permissions = packageInfo.requestedPermissions?.toList().orEmpty()
    assertFalse("App must not request INTERNET permission", permissions.contains(Manifest.permission.INTERNET))

    val serviceInfo =
      pm.getServiceInfo(
        ComponentName(context, NfcQuickTileService::class.java),
        PackageManager.GET_META_DATA,
      )
    assertEquals(Manifest.permission.BIND_QUICK_SETTINGS_TILE, serviceInfo.permission)
    assertTrue(serviceInfo.exported)
    assertNotNull(serviceInfo.metaData)
    assertEquals(
      "android.service.quicksettings.CATEGORY_CONNECTIVITY",
      serviceInfo.metaData.getString("android.service.quicksettings.TILE_CATEGORY"),
    )
    assertFalse(serviceInfo.metaData.getBoolean("android.service.quicksettings.TOGGLEABLE_TILE", true))
  }

  @Test
  fun `nfc controller handles missing hardware and unavailable settings gracefully`() {
    val context = ApplicationProvider.getApplicationContext<Context>()
    val status = NfcSystemController.getNfcStatus(context)
    assertEquals(NfcStatus.Unavailable, status)

    val launchResult = NfcSystemController.openNfcSettings(context)
    assertEquals(SettingsLaunchResult.SettingsUnavailable, launchResult)
  }

  @Test
  @Config(sdk = [Build.VERSION_CODES.S])
  fun `older android version reports unsupported placement api and falls back cleanly`() {
    val context = ApplicationProvider.getApplicationContext<Context>()
    assertFalse(NfcSystemController.isTilePlacementSupported())

    var callbackState: TilePlacementState? = null
    NfcSystemController.requestAddQuickSettingsTile(context) { callbackState = it }
    assertEquals(TilePlacementState.Unsupported, callbackState)
  }

  @Test
  fun `prefers floating nfc settings panel on android 10 plus when available`() {
    val context = ApplicationProvider.getApplicationContext<Context>()
    val shadowPm = shadowOf(context.packageManager)

    val panelComponent = ComponentName("com.android.settings", "com.android.settings.panel.SettingsPanelActivity")
    val settingsComponent = ComponentName("com.android.settings", "com.android.settings.Settings\$NfcSettingsActivity")
    shadowPm.addActivityIfNotPresent(panelComponent)
    shadowPm.addActivityIfNotPresent(settingsComponent)
    shadowPm.addIntentFilterForActivity(
      panelComponent,
      IntentFilter(Settings.Panel.ACTION_NFC).apply { addCategory(Intent.CATEGORY_DEFAULT) },
    )
    shadowPm.addIntentFilterForActivity(
      settingsComponent,
      IntentFilter(Settings.ACTION_NFC_SETTINGS).apply { addCategory(Intent.CATEGORY_DEFAULT) },
    )

    val intent = NfcSystemController.createPreferredNfcIntent(context)
    assertNotNull(intent)
    assertEquals(Settings.Panel.ACTION_NFC, intent?.action)
  }

  @Test
  fun `falls back to full nfc settings when panel is unavailable on android 10 plus`() {
    val context = ApplicationProvider.getApplicationContext<Context>()
    val shadowPm = shadowOf(context.packageManager)

    val settingsComponent = ComponentName("com.android.settings", "com.android.settings.Settings\$NfcSettingsActivity")
    shadowPm.addActivityIfNotPresent(settingsComponent)
    shadowPm.addIntentFilterForActivity(
      settingsComponent,
      IntentFilter(Settings.ACTION_NFC_SETTINGS).apply { addCategory(Intent.CATEGORY_DEFAULT) },
    )

    val intent = NfcSystemController.createPreferredNfcIntent(context)
    assertNotNull(intent)
    assertEquals(Settings.ACTION_NFC_SETTINGS, intent?.action)
  }

  @Test
  @Config(sdk = [Build.VERSION_CODES.P])
  fun `uses full nfc settings on android 9 and older`() {
    val context = ApplicationProvider.getApplicationContext<Context>()
    val shadowPm = shadowOf(context.packageManager)

    val panelComponent = ComponentName("com.android.settings", "com.android.settings.panel.SettingsPanelActivity")
    val settingsComponent = ComponentName("com.android.settings", "com.android.settings.Settings\$NfcSettingsActivity")
    shadowPm.addActivityIfNotPresent(panelComponent)
    shadowPm.addActivityIfNotPresent(settingsComponent)
    shadowPm.addIntentFilterForActivity(
      panelComponent,
      IntentFilter("android.settings.panel.action.NFC").apply { addCategory(Intent.CATEGORY_DEFAULT) },
    )
    shadowPm.addIntentFilterForActivity(
      settingsComponent,
      IntentFilter(Settings.ACTION_NFC_SETTINGS).apply { addCategory(Intent.CATEGORY_DEFAULT) },
    )

    val intent = NfcSystemController.createPreferredNfcIntent(context)
    assertNotNull(intent)
    assertEquals(Settings.ACTION_NFC_SETTINGS, intent?.action)
  }

  @Test
  fun `builds pending intent for floating nfc panel without custom animation override`() {
    val context = ApplicationProvider.getApplicationContext<Context>()
    val shadowPm = shadowOf(context.packageManager)

    val panelComponent = ComponentName("com.android.settings", "com.android.settings.panel.SettingsPanelActivity")
    shadowPm.addActivityIfNotPresent(panelComponent)
    shadowPm.addIntentFilterForActivity(
      panelComponent,
      IntentFilter(Settings.Panel.ACTION_NFC).apply { addCategory(Intent.CATEGORY_DEFAULT) },
    )

    val pendingIntent = NfcSystemController.createNfcSettingsPendingIntent(context)
    assertNotNull(pendingIntent)
  }

  @Test
  fun `main screen renders required elements and honest explanation`() {
    val context = ApplicationProvider.getApplicationContext<Context>()
    composeTestRule.setContent {
      NfcQuickTileTheme(darkTheme = false, dynamicColor = false) {
        NfcQuickTileScreen(
          uiState =
            NfcTileUiState(
              nfcStatus = NfcStatus.Enabled,
              isPlacementApiSupported = true,
              placementState = TilePlacementState.Added,
            ),
          onAddToQuickSettings = {},
          onOpenNfcSettings = {},
        )
      }
    }

    composeTestRule.onNodeWithTag("app_title").assertIsDisplayed()
    composeTestRule.onNodeWithText("NFC enabled").assertIsDisplayed()
    composeTestRule.onNodeWithTag("add_to_quick_settings_button").performScrollTo().assertIsDisplayed()
    composeTestRule.onNodeWithTag("open_nfc_settings_button").performScrollTo().assertIsDisplayed()
    composeTestRule
      .onNodeWithText(context.getString(R.string.honest_explanation))
      .performScrollTo()
      .assertIsDisplayed()
    composeTestRule.onNodeWithTag("placement_feedback_banner").performScrollTo().assertIsDisplayed()
  }

  @Test
  fun `main screen renders manual instructions and error banners accurately`() {
    composeTestRule.setContent {
      NfcQuickTileTheme(darkTheme = true, dynamicColor = false) {
        NfcQuickTileScreen(
          uiState =
            NfcTileUiState(
              nfcStatus = NfcStatus.Unavailable,
              isPlacementApiSupported = false,
              placementState = TilePlacementState.Error(PlacementErrorReason.RequestFailed),
              settingsLaunchResult = SettingsLaunchResult.SettingsUnavailable,
            ),
          onAddToQuickSettings = {},
          onOpenNfcSettings = {},
        )
      }
    }

    composeTestRule.onNodeWithText("NFC unavailable").assertIsDisplayed()
    composeTestRule.onNodeWithTag("manual_setup_card").performScrollTo().assertIsDisplayed()
    composeTestRule.onNodeWithTag("settings_error_banner").performScrollTo().assertIsDisplayed()
    composeTestRule.onNodeWithTag("hardware_unavailable_banner").performScrollTo().assertIsDisplayed()
  }
}
