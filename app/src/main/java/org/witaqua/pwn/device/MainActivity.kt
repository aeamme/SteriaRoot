package org.witaqua.pwn.device

import android.content.Intent
import android.net.Uri
import android.os.Bundle
import android.text.format.Formatter
import androidx.activity.ComponentActivity
import androidx.activity.compose.BackHandler
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.result.contract.ActivityResultContracts
import androidx.activity.viewModels
import androidx.annotation.StringRes
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.animateContentSize
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateDpAsState
import androidx.compose.animation.core.keyframes
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleIn
import androidx.compose.animation.scaleOut
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.selection.selectable
import androidx.compose.foundation.selection.selectableGroup
import androidx.compose.foundation.selection.toggleable
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.rounded.Android
import androidx.compose.material.icons.rounded.BrightnessAuto
import androidx.compose.material.icons.rounded.BugReport
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.ChevronRight
import androidx.compose.material.icons.rounded.Code
import androidx.compose.material.icons.rounded.DarkMode
import androidx.compose.material.icons.rounded.Delete
import androidx.compose.material.icons.rounded.DeleteSweep
import androidx.compose.material.icons.rounded.Download
import androidx.compose.material.icons.rounded.Error
import androidx.compose.material.icons.rounded.Folder
import androidx.compose.material.icons.rounded.History
import androidx.compose.material.icons.rounded.Home
import androidx.compose.material.icons.rounded.Info
import androidx.compose.material.icons.rounded.Language
import androidx.compose.material.icons.rounded.LightMode
import androidx.compose.material.icons.rounded.Link
import androidx.compose.material.icons.rounded.Memory
import androidx.compose.material.icons.rounded.Palette
import androidx.compose.material.icons.rounded.Schedule
import androidx.compose.material.icons.rounded.Security
import androidx.compose.material.icons.rounded.Settings
import androidx.compose.material.icons.rounded.Terminal
import androidx.compose.material.icons.rounded.Warning
import androidx.compose.material3.Icon
import androidx.compose.material3.LoadingIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.TransformOrigin
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.onGloballyPositioned
import androidx.compose.ui.layout.positionInWindow
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalUriHandler
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.role
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Popup
import androidx.compose.ui.window.PopupProperties
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import org.witaqua.pwn.device.ui.GlassAlert
import org.witaqua.pwn.device.ui.GlassButton
import org.witaqua.pwn.device.ui.GlassCard
import org.witaqua.pwn.device.ui.GlassDivider
import org.witaqua.pwn.device.ui.GlassIconButton
import org.witaqua.pwn.device.ui.GlassRow
import org.witaqua.pwn.device.ui.GlassSegmentedControl
import org.witaqua.pwn.device.ui.GlassTab
import org.witaqua.pwn.device.ui.GlassTabBar
import org.witaqua.pwn.device.ui.GlassToggle
import org.witaqua.pwn.device.ui.IconHalo
import org.witaqua.pwn.device.ui.LiquidBackdrop
import org.witaqua.pwn.device.ui.SectionHeader
import org.witaqua.pwn.device.ui.theme.LocalGlassPalette
import org.witaqua.pwn.device.ui.theme.SteriaRootTheme
import java.text.DateFormat
import java.util.Date
import java.util.UUID

class MainActivity : ComponentActivity() {
    private val installViewModel by viewModels<InstallViewModel>()
    private var resumedOnce = false
    private var accentColor by mutableStateOf(AccentColor.Dynamic)
    private var themeMode by mutableStateOf(AppThemeMode.System)
    private var advancedMode by mutableStateOf(false)
    private var debugMode by mutableStateOf(false)
    // The folder's own name rather than its URI: the URI is a provider path no
    // one recognises, and this is only ever shown.
    private var debugFolderLabel by mutableStateOf<String?>(null)

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        accentColor = AppPreferences.accentColor(this)
        themeMode = AppPreferences.themeMode(this)
        advancedMode = AppPreferences.advancedMode(this)
        debugMode = AppPreferences.debugMode(this)
        debugFolderLabel = LocalPayloadSource(this).folder()?.label
        setContent {
            SteriaRootTheme(accentColor = accentColor, themeMode = themeMode) {
                RootApp(
                    installViewModel = installViewModel,
                    accentColor = accentColor,
                    themeMode = themeMode,
                    advancedMode = advancedMode,
                    debugMode = debugMode,
                    debugFolderLabel = debugFolderLabel,
                    onAccentColorChanged = { color ->
                        AppPreferences.setAccentColor(this, color)
                        accentColor = color
                    },
                    onThemeModeChanged = { mode ->
                        AppPreferences.setThemeMode(this, mode)
                        themeMode = mode
                    },
                    onAdvancedModeChanged = { enabled ->
                        AppPreferences.setAdvancedMode(this, enabled)
                        advancedMode = enabled
                    },
                    onDebugModeChanged = { enabled ->
                        AppPreferences.setDebugMode(this, enabled)
                        debugMode = enabled
                        // The overview reads the payload source, so it has to be
                        // asked again: turning the switch off has to take the
                        // local notice off that screen, and turning it on has to
                        // put it there.
                        installViewModel.refresh()
                    },
                    onDebugFolderPicked = { uri ->
                        AppPreferences.setDebugPayloadTree(this, uri.toString())
                        debugFolderLabel = LocalPayloadSource(this).folder()?.label
                        installViewModel.refresh()
                    },
                    openInstaller = { profileId ->
                        val installer = Intent(this, InstallActivity::class.java)
                            .putExtra(InstallActivity.EXTRA_INSTALL_REQUEST_ID, UUID.randomUUID().toString())
                        if (profileId != null) {
                            installer.putExtra(InstallActivity.EXTRA_PROFILE_ID, profileId)
                        }
                        startActivity(installer)
                    },
                )
            }
        }
    }

    override fun onResume() {
        super.onResume()
        if (resumedOnce) installViewModel.refresh() else resumedOnce = true
    }
}

private enum class AppPage(@StringRes val label: Int, val icon: ImageVector) {
    Overview(R.string.nav_overview, Icons.Rounded.Home),
    History(R.string.nav_history, Icons.Rounded.History),
    Exploits(R.string.nav_exploits, Icons.Rounded.Terminal),
    Settings(R.string.nav_settings, Icons.Rounded.Settings),
}

private data class LanguageOption(@StringRes val label: Int, val tag: String)

private enum class CompatibilityWarning {
    Kernel,
    Build,
}

private val languageOptions = listOf(
    LanguageOption(R.string.language_system, ""),
    LanguageOption(R.string.language_turkish, "tr"),
    LanguageOption(R.string.language_korean, "ko"),
    LanguageOption(R.string.language_english, "en"),
    LanguageOption(R.string.language_japanese, "ja"),
    LanguageOption(R.string.language_chinese, "zh-CN"),
)

// Only reached for a feed published before the manager travelled in it. Which
// manager a module pairs with is a property of the build that produced it, so
// the feed is where it belongs; this is the last answer rather than the first.
// The community channel the app points at, in place of a source repository.
private const val TELEGRAM_URL = "https://t.me/steriadlc"

// Only reached for a feed that named no manager of its own.
private const val KERNEL_SU_MANAGER_URL = TELEGRAM_URL

