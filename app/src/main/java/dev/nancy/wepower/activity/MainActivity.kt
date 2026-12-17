package dev.nancy.wepower.activity

import android.content.ComponentName
import android.content.Intent
import android.os.Build
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.result.ActivityResultLauncher
import androidx.annotation.StringRes
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.CenterAlignedTopAppBar
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.input.nestedscroll.nestedScroll
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.core.content.edit
import androidx.core.net.toUri
import com.composables.icons.materialsymbols.MaterialSymbols
import com.composables.icons.materialsymbols.outlined.Build_circle
import com.composables.icons.materialsymbols.outlined.Chevron_right
import com.composables.icons.materialsymbols.outlined.Delete_forever
import com.composables.icons.materialsymbols.outlined.Info
import com.composables.icons.materialsymbols.outlined.Open_in_new
import com.composables.icons.materialsymbols.outlined.Settings
import com.composables.icons.materialsymbols.outlined.Shield
import com.composables.icons.materialsymbols.outlined.Style
import com.composables.icons.materialsymbols.outlined.Tune
import com.composables.icons.materialsymbols.outlinedfilled.Check_circle
import com.composables.icons.materialsymbols.outlinedfilled.More_vert
import com.composables.icons.materialsymbols.outlinedfilled.Warning
import com.topjohnwu.superuser.Shell
import dev.nancy.wepower.BuildConfig
import dev.nancy.wepower.R
import dev.nancy.wepower.constants.PackageNames
import dev.nancy.wepower.i18n.LocaleResourceMode
import dev.nancy.wepower.i18n.LocalWePowerLocalizedContext
import dev.nancy.wepower.i18n.LocalizedContextFactory
import dev.nancy.wepower.i18n.WePowerLocaleController
import dev.nancy.wepower.ui.content.Button
import dev.nancy.wepower.ui.content.DefaultColumn
import dev.nancy.wepower.ui.content.IconButton
import dev.nancy.wepower.ui.content.TextButton
import dev.nancy.wepower.ui.content.m3AppBarBlur
import dev.nancy.wepower.ui.content.m3AppBarColor
import dev.nancy.wepower.ui.content.m3BackdropLayer
import dev.nancy.wepower.ui.content.nuke.NukeSquircleShape
import dev.nancy.wepower.ui.content.rememberMaterial3BlurBackdrop
import dev.nancy.wepower.ui.utils.GitHubIcon
import dev.nancy.wepower.ui.utils.TelegramIcon
import dev.nancy.wepower.ui.utils.theme.ModuleAppTheme
import dev.nancy.wepower.utils.WeLogger
import dev.nancy.wepower.utils.android.androidUserId
import dev.nancy.wepower.utils.android.getEnabled
import dev.nancy.wepower.utils.android.setEnabled
import dev.nancy.wepower.utils.android.showToast
import dev.nancy.wepower.utils.formatEpoch
import dev.nancy.wepower.utils.hook_status.HookStatus
import dev.nancy.wepower.utils.openInSystem
import dev.nancy.wepower.utils.registerBshSnapshotDecompileLaunchers
import dev.nancy.wepower.utils.serialization.DefaultJson

class MainActivity : ComponentActivity() {

    private val prefs by lazy { getPreferences(MODE_PRIVATE) }

    private var isLaunchingWeChat = false

    override fun onStop() {
        super.onStop()
        if (isLaunchingWeChat) {
            isLaunchingWeChat = false
            finishAndRemoveTask()
        }
    }

    private val selectFileLauncher = registerBshSnapshotDecompileLaunchers()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()

        if (intent?.action == ManagerLaunchContract.ACTION_OPEN_LSPOSED_MANAGER) {
            handleOpenLsposedManager()
            return
        }

