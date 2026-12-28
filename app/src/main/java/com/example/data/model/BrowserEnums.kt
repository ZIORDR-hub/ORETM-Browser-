package com.example.data.model

import androidx.annotation.DrawableRes
import com.example.R

enum class SearchEngine(
    val displayName: String,
    val shortCode: String,
    val searchUrlTemplate: String,
    val accentHex: Long,
    val homeUrl: String = ""
) {
    ORETM(
        displayName = "ORETM Поиск",
        shortCode = "O",
        searchUrlTemplate = "https://duckduckgo.com/?q=%s",
        accentHex = 0xFF6366F1,
        homeUrl = ""
    ),
    GOOGLE(
        displayName = "Google",
        shortCode = "G",
        searchUrlTemplate = "https://www.google.com/search?q=%s",
        accentHex = 0xFF4285F4,
        homeUrl = "https://www.google.com"
    ),
    DUCKDUCKGO(
        displayName = "DuckDuckGo",
        shortCode = "DDG",
        searchUrlTemplate = "https://duckduckgo.com/?q=%s",
        accentHex = 0xFFDE5833,
        homeUrl = "https://duckduckgo.com"
    ),
    YANDEX(
        displayName = "Яндекс",
        shortCode = "Я",
        searchUrlTemplate = "https://yandex.ru/search/?text=%s",
        accentHex = 0xFFFC3F1D,
        homeUrl = "https://ya.ru"
    ),
    BING(
        displayName = "Bing",
        shortCode = "B",
        searchUrlTemplate = "https://www.bing.com/search?q=%s",
        accentHex = 0xFF008373,
        homeUrl = "https://www.bing.com"
    ),
    BRAVE(
        displayName = "Brave Search",
        shortCode = "BR",
        searchUrlTemplate = "https://search.brave.com/search?q=%s",
        accentHex = 0xFFFB542B,
        homeUrl = "https://search.brave.com"
    ),
    STARTPAGE(
        displayName = "Startpage",
        shortCode = "SP",
        searchUrlTemplate = "https://www.startpage.com/do/search?q=%s",
        accentHex = 0xFF6573FF,
        homeUrl = "https://www.startpage.com"
    ),
    ECOSIA(
        displayName = "Ecosia",
        shortCode = "EC",
        searchUrlTemplate = "https://www.ecosia.org/search?q=%s",
        accentHex = 0xFF3E9B4F,
        homeUrl = "https://www.ecosia.org"
    )
}

enum class BrowserThemeMode(val displayName: String, val subtitle: String) {
    SYSTEM_DEFAULT("Тема устройства", "Автоматически как в системе Android"),
    AMOLED_DARK("AMOLED Чёрная", "Чистый чёрный для OLED-экранов"),
    CHROME_DARK("Тёмная Chrome", "Классический графитовый стиль Chrome"),
    GOOGLE_LIGHT("Светлая Google", "Светлый чистый стиль Material 3"),
    OCEAN_BLUE("Синяя Океан", "Глубокий синий под 3D-глобус ORETM"),
    LIQUID_GLASS("Liquid Glass", "Полупрозрачное стекло и блики"),
    CYBERPUNK_NEON("Киберпанк Неон", "Неоновый пурпур и электро-циан"),
    NEW_YEAR("Новогодняя тема", "Падающий снег, гирлянда вокруг поиска и зимние акценты"),
    ROYAL_GOLD("Королевское золото", "Благородный обсидиан и золотые акценты"),
    EMERALD_FOREST("Изумрудный лес", "Глубокий хвойный фон и мятное сияние"),
    AURORA_TWILIGHT("Сумерки Авроры", "Полярный фиолет и мягкий индиго"),
    EMERALD_CONTRAST("Изумрудный контраст", "Глубокий тёмный малахит и яркий изумруд"),
    COSMIC_VIOLET("Фиолетовый космос", "Ультрамарин и сияющий космический неон"),
    AMBER_SUNSET("Янтарный закат", "Тёплый обсидиан и контрастный янтарь"),
    OCEAN_SAPPHIRE("Морской сапфир", "Чистый ночной сапфир и бирюзовый блик"),
    PURE_AMOLED("Чистый AMOLED", "Глубокий тёмный фон с мягким контрастом"),
    LIGHT_PEARL("Светлый перламутр", "Мягкий жемчужный фон без бликов"),
    NORDIC_SLATE("Nordic Slate (Скандинавский сланец)", "Благородный серо-голубой матовый фон и ледяной акцент"),
    MATCHA_MIST("Matcha Mist (Тёплый Матча)", "Уютный оливково-шалфейный оттенок и мягкий мятный акцент"),
    MOCHA_VELVET("Mocha Velvet (Кофейный бархат)", "Глубокий кофейно-шоколадный фон и карамельный акцент"),
    LAVENDER_DUSK("Lavender Dusk (Лавандовые сумерки)", "Пыльно-фиолетовый вечерний тон и нежный сиреневый акцент"),
    PAPER_DAYLIGHT("Paper Daylight (Мягкая бумага)", "Дневная тема цвета тёплого пергамента без бликов")
}

