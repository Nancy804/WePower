package dev.nancy.wepower.features.items.contacts

import android.app.Activity
import dev.nancy.wepower.R
import dev.nancy.wepower.features.api.ui.WeContactHeaderApi
import dev.nancy.wepower.features.core.FeatureCategoryIds
import dev.nancy.wepower.features.core.SwitchFeature
import dev.nancy.wepower.utils.android.currentWxId

object ShowWxIdInContactDetails : SwitchFeature(), WeContactHeaderApi.Provider {

    override val technicalId = "显示微信 ID"
    override val nameRes = R.string.feature_show_wx_id_in_contact_details_name
    override val categoryIds = listOf(FeatureCategoryIds.CONTACTS_GROUPS, FeatureCategoryIds.CONTACT_DETAILS)
    override val descriptionRes = R.string.feature_show_wx_id_in_contact_details_description

    override fun getHeaderText(activity: Activity): String = activity.localizedContactsString(
        R.string.contacts_wechat_id_value,
        activity.currentWxId ?: activity.localizedContactsString(R.string.contacts_get_failed),
    )

    override fun onEnable() = WeContactHeaderApi.addProvider(this)

    override fun onDisable() = WeContactHeaderApi.removeProvider(this)
}