        if (intent?.action == TelegramDatabaseImportContract.ACTION_PICK_ROOT_STICKER_SETS) {
            if (!PackageNames.isWeChat(callingPackage.orEmpty())) {
                setResult(
                    RESULT_CANCELED,
                    Intent().putExtra(
                        TelegramDatabaseImportContract.EXTRA_ERROR,
                        localizedString(R.string.module_app_sticker_import_invalid_caller),
                    ),
                )
                finish()
                return
            }
            Shell.getShell()
            setContent {
                ModuleAppTheme {
                    RootTelegramStickerSetPickerContent(
                        discoverInstances = {
                            RootTelegramStickerSetRepository.discoverInstances(
                                this,
                                applicationInfo.uid / 100000,
                            )
                        },
                        readInstalledSets = { instance ->
                            RootTelegramStickerSetRepository.readInstalledSets(
                                this,
                                cacheDir,
                                applicationInfo.uid,
                                instance,
                            )
                        },
                        onCancel = {
                            setResult(RESULT_CANCELED)
                            finish()
                        },
                        onComplete = { stickerSets ->
                            setResult(
                                RESULT_OK,
                                Intent().putExtra(
                                    TelegramDatabaseImportContract.EXTRA_STICKER_SETS,
                                    DefaultJson.encodeToString(stickerSets),
                                ),
                            )
                            finish()
                        },
                    )
                }
            }
            return
        }

        if (BuildConfig.HAS_LIBXPOSED_ENTRY) {
            runCatching { HookStatus.init(this) }
        }

