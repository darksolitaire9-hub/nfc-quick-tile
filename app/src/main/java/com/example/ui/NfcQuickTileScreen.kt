package com.example.ui

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.animation.expandVertically
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.shrinkVertically
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Info
import androidx.compose.material.icons.outlined.Settings
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.ErrorOutline
import androidx.compose.material.icons.rounded.Nfc
import androidx.compose.material.icons.rounded.WarningAmber
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.LiveRegionMode
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.liveRegion
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.nfc.NfcStatus
import com.example.nfc.PlacementErrorReason
import com.example.nfc.SettingsLaunchResult
import com.example.nfc.TilePlacementState
import com.example.ui.theme.NfcQuickTileTheme

@Composable
fun NfcQuickTileScreen(
  uiState: NfcTileUiState,
  onAddToQuickSettings: () -> Unit,
  onOpenNfcSettings: () -> Unit,
  modifier: Modifier = Modifier,
) {
  Scaffold(
    modifier = modifier.fillMaxSize(),
    containerColor = MaterialTheme.colorScheme.background,
    contentWindowInsets = WindowInsets.safeDrawing,
  ) { innerPadding ->
    Box(
      modifier = Modifier.fillMaxSize().padding(innerPadding),
      contentAlignment = Alignment.Center,
    ) {
      Column(
        modifier =
          Modifier.fillMaxWidth()
            .widthIn(max = 560.dp)
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 24.dp, vertical = 20.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(16.dp),
      ) {
        Spacer(modifier = Modifier.height(4.dp))

        NfcHeroArtwork(nfcStatus = uiState.nfcStatus)

        Text(
          text = stringResource(R.string.app_name),
          style = MaterialTheme.typography.headlineLarge,
          color = MaterialTheme.colorScheme.onBackground,
          textAlign = TextAlign.Center,
          modifier = Modifier.testTag("app_title"),
        )

        NfcStatusPill(nfcStatus = uiState.nfcStatus)

        Spacer(modifier = Modifier.height(4.dp))

        Column(
          modifier = Modifier.fillMaxWidth(),
          verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
          val isRequesting = uiState.placementState is TilePlacementState.Requesting

          Button(
            onClick = onAddToQuickSettings,
            enabled = !isRequesting,
            shape = RoundedCornerShape(28.dp),
            colors =
              ButtonDefaults.buttonColors(
                containerColor = MaterialTheme.colorScheme.primary,
                contentColor = MaterialTheme.colorScheme.onPrimary,
              ),
            modifier =
              Modifier.fillMaxWidth()
                .heightIn(min = 56.dp)
                .minimumInteractiveComponentSize()
                .testTag("add_to_quick_settings_button"),
          ) {
            if (isRequesting) {
              CircularProgressIndicator(
                modifier = Modifier.size(20.dp),
                strokeWidth = 2.5.dp,
                color = MaterialTheme.colorScheme.onPrimary,
              )
              Spacer(modifier = Modifier.width(12.dp))
              Text(
                text = stringResource(R.string.action_requesting_tile),
                style = MaterialTheme.typography.labelLarge,
              )
            } else {
              Icon(
                imageVector = Icons.Rounded.Add,
                contentDescription = null,
                modifier = Modifier.size(20.dp),
              )
              Spacer(modifier = Modifier.width(10.dp))
              Text(
                text = stringResource(R.string.action_add_to_quick_settings),
                style = MaterialTheme.typography.labelLarge,
              )
            }
          }

          OutlinedButton(
            onClick = onOpenNfcSettings,
            shape = RoundedCornerShape(28.dp),
            modifier =
              Modifier.fillMaxWidth()
                .heightIn(min = 48.dp)
                .minimumInteractiveComponentSize()
                .testTag("open_nfc_settings_button"),
          ) {
            Icon(
              imageVector = Icons.Outlined.Settings,
              contentDescription = null,
              modifier = Modifier.size(18.dp),
            )
            Spacer(modifier = Modifier.width(8.dp))
            Text(
              text = stringResource(R.string.action_open_nfc_settings),
              style = MaterialTheme.typography.labelLarge,
            )
          }
        }

        FeedbackSection(uiState = uiState)

        HonestExplanationCard()
      }
    }
  }
}