@Composable
private fun RootApp(
    installViewModel: InstallViewModel,
    accentColor: AccentColor,
    themeMode: AppThemeMode,
    advancedMode: Boolean,
    debugMode: Boolean,
    debugFolderLabel: String?,
    onAccentColorChanged: (AccentColor) -> Unit,
    onThemeModeChanged: (AppThemeMode) -> Unit,
    onAdvancedModeChanged: (Boolean) -> Unit,
    onDebugModeChanged: (Boolean) -> Unit,
    onDebugFolderPicked: (Uri) -> Unit,
    openInstaller: (String?) -> Unit,
) {
    val installState by installViewModel.state.collectAsStateWithLifecycle()
    val history by installViewModel.history.collectAsStateWithLifecycle()
    val targetCatalog by installViewModel.targetCatalog.collectAsStateWithLifecycle()
    var selectedPage by remember { mutableStateOf(AppPage.Overview) }
    var showInstallConfirmation by remember { mutableStateOf(false) }
    var showTargetPicker by remember { mutableStateOf(false) }
    var selectedProfile by remember { mutableStateOf<TargetProfile?>(null) }
    var compatibilityWarning by remember { mutableStateOf<CompatibilityWarning?>(null) }
    val device = remember { DeviceSnapshot.current() }

    // One place for what picking a payload means, whether it came from the
    // target sheet or from a card on the Exploits tab: name the profile, warn
    // about a mismatch, and only then ask for the install itself.
    val requestInstall: (TargetProfile) -> Unit = { profile ->
        selectedProfile = profile
        val warning = when {
            !profile.matchesKernel(device) -> CompatibilityWarning.Kernel
            profile.buildDisplay != device.buildId -> CompatibilityWarning.Build
            else -> null
        }
        compatibilityWarning = warning
        if (warning == null) showInstallConfirmation = true
    }

    // The payload list is the published feed itself, so the tab asks for it the
    // first time it is opened rather than on every app start.
    LaunchedEffect(selectedPage) {
        if (
            selectedPage == AppPage.Exploits &&
            targetCatalog.profiles.isEmpty() &&
            !targetCatalog.loading &&
            targetCatalog.error == null
        ) {
            installViewModel.loadTargetCatalog()
        }
    }

    if (showTargetPicker) {
        TargetSelectionSheet(
            device = device,
            catalog = targetCatalog,
            onDismiss = { showTargetPicker = false },
            onRetry = installViewModel::loadTargetCatalog,
            onNext = { profile ->
                showTargetPicker = false
                requestInstall(profile)
            },
        )
    }

    compatibilityWarning?.let { warning ->
        val profile = selectedProfile ?: return@let
        GlassAlert(
            title = stringResource(
                if (warning == CompatibilityWarning.Kernel) {
                    R.string.kernel_mismatch_title
                } else {
                    R.string.build_mismatch_title
                },
            ),
            message = if (warning == CompatibilityWarning.Kernel) {
                stringResource(
                    R.string.kernel_mismatch_body,
                    device.kernelBuildVersion,
                    profile.kernelBuildVersion,
                )
            } else {
                stringResource(R.string.build_mismatch_body, device.buildId, profile.buildDisplay)
            },
            confirmLabel = stringResource(R.string.action_continue),
            onConfirm = {
                if (
                    warning == CompatibilityWarning.Kernel &&
                    profile.buildDisplay != device.buildId
                ) {
                    compatibilityWarning = CompatibilityWarning.Build
                } else {
                    compatibilityWarning = null
                    showInstallConfirmation = true
                }
            },
            dismissLabel = stringResource(R.string.action_back),
            onDismiss = {
                compatibilityWarning = null
                showTargetPicker = true
            },
        )
    }

    if (showInstallConfirmation) {
        GlassAlert(
            title = stringResource(R.string.install_confirm_title),
            // Debug mode does not download anything, so the sentence about
            // GitHub would be the one thing on this dialog that is untrue.
            message = installState.localPayload?.let { folder ->
                stringResource(R.string.install_confirm_body_local, folder)
            } ?: stringResource(R.string.install_confirm_body),
            confirmLabel = stringResource(R.string.action_confirm),
            onConfirm = {
                showInstallConfirmation = false
                openInstaller(selectedProfile?.profileId)
                selectedProfile = null
            },
            dismissLabel = stringResource(R.string.action_cancel),
            onDismiss = { showInstallConfirmation = false },
        )
    }

    Box(modifier = Modifier.fillMaxSize()) {
        LiquidBackdrop()
        AnimatedContent(
            targetState = selectedPage,
            transitionSpec = {
                fadeIn(animationSpec = tween(durationMillis = 220)) togetherWith
                    fadeOut(animationSpec = tween(durationMillis = 140))
            },
            label = "page",
        ) { page ->
            when (page) {
                AppPage.Overview -> OverviewPage(
                    device = device,
                    installState = installState,
                    onInstall = {
                        selectedProfile = null
                        if (advancedMode) {
                            showTargetPicker = true
                            installViewModel.loadTargetCatalog()
                        } else {
                            showInstallConfirmation = true
                        }
                    },
                )
                AppPage.History -> HistoryPage(
                    history = history,
                    onDeleteEntry = installViewModel::deleteHistoryEntry,
                    onClearHistory = installViewModel::clearHistory,
                )
                AppPage.Exploits -> ExploitsPage(
                    catalog = targetCatalog,
                    onLoadCatalog = installViewModel::loadTargetCatalog,
                    onInstallPayload = requestInstall,
                )
                AppPage.Settings -> SettingsPage(
                    accentColor = accentColor,
                    themeMode = themeMode,
                    advancedMode = advancedMode,
                    debugMode = debugMode,
                    debugFolderLabel = debugFolderLabel,
                    onAccentColorChanged = onAccentColorChanged,
                    onThemeModeChanged = onThemeModeChanged,
                    onAdvancedModeChanged = onAdvancedModeChanged,
                    onDebugModeChanged = onDebugModeChanged,
                    onDebugFolderPicked = onDebugFolderPicked,
                )
            }
        }
        GlassTabBar(
            tabs = listOf(
                GlassTab(Icons.Rounded.Home, stringResource(R.string.nav_overview)),
                GlassTab(Icons.Rounded.History, stringResource(R.string.nav_history)),
                GlassTab(Icons.Rounded.Terminal, stringResource(R.string.nav_exploits)),
                GlassTab(Icons.Rounded.Settings, stringResource(R.string.nav_settings)),
            ),
            selectedIndex = selectedPage.ordinal,
            onSelected = { index -> selectedPage = AppPage.entries[index] },
            modifier = Modifier
                .align(Alignment.BottomCenter)
                .navigationBarsPadding()
                .padding(horizontal = 26.dp)
                .padding(bottom = 10.dp),
        )
    }
}

@Composable
private fun PageTitle(
    title: String,
    subtitle: String? = null,
    modifier: Modifier = Modifier,
    trailing: (@Composable () -> Unit)? = null,
) {
    val palette = LocalGlassPalette.current
    Row(
        modifier = modifier
            .fillMaxWidth()
            .padding(top = 18.dp, bottom = 10.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = title,
                style = MaterialTheme.typography.headlineLarge,
                color = palette.textPrimary,
            )
            if (subtitle != null) {
                Text(
                    text = subtitle,
                    style = MaterialTheme.typography.bodySmall,
                    color = palette.textSecondary,
                )
            }
        }
        trailing?.invoke()
    }
}

