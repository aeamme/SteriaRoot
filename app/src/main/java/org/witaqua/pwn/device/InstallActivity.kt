package org.witaqua.pwn.device

import android.os.Bundle
import android.view.WindowManager
import androidx.activity.ComponentActivity
import androidx.activity.compose.BackHandler
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.viewModels
import androidx.annotation.StringRes
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.animateContentSize
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material.icons.rounded.CloudDownload
import androidx.compose.material.icons.rounded.Error
import androidx.compose.material.icons.rounded.Memory
import androidx.compose.material.icons.rounded.Security
import androidx.compose.material3.Icon
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.LoadingIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import kotlinx.coroutines.delay
import org.witaqua.pwn.device.ui.GlassButton
import org.witaqua.pwn.device.ui.GlassCard
import org.witaqua.pwn.device.ui.GlassDivider
import org.witaqua.pwn.device.ui.GlassRow
import org.witaqua.pwn.device.ui.IconHalo
import org.witaqua.pwn.device.ui.LiquidBackdrop
import org.witaqua.pwn.device.ui.theme.LocalGlassPalette
import org.witaqua.pwn.device.ui.theme.SteriaRootTheme

class InstallActivity : ComponentActivity() {
    private val installViewModel by viewModels<InstallViewModel>()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        window.addFlags(WindowManager.LayoutParams.FLAG_KEEP_SCREEN_ON)
        val profileId = intent.getStringExtra(EXTRA_PROFILE_ID)
        val startInstall = savedInstanceState == null && AppPreferences.consumeInstallRequest(
            this,
            intent.getStringExtra(EXTRA_INSTALL_REQUEST_ID),
        )
        intent.removeExtra(EXTRA_INSTALL_REQUEST_ID)
        setContent {
            SteriaRootTheme(
                accentColor = AppPreferences.accentColor(this),
                themeMode = AppPreferences.themeMode(this),
            ) {
                val installState by installViewModel.state.collectAsStateWithLifecycle()
                BackHandler(enabled = installState.busy) {}
                LaunchedEffect(startInstall, profileId) {
                    if (startInstall) installViewModel.install(profileId)
                }
                InstallScreen(
                    installState = installState,
                    onRetry = { installViewModel.install(profileId) },
                    onForceFetch = { installViewModel.forceFetchPayload(profileId) },
                    onClose = ::finish,
                )
            }
        }
    }

    companion object {
        const val EXTRA_INSTALL_REQUEST_ID = "install_request_id"
        const val EXTRA_PROFILE_ID = "profile_id"
    }
}

private data class InstallerStep(
    @StringRes val title: Int,
    @StringRes val detail: Int,
    val icon: ImageVector,
)

private val installerSteps = listOf(
    InstallerStep(R.string.step_support_title, R.string.step_support_detail, Icons.Rounded.Security),
    InstallerStep(R.string.step_download_title, R.string.step_download_detail, Icons.Rounded.CloudDownload),
    InstallerStep(R.string.step_exploit_title, R.string.step_exploit_detail, Icons.Rounded.Memory),
    InstallerStep(R.string.step_ksu_title, R.string.step_ksu_detail, Icons.Rounded.Check),
)