@Composable
private fun NfcHeroArtwork(nfcStatus: NfcStatus) {
  val isEnabled = nfcStatus is NfcStatus.Enabled
  val isUnavailable = nfcStatus is NfcStatus.Unavailable

  val containerColor =
    when (nfcStatus) {
      NfcStatus.Enabled -> MaterialTheme.colorScheme.primaryContainer
      NfcStatus.Available -> MaterialTheme.colorScheme.secondaryContainer
      NfcStatus.Disabled -> MaterialTheme.colorScheme.surfaceContainerHigh
      NfcStatus.Unavailable -> MaterialTheme.colorScheme.errorContainer
    }
  val contentColor =
    when (nfcStatus) {
      NfcStatus.Enabled -> MaterialTheme.colorScheme.onPrimaryContainer
      NfcStatus.Available -> MaterialTheme.colorScheme.onSecondaryContainer
      NfcStatus.Disabled -> MaterialTheme.colorScheme.onSurfaceVariant
      NfcStatus.Unavailable -> MaterialTheme.colorScheme.onErrorContainer
    }

  val glowColor = MaterialTheme.colorScheme.primary
  val glowAlpha by
    animateFloatAsState(
      targetValue = if (isEnabled) 0.22f else 0.0f,
      animationSpec = spring(stiffness = Spring.StiffnessLow),
      label = "nfcGlowAlpha",
    )

  val heroDescription = stringResource(R.string.cd_nfc_hero_icon)

  Box(
    modifier =
      Modifier.size(124.dp)
        .drawBehind {
          if (glowAlpha > 0f) {
            drawCircle(
              brush =
                Brush.radialGradient(
                  colors = listOf(glowColor.copy(alpha = glowAlpha), Color.Transparent),
                  center = center,
                  radius = size.minDimension * 0.56f,
                )
            )
          }
        }
        .semantics { contentDescription = heroDescription },
    contentAlignment = Alignment.Center,
  ) {
    Surface(
      modifier = Modifier.size(96.dp),
      shape = RoundedCornerShape(28.dp),
      color = containerColor,
      tonalElevation = if (isEnabled) 4.dp else 1.dp,
    ) {
      Canvas(modifier = Modifier.fillMaxSize().padding(22.dp)) {
        val w = size.width
        val h = size.height
        val strokeWidth = w * 0.095f
        val cy = h / 2f

        // Origin dot
        val dotRadius = w * 0.09f
        val dotX = w * 0.17f
        drawCircle(color = contentColor, radius = dotRadius, center = Offset(dotX, cy))

        // Three concentric NFC waves
        val waveRadii = listOf(w * 0.28f, w * 0.49f, w * 0.70f)
        val waveOffsets = listOf(w * 0.14f, w * 0.12f, w * 0.10f)
        val activeWaveCount = if (isUnavailable) 1 else 3

        waveRadii.forEachIndexed { index, radius ->
          val alpha =
            when {
              isUnavailable && index > 0 -> 0.25f
              !isEnabled && index == 2 -> 0.55f
              else -> 1f
            }
          val arcCenterX = dotX + waveOffsets[index] - radius * 0.35f
          val topLeft = Offset(arcCenterX, cy - radius)
          val arcSize = Size(radius * 2f, radius * 2f)

          drawArc(
            color = contentColor.copy(alpha = alpha),
            startAngle = -42f,
            sweepAngle = 84f,
            useCenter = false,
            topLeft = topLeft,
            size = arcSize,
            style = Stroke(width = strokeWidth, cap = StrokeCap.Round),
          )
        }
      }
    }
  }
}

