package com.example.data

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import com.example.model.HomePageModel
import com.example.model.HomeSlotItem
import com.example.model.IconCornerShape
import com.example.model.IconStyleMode
import com.example.model.InstalledApp
import com.example.model.WallpaperConfig
import com.example.model.WallpaperSource
import com.example.model.WidgetType
import com.squareup.moshi.JsonClass
import com.squareup.moshi.Moshi
import com.squareup.moshi.kotlin.reflect.KotlinJsonAdapterFactory
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.map
import java.util.UUID

private val Context.launcherDataStore: DataStore<Preferences> by preferencesDataStore(name = "glass_launcher_prefs")

@JsonClass(generateAdapter = true)
data class PersistedSlotItem(
    val id: String,
    val kind: String, // "app" | "widget"
    val value: String // appKey or WidgetType.name
)

@JsonClass(generateAdapter = true)
data class PersistedPage(
    val id: String,
    val items: List<PersistedSlotItem>
)

@JsonClass(generateAdapter = true)
data class PersistedWallpaper(
    val source: String = WallpaperSource.LIBRARY_DEFAULT.name,
    val solidColorArgb: Long = 0xFF0E172A,
    val gradientIndex: Int = 0,
    val customPhotoUri: String? = null,
    val isBlurred: Boolean = false,
    val isDimmed: Boolean = false
)

@JsonClass(generateAdapter = true)
data class PersistedLauncherState(
    val pages: List<PersistedPage> = emptyList(),
    val dockAppKeys: List<String> = emptyList(),
    val iconStyleMode: String = IconStyleMode.DEFAULT.name,
    val iconCornerShape: String = IconCornerShape.SQUIRCLE.name,
    val tintColorArgb: Long = 0xFF9D4EDD,
    val tintIntensity: Float = 0.92f,
    val glassBorderStrength: Float = 0.78f,
    val useIosSymbols: Boolean = true,
    val isLargeIcons: Boolean = false,
    val wallpaper: PersistedWallpaper = PersistedWallpaper(),
    val lockedAppKeys: Set<String> = emptySet(),
    val appearanceAuto: Boolean = false,
    val boldText: Boolean = false,
    val iconPackIos: Boolean = false,
    val iconSizeScale: Float = 1f,
    val maxGridRows: Int = 6,
    val launchCounts: Map<String, Int> = emptyMap(),
    val lastLaunchTimes: Map<String, Long> = emptyMap()
)

class LauncherPreferencesRepository(private val context: Context) {

    private val moshi = Moshi.Builder()
        .addLast(KotlinJsonAdapterFactory())
        .build()

    private val stateAdapter = moshi.adapter(PersistedLauncherState::class.java)
    // v3: swipe-left page is now the PDF Page 1 photo page (Suggestions + Weather),
    // so layouts from v2 are rebuilt from the design-matched initial layout.
    private val stateKey = stringPreferencesKey("launcher_state_json_v3")

    suspend fun loadState(): PersistedLauncherState? {
        val raw = context.launcherDataStore.data.map { it[stateKey] }.first() ?: return null
        return runCatching { stateAdapter.fromJson(raw) }.getOrNull()
    }

    suspend fun saveState(state: PersistedLauncherState) {
        val json = stateAdapter.toJson(state)
        context.launcherDataStore.edit { prefs ->
            prefs[stateKey] = json
        }
    }

