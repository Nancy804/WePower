package dev.nancy.wepower.application

import android.app.Application
import dev.nancy.wepower.i18n.WePowerLocaleController
import dev.nancy.wepower.utils.HostInfo

class ModuleApplication : Application() {

    override fun onCreate() {
        super.onCreate()
        HostInfo.init(this)
        WePowerLocaleController.initializeModuleProcess(this)
    }
}
