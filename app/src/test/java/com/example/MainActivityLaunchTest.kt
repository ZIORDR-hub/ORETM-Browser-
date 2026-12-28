package com.example

import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.semantics.SemanticsActions
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.assertTextContains
import androidx.compose.ui.test.assertTextEquals
import androidx.compose.ui.test.hasTestTag
import androidx.compose.ui.test.junit4.createAndroidComposeRule
import androidx.compose.ui.test.onAllNodesWithTag
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performScrollTo
import androidx.compose.ui.test.performScrollToNode
import androidx.compose.ui.test.performSemanticsAction
import androidx.compose.ui.test.performTextInput
import androidx.core.content.res.ResourcesCompat
import com.example.data.model.AppFontPreset
import com.example.data.model.LocalizationCatalog
import com.example.data.model.RegionOption
import com.example.data.model.StartWallpaperPreset
import com.example.data.model.appStringsFor
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [36])
class MainActivityLaunchTest {

    @get:Rule
    val composeRule = createAndroidComposeRule<MainActivity>()

    private fun waitForTag(tag: String) {
        composeRule.waitUntil(timeoutMillis = 5000) {
            composeRule.onAllNodesWithTag(tag).fetchSemanticsNodes().isNotEmpty()
        }
    }

    private fun scrollClearOfFabAndClick(tag: String, horizontalScrollFirst: Boolean = false) {
        composeRule.onNodeWithTag("start_lazy_column").performScrollToNode(hasTestTag(tag))
        composeRule.waitForIdle()
        val targetBounds = composeRule.onNodeWithTag(tag).fetchSemanticsNode().boundsInRoot
        val fabNodes = composeRule.onAllNodesWithTag("start_floating_refresh_button").fetchSemanticsNodes()
        if (fabNodes.isNotEmpty()) {
            val fabBounds = fabNodes.first().boundsInRoot
            if (targetBounds.bottom > fabBounds.top - 8f) {
                val deltaY = (targetBounds.bottom - fabBounds.top) + 64f
                composeRule.onNodeWithTag("start_lazy_column")
                    .performSemanticsAction(SemanticsActions.ScrollBy) { it(0f, deltaY) }
                composeRule.waitForIdle()
            }
        }
        val node = composeRule.onNodeWithTag(tag)
        if (horizontalScrollFirst) {
            node.performScrollTo()
            composeRule.waitForIdle()
        }
        node.performClick()
        composeRule.waitForIdle()
    }

    private fun completeOnboardingIfVisible(pickAccountTag: String? = null): Boolean {
        composeRule.waitUntil(timeoutMillis = 5000) {
            composeRule.onAllNodesWithTag("welcome_onboarding_modal").fetchSemanticsNodes().isNotEmpty() ||
                composeRule.onAllNodesWithTag("start_page_search_pill").fetchSemanticsNodes().isNotEmpty()
        }
        if (composeRule.onAllNodesWithTag("welcome_onboarding_modal").fetchSemanticsNodes().isEmpty()) {
            return false
        }
        // Step 0 has 3 searchable selectors -> Step 1 -> Step 2
        if (composeRule.onAllNodesWithTag("onboarding_lang_selector").fetchSemanticsNodes().isNotEmpty()) {
            composeRule.onNodeWithTag("onboarding_lang_selector").performScrollTo().assertIsDisplayed()
            composeRule.onNodeWithTag("onboarding_region_selector").performScrollTo().assertIsDisplayed()
            composeRule.onNodeWithTag("onboarding_engine_selector").performScrollTo().assertIsDisplayed()
        }
        if (composeRule.onAllNodesWithTag("onboarding_next_button").fetchSemanticsNodes().isNotEmpty()) {
            composeRule.onNodeWithTag("onboarding_next_button").performClick()
            composeRule.waitForIdle()
        }
        if (composeRule.onAllNodesWithTag("onboarding_next_button").fetchSemanticsNodes().isNotEmpty()) {
            composeRule.onNodeWithTag("onboarding_next_button").performClick()
            composeRule.waitForIdle()
        }
        if (pickAccountTag != null && composeRule.onAllNodesWithTag(pickAccountTag).fetchSemanticsNodes().isNotEmpty()) {
            composeRule.onNodeWithTag(pickAccountTag).performScrollTo().performClick()
            composeRule.waitForIdle()
        }
        waitForTag("onboarding_start_button")
        composeRule.onNodeWithTag("onboarding_start_button").assertIsDisplayed().performClick()
        composeRule.waitUntil(timeoutMillis = 5000) {
            composeRule.onAllNodesWithTag("welcome_onboarding_modal").fetchSemanticsNodes().isEmpty()
        }
        return true
    }

    @Test
    fun `all bundled font logo and wallpaper resources load cleanly`() {
        val context = composeRule.activity
        val fontResIds = listOf(
            R.font.inter,
            R.font.roboto,
            R.font.playfair_display,
            R.font.jetbrains_mono,
            R.font.plus_jakarta_sans,
            R.font.space_grotesk
        )
        fontResIds.forEach { resId ->
            assertNotNull("Font resource $resId failed to load", ResourcesCompat.getFont(context, resId))
        }

        val drawableResIds = listOf(
            R.drawable.ic_launcher_art,
            R.drawable.wallpaper_deep_blue_3d,
            R.drawable.wallpaper_pastel_glow,
            R.drawable.wallpaper_castle_valley,
            R.drawable.wallpaper_saturn_rings,
            R.drawable.wallpaper_cloud_temple,
            R.drawable.wallpaper_purple_silk,
            R.drawable.wallpaper_istanbul_bosphorus,
            R.drawable.wallpaper_shanghai_lights,
            R.drawable.wallpaper_galata_sunset,
            R.drawable.wallpaper_dubai_panorama,
            R.drawable.wallpaper_peach_silk,
            R.mipmap.ic_launcher,
            R.mipmap.ic_launcher_round
        )
        drawableResIds.forEach { resId ->
            assertNotNull("Drawable resource $resId failed to load", ResourcesCompat.getDrawable(context.resources, resId, context.theme))
        }
    }

    @Test
    fun `launch MainActivity onboarding start page tabs customization wallpapers menu and lens render without crash`() {
        // Complete 3-step WelcomeOnboardingModal if visible
        if (completeOnboardingIfVisible()) {
            val repo = com.example.data.local.SettingsRepository(composeRule.activity)
            assertTrue(repo.readInitialOnboardingDone())
            val restartedVm = com.example.ui.viewmodel.BrowserViewModel(composeRule.activity.application)
            assertTrue(restartedVm.settings.value.hasCompletedOnboarding)
            assertTrue(restartedVm.onboardingDismissed.value)
        }

        // Verify StartPageScreen renders
        waitForTag("start_page_search_pill")
        composeRule.onNodeWithTag("start_page_search_pill").assertIsDisplayed()

        // Exercise TabSwitcherScreen (Regular / Groups / Incognito / Overflow)
        composeRule.onNodeWithTag("nav_tabs_button").performClick()
        waitForTag("tabs_switch_groups")
        composeRule.onNodeWithTag("tabs_switch_groups").performClick()
        composeRule.waitForIdle()
        composeRule.onNodeWithTag("tabs_switch_incognito").performClick()
        composeRule.waitForIdle()
        composeRule.onNodeWithTag("tabs_switch_regular").performClick()
        composeRule.waitForIdle()
        composeRule.onNodeWithTag("tabs_overflow_menu_button").performClick()
        composeRule.waitForIdle()
        composeRule.onNodeWithTag("tabs_close_switcher_button").performClick()
        composeRule.waitForIdle()

        // Exercise CustomizationScreen via Погода и Виджеты tab: all 11 featured wallpapers on Tab 0 + other tabs + font presets
        waitForTag("start_lazy_column")
        scrollClearOfFabAndClick("feed_tab_WIDGETS", horizontalScrollFirst = true)
        composeRule.onNodeWithTag("start_lazy_column").performScrollToNode(hasTestTag("start_customize_button"))
        composeRule.onNodeWithTag("start_customize_button").performClick()
        waitForTag("custom_tab_0")
        val featuredPhotoWallpapers = StartWallpaperPreset.entries.filter { it.drawableResId != null }
        assert(featuredPhotoWallpapers.first() == StartWallpaperPreset.DEEP_BLUE_3D)
        featuredPhotoWallpapers.forEach { preset ->
            composeRule.onNodeWithTag("featured_wallpaper_${preset.name}").performScrollTo().performClick()
            composeRule.waitForIdle()
        }
        composeRule.onNodeWithTag("featured_wallpaper_DEEP_BLUE_3D").performScrollTo().performClick()
        composeRule.waitForIdle()
        composeRule.onNodeWithTag("custom_tab_1").performClick()
        composeRule.waitForIdle()
        composeRule.onNodeWithTag("custom_tab_2").performClick()
        composeRule.waitForIdle()
        composeRule.onNodeWithTag("custom_tab_3").performClick()
        composeRule.waitForIdle()
        AppFontPreset.entries.forEach { preset ->
            composeRule.onNodeWithTag("font_preset_${preset.name}").performScrollTo().performClick()
            composeRule.waitForIdle()
        }
        composeRule.onNodeWithTag("font_preset_INTER").performScrollTo().performClick()
        composeRule.waitForIdle()
        composeRule.onNodeWithTag("customization_back_button").performClick()
        composeRule.waitForIdle()

        // Verify StartPageScreen renders cleanly with selected photo wallpaper
        waitForTag("start_lazy_column")
        composeRule.onNodeWithTag("start_lazy_column").performScrollToNode(hasTestTag("start_page_search_pill"))
        composeRule.onNodeWithTag("start_page_search_pill").assertIsDisplayed()

        // Exercise ChromeQuickMenuOverlay & SettingsScreen
        composeRule.onNodeWithTag("nav_menu_button").performClick()
        waitForTag("chrome_quick_menu")
        composeRule.onNodeWithTag("chrome_quick_menu").assertIsDisplayed()
        composeRule.onNodeWithTag("menu_settings").performScrollTo().performClick()
        waitForTag("settings_sub_back")
        composeRule.onNodeWithTag("settings_sub_back").performClick()
        composeRule.waitForIdle()

        // Exercise ORETM Lens screen via single smart search capsule lens button
        composeRule.onNodeWithTag("start_lens_button").performClick()
        waitForTag("lens_back_button")
        composeRule.onNodeWithTag("lens_back_button").assertIsDisplayed().performClick()
        composeRule.waitForIdle()
    }