@Composable
private fun InstallScreen(
    installState: InstallUiState,
    onRetry: () -> Unit,
    onForceFetch: () -> Unit,
    onClose: () -> Unit,
) {
    val palette = LocalGlassPalette.current
    val logScrollState = rememberScrollState()
    LaunchedEffect(installState.log) {
        delay(40)
        logScrollState.scrollTo(logScrollState.maxValue)
    }

    Box(modifier = Modifier.fillMaxSize()) {
        LiquidBackdrop()
        Column(
            modifier = Modifier
                .fillMaxSize()
                .statusBarsPadding()
                .navigationBarsPadding()
                .padding(horizontal = 18.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            Column(
                modifier = Modifier.padding(top = 18.dp, bottom = 2.dp),
                verticalArrangement = Arrangement.spacedBy(4.dp),
            ) {
                Text(
                    text = stringResource(R.string.install_title),
                    style = MaterialTheme.typography.headlineLarge,
                    color = palette.textPrimary,
                )
                Text(
                    text = if (installState.busy) {
                        stringResource(R.string.install_keep_open)
                    } else {
                        installState.message
                    },
                    style = MaterialTheme.typography.bodySmall,
                    color = palette.textSecondary,
                )
            }

            InstallerStatusCard(installState)
            // Dropped once the run has failed, which hands its height to the
            // log below. The steps are a progress indicator for a run that is
            // still going; after a failure the question is what the log says,
            // and the step it died on is the one the log stops at anyway.
            if (installState.phase !in TERMINAL_UNSUCCESSFUL) {
                InstallerSteps(installState.phase)
            }
            InstallerLog(
                output = installState.log,
                modifier = Modifier.weight(1f),
                scrollState = logScrollState,
            )

            // Outside the Installed/Failed branches below on purpose: a run that
            // failed is the one where which payload it pulled matters most.
            if (!installState.busy && installState.payloadTag != null) {
                PayloadReleaseCard(installState, onForceFetch)
            }

            if (!installState.busy) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(bottom = 14.dp),
                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                ) {
                    if (installState.phase in TERMINAL_UNSUCCESSFUL) {
                        GlassButton(
                            text = stringResource(R.string.action_close),
                            onClick = onClose,
                            modifier = Modifier.weight(1f),
                            prominent = false,
                        )
                        GlassButton(
                            text = stringResource(R.string.action_retry),
                            onClick = onRetry,
                            modifier = Modifier.weight(1f),
                        )
                    } else if (installState.phase == InstallPhase.Installed) {
                        GlassButton(
                            text = stringResource(R.string.action_done),
                            onClick = onClose,
                            modifier = Modifier.fillMaxWidth(),
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun InstallerStatusCard(installState: InstallUiState) {
    val palette = LocalGlassPalette.current
    val tint = when (installState.phase) {
        InstallPhase.Failed -> palette.danger
        InstallPhase.Skipped -> palette.warning
        InstallPhase.Installed -> palette.tint
        else -> palette.tint
    }
    GlassCard(
        modifier = Modifier
            .fillMaxWidth()
            .animateContentSize(),
        tint = tint,
        contentPadding = PaddingValues(18.dp),
    ) {
        Column(verticalArrangement = Arrangement.spacedBy(16.dp)) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(14.dp),
            ) {
                IconHalo(color = tint, size = 50.dp) {
                    AnimatedContent(targetState = installState.phase, label = "install-status-icon") { phase ->
                        when {
                            installState.busy -> LoadingIndicator(modifier = Modifier.size(30.dp))
                            phase == InstallPhase.Installed -> Icon(
                                Icons.Rounded.Check,
                                contentDescription = null,
                                tint = tint,
                                modifier = Modifier.size(27.dp),
                            )
                            else -> Icon(
                                Icons.Rounded.Error,
                                contentDescription = null,
                                tint = tint,
                                modifier = Modifier.size(26.dp),
                            )
                        }
                    }
                }
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = installState.message,
                        style = MaterialTheme.typography.titleMedium,
                        color = palette.textPrimary,
                    )
                    Text(
                        text = installPhaseDetail(installState.phase),
                        style = MaterialTheme.typography.bodySmall,
                        color = palette.textSecondary,
                    )
                }
            }
            LinearProgressIndicator(
                progress = { installProgress(installState.phase) },
                modifier = Modifier
                    .fillMaxWidth()
                    .height(6.dp)
                    .clip(CircleShape),
                color = tint,
                trackColor = palette.trackFill,
                drawStopIndicator = {},
            )
        }
    }
}

@Composable
private fun PayloadReleaseCard(installState: InstallUiState, onForceFetch: () -> Unit) {
    val palette = LocalGlassPalette.current
    GlassCard(
        modifier = Modifier
            .fillMaxWidth()
            .animateContentSize(),
        tint = if (installState.payloadState == PayloadState.Outdated) palette.warning else null,
        contentPadding = PaddingValues(14.dp),
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(14.dp),
        ) {
            Box(
                modifier = Modifier
                    .size(34.dp)
                    .clip(CircleShape)
                    .background(palette.tint.copy(alpha = 0.16f)),
                contentAlignment = Alignment.Center,
            ) {
                Icon(
                    Icons.Rounded.CloudDownload,
                    contentDescription = null,
                    tint = palette.tint,
                    modifier = Modifier.size(19.dp),
                )
            }
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = stringResource(R.string.payload_release),
                    style = MaterialTheme.typography.labelSmall,
                    color = palette.textSecondary,
                )
                Text(
                    text = installState.payloadTag.orEmpty(),
                    style = MaterialTheme.typography.bodyMedium,
                    fontFamily = FontFamily.Monospace,
                    color = palette.textPrimary,
                )
                payloadStateDetail(installState)?.let { detail ->
                    Text(
                        text = detail,
                        style = MaterialTheme.typography.bodySmall,
                        color = palette.textSecondary,
                    )
                }
            }
            when (installState.payloadState) {
                PayloadState.Fetching -> LoadingIndicator(modifier = Modifier.size(26.dp))
                // Unknown reaches this card only when the check after the run
                // could not answer, and that is a case for offering the fetch
                // rather than withholding it.
                PayloadState.Outdated, PayloadState.Unknown -> GlassButton(
                    text = stringResource(
                        if (installState.localPayload != null) {
                            R.string.action_reload_local
                        } else {
                            R.string.action_force_fetch
                        },
                    ),
                    onClick = onForceFetch,
                    modifier = Modifier.width(120.dp),
                    prominent = false,
                    fillWidth = false,
                )
                else -> Unit
            }
        }
    }
}

