package dev.nancy.wepower.loader.startup

import dev.nancy.wepower.loader.abc.IHookBridge
import dev.nancy.wepower.loader.abc.ILoaderService

object StartupInfo {

    lateinit var modulePath: String
    lateinit var loaderService: ILoaderService
    var hookBridge: IHookBridge? = null
}