@Composable
private fun OverviewPage(
    device: DeviceSnapshot,
    installState: InstallUiState,
    onInstall: () -> Unit,
) {
    val palette = LocalGlassPalette.current
    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .statusBarsPadding(),
        contentPadding = PaddingValues(start = 18.dp, end = 18.dp, top = 6.dp, bottom = 132.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        item {
            Row(
                modifier = Modifier.padding(top = 16.dp, bottom = 4.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(13.dp),
            ) {
                Box(
                    modifier = Modifier
                        .size(46.dp)
                        .clip(RoundedCornerShape(15.dp))
                        .background(Brush.linearGradient(listOf(palette.tint, palette.tintDeep)))
                        .border(1.dp, Color.White.copy(alpha = 0.35f), RoundedCornerShape(15.dp)),
                    contentAlignment = Alignment.Center,
                ) {
                    Icon(
                        Icons.Rounded.Security,
                        contentDescription = null,
                        tint = Color.White,
                        modifier = Modifier.size(24.dp),
                    )
                }
                Column {
                    Text(
                        text = stringResource(R.string.app_name),
                        style = MaterialTheme.typography.headlineLarge,
                        color = palette.textPrimary,
                    )
                }
            }
        }
        item { InstallStatusCard(installState, onInstall) }
        // A debug run reads a file someone put on the device, with none of the
        // checks a downloaded payload gets. Say so on the screen the run starts
        // from, not only in the log.
        installState.localPayload?.let { folder ->
            item { LocalPayloadNoticeCard(folder) }
        }
        // Only once a profile has been resolved: before that the app does not
        // know which module this device gets, and a version it made up would
        // be worse than none.
        installState.kernelSu?.let { kernelSu ->
            if (kernelSu.managerVersionCode != null) {
                item { KernelSuManagerCard(kernelSu) }
            }
        }
        item { SectionHeader(stringResource(R.string.device)) }
        item { DeviceCard(device) }
        item { TelegramCard() }
    }
}

@Composable
private fun InstallStatusCard(installState: InstallUiState, onInstall: () -> Unit) {
    val palette = LocalGlassPalette.current
    val tint = when {
        installState.phase == InstallPhase.Failed -> palette.danger
        installState.phase == InstallPhase.Installed -> palette.tint
        installState.busy -> palette.tint
        else -> palette.tint
    }
    // Once installed this card only reports, so it stops being a button: the
    // manager it still wants has its own card below, and sending a tap here to
    // a download page read as if the install had not finished.
    GlassCard(
        modifier = Modifier
            .fillMaxWidth()
            .animateContentSize(),
        tint = tint,
        onClick = if (installState.busy || installState.phase == InstallPhase.Installed) null else onInstall,
        contentPadding = PaddingValues(horizontal = 16.dp, vertical = 18.dp),
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(14.dp),
        ) {
            IconHalo(color = tint, size = 50.dp) {
                when {
                    installState.busy -> LoadingIndicator(
                        modifier = Modifier.size(34.dp),
                        color = tint,
                    )
                    installState.phase == InstallPhase.Installed -> Icon(
                        Icons.Rounded.CheckCircle,
                        contentDescription = null,
                        tint = tint,
                        modifier = Modifier.size(27.dp),
                    )
                    else -> Icon(
                        Icons.Rounded.Warning,
                        contentDescription = null,
                        tint = tint,
                        modifier = Modifier.size(26.dp),
                    )
                }
            }
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = when (installState.phase) {
                        InstallPhase.Ready -> stringResource(R.string.status_not_installed)
                        InstallPhase.Installed -> stringResource(R.string.status_ksu_active)
                        else -> installState.message
                    },
                    style = MaterialTheme.typography.titleMedium,
                    color = palette.textPrimary,
                )
                Text(
                    text = when (installState.phase) {
                        InstallPhase.Installed -> stringResource(R.string.install_ksu_running)
                        InstallPhase.Failed -> stringResource(R.string.install_tap_retry)
                        else -> stringResource(R.string.install_tap_start)
                    },
                    style = MaterialTheme.typography.bodySmall,
                    color = palette.textSecondary,
                    maxLines = 2,
                )
            }
            if (installState.phase != InstallPhase.Installed) {
                Icon(
                    Icons.Rounded.ChevronRight,
                    contentDescription = null,
                    tint = tint,
                    modifier = Modifier.size(20.dp),
                )
            }
        }
        if (installState.busy) {
            Text(
                text = installState.message,
                style = MaterialTheme.typography.labelSmall,
                color = palette.textSecondary,
                modifier = Modifier.padding(top = 12.dp, start = 64.dp),
                maxLines = 2,
                overflow = TextOverflow.Ellipsis,
            )
        }
    }
}

/**
 * Which KernelSU manager this device's module pairs with, and a way to it.
 *
 * The two carry the same version number and the manager refuses a module below
 * its own minimum, so installing whichever manager turns up first is how a
 * working root ends up looking broken. The number comes from the feed, which is
 * written by the build that produced the module, so it cannot drift from it.
 */
@Composable
private fun KernelSuManagerCard(kernelSu: KernelSuArtifact) {
    val palette = LocalGlassPalette.current
    val uriHandler = LocalUriHandler.current
    val tint = if (kernelSu.managerCustom) palette.warning else palette.tint
    GlassCard(
        modifier = Modifier.fillMaxWidth(),
        tint = if (kernelSu.managerCustom) tint else null,
        onClick = { uriHandler.openUri(kernelSu.managerUrl ?: KERNEL_SU_MANAGER_URL) },
        contentPadding = PaddingValues(16.dp),
    ) {
        Row(horizontalArrangement = Arrangement.spacedBy(13.dp)) {
            Box(
                modifier = Modifier
                    .size(34.dp)
                    .clip(RoundedCornerShape(11.dp))
                    .background(tint.copy(alpha = if (palette.isDark) 0.22f else 0.16f)),
                contentAlignment = Alignment.Center,
            ) {
                Icon(Icons.Rounded.Download, contentDescription = null, tint = tint, modifier = Modifier.size(19.dp))
            }
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    stringResource(
                        if (kernelSu.managerCustom) {
                            R.string.kernelsu_manager_custom_required
                        } else {
                            R.string.kernelsu_manager_required
                        },
                    ),
                    style = MaterialTheme.typography.titleSmall,
                    color = palette.textPrimary,
                )
                Text(
                    kernelSu.managerVersionName?.let { name ->
                        "$name (${kernelSu.managerVersionCode})"
                    } ?: kernelSu.managerVersionCode.toString(),
                    style = MaterialTheme.typography.bodySmall,
                    color = palette.textSecondary,
                )
                // Why this build needs its own, in the feed's words rather than
                // the app's: the app cannot know the reason, and a warning with
                // no reason reads as a nag to be dismissed.
                kernelSu.managerNote?.let { note ->
                    Text(
                        note,
                        style = MaterialTheme.typography.bodySmall,
                        color = palette.textSecondary,
                        modifier = Modifier.padding(top = 6.dp),
                    )
                }
                if (kernelSu.managerCustom) {
                    Text(
                        stringResource(R.string.kernelsu_manager_custom_replace),
                        style = MaterialTheme.typography.bodySmall,
                        color = palette.textSecondary,
                        modifier = Modifier.padding(top = 6.dp),
                    )
                }
                Text(
                    stringResource(R.string.kernelsu_manager_open),
                    style = MaterialTheme.typography.labelSmall,
                    color = tint,
                    modifier = Modifier.padding(top = 8.dp),
                )
            }
        }
    }
}

@Composable
private fun LocalPayloadNoticeCard(folder: String) {
    val palette = LocalGlassPalette.current
    GlassCard(
        modifier = Modifier.fillMaxWidth(),
        tint = palette.warning,
        contentPadding = PaddingValues(16.dp),
    ) {
        Row(
            horizontalArrangement = Arrangement.spacedBy(13.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Box(
                modifier = Modifier
                    .size(34.dp)
                    .clip(RoundedCornerShape(11.dp))
                    .background(palette.warning.copy(alpha = 0.18f)),
                contentAlignment = Alignment.Center,
            ) {
                Icon(Icons.Rounded.BugReport, contentDescription = null, tint = palette.warning, modifier = Modifier.size(19.dp))
            }
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    stringResource(R.string.debug_local_payload_active),
                    style = MaterialTheme.typography.titleSmall,
                    color = palette.textPrimary,
                )
                Text(
                    folder,
                    style = MaterialTheme.typography.bodySmall,
                    color = palette.textSecondary,
                )
                Text(
                    stringResource(R.string.debug_local_payload_unverified),
                    style = MaterialTheme.typography.labelSmall,
                    color = palette.textSecondary,
                )
            }
        }
    }
}