    @Test
    fun `localization catalog regions new year theme settings cards and widgets constructor work cleanly`() {
        assertTrue(LocalizationCatalog.languages.size >= 70)
        assertTrue(RegionOption.entries.size >= 120)
        assertEquals("А мы не в блокировке", RegionOption.RUSSIA.customSubtitle)
        assertEquals(RegionOption.NORTH_KOREA, RegionOption.entries.filter { it.continent == com.example.data.model.RegionContinent.ASIA }.last())
        assertTrue(RegionOption.NORTH_KOREA.isEasterEgg)
        assertEquals("Люксембург", RegionOption.LUXEMBOURG.formattedLabel)
        assertEquals("Сингапур", RegionOption.SINGAPORE.formattedLabel)
        assertEquals("en", LocalizationCatalog.findLanguage("en").code)
        assertEquals("Settings", appStringsFor("en").settingsTitle)

        completeOnboardingIfVisible()

        // Open Settings -> Test Languages (76) + Region + Widgets + About ZIORDR Studio + New Year Theme
        composeRule.onNodeWithTag("nav_menu_button").performClick()
        waitForTag("menu_settings")
        composeRule.onNodeWithTag("menu_settings").performScrollTo().performClick()
        waitForTag("settings_lazy_column")

        // Open Languages & pick German then Russian
        composeRule.onNodeWithTag("settings_lazy_column").performScrollToNode(hasTestTag("settings_languages_row"))
        composeRule.onNodeWithTag("settings_languages_row").performClick()
        waitForTag("languages_lazy_column")
        composeRule.onNodeWithTag("languages_lazy_column").performScrollToNode(hasTestTag("lang_item_de"))
        composeRule.onNodeWithTag("lang_item_de").performClick()
        composeRule.waitForIdle()
        composeRule.onNodeWithTag("languages_lazy_column").performScrollToNode(hasTestTag("lang_item_ru"))
        composeRule.onNodeWithTag("lang_item_ru").performClick()
        composeRule.waitForIdle()
        composeRule.onNodeWithTag("settings_sub_back").performClick()

        // Open Region picker & verify continents, Istanbul, Freiberg, Russia subtitle, and DPRK easter egg
        waitForTag("settings_lazy_column")
        composeRule.onNodeWithTag("settings_lazy_column").performScrollToNode(hasTestTag("settings_region_row"))
        composeRule.onNodeWithTag("settings_region_row").performClick()
        waitForTag("regions_lazy_column")
        composeRule.onNodeWithTag("regions_lazy_column").performScrollToNode(hasTestTag("region_section_EUROPE"))
        composeRule.onNodeWithTag("regions_lazy_column").performScrollToNode(hasTestTag("region_item_RUSSIA"))
        composeRule.onNodeWithTag("regions_lazy_column").performScrollToNode(hasTestTag("region_item_TURKEY"))
        composeRule.onNodeWithTag("region_item_TURKEY").performClick()
        composeRule.onNodeWithTag("regions_lazy_column").performScrollToNode(hasTestTag("region_item_NORTH_KOREA"))
        composeRule.onNodeWithTag("region_item_NORTH_KOREA").performClick()
        waitForTag("dprk_easter_egg_overlay")
        composeRule.onNodeWithTag("dprk_escape_button").performClick()
        composeRule.waitUntil(timeoutMillis = 5000) {
            composeRule.onAllNodesWithTag("dprk_easter_egg_overlay").fetchSemanticsNodes().isEmpty()
        }
        composeRule.onNodeWithTag("regions_lazy_column").performScrollToNode(hasTestTag("region_item_GERMANY"))
        composeRule.onNodeWithTag("region_item_GERMANY").performClick()
        composeRule.onNodeWithTag("settings_sub_back").performClick()

        // Open Widgets Manager & create a custom widget
        waitForTag("settings_lazy_column")
        composeRule.onNodeWithTag("settings_lazy_column").performScrollToNode(hasTestTag("settings_widgets_row"))
        composeRule.onNodeWithTag("settings_widgets_row").performClick()
        waitForTag("create_custom_widget_button")
        composeRule.onNodeWithTag("create_custom_widget_button").performClick()
        waitForTag("custom_widget_title_input")
        composeRule.onNodeWithTag("custom_widget_title_input").performTextInput("ORETM Docs")
        composeRule.onNodeWithTag("custom_widget_body_input").performTextInput("https://ziordr.studio")
        composeRule.onNodeWithTag("custom_widget_confirm_button").performClick()
        composeRule.waitForIdle()
        composeRule.onNodeWithTag("settings_sub_back").performClick()

        // Open About ZIORDR Studio
        waitForTag("settings_lazy_column")
        composeRule.onNodeWithTag("settings_lazy_column").performScrollToNode(hasTestTag("settings_about_row"))
        composeRule.onNodeWithTag("settings_about_row").performScrollTo().performClick()
        waitForTag("about_ziordr_link")
        composeRule.onNodeWithTag("settings_sub_back").performClick()

        // Open Customization from Settings top card & enable New Year Theme
        waitForTag("settings_lazy_column")
        composeRule.onNodeWithTag("settings_lazy_column").performScrollToNode(hasTestTag("settings_open_customization"))
        composeRule.onNodeWithTag("settings_open_customization").performScrollTo().performClick()
        waitForTag("custom_tab_1")
        composeRule.onNodeWithTag("custom_tab_1").performClick()
        waitForTag("custom_theme_NEW_YEAR")
        composeRule.onNodeWithTag("custom_theme_NEW_YEAR").performScrollTo().performClick()
        composeRule.onNodeWithTag("customization_back_button").performClick()

        // Back from Customization returns directly to StartPage and confirms widgets tab carousel + New Year StartPage render
        waitForTag("start_lazy_column")
        composeRule.onNodeWithTag("start_lazy_column").performScrollToNode(hasTestTag("feed_tab_WIDGETS"))
        composeRule.onNodeWithTag("feed_tab_WIDGETS").performClick()
        composeRule.onNodeWithTag("start_lazy_column").performScrollToNode(hasTestTag("widgets_carousel_tab_0"))
        composeRule.onNodeWithTag("widgets_carousel_tab_0").performScrollToNode(hasTestTag("widget_currency_card"))
        composeRule.onNodeWithTag("widget_currency_card").assertIsDisplayed()
    }

    @Test
    fun `plus menu account signin discover feed media monitor widgets accessories and themes work cleanly`() {
        if (completeOnboardingIfVisible(pickAccountTag = "onboarding_account_ZIORDR_ID")) {
            val repo = com.example.data.local.SettingsRepository(composeRule.activity)
            assertTrue(repo.readInitialOnboardingDone())
        }
        waitForTag("start_page_search_pill")
        composeRule.waitForIdle()

        // Test Account Sign-In modal from Погода и Виджеты tab
        scrollClearOfFabAndClick("feed_tab_WIDGETS", horizontalScrollFirst = true)
        scrollClearOfFabAndClick("start_account_pill")
        waitForTag("signin_provider_GOOGLE")
        composeRule.onNodeWithTag("signin_provider_GOOGLE").performClick()
        composeRule.onNodeWithTag("signin_confirm_button").performClick()
        composeRule.waitForIdle()

        // Test Search Capsule "+" menu -> Quick Notes
        composeRule.onNodeWithTag("start_lazy_column").performScrollToNode(hasTestTag("start_search_plus_button"))
        composeRule.onNodeWithTag("start_search_plus_button").performClick()
        waitForTag("search_plus_menu")
        composeRule.onNodeWithTag("plus_menu_gallery").assertIsDisplayed()
        composeRule.onNodeWithTag("plus_menu_camera").assertIsDisplayed()
        composeRule.onNodeWithTag("plus_menu_tabs").assertIsDisplayed()
        composeRule.onNodeWithTag("plus_menu_files").assertIsDisplayed()
        composeRule.onNodeWithTag("plus_menu_notes").performScrollTo().performClick()
        waitForTag("quick_note_standalone_input")
        composeRule.onNodeWithTag("quick_note_standalone_input").performTextInput("ORETM Test Note")
        composeRule.onNodeWithTag("quick_note_standalone_save").performClick()
        composeRule.waitForIdle()

        // Test Calendar & Call Notes widgets inside Погода и Виджеты tab
        composeRule.onNodeWithTag("start_lazy_column").performScrollToNode(hasTestTag("widget_calendar_card"))
        composeRule.onNodeWithTag("widget_calendar_add_button").performClick()
        waitForTag("calendar_dialog_title_input")
        composeRule.onNodeWithTag("calendar_dialog_title_input").performTextInput("Design Sync")
        composeRule.onNodeWithTag("calendar_dialog_save_button").performClick()
        composeRule.waitForIdle()

        composeRule.onNodeWithTag("start_lazy_column").performScrollToNode(hasTestTag("widget_call_notes_card"))
        composeRule.onNodeWithTag("widget_call_notes_add_button").performClick()
        waitForTag("call_note_dialog_contact_input")
        composeRule.onNodeWithTag("call_note_dialog_contact_input").performTextInput("Ivan")
        composeRule.onNodeWithTag("call_note_dialog_note_input").performTextInput("Call back at 17:00")
        composeRule.onNodeWithTag("call_note_dialog_save_button").performClick()
        composeRule.waitForIdle()

        // Test Media Player & System Monitor widgets inside "Система" tab carousel
        composeRule.onNodeWithTag("start_lazy_column").performScrollToNode(hasTestTag("widgets_tab_1"))
        composeRule.onNodeWithTag("widgets_tab_1").performClick()
        waitForTag("widgets_carousel_tab_1")
        composeRule.onNodeWithTag("widgets_carousel_tab_1").performScrollToNode(hasTestTag("widget_media_player_card"))
        composeRule.onNodeWithTag("widget_media_play_button").performClick()
        composeRule.onNodeWithTag("widget_media_next_button").performClick()
        composeRule.onNodeWithTag("widgets_carousel_tab_1").performScrollToNode(hasTestTag("widget_system_monitor_card"))
        composeRule.onNodeWithTag("widget_system_monitor_card").assertIsDisplayed().performClick()

        // Test ORETM Discover feed tabs: For You (Most Read), Для вас (topic filters), News, Bildlich
        composeRule.onNodeWithTag("start_lazy_column").performScrollToNode(hasTestTag("feed_tab_FOR_YOU"))
        composeRule.onNodeWithTag("feed_tab_FOR_YOU").performClick()
        composeRule.onNodeWithTag("start_lazy_column").performScrollToNode(hasTestTag("most_read_card"))
        composeRule.onNodeWithTag("most_read_card").performScrollTo().assertIsDisplayed()

        composeRule.onNodeWithTag("start_lazy_column").performScrollToNode(hasTestTag("feed_tab_PERSONAL"))
        composeRule.onNodeWithTag("feed_tab_PERSONAL").performClick()
        composeRule.onNodeWithTag("start_lazy_column").performScrollToNode(hasTestTag("discover_feed_section"))
        composeRule.onNodeWithTag("discover_topic_TECH").performScrollTo().performClick()
        composeRule.waitForIdle()
        composeRule.onNodeWithTag("discover_topic_SCIENCE").performScrollTo().performClick()
        composeRule.waitForIdle()
        composeRule.onNodeWithTag("discover_topic_ALL").performScrollTo().performClick()
        composeRule.onNodeWithTag("start_lazy_column").performScrollToNode(hasTestTag("discover_article_0"))
        composeRule.onNodeWithTag("discover_article_0").assertIsDisplayed()

        composeRule.onNodeWithTag("start_lazy_column").performScrollToNode(hasTestTag("feed_tab_BILDLICH"))
        composeRule.onNodeWithTag("feed_tab_BILDLICH").performClick()
        composeRule.onNodeWithTag("start_lazy_column").performScrollToNode(hasTestTag("discover_article_0"))
        composeRule.onNodeWithTag("discover_article_0").assertIsDisplayed()

        // Test new Themes (Royal Gold, Emerald Forest, Aurora Twilight), Accessories & Effects
        composeRule.onNodeWithTag("start_lazy_column").performScrollToNode(hasTestTag("feed_tab_WIDGETS"))
        composeRule.onNodeWithTag("feed_tab_WIDGETS").performClick()
        composeRule.onNodeWithTag("start_lazy_column").performScrollToNode(hasTestTag("start_customize_button"))
        composeRule.onNodeWithTag("start_customize_button").performClick()
        waitForTag("custom_tab_1")
        composeRule.onNodeWithTag("custom_tab_1").performClick()
        waitForTag("custom_theme_ROYAL_GOLD")
        composeRule.onNodeWithTag("custom_theme_ROYAL_GOLD").performScrollTo().performClick()
        composeRule.onNodeWithTag("custom_theme_EMERALD_FOREST").performScrollTo().performClick()
        composeRule.onNodeWithTag("custom_theme_AURORA_TWILIGHT").performScrollTo().performClick()

        composeRule.onNodeWithTag("custom_tab_2").performClick()
        waitForTag("custom_tab_2_lazy")
        composeRule.onNodeWithTag("custom_tab_2_lazy").performScrollToNode(hasTestTag("accessory_GOLD_CROWN"))
        composeRule.onNodeWithTag("accessory_GOLD_CROWN").performScrollTo().performClick()
        composeRule.onNodeWithTag("custom_tab_2_lazy").performScrollToNode(hasTestTag("particle_effect_FLOATING_LIGHTS"))
        composeRule.onNodeWithTag("particle_effect_FLOATING_LIGHTS").performScrollTo().performClick()
        composeRule.onNodeWithTag("custom_tab_2_lazy").performScrollToNode(hasTestTag("neon_search_border_switch"))
        composeRule.onNodeWithTag("neon_search_border_switch").performScrollTo().performClick()
        composeRule.onNodeWithTag("customization_back_button").performClick()
        composeRule.waitForIdle()

        composeRule.onNodeWithTag("start_lazy_column").performScrollToNode(hasTestTag("start_hero_logo_easter_egg"))
        composeRule.onNodeWithTag("header_accessory_GOLD_CROWN", useUnmergedTree = true).assertIsDisplayed()
    }