@Composable
private fun payloadStateDetail(installState: InstallUiState): String? = when {
    // A local payload is not a release, so "could not check for a newer one" is
    // not what happened -- nothing was asked, on purpose.
    installState.localPayload != null -> stringResource(R.string.payload_local)
    else -> payloadReleaseDetail(installState)
}

@Composable
private fun payloadReleaseDetail(installState: InstallUiState): String? = when (installState.payloadState) {
    PayloadState.Unknown -> stringResource(R.string.payload_unchecked)
    PayloadState.Current -> stringResource(R.string.payload_current)
    PayloadState.Outdated -> stringResource(
        R.string.payload_outdated,
        installState.latestPayloadTag.orEmpty(),
    )
    PayloadState.Fetching -> stringResource(R.string.payload_fetching)
    PayloadState.Fetched -> stringResource(
        R.string.payload_fetched,
        installState.latestPayloadTag.orEmpty(),
    )
}

@Composable
private fun InstallerSteps(phase: InstallPhase) {
    val palette = LocalGlassPalette.current
    GlassCard(modifier = Modifier.fillMaxWidth()) {
        Column {
            installerSteps.forEachIndexed { index, step ->
                val stepState = stepState(phase, index)
                val stepTint = when (stepState) {
                    2 -> palette.tint
                    1 -> palette.tint
                    else -> palette.textSecondary
                }
                Row(
                    modifier = Modifier.padding(horizontal = 14.dp, vertical = 11.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(13.dp),
                ) {
                    Box(
                        modifier = Modifier
                            .size(34.dp)
                            .clip(CircleShape)
                            .background(
                                if (stepState >= 1) {
                                    palette.tint.copy(alpha = if (palette.isDark) 0.26f else 0.16f)
                                } else {
                                    palette.iconTile
                                },
                            ),
                        contentAlignment = Alignment.Center,
                    ) {
                        Icon(
                            imageVector = if (stepState == 2) Icons.Rounded.Check else step.icon,
                            contentDescription = null,
                            tint = stepTint,
                            modifier = Modifier.size(18.dp),
                        )
                    }
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = stringResource(step.title),
                            style = MaterialTheme.typography.titleSmall,
                            color = if (stepState == 0) palette.textSecondary else palette.textPrimary,
                        )
                        Text(
                            text = stringResource(step.detail),
                            style = MaterialTheme.typography.bodySmall,
                            color = palette.textSecondary,
                        )
                    }
                    if (stepState == 1 && phase !in setOf(InstallPhase.Failed, InstallPhase.Skipped, InstallPhase.Ready)) {
                        LoadingIndicator(modifier = Modifier.size(22.dp))
                    }
                }
                if (index != installerSteps.lastIndex) {
                    GlassDivider(startIndent = 61.dp)
                }
            }
        }
    }
}