enum class AccountProvider(val displayName: String, val badgeCode: String, val accentHex: Long) {
    GUEST("Гость (без входа)", "G", 0xFF64748B),
    GOOGLE("Google", "G", 0xFF4285F4),
    GITHUB("GitHub", "GH", 0xFF24292F),
    ZIORDR_ID("ZIORDR ID", "Z", 0xFF8B5CF6)
}

enum class ProfileAccessory(val displayName: String, val subtitle: String, val accentHex: Long) {
    NONE("Без аксессуара", "Чистый минималистичный логотип", 0xFF64748B),
    NEON_RING("Неоновая рамка", "Сияющее орбитальное кольцо вокруг логотипа", 0xFF00F0FF),
    GOLD_CROWN("Золотая корона", "Векторная корона ORETM VIP над глобусом", 0xFFFBBF24),
    VERIFIED_BADGE("Значок достижения", "Премиум-бейдж верификации ZIORDR", 0xFF38BDF8),
    STAR_AURA("Звёздная аура", "Сверкающие орбитальные звёзды профиля", 0xFFA855F7)
}

enum class UiParticleEffect(val displayName: String, val subtitle: String) {
    AUTO_BY_THEME("По теме", "Снег для зимы, огни для неона и авроры"),
    SNOW("Снегопад", "Мягко падающие снежинки на фоне"),
    FLOATING_LIGHTS("Парящие огни", "Плавные светящиеся частицы и боке"),
    NONE("Отключены", "Без фоновых частиц для экономии заряда")
}

enum class NewsTopic(val displayName: String, val accentHex: Long, val isChannel: Boolean = true) {
    ALL("Все", 0xFF38BDF8, isChannel = false),
    TOP("Главное", 0xFFEF4444),
    TECH("Технологии", 0xFF3B82F6),
    WORLD("Мир", 0xFF14B8A6),
    SCIENCE("Наука", 0xFF6366F1),
    GAMING("Игры", 0xFFA855F7),
    AUTO("Авто", 0xFFF97316),
    SPORTS("Спорт", 0xFF22C55E),
    CINEMA("Кино", 0xFFEC4899),
    ECONOMY("Экономика", 0xFFF59E0B),
    LOCAL("Локальные", 0xFF06B6D4),
    WEATHER("Погода", 0xFF0EA5E9),
    HUMOR_POSTS("Юмор и Посты", 0xFFF59E0B),
    PHOTO_COLLECTION("Фотоподборки", 0xFFEC4899)
}

enum class NewsWorldRegion(
    val displayName: String,
    val shortLabel: String,
    val isEasterEgg: Boolean = false
) {
    ALL("Все регионы", "Все"),
    EUROPE("Европа", "Европа"),
    NORTH_AMERICA("Северная Америка", "Сев. Америка"),
    SOUTH_AMERICA("Южная Америка", "Юж. Америка"),
    EAST_ASIA("Восточная Азия", "Вост. Азия"),
    ASIA("Азия", "Азия"),
    MIDDLE_EAST("Ближний Восток", "Бл. Восток"),
    AFRICA("Африка", "Африка"),
    OCEANIA("Океания", "Океания"),
    DPRK("КНДР", "КНДР", isEasterEgg = true)
}

enum class AddressBarPosition(val displayName: String) {
    BOTTOM("Снизу"),
    TOP("Сверху")
}

enum class AddressBarShapeStyle(val displayName: String) {
    PILL("Капсула"),
    RECTANGULAR("Прямоугольная")
}