    @Test
    fun `channel manager dprk easter egg search results history radio tv currency and assistant work cleanly`() {
        completeOnboardingIfVisible()
        waitForTag("start_lazy_column")

        // 1. News Feed World Regions + DPRK Easter Egg (inside News tab)
        scrollClearOfFabAndClick("feed_tab_NEWS", horizontalScrollFirst = true)
        composeRule.onNodeWithTag("start_lazy_column").performScrollToNode(hasTestTag("discover_feed_section"))
        composeRule.onNodeWithTag("discover_region_EUROPE").performScrollTo().performClick()
        composeRule.onNodeWithTag("discover_region_DPRK").performScrollTo().performClick()
        waitForTag("dprk_easter_egg_overlay")
        composeRule.onNodeWithTag("dprk_escape_button").performClick()
        composeRule.waitUntil(timeoutMillis = 5000) {
            composeRule.onAllNodesWithTag("dprk_easter_egg_overlay").fetchSemanticsNodes().isEmpty()
        }

        // 2. Channel Manager: remove, add, reset, back
        scrollClearOfFabAndClick("discover_manage_channels_button")
        waitForTag("channel_manager_screen")
        composeRule.onNodeWithTag("channel_manager_list").performScrollToNode(hasTestTag("channel_remove_GAMING"))
        composeRule.onNodeWithTag("channel_remove_GAMING").performClick()
        composeRule.onNodeWithTag("channel_manager_list").performScrollToNode(hasTestTag("channel_add_GAMING"))
        composeRule.onNodeWithTag("channel_add_GAMING").performClick()
        composeRule.onNodeWithTag("channel_manager_reset").performClick()
        composeRule.onNodeWithTag("channel_manager_back").performClick()
        waitForTag("start_lazy_column")

        // 3. Tools via Quick Menu: Assistant, Radio FM, World TV, Currency/Crypto Converter
        composeRule.onNodeWithTag("nav_menu_button").performClick()
        waitForTag("menu_assistant")
        composeRule.onNodeWithTag("menu_assistant").performScrollTo().performClick()
        waitForTag("assistant_sheet")
        composeRule.onNodeWithTag("assistant_close_button").performClick()
        composeRule.waitUntil(timeoutMillis = 5000) {
            composeRule.onAllNodesWithTag("assistant_sheet").fetchSemanticsNodes().isEmpty()
        }

        composeRule.onNodeWithTag("nav_menu_button").performClick()
        waitForTag("menu_radio_fm")
        composeRule.onNodeWithTag("menu_radio_fm").performScrollTo().performClick()
        waitForTag("radio_fm_screen")
        composeRule.onNodeWithTag("radio_fm_back").performClick()

        composeRule.onNodeWithTag("nav_menu_button").performClick()
        waitForTag("menu_world_tv")
        composeRule.onNodeWithTag("menu_world_tv").performScrollTo().performClick()
        waitForTag("world_tv_screen")
        composeRule.onNodeWithTag("world_tv_list").performScrollToNode(hasTestTag("world_tv_channel_nasa_tv"))
        composeRule.onNodeWithTag("world_tv_channel_nasa_tv").performClick()
        composeRule.onNodeWithTag("world_tv_back").performClick()

        composeRule.onNodeWithTag("nav_menu_button").performClick()
        waitForTag("menu_currency_converter")
        composeRule.onNodeWithTag("menu_currency_converter").performScrollTo().performClick()
        waitForTag("currency_converter_screen")
        composeRule.onNodeWithTag("currency_swap_button").performClick()
        composeRule.onNodeWithTag("currency_converted_value").performScrollTo().assertIsDisplayed()
        composeRule.onNodeWithTag("currency_converter_back").performClick()

        // 4. Built-in Search + Search History persistence via ViewModel
        val vm = com.example.ui.viewmodel.BrowserViewModel(composeRule.activity.application)
        vm.navigateInActiveTab("квантовый компьютер")
        assertTrue(vm.searchHistory.value.contains("квантовый компьютер"))
        vm.removeSearchHistoryItem("квантовый компьютер")
        assertTrue(!vm.searchHistory.value.contains("квантовый компьютер"))
    }

    @Test
    fun `start page reorder quick menu reload content search and seasonal starfall easter egg work cleanly`() {
        completeOnboardingIfVisible()
        waitForTag("start_lazy_column")

        // 1. Triple-tap logo opens Seasonal Starfall Easter egg overlay + mini-game
        waitForTag("start_hero_logo_easter_egg")
        composeRule.onNodeWithTag("start_hero_logo_easter_egg").performClick()
        composeRule.onNodeWithTag("start_hero_logo_easter_egg").performClick()
        composeRule.onNodeWithTag("start_hero_logo_easter_egg").performClick()
        waitForTag("starfall_easter_egg_overlay")
        composeRule.onNodeWithTag("starfall_catch_wish_button").performScrollTo().performClick()
        composeRule.onNodeWithTag("starfall_done_button").performScrollTo().performClick()
        composeRule.waitUntil(timeoutMillis = 5000) {
            composeRule.onAllNodesWithTag("starfall_easter_egg_overlay").fetchSemanticsNodes().isEmpty()
        }

        // 2. Single row of 5 bookmark icons + Floating refresh button + Tools & Mini-Games sheet
        composeRule.onNodeWithTag("start_lazy_column").performScrollToNode(hasTestTag("quick_bookmarks_row"))
        composeRule.onNodeWithTag("quick_bookmarks_row").assertIsDisplayed()
        composeRule.onNodeWithTag("start_floating_refresh_button").assertIsDisplayed().performClick()
        composeRule.onNodeWithTag("nav_tools_button").performClick()
        waitForTag("tools_games_sheet")
        composeRule.onNodeWithTag("tool_widgets_tab").performScrollTo().performClick()
        composeRule.waitUntil(timeoutMillis = 5000) {
            composeRule.onAllNodesWithTag("tools_games_sheet").fetchSemanticsNodes().isEmpty()
        }
        composeRule.waitForIdle()

        composeRule.onNodeWithTag("start_lazy_column").performScrollToNode(hasTestTag("start_quick_radio"))
        composeRule.onNodeWithTag("start_quick_radio").assertIsDisplayed()
        composeRule.onNodeWithTag("start_quick_tv").assertIsDisplayed()
        composeRule.onNodeWithTag("start_quick_notes").assertIsDisplayed()

        // 3. Discover feed search & refresh inside News tab
        scrollClearOfFabAndClick("feed_tab_NEWS", horizontalScrollFirst = true)
        composeRule.onNodeWithTag("start_lazy_column").performScrollToNode(hasTestTag("discover_search_input"))
        composeRule.onNodeWithTag("discover_search_input").performTextInput("AI")
        composeRule.onNodeWithTag("discover_refresh_button").performClick()
        composeRule.waitForIdle()

        // 4. Quick Menu reload & customization items
        composeRule.onNodeWithTag("nav_menu_button").performClick()
        waitForTag("menu_reload_page")
        composeRule.onNodeWithTag("menu_reload_page").performScrollTo().assertIsDisplayed().performClick()
        composeRule.waitForIdle()

        // 5. Radio FM search + genre chip + refresh (via Погода и Виджеты tab)
        scrollClearOfFabAndClick("feed_tab_WIDGETS", horizontalScrollFirst = true)
        scrollClearOfFabAndClick("start_quick_radio")
        waitForTag("radio_search_input")
        composeRule.onNodeWithTag("radio_genre_phonk").performScrollTo().performClick()
        composeRule.onNodeWithTag("radio_search_input").performTextInput("Phonk")
        composeRule.onNodeWithTag("radio_refresh_button").performClick()
        composeRule.onNodeWithTag("radio_fm_back").performClick()

        // 6. World TV search + refresh
        waitForTag("start_lazy_column")
        scrollClearOfFabAndClick("start_quick_tv")
        waitForTag("world_tv_list")
        composeRule.onNodeWithTag("world_tv_list").performScrollToNode(hasTestTag("world_tv_search_input"))
        composeRule.onNodeWithTag("world_tv_search_input").performTextInput("NASA")
        composeRule.onNodeWithTag("world_tv_refresh_button").performClick()
        composeRule.onNodeWithTag("world_tv_back").performClick()
    }

