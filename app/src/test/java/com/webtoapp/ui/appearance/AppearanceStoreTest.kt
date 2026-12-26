package com.webtoapp.ui.appearance

import android.app.Application
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.luminance
import androidx.datastore.preferences.core.emptyPreferences
import androidx.datastore.preferences.core.preferencesOf
import androidx.datastore.preferences.core.stringPreferencesKey
import com.google.common.truth.Truth.assertThat
import com.webtoapp.core.sample.SampleProjectExtractor
import com.webtoapp.ui.design.primaryActionColors
import com.webtoapp.ui.theme.AppAccent
import com.webtoapp.ui.theme.ThemeManager
import com.webtoapp.ui.theme.themeDataStore
import java.io.File
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.runBlocking
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.RuntimeEnvironment
import org.robolectric.annotation.Config

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [33], application = Application::class, qualifiers = "notnight")
class AppearanceStoreTest {
    private fun contrast(first: Color, second: Color): Float {
        val a = first.luminance()
        val b = second.luminance()
        return (maxOf(a, b) + .05f) / (minOf(a, b) + .05f)
    }

    @Test
    fun `balanced blue uses distinct page card input selection and action colors`() {
        val colors = RuntimeEnvironment.getApplication().appearanceColors(Palette.BLUE.name, Tint.STANDARD)
        val light = colors.light
        val dark = colors.dark
        assertThat(light.surface.hex()).isEqualTo("#FFFFFF")
        assertThat(light.surfaceContainerLow.hex()).isEqualTo("#EEF2FB")
        assertThat(light.primaryContainer.hex()).isEqualTo("#D3E3FF")
        assertThat(colors.lightAction.hex()).isEqualTo("#C4DAFF")
        assertThat(light.outlineVariant.hex()).isEqualTo("#D0D9EC")
        assertThat(dark.surface.hex()).isEqualTo("#11192E")
        assertThat(dark.surfaceContainerLow.hex()).isEqualTo("#0D1426")
        assertThat(dark.primaryContainer.hex()).isEqualTo("#21447F")
        assertThat(colors.darkAction.hex()).isEqualTo("#245197")
        assertThat(dark.outlineVariant.hex()).isEqualTo("#2B3B63")
    }

    @Test
    fun `resource changes refresh a pinned WebView palette without querying when local colors update`() = runBlocking {
        val purple = SystemPalette(Color(0xFFF0DBFF), Color(0xFF563B71), Color.White, Color.Black)
        val green = purple.copy(lightPrimary = Color(0xFFAFF2C4), darkPrimary = Color(0xFF005231))
        val tracker = SystemPaletteTracker(purple)
        tracker.refresh(green) { error("Local palette already changed") }
        assertThat(tracker.current).isEqualTo(green)
        tracker.refresh(green) { purple }
        assertThat(tracker.current).isEqualTo(purple)
        tracker.refresh(green) { null }
        assertThat(tracker.current).isEqualTo(purple)
        tracker.refresh(green) { green }
        assertThat(tracker.current).isEqualTo(green)
        tracker.refresh(purple) { error("Local palette is current again") }
        assertThat(tracker.current).isEqualTo(purple)
    }

    @Test
    fun `system container colors retain their hue and contrast on neutral pages`() {
        val system = SystemPalette(Color(0xFFF0DBFF), Color(0xFF563B71), Color(0xFFAFF2C4), Color(0xFF005231))
        val refreshed = requireNotNull(SystemPalette.fromBundle(system.toBundle()))
        assertThat(refreshed).isEqualTo(system)
        val colors = refreshed.balanced(Tint.STANDARD)
        assertThat(colors.light.primary).isEqualTo(system.darkPrimary)
        assertThat(colors.dark.primary).isEqualTo(system.lightPrimary)
        assertThat(colors.light.background.hex()).isEqualTo("#F4F6FC")
        assertThat(colors.dark.background.hex()).isEqualTo("#070B16")
        assertThat(contrast(colors.lightAction, colors.light.onPrimaryContainer)).isAtLeast(4.5f)
        assertThat(contrast(colors.darkAction, colors.dark.onPrimaryContainer)).isAtLeast(4.5f)
    }

