package dev.nancy.wepower.loader.startup

import android.content.Context
import com.tencent.mm.boot.BuildConfig
import dev.nancy.wepower.constants.PackageNames
import dev.nancy.wepower.constants.Preferences
import dev.nancy.wepower.dexkit.cache.DexCacheManager
import dev.nancy.wepower.features.core.FeaturesLoader
import dev.nancy.wepower.i18n.WePowerLocaleController
import dev.nancy.wepower.loader.utils.ActivityProxy
import dev.nancy.wepower.loader.utils.ParcelableFixer
import dev.nancy.wepower.loader.utils.ResourcesInjector
import dev.nancy.wepower.utils.HostInfo
import dev.nancy.wepower.utils.RuntimeConfig
import dev.nancy.wepower.utils.TargetProcesses
import dev.nancy.wepower.utils.WeLogger

object WeLauncher {

    fun init(context: Context) {
        WeLogger.d(TAG, "loading in process name=${TargetProcesses.currentName}, type=${TargetProcesses.currentType}")

        ParcelableFixer.init()

        DexCacheManager.init(
            if (!Preferences.resetDexCacheOnHotUpdate) "${HostInfo.versionName}${HostInfo.versionCode}"
            else "${BuildConfig.VERSION_NAME}${BuildConfig.VERSION_CODE}${BuildConfig.CLIENT_VERSION_ARM64}"
        )

        val appContext = context.applicationContext ?: context
        ResourcesInjector.injectModuleRes(appContext.resources)
        WePowerLocaleController.initializeInjectedHost(HostInfo.application)

        if (TargetProcesses.isInMain) {
            ActivityProxy.init(appContext)

            val prefs =
                context.getSharedPreferences("${PackageNames.WECHAT}_preferences", Context.MODE_PRIVATE)
            RuntimeConfig.mmPrefs = prefs
        }

        runCatching {
            FeaturesLoader.loadFeatures()
        }.onFailure { WeLogger.e(TAG, "failed to load features", it) }
    }

    private const val TAG = "WeLauncher"
}