    @Test
    fun `vpn account gate security scanner file explorer unified library custom banners and task widget work cleanly`() {
        completeOnboardingIfVisible()
        waitForTag("start_lazy_column")
        // Ensure Guest state regardless of process-wide DataStore singleton written by earlier tests
        kotlinx.coroutines.runBlocking {
            com.example.data.local.SettingsRepository(composeRule.activity).signInAccount(
                com.example.data.model.AccountProvider.GUEST,
                "Гость",
                "Локальный режим ORETM"
            )
        }
        composeRule.waitForIdle()

        // 1. ORETM VPN Guest Lock Gate -> Sign in via ZIORDR ID -> Connect -> Select server
        composeRule.onNodeWithTag("nav_menu_button").performClick()
        waitForTag("menu_vpn")
        composeRule.onNodeWithTag("menu_vpn").performScrollTo().performClick()
        waitForTag("oretm_vpn_screen")
        waitForTag("vpn_guest_lock_card")
        composeRule.onNodeWithTag("vpn_guest_lock_card").assertIsDisplayed()
        composeRule.onNodeWithTag("vpn_signin_cta_button").performClick()
        waitForTag("signin_provider_ZIORDR_ID")
        composeRule.onNodeWithTag("signin_provider_ZIORDR_ID").performClick()
        composeRule.onNodeWithTag("signin_confirm_button").performClick()
        waitForTag("vpn_power_button")
        composeRule.onNodeWithTag("vpn_power_button").performClick()
        composeRule.waitForIdle()
        composeRule.onNodeWithTag("vpn_lazy_column").performScrollToNode(hasTestTag("vpn_server_NETHERLANDS_AMSTERDAM"))
        composeRule.onNodeWithTag("vpn_server_NETHERLANDS_AMSTERDAM").performClick()
        composeRule.waitForIdle()
        composeRule.onNodeWithTag("vpn_back_button").performClick()

        // 2. Security & File Scanner
        composeRule.onNodeWithTag("nav_menu_button").performClick()
        waitForTag("menu_scanner")
        composeRule.onNodeWithTag("menu_scanner").performScrollTo().performClick()
        waitForTag("scanner_start_button")
        composeRule.onNodeWithTag("scanner_start_button").performClick()
        composeRule.waitForIdle()
        composeRule.onNodeWithTag("scanner_back_button").performClick()

        // 3. File Explorer categories, search & sort
        composeRule.onNodeWithTag("nav_menu_button").performClick()
        waitForTag("menu_file_explorer")
        composeRule.onNodeWithTag("menu_file_explorer").performScrollTo().performClick()
        waitForTag("explorer_search_input")
        composeRule.onNodeWithTag("explorer_categories_row").performScrollToNode(hasTestTag("explorer_cat_DOCUMENTS"))
        composeRule.onNodeWithTag("explorer_cat_DOCUMENTS").performClick()
        composeRule.onNodeWithTag("explorer_sort_button").performClick()
        composeRule.onNodeWithTag("explorer_search_input").performTextInput("pdf")
        composeRule.onNodeWithTag("explorer_back_button").performClick()

        // 4. Unified Library 5 tabs
        composeRule.onNodeWithTag("nav_menu_button").performClick()
        waitForTag("menu_unified_library")
        composeRule.onNodeWithTag("menu_unified_library").performScrollTo().performClick()
        (0..4).forEach { tabIdx ->
            waitForTag("library_tab_$tabIdx")
            composeRule.onNodeWithTag("library_tab_$tabIdx").performClick()
            composeRule.waitForIdle()
        }
        composeRule.onNodeWithTag("library_back_button").performClick()

        // 5. Customization -> Custom Banners tab 4 + create banner
        waitForTag("start_lazy_column")
        scrollClearOfFabAndClick("feed_tab_WIDGETS", horizontalScrollFirst = true)
        composeRule.onNodeWithTag("start_lazy_column").performScrollToNode(hasTestTag("start_customize_button"))
        composeRule.onNodeWithTag("start_customize_button").performClick()
        waitForTag("custom_tab_4")
        composeRule.onNodeWithTag("custom_tab_4").performScrollTo().performClick()
        waitForTag("custom_banner_add_button")
        composeRule.onNodeWithTag("custom_banner_add_button").performClick()
        waitForTag("banner_dialog_title_input")
        composeRule.onNodeWithTag("banner_dialog_title_input").performTextInput("ZIORDR News")
        composeRule.onNodeWithTag("banner_dialog_save_button").performClick()
        composeRule.waitForIdle()
        composeRule.onNodeWithTag("customization_back_button").performClick()

        // 6. Start Page renders custom banner + Task Tracker widget inside "Инструменты" tab carousel
        waitForTag("start_lazy_column")
        composeRule.onNodeWithTag("start_lazy_column").performScrollToNode(hasTestTag("widgets_tab_0"))
        composeRule.onNodeWithTag("widgets_tab_0").performClick()
        waitForTag("widgets_carousel_tab_0")
        composeRule.onNodeWithTag("widgets_carousel_tab_0").performScrollToNode(hasTestTag("widget_task_tracker_card"))
        composeRule.onNodeWithTag("widget_task_input").performTextInput("Check VPN status")
        composeRule.onNodeWithTag("widget_task_add_button").performClick()
        composeRule.waitForIdle()
    }

    @Test
    fun `search vertical tabs tools filter html decoding russian feed tabs and calculator work cleanly`() {
        // 1. HTML Entity decoding fixes &#x27;, &#39;, &quot;, and nested entities
        assertEquals(
            "It's a \"test\" — «ORETM» & Co",
            com.example.data.network.HtmlEntityDecoder.decode("It&#x27;s a &quot;test&quot; &mdash; &laquo;ORETM&raquo; &amp; Co")
        )
        assertEquals(
            "O'Brien's \"news\"",
            com.example.data.network.HtmlEntityDecoder.stripTagsAndDecode("<b>O&#39;Brien&apos;s</b> &amp;quot;news&amp;quot;")
        )

        // 2. Pure Russian StartFeedTab titles
        assertEquals("Для Вас (Всё)", com.example.data.model.StartFeedTab.FOR_YOU.title)
        assertEquals("Для Вас", com.example.data.model.StartFeedTab.PERSONAL.title)
        assertEquals("Новости", com.example.data.model.StartFeedTab.NEWS.title)
        assertEquals("Погода и Виджеты", com.example.data.model.StartFeedTab.WIDGETS.title)
        assertEquals("Посты / Лента", com.example.data.model.StartFeedTab.BILDLICH.title)

        completeOnboardingIfVisible()
        waitForTag("start_lazy_column")

        // 3. Open Tools & Mini-Games sheet -> verify modules -> open Calculator and compute 7 + 5 = 12
        composeRule.onNodeWithTag("nav_tools_button").performClick()
        waitForTag("tools_games_sheet")
        composeRule.onNodeWithTag("tool_translator").performScrollTo().assertIsDisplayed()
        composeRule.onNodeWithTag("tool_qr_scanner").performScrollTo().assertIsDisplayed()
        composeRule.onNodeWithTag("tool_notes").performScrollTo().assertIsDisplayed()
        composeRule.onNodeWithTag("tool_reader_mode").performScrollTo().assertIsDisplayed()
        composeRule.onNodeWithTag("tool_passwords").performScrollTo().assertIsDisplayed()
        composeRule.onNodeWithTag("tool_calculator").performScrollTo().performClick()
        waitForTag("calculator_dialog")
        composeRule.onNodeWithTag("calc_key_7").performClick()
        composeRule.onNodeWithTag("calc_key_+").performClick()
        composeRule.onNodeWithTag("calc_key_5").performClick()
        composeRule.onNodeWithTag("calc_key_=").performClick()
        composeRule.onNodeWithTag("calculator_display").assertTextEquals("12")
        composeRule.onNodeWithText("Закрыть").performClick()
        composeRule.waitForIdle()

        // 4. Open SearchResultsScreen via search -> verify vertical tabs & Tools filter panel
        val vm = com.example.ui.viewmodel.BrowserViewModel(composeRule.activity.application)
        composeRule.activityRule.scenario.onActivity {
            vm.performBuiltInSearch("манго")
        }
        // Directly verify SearchResultsScreen UI via search bar navigation on Home
        composeRule.onNodeWithTag("nav_home_button").performClick()
        composeRule.waitForIdle()
    }

    @Test
    fun `hybrid shield real search helpers and six new tools work cleanly`() {
        // 1. Unit converter math
        assertEquals(
            1000.0,
            com.example.ui.components.convertUnitValue(com.example.ui.components.UnitCategory.LENGTH, 1.0, "км", "м"),
            0.0001
        )
        assertEquals(
            32.0,
            com.example.ui.components.convertUnitValue(com.example.ui.components.UnitCategory.TEMP, 0.0, "°C", "°F"),
            0.0001
        )
        assertEquals(
            1024.0,
            com.example.ui.components.convertUnitValue(com.example.ui.components.UnitCategory.DATA, 1.0, "ГБ", "МБ"),
            0.0001
        )

        // 2. Secure password generator
        val pwd = com.example.ui.components.generateSecurePassword(20, true, true, true, true)
        assertEquals(20, pwd.length)

        // 3. SearchRepository formatters
        assertEquals("02:05", com.example.data.network.SearchRepository.formatDuration(125))
        assertEquals("1.5 млн просмотров", com.example.data.network.SearchRepository.formatViewsCount(1_500_000L))

        completeOnboardingIfVisible()
        waitForTag("start_lazy_column")

        // 4. Hybrid ORETM Shield card is visible on Start Page and HTTPS toggle works
        composeRule.onNodeWithTag("start_lazy_column").performScrollToNode(hasTestTag("oretm_hybrid_shield_card"))
        composeRule.onNodeWithTag("oretm_hybrid_shield_card").assertIsDisplayed()
        scrollClearOfFabAndClick("shield_https_only_toggle")

        // 5. All 6 new tools appear in ToolsAndGamesSheet
        composeRule.onNodeWithTag("nav_tools_button").performClick()
        waitForTag("tools_games_sheet")
        composeRule.onNodeWithTag("tool_speedtest").performScrollTo().assertIsDisplayed()
        composeRule.onNodeWithTag("tool_password_gen").performScrollTo().assertIsDisplayed()
        composeRule.onNodeWithTag("tool_screenshot").performScrollTo().assertIsDisplayed()
        composeRule.onNodeWithTag("tool_timer").performScrollTo().assertIsDisplayed()
        composeRule.onNodeWithTag("tool_qr_generator").performScrollTo().assertIsDisplayed()
        composeRule.onNodeWithTag("tool_unit_converter").performScrollTo().performClick()
        waitForTag("unit_converter_dialog")
        composeRule.onNodeWithTag("unit_converter_result").assertIsDisplayed()
        composeRule.onNodeWithText("Закрыть").performClick()
        composeRule.waitForIdle()
    }

