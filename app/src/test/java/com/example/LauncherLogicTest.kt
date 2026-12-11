package com.example

import com.example.data.DeviceTelemetryRepository
import com.example.data.LauncherPreferencesRepository
import com.example.data.WeatherRepository
import com.example.model.AppCategory
import com.example.model.HomeSlotItem
import com.example.model.InstalledApp
import com.example.model.WidgetType
import com.example.ui.screens.HomeGridRow
import com.example.ui.screens.groupAppsAlphabetically
import com.example.ui.screens.packPageItemsIntoRows
import com.example.ui.screens.placeItemsIntoGrid
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test
import java.util.Calendar
import java.util.Locale

class LauncherLogicTest {

    @Test
    fun formatStorageBytes_computesUsedTotalAndFraction() {
        val total = 128_000_000_000L
        val used = 120_000_000_000L
        val result = DeviceTelemetryRepository.formatStorageBytes(used, total)
        assertEquals(120, result.usedGb)
        assertEquals(128, result.totalGb)
        assertEquals(120f / 128f, result.usedFraction, 0.001f)
    }

    @Test
    fun buildCalendarState_setsLocaleHeadersAndTodayCell() {
        val cal = Calendar.getInstance(Locale.US).apply {
            set(2026, Calendar.DECEMBER, 10, 9, 41, 0)
        }
        val state = DeviceTelemetryRepository.buildCalendarState(
            nowMillis = cal.timeInMillis,
            locale = Locale.US,
            hasPermission = false
        )
        assertEquals("THURSDAY", state.dayOfWeekHeader)
        assertEquals(10, state.dayOfMonth)
        assertEquals("DECEMBER", state.monthHeader)
        assertFalse(state.hasPermission)
        val todayCells = state.gridCells.filter { it.isToday }
        assertEquals(1, todayCells.size)
        assertEquals(10, todayCells.first().dayNumber)
    }

    @Test
    fun packPageItemsIntoRows_groupsWidgetsAndFourColumnApps() {
        val items = listOf(
            HomeSlotItem.WidgetCard("w1", WidgetType.SUGGESTIONS),
            HomeSlotItem.AppShortcut("a1", "pkg1/act1"),
            HomeSlotItem.AppShortcut("a2", "pkg2/act2"),
            HomeSlotItem.AppShortcut("a3", "pkg3/act3"),
            HomeSlotItem.AppShortcut("a4", "pkg4/act4"),
            HomeSlotItem.WidgetCard("w2", WidgetType.BATTERY),
            HomeSlotItem.WidgetCard("w3", WidgetType.STORAGE)
        )
        val rows = packPageItemsIntoRows(items)
        assertEquals(3, rows.size)
        assertTrue(rows[0] is HomeGridRow.FullWidgetRow)
        assertTrue(rows[1] is HomeGridRow.AppIconsRow)
        assertEquals(4, (rows[1] as HomeGridRow.AppIconsRow).apps.size)
        assertTrue(rows[2] is HomeGridRow.HalfWidgetRow)
        assertEquals(WidgetType.BATTERY, (rows[2] as HomeGridRow.HalfWidgetRow).left.widgetType)
        assertEquals(WidgetType.STORAGE, (rows[2] as HomeGridRow.HalfWidgetRow).right?.widgetType)
    }

    @Test
    fun placeItemsIntoGrid_matchesPdfPage11Layout() {
        // PDF Page 11: Suggestions(4x2), Foto, Lite, Battery(2x2), Home, Google, Storage(2x2)
        val items = listOf(
            HomeSlotItem.WidgetCard("w1", WidgetType.SUGGESTIONS),
            HomeSlotItem.AppShortcut("a1", "pkg1/act1"),
            HomeSlotItem.AppShortcut("a2", "pkg2/act2"),
            HomeSlotItem.WidgetCard("w2", WidgetType.BATTERY),
            HomeSlotItem.AppShortcut("a3", "pkg3/act3"),
            HomeSlotItem.AppShortcut("a4", "pkg4/act4"),
            HomeSlotItem.WidgetCard("w3", WidgetType.STORAGE)
        )
        val placed = placeItemsIntoGrid(items).associateBy { it.item.id }

        assertEquals(0, placed.getValue("w1").column)
        assertEquals(0, placed.getValue("w1").row)
        assertEquals(4, placed.getValue("w1").spanColumns)
        // Battery sits beside Foto/Lite on the same grid rows
        assertEquals(2, placed.getValue("w2").column)
        assertEquals(2, placed.getValue("w2").row)
        // Home/Google fill the left half beside the Battery widget
        assertEquals(0, placed.getValue("a3").column)
        assertEquals(3, placed.getValue("a3").row)
        assertEquals(1, placed.getValue("a4").column)
        assertEquals(3, placed.getValue("a4").row)
        // Storage starts a fresh band below
        assertEquals(0, placed.getValue("w3").column)
        assertEquals(4, placed.getValue("w3").row)
    }

    @Test
    fun groupAppsAlphabetically_filtersAndSortsCorrectly() {
        val apps = listOf(
            InstalledApp("com.whatsapp", "Main", "WhatsApp", AppCategory.SOCIAL),
            InstalledApp("com.ai", "Main", "AI Studio", AppCategory.PRODUCTIVITY),
            InstalledApp("com.acode", "Main", "Acode", AppCategory.PRODUCTIVITY),
            InstalledApp("com.num", "Main", "1Password", AppCategory.UTILITIES)
        )
        val allSections = groupAppsAlphabetically(apps, "")
        assertEquals(listOf("A", "W", "#"), allSections.map { it.header })

        val filtered = groupAppsAlphabetically(apps, "acode")
        assertEquals(1, filtered.size)
        assertEquals("Acode", filtered.first().apps.first().label)
    }

    @Test
    fun buildInitialLayout_populatesDockAndWidgetsMatchingDesign() {
        val apps = (1..10).map { idx ->
            InstalledApp("com.app.$idx", "Main", "App $idx", AppCategory.UTILITIES)
        }
        val (pages, dock) = LauncherPreferencesRepository.buildInitialLayout(apps)
        assertEquals(4, dock.size)
        assertTrue(pages.isNotEmpty())
        val firstPageWidgets = pages.first().items.filterIsInstance<HomeSlotItem.WidgetCard>().map { it.widgetType }
        assertTrue(firstPageWidgets.containsAll(listOf(WidgetType.SUGGESTIONS, WidgetType.BATTERY, WidgetType.STORAGE)))
        // Swipe-left page matches the uploaded photo: Suggestions + Weather only.
        val secondPageWidgets = pages[1].items.filterIsInstance<HomeSlotItem.WidgetCard>().map { it.widgetType }
        assertEquals(listOf(WidgetType.SUGGESTIONS, WidgetType.WEATHER), secondPageWidgets)
        assertEquals(2, pages[1].items.size)
        assertEquals("Thunderstorm", WeatherRepository.wmoCodeToCondition(95))
    }
}
