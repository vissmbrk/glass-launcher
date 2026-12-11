package com.example.model

import androidx.compose.runtime.Immutable

enum class AppCategory(val displayTitle: String) {
    SUGGESTIONS("Suggestions"),
    RECENTLY_ADDED("Recently Added"),
    MUSIC_AUDIO("Music & Audio"),
    PHOTO_VIDEO("Photo & Video"),
    SOCIAL("Social"),
    PRODUCTIVITY("Productivity"),
    UTILITIES("Utilities"),
    GAMES("Games")
}

@Immutable
data class InstalledApp(
    val packageName: String,
    val activityName: String,
    val label: String,
    val category: AppCategory,
    val installTimeMillis: Long = 0L,
    val launchCount: Int = 0,
    val lastLaunchMillis: Long = 0L
) {
    val key: String get() = "$packageName/$activityName"
}

enum class WidgetType(
    val title: String,
    val subtitle: String,
    val spanColumns: Int,
    val spanRows: Int
) {
    SUGGESTIONS(
        title = "Suggestions",
        subtitle = "Smart app shortcuts tailored to your routine",
        spanColumns = 4,
        spanRows = 2
    ),
    WEATHER(
        title = "Weather",
        subtitle = "Current forecast and hourly conditions",
        spanColumns = 4,
        spanRows = 2
    ),
    CALENDAR(
        title = "Calendar",
        subtitle = "Monthly date grid and today's schedule",
        spanColumns = 4,
        spanRows = 2
    ),
    BATTERY(
        title = "Battery",
        subtitle = "Live device power level & charging status",
        spanColumns = 2,
        spanRows = 2
    ),
    STORAGE(
        title = "Storage",
        subtitle = "Internal device storage usage gauge",
        spanColumns = 2,
        spanRows = 2
    ),
    ALARM(
        title = "Alarm",
        subtitle = "Your next alarm clock",
        spanColumns = 2,
        spanRows = 2
    ),
    SUNRISE(
        title = "Sunrise & Sunset",
        subtitle = "Sun times for your location",
        spanColumns = 2,
        spanRows = 2
    ),
    WORLD_CLOCK(
        title = "World Clock",
        subtitle = "Analog clocks for world cities",
        spanColumns = 2,
        spanRows = 2
    ),
    PHOTOS(
        title = "Photos",
        subtitle = "A favourite photo at a glance",
        spanColumns = 2,
        spanRows = 2
    ),
    NOW_PLAYING(
        title = "Now Playing",
        subtitle = "Controls for what's playing",
        spanColumns = 4,
        spanRows = 1
    )
}

sealed interface HomeSlotItem {
    val id: String
    val spanColumns: Int
    val spanRows: Int

    @Immutable
    data class AppShortcut(
        override val id: String,
        val appKey: String
    ) : HomeSlotItem {
        override val spanColumns: Int = 1
        override val spanRows: Int = 1
    }

    @Immutable
    data class WidgetCard(
        override val id: String,
        val widgetType: WidgetType
    ) : HomeSlotItem {
        override val spanColumns: Int = widgetType.spanColumns
        override val spanRows: Int = widgetType.spanRows
    }

    /** A real third-party AppWidget hosted via AppWidgetHost (bind id persists). */
    @Immutable
    data class AppWidgetItem(
        override val id: String,
        val appWidgetId: Int,
        val providerComponent: String, // flattened ComponentName of the provider
        val label: String,
        override val spanColumns: Int,
        override val spanRows: Int
    ) : HomeSlotItem
}

@Immutable
data class HomePageModel(
    val id: String,
    val items: List<HomeSlotItem>
)

enum class IconStyleMode(val label: String) {
    DEFAULT("Default"),
    DARK("Dark"),
    CLEAR("Clear"),
    BUBBLE("Bubble"),
    TINTED("Tinted")
}

enum class IconCornerShape(val label: String, val cornerFraction: Float) {
    SQUIRCLE("Squircle", 0.24f),
    ROUNDED("Rounded", 0.34f),
    CIRCLE("Circle", 0.50f)
}

enum class WallpaperSource {
    LIBRARY_DEFAULT,
    LIBRARY_AURORA,
    SOLID_COLOR,
    GRADIENT,
    CUSTOM_PHOTO
}

@Immutable
data class WallpaperConfig(
    val source: WallpaperSource = WallpaperSource.LIBRARY_DEFAULT,
    val solidColorArgb: Long = 0xFF0E172A,
    val gradientIndex: Int = 0,
    val customPhotoUri: String? = null,
    val isBlurred: Boolean = false,
    val isDimmed: Boolean = false
)

@Immutable
data class HourlyForecastPoint(
    val hourLabel: String,
    val temperatureC: Int,
    val weatherCode: Int,
    val isDay: Boolean = true
)

@Immutable
data class WeatherState(
    val temperatureC: Int? = null,
    val highC: Int? = null,
    val lowC: Int? = null,
    val conditionLabel: String = "Clear",
    val locationLabel: String = "My Location",
    val weatherCode: Int = 0,
    val isDay: Boolean = true,
    val hourly: List<HourlyForecastPoint> = emptyList(),
    val isLoading: Boolean = false,
    val hasLocationPermission: Boolean = false
)