enum class CardVisualStyle(val displayName: String, val subtitle: String) {
    GLASS("Стеклянные", "Полупрозрачная дымка с лёгким контуром"),
    FILLED("Плотные", "Насыщенные матовые карточки Material 3"),
    OUTLINED("Контурные", "Чёткие границы с минимальным фоном")
}

enum class AppFontPreset(val displayName: String, val subtitle: String) {
    INTER("Google Sans / Inter", "Современный сбалансированный шрифт"),
    ROBOTO("Roboto", "Фирменная системная типографика Android"),
    JETBRAINS_MONO("JetBrains Mono (кодерский)", "Чёткий моноширинный шрифт для точности"),
    PLAYFAIR("Playfair (книжный с засечками)", "Элегантные журнальные заголовки с засечками"),
    LARGE_ACCESSIBLE("Увеличенный крупный", "Увеличенный размер шрифта для лёгкого чтения")
}

enum class ShieldLevel(val displayName: String, val description: String) {
    OFF("Выкл", "Без фильтрации рекламы и трекеров"),
    STANDARD("Стандарт", "Блокировка баннеров и аналитики"),
    MAXIMUM("Максимум", "Жёсткая защита от трекеров и скриптов")
}

enum class CookiePolicy(val displayName: String, val description: String) {
    BLOCK_THIRD_PARTY("Блокировать межсайтовые куки", "Рекомендуется — защита от слежки между сайтами"),
    BLOCK_ALL("Не принимать куки", "Максимальная приватность (может нарушить вход на сайты)"),
    ALLOW_ALL("Разрешить все куки", "Стандартное хранение без ограничений")
}

enum class TabAutoCloseOption(val displayName: String, val maxAgeMillis: Long?) {
    NEVER("Никогда", null),
    ONE_DAY("Через 1 день", 24L * 60 * 60 * 1000L),
    ONE_WEEK("Через 7 дней", 7L * 24 * 60 * 60 * 1000L),
    ONE_MONTH("Через 30 дней", 30L * 24 * 60 * 60 * 1000L)
}

enum class AppLanguageOption(val displayName: String, val code: String) {
    RUSSIAN("Русский", "ru"),
    ENGLISH("English", "en"),
    GERMAN("Deutsch", "de"),
    SPANISH("Español", "es"),
    FRENCH("Français", "fr")
}

enum class TabGroupColor(val displayName: String, val hex: Long) {
    BLUE("Синяя", 0xFF3B82F6),
    EMERALD("Изумрудная", 0xFF10B981),
    PURPLE("Фиолетовая", 0xFF8B5CF6),
    ORANGE("Оранжевая", 0xFFF97316),
    PINK("Розовая", 0xFFEC4899),
    CYAN("Бирюзовая", 0xFF06B6D4)
}

enum class BookmarkShapeStyle(val displayName: String) {
    CIRCLE("Круглые"),
    SQUIRCLE("Скруглённый квадрат"),
    SOFT_RECT("Мягкий квадрат")
}

enum class IconVisualStyle(val displayName: String, val subtitle: String) {
    VOLUME_3D("3D Объёмные", "Градиенты, глубина и световые блики"),
    ONE_UI_8("One UI 8", "Samsung: сочный 3D-градиент и Superellipse"),
    HYPER_OS_3("Xiaomi HyperOS 3", "Глянцевые объёмные иконки со стеклом"),
    PIXEL_ART("Пиксельные (16-бит)", "Чёткий ретро-пиксель с рублеными краями"),
    MINIMALISM("Минимализм", "Ультрачистые тонкие геометрические линии"),
    NOTHING_OS("Nothing OS", "Монохром, dot-matrix и красный #D71921"),
    NEON_CYBERPUNK("Неон Киберпанк", "Яркое неоновое свечение контуров"),
    LIQUID_GLASS("Жидкое Стекло", "Полупрозрачные стеклянные плитки"),
    MONOCHROME_MINIMAL("Монохром", "Строгий чистый контур без шума"),
    MACOS_TAHOE("macOS Tahoe", "Глубокие глянцевые 3D-плитки и стеклянный блик"),
    HARMONY_OS_NEXT("HarmonyOS Next", "Плавный объём с мягким внутренним свечением"),
    COLOR_OS_15("ColorOS 15", "Чистые современные иконки с двухслойным контрастом"),
    FROST_GLASS("Frost Glass", "Матовый лёд с тонкой полупрозрачной обводкой"),
    DUOTONE_PRO("DuoTone Pro", "Двухцветный вектор с мягкой заливкой второго плана"),
    RETRO_CLAY("Retro Clay", "Объёмные матовые глиняные значки без бликов"),
    COLOR_MINIMAL("Color Minimal", "Тонкие чистые контуры с яркими цветными акцентами")
}