    companion object {
        fun buildInitialLayout(apps: List<InstalledApp>): Pair<List<HomePageModel>, List<String>> {
            val remaining = apps.toMutableList()

            fun pickMatching(vararg keywords: String): InstalledApp? {
                val match = remaining.firstOrNull { app ->
                    val target = "${app.packageName} ${app.label}".lowercase()
                    keywords.any { target.contains(it) }
                } ?: remaining.firstOrNull()
                if (match != null) remaining.remove(match)
                return match
            }

            // 4-slot Dock (matching PDF Page 11: Messaging, Camera, Browser, Photos)
            val dockApps = listOfNotNull(
                pickMatching("whatsapp", "messaging", "messages", "dialer", "phone"),
                pickMatching("camera"),
                pickMatching("chrome", "browser", "safari", "firefox"),
                pickMatching("photos", "gallery", "photo")
            )
            val dockKeys = dockApps.map { it.key }

            // Page 1 (exact PDF Page 11 grid: 4x2 Suggestions, Foto/Lite beside the
            // 2x2 Battery widget, Home/Google below them, then 2x2 Storage)
            val page1Items = mutableListOf<HomeSlotItem>()
            page1Items += HomeSlotItem.WidgetCard(
                id = "w_suggestions_1",
                widgetType = WidgetType.SUGGESTIONS
            )
            val page1Preferred = listOfNotNull(
                pickMatching("photo", "gallery", "snapseed"),
                pickMatching("lite", "play", "store", "youtube"),
                pickMatching("home", "settings", "clock"),
                pickMatching("google", "search", "assistant", "maps")
            )
            fun appSlot(app: InstalledApp) = HomeSlotItem.AppShortcut(
                id = "app_${app.key}_${UUID.randomUUID().toString().take(4)}",
                appKey = app.key
            )
            page1Preferred.getOrNull(0)?.let { page1Items += appSlot(it) }
            page1Preferred.getOrNull(1)?.let { page1Items += appSlot(it) }
            page1Items += HomeSlotItem.WidgetCard(
                id = "w_battery_1",
                widgetType = WidgetType.BATTERY
            )
            page1Preferred.getOrNull(2)?.let { page1Items += appSlot(it) }
            page1Preferred.getOrNull(3)?.let { page1Items += appSlot(it) }
            page1Items += HomeSlotItem.WidgetCard(
                id = "w_storage_1",
                widgetType = WidgetType.STORAGE
            )

            // Page 2 (swipe-left page, exactly like the uploaded photo / PDF Page 1:
            // Suggestions widget on top, wide Weather widget below, then empty space)
            val page2Items = mutableListOf<HomeSlotItem>()
            page2Items += HomeSlotItem.WidgetCard(
                id = "w_suggestions_2",
                widgetType = WidgetType.SUGGESTIONS
            )
            page2Items += HomeSlotItem.WidgetCard(
                id = "w_weather_2",
                widgetType = WidgetType.WEATHER
            )

            // Page 3 (Calendar widget + remaining apps)
            val page3Items = mutableListOf<HomeSlotItem>()
            page3Items += HomeSlotItem.WidgetCard(
                id = "w_calendar_3",
                widgetType = WidgetType.CALENDAR
            )
            remaining.take(12).forEach { app ->
                page3Items += HomeSlotItem.AppShortcut(
                    id = "app_${app.key}_${UUID.randomUUID().toString().take(4)}",
                    appKey = app.key
                )
            }
            val page3Taken = remaining.take(12).toSet()
            remaining.removeAll(page3Taken)

            // Page 4 (any remaining apps up to 16)
            val pages = mutableListOf(
                HomePageModel(id = "page_1", items = page1Items),
                HomePageModel(id = "page_2", items = page2Items),
                HomePageModel(id = "page_3", items = page3Items)
            )
            if (remaining.isNotEmpty()) {
                val page4Items = remaining.take(16).map { app ->
                    HomeSlotItem.AppShortcut(
                        id = "app_${app.key}_${UUID.randomUUID().toString().take(4)}",
                        appKey = app.key
                    )
                }
                pages += HomePageModel(id = "page_4", items = page4Items)
            }

            return pages to dockKeys
        }

        fun toPersistedPages(pages: List<HomePageModel>): List<PersistedPage> =
            pages.map { page ->
                PersistedPage(
                    id = page.id,
                    items = page.items.map { item ->
                        when (item) {
                            is HomeSlotItem.AppShortcut -> PersistedSlotItem(item.id, "app", item.appKey)
                            is HomeSlotItem.AppWidgetItem -> PersistedSlotItem(
                                item.id,
                                "appwidget",
                                listOf(
                                    item.appWidgetId.toString(),
                                    item.providerComponent,
                                    item.label.replace("|", "/"),
                                    item.spanColumns.toString(),
                                    item.spanRows.toString()
                                ).joinToString("|")
                            )
                            is HomeSlotItem.WidgetCard -> PersistedSlotItem(item.id, "widget", item.widgetType.name)
                        }
                    }
                )
            }

        fun fromPersistedPages(
            persisted: List<PersistedPage>,
            validAppKeys: Set<String>
        ): List<HomePageModel> =
            persisted.map { p ->
                HomePageModel(
                    id = p.id,
                    items = p.items.mapNotNull { item ->
                        when (item.kind) {
                            "app" -> if (validAppKeys.contains(item.value)) {
                                HomeSlotItem.AppShortcut(item.id, item.value)
                            } else null
                            "widget" -> runCatching {
                                HomeSlotItem.WidgetCard(item.id, WidgetType.valueOf(item.value))
                            }.getOrNull()
                            "appwidget" -> runCatching {
                                val parts = item.value.split("|")
                                HomeSlotItem.AppWidgetItem(
                                    id = item.id,
                                    appWidgetId = parts[0].toInt(),
                                    providerComponent = parts[1],
                                    label = parts.subList(2, parts.size - 2).joinToString("|"),
                                    spanColumns = parts[parts.size - 2].toInt().coerceIn(1, 4),
                                    spanRows = parts[parts.size - 1].toInt().coerceIn(1, 6)
                                )
                            }.getOrNull()
                            else -> null
                        }
                    }
                )
            }

        fun toWallpaperConfig(pw: PersistedWallpaper): WallpaperConfig = WallpaperConfig(
            source = runCatching { WallpaperSource.valueOf(pw.source) }
                .getOrDefault(WallpaperSource.LIBRARY_DEFAULT),
            solidColorArgb = pw.solidColorArgb,
            gradientIndex = pw.gradientIndex,
            customPhotoUri = pw.customPhotoUri,
            isBlurred = pw.isBlurred,
            isDimmed = pw.isDimmed
        )

        fun toPersistedWallpaper(wc: WallpaperConfig): PersistedWallpaper = PersistedWallpaper(
            source = wc.source.name,
            solidColorArgb = wc.solidColorArgb,
            gradientIndex = wc.gradientIndex,
            customPhotoUri = wc.customPhotoUri,
            isBlurred = wc.isBlurred,
            isDimmed = wc.isDimmed
        )
    }
}