@Composable
private fun InstallerLog(
    output: String,
    modifier: Modifier,
    scrollState: androidx.compose.foundation.ScrollState,
) {
    val palette = LocalGlassPalette.current
    GlassCard(
        modifier = modifier.fillMaxWidth(),
        contentPadding = PaddingValues(16.dp),
    ) {
        Text(
            stringResource(R.string.install_live_progress),
            style = MaterialTheme.typography.labelSmall,
            fontWeight = FontWeight.SemiBold,
            color = palette.textSecondary,
        )
        Text(
            text = output.ifBlank { stringResource(R.string.install_preparing) },
            modifier = Modifier
                .fillMaxWidth()
                .padding(top = 10.dp)
                .verticalScroll(scrollState),
            fontFamily = FontFamily.Monospace,
            fontSize = 12.sp,
            lineHeight = 18.sp,
            color = palette.textSecondary,
        )
    }
}

@Composable
private fun installPhaseDetail(phase: InstallPhase): String = stringResource(
    when (phase) {
        InstallPhase.Checking -> R.string.phase_checking
        InstallPhase.Ready -> R.string.phase_ready
        InstallPhase.Downloading -> R.string.phase_downloading
        InstallPhase.Exploiting -> R.string.phase_exploiting
        InstallPhase.LoadingKernelSu -> R.string.phase_loading_ksu
        InstallPhase.Installed -> R.string.phase_installed
        InstallPhase.Failed -> R.string.phase_failed
        InstallPhase.Skipped -> R.string.phase_skipped
    },
)

/**
 * The run is over and did not install: steps stop being a progress indicator and
 * the close/retry pair belongs on screen. Skipped is in here because it is
 * terminal, not because anything went wrong.
 */
private val TERMINAL_UNSUCCESSFUL = setOf(InstallPhase.Failed, InstallPhase.Skipped)

private fun installProgress(phase: InstallPhase): Float = when (phase) {
    InstallPhase.Checking -> 0.1f
    InstallPhase.Ready -> 0f
    InstallPhase.Downloading -> 0.3f
    InstallPhase.Exploiting -> 0.6f
    InstallPhase.LoadingKernelSu -> 0.85f
    InstallPhase.Installed -> 1f
    InstallPhase.Failed -> 0f
    InstallPhase.Skipped -> 0f
}

private fun stepState(phase: InstallPhase, stepIndex: Int): Int {
    if (phase == InstallPhase.Installed) return 2
    val activeIndex = when (phase) {
        InstallPhase.Checking, InstallPhase.Ready, InstallPhase.Failed,
        InstallPhase.Skipped -> 0
        InstallPhase.Downloading -> 1
        InstallPhase.Exploiting -> 2
        InstallPhase.LoadingKernelSu -> 3
        InstallPhase.Installed -> 4
    }
    return when {
        stepIndex < activeIndex -> 2
        stepIndex == activeIndex -> 1
        else -> 0
    }
}