        Shell.getShell()
        setContent {
            ModuleAppTheme {
                AppContent(
                    selectFileLauncher,
                    onUrlClick = { url ->
                        url.toUri().openInSystem(this, true)
                    }
                )
            }
        }
    }

    private fun localizedString(@StringRes resourceId: Int, vararg formatArgs: Any): String =
        LocalizedContextFactory.create(
            this,
            WePowerLocaleController.resolvedLocale,
            LocaleResourceMode.ModuleApp,
        ).getString(resourceId, *formatArgs)

    private fun handleOpenLsposedManager() {
        if (!PackageNames.isWeChat(callingPackage.orEmpty())) {
            setResult(
                RESULT_CANCELED,
                Intent().putExtra(
                    ManagerLaunchContract.EXTRA_ERROR,
                    localizedString(R.string.manager_launch_invalid_caller),
                ),
            )
            finish()
            return
        }

        Shell.getShell()
        if (Shell.isAppGrantedRoot() != true) {
            showManagerLaunchError(R.string.manager_launch_root_required)
            return
        }

        setContent {
            ModuleAppTheme {
                ManagerLaunchContent(
                    title = stringResource(R.string.manager_launch_opening_title),
                    message = null,
                    showProgress = true,
                    onClose = ::finish,
                )
            }
        }

        val secretCodeAction = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
            "android.telephony.action.SECRET_CODE"
        } else {
            "android.provider.Telephony.SECRET_CODE"
        }
        Shell.cmd(
            "am start -c org.matrix.vector.manager.LAUNCH_MANAGER " +
                "com.android.shell/.BugreportWarningActivity",
        ).submit { vectorResult ->
            Shell.cmd(
                "am broadcast -a $secretCodeAction " +
                    "-d android_secret_code://5776733 android",
            ).submit { lsposedResult ->
                if (vectorResult.isSuccess || lsposedResult.isSuccess) {
                    runOnUiThread {
                        setResult(RESULT_OK)
                        finish()
                    }
                } else {
                    val details = (vectorResult.out + vectorResult.err +
                        lsposedResult.out + lsposedResult.err)
                        .joinToString("\n")
                    WeLogger.e("MainActivity", "manager launch commands failed: $details")
                    runOnUiThread {
                        showManagerLaunchError(R.string.manager_launch_failed_message)
                    }
                }
            }
        }
    }

    private fun showManagerLaunchError(@StringRes message: Int) {
        setContent {
            ModuleAppTheme {
                ManagerLaunchContent(
                    title = stringResource(R.string.manager_launch_failed_title),
                    message = stringResource(message),
                    showProgress = false,
                    onClose = ::finish,
                )
            }
        }
    }

    @Composable
    private fun ManagerLaunchContent(
        title: String,
        message: String?,
        showProgress: Boolean,
        onClose: () -> Unit,
    ) {
        Scaffold { contentPadding ->
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(contentPadding)
                    .padding(24.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.Center,
            ) {
                if (showProgress) {
                    CircularProgressIndicator()
                } else {
                    Icon(
                        imageVector = MaterialSymbols.OutlinedFilled.Warning,
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.error,
                        modifier = Modifier.size(40.dp),
                    )
                }
                Spacer(Modifier.height(16.dp))
                Text(title, style = MaterialTheme.typography.titleLarge)
                if (message != null) {
                    Spacer(Modifier.height(8.dp))
                    Text(
                        text = message,
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                    Spacer(Modifier.height(20.dp))
                    Button(onClick = onClose) {
                        Text(stringResource(R.string.dialog_close))
                    }
                }
            }
        }
    }

    private data class ActivationState(
        val isActivated: Boolean,
        val title: String,
        val desc: String,
        val color: Color
    )

    @Composable
    private fun AppContent(resultLauncher: ActivityResultLauncher<String>, onUrlClick: (String) -> Unit) {
        val localizedContext by rememberUpdatedState(LocalWePowerLocalizedContext.current)
        val scrollBehavior = TopAppBarDefaults.pinnedScrollBehavior()
        val barBackdrop = rememberMaterial3BlurBackdrop()
        val isDark = isSystemInDarkTheme()

        var showMenu by remember { mutableStateOf(false) }
        var showAboutDialog by remember { mutableStateOf(false) }
        var showConfirmDeleteTinkerDialog by remember { mutableStateOf(false) }
        var showConfirmDeleteModuleDataDialog by remember { mutableStateOf(false) }
        var showNoRootDialog by remember { mutableStateOf(false) }
        var showModifyHostPkgNameDialog by remember { mutableStateOf(false) }
        var shortcutError by remember { mutableStateOf<String?>(null) }
        var hostPkgName by remember {
            mutableStateOf(prefs.getString("host_pkg_name", PackageNames.WECHAT)!!)
        }

        var isLauncherIconEnabled by remember {
            mutableStateOf(
                ComponentName(
                    this,
                    "${PackageNames.MODULE}.activity.MainActivityAlias"
                ).getEnabled(this)
            )
        }

        val toggleLauncherIcon: () -> Unit = {
            val componentName = ComponentName(
                this@MainActivity,
                "${PackageNames.MODULE}.activity.MainActivityAlias"
            )
            val newState = !isLauncherIconEnabled
            componentName.setEnabled(this@MainActivity, newState)
            isLauncherIconEnabled = newState
        }

        val launchWeChat: () -> Unit = {
            if (!(Shell.isAppGrantedRoot() ?: false)) {
                showNoRootDialog = true
            } else {
                val userId = androidUserId
                val hostPkg = prefs.getString("host_pkg_name", PackageNames.WECHAT)!!
                Shell.cmd(
                    "am force-stop --user $userId $hostPkg",
                    "am start --user $userId -n $hostPkg/${PackageNames.WECHAT}.ui.LauncherUI"
                ).submit { result ->
                    if (result.isSuccess) {
                        finishAndRemoveTask()
                    } else {
                        shortcutError = (result.out + result.err)
                            .joinToString("\n")
                            .ifBlank {
                                localizedContext.getString(
                                    R.string.module_app_force_start_wechat_failed,
                                    hostPkg,
                                )
                            }
                    }
                }
            }
        }

        val openModuleSettings: () -> Unit = {
            val hostPkg = prefs.getString("host_pkg_name", PackageNames.WECHAT)!!
            try {
                startActivity(dev.nancy.wepower.utils.android.Intent {
                    setClassName(hostPkg, "${PackageNames.WECHAT}.ui.LauncherUI")
                    addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
                    putExtra(BuildConfig.TAG, "1")
                })
                isLaunchingWeChat = true
            } catch (e: Exception) {
                shortcutError = e.message
                    ?: localizedContext.getString(R.string.module_app_open_wechat_failed, hostPkg)
            }
        }

        @Composable
        fun rememberActivationState(): ActivationState {
            val xposedService by HookStatus.xposedService.collectAsState()
            val isHookEnabled = remember(xposedService) {
                xposedService?.scope?.contains(PackageNames.WECHAT) == true
            }
            val title = stringResource(
                if (isHookEnabled) R.string.module_app_activation_active
                else R.string.module_app_activation_inactive,
            )
            val description = if (xposedService == null) {
                stringResource(R.string.module_app_activation_xposed_not_detected)
            } else {
                stringResource(
                    R.string.module_app_activation_framework_details,
                    xposedService!!.frameworkName,
                    xposedService!!.frameworkVersion,
                    xposedService!!.frameworkVersionCode,
                    xposedService!!.apiVersion,
                )
            }
            return ActivationState(
                isActivated = isHookEnabled,
                title = title,
                desc = description,
                color = if (isHookEnabled) Color(0xFF059669) else Color(0xFFDC2626),
            )
        }

        Scaffold(
            modifier = Modifier
                .fillMaxSize()
                .nestedScroll(scrollBehavior.nestedScrollConnection),
            containerColor = MaterialTheme.colorScheme.background,
            topBar = {
                CenterAlignedTopAppBar(
                    modifier = Modifier.m3AppBarBlur(barBackdrop, blurRadius = 30f, blendAlpha = 0.78f),
                    title = {
                        Text(
                            text = BuildConfig.TAG,
                            style = MaterialTheme.typography.titleLarge,
                            fontWeight = FontWeight.SemiBold,
                            letterSpacing = (-0.3).sp,
                        )
                    },
                    colors = TopAppBarDefaults.topAppBarColors(
                        containerColor = barBackdrop.m3AppBarColor(),
                        scrolledContainerColor = barBackdrop.m3AppBarColor(),
                    ),
                    actions = {
                        IconButton(onClick = { showMenu = !showMenu }) {
                            Icon(
                                MaterialSymbols.OutlinedFilled.More_vert,
                                contentDescription = stringResource(R.string.accessibility_overflow_menu),
                            )
                        }
                        DropdownMenu(
                            expanded = showMenu,
                            onDismissRequest = { showMenu = false },
                            shape = RoundedCornerShape(18.dp),
                        ) {
                            DropdownMenuItem(
                                text = { Text(stringResource(R.string.module_app_set_host_package_title)) },
                                onClick = {
                                    showMenu = false
                                    showModifyHostPkgNameDialog = true
                                }
                            )
                            DropdownMenuItem(
                                text = { Text(stringResource(R.string.module_app_repair_loading_title)) },
                                onClick = {
                                    showMenu = false
                                    showConfirmDeleteTinkerDialog = true
                                }
                            )
                            DropdownMenuItem(
                                text = { Text(stringResource(R.string.module_app_clear_data_title)) },
                                onClick = {
                                    showMenu = false
                                    showConfirmDeleteModuleDataDialog = true
                                }
                            )
                            DropdownMenuItem(
                                text = { Text(stringResource(R.string.feature_decompile_bean_shell_snapshot_name)) },
                                onClick = {
                                    showMenu = false
                                    resultLauncher.launch("*/*")
                                }
                            )
                            DropdownMenuItem(
                                text = {
                                    Text(
                                        stringResource(
                                            if (isLauncherIconEnabled) R.string.module_app_hide_launcher_icon
                                            else R.string.module_app_show_launcher_icon,
                                        ),
                                    )
                                },
                                onClick = {
                                    showMenu = false
                                    toggleLauncherIcon()
                                }
                            )
                            DropdownMenuItem(
                                text = { Text(stringResource(R.string.module_app_about_title)) },
                                onClick = {
                                    showMenu = false
                                    showAboutDialog = true
                                }
                            )
                        }
                    },
                    scrollBehavior = scrollBehavior
                )
            }
        ) { innerPadding ->
            LazyColumn(
                modifier = Modifier
                    .fillMaxSize()
                    .m3BackdropLayer(barBackdrop),
                contentPadding = PaddingValues(
                    start = 18.dp,
                    end = 18.dp,
                    top = innerPadding.calculateTopPadding() + 10.dp,
                    bottom = innerPadding.calculateBottomPadding() + 28.dp,
                ),
                verticalArrangement = Arrangement.spacedBy(16.dp),
            ) {
                item(key = "hero") {
                    HeroHeaderCard(
                        isDark = isDark,
                        activationState = if (BuildConfig.HAS_LIBXPOSED_ENTRY) rememberActivationState() else null,
                    )
                }

                item(key = "quick_actions") {
                    GroupedSectionCard(isDark = isDark) {
                        SettingsActionRow(
                            icon = MaterialSymbols.Outlined.Open_in_new,
                            badgeColor = Color(0xFF10B981),
                            title = stringResource(R.string.module_app_open_wechat_title),
                            subtitle = stringResource(R.string.module_app_open_wechat_summary),
                            onClick = launchWeChat,
                        )
                        SectionInsetDivider(isDark = isDark)
                        SettingsActionRow(
                            icon = MaterialSymbols.Outlined.Settings,
                            badgeColor = Color(0xFF3B82F6),
                            title = stringResource(R.string.module_app_open_settings_title),
                            subtitle = stringResource(R.string.module_app_open_settings_summary),
                            onClick = openModuleSettings,
                        )
                    }
                }

                item(key = "tools") {
                    GroupedSectionCard(
                        title = stringResource(R.string.settings_general_title),
                        isDark = isDark,
                    ) {
                        SettingsActionRow(
                            icon = MaterialSymbols.Outlined.Tune,
                            badgeColor = Color(0xFF8B5CF6),
                            title = stringResource(R.string.module_app_set_host_package_title),
                            subtitle = hostPkgName,
                            onClick = { showModifyHostPkgNameDialog = true },
                        )
                        SectionInsetDivider(isDark = isDark)
                        SettingsActionRow(
                            icon = MaterialSymbols.Outlined.Build_circle,
                            badgeColor = Color(0xFFF59E0B),
                            title = stringResource(R.string.module_app_repair_loading_title),
                            onClick = { showConfirmDeleteTinkerDialog = true },
                        )
                        SectionInsetDivider(isDark = isDark)
                        SettingsActionRow(
                            icon = MaterialSymbols.Outlined.Delete_forever,
                            badgeColor = Color(0xFFEF4444),
                            title = stringResource(R.string.module_app_clear_data_title),
                            onClick = { showConfirmDeleteModuleDataDialog = true },
                        )
                        SectionInsetDivider(isDark = isDark)
                        SettingsActionRow(
                            icon = MaterialSymbols.Outlined.Style,
                            badgeColor = Color(0xFF06B6D4),
                            title = stringResource(
                                if (isLauncherIconEnabled) R.string.module_app_hide_launcher_icon
                                else R.string.module_app_show_launcher_icon,
                            ),
                            onClick = toggleLauncherIcon,
                        )
                    }
                }

                item(key = "links") {
                    GroupedSectionCard(
                        title = stringResource(R.string.module_app_about_title),
                        isDark = isDark,
                    ) {
                        SettingsActionRow(
                            icon = GitHubIcon,
                            badgeColor = if (isDark) Color(0xFF94A3B8) else Color(0xFF1F2937),
                            title = stringResource(R.string.brand_github),
                            subtitle = "Nancy804/WePower",
                            onClick = { onUrlClick("https://github.com/Nancy804/WePower") },
                        )
                        SectionInsetDivider(isDark = isDark)
                        SettingsActionRow(
                            icon = TelegramIcon,
                            badgeColor = Color(0xFF0EA5E9),
                            title = stringResource(R.string.brand_telegram),
                            subtitle = "t.me/+7j5dJ6g16B43OWVl",
                            onClick = { onUrlClick("https://t.me/+7j5dJ6g16B43OWVl") },
                        )
                        SectionInsetDivider(isDark = isDark)
                        SettingsActionRow(
                            icon = MaterialSymbols.Outlined.Info,
                            badgeColor = Color(0xFF10B981),
                            title = stringResource(R.string.module_app_about_title),
                            subtitle = stringResource(
                                R.string.module_app_version_summary,
                                BuildConfig.VERSION_NAME,
                                BuildConfig.VERSION_CODE,
                            ),
                            onClick = { showAboutDialog = true },
                        )
                    }
                }
            }

            if (showModifyHostPkgNameDialog) {
                var pkgName by remember {
                    mutableStateOf(
                        prefs.getString(
                            "host_pkg_name",
                            PackageNames.WECHAT
                        )!!
                    )
                }

                AlertDialog(
                    onDismissRequest = { showModifyHostPkgNameDialog = false },
                    shape = RoundedCornerShape(24.dp),
                    title = { Text(stringResource(R.string.module_app_set_host_package_title)) },
                    text = {
                        DefaultColumn {
                            Text(stringResource(R.string.module_app_host_package_explanation))

                            OutlinedTextField(
                                label = {
                                    Text(
                                        stringResource(
                                            R.string.module_app_host_package_label,
                                            PackageNames.WECHAT,
                                        ),
                                    )
                                },
                                value = pkgName,
                                onValueChange = { pkgName = it },
                                singleLine = true,
                                shape = RoundedCornerShape(14.dp),
                            )
                        }
                    },
                    dismissButton = {
                        TextButton(onClick = {
                            showModifyHostPkgNameDialog = false
                        }) { Text(stringResource(R.string.dialog_cancel)) }
                    },
                    confirmButton = {
                        Button(onClick = {
                            showModifyHostPkgNameDialog = false
                            hostPkgName = pkgName
                            prefs.edit {
                                putString("host_pkg_name", pkgName)
                            }
                        }) { Text(stringResource(R.string.dialog_confirm)) }
                    })
            }

            if (showConfirmDeleteTinkerDialog) {
                val paths = remember {
                    @Suppress("SdCardPath")
                    listOf(
                        "/data/data/${PackageNames.WECHAT}/tinker",
                        "/data/data/${PackageNames.WECHAT}/tinker_server",
                        "/data/data/${PackageNames.WECHAT}/tinker_temp",
                        "/data/user/0/${PackageNames.WECHAT}/tinker",
                        "/data/user/0/${PackageNames.WECHAT}/tinker_server",
                        "/data/user/0/${PackageNames.WECHAT}/tinker_temp",
                        "/data/user/999/${PackageNames.WECHAT}/tinker",
                        "/data/user/999/${PackageNames.WECHAT}/tinker_server",
                        "/data/user/999/${PackageNames.WECHAT}/tinker_temp"
                    )
                }

                AlertDialog(
                    onDismissRequest = { showConfirmDeleteTinkerDialog = false },
                    shape = RoundedCornerShape(24.dp),
                    title = { Text(stringResource(R.string.module_app_repair_loading_title)) },
                    text = {
                        Text(
                            stringResource(
                                R.string.module_app_repair_loading_message,
                                paths.joinToString("\n") { "- $it" },
                            ),
                        )
                    },
                    dismissButton = {
                        TextButton(onClick = {
                            showConfirmDeleteTinkerDialog = false
                        }) { Text(stringResource(R.string.dialog_cancel)) }
                    },
                    confirmButton = {
                        Button(onClick = {
                            showConfirmDeleteTinkerDialog = false
                            if (!(Shell.isAppGrantedRoot() ?: false)) {
                                showNoRootDialog = true
                            } else {
                                paths.forEach { path ->
                                    ProcessBuilder(
                                        "su", "-mm", "-c",
                                        "if [ -d '$path' ]; then " +
                                                "find '$path' -mindepth 1 -exec rm -rf {} + ; " +
                                                "chmod -R 000 '$path' ; " +
                                                "fi"
                                    )
                                        .redirectErrorStream(true)
                                        .start()
                                }
                                showToast(
                                    this@MainActivity,
                                    localizedContext.getString(R.string.module_app_repair_loading_success),
                                )
                            }
                        }) { Text(stringResource(R.string.dialog_confirm)) }
                    })
            }

            if (showConfirmDeleteModuleDataDialog) {
                val paths = remember {
                    @Suppress("SdCardPath")
                    listOf(
                        "/data/data/${PackageNames.WECHAT}/files/mmkv/wepower_prefs",
                        "/data/data/${PackageNames.WECHAT}/files/mmkv/wepower_prefs.crc",
                    )
                }

                AlertDialog(
                    onDismissRequest = { showConfirmDeleteModuleDataDialog = false },
                    shape = RoundedCornerShape(24.dp),
                    title = { Text(stringResource(R.string.module_app_clear_data_title)) },
                    text = {
                        Text(
                            stringResource(
                                R.string.module_app_clear_data_message,
                                paths.joinToString("\n") { "- $it" },
                            ),
                        )
                    },
                    dismissButton = {
                        TextButton(onClick = {
                            showConfirmDeleteModuleDataDialog = false
                        }) { Text(stringResource(R.string.dialog_cancel)) }
                    },
                    confirmButton = {
                        Button(onClick = {
                            showConfirmDeleteModuleDataDialog = false
                            if (!(Shell.isAppGrantedRoot() ?: false)) {
                                showNoRootDialog = true
                            } else {
                                // if using Shell.cmd or su -c without -mm, the view of /data/user/0 is restricted
                                paths.forEach { path ->
                                    ProcessBuilder("su", "-mm", "-c", "rm -rf $path")
                                        .redirectErrorStream(true)
                                        .start()
                                }
                                showToast(
                                    this@MainActivity,
                                    localizedContext.getString(R.string.module_app_clear_data_success),
                                )
                            }
                        }) { Text(stringResource(R.string.dialog_confirm)) }
                    })
            }

            if (showNoRootDialog) {
                AlertDialog(
                    onDismissRequest = { showNoRootDialog = false },
                    shape = RoundedCornerShape(24.dp),
                    title = { Text(stringResource(R.string.module_app_root_required_title)) },
                    text = { Text(stringResource(R.string.module_app_root_required_message)) },
                    confirmButton = {
                        Button(onClick = {
                            showNoRootDialog = false
                        }) { Text(stringResource(R.string.dialog_confirm)) }
                    })
            }

            shortcutError?.let { error ->
                AlertDialog(
                    onDismissRequest = { shortcutError = null },
                    shape = RoundedCornerShape(24.dp),
                    title = { Text(stringResource(R.string.module_app_operation_failed_title)) },
                    text = { Text(error) },
                    confirmButton = {
                        Button(onClick = {
                            shortcutError = null
                        }) { Text(stringResource(R.string.dialog_confirm)) }
                    })
            }

            if (showAboutDialog) {
                AlertDialog(
                    onDismissRequest = { showAboutDialog = false },
                    shape = RoundedCornerShape(24.dp),
                    title = { Text(text = stringResource(R.string.module_app_about_title)) },
                    text = {
                        Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                            Text(stringResource(R.string.module_app_about_description, BuildConfig.TAG))
                            Spacer(modifier = Modifier.height(4.dp))
                            Text(stringResource(R.string.module_app_about_version, BuildConfig.VERSION_NAME))
                            Text(stringResource(R.string.module_app_about_version_code, BuildConfig.VERSION_CODE))
                            Text(stringResource(R.string.module_app_about_authors))
                        }
                    },
                    confirmButton = {
                        TextButton(onClick = { showAboutDialog = false }) {
                            Text(stringResource(R.string.dialog_confirm))
                        }
                    },
                )
            }
        }
    }

    @Composable
    private fun HeroHeaderCard(
        isDark: Boolean,
        activationState: ActivationState?,
    ) {
        val gradientColors = when {
            activationState != null && !activationState.isActivated -> if (isDark) {
                listOf(Color(0xFF451A1E), Color(0xFF281218))
            } else {
                listOf(Color(0xFFEF4444), Color(0xFFDC2626))
            }

            isDark -> listOf(Color(0xFF0A3D31), Color(0xFF0E2936))
            else -> listOf(Color(0xFF059669), Color(0xFF0D9488))
        }
        val heroShape = RoundedCornerShape(26.dp)
        val badgeIcon = when {
            activationState == null -> MaterialSymbols.Outlined.Shield
            activationState.isActivated -> MaterialSymbols.OutlinedFilled.Check_circle
            else -> MaterialSymbols.OutlinedFilled.Warning
        }
        val statusPill = when {
            activationState == null -> "Zygisk"
            activationState.isActivated -> activationState.title
            else -> activationState.title
        }

        Surface(
            modifier = Modifier.fillMaxWidth(),
            shape = heroShape,
            color = Color.Transparent,
            border = BorderStroke(
                width = 0.75.dp,
                color = Color.White.copy(alpha = if (isDark) 0.12f else 0.24f),
            ),
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(Brush.linearGradient(gradientColors))
                    .padding(20.dp),
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Box(
                        modifier = Modifier
                            .size(48.dp)
                            .clip(NukeSquircleShape(15.dp))
                            .background(Color.White.copy(alpha = 0.18f)),
                        contentAlignment = Alignment.Center,
                    ) {
                        Icon(
                            imageVector = badgeIcon,
                            contentDescription = null,
                            tint = Color.White,
                            modifier = Modifier.size(26.dp),
                        )
                    }
                    Spacer(modifier = Modifier.width(14.dp))
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = BuildConfig.TAG,
                            color = Color.White,
                            fontSize = 21.sp,
                            fontWeight = FontWeight.Bold,
                            letterSpacing = (-0.4).sp,
                        )
                        Spacer(modifier = Modifier.height(2.dp))
                        Text(
                            text = activationState?.desc ?: stringResource(
                                R.string.module_app_version_summary,
                                BuildConfig.VERSION_NAME,
                                BuildConfig.VERSION_CODE,
                            ),
                            color = Color.White.copy(alpha = 0.82f),
                            style = MaterialTheme.typography.bodySmall,
                            maxLines = 2,
                            overflow = TextOverflow.Ellipsis,
                        )
                    }
                    Spacer(modifier = Modifier.width(10.dp))
                    Box(
                        modifier = Modifier
                            .clip(CircleShape)
                            .background(Color.White.copy(alpha = 0.2f))
                            .padding(horizontal = 11.dp, vertical = 5.dp),
                    ) {
                        Text(
                            text = statusPill,
                            color = Color.White,
                            fontSize = 11.sp,
                            fontWeight = FontWeight.SemiBold,
                            maxLines = 1,
                        )
                    }
                }

                Spacer(modifier = Modifier.height(16.dp))

                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(16.dp))
                        .background(Color.Black.copy(alpha = if (isDark) 0.26f else 0.14f))
                        .padding(horizontal = 14.dp, vertical = 11.dp),
                    horizontalArrangement = Arrangement.spacedBy(12.dp),
                ) {
                    HeroMetricItem(
                        label = stringResource(R.string.module_app_build_commit_hash_label),
                        value = BuildConfig.COMMIT_HASH,
                        monospace = true,
                        modifier = Modifier.weight(0.85f),
                    )
                    HeroMetricItem(
                        label = stringResource(R.string.module_app_build_commit_time_label),
                        value = formatEpoch(BuildConfig.BUILD_TIMESTAMP, true),
                        monospace = false,
                        modifier = Modifier.weight(1.35f),
                    )
                }
            }
        }
    }

    @Composable
    private fun HeroMetricItem(
        label: String,
        value: String,
        monospace: Boolean,
        modifier: Modifier = Modifier,
    ) {
        Column(modifier = modifier) {
            Text(
                text = label,
                color = Color.White.copy(alpha = 0.68f),
                fontSize = 11.sp,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
            Spacer(modifier = Modifier.height(2.dp))
            Text(
                text = value,
                color = Color.White,
                fontSize = 13.sp,
                fontWeight = FontWeight.Medium,
                fontFamily = if (monospace) FontFamily.Monospace else FontFamily.Default,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
        }
    }

    @Composable
    private fun GroupedSectionCard(
        title: String? = null,
        isDark: Boolean,
        content: @Composable ColumnScope.() -> Unit,
    ) {
        Column(modifier = Modifier.fillMaxWidth()) {
            if (title != null) {
                Text(
                    text = title,
                    modifier = Modifier.padding(start = 10.dp, bottom = 8.dp),
                    style = MaterialTheme.typography.labelLarge,
                    fontWeight = FontWeight.SemiBold,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }
            Surface(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(22.dp),
                color = MaterialTheme.colorScheme.surfaceBright,
                border = BorderStroke(
                    width = 0.5.dp,
                    color = if (isDark) Color.White.copy(alpha = 0.07f) else Color.Black.copy(alpha = 0.06f),
                ),
            ) {
                Column(
                    modifier = Modifier.fillMaxWidth(),
                    content = content,
                )
            }
        }
    }

    @Composable
    private fun SectionInsetDivider(isDark: Boolean) {
        HorizontalDivider(
            modifier = Modifier.padding(start = 68.dp, end = 16.dp),
            thickness = 0.5.dp,
            color = if (isDark) Color.White.copy(alpha = 0.08f) else Color.Black.copy(alpha = 0.07f),
        )
    }

    @Composable
    private fun SettingsActionRow(
        icon: ImageVector,
        badgeColor: Color,
        title: String,
        subtitle: String? = null,
        onClick: () -> Unit,
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .clickable(onClick = onClick)
                .padding(horizontal = 16.dp, vertical = 14.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Box(
                modifier = Modifier
                    .size(38.dp)
                    .clip(NukeSquircleShape(11.dp))
                    .background(badgeColor.copy(alpha = 0.14f)),
                contentAlignment = Alignment.Center,
            ) {
                Icon(
                    imageVector = icon,
                    contentDescription = null,
                    modifier = Modifier.size(20.dp),
                    tint = badgeColor,
                )
            }
            Spacer(modifier = Modifier.width(14.dp))
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = title,
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Medium,
                    color = MaterialTheme.colorScheme.onSurface,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
                if (!subtitle.isNullOrBlank()) {
                    Spacer(modifier = Modifier.height(2.dp))
                    Text(
                        text = subtitle,
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                    )
                }
            }
            Spacer(modifier = Modifier.width(8.dp))
            Icon(
                imageVector = MaterialSymbols.Outlined.Chevron_right,
                contentDescription = null,
                modifier = Modifier.size(20.dp),
                tint = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.65f),
            )
        }
    }
}
