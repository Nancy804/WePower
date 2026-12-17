package dev.nancy.wepower.features.items.home_screen_menu

import androidx.annotation.StringRes
import dev.nancy.wepower.i18n.LocaleResourceMode
import dev.nancy.wepower.i18n.LocalizedContextFactory
import dev.nancy.wepower.i18n.WePowerLocaleController
import dev.nancy.wepower.utils.HostInfo

fun localizedHomeMenuString(@StringRes id: Int, vararg formatArgs: Any): String =
    LocalizedContextFactory.create(
        HostInfo.application,
        WePowerLocaleController.resolvedLocale,
        LocaleResourceMode.InjectedHost,
    ).getString(id, *formatArgs)