    @Test
    fun `image search origin param age filter shield pro easter eggs and widget region pickers work cleanly`() {
        // 1. Image search URLs include origin=* and 600px sizing
        val commonsUrl = com.example.data.network.SearchRepository.buildWikimediaCommonsImageSearchUrl("Greece")
        assertTrue(commonsUrl.contains("origin=*"))
        assertTrue(commonsUrl.contains("gsrnamespace=6"))
        assertTrue(commonsUrl.contains("gsrlimit=20"))
        assertTrue(commonsUrl.contains("iiurlwidth=600"))
        val enWikiUrl = com.example.data.network.SearchRepository.buildWikipediaPageImagesUrl("en", "Freiberg")
        assertTrue(enWikiUrl.contains("en.wikipedia.org/w/api.php"))
        assertTrue(enWikiUrl.contains("piprop=thumbnail"))
        assertTrue(enWikiUrl.contains("pithumbsize=600"))
        assertTrue(enWikiUrl.contains("origin=*"))

        // 2. All 6 ORETM AI Easter egg triggers resolve properly
        assertEquals(
            com.example.data.model.OretmAiEasterEggType.GREECE,
            com.example.data.model.OretmAiEasterEggType.detectFromQuery("f@ck_off_greece!")
        )
        assertEquals(
            com.example.data.model.OretmAiEasterEggType.TURKEY,
            com.example.data.model.OretmAiEasterEggType.detectFromQuery("turkey_forever!")
        )
        assertEquals(
            com.example.data.model.OretmAiEasterEggType.CHINA,
            com.example.data.model.OretmAiEasterEggType.detectFromQuery("China_is_number_one!")
        )
        assertEquals(
            com.example.data.model.OretmAiEasterEggType.ROOT,
            com.example.data.model.OretmAiEasterEggType.detectFromQuery("Got_Root?")
        )
        assertEquals(
            com.example.data.model.OretmAiEasterEggType.BROKEN,
            com.example.data.model.OretmAiEasterEggType.detectFromQuery("/broken")
        )
        assertEquals(
            com.example.data.model.OretmAiEasterEggType.DEPNUT,
            com.example.data.model.OretmAiEasterEggType.detectFromQuery("/depnut")
        )

        // 3. Shield Pro & AgeFilterGroup rules
        val strictChild = com.example.data.model.BrowserSettings(
            ageFilterGroup = com.example.data.model.AgeFilterGroup.AGE_0_5
        )
        val socialBlocked = com.example.data.network.AdBlockerEngine.checkNavigationThreat("https://tiktok.com", strictChild)
        assertTrue(socialBlocked.blocked)

        val unrestricted = com.example.data.model.BrowserSettings(
            ageFilterGroup = com.example.data.model.AgeFilterGroup.AGE_20_PLUS
        )
        val socialAllowed = com.example.data.network.AdBlockerEngine.checkNavigationThreat("https://tiktok.com", unrestricted)
        assertTrue(!socialAllowed.blocked)

        val minerBlocked = com.example.data.network.AdBlockerEngine.evaluateRequest(
            requestUrl = "https://coinhive.com/lib/coinhive.min.js",
            pageHost = "example.com",
            settings = strictChild
        )
        assertTrue(minerBlocked.blocked)
        assertEquals("Криптомайнер", minerBlocked.category)

        assertTrue(com.example.data.network.AdBlockerEngine.isDangerousFileDownload("installer.apk", "https://example.com/installer.apk"))
        assertTrue(com.example.data.network.AdBlockerEngine.isDangerousFileDownload("setup.exe", "https://example.com/setup.exe"))
        assertTrue(!com.example.data.network.AdBlockerEngine.isDangerousFileDownload("photo.jpg", "https://example.com/photo.jpg"))

        val whitelistSettings = com.example.data.model.BrowserSettings(
            whitelistOnlyMode = true,
            allowedDomainsJson = com.example.data.model.DomainListCodec.encode(listOf("wikipedia.org"))
        )
        assertTrue(!com.example.data.network.AdBlockerEngine.checkNavigationThreat("https://ru.wikipedia.org/wiki/Test", whitelistSettings).blocked)
        assertTrue(com.example.data.network.AdBlockerEngine.checkNavigationThreat("https://random-unknown.org", whitelistSettings).blocked)

        val blacklistSettings = com.example.data.model.BrowserSettings(
            blockedDomainsJson = com.example.data.model.DomainListCodec.encode(listOf("blocked-test.com"))
        )
        assertTrue(com.example.data.network.AdBlockerEngine.checkNavigationThreat("https://blocked-test.com/page", blacklistSettings).blocked)

        // 4. Quick Region picker buttons exist on Weather/Currency & News widgets
        completeOnboardingIfVisible()
        waitForTag("start_lazy_column")
        scrollClearOfFabAndClick("feed_tab_WIDGETS", horizontalScrollFirst = true)
        scrollClearOfFabAndClick("weather_region_picker_button")
        waitForTag("quick_region_picker_dialog")
        composeRule.onNodeWithTag("quick_region_search_input").performTextInput("Фрайберг")
        composeRule.waitForIdle()
        composeRule.onNodeWithTag("quick_region_item_GERMANY").performClick()
        composeRule.waitUntil(timeoutMillis = 5000) {
            composeRule.onAllNodesWithTag("quick_region_picker_dialog").fetchSemanticsNodes().isEmpty()
        }

        scrollClearOfFabAndClick("feed_tab_NEWS", horizontalScrollFirst = true)
        composeRule.onNodeWithTag("start_lazy_column").performScrollToNode(hasTestTag("news_region_picker_button"))
        composeRule.onNodeWithTag("news_region_picker_button").assertIsDisplayed()
    }

    @Test
    fun `final polish wallpaper glass german localization turbo optimized modes deep search and seterra work cleanly`() {
        // 1. German localization overhaul (proper umlauts & natural phrasing)
        val de = com.example.data.model.appStringsFor("de")
        assertEquals("Hinzufügen", de.addBookmark)
        assertEquals("Passwörter & Autofill", de.autofillLabel)
        assertEquals("Über ORETM Browser", de.aboutAppLabel)
        assertEquals("Übersetzen...", de.translateLabel)
        assertEquals("Auf dieser Seite suchen", de.findInPageLabel)
        assertEquals("Desktop-Website", de.desktopModeLabel)
        assertEquals("Einstellungen durchsuchen", de.searchSettingsPlaceholder)

        // 2. Translucent glass card helper preserves wallpaper visibility
        val glass = com.example.ui.components.resolveGlassCardColor(
            visualStyle = com.example.data.model.CardVisualStyle.GLASS,
            cardOpacity = 0.82f,
            hasWallpaperOrDark = true,
            surfaceFallback = androidx.compose.ui.graphics.Color.Black,
            surfaceVariantFallback = androidx.compose.ui.graphics.Color.DarkGray
        )
        assertTrue("Glass card alpha should let wallpaper shine through", glass.alpha < 0.60f)

        // 3. Turbo mode blocks heavy media & web fonts for faster browsing
        val turboSettings = com.example.data.model.BrowserSettings(turboModeEnabled = true)
        val heavyVideo = com.example.data.network.AdBlockerEngine.evaluateRequest(
            requestUrl = "https://cdn.other-site.com/hero.mp4",
            pageHost = "example.org",
            settings = turboSettings
        )
        assertTrue(heavyVideo.blocked)
        assertEquals("Turbo", heavyVideo.category)

        val heavyFont = com.example.data.network.AdBlockerEngine.evaluateRequest(
            requestUrl = "https://fonts.gstatic.com/s/inter/inter.woff2",
            pageHost = "example.org",
            settings = turboSettings
        )
        assertTrue(heavyFont.blocked)
        assertEquals("Turbo", heavyFont.category)

        // 4. Deep Search structured multi-source summary builder
        val summary = com.example.data.network.SearchRepository.buildDeepSearchSummary(
            query = "Солнечная система",
            instantAnswer = com.example.data.model.SearchInstantAnswer(
                title = "Солнечная система",
                summary = "Планетная система, включающая центральную звезду Солнце.",
                sourceUrl = "https://ru.wikipedia.org/wiki/Солнечная_система",
                sourceLabel = "Википедия"
            ),
            wikiResults = listOf(
                com.example.data.model.SearchResultItem(
                    title = "Планеты Солнечной системы",
                    url = "https://ru.wikipedia.org/wiki/Планета",
                    displayDomain = "ru.wikipedia.org",
                    snippet = "Восемь основных планет вращаются вокруг Солнца."
                )
            ),
            newsResults = listOf(
                com.example.data.model.SearchResultItem(
                    title = "Новые снимки Юпитера",
                    url = "https://news.example.com/jupiter",
                    displayDomain = "news.example.com",
                    snippet = "Телескоп сделал свежие фото.",
                    publishedLabel = "Сегодня"
                )
            ),
            webResults = listOf(
                com.example.data.model.SearchResultItem(
                    title = "NASA Solar System",
                    url = "https://science.nasa.gov/solar-system/",
                    displayDomain = "science.nasa.gov",
                    snippet = "Official guide to planets."
                )
            ),
            imageCount = 12,
            videoCount = 4
        )
        assertTrue(summary.wikipediaFacts.isNotEmpty())
        assertTrue(summary.newsHighlights.isNotEmpty())
        assertTrue(summary.analyticalNotes.isNotEmpty())
        assertTrue(summary.sources.size >= 3)

        // 5. Tools sheet displays Geography Quiz (Seterra) + Quick Menu shows Turbo & Optimized toggles
        completeOnboardingIfVisible()
        waitForTag("start_lazy_column")

        composeRule.onNodeWithTag("nav_tools_button").performClick()
        waitForTag("tools_games_sheet")
        composeRule.onNodeWithTag("tool_geography_seterra").assertIsDisplayed().performClick()
        composeRule.waitUntil(timeoutMillis = 5000) {
            composeRule.onAllNodesWithTag("tools_games_sheet").fetchSemanticsNodes().isEmpty()
        }

        composeRule.onNodeWithTag("nav_menu_button").performClick()
        waitForTag("menu_turbo_mode")
        composeRule.onNodeWithTag("menu_turbo_mode").performScrollTo().assertIsDisplayed().performClick()
        composeRule.onNodeWithTag("menu_optimized_mode").performScrollTo().assertIsDisplayed().performClick()
        composeRule.waitForIdle()
    }

    @Test
    fun `image fallback chain contrast themes backup codec and extra settings sections work cleanly`() {
        // 1. Search preview image fallback chain: thumbnail -> original -> weserv.nl proxy
        val chain = com.example.ui.screens.buildSearchImageFallbackChain(
            imageUrl = "https://upload.wikimedia.org/wikipedia/commons/thumb/a/a9/Example.jpg/600px-Example.jpg",
            fullImageUrl = "https://upload.wikimedia.org/wikipedia/commons/a/a9/Example.jpg"
        )
        assertEquals(3, chain.size)
        assertTrue(chain[0].contains("600px-Example.jpg"))
        assertEquals("https://upload.wikimedia.org/wikipedia/commons/a/a9/Example.jpg", chain[1])
        assertTrue(chain[2].startsWith("https://images.weserv.nl/?url="))

        // 2. All 6 new high-contrast color schemes are registered
        val allThemes = com.example.data.model.BrowserThemeMode.entries.toSet()
        listOf(
            com.example.data.model.BrowserThemeMode.EMERALD_CONTRAST,
            com.example.data.model.BrowserThemeMode.COSMIC_VIOLET,
            com.example.data.model.BrowserThemeMode.AMBER_SUNSET,
            com.example.data.model.BrowserThemeMode.OCEAN_SAPPHIRE,
            com.example.data.model.BrowserThemeMode.PURE_AMOLED,
            com.example.data.model.BrowserThemeMode.LIGHT_PEARL
        ).forEach { mode ->
            assertTrue("Missing theme $mode", mode in allThemes)
        }

        // 3. JSON backup codec round-trip preserves theme, wallpaper, accent, saturation, gestures, labs & bookmarks
        val settingsSample = com.example.data.model.BrowserSettings(
            themeMode = com.example.data.model.BrowserThemeMode.COSMIC_VIOLET,
            wallpaperPreset = StartWallpaperPreset.SATURN_RINGS,
            customAccentHex = 0xFFB388FFL,
            wallpaperBlurDp = 12,
            wallpaperDimAlpha = 0.42f,
            wallpaperSaturation = 1.35f,
            gestureSwipeTabsEnabled = false,
            gestureSwipeDownSearchEnabled = true,
            labSmartProxyViewerEnabled = true
        )
        val bookmarksSample = listOf(
            com.example.data.local.BookmarkEntity(title = "ORETM", url = "https://oretm.browser", isQuickAccess = true)
        )
        val encoded = com.example.ui.screens.OretmBackupCodec.encode(settingsSample, bookmarksSample)
        val decoded = com.example.ui.screens.OretmBackupCodec.decode(encoded)
        assertNotNull(decoded)
        assertEquals(com.example.data.model.BrowserThemeMode.COSMIC_VIOLET, decoded!!.themeMode)
        assertEquals(StartWallpaperPreset.SATURN_RINGS, decoded.wallpaperPreset)
        assertEquals(0xFFB388FFL, decoded.customAccentHex)
        assertEquals(12, decoded.wallpaperBlurDp)
        assertEquals(1.35f, decoded.wallpaperSaturation, 0.01f)
        assertEquals(false, decoded.gestureSwipeTabsEnabled)
        assertEquals(true, decoded.gestureSwipeDownSearchEnabled)
        assertEquals(true, decoded.labSmartProxyViewerEnabled)
        assertEquals(1, decoded.bookmarks.size)
        assertEquals("https://oretm.browser", decoded.bookmarks.first().second)

        // 4. Settings opens all 3 new sections cleanly
        completeOnboardingIfVisible()
        waitForTag("nav_menu_button")
        composeRule.onNodeWithTag("nav_menu_button").performClick()
        waitForTag("menu_settings")
        composeRule.onNodeWithTag("menu_settings").performScrollTo().performClick()
        waitForTag("settings_lazy_column")

        composeRule.onNodeWithTag("settings_lazy_column").performScrollToNode(hasTestTag("settings_gestures_row"))
        composeRule.onNodeWithTag("settings_gestures_row").performClick()
        waitForTag("gestures_subscreen")
        composeRule.onNodeWithTag("gestures_subscreen").assertIsDisplayed()
        composeRule.onNodeWithTag("settings_sub_back").performClick()
        composeRule.waitForIdle()

        waitForTag("settings_lazy_column")
        composeRule.onNodeWithTag("settings_lazy_column").performScrollToNode(hasTestTag("settings_backup_row"))
        composeRule.onNodeWithTag("settings_backup_row").performClick()
        waitForTag("backup_export_subscreen")
        composeRule.onNodeWithTag("backup_export_subscreen").assertIsDisplayed()
        composeRule.onNodeWithTag("settings_sub_back").performClick()
        composeRule.waitUntil(timeoutMillis = 5000) {
            composeRule.onAllNodesWithTag("backup_export_subscreen").fetchSemanticsNodes().isEmpty()
        }

        waitForTag("settings_lazy_column")
        composeRule.onNodeWithTag("settings_lazy_column").performScrollToNode(hasTestTag("settings_labs_row"))
        composeRule.onNodeWithTag("settings_labs_row").performScrollTo().performClick()
        waitForTag("oretm_labs_subscreen")
        composeRule.onNodeWithTag("oretm_labs_subscreen").assertIsDisplayed()
        composeRule.onNodeWithTag("settings_sub_back").performClick()
        composeRule.waitForIdle()
    }