@Composable
private fun DeviceCard(device: DeviceSnapshot) {
    GlassCard(modifier = Modifier.fillMaxWidth()) {
        Column {
            InfoRow(Icons.Rounded.Memory, stringResource(R.string.device), "${device.manufacturer} ${device.model} (${device.device})")
            GlassDivider(startIndent = 60.dp)
            InfoRow(Icons.Rounded.Code, stringResource(R.string.firmware), device.buildId)
            // What the vendor calls this build. HyperOS keeps it out of the
            // firmware row above, which carries the AOSP build id, so this is
            // the only place the version the user knows appears -- and where a
            // vendor has nothing of its own to say, the row stays away.
            device.displayOsVersion?.let { osVersion ->
                GlassDivider(startIndent = 60.dp)
                InfoRow(Icons.Rounded.Android, stringResource(R.string.os_version), osVersion)
            }
            GlassDivider(startIndent = 60.dp)
            InfoRow(Icons.Rounded.Info, stringResource(R.string.system), "Android ${device.androidRelease} (API ${device.sdk})")
            GlassDivider(startIndent = 60.dp)
            InfoRow(Icons.Rounded.Terminal, stringResource(R.string.kernel), device.kernelRelease)
            GlassDivider(startIndent = 60.dp)
            InfoRow(Icons.Rounded.Security, stringResource(R.string.system_abi), "${device.abi} (${device.pageSize / 1024}K)")
        }
    }
}

@Composable
private fun InfoRow(icon: ImageVector, label: String, value: String) {
    val palette = LocalGlassPalette.current
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 14.dp, vertical = 11.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        Box(
            modifier = Modifier
                .size(34.dp)
                .clip(RoundedCornerShape(11.dp))
                .background(palette.iconTile),
            contentAlignment = Alignment.Center,
        ) {
            Icon(icon, contentDescription = null, tint = palette.tint, modifier = Modifier.size(18.dp))
        }
        // Weighted so the kernel release, which is longer than the card is
        // wide, wraps inside the row instead of running past its edge.
        Column(modifier = Modifier.weight(1f)) {
            Text(
                label,
                style = MaterialTheme.typography.labelSmall,
                color = palette.textSecondary,
            )
            Text(
                value,
                style = MaterialTheme.typography.bodyMedium,
                color = palette.textPrimary,
            )
        }
    }
}

@Composable
private fun TelegramCard() {
    val palette = LocalGlassPalette.current
    val uriHandler = LocalUriHandler.current
    GlassCard(
        modifier = Modifier.fillMaxWidth(),
        onClick = { uriHandler.openUri(TELEGRAM_URL) },
        contentPadding = PaddingValues(16.dp),
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(13.dp),
        ) {
            Box(
                modifier = Modifier
                    .size(38.dp)
                    .clip(RoundedCornerShape(12.dp))
                    .background(Color(0xFF16161C)),
                contentAlignment = Alignment.Center,
            ) {
                Icon(
                    painter = painterResource(R.drawable.ic_telegram),
                    contentDescription = null,
                    tint = Color.White,
                    modifier = Modifier.size(20.dp),
                )
            }
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    stringResource(R.string.telegram_card_title),
                    style = MaterialTheme.typography.titleSmall,
                    color = palette.textPrimary,
                )
                Text(
                    stringResource(R.string.telegram_card_description),
                    style = MaterialTheme.typography.bodySmall,
                    color = palette.textSecondary,
                )
            }
            Icon(
                Icons.Rounded.ChevronRight,
                contentDescription = stringResource(R.string.open_telegram),
                tint = palette.textSecondary,
                modifier = Modifier.size(18.dp),
            )
        }
    }
}

@Composable
private fun ExploitsPage(
    catalog: TargetCatalogUiState,
    onLoadCatalog: () -> Unit,
    onInstallPayload: (TargetProfile) -> Unit,
) {
    val palette = LocalGlassPalette.current
    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .statusBarsPadding(),
        contentPadding = PaddingValues(start = 18.dp, end = 18.dp, top = 6.dp, bottom = 132.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        item {
            PageTitle(
                title = stringResource(R.string.nav_exploits),
                subtitle = stringResource(R.string.exploits_description),
            )
        }
        item { SectionHeader(stringResource(R.string.exploit_chain_title)) }
        items(ExploitCatalog.exploits.filter { it.status == ExploitStatus.Supported }) { exploit ->
            ExploitCard(exploit)
        }
        item {
            Text(
                text = stringResource(R.string.exploit_payloads_description),
                style = MaterialTheme.typography.bodySmall,
                color = palette.textSecondary,
                modifier = Modifier.padding(start = 14.dp, end = 14.dp),
            )
        }
        item { SectionHeader(stringResource(R.string.exploit_payloads_title)) }
        when {
            catalog.loading -> item {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(180.dp),
                    contentAlignment = Alignment.Center,
                ) {
                    LoadingIndicator(color = palette.tint)
                }
            }
            catalog.error != null -> item {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(vertical = 12.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(14.dp),
                ) {
                    Text(
                        text = catalog.error,
                        style = MaterialTheme.typography.bodyMedium,
                        color = palette.danger,
                    )
                    GlassButton(
                        text = stringResource(R.string.action_retry),
                        onClick = onLoadCatalog,
                        modifier = Modifier.width(200.dp),
                    )
                }
            }
            catalog.profiles.isEmpty() -> item {
                Text(
                    text = stringResource(R.string.exploit_payloads_empty),
                    style = MaterialTheme.typography.bodyMedium,
                    color = palette.textSecondary,
                    modifier = Modifier.padding(start = 14.dp, end = 14.dp),
                )
            }
            else -> items(catalog.profiles, key = TargetProfile::profileId) { profile ->
                PayloadCard(profile = profile, onInstall = { onInstallPayload(profile) })
            }
        }
        item { SectionHeader(stringResource(R.string.exploit_other_title)) }
        items(ExploitCatalog.exploits.filter { it.status == ExploitStatus.Unsupported }) { exploit ->
            ExploitCard(exploit)
        }
        item {
            Text(
                text = stringResource(R.string.exploit_unsupported_note),
                style = MaterialTheme.typography.bodySmall,
                color = palette.textSecondary,
                modifier = Modifier.padding(start = 14.dp, end = 14.dp, top = 2.dp),
            )
        }
    }
}

/**
 * One payload the published release actually serves, read from the feed rather
 * than written down here: a payload added to the payload repository and
 * released shows up without an app update.
 */
