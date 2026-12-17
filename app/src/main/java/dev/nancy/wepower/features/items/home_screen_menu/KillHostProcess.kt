package dev.nancy.wepower.features.items.home_screen_menu

import dev.nancy.wepower.R
import dev.nancy.wepower.features.api.ui.WeHomeScreenPopupMenuApi
import dev.nancy.wepower.features.core.FeatureCategoryIds
import dev.nancy.wepower.features.core.SwitchFeature
import dev.nancy.wepower.ui.utils.CancelIcon
import dev.nancy.wepower.utils.HookParam
import dev.nancy.wepower.utils.killHost

object KillHostProcess : SwitchFeature(), WeHomeScreenPopupMenuApi.IMenuItemsProvider {

    override val technicalId = "强行停止"
    override val nameRes = R.string.feature_kill_host_process_name
    override val categoryIds = listOf(FeatureCategoryIds.HOME_SCREEN_MENU)
    override val descriptionRes = R.string.feature_kill_host_process_description

    override fun onEnable() {
        WeHomeScreenPopupMenuApi.addProvider(this)
    }

    override fun onDisable() {
        WeHomeScreenPopupMenuApi.removeProvider(this)
    }

    override fun getMenuItems(param: HookParam): List<WeHomeScreenPopupMenuApi.MenuItem> {
        return listOf(
            WeHomeScreenPopupMenuApi.MenuItem(
                777015, localizedHomeMenuString(R.string.home_menu_force_stop), CancelIcon
            ) {
                killHost()
            }
        )
    }
}