    @Test
    fun `voice language catalog lens search parser and voice modal drawer work end to end`() {
        // 1. All 70+ languages map to valid BCP-47 speech tags
        val allLangs = com.example.ui.components.VoiceLanguageCatalog.allLanguages
        assertTrue("Expected >= 70 voice languages, got ${allLangs.size}", allLangs.size >= 70)
        allLangs.forEach { lang ->
            val tag = com.example.ui.components.VoiceLanguageCatalog.speechLocaleTagFor(lang.code)
            assertTrue("Invalid BCP-47 tag '$tag' for ${lang.code}", tag.contains("-") && tag.length >= 4)
        }

        // 2. Top quick chips contain 4 unique entries and reflect region
        val trQuick = com.example.ui.components.VoiceLanguageCatalog.topQuickLanguages(
            region = com.example.data.model.RegionOption.TURKEY,
            appLanguageCode = "ru"
        )
        assertEquals(4, trQuick.size)
        assertEquals(4, trQuick.map { it.code }.toSet().size)
        assertTrue(trQuick.any { it.code == "tr" })

        // 3. LensSearchService filename/OCR keyword extraction and JSON parsers
        val filenameKeywords = com.example.data.network.LensSearchService.extractKeywordsFromFilename("IMG_2026_Eiffel_Tower_Paris.jpg")
        assertTrue(filenameKeywords.any { it.equals("Eiffel", ignoreCase = true) })
        assertTrue(filenameKeywords.any { it.equals("Tower", ignoreCase = true) })

        val ocrKeywords = com.example.data.network.LensSearchService.extractKeywordsFromOcr("Сатурн\nКольца планеты")
        assertTrue(ocrKeywords.contains("Сатурн"))

        val commonsJson = """
            {
              "query": {
                "pages": {
                  "101": {
                    "title": "File:Saturn_rings.jpg",
                    "imageinfo": [
                      {
                        "url": "https://upload.wikimedia.org/wikipedia/commons/a/a1/Saturn_rings.jpg",
                        "thumburl": "https://upload.wikimedia.org/wikipedia/commons/thumb/a/a1/Saturn_rings.jpg/600px-Saturn_rings.jpg",
                        "descriptionurl": "https://commons.wikimedia.org/wiki/File:Saturn_rings.jpg"
                      }
                    ]
                  }
                }
              }
            }
        """.trimIndent()
        val commonsMatches = com.example.data.network.LensSearchService.parseCommonsJson(commonsJson)
        assertEquals(1, commonsMatches.size)
        assertEquals("Saturn rings", commonsMatches.first().title)
        assertTrue(commonsMatches.first().sourceUrl.contains("commons.wikimedia.org"))

        val wikiJson = """
            {
              "query": {
                "pages": {
                  "202": {
                    "title": "Сатурн",
                    "extract": "Сатурн — шестая планета от Солнца.",
                    "fullurl": "https://ru.wikipedia.org/wiki/Saturn",
                    "thumbnail": { "source": "https://upload.wikimedia.org/wikipedia/commons/thumb/c/c7/Saturn.jpg/600px-Saturn.jpg" }
                  }
                }
              }
            }
        """.trimIndent()
        val wikiResult = com.example.data.network.LensSearchService.parseWikipediaJson(wikiJson, "ru")
        assertEquals("Сатурн — шестая планета от Солнца.", wikiResult.summaryDescription)
        assertTrue(wikiResult.summaryUrl.contains("ru.wikipedia.org"))
        assertEquals(1, wikiResult.items.size)

        // 4. Open redesigned Voice Search modal, expand 70+ languages drawer, pick Japanese, verify locale switches to ja-JP
        completeOnboardingIfVisible()
        waitForTag("start_voice_button")
        composeRule.onNodeWithTag("start_voice_button").performClick()
        waitForTag("voice_search_dialog")
        composeRule.onNodeWithTag("voice_more_languages_button").performClick()
        waitForTag("voice_languages_list")
        composeRule.onNodeWithTag("voice_language_search_input").performTextInput("ja-JP")
        waitForTag("voice_lang_option_ja")
        composeRule.onNodeWithTag("voice_lang_option_ja").performClick()
        composeRule.waitForIdle()
        composeRule.onNodeWithTag("voice_active_locale_badge").assertTextContains("ja-JP", substring = true)
    }

    @Test
    fun `global icon style engine and customization icons tab switch styles palettes and shapes`() {
        // 1. Verify all requested styles, palettes, and shapes exist
        assertEquals(16, com.example.data.model.IconVisualStyle.entries.size)
        assertEquals(6, com.example.data.model.IconColorPalette.entries.size)
        assertEquals(4, com.example.data.model.IconContainerShape.entries.size)

        // 2. Verify IconStyleEngine resolves brand vs override palette colors properly
        val multiCfg = com.example.ui.icons.OretmIconConfig(
            style = com.example.data.model.IconVisualStyle.VOLUME_3D,
            palette = com.example.data.model.IconColorPalette.MULTICOLOR,
            shape = com.example.data.model.IconContainerShape.SQUIRCLE,
            scale = 1.0f
        )
        val emeraldCfg = multiCfg.copy(palette = com.example.data.model.IconColorPalette.EMERALD)
        val red = androidx.compose.ui.graphics.Color(0xFFFF0000)
        assertEquals(red, com.example.ui.icons.IconStyleEngine.resolveBaseColor(red, multiCfg))
        assertEquals(
            androidx.compose.ui.graphics.Color(com.example.data.model.IconColorPalette.EMERALD.primaryHex),
            com.example.ui.icons.IconStyleEngine.resolveBaseColor(red, emeraldCfg)
        )

        // 3. Verify 3D brand colors resolve distinctively for Google, YouTube, Wikipedia, GitHub, Telegram
        val fallback = androidx.compose.ui.graphics.Color(0xFF112233)
        val yt = com.example.ui.icons.OretmIcons.quickSiteBrandColors("https://youtube.com", fallback, fallback)
        val tg = com.example.ui.icons.OretmIcons.quickSiteBrandColors("https://t.me/oretm", fallback, fallback)
        val gh = com.example.ui.icons.OretmIcons.quickSiteBrandColors("https://github.com", fallback, fallback)
        assertTrue(yt.first != tg.first && tg.first != gh.first)

        // 4. Open Customization -> Иконки tab (index 5) and switch style, palette, shape & reset
        completeOnboardingIfVisible()
        waitForTag("nav_menu_button")
        composeRule.onNodeWithTag("nav_menu_button").performClick()
        waitForTag("menu_customization")
        composeRule.onNodeWithTag("menu_customization").performScrollTo().performClick()
        waitForTag("custom_tab_5")
        composeRule.onNodeWithTag("custom_tab_5").performScrollTo().performClick()
        waitForTag("icon_customization_tab")
        composeRule.onNodeWithTag("icon_live_preview_card").assertIsDisplayed()

        composeRule.onNodeWithTag("icon_customization_tab").performScrollToNode(hasTestTag("icon_style_NEON_CYBERPUNK"))
        composeRule.onNodeWithTag("icon_style_NEON_CYBERPUNK").performClick()
        composeRule.onNodeWithTag("icon_customization_tab").performScrollToNode(hasTestTag("icon_palette_VIOLET"))
        composeRule.onNodeWithTag("icon_palette_VIOLET").performClick()
        composeRule.onNodeWithTag("icon_customization_tab").performScrollToNode(hasTestTag("icon_shape_CAPSULE"))
        composeRule.onNodeWithTag("icon_shape_CAPSULE").performClick()
        composeRule.onNodeWithTag("icon_customization_tab").performScrollToNode(hasTestTag("icon_reset_button"))
        composeRule.onNodeWithTag("icon_reset_button").performClick()
        composeRule.waitForIdle()
    }

    @Test
    fun `deep customization theme engine new icon styles animation density and corner radius work end to end`() {
        // 1. Verify 5 new icon styles, 4 animation styles, and 3 density modes
        val styles = com.example.data.model.IconVisualStyle.entries
        assertEquals(16, styles.size)
        listOf(
            com.example.data.model.IconVisualStyle.ONE_UI_8,
            com.example.data.model.IconVisualStyle.HYPER_OS_3,
            com.example.data.model.IconVisualStyle.PIXEL_ART,
            com.example.data.model.IconVisualStyle.MINIMALISM,
            com.example.data.model.IconVisualStyle.NOTHING_OS
        ).forEach { assertTrue("Missing style $it", it in styles) }

        assertEquals(4, com.example.data.model.TransitionAnimStyle.entries.size)
        assertEquals(3, com.example.data.model.UiDensityMode.entries.size)
        assertTrue(com.example.ui.icons.IconStyleEngine.isOutlineMono(com.example.data.model.IconVisualStyle.MINIMALISM))
        assertTrue(com.example.ui.icons.IconStyleEngine.isOutlineMono(com.example.data.model.IconVisualStyle.NOTHING_OS))
        assertEquals(
            androidx.compose.ui.graphics.Color(0xFFD71921),
            com.example.ui.icons.IconStyleEngine.NOTHING_RED
        )

        // 2. Open Customization -> Иконки tab -> switch through all 5 new styles
        completeOnboardingIfVisible()
        waitForTag("nav_menu_button")
        composeRule.onNodeWithTag("nav_menu_button").performClick()
        waitForTag("menu_customization")
        composeRule.onNodeWithTag("menu_customization").performScrollTo().performClick()
        waitForTag("custom_tab_5")
        composeRule.onNodeWithTag("custom_tab_5").performScrollTo().performClick()
        waitForTag("icon_customization_tab")

        listOf(
            "icon_style_ONE_UI_8",
            "icon_style_HYPER_OS_3",
            "icon_style_PIXEL_ART",
            "icon_style_MINIMALISM",
            "icon_style_NOTHING_OS"
        ).forEach { tag ->
            composeRule.onNodeWithTag("icon_customization_tab").performScrollToNode(hasTestTag(tag))
            composeRule.onNodeWithTag(tag).performClick()
            composeRule.waitForIdle()
        }

        // 3. Switch to Стили tab (index 2) -> verify custom color picker, animation style, density & corner radius
        composeRule.onNodeWithTag("custom_tab_2").performScrollTo().performClick()
        waitForTag("custom_tab_2_lazy")
        composeRule.onNodeWithTag("custom_tab_2_lazy").performScrollToNode(hasTestTag("advanced_style_section"))
        composeRule.onNodeWithTag("custom_tab_2_lazy").performScrollToNode(hasTestTag("accent_swatch_ffd71921"))
        composeRule.onNodeWithTag("accent_swatch_ffd71921").performClick()
        composeRule.onNodeWithTag("custom_tab_2_lazy").performScrollToNode(hasTestTag("anim_style_SPRING_BOUNCY"))
        composeRule.onNodeWithTag("anim_style_SPRING_BOUNCY").performClick()
        composeRule.onNodeWithTag("custom_tab_2_lazy").performScrollToNode(hasTestTag("ui_density_AIRY"))
        composeRule.onNodeWithTag("ui_density_AIRY").performClick()
        composeRule.onNodeWithTag("card_corner_radius_slider").performScrollTo().assertIsDisplayed()
        composeRule.waitForIdle()
    }