@Composable
private fun PayloadCard(profile: TargetProfile, onInstall: () -> Unit) {
    val palette = LocalGlassPalette.current
    val context = LocalContext.current
    val artifactName = remember(profile.exploit.url) { profile.exploit.url.substringAfterLast('/') }
    val name = remember(profile.manufacturer, profile.model) {
        listOf(profile.manufacturer, profile.model)
            .filter { it.isNotBlank() }
            .distinct()
            .joinToString(" ")
    }
    GlassCard(
        modifier = Modifier.fillMaxWidth(),
        contentPadding = PaddingValues(16.dp),
    ) {
        Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(10.dp),
            ) {
                Text(
                    text = name,
                    style = MaterialTheme.typography.titleSmall,
                    color = palette.textPrimary,
                    modifier = Modifier.weight(1f),
                )
                Text(
                    text = stringResource(R.string.exploit_payload_badge),
                    style = MaterialTheme.typography.labelSmall,
                    color = palette.tint,
                    modifier = Modifier
                        .clip(RoundedCornerShape(9.dp))
                        .background(palette.tint.copy(alpha = 0.16f))
                        .padding(horizontal = 8.dp, vertical = 4.dp),
                )
            }
            Text(
                text = stringResource(R.string.exploit_payload_device, profile.manufacturer, profile.device),
                style = MaterialTheme.typography.labelSmall,
                color = palette.textSecondary,
            )
            Text(
                text = stringResource(
                    R.string.exploit_payload_firmware,
                    profile.buildDisplay,
                    profile.kernelRelease,
                ),
                style = MaterialTheme.typography.labelSmall,
                color = palette.textSecondary,
            )
            Text(
                text = stringResource(
                    R.string.exploit_payload_artifact,
                    artifactName,
                    Formatter.formatShortFileSize(context, profile.exploit.size),
                ),
                style = MaterialTheme.typography.bodySmall,
                color = palette.textSecondary,
            )
            Text(
                text = stringResource(R.string.exploit_payload_kernelsu, profile.kernelSu.kmi),
                style = MaterialTheme.typography.bodySmall,
                color = palette.textSecondary,
            )
            GlassButton(
                text = stringResource(R.string.exploit_payload_install),
                onClick = onInstall,
                prominent = false,
                modifier = Modifier.padding(top = 4.dp),
            )
        }
    }
}

@Composable
private fun ExploitCard(exploit: KnownExploit) {
    val palette = LocalGlassPalette.current
    val supported = exploit.status == ExploitStatus.Supported
    val badgeColor = if (supported) palette.tint else palette.textSecondary
    GlassCard(
        modifier = Modifier.fillMaxWidth(),
        contentPadding = PaddingValues(16.dp),
    ) {
        Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(10.dp),
            ) {
                Text(
                    text = exploit.cve,
                    style = MaterialTheme.typography.titleSmall,
                    color = palette.textPrimary,
                    modifier = Modifier.weight(1f),
                )
                Text(
                    text = stringResource(
                        if (supported) R.string.exploit_supported else R.string.exploit_unsupported,
                    ),
                    style = MaterialTheme.typography.labelSmall,
                    color = badgeColor,
                    modifier = Modifier
                        .clip(RoundedCornerShape(9.dp))
                        .background(badgeColor.copy(alpha = 0.16f))
                        .padding(horizontal = 8.dp, vertical = 4.dp),
                )
            }
            Text(
                text = exploit.title,
                style = MaterialTheme.typography.bodyMedium,
                color = palette.textPrimary,
            )
            Text(
                text = exploit.affected,
                style = MaterialTheme.typography.labelSmall,
                color = palette.textSecondary,
            )
            Text(
                text = exploit.summary,
                style = MaterialTheme.typography.bodySmall,
                color = palette.textSecondary,
            )
        }
    }
}

@Composable
private fun HistoryPage(
    history: List<InstallHistoryEntry>,
    onDeleteEntry: (String) -> Unit,
    onClearHistory: () -> Unit,
) {
    var selectedHistoryId by remember { mutableStateOf<String?>(null) }
    var pendingDeleteId by remember { mutableStateOf<String?>(null) }
    var pendingClear by remember { mutableStateOf(false) }
    val selectedEntry = history.firstOrNull { it.id == selectedHistoryId }
    BackHandler(enabled = selectedEntry != null) { selectedHistoryId = null }

    pendingDeleteId?.let { id ->
        HistoryRemovalDialog(
            title = R.string.history_delete_title,
            body = R.string.history_delete_body,
            onConfirm = {
                pendingDeleteId = null
                // Leaving the detail view here rather than waiting for the entry
                // to disappear from the flow: the delete is a round trip to disk.
                selectedHistoryId = null
                onDeleteEntry(id)
            },
            onDismiss = { pendingDeleteId = null },
        )
    }

    if (pendingClear) {
        HistoryRemovalDialog(
            title = R.string.history_clear_title,
            body = R.string.history_clear_body,
            onConfirm = {
                pendingClear = false
                selectedHistoryId = null
                onClearHistory()
            },
            onDismiss = { pendingClear = false },
        )
    }

    AnimatedContent(
        targetState = selectedEntry,
        contentKey = { it?.id ?: "history-list" },
        transitionSpec = {
            fadeIn(animationSpec = tween(durationMillis = 200)) togetherWith
                fadeOut(animationSpec = tween(durationMillis = 140))
        },
        label = "history-detail",
    ) { entry ->
        if (entry == null) {
            HistoryList(
                history = history,
                onEntryClick = { selectedHistoryId = it.id },
                onClearRequest = { pendingClear = true },
            )
        } else {
            HistoryDetail(
                entry = entry,
                onBack = { selectedHistoryId = null },
                onDeleteRequest = { pendingDeleteId = entry.id },
            )
        }
    }
}

@Composable
private fun HistoryRemovalDialog(
    @StringRes title: Int,
    @StringRes body: Int,
    onConfirm: () -> Unit,
    onDismiss: () -> Unit,
) {
    GlassAlert(
        title = stringResource(title),
        message = stringResource(body),
        confirmLabel = stringResource(R.string.action_delete),
        destructive = true,
        onConfirm = onConfirm,
        dismissLabel = stringResource(R.string.action_cancel),
        onDismiss = onDismiss,
    )
}

@Composable
private fun HistoryList(
    history: List<InstallHistoryEntry>,
    onEntryClick: (InstallHistoryEntry) -> Unit,
    onClearRequest: () -> Unit,
) {
    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .statusBarsPadding(),
        contentPadding = PaddingValues(start = 18.dp, end = 18.dp, top = 6.dp, bottom = 132.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp),
    ) {
        item {
            PageTitle(
                title = stringResource(R.string.history_title),
                trailing = if (history.isNotEmpty()) {
                    {
                        GlassIconButton(
                            icon = Icons.Rounded.DeleteSweep,
                            contentDescription = stringResource(R.string.history_clear_title),
                            onClick = onClearRequest,
                        )
                    }
                } else {
                    null
                },
            )
        }
        if (history.isEmpty()) {
            item { EmptyHistoryCard() }
        } else {
            itemsIndexed(history, key = { _, entry -> entry.id }) { _, entry ->
                HistoryEntryCard(entry, onClick = { onEntryClick(entry) })
            }
        }
    }
}

@Composable
private fun EmptyHistoryCard() {
    val palette = LocalGlassPalette.current
    GlassCard(contentPadding = PaddingValues(18.dp)) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(14.dp),
        ) {
            IconHalo(color = palette.tint, size = 46.dp) {
                Icon(
                    Icons.Rounded.History,
                    contentDescription = null,
                    tint = palette.tint,
                    modifier = Modifier.size(23.dp),
                )
            }
            Column {
                Text(
                    stringResource(R.string.history_empty_title),
                    style = MaterialTheme.typography.titleMedium,
                    color = palette.textPrimary,
                )
                Text(
                    stringResource(R.string.history_empty_description),
                    style = MaterialTheme.typography.bodySmall,
                    color = palette.textSecondary,
                )
            }
        }
    }
}

@Composable
private fun historyResultTint(result: InstallRunResult): Color {
    val palette = LocalGlassPalette.current
    return when (result) {
        InstallRunResult.Running -> palette.tint
        InstallRunResult.Succeeded -> palette.tint
        InstallRunResult.Failed -> palette.danger
        InstallRunResult.Skipped -> palette.warning
    }
}