@Composable
private fun NfcStatusPill(nfcStatus: NfcStatus) {
  val label =
    when (nfcStatus) {
      NfcStatus.Enabled -> stringResource(R.string.status_nfc_enabled)
      NfcStatus.Disabled -> stringResource(R.string.status_nfc_disabled)
      NfcStatus.Available -> stringResource(R.string.status_nfc_available)
      NfcStatus.Unavailable -> stringResource(R.string.status_nfc_unavailable)
    }

  val containerColor =
    when (nfcStatus) {
      NfcStatus.Enabled -> MaterialTheme.colorScheme.primaryContainer
      NfcStatus.Available -> MaterialTheme.colorScheme.secondaryContainer
      NfcStatus.Disabled -> MaterialTheme.colorScheme.surfaceContainerHigh
      NfcStatus.Unavailable -> MaterialTheme.colorScheme.errorContainer
    }

  val contentColor =
    when (nfcStatus) {
      NfcStatus.Enabled -> MaterialTheme.colorScheme.onPrimaryContainer
      NfcStatus.Available -> MaterialTheme.colorScheme.onSecondaryContainer
      NfcStatus.Disabled -> MaterialTheme.colorScheme.onSurfaceVariant
      NfcStatus.Unavailable -> MaterialTheme.colorScheme.onErrorContainer
    }

  val icon =
    when (nfcStatus) {
      NfcStatus.Enabled -> Icons.Rounded.CheckCircle
      NfcStatus.Available -> Icons.Rounded.Nfc
      NfcStatus.Disabled -> Icons.Rounded.Nfc
      NfcStatus.Unavailable -> Icons.Rounded.ErrorOutline
    }

  Surface(
    shape = CircleShape,
    color = containerColor,
    contentColor = contentColor,
    modifier =
      Modifier.testTag("nfc_status_pill").semantics { liveRegion = LiveRegionMode.Polite },
  ) {
    AnimatedContent(
      targetState = Triple(label, icon, contentColor),
      transitionSpec = { fadeIn() togetherWith fadeOut() },
      label = "statusPillTransition",
    ) { (currentLabel, currentIcon, currentTint) ->
      Row(
        modifier = Modifier.padding(horizontal = 16.dp, vertical = 8.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(8.dp),
      ) {
        Icon(
          imageVector = currentIcon,
          contentDescription = stringResource(R.string.cd_status_icon),
          tint = currentTint,
          modifier = Modifier.size(18.dp),
        )
        Text(
          text = currentLabel,
          style = MaterialTheme.typography.labelMedium,
          color = currentTint,
        )
      }
    }
  }
}

@Composable
private fun FeedbackSection(uiState: NfcTileUiState) {
  val settingsErrorText =
    when (uiState.settingsLaunchResult) {
      SettingsLaunchResult.SettingsUnavailable ->
        stringResource(R.string.error_nfc_settings_unavailable)
      SettingsLaunchResult.UnexpectedFailure ->
        stringResource(R.string.error_unexpected_launch)
      SettingsLaunchResult.Launched,
      null -> null
    }

  val showHardwareNotice = uiState.nfcStatus is NfcStatus.Unavailable
  val showManualSteps =
    !uiState.isPlacementApiSupported || uiState.placementState is TilePlacementState.Unsupported

  AnimatedVisibility(
    visible = settingsErrorText != null,
    enter = fadeIn() + expandVertically(),
    exit = fadeOut() + shrinkVertically(),
  ) {
    if (settingsErrorText != null) {
      StatusFeedbackBanner(
        text = settingsErrorText,
        isError = true,
        modifier = Modifier.testTag("settings_error_banner"),
      )
    }
  }

  AnimatedVisibility(
    visible = showHardwareNotice,
    enter = fadeIn() + expandVertically(),
    exit = fadeOut() + shrinkVertically(),
  ) {
    StatusFeedbackBanner(
      text = stringResource(R.string.error_nfc_hardware_unavailable),
      isError = true,
      modifier = Modifier.testTag("hardware_unavailable_banner"),
    )
  }

  when (val placement = uiState.placementState) {
    TilePlacementState.Added -> {
      StatusFeedbackBanner(
        text = stringResource(R.string.placement_added),
        isError = false,
        isPositive = true,
        modifier = Modifier.testTag("placement_feedback_banner"),
      )
    }
    TilePlacementState.AlreadyAdded -> {
      StatusFeedbackBanner(
        text = stringResource(R.string.placement_already_added),
        isError = false,
        isPositive = true,
        modifier = Modifier.testTag("placement_feedback_banner"),
      )
    }
    TilePlacementState.Declined -> {
      StatusFeedbackBanner(
        text = stringResource(R.string.placement_declined),
        isError = false,
        modifier = Modifier.testTag("placement_feedback_banner"),
      )
    }
    is TilePlacementState.Error -> {
      val message =
        when (placement.reason) {
          PlacementErrorReason.ServiceUnavailable ->
            stringResource(R.string.placement_error_service_unavailable)
          PlacementErrorReason.RequestFailed ->
            stringResource(R.string.placement_error_generic)
        }
      StatusFeedbackBanner(
        text = message,
        isError = true,
        modifier = Modifier.testTag("placement_feedback_banner"),
      )
    }
    TilePlacementState.Idle,
    TilePlacementState.Requesting,
    TilePlacementState.Unsupported -> Unit
  }

  AnimatedVisibility(
    visible = showManualSteps,
    enter = fadeIn() + expandVertically(),
    exit = fadeOut() + shrinkVertically(),
  ) {
    ManualSetupInstructionsCard()
  }
}

@Composable
private fun StatusFeedbackBanner(
  text: String,
  isError: Boolean,
  modifier: Modifier = Modifier,
  isPositive: Boolean = false,
) {
  val containerColor =
    when {
      isError -> MaterialTheme.colorScheme.errorContainer
      isPositive -> MaterialTheme.colorScheme.primaryContainer
      else -> MaterialTheme.colorScheme.secondaryContainer
    }
  val contentColor =
    when {
      isError -> MaterialTheme.colorScheme.onErrorContainer
      isPositive -> MaterialTheme.colorScheme.onPrimaryContainer
      else -> MaterialTheme.colorScheme.onSecondaryContainer
    }
  val icon =
    when {
      isError -> Icons.Rounded.WarningAmber
      isPositive -> Icons.Rounded.CheckCircle
      else -> Icons.Outlined.Info
    }

  Surface(
    modifier = modifier.fillMaxWidth(),
    shape = RoundedCornerShape(20.dp),
    color = containerColor,
    contentColor = contentColor,
  ) {
    Row(
      modifier = Modifier.padding(16.dp),
      verticalAlignment = Alignment.Top,
      horizontalArrangement = Arrangement.spacedBy(12.dp),
    ) {
      Icon(
        imageVector = icon,
        contentDescription = null,
        modifier = Modifier.padding(top = 2.dp).size(20.dp),
      )
      Text(text = text, style = MaterialTheme.typography.bodyMedium)
    }
  }
}

@Composable
private fun ManualSetupInstructionsCard() {
  Surface(
    modifier = Modifier.fillMaxWidth().testTag("manual_setup_card"),
    shape = RoundedCornerShape(24.dp),
    color = MaterialTheme.colorScheme.surfaceContainer,
    tonalElevation = 1.dp,
  ) {
    Column(
      modifier = Modifier.padding(20.dp),
      verticalArrangement = Arrangement.spacedBy(8.dp),
    ) {
      Text(
        text = stringResource(R.string.manual_setup_title),
        style = MaterialTheme.typography.titleMedium,
        color = MaterialTheme.colorScheme.onSurface,
      )
      Text(
        text = stringResource(R.string.manual_setup_step_1),
        style = MaterialTheme.typography.bodyMedium,
        color = MaterialTheme.colorScheme.onSurfaceVariant,
      )
      Text(
        text = stringResource(R.string.manual_setup_step_2),
        style = MaterialTheme.typography.bodyMedium,
        color = MaterialTheme.colorScheme.onSurfaceVariant,
      )
      Text(
        text = stringResource(R.string.manual_setup_step_3),
        style = MaterialTheme.typography.bodyMedium,
        color = MaterialTheme.colorScheme.onSurfaceVariant,
      )
    }
  }
}

@Composable
private fun HonestExplanationCard() {
  Surface(
    modifier = Modifier.fillMaxWidth().testTag("honest_explanation_card"),
    shape = RoundedCornerShape(24.dp),
    color = MaterialTheme.colorScheme.surfaceContainerLow,
    tonalElevation = 1.dp,
  ) {
    Row(
      modifier = Modifier.padding(20.dp),
      verticalAlignment = Alignment.Top,
      horizontalArrangement = Arrangement.spacedBy(12.dp),
    ) {
      Icon(
        imageVector = Icons.Outlined.Info,
        contentDescription = stringResource(R.string.cd_info_icon),
        tint = MaterialTheme.colorScheme.primary,
        modifier = Modifier.padding(top = 2.dp).size(20.dp),
      )
      Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
        Text(
          text = stringResource(R.string.explanation_title),
          style = MaterialTheme.typography.titleMedium,
          color = MaterialTheme.colorScheme.onSurface,
        )
        Text(
          text = stringResource(R.string.honest_explanation),
          style = MaterialTheme.typography.bodyMedium,
          color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
      }
    }
  }
}

@Preview(showBackground = true)
@Composable
private fun NfcQuickTileScreenLightPreview() {
  NfcQuickTileTheme(darkTheme = false, dynamicColor = false) {
    NfcQuickTileScreen(
      uiState = NfcTileUiState(nfcStatus = NfcStatus.Enabled, isPlacementApiSupported = true),
      onAddToQuickSettings = {},
      onOpenNfcSettings = {},
    )
  }
}

@Preview(showBackground = true)
@Composable
private fun NfcQuickTileScreenDarkLegacyPreview() {
  NfcQuickTileTheme(darkTheme = true, dynamicColor = false) {
    NfcQuickTileScreen(
      uiState =
        NfcTileUiState(
          nfcStatus = NfcStatus.Disabled,
          isPlacementApiSupported = false,
          placementState = TilePlacementState.Unsupported,
        ),
      onAddToQuickSettings = {},
      onOpenNfcSettings = {},
    )
  }
}