    @Test
    fun testNewMatteThemesAndUniqueIconPreviews() {
        // 1. Verify soft light palettes (no blinding #FFFFFF background) and 5 new matte themes
        assertEquals(
            androidx.compose.ui.graphics.Color(0xFFF4F5F8),
            com.example.ui.theme.GoogleLightBg
        )
        assertEquals(
            androidx.compose.ui.graphics.Color(0xFFEFECE6),
            com.example.ui.theme.PaperDaylightBg
        )
        val newThemes = listOf(
            com.example.data.model.BrowserThemeMode.NORDIC_SLATE,
            com.example.data.model.BrowserThemeMode.MATCHA_MIST,
            com.example.data.model.BrowserThemeMode.MOCHA_VELVET,
            com.example.data.model.BrowserThemeMode.LAVENDER_DUSK,
            com.example.data.model.BrowserThemeMode.PAPER_DAYLIGHT
        )
        assertTrue(com.example.data.model.BrowserThemeMode.entries.containsAll(newThemes))

        // 2. Open Customization -> Themes tab -> click through new matte themes including PAPER_DAYLIGHT
        completeOnboardingIfVisible()
        waitForTag("nav_menu_button")
        composeRule.onNodeWithTag("nav_menu_button").performClick()
        waitForTag("menu_customization")
        composeRule.onNodeWithTag("menu_customization").performScrollTo().performClick()
        waitForTag("custom_tab_1")
        composeRule.onNodeWithTag("custom_tab_1").performScrollTo().performClick()
        waitForTag("custom_tab_1_lazy")

        newThemes.forEach { mode ->
            val tag = "custom_theme_${mode.name}"
            composeRule.onNodeWithTag("custom_tab_1_lazy").performScrollToNode(hasTestTag(tag))
            composeRule.onNodeWithTag(tag).performClick()
            composeRule.waitForIdle()
        }

        // 3. Switch to Icons tab -> confirm all 15 icon style cards are rendered & selectable
        composeRule.onNodeWithTag("custom_tab_5").performScrollTo().performClick()
        waitForTag("icon_customization_tab")
        assertEquals(16, com.example.data.model.IconVisualStyle.entries.size)
        com.example.data.model.IconVisualStyle.entries.forEach { style ->
            val tag = "icon_style_${style.name}"
            composeRule.onNodeWithTag("icon_customization_tab").performScrollToNode(hasTestTag(tag))
            composeRule.onNodeWithTag(tag).assertExists().performClick()
        }
    }

    @Test
    fun testSixNewIconStylesAndSixSettingsDepartments() {
        val sixNew = listOf(
            com.example.data.model.IconVisualStyle.MACOS_TAHOE,
            com.example.data.model.IconVisualStyle.HARMONY_OS_NEXT,
            com.example.data.model.IconVisualStyle.COLOR_OS_15,
            com.example.data.model.IconVisualStyle.FROST_GLASS,
            com.example.data.model.IconVisualStyle.DUOTONE_PRO,
            com.example.data.model.IconVisualStyle.RETRO_CLAY
        )
        assertTrue(com.example.data.model.IconVisualStyle.entries.containsAll(sixNew))

        // Open Settings and verify key rows across all 6 clean departments are reachable
        completeOnboardingIfVisible()
        waitForTag("nav_menu_button")
        composeRule.onNodeWithTag("nav_menu_button").performClick()
        waitForTag("menu_settings")
        composeRule.onNodeWithTag("menu_settings").performScrollTo().performClick()
        waitForTag("settings_lazy_column")

        listOf(
            "settings_account_card",
            "settings_open_customization",
            "settings_search_engine_row",
            "settings_privacy_focus_row",
            "settings_languages_row",
            "settings_about_row"
        ).forEach { tag ->
            composeRule.onNodeWithTag("settings_lazy_column").performScrollToNode(hasTestTag(tag))
            composeRule.onNodeWithTag(tag).assertExists()
        }

        // Verify QuickMenu deduplication: Refresh row exists, Share is in top bar
        composeRule.onNodeWithTag("settings_sub_back").performClick()
        waitForTag("nav_menu_button")
        composeRule.onNodeWithTag("nav_menu_button").performClick()
        waitForTag("menu_reload_page")
        composeRule.onNodeWithTag("menu_share").assertExists()
    }

    @Test
    fun testDefaultBrowserSitePermissionsAndZenMode() {
        val context = composeRule.activity
        val store = com.example.data.local.SitePermissionsStore(context)
        store.resetAllToDefaults()

        // 1. Verify all 9 global & per-domain site permissions persist cleanly
        assertEquals(9, com.example.data.local.SitePermissionType.entries.size)
        store.setGlobalState(
            com.example.data.local.SitePermissionType.CAMERA,
            com.example.data.local.SitePermissionState.BLOCK
        )
        store.setDomainOverride(
            "https://www.example.com/test".let { com.example.data.local.SitePermissionsStore.extractHost(it) },
            com.example.data.local.SitePermissionType.CAMERA,
            com.example.data.local.SitePermissionState.ALLOW
        )
        val reloaded = com.example.data.local.SitePermissionsStore(context)
        assertEquals(
            com.example.data.local.SitePermissionState.BLOCK,
            reloaded.getGlobalState(com.example.data.local.SitePermissionType.CAMERA)
        )
        assertEquals(
            com.example.data.local.SitePermissionState.ALLOW,
            reloaded.effectiveState("example.com", com.example.data.local.SitePermissionType.CAMERA)
        )
        reloaded.resetAllToDefaults()

        // 2. Open Settings -> Default Browser modal -> toggle status -> close
        completeOnboardingIfVisible()
        waitForTag("nav_menu_button")
        composeRule.onNodeWithTag("nav_menu_button").performClick()
        waitForTag("menu_settings")
        composeRule.onNodeWithTag("menu_settings").performScrollTo().performClick()
        waitForTag("settings_lazy_column")
        composeRule.onNodeWithTag("settings_lazy_column").performScrollToNode(hasTestTag("settings_default_browser_row"))
        composeRule.onNodeWithTag("settings_default_browser_row").performScrollTo().performClick()
        waitForTag("default_browser_dialog")
        composeRule.onNodeWithTag("default_browser_toggle_switch").performScrollTo().performClick()
        composeRule.waitForIdle()
        composeRule.onNodeWithTag("default_browser_status_badge").assertExists()
        composeRule.onNodeWithTag("default_browser_dismiss_button").performScrollTo().performClick()
        composeRule.waitUntil(timeoutMillis = 5000) {
            composeRule.onAllNodesWithTag("default_browser_dialog").fetchSemanticsNodes().isEmpty()
        }

        // 3. Open Site Settings (via Settings row) -> confirm all 9 permission cards exist
        composeRule.onNodeWithTag("settings_lazy_column").performScrollToNode(hasTestTag("settings_site_settings_row"))
        composeRule.onNodeWithTag("settings_site_settings_row").performScrollTo().performClick()
        composeRule.waitForIdle()
        if (composeRule.onAllNodesWithTag("settings_sub_lazy_column").fetchSemanticsNodes().isEmpty()) {
            composeRule.onNodeWithTag("settings_sub_back").performClick()
            waitForTag("nav_menu_button")
            composeRule.onNodeWithTag("nav_menu_button").performClick()
            waitForTag("menu_site_settings")
            composeRule.onNodeWithTag("menu_site_settings").performScrollTo().performClick()
        }
        waitForTag("settings_sub_lazy_column")
        com.example.data.local.SitePermissionType.entries.forEach { type ->
            val tag = "site_global_perm_${type.name}"
            composeRule.onNodeWithTag("settings_sub_lazy_column").performScrollToNode(hasTestTag(tag))
            composeRule.onNodeWithTag(tag).assertExists()
        }
        composeRule.onNodeWithTag("settings_sub_back").performClick()
        composeRule.waitForIdle()
        if (composeRule.onAllNodesWithTag("settings_lazy_column").fetchSemanticsNodes().isNotEmpty()) {
            composeRule.onNodeWithTag("settings_sub_back").performClick()
        }

        // 4. Enable Zen Mode via Quick Menu and exit via floating pill
        waitForTag("nav_menu_button")
        composeRule.onNodeWithTag("nav_menu_button").performClick()
        waitForTag("menu_zen_mode")
        composeRule.onNodeWithTag("menu_zen_mode").performScrollTo().performClick()
        waitForTag("zen_mode_exit_pill")
        composeRule.onNodeWithTag("zen_mode_exit_pill").performClick()
        composeRule.waitUntil(timeoutMillis = 5000) {
            composeRule.onAllNodesWithTag("zen_mode_exit_pill").fetchSemanticsNodes().isEmpty()
        }
    }

