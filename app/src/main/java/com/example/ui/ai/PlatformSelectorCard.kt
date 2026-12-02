package com.example.ui.ai

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyListScope
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Layers
import androidx.compose.material.icons.filled.MovieFilter
import androidx.compose.material.icons.filled.Verified
import androidx.compose.material.icons.filled.WarningAmber
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.core.ai.agent.FacebookFormatMode
import com.example.core.ai.agent.PlatformEditProfile
import com.example.core.ai.agent.PlatformTarget
import com.example.core.ai.agent.PlatformValueAudit
import com.example.core.ai.agent.YouTubeFormatMode
import com.example.ui.editor.TimelineSkeletonUiState
import com.example.ui.theme.GlassCard
import com.example.ui.theme.LocalTrackColors
import com.example.ui.theme.ObsidianVoid
import com.example.ui.theme.StudioElectricCyan
import com.example.ui.theme.StudioTabularTypography
import com.example.ui.theme.StudioWarmAmber
import java.util.Locale

@OptIn(ExperimentalLayoutApi::class)
fun LazyListScope.platformSelectorSectionItem(
  uiState: TimelineSkeletonUiState,
  onSelectAndEditPlatform: (PlatformTarget) -> Unit,
  onSwitchPlatformWorkspace: (PlatformTarget) -> Unit,
  onSelectYouTubeMode: (YouTubeFormatMode) -> Unit,
  onSelectFacebookMode: (FacebookFormatMode) -> Unit,
) {
  item(key = "platform_selector_section") {
    val hasClips = uiState.timeline.clips.isNotEmpty()
    val canInteract = hasClips && !uiState.isOrchestrating
    val trackColors = LocalTrackColors.current
    val activeTarget = uiState.activePlatformTarget
    val activeProfile =
      uiState.activePlatformProfile
        ?: activeTarget?.let {
          PlatformEditProfile.forTarget(
            target = it,
            youtubeMode = uiState.youtubeFormatMode,
            facebookMode = uiState.facebookFormatMode,
          )
        }

    GlassCard(
      elevated = true,
      accentColor = StudioElectricCyan,
      accentBorderStrength = 0.62f,
      shadowElevation = 6.dp,
      modifier = Modifier.fillMaxWidth().testTag("platform_selector_card"),
    ) {
      Column(
        modifier = Modifier.padding(14.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp),
      ) {
        Row(
          modifier = Modifier.fillMaxWidth(),
          verticalAlignment = Alignment.CenterVertically,
          horizontalArrangement = Arrangement.spacedBy(10.dp),
        ) {
          Surface(
            color = StudioElectricCyan.copy(alpha = 0.16f),
            shape = RoundedCornerShape(8.dp),
            border = BorderStroke(1.dp, StudioElectricCyan.copy(alpha = 0.45f)),
          ) {
            Icon(
              imageVector = Icons.Default.MovieFilter,
              contentDescription = null,
              tint = MaterialTheme.colorScheme.secondary,
              modifier = Modifier.padding(7.dp).size(18.dp),
            )
          }
          Column(modifier = Modifier.weight(1f)) {
            Text(
              text = stringResource(R.string.platform_selector_question),
              style = MaterialTheme.typography.titleMedium,
              fontWeight = FontWeight.SemiBold,
              color = MaterialTheme.colorScheme.onSurface,
              modifier = Modifier.testTag("platform_selector_question_text"),
            )
            Text(
              text = stringResource(R.string.platform_selector_subtitle),
              style = MaterialTheme.typography.bodySmall,
              color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
          }
        }

        // Configurable YouTube (Shorts vs 16:9) and Facebook (Feed 4:5 vs Reels 9:16) format modes
        Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
          Text(
            text = stringResource(R.string.platform_youtube_mode_label),
            style = MaterialTheme.typography.labelSmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
          )
          FlowRow(
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            modifier = Modifier.fillMaxWidth(),
          ) {
            YouTubeFormatMode.entries.forEach { mode ->
              FilterChip(
                selected = uiState.youtubeFormatMode == mode,
                enabled = !uiState.isOrchestrating,
                onClick = { onSelectYouTubeMode(mode) },
                label = { Text(mode.label, style = MaterialTheme.typography.labelSmall) },
                colors =
                  FilterChipDefaults.filterChipColors(
                    selectedContainerColor = MaterialTheme.colorScheme.secondary.copy(alpha = 0.20f),
                    selectedLabelColor = MaterialTheme.colorScheme.secondary,
                  ),
                modifier = Modifier.minimumInteractiveComponentSize().testTag("youtube_mode_${mode.name}"),
              )
            }
          }

          Text(
            text = stringResource(R.string.platform_facebook_mode_label),
            style = MaterialTheme.typography.labelSmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
          )
          FlowRow(
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            modifier = Modifier.fillMaxWidth(),
          ) {
            FacebookFormatMode.entries.forEach { mode ->
              FilterChip(
                selected = uiState.facebookFormatMode == mode,
                enabled = !uiState.isOrchestrating,
                onClick = { onSelectFacebookMode(mode) },
                label = { Text(mode.label, style = MaterialTheme.typography.labelSmall) },
                colors =
                  FilterChipDefaults.filterChipColors(
                    selectedContainerColor = MaterialTheme.colorScheme.tertiary.copy(alpha = 0.20f),
                    selectedLabelColor = MaterialTheme.colorScheme.tertiary,
                  ),
                modifier = Modifier.minimumInteractiveComponentSize().testTag("facebook_mode_${mode.name}"),
              )
            }
          }
        }

        // Three independent platform action buttons (disabled during orchestration)
        Row(
          modifier = Modifier.fillMaxWidth(),
          horizontalArrangement = Arrangement.spacedBy(8.dp),
        ) {
          PlatformActionButton(
            title = stringResource(R.string.platform_action_tiktok_title),
            spec = stringResource(R.string.platform_action_tiktok_spec),
            isActive = activeTarget == PlatformTarget.TIKTOK,
            enabled = canInteract,
            onClick = { onSelectAndEditPlatform(PlatformTarget.TIKTOK) },
            modifier = Modifier.weight(1f).testTag("platform_action_TIKTOK"),
          )
          PlatformActionButton(
            title = stringResource(R.string.platform_action_youtube_title),
            spec =
              if (uiState.youtubeFormatMode == YouTubeFormatMode.SHORTS_9_16) {
                stringResource(R.string.platform_action_youtube_shorts_spec)
              } else {
                stringResource(R.string.platform_action_youtube_std_spec)
              },
            isActive = activeTarget == PlatformTarget.YOUTUBE,
            enabled = canInteract,
            onClick = { onSelectAndEditPlatform(PlatformTarget.YOUTUBE) },
            modifier = Modifier.weight(1f).testTag("platform_action_YOUTUBE"),
          )
          PlatformActionButton(
            title = stringResource(R.string.platform_action_facebook_title),
            spec =
              if (uiState.facebookFormatMode == FacebookFormatMode.FEED_4_5) {
                stringResource(R.string.platform_action_facebook_feed_spec)
              } else {
                stringResource(R.string.platform_action_facebook_reels_spec)
              },
            isActive = activeTarget == PlatformTarget.FACEBOOK,
            enabled = canInteract,
            onClick = { onSelectAndEditPlatform(PlatformTarget.FACEBOOK) },
            modifier = Modifier.weight(1f).testTag("platform_action_FACEBOOK"),
          )
        }

        if (uiState.isOrchestrating) {
          LinearProgressIndicator(
            modifier = Modifier.fillMaxWidth().clip(RoundedCornerShape(4.dp)),
            trackColor = MaterialTheme.colorScheme.surfaceContainerHigh,
          )
        }

        // Active platform banner showing active variant, duration cap & timeline visibility
        if (activeTarget != null && activeProfile != null) {
          val curDurMs = uiState.timeline.totalDurationMs
          val withinCap = curDurMs <= activeProfile.maxDurationMs
          val accent = if (withinCap) trackColors.audioTrack else MaterialTheme.colorScheme.error
          Surface(
            color = ObsidianVoid.copy(alpha = 0.78f),
            shape = RoundedCornerShape(10.dp),
            border = BorderStroke(1.dp, accent.copy(alpha = 0.55f)),
            modifier = Modifier.fillMaxWidth().testTag("active_platform_banner"),
          ) {
            Column(
              modifier = Modifier.padding(10.dp),
              verticalArrangement = Arrangement.spacedBy(4.dp),
            ) {
              Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween,
              ) {
                Text(
                  text = "${stringResource(R.string.platform_active_badge)}: ${activeProfile.displayName} (${activeProfile.aspectRatioLabel})",
                  style = MaterialTheme.typography.labelMedium,
                  fontWeight = FontWeight.Bold,
                  color = accent,
                  maxLines = 1,
                  overflow = TextOverflow.Ellipsis,
                  modifier = Modifier.weight(1f),
                )
                Text(
                  text = "${formatDurationSec(curDurMs)} / tope ${activeProfile.maxDurationMs / 1000L}s",
                  style = StudioTabularTypography.badgeNumeric,
                  color = accent,
                )
              }
              Text(
                text =
                  "Reencuadre ${uiState.canvasSpec.width}x${uiState.canvasSpec.height} · " +
                    "${uiState.timeline.clips.size} clip(s) · Rev ${uiState.stateRevision}",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
              )
            }
          }
        }

        // Isolated workspace switcher chips when more than 1 platform variant exists
        if (uiState.platformWorkspacesSummary.isNotEmpty()) {
          Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
            Row(
              verticalAlignment = Alignment.CenterVertically,
              horizontalArrangement = Arrangement.spacedBy(6.dp),
            ) {
              Icon(
                imageVector = Icons.Default.Layers,
                contentDescription = null,
                tint = StudioWarmAmber,
                modifier = Modifier.size(16.dp),
              )
              Text(
                text = stringResource(R.string.platform_switch_workspaces_label),
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
              )
            }
            FlowRow(
              horizontalArrangement = Arrangement.spacedBy(8.dp),
              modifier = Modifier.fillMaxWidth(),
            ) {
              uiState.platformWorkspacesSummary.values.forEach { ws ->
                OutlinedButton(
                  onClick = { onSwitchPlatformWorkspace(ws.target) },
                  enabled = !uiState.isOrchestrating && activeTarget != ws.target,
                  modifier = Modifier.minimumInteractiveComponentSize().testTag("platform_switch_${ws.target.name}"),
                ) {
                  Text(
                    text = "${ws.target.displayName} ${ws.formatLabel} · ${formatDurationSec(ws.durationMs)}",
                    style = MaterialTheme.typography.labelSmall,
                  )
                }
              }
            }
          }
        }

        // Verifiable PlatformValueAudit panel
        uiState.lastPlatformAudit?.let { audit ->
          PlatformValueAuditCard(audit = audit)
        }
      }
    }
  }
}