@Immutable
data class CalendarEventSummary(
    val title: String,
    val timeLabel: String,
    val colorArgb: Long
)

@Immutable
data class CalendarDayCell(
    val dayNumber: Int?, // null for leading blank cells
    val isToday: Boolean = false
)

@Immutable
data class CalendarState(
    val dayOfWeekHeader: String,
    val dayOfMonth: Int,
    val monthHeader: String,
    val year: Int,
    val gridCells: List<CalendarDayCell>,
    val hasPermission: Boolean = false,
    val upcomingEvents: List<CalendarEventSummary> = emptyList()
)

@Immutable
data class BatteryState(
    val percentage: Int = 100,
    val isCharging: Boolean = false,
    val isLowPower: Boolean = false
)

@Immutable
data class StorageState(
    val usedGb: Int = 0,
    val totalGb: Int = 0,
    val usedFraction: Float = 0f
)

@Immutable
data class AlarmState(
    val nextAlarmTimeMillis: Long? = null,
    val nextAlarmLabel: String? = null
)

@Immutable
data class SunTimesState(
    val sunriseTimeMillis: Long? = null,
    val sunsetTimeMillis: Long? = null,
    val hasLocationPermission: Boolean = false,
    val hasLocationFix: Boolean = false
)

@Immutable
data class NowPlayingState(
    val title: String? = null,
    val artist: String? = null,
    val isPlaying: Boolean = false,
    val hasSession: Boolean = false,
    val artwork: androidx.compose.ui.graphics.ImageBitmap? = null
)

/** An installed app plus the AppWidget providers it offers (Add Widgets picker). */
@Immutable
data class WidgetApp(
    val packageName: String,
    val label: String,
    val providers: List<android.appwidget.AppWidgetProviderInfo>
)

data class ItemBoundsDp(
    val left: Float = 0f,
    val top: Float = 0f,
    val width: Float = 0f,
    val height: Float = 0f
)

/** Long-press context menu target (Home/Dock app icon). */
@Immutable
data class AppContextMenuTarget(
    val itemId: String,
    val appKey: String,
    val packageName: String,
    val label: String,
    val isDock: Boolean,
    val bounds: ItemBoundsDp = ItemBoundsDp()
)

enum class ActiveModalSheet {
    NONE,
    SETTINGS,
    SPOTLIGHT,
    APP_LIBRARY_SEARCH,
    ADD_WIDGETS,
    EDIT_PAGES,
    CUSTOMIZE_ICONS,
    WALLPAPER_EDITOR
}

@Immutable
data class AppLibraryFolder(
    val category: AppCategory,
    val apps: List<InstalledApp>
)

@Immutable
data class LauncherUiState(
    val allApps: List<InstalledApp> = emptyList(),
    val appMap: Map<String, InstalledApp> = emptyMap(),
    val pages: List<HomePageModel> = emptyList(),
    val dockAppKeys: List<String> = emptyList(),
    val suggestedApps: List<InstalledApp> = emptyList(),
    val appLibraryFolders: List<AppLibraryFolder> = emptyList(),
    val isEditMode: Boolean = false,
    val showEditMenu: Boolean = false,
    val activeModal: ActiveModalSheet = ActiveModalSheet.NONE,
    val expandedFolder: AppLibraryFolder? = null,
    val selectedHomeItemForMoveId: String? = null,
    val iconStyleMode: IconStyleMode = IconStyleMode.DEFAULT,
    val iconCornerShape: IconCornerShape = IconCornerShape.SQUIRCLE,
    val tintColorArgb: Long = 0xFF9D4EDD,
    val tintIntensity: Float = 0.92f,
    val glassBorderStrength: Float = 0.78f,
    val useIosSymbols: Boolean = true,
    val isLargeIcons: Boolean = false,
    val wallpaper: WallpaperConfig = WallpaperConfig(),
    val weather: WeatherState = WeatherState(),
    val calendar: CalendarState? = null,
    val battery: BatteryState = BatteryState(),
    val storage: StorageState = StorageState(),
    val alarm: AlarmState = AlarmState(),
    val sunTimes: SunTimesState = SunTimesState(),
    val nowPlaying: NowPlayingState = NowPlayingState(),
    val widgetApps: List<WidgetApp> = emptyList(),
    val lockedAppKeys: Set<String> = emptySet(),
    val settingsPage: Int = 0, // 0 main list, 1 appearance, 2 wallpaper
    val appearanceAuto: Boolean = false,
    val boldText: Boolean = false,
    val iconPackIos: Boolean = false,
    val iconSizeScale: Float = 1f,
    val maxGridRows: Int = 6,
    val appContextMenuTarget: AppContextMenuTarget? = null,
    val pendingUnlockAppKey: String? = null,
    val pendingBindAppWidgetId: Int = -1,
    val pendingBindProviderComponent: String = "", 
    val spotlightQuery: String = "",
    val appLibraryQuery: String = "",
    val widgetSearchQuery: String = "",
    val isDefaultHomeLauncher: Boolean = false,
    val currentPageIndex: Int = 0
)
