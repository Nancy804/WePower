package dev.nancy.wepower.activity.settings

import android.os.Build
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalUriHandler
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.composables.icons.materialsymbols.MaterialSymbols
import com.composables.icons.materialsymbols.outlined.Article
import com.composables.icons.materialsymbols.outlined.Chat
import com.composables.icons.materialsymbols.outlined.Check_circle
import com.composables.icons.materialsymbols.outlined.Chevron_right
import com.composables.icons.materialsymbols.outlined.Code
import com.composables.icons.materialsymbols.outlined.Extension
import com.composables.icons.materialsymbols.outlined.Info
import com.composables.icons.materialsymbols.outlined.Shield
import com.composables.icons.materialsymbols.outlined.Update
import dev.nancy.wepower.BuildConfig
import dev.nancy.wepower.R
import dev.nancy.wepower.activity.openLsposedManager
import dev.nancy.wepower.activity.openRootManager
import dev.nancy.wepower.loader.entry.zygisk.ZygiskLoaderService
import dev.nancy.wepower.loader.startup.StartupInfo
import dev.nancy.wepower.ui.content.m3.BaseWidget
import dev.nancy.wepower.ui.content.m3.SegmentedColumn
import dev.nancy.wepower.ui.content.nuke.NukeSquircleShape
import dev.nancy.wepower.ui.utils.theme.ThemeSettings
import dev.nancy.wepower.utils.HostInfo
import dev.nancy.wepower.utils.formatEpoch


// ---------------------------------------------------------------------------
//  Page 0 — Home
// ---------------------------------------------------------------------------

@Composable
fun HomePager() {
    M3ListScaffold(title = stringResource(R.string.app_name)) {
        item {
            Column(
                modifier = Modifier.padding(top = 12.dp),
            ) {
                StatusCard()
                Spacer(Modifier.height(8.dp))
                DeviceInformation()
                LearnMore()
                Spacer(Modifier.height(CONTENT_BOTTOM_INSET))
            }
        }
    }
}

@Composable
private fun StatusCard() {
    val context = LocalContext.current
    val activity = LocalComponentActivity.current
    val isDark = ThemeSettings.themeMode.resolve()
    var showNoRootManager by remember { mutableStateOf(false) }
    val statusTitle = stringResource(R.string.home_module_activated)
    val hookBridgeName = StartupInfo.hookBridge?.hookBridgeName
        ?: stringResource(R.string.common_not_provided)
    val gradientColors = if (isDark) {
        listOf(Color(0xFF0A3D31), Color(0xFF0E2936))
    } else {
        listOf(Color(0xFF059669), Color(0xFF0D9488))
    }

    Surface(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp),
        color = Color.Transparent,
        shape = RoundedCornerShape(24.dp),
        border = BorderStroke(
            width = 0.75.dp,
            color = Color.White.copy(alpha = if (isDark) 0.12f else 0.24f),
        ),
        onClick = {
            if (StartupInfo.loaderService is ZygiskLoaderService) {
                showNoRootManager = !openRootManager(context)
            } else {
                openLsposedManager(activity)
            }
        },
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .background(Brush.linearGradient(gradientColors))
                .padding(horizontal = 18.dp, vertical = 18.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(14.dp),
        ) {
            Box(
                modifier = Modifier
                    .size(46.dp)
                    .clip(NukeSquircleShape(14.dp))
                    .background(Color.White.copy(alpha = 0.18f)),
                contentAlignment = Alignment.Center,
            ) {
                Icon(
                    imageVector = MaterialSymbols.Outlined.Check_circle,
                    contentDescription = statusTitle,
                    tint = Color.White,
                    modifier = Modifier.size(26.dp),
                )
            }
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = statusTitle,
                    color = Color.White,
                    fontSize = 18.sp,
                    fontWeight = FontWeight.Bold,
                    letterSpacing = (-0.2).sp,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
                Spacer(Modifier.height(3.dp))
                Text(
                    text = "${BuildConfig.VERSION_NAME} (${BuildConfig.VERSION_CODE})",
                    color = Color.White.copy(alpha = 0.82f),
                    style = MaterialTheme.typography.bodySmall,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
            }
            StatusTag(
                label = hookBridgeName,
                backgroundColor = Color.White.copy(alpha = 0.2f),
                contentColor = Color.White,
            )
        }
    }

    if (showNoRootManager) {
        AlertDialog(
            onDismissRequest = { showNoRootManager = false },
            shape = RoundedCornerShape(24.dp),
            title = { Text(stringResource(R.string.manager_launch_failed_title)) },
            text = { Text(stringResource(R.string.manager_launch_no_root_manager)) },
            confirmButton = {
                TextButton(onClick = { showNoRootManager = false }) {
                    Text(stringResource(R.string.dialog_confirm))
                }
            },
        )
    }
}