enum class TransitionAnimStyle(val displayName: String, val subtitle: String) {
    SMOOTH_MATERIAL("Плавные (Material)", "Классический мягкий переход 260 мс"),
    SPRING_BOUNCY("Упругие (Spring)", "Живая пружинная физика интерфейса"),
    INSTANT_SNAP("Молниеносные", "Максимальная скорость отклика 90 мс"),
    NONE("Без анимаций", "Мгновенное переключение экранов")
}

enum class UiDensityMode(val displayName: String, val paddingScale: Float) {
    COMPACT("Плотный", 0.78f),
    COMFORTABLE("Стандартный", 1.0f),
    AIRY("Воздушный", 1.28f)
}

enum class IconColorPalette(
    val displayName: String,
    val primaryHex: Long,
    val secondaryHex: Long,
    val isMulticolor: Boolean = false
) {
    MULTICOLOR("Мультицвет", 0xFF3B82F6, 0xFF10B981, isMulticolor = true),
    BRAND_BLUE("Голубой", 0xFF38BDF8, 0xFF2563EB),
    EMERALD("Изумрудный", 0xFF34D399, 0xFF059669),
    VIOLET("Фиолетовый", 0xFFA78BFA, 0xFF7C3AED),
    GOLD_AMBER("Золотой", 0xFFFBBF24, 0xFFD97706),
    CRIMSON("Малиновый", 0xFFFB7185, 0xFFE11D48)
}

enum class IconContainerShape(val displayName: String) {
    SQUIRCLE("Squircle"),
    CIRCLE("Круг"),
    CAPSULE("Капсула"),
    NONE("Без подложки")
}

enum class ReaderFontStyle(val displayName: String) {
    SANS("Без засечек"),
    SERIF("С засечками"),
    MONO("Моно")
}

enum class ReaderThemeStyle(val displayName: String, val bgHex: Long, val textHex: Long) {
    LIGHT("Бумага", 0xFFFAF9F6, 0xFF1E293B),
    SEPIA("Сепия", 0xFFF4ECD8, 0xFF433422),
    DARK("Тёмная", 0xFF161B22, 0xFFE2E8F0),
    AMOLED("AMOLED", 0xFF000000, 0xFFF1F5F9)
}