@Composable
private fun HistoryEntryCard(entry: InstallHistoryEntry, onClick: () -> Unit) {
    val palette = LocalGlassPalette.current
    val tint = historyResultTint(entry.result)
    GlassCard(
        modifier = Modifier.fillMaxWidth(),
        tint = tint,
        onClick = onClick,
        contentPadding = PaddingValues(horizontal = 14.dp, vertical = 13.dp),
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(13.dp),
        ) {
            Box(
                modifier = Modifier
                    .size(38.dp)
                    .clip(RoundedCornerShape(12.dp))
                    .background(tint.copy(alpha = if (palette.isDark) 0.24f else 0.16f)),
                contentAlignment = Alignment.Center,
            ) {
                Icon(historyResultIcon(entry.result), contentDescription = null, tint = tint, modifier = Modifier.size(20.dp))
            }
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    historyResultLabel(entry.result),
                    style = MaterialTheme.typography.titleSmall,
                    color = palette.textPrimary,
                )
                Text(
                    formatHistoryTime(entry.startedAtMillis),
                    style = MaterialTheme.typography.bodySmall,
                    color = palette.textSecondary,
                )
            }
            Icon(
                Icons.Rounded.ChevronRight,
                contentDescription = null,
                tint = palette.textSecondary.copy(alpha = 0.7f),
                modifier = Modifier.size(18.dp),
            )
        }
    }
}

@Composable
private fun HistoryDetail(
    entry: InstallHistoryEntry,
    onBack: () -> Unit,
    onDeleteRequest: () -> Unit,
) {
    val palette = LocalGlassPalette.current
    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .statusBarsPadding(),
        contentPadding = PaddingValues(start = 18.dp, end = 18.dp, top = 6.dp, bottom = 132.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        item {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(top = 18.dp, bottom = 10.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(10.dp),
            ) {
                GlassIconButton(
                    icon = Icons.AutoMirrored.Rounded.ArrowBack,
                    contentDescription = stringResource(R.string.action_back),
                    onClick = onBack,
                )
                Text(
                    stringResource(R.string.history_detail_title),
                    style = MaterialTheme.typography.headlineSmall,
                    color = palette.textPrimary,
                    modifier = Modifier.weight(1f),
                )
                GlassIconButton(
                    icon = Icons.Rounded.Delete,
                    contentDescription = stringResource(R.string.history_delete_title),
                    onClick = onDeleteRequest,
                    tint = palette.danger,
                )
            }
        }
        item { HistoryResultCard(entry) }
        item { SectionHeader(stringResource(R.string.history_log)) }
        item {
            GlassCard(
                modifier = Modifier.fillMaxWidth(),
                contentPadding = PaddingValues(16.dp),
            ) {
                Text(
                    text = entry.log.ifBlank { stringResource(R.string.history_log_empty) },
                    style = MaterialTheme.typography.bodySmall,
                    fontFamily = FontFamily.Monospace,
                    color = palette.textPrimary,
                )
            }
        }
    }
}

@Composable
private fun HistoryResultCard(entry: InstallHistoryEntry) {
    val palette = LocalGlassPalette.current
    val tint = historyResultTint(entry.result)
    GlassCard(
        modifier = Modifier.fillMaxWidth(),
        tint = tint,
        contentPadding = PaddingValues(18.dp),
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(14.dp),
        ) {
            IconHalo(color = tint, size = 52.dp) {
                Icon(historyResultIcon(entry.result), contentDescription = null, tint = tint, modifier = Modifier.size(26.dp))
            }
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    historyResultLabel(entry.result),
                    style = MaterialTheme.typography.titleLarge,
                    color = palette.textPrimary,
                )
                Text(
                    stringResource(R.string.history_started, formatHistoryTime(entry.startedAtMillis)),
                    style = MaterialTheme.typography.bodySmall,
                    color = palette.textSecondary,
                )
                entry.completedAtMillis?.let { completedAt ->
                    Text(
                        stringResource(R.string.history_completed, formatHistoryTime(completedAt)),
                        style = MaterialTheme.typography.bodySmall,
                        color = palette.textSecondary,
                    )
                }
                entry.payloadTag?.let { tag ->
                    Text(
                        stringResource(R.string.history_payload, tag),
                        style = MaterialTheme.typography.labelSmall,
                        color = palette.textSecondary,
                    )
                }
            }
        }
    }
}

@Composable
private fun historyResultLabel(result: InstallRunResult): String = stringResource(
    when (result) {
        InstallRunResult.Running -> R.string.history_running
        InstallRunResult.Succeeded -> R.string.history_succeeded
        InstallRunResult.Failed -> R.string.history_failed
        InstallRunResult.Skipped -> R.string.history_skipped
    },
)

private fun historyResultIcon(result: InstallRunResult): ImageVector = when (result) {
    InstallRunResult.Running -> Icons.Rounded.Schedule
    InstallRunResult.Succeeded -> Icons.Rounded.CheckCircle
    InstallRunResult.Failed -> Icons.Rounded.Error
    InstallRunResult.Skipped -> Icons.Rounded.Schedule
}

@Composable
private fun formatHistoryTime(timestamp: Long): String {
    val locale = LocalConfiguration.current.locales[0]
    return remember(timestamp, locale) {
        DateFormat.getDateTimeInstance(DateFormat.MEDIUM, DateFormat.MEDIUM, locale)
            .format(Date(timestamp))
    }
}