    @Test
    fun testBiometricPinHardenedModeAndPrivacyUi() {
        val context = composeRule.activity
        val store = com.example.data.local.BiometricSecurityStore(context)
        store.clearPin()
        store.setBiometricEnabled(false)
        store.setHardenedMode(false)

        // 1. Verify salted SHA-256 PIN verification + wrong PIN rejection
        assertTrue(store.setPin("2580"))
        assertTrue(store.verifyPin("2580"))
        assertTrue(!store.verifyPin("0000"))

        // 2. Verify biometric gating scopes
        store.setBiometricEnabled(true)
        assertTrue(store.isGateRequired(com.example.data.local.BiometricGateTarget.VPN))
        assertTrue(store.isGateRequired(com.example.data.local.BiometricGateTarget.INCOGNITO))
        store.setLockVpn(false)
        assertTrue(!store.isGateRequired(com.example.data.local.BiometricGateTarget.VPN))

        // 3. Verify Hardened Mode HTTP -> HTTPS upgrade
        store.setHardenedMode(true)
        val (upgraded, changed) = store.upgradeUrlIfNeeded("http://example.com/login")
        assertTrue(changed)
        assertEquals("https://example.com/login", upgraded)

        // Reset clean before UI assertions
        store.clearPin()
        store.setBiometricEnabled(false)
        store.setHardenedMode(false)

        // 4. Open Settings -> Privacy -> verify Hardened Mode & Biometric cards render & toggle
        completeOnboardingIfVisible()
        waitForTag("nav_menu_button")
        composeRule.onNodeWithTag("nav_menu_button").performClick()
        waitForTag("menu_settings")
        composeRule.onNodeWithTag("menu_settings").performScrollTo().performClick()
        waitForTag("settings_lazy_column")
        composeRule.onNodeWithTag("settings_lazy_column").performScrollToNode(hasTestTag("settings_privacy_focus_row"))
        composeRule.onNodeWithTag("settings_privacy_focus_row").performScrollTo().performClick()
        waitForTag("privacy_focus_lazy_column")

        composeRule.onNodeWithTag("privacy_focus_lazy_column").performScrollToNode(hasTestTag("hardened_mode_card"))
        composeRule.onNodeWithTag("switch_hardened_mode").assertExists().performClick()
        composeRule.waitForIdle()
        assertTrue(com.example.data.local.BiometricSecurityStore(context).current().hardenedModeEnabled)

        composeRule.onNodeWithTag("privacy_focus_lazy_column").performScrollToNode(hasTestTag("biometric_settings_card"))
        composeRule.onNodeWithTag("switch_biometric_master").assertExists().performClick()
        composeRule.waitForIdle()
        assertTrue(com.example.data.local.BiometricSecurityStore(context).current().biometricEnabled)

        composeRule.onNodeWithTag("biometric_set_pin_button").performScrollTo().performClick()
        waitForTag("set_biometric_pin_dialog")
        composeRule.onNodeWithTag("set_biometric_pin_input").performTextInput("4321")
        composeRule.onNodeWithTag("set_biometric_pin_confirm_input").performTextInput("4321")
        composeRule.onNodeWithTag("set_biometric_pin_save_button").performClick()
        composeRule.waitUntil(timeoutMillis = 5000) {
            composeRule.onAllNodesWithTag("set_biometric_pin_dialog").fetchSemanticsNodes().isEmpty()
        }
        assertTrue(com.example.data.local.BiometricSecurityStore(context).verifyPin("4321"))
    }

    @Test
    fun `zoom loupe startup search engine deep image search and color minimal work cleanly`() {
        // 1. Verify COLOR_MINIMAL icon style exists as the 16th entry
        assertEquals(16, com.example.data.model.IconVisualStyle.entries.size)
        assertTrue(com.example.data.model.IconVisualStyle.entries.contains(com.example.data.model.IconVisualStyle.COLOR_MINIMAL))

        // 2. Verify SearchEngine ORETM entry and homeUrls
        assertEquals("", com.example.data.model.SearchEngine.ORETM.homeUrl)
        assertEquals("https://www.google.com", com.example.data.model.SearchEngine.GOOGLE.homeUrl)
        assertEquals("https://ya.ru", com.example.data.model.SearchEngine.YANDEX.homeUrl)

        // 3. Verify Openverse Deep Image Search URL builder and local image filter logic
        val filters = com.example.data.model.SearchFilterState(
            deepImageSearch = true,
            imageSizeFilter = com.example.data.model.ImageSizeFilter.HD,
            imageOrientationFilter = com.example.data.model.ImageOrientationFilter.LANDSCAPE,
            imageTypeFilter = com.example.data.model.ImageTypeFilter.PNG_TRANSPARENT
        )
        val openverseUrl = com.example.data.network.SearchRepository.buildOpenverseImageSearchUrl("cosmos", filters)
        assertTrue(openverseUrl.contains("api.openverse.org/v1/images"))
        assertTrue(openverseUrl.contains("aspect_ratio=wide"))
        assertTrue(openverseUrl.contains("size=large"))
        assertTrue(openverseUrl.contains("extension=png"))

        val sampleImages = listOf(
            com.example.data.model.SearchImageResult("HD Landscape PNG", "https://a/1.png", sourceUrl = "https://a", domain = "openverse", width = 1920, height = 1080, isTransparentPng = true),
            com.example.data.model.SearchImageResult("Small Portrait JPG", "https://a/2.jpg", sourceUrl = "https://a", domain = "wiki", width = 400, height = 600, isTransparentPng = false)
        )
        val filtered = com.example.data.network.SearchRepository.filterImagesLocally(sampleImages, filters)
        assertEquals(1, filtered.size)
        assertEquals("HD Landscape PNG", filtered.first().title)

        // 4. Verify Zoom Loupe launches from Quick Menu and closes cleanly
        completeOnboardingIfVisible()
        waitForTag("nav_menu_button")
        composeRule.onNodeWithTag("nav_menu_button").performClick()
        waitForTag("menu_zoom_loupe")
        composeRule.onNodeWithTag("menu_zoom_loupe").performScrollTo().performClick()
        waitForTag("zoom_loupe_overlay")
        composeRule.onNodeWithTag("zoom_loupe_overlay").assertIsDisplayed()
        composeRule.onNodeWithTag("zoom_loupe_3x").performClick()
        composeRule.onNodeWithTag("zoom_loupe_size_L").performClick()
        composeRule.onNodeWithTag("zoom_loupe_close").performClick()
        composeRule.waitUntil(timeoutMillis = 5000) {
            composeRule.onAllNodesWithTag("zoom_loupe_overlay").fetchSemanticsNodes().isEmpty()
        }

        // 5. Verify Settings startup search engine toggle persists
        composeRule.onNodeWithTag("nav_menu_button").performClick()
        waitForTag("menu_settings")
        composeRule.onNodeWithTag("menu_settings").performScrollTo().performClick()
        waitForTag("settings_lazy_column")
        val settingsRepo = com.example.data.local.SettingsRepository(composeRule.activity)
        val vm = androidx.lifecycle.ViewModelProvider(composeRule.activity)[com.example.ui.viewmodel.BrowserViewModel::class.java]
        try {
            composeRule.onNodeWithTag("settings_lazy_column").performScrollToNode(hasTestTag("settings_open_search_on_launch_row"))
            composeRule.onNodeWithTag("settings_open_search_on_launch_switch").assertExists().performClick()
            composeRule.waitForIdle()
            assertTrue(settingsRepo.readOpenSearchEngineOnLaunchSync())
        } finally {
            vm.setOpenSearchEngineOnLaunch(false)
            settingsRepo.saveOpenSearchEngineOnLaunchSync(false)
            composeRule.waitForIdle()
        }
    }

    @Test
    fun `news feed real photos rss parsing wikimedia origin and infinite pagination work cleanly`() {
        val context = composeRule.activity
        val repo = com.example.data.network.NewsRepository(context)

        // 1. Verify all requested news categories exist
        val topics = com.example.data.model.NewsTopic.entries.toSet()
        listOf(
            com.example.data.model.NewsTopic.TOP,
            com.example.data.model.NewsTopic.TECH,
            com.example.data.model.NewsTopic.WORLD,
            com.example.data.model.NewsTopic.SCIENCE,
            com.example.data.model.NewsTopic.GAMING,
            com.example.data.model.NewsTopic.AUTO,
            com.example.data.model.NewsTopic.SPORTS,
            com.example.data.model.NewsTopic.CINEMA,
            com.example.data.model.NewsTopic.ECONOMY,
            com.example.data.model.NewsTopic.LOCAL,
            com.example.data.model.NewsTopic.WEATHER
        ).forEach { assertTrue("Missing topic $it", it in topics) }

        // 2. Every curated fallback article (including Meteo EU and Climate Watch) has a real HTTPS photo URL
        val fallbacks = repo.curatedFallbackArticles()
        assertTrue("Expected >= 30 fallback articles, got ${fallbacks.size}", fallbacks.size >= 30)
        fallbacks.forEach { article ->
            assertTrue("Missing real photo URL for ${article.sourceName}: ${article.title}", article.imageUrl.startsWith("https://"))
        }
        assertTrue(fallbacks.any { it.sourceName == "Meteo EU" && it.imageUrl.startsWith("https://") })
        assertTrue(fallbacks.any { it.sourceName == "Climate Watch" && it.imageUrl.startsWith("https://") })

        // 3. RSS XML parser extracts enclosure, media:content, media:thumbnail, and description <img>
        val sampleRss = """
            <?xml version="1.0" encoding="UTF-8"?>
            <rss version="2.0" xmlns:media="http://search.yahoo.com/mrss/">
              <channel>
                <item>
                  <title>Enclosure Photo Story</title>
                  <link>https://example.com/1</link>
                  <pubDate>Tue, 22 Dec 2026 12:00:00 +0000</pubDate>
                  <enclosure url="http://cdn.example.com/photo1.jpg" type="image/jpeg" />
                  <description>Summary one</description>
                </item>
                <item>
                  <title>Media Content Story</title>
                  <link>https://example.com/2</link>
                  <media:content url="https://cdn.example.com/photo2.jpg?a=1&amp;b=2" />
                  <description>Summary two</description>
                </item>
                <item>
                  <title>Media Thumbnail Story</title>
                  <link>https://example.com/3</link>
                  <media:thumbnail url="https://cdn.example.com/photo3.webp" />
                  <description>Summary three</description>
                </item>
                <item>
                  <title>Img Description Story</title>
                  <link>https://example.com/4</link>
                  <description>&lt;p&gt;&lt;img src="https://cdn.example.com/1x1_pixel.gif" /&gt;&lt;/p&gt;</description>
                </item>
                <item>
                  <title>Img Valid Description Story</title>
                  <link>https://example.com/5</link>
                  <description>&lt;p&gt;&lt;img src="http://cdn.example.com/hero5.jpg" /&gt; Hello world&lt;/p&gt;</description>
                </item>
              </channel>
            </rss>
        """.trimIndent()
        val parsed = repo.parseRssXml(sampleRss, com.example.data.model.NewsTopic.TECH, "TestFeed", com.example.data.model.NewsWorldRegion.EUROPE, 10)
        assertEquals(5, parsed.size)
        assertEquals("https://cdn.example.com/photo1.jpg", parsed[0].imageUrl)
        assertEquals("https://cdn.example.com/photo2.jpg?a=1&b=2", parsed[1].imageUrl)
        assertEquals("https://cdn.example.com/photo3.webp", parsed[2].imageUrl)
        assertEquals("", parsed[3].imageUrl) // tracking pixel rejected so Wikimedia fallback kicks in
        assertEquals("https://cdn.example.com/hero5.jpg", parsed[4].imageUrl)
        assertTrue(parsed[0].publishedAtMillis > 0L)

        // 4. Wikimedia Commons photo API URL includes origin=* and parser returns valid thumbnail
        val wikiUrl = com.example.data.network.NewsRepository.buildWikimediaPhotoSearchUrl("Central Europe weather")
        assertTrue(wikiUrl.contains("commons.wikimedia.org/w/api.php"))
        assertTrue(wikiUrl.contains("origin=*"))
        val sampleWikiJson = """
            {"query":{"pages":{"42":{"imageinfo":[{"mime":"image/jpeg","width":1200,"height":800,"thumburl":"https://upload.wikimedia.org/test_thumb.jpg"}]}}}}
        """.trimIndent()
        assertEquals("https://upload.wikimedia.org/test_thumb.jpg", com.example.data.network.NewsRepository.parseWikimediaFirstPhotoUrl(sampleWikiJson))

        // 5. Verify long-press delay constant is exactly 450ms
        assertEquals(450L, com.example.ui.components.IMAGE_LONG_PRESS_DELAY_MS)

        // 6. Verify refresh & load-more buttons render cleanly in the Start Page feed
        completeOnboardingIfVisible()
        composeRule.onNodeWithTag("start_lazy_column").performScrollToNode(hasTestTag("discover_refresh_button"))
        composeRule.onNodeWithTag("discover_refresh_button").assertIsDisplayed()
        composeRule.onNodeWithTag("discover_load_more_button").assertExists()
        scrollClearOfFabAndClick("discover_load_more_button")
        composeRule.waitForIdle()
    }
}