enum class StartWallpaperPreset(
    val displayName: String,
    val category: String,
    val colorStops: List<Long>,
    @DrawableRes val drawableResId: Int? = null,
    val isLightBackdrop: Boolean = false
) {
    DEEP_BLUE_3D(
        displayName = "Глубокий синий 3D (Фирменный)",
        category = "Фирменный",
        colorStops = listOf(0xFF04124F, 0xFF1D4ED8, 0xFF020B33),
        drawableResId = R.drawable.wallpaper_deep_blue_3d
    ),
    PASTEL_GLOW(
        displayName = "Пастельное сияние",
        category = "Градиент",
        colorStops = listOf(0xFFFBCFE8, 0xFFC084FC, 0xFF818CF8),
        drawableResId = R.drawable.wallpaper_pastel_glow,
        isLightBackdrop = true
    ),
    CASTLE_VALLEY(
        displayName = "Долина замков",
        category = "Пейзаж",
        colorStops = listOf(0xFFE9967A, 0xFF475569, 0xFF1E3A2F),
        drawableResId = R.drawable.wallpaper_castle_valley,
        isLightBackdrop = true
    ),
    SATURN_RINGS(
        displayName = "Кольца Сатурна",
        category = "Космос",
        colorStops = listOf(0xFF030712, 0xFF1E3A8A, 0xFF38BDF8),
        drawableResId = R.drawable.wallpaper_saturn_rings
    ),
    CLOUD_TEMPLE(
        displayName = "Храм в облаках",
        category = "Архитектура",
        colorStops = listOf(0xFF64748B, 0xFF334155, 0xFF0F172A),
        drawableResId = R.drawable.wallpaper_cloud_temple,
        isLightBackdrop = true
    ),
    PURPLE_SILK(
        displayName = "Фиолетовые обои",
        category = "Шёлк",
        colorStops = listOf(0xFFE9D5FF, 0xFF8B5CF6, 0xFF3B0764),
        drawableResId = R.drawable.wallpaper_purple_silk,
        isLightBackdrop = true
    ),
    ISTANBUL_BOSPHORUS(
        displayName = "Ночной Босфор (Стамбул)",
        category = "Города",
        colorStops = listOf(0xFF0A1D42, 0xFF1E3A8A, 0xFF0B1120),
        drawableResId = R.drawable.wallpaper_istanbul_bosphorus
    ),
    SHANGHAI_LIGHTS(
        displayName = "Огни Шанхая",
        category = "Города",
        colorStops = listOf(0xFF1E1B4B, 0xFF312E81, 0xFF0F172A),
        drawableResId = R.drawable.wallpaper_shanghai_lights
    ),
    GALATA_SUNSET(
        displayName = "Закат у Галатской башни",
        category = "Закат",
        colorStops = listOf(0xFF475569, 0xFF92400E, 0xFF1E293B),
        drawableResId = R.drawable.wallpaper_galata_sunset
    ),
    DUBAI_PANORAMA(
        displayName = "Панорама Дубая",
        category = "Города",
        colorStops = listOf(0xFF0F4C5C, 0xFF1E6091, 0xFF0B192C),
        drawableResId = R.drawable.wallpaper_dubai_panorama,
        isLightBackdrop = true
    ),
    PEACH_SILK(
        displayName = "Персиковый шёлк",
        category = "Шёлк",
        colorStops = listOf(0xFFF6B092, 0xFFFCA5A5, 0xFFE5987E),
        drawableResId = R.drawable.wallpaper_peach_silk,
        isLightBackdrop = true
    ),
    OCEAN_GLOBE("Синий океан", "Фирменный", listOf(0xFF071B3E, 0xFF0D3B7A, 0xFF0F172A)),
    COSMIC_NEBULA("Космос", "Космос", listOf(0xFF0E0B2B, 0xFF311B6B, 0xFF111827)),
    CYBER_NEON("Неон", "Неон", listOf(0xFF0A061E, 0xFF2D0B4A, 0xFF082F49)),
    AURORA("Северное сияние", "Градиент", listOf(0xFF052424, 0xFF0D4E52, 0xFF0B1120)),
    ARC_SUNSET("Рассвет Arc", "Градиент", listOf(0xFF2E1437, 0xFF6B2D5C, 0xFF1A1A2E)),
    EMERALD_MIST("Изумруд", "Градиент", listOf(0xFF062C24, 0xFF0F5243, 0xFF0A192F)),
    VELVET_VIOLET("Бархат", "Неон", listOf(0xFF1E0B36, 0xFF4C1D95, 0xFF1E1B4B)),
    ARCTIC_ICE("Арктика", "Минимализм", listOf(0xFF0F2942, 0xFF1E4E79, 0xFF091526)),
    GOLDEN_HORIZON("Золотой закат", "Космос", listOf(0xFF261209, 0xFF7C2D12, 0xFF1E1B4B)),
    OBSIDIAN_SILK("Графит", "Минимализм", listOf(0xFF09090B, 0xFF18181B, 0xFF27272A)),
    CLEAN_THEME("Без обоев", "Минимализм", listOf(0x00000000, 0x00000000))
}

enum class SettingsSubPage {
    MAIN,
    ACCOUNT_SYNC,
    PRIVACY_FOCUS,
    SAFETY_CHECK,
    AUTOFILL,
    TABS_SETTINGS,
    HOME_PAGE_SETTINGS,
    NOTIFICATIONS,
    ACCESSIBILITY,
    SITE_SETTINGS,
    SITE_EXCEPTIONS,
    LANGUAGES,
    REGION_PICKER,
    WIDGETS_MANAGER,
    POWER_PERFORMANCE,
    ABOUT_BROWSER,
    HELP_FEEDBACK,
    GESTURES_CONTROLS,
    BACKUP_EXPORT,
    ORETM_LABS
}