@Composable
private fun PlatformActionButton(
  title: String,
  spec: String,
  isActive: Boolean,
  enabled: Boolean,
  onClick: () -> Unit,
  modifier: Modifier = Modifier,
) {
  if (isActive) {
    Button(
      onClick = onClick,
      enabled = enabled,
      colors = ButtonDefaults.buttonColors(
        containerColor = MaterialTheme.colorScheme.secondary,
        contentColor = MaterialTheme.colorScheme.onSecondary,
      ),
      modifier = modifier.minimumInteractiveComponentSize(),
    ) {
      Column(horizontalAlignment = Alignment.CenterHorizontally) {
        Text(text = title, style = MaterialTheme.typography.labelMedium, fontWeight = FontWeight.Bold, maxLines = 1)
        Text(text = spec, style = MaterialTheme.typography.labelSmall, maxLines = 1, overflow = TextOverflow.Ellipsis)
      }
    }
  } else {
    FilledTonalButton(
      onClick = onClick,
      enabled = enabled,
      modifier = modifier.minimumInteractiveComponentSize(),
    ) {
      Column(horizontalAlignment = Alignment.CenterHorizontally) {
        Text(text = title, style = MaterialTheme.typography.labelMedium, fontWeight = FontWeight.SemiBold, maxLines = 1)
        Text(text = spec, style = MaterialTheme.typography.labelSmall, maxLines = 1, overflow = TextOverflow.Ellipsis)
      }
    }
  }
}