@Composable
private fun SettingsPage(
    accentColor: AccentColor,
    themeMode: AppThemeMode,
    advancedMode: Boolean,
    debugMode: Boolean,
    debugFolderLabel: String?,
    onAccentColorChanged: (AccentColor) -> Unit,
    onThemeModeChanged: (AppThemeMode) -> Unit,
    onAdvancedModeChanged: (Boolean) -> Unit,
    onDebugModeChanged: (Boolean) -> Unit,
    onDebugFolderPicked: (Uri) -> Unit,
) {
    val context = LocalContext.current
    val palette = LocalGlassPalette.current
    val uriHandler = LocalUriHandler.current
    // The tree has to stay readable across process death, so the grant is taken
    // persistable here, where the picker's result still carries the permission
    // to take. A folder that later stops being readable -- deleted, or its
    // provider gone -- is reported as unset rather than as an exception, by
    // LocalPayloadSource.folder() checking the grant is still held.
    val folderPicker = rememberLauncherForActivityResult(
        ActivityResultContracts.OpenDocumentTree(),
    ) { uri ->
        if (uri == null) return@rememberLauncherForActivityResult
        runCatching {
            context.contentResolver.takePersistableUriPermission(
                uri,
                Intent.FLAG_GRANT_READ_URI_PERMISSION,
            )
        }
        onDebugFolderPicked(uri)
    }
    var showLanguageDialog by remember { mutableStateOf(false) }
    var showColorDialog by remember { mutableStateOf(false) }
    var languageMenuTop by remember { mutableStateOf(32.dp) }
    var colorMenuTop by remember { mutableStateOf(32.dp) }
    val density = LocalDensity.current
    val currentLanguageTag = AppPreferences.languageTag(context)

    if (showLanguageDialog) {
        SideChoiceMenu(
            choices = languageOptions.map { stringResource(it.label) },
            selectedIndex = languageOptions.indexOfFirst {
                it.tag.isEmpty() && currentLanguageTag.isEmpty() ||
                    it.tag.isNotEmpty() && currentLanguageTag.startsWith(it.tag.substringBefore('-'))
            }.coerceAtLeast(0),
            topOffset = languageMenuTop,
            onSelected = { index ->
                showLanguageDialog = false
                AppPreferences.setLanguage(context, languageOptions[index].tag)
            },
            onDismiss = { showLanguageDialog = false },
        )
    }

    if (showColorDialog) {
        val colors = AccentColor.entries
        SideChoiceMenu(
            choices = colors.map { accentLabel(it) },
            selectedIndex = colors.indexOf(accentColor),
            topOffset = colorMenuTop,
            onSelected = { index ->
                showColorDialog = false
                onAccentColorChanged(colors[index])
            },
            onDismiss = { showColorDialog = false },
        )
    }

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .statusBarsPadding(),
        contentPadding = PaddingValues(start = 18.dp, end = 18.dp, top = 6.dp, bottom = 132.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp),
    ) {
        item {
            PageTitle(
                title = stringResource(R.string.settings),
                subtitle = stringResource(
                    R.string.version_format,
                    BuildConfig.VERSION_NAME,
                    BuildConfig.VERSION_CODE,
                ),
            )
        }
        item { SectionHeader(stringResource(R.string.appearance)) }
        item {
            GlassCard(contentPadding = PaddingValues(6.dp)) {
                GlassSegmentedControl(
                    options = AppThemeMode.entries.map { themeModeLabel(it) },
                    selectedIndex = AppThemeMode.entries.indexOf(themeMode),
                    onSelected = { index -> onThemeModeChanged(AppThemeMode.entries[index]) },
                )
            }
        }
        item {
            GlassCard {
                Column {
                    GlassRow(
                        modifier = Modifier.onGloballyPositioned { coordinates ->
                            colorMenuTop = with(density) { coordinates.positionInWindow().y.toDp() }
                        },
                        icon = Icons.Rounded.Palette,
                        title = stringResource(R.string.material_color),
                        subtitle = stringResource(R.string.material_color_description),
                        value = accentLabel(accentColor),
                        iconTint = palette.tint,
                        showChevron = true,
                        onClick = { showColorDialog = true },
                    )
                    GlassDivider(startIndent = 60.dp)
                    GlassRow(
                        modifier = Modifier.onGloballyPositioned { coordinates ->
                            languageMenuTop = with(density) { coordinates.positionInWindow().y.toDp() }
                        },
                        icon = Icons.Rounded.Language,
                        title = stringResource(R.string.language),
                        subtitle = stringResource(R.string.language_description),
                        value = languageLabel(currentLanguageTag),
                        iconTint = Color(0xFF34C759),
                        showChevron = true,
                        onClick = { showLanguageDialog = true },
                    )
                }
            }
        }
        item { SectionHeader(stringResource(R.string.advanced)) }
        item {
            GlassCard {
                Column {
                    GlassRow(
                        icon = Icons.Rounded.Memory,
                        title = stringResource(R.string.advanced_mode),
                        subtitle = stringResource(R.string.advanced_mode_description),
                        iconTint = Color(0xFFFF9F0A),
                        switchRole = true,
                        onClick = { onAdvancedModeChanged(!advancedMode) },
                        trailing = { GlassToggle(checked = advancedMode, onCheckedChange = null) },
                    )
                    GlassDivider(startIndent = 60.dp)
                    GlassRow(
                        icon = Icons.Rounded.BugReport,
                        title = stringResource(R.string.debug_mode),
                        subtitle = stringResource(R.string.debug_mode_description),
                        iconTint = Color(0xFFFF453A),
                        switchRole = true,
                        onClick = { onDebugModeChanged(!debugMode) },
                        trailing = { GlassToggle(checked = debugMode, onCheckedChange = null) },
                    )
                    // Only while the switch is on: the folder is what debug mode
                    // does, so offering it separately would suggest it does
                    // something on its own.
                    if (debugMode) {
                        GlassDivider(startIndent = 60.dp)
                        GlassRow(
                            icon = Icons.Rounded.Folder,
                            title = stringResource(R.string.debug_payload_folder),
                            subtitle = stringResource(
                                R.string.debug_payload_folder_description,
                                LocalPayloadSource.MANIFEST_NAME,
                            ),
                            value = debugFolderLabel ?: stringResource(R.string.debug_payload_folder_unset),
                            iconTint = Color(0xFF5E5CE6),
                            showChevron = true,
                            onClick = { folderPicker.launch(null) },
                        )
                    }
                }
            }
        }
        // This app is a fork; the licence requires the original to be credited,
        // and someone deciding whether to trust it should be able to reach the
        // project it came from without leaving the app.
        item { SectionHeader(stringResource(R.string.about)) }
        item {
            Text(
                stringResource(R.string.fork_notice),
                style = MaterialTheme.typography.bodySmall,
                color = palette.textSecondary,
                modifier = Modifier.padding(start = 14.dp, end = 14.dp, top = 4.dp),
            )
        }
    }
}

@OptIn(androidx.compose.material3.ExperimentalMaterial3Api::class)
@Composable
private fun TargetSelectionSheet(
    device: DeviceSnapshot,
    catalog: TargetCatalogUiState,
    onDismiss: () -> Unit,
    onRetry: () -> Unit,
    onNext: (TargetProfile) -> Unit,
) {
    val palette = LocalGlassPalette.current
    var showOnlyMyKernel by remember { mutableStateOf(true) }
    var selectedProfileId by remember { mutableStateOf<String?>(null) }
    val visibleProfiles = remember(catalog.profiles, showOnlyMyKernel, device) {
        if (showOnlyMyKernel) {
            catalog.profiles.filter { it.matchesKernel(device) }
        } else {
            catalog.profiles
        }
    }
    val selectedProfile = catalog.profiles.firstOrNull { it.profileId == selectedProfileId }

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        containerColor = palette.sheetFill,
        contentColor = palette.textPrimary,
        shape = RoundedCornerShape(topStart = 30.dp, topEnd = 30.dp),
        dragHandle = {
            Box(
                Modifier
                    .padding(top = 10.dp, bottom = 6.dp)
                    .size(width = 40.dp, height = 5.dp)
                    .clip(CircleShape)
                    .background(palette.textSecondary.copy(alpha = 0.35f)),
            )
        },
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 20.dp)
                .padding(bottom = 24.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                Text(
                    stringResource(R.string.select_device_title),
                    style = MaterialTheme.typography.headlineSmall,
                )
                Text(
                    stringResource(R.string.select_device_description),
                    style = MaterialTheme.typography.bodySmall,
                    color = palette.textSecondary,
                )
            }

            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .toggleable(
                        value = showOnlyMyKernel,
                        role = Role.Switch,
                        onValueChange = { enabled ->
                            showOnlyMyKernel = enabled
                            if (enabled && selectedProfile?.matchesKernel(device) == false) {
                                selectedProfileId = null
                            }
                        },
                    )
                    .padding(vertical = 4.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(10.dp),
            ) {
                Text(
                    stringResource(R.string.show_my_kernel_only),
                    style = MaterialTheme.typography.bodyLarge,
                    modifier = Modifier.weight(1f),
                )
                GlassToggle(checked = showOnlyMyKernel, onCheckedChange = null)
            }

            when {
                catalog.loading -> Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(220.dp),
                    contentAlignment = Alignment.Center,
                ) {
                    LoadingIndicator(color = palette.tint)
                }
                catalog.error != null -> Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(vertical = 28.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(14.dp),
                ) {
                    Text(catalog.error, color = palette.danger, style = MaterialTheme.typography.bodyMedium)
                    GlassButton(
                        text = stringResource(R.string.action_retry),
                        onClick = onRetry,
                        modifier = Modifier.width(200.dp),
                    )
                }
                visibleProfiles.isEmpty() -> Text(
                    stringResource(R.string.no_matching_kernels),
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(vertical = 40.dp),
                    color = palette.textSecondary,
                    style = MaterialTheme.typography.bodyMedium,
                )
                else -> LazyColumn(
                    modifier = Modifier
                        .fillMaxWidth()
                        .heightIn(max = 420.dp)
                        .selectableGroup(),
                    verticalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    items(visibleProfiles, key = TargetProfile::profileId) { profile ->
                        val selected = selectedProfileId == profile.profileId
                        val itemShape = RoundedCornerShape(18.dp)
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(itemShape)
                                .background(
                                    if (selected) {
                                        palette.tint.copy(alpha = if (palette.isDark) 0.22f else 0.14f)
                                    } else {
                                        palette.glassFill
                                    },
                                )
                                .border(
                                    1.dp,
                                    if (selected) {
                                        palette.tint.copy(alpha = 0.55f)
                                    } else {
                                        palette.hairline
                                    },
                                    itemShape,
                                )
                                .selectable(
                                    selected = selected,
                                    role = Role.RadioButton,
                                    onClick = { selectedProfileId = profile.profileId },
                                )
                                .padding(horizontal = 14.dp, vertical = 12.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(12.dp),
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(22.dp)
                                    .clip(CircleShape)
                                    .border(
                                        1.5.dp,
                                        if (selected) {
                                            palette.tint
                                        } else {
                                            palette.textSecondary.copy(alpha = 0.5f)
                                        },
                                        CircleShape,
                                    ),
                                contentAlignment = Alignment.Center,
                            ) {
                                if (selected) {
                                    Box(
                                        Modifier
                                            .size(12.dp)
                                            .clip(CircleShape)
                                            .background(palette.tint),
                                    )
                                }
                            }
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    profile.kernelRelease,
                                    style = MaterialTheme.typography.titleSmall,
                                )
                                Text(
                                    "${profile.manufacturer} ${profile.model} · ${profile.buildDisplay}",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = palette.textSecondary,
                                )
                                Text(
                                    profile.profileId,
                                    style = MaterialTheme.typography.labelSmall,
                                    color = palette.textSecondary.copy(alpha = 0.8f),
                                )
                            }
                        }
                    }
                }
            }

            GlassDivider()
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp),
            ) {
                GlassButton(
                    text = stringResource(R.string.action_cancel),
                    onClick = onDismiss,
                    modifier = Modifier.weight(1f),
                    prominent = false,
                )
                GlassButton(
                    text = stringResource(R.string.action_next),
                    onClick = { selectedProfile?.let(onNext) },
                    modifier = Modifier.weight(1f),
                    enabled = selectedProfile != null,
                )
            }
        }
    }
}