    @Test
    fun `tints preserve studio pages and distinct legible controls for all accent sources`() {
        val context = RuntimeEnvironment.getApplication()
        val keys = Palette.entries.map { it.name } + AppAccent.entries.map { it.name } +
            listOf("#AC3388", "#00FF99", "#000000", "#FFFFFF", "#FFFF00", "#FF0000", "#E3ECFF")
        for (key in keys) {
            val tints = Tint.entries.map { context.appearanceColors(key, it) }
            assertThat(tints.map { it.light.surface }).containsNoDuplicates()
            assertThat(tints.map { it.dark.surface }).containsNoDuplicates()
            for (appearance in tints) {
                assertThat(appearance.light.background.hex()).isEqualTo("#F4F6FC")
                assertThat(appearance.dark.background.hex()).isEqualTo("#070B16")
                for ((scheme, action) in listOf(appearance.light to appearance.lightAction, appearance.dark to appearance.darkAction)) {
                    val selected = scheme.primaryContainer
                    assertThat(contrast(scheme.onPrimaryContainer, selected)).isAtLeast(4.5f)
                    assertThat(contrast(scheme.onSurfaceVariant, scheme.surface)).isAtLeast(4.5f)
                    assertThat(contrast(scheme.onSurfaceVariant, scheme.surfaceContainerLow)).isAtLeast(4.5f)
                    val button = scheme.primaryActionColors(action)
                    assertThat(button.containerColor).isEqualTo(action)
                    assertThat(button.contentColor).isEqualTo(scheme.onPrimaryContainer)
                    assertThat(contrast(button.containerColor, button.contentColor)).isAtLeast(4.5f)
                    val startup = scheme.primaryActionColors(action, keepVisibleWhenDisabled = true)
                    assertThat(startup.disabledContainerColor).isEqualTo(button.containerColor)
                    assertThat(startup.disabledContentColor).isEqualTo(button.contentColor)
                }
            }
        }
    }

    @Test
    fun `extended colors use the same soft tones as their custom seeds`() {
        val context = RuntimeEnvironment.getApplication()
        for (accent in AppAccent.entries.filterNot { it == AppAccent.DYNAMIC }) {
            for (tint in Tint.entries) {
                val preset = context.appearanceColors(accent.name, tint)
                val custom = context.appearanceColors(accent.swatchPrimary.hex(), tint)
                assertThat(preset.light.background).isEqualTo(custom.light.background)
                assertThat(preset.dark.background).isEqualTo(custom.dark.background)
                assertThat(preset.light.primaryContainer).isEqualTo(custom.light.primaryContainer)
                assertThat(preset.dark.primaryContainer).isEqualTo(custom.dark.primaryContainer)
            }
        }
    }

    @Test
    @Config(sdk = [30])
    fun `Android 11 falls back to studio palette without persisting a fixed choice`() = runBlocking {
        val context = RuntimeEnvironment.getApplication()
        val preferences = context.themeDataStore
        val previous = preferences.data.first()
        try {
            preferences.updateData { emptyPreferences() }
            val store = AppearanceStore(context)
            assertThat(supportsSystemColors).isFalse()
            assertThat(store.settings.first().key).isEqualTo(Palette.STUDIO.name)
            store.chooseColor(AppAccent.DYNAMIC.name)
            assertThat(store.settings.first().key).isEqualTo(Palette.STUDIO.name)
            val fallback = context.appearanceColors(AppAccent.DYNAMIC.name, Tint.STANDARD)
            assertThat(fallback.light.primaryContainer.hex()).isEqualTo("#FFE4CC")
            assertThat(fallback.dark.primaryContainer.hex()).isEqualTo("#3E2212")
            store.chooseColor(Palette.MINT.name)
            store.restoreDefaultColor()
            assertThat(store.settings.first().key).isEqualTo(Palette.STUDIO.name)
            assertThat(preferences.data.first().asMap()).isEmpty()
        } finally {
            preferences.updateData { previous }
        }
    }

