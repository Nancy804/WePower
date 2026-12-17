package dev.nancy.wepower.features.items.debug

import android.content.Context
import androidx.annotation.StringRes
import dev.nancy.wepower.i18n.LocaleResourceMode
import dev.nancy.wepower.i18n.LocalizedContextFactory
import dev.nancy.wepower.i18n.WePowerLocaleController
import dev.nancy.wepower.utils.HostInfo

fun localizedDebugString(@StringRes id: Int, vararg args: Any): String =
    HostInfo.application.debugLocalizedContext().getString(id, *args)

fun Context.localizedDebugString(@StringRes id: Int, vararg args: Any): String =
    debugLocalizedContext().getString(id, *args)

private fun Context.debugLocalizedContext(): Context = LocalizedContextFactory.create(
    this,
    WePowerLocaleController.resolvedLocale,
    LocaleResourceMode.InjectedHost,
)