@Composable
private fun SideChoiceMenu(
    choices: List<String>,
    selectedIndex: Int,
    topOffset: Dp,
    onSelected: (Int) -> Unit,
    onDismiss: () -> Unit,
) {
    val palette = LocalGlassPalette.current
    var visible by remember { mutableStateOf(false) }
    var closing by remember { mutableStateOf(false) }
    val coroutineScope = rememberCoroutineScope()

    fun closeMenu(afterAnimation: () -> Unit) {
        if (closing) return
        closing = true
        visible = false
        coroutineScope.launch {
            delay(MENU_EXIT_WAIT_MILLIS)
            afterAnimation()
        }
    }

    LaunchedEffect(Unit) {
        visible = true
    }

    Popup(
        onDismissRequest = { closeMenu(onDismiss) },
        properties = PopupProperties(
            focusable = true,
            dismissOnBackPress = true,
            dismissOnClickOutside = false,
            clippingEnabled = false,
        ),
    ) {
        BoxWithConstraints(modifier = Modifier.fillMaxSize()) {
            val estimatedHeight = 16.dp + 52.dp * choices.size
            val constrainedTop = minOf(
                topOffset,
                maxHeight - estimatedHeight - 24.dp,
            ).coerceAtLeast(16.dp)
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .clickable(
                        interactionSource = remember { MutableInteractionSource() },
                        indication = null,
                        onClick = { closeMenu(onDismiss) },
                    ),
            )
            AnimatedVisibility(
                visible = visible,
                modifier = Modifier
                    .align(Alignment.TopEnd)
                    .padding(top = constrainedTop, end = 18.dp),
                enter = scaleIn(
                    animationSpec = keyframes {
                        durationMillis = 200
                        1.025f at 95
                        0.995f at 155
                    },
                    initialScale = 0.94f,
                    transformOrigin = TransformOrigin(1f, 0f),
                ),
                exit = scaleOut(
                    animationSpec = tween(durationMillis = MENU_EXIT_ANIMATION_MILLIS),
                    targetScale = 0.86f,
                    transformOrigin = TransformOrigin(1f, 0.5f),
                ) + fadeOut(
                    animationSpec = tween(
                        durationMillis = 160,
                        delayMillis = 20,
                    ),
                ),
            ) {
                val menuShape = RoundedCornerShape(24.dp)
                LazyColumn(
                    modifier = Modifier
                        .width(210.dp)
                        .heightIn(max = 620.dp)
                        .clip(menuShape)
                        .background(palette.dialogFill)
                        .border(
                            1.dp,
                            Brush.verticalGradient(
                                listOf(palette.glassEdgeTop, palette.glassEdgeBottom),
                            ),
                            menuShape,
                        )
                        .clickable(
                            interactionSource = remember { MutableInteractionSource() },
                            indication = null,
                            onClick = {},
                        ),
                    contentPadding = PaddingValues(7.dp),
                    verticalArrangement = Arrangement.spacedBy(2.dp),
                ) {
                    itemsIndexed(choices) { index, choice ->
                        val selected = index == selectedIndex
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(RoundedCornerShape(18.dp))
                                .background(
                                    if (selected) {
                                        palette.tint.copy(alpha = if (palette.isDark) 0.24f else 0.14f)
                                    } else {
                                        Color.Transparent
                                    },
                                )
                                .clickable { closeMenu { onSelected(index) } }
                                .padding(horizontal = 14.dp, vertical = 13.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                        ) {
                            Text(
                                text = choice,
                                modifier = Modifier.weight(1f),
                                style = MaterialTheme.typography.bodyMedium,
                                color = if (selected) palette.tint else palette.textPrimary,
                                maxLines = 1,
                            )
                            if (selected) {
                                Icon(
                                    Icons.Rounded.Check,
                                    contentDescription = null,
                                    tint = palette.tint,
                                    modifier = Modifier.size(17.dp),
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}

private const val MENU_EXIT_ANIMATION_MILLIS = 180
private const val MENU_EXIT_WAIT_MILLIS = 200L
@Composable
private fun languageLabel(tag: String): String = when {
    tag.startsWith("tr") -> stringResource(R.string.language_turkish)
    tag.startsWith("ko") -> stringResource(R.string.language_korean)
    tag.startsWith("en") -> stringResource(R.string.language_english)
    tag.startsWith("ja") -> stringResource(R.string.language_japanese)
    tag.startsWith("zh") -> stringResource(R.string.language_chinese)
    else -> stringResource(R.string.language_system)
}

@Composable
private fun accentLabel(color: AccentColor): String = when (color) {
    AccentColor.Dynamic -> stringResource(R.string.color_dynamic)
    AccentColor.Blue -> stringResource(R.string.color_blue)
    AccentColor.Violet -> stringResource(R.string.color_violet)
    AccentColor.Green -> stringResource(R.string.color_green)
    AccentColor.Orange -> stringResource(R.string.color_orange)
}

@Composable
private fun themeModeLabel(themeMode: AppThemeMode): String = when (themeMode) {
    AppThemeMode.System -> stringResource(R.string.theme_system)
    AppThemeMode.Light -> stringResource(R.string.theme_light)
    AppThemeMode.Dark -> stringResource(R.string.theme_dark)
}