@Composable
private fun StatusTag(label: String, backgroundColor: Color, contentColor: Color) {
    Box(
        modifier = Modifier
            .clip(CircleShape)
            .background(color = backgroundColor)
            .padding(horizontal = 10.dp, vertical = 5.dp),
    ) {
        Text(
            text = label,
            fontSize = 11.sp,
            fontWeight = FontWeight.SemiBold,
            color = contentColor,
            maxLines = 1,
        )
    }
}

@Composable
private fun DeviceInformation() {
    val loaderName = StartupInfo.loaderService.loaderName
    SegmentedColumn(title = stringResource(R.string.home_device_info_title)) {
        item {
            BaseWidget(
                icon = MaterialSymbols.Outlined.Chat,
                iconColor = Color(0xFF10B981),
                title = stringResource(R.string.home_wechat_version),
                trailingContent = {
                    InfoTrailingValue(
                        stringResource(R.string.home_version_value, HostInfo.versionName, HostInfo.versionCode)
                    )
                },
            )
        }
        item {
            BaseWidget(
                icon = MaterialSymbols.Outlined.Extension,
                iconColor = Color(0xFF3B82F6),
                title = stringResource(R.string.home_module_version),
                trailingContent = {
                    InfoTrailingValue(
                        stringResource(R.string.home_version_value, BuildConfig.VERSION_NAME, BuildConfig.VERSION_CODE)
                    )
                },
            )
        }
        item {
            BaseWidget(
                icon = MaterialSymbols.Outlined.Update,
                iconColor = Color(0xFFF59E0B),
                title = stringResource(R.string.home_build_time),
                description = formatEpoch(BuildConfig.BUILD_TIMESTAMP, true),
            )
        }
        item {
            BaseWidget(
                icon = MaterialSymbols.Outlined.Info,
                iconColor = Color(0xFF8B5CF6),
                title = stringResource(R.string.home_device_model),
                trailingContent = {
                    InfoTrailingValue(
                        stringResource(R.string.home_device_model_value, Build.MANUFACTURER, Build.MODEL)
                    )
                },
            )
        }
        item {
            BaseWidget(
                icon = MaterialSymbols.Outlined.Code,
                iconColor = Color(0xFF06B6D4),
                title = stringResource(R.string.home_android_version),
                trailingContent = {
                    InfoTrailingValue(
                        stringResource(R.string.home_android_version_value, Build.VERSION.RELEASE, Build.VERSION.SDK_INT)
                    )
                },
            )
        }
        item {
            BaseWidget(
                icon = MaterialSymbols.Outlined.Shield,
                iconColor = Color(0xFFEC4899),
                title = stringResource(R.string.home_loading_environment),
                description = stringResource(
                    R.string.home_loading_environment_value,
                    loaderName,
                    StartupInfo.hookBridge?.hookBridgeName ?: stringResource(R.string.common_not_provided),
                ),
            )
        }
    }
}

@Composable
private fun InfoTrailingValue(value: String) {
    Text(
        text = value,
        style = MaterialTheme.typography.bodySmall,
        fontWeight = FontWeight.Medium,
        color = MaterialTheme.colorScheme.onSurfaceVariant,
        textAlign = TextAlign.End,
        maxLines = 1,
        overflow = TextOverflow.Ellipsis,
    )
}

@Composable
private fun LearnMore() {
    val uriHandler = LocalUriHandler.current
    SegmentedColumn(title = stringResource(R.string.home_learn_more_title)) {
        item {
            BaseWidget(
                icon = MaterialSymbols.Outlined.Article,
                iconColor = Color(0xFF0EA5E9),
                title = stringResource(R.string.home_learn_more_item_title),
                description = stringResource(R.string.home_learn_more_item_summary),
                onClick = { uriHandler.openUri("https://docs.wepower.ujhhgtg.dev") },
                trailingContent = {
                    Icon(
                        imageVector = MaterialSymbols.Outlined.Chevron_right,
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                },
            )
        }
    }
}
