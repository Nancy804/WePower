package dev.nancy.wepower.i18n

import dev.nancy.wepower.R
import org.junit.jupiter.api.Assertions.assertFalse
import org.junit.jupiter.api.Assertions.assertTrue
import org.junit.jupiter.api.Test

class MeowResourceFilterTest {
    @Test
    fun acceptsOnlyWePowerResourcePackageIds() {
        assertTrue(MeowResourceFilter.isWePowerResource(R.string.settings_title))
        assertFalse(MeowResourceFilter.isWePowerResource(0x7f010001))
        assertFalse(MeowResourceFilter.isWePowerResource(android.R.string.ok))
    }
}
