package dev.nancy.wepower.dextest

import java.util.Properties
import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Assertions.assertFalse
import org.junit.jupiter.api.Assertions.assertNull
import org.junit.jupiter.api.Assertions.assertThrows
import org.junit.jupiter.api.Test

class DexTestWorkerConfigTest {
    @Test
    fun parsesAllWorkerProperties() {
        val config = DexTestWorkerConfig.fromSystemProperties(properties())
        assertEquals(3040L, config.versionCode)
        assertEquals("8.0.69", config.versionName)
        assertFalse(config.isGooglePlay)
        assertNull(config.featureSelectors)
    }

    @Test
    fun parsesFeatureSelectors() {
        val properties = properties().apply {
            setProperty("wepower.dexTest.features", "AntiReadReceipts, AntiSecMsg")
        }

        assertEquals(
            listOf("AntiReadReceipts", "AntiSecMsg"),
            DexTestWorkerConfig.fromSystemProperties(properties).featureSelectors,
        )
    }

    @Test
    fun rejectsInvalidBooleanAndNumber() {
        val booleanProperties = properties().apply { setProperty("wepower.dexTest.isGooglePlay", "maybe") }
        assertThrows(IllegalStateException::class.java) {
            DexTestWorkerConfig.fromSystemProperties(booleanProperties)
        }
        val numberProperties = properties().apply { setProperty("wepower.dexTest.versionCode", "not-a-number") }
        assertThrows(IllegalStateException::class.java) {
            DexTestWorkerConfig.fromSystemProperties(numberProperties)
        }
    }

    private fun properties() = Properties().apply {
        setProperty("wepower.dexTest.apk", "/tmp/wechat.apk")
        setProperty("wepower.dexTest.nativeLibrary", "/tmp/libdexkit.so")
        setProperty("wepower.dexTest.report", "/tmp/report.json")
        setProperty("wepower.dexTest.dexKitVersion", "2.2.0")
        setProperty("wepower.dexTest.dexKitRevision", "revision")
        setProperty("wepower.dexTest.versionCode", "3040")
        setProperty("wepower.dexTest.versionName", "8.0.69")
        setProperty("wepower.dexTest.buildTag", "Android_Wechat_RELEASE")
        setProperty("wepower.dexTest.isGooglePlay", "false")
    }
}