@Composable
private fun PlatformValueAuditCard(audit: PlatformValueAudit) {
  val trackColors = LocalTrackColors.current
  val capColor = if (audit.withinDurationCap) trackColors.audioTrack else MaterialTheme.colorScheme.error
  Surface(
    color = MaterialTheme.colorScheme.surfaceContainerLowest,
    shape = RoundedCornerShape(10.dp),
    border = BorderStroke(1.dp, capColor.copy(alpha = 0.5f)),
    modifier = Modifier.fillMaxWidth().testTag("platform_value_audit_card"),
  ) {
    Column(
      modifier = Modifier.padding(10.dp),
      verticalArrangement = Arrangement.spacedBy(5.dp),
    ) {
      Row(
        modifier = Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween,
      ) {
        Row(
          verticalAlignment = Alignment.CenterVertically,
          horizontalArrangement = Arrangement.spacedBy(6.dp),
        ) {
          Icon(
            imageVector = if (audit.withinDurationCap) Icons.Default.Verified else Icons.Default.WarningAmber,
            contentDescription = null,
            tint = capColor,
            modifier = Modifier.size(16.dp),
          )
          Text(
            text = "${stringResource(R.string.platform_audit_title)} · ${audit.platformTarget.displayName}",
            style = MaterialTheme.typography.labelMedium,
            fontWeight = FontWeight.SemiBold,
            color = MaterialTheme.colorScheme.onSurface,
          )
        }
        Text(
          text =
            if (audit.withinDurationCap) {
              stringResource(R.string.platform_audit_duration_ok)
            } else {
              stringResource(R.string.platform_audit_duration_over)
            },
          style = StudioTabularTypography.badgeNumeric,
          color = capColor,
        )
      }

      Text(
        text =
          "Duración: ${formatDurationSec(audit.initialDurationMs)} → ${formatDurationSec(audit.finalDurationMs)} " +
            "(tope ${formatDurationSec(audit.maxDurationMs)} · formato ${audit.formatLabel})",
        style = MaterialTheme.typography.bodySmall,
        color = MaterialTheme.colorScheme.onSurfaceVariant,
      )

      Text(
        text =
          "Aplicadas (${audit.appliedTools.size}): ${audit.appliedTools.joinToString(", ") { it.displayName }.ifBlank { "Ninguna" }} · " +
            "Omitidas (${audit.skippedTools.size}): ${audit.skippedTools.joinToString(", ") { it.displayName }.ifBlank { "Ninguna" }}",
        style = MaterialTheme.typography.labelSmall,
        color = MaterialTheme.colorScheme.secondary,
      )

      Text(
        text = audit.silentOrNoSpeechNote,
        style = MaterialTheme.typography.labelSmall,
        color = MaterialTheme.colorScheme.onSurfaceVariant,
      )

      if (audit.visibleChangesSummary.isNotEmpty()) {
        audit.visibleChangesSummary.forEach { change ->
          Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(4.dp),
          ) {
            Icon(
              imageVector = Icons.Default.CheckCircle,
              contentDescription = null,
              tint = trackColors.audioTrack,
              modifier = Modifier.size(12.dp),
            )
            Text(
              text = change,
              style = MaterialTheme.typography.labelSmall,
              color = MaterialTheme.colorScheme.onSurface,
            )
          }
        }
      }

      Row(
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(8.dp),
      ) {
        if (audit.renderPlanUpdated) {
          Spacer(modifier = Modifier.width(0.dp))
          Text(
            text = "${stringResource(R.string.platform_audit_renderplan_ready)} · rev ${audit.stateRevisionAfter}",
            style = StudioTabularTypography.badgeNumeric,
            color = trackColors.audioTrack,
          )
        }
        if (audit.manualHookSlotPreserved) {
          Text(
            text = stringResource(R.string.platform_audit_hook_preserved),
            style = StudioTabularTypography.badgeNumeric,
            color = MaterialTheme.colorScheme.tertiary,
          )
        }
      }
    }
  }
}

private fun formatDurationSec(ms: Long): String =
  String.format(Locale.US, "%.1fs", ms / 1000.0)