    @Test
    @Config(sdk = [31])
    fun `Android 12 defaults to studio palette and resets only palette and tint`() = runBlocking {
        val context = RuntimeEnvironment.getApplication()
        val preferences = context.themeDataStore
        val previous = preferences.data.first()
        val palette = stringPreferencesKey("appearance_palette_v2")
        val dark = stringPreferencesKey("dark_mode")
        try {
            preferences.updateData { preferencesOf(dark to "DARK") }
            val store = AppearanceStore(context)
            assertThat(supportsSystemColors).isTrue()
            assertThat(store.settings.first().key).isEqualTo(Palette.STUDIO.name)
            store.chooseColor("#8E5394")
            assertThat(AppearanceStore(context).settings.first().key).isEqualTo("#8E5394")
            store.chooseColor(Palette.BLUE.name)
            assertThat(AppearanceStore(context).settings.first().key).isEqualTo(Palette.BLUE.name)
            store.setTint(Tint.SOFT)
            store.restoreDefaultColor()
            val restored = AppearanceStore(context).settings.first()
            assertThat(restored.key).isEqualTo(Palette.STUDIO.name)
            assertThat(restored.tint).isEqualTo(Tint.RICH)
            assertThat(restored.darkMode).isEqualTo(ThemeManager.DarkModeSettings.DARK)
            assertThat(restored.custom).isEqualTo("#8E5394")
            val saved = preferences.data.first()
            assertThat(saved[palette]).isNull()
            assertThat(saved[ThemeManager.KEY_ACCENT]).isNull()
        } finally {
            preferences.updateData { previous }
        }
    }

    @Test
    fun `fresh and restored appearances follow studio colors including extracted samples`() = runBlocking {
        val context = RuntimeEnvironment.getApplication()
        val preferences = context.themeDataStore
        val previous = preferences.data.first()
        try {
            preferences.updateData { emptyPreferences() }
            val store = AppearanceStore(context)
            val initial = store.settings.first()
            assertThat(initial.key).isEqualTo(Palette.STUDIO.name)
            assertThat(initial.tint).isEqualTo(Tint.RICH)
            assertThat(initial.custom).isEqualTo("#FFE4D1")
            assertThat(context.appearanceColors("unknown", initial.tint).light.primary).isEqualTo(Palette.STUDIO.deep)

            suspend fun weather(): String {
                val project = SampleProjectExtractor.extractSampleProject(context, "vite-vanilla").getOrThrow()
                return File(project, "dist/index.html").readText()
            }

            val theme = context.appearanceColors(initial.key, initial.tint).light
            assertThat(theme.background).isNotEqualTo(theme.primaryContainer)
            val firstPage = weather()
            assertThat(firstPage).contains("--paper:${theme.background.hex()};")
            assertThat(firstPage).contains("--container:${theme.primaryContainer.hex()};")
            assertThat(firstPage).contains("--on-container:${theme.onPrimaryContainer.hex()};")
            store.chooseColor(Palette.MINT.name)
            val reopened = AppearanceStore(context)
            assertThat(reopened.settings.first().key).isEqualTo(Palette.MINT.name)
            assertThat(weather()).contains("--container:${context.appearanceColors(Palette.MINT.name, Tint.RICH).light.primaryContainer.hex()};")
            reopened.setTint(Tint.SOFT)
            for (accent in AppAccent.entries) {
                reopened.chooseColor(accent.name)
                val saved = AppearanceStore(context).settings.first()
                assertThat(saved.key).isEqualTo(accent.name)
                assertThat(saved.tint).isEqualTo(Tint.SOFT)
                val palette = context.appearanceColors(accent.name, Tint.SOFT).light
                val page = weather()
                assertThat(page).contains("--paper:${palette.background.hex()};")
                assertThat(page).contains("--container:${palette.primaryContainer.hex()};")
                assertThat(page).contains("--on-container:${palette.onPrimaryContainer.hex()};")
            }
            reopened.restoreDefaultColor()
            val restored = reopened.settings.first()
            assertThat(restored.key).isEqualTo(Palette.STUDIO.name)
            assertThat(restored.tint).isEqualTo(Tint.RICH)
            assertThat(weather()).contains("--primary:${theme.primary.hex()};")
        } finally {
            preferences.updateData { previous }
        }
    }
}
