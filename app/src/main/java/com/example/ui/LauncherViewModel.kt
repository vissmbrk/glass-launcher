package com.example.ui

import android.app.Application
import android.app.KeyguardManager
import android.widget.Toast
import android.appwidget.AppWidgetHost
import android.appwidget.AppWidgetManager
import android.appwidget.AppWidgetProviderInfo
import android.content.Intent
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.data.AppCatalogRepository
import com.example.data.AppWidgetRepository
import com.example.data.DeviceTelemetryRepository
import com.example.data.DeviceWidgetsRepository
import com.example.data.NowPlayingControl
import com.example.data.NowPlayingRefresh
import com.example.data.IconProcessingEngine
import com.example.data.LauncherPreferencesRepository
import com.example.data.PersistedLauncherState
import com.example.data.WeatherRepository
import com.example.model.ActiveModalSheet
import com.example.model.AppLibraryFolder
import com.example.model.HomePageModel
import com.example.model.HomeSlotItem
import com.example.model.IconCornerShape
import com.example.model.IconStyleMode
import com.example.model.InstalledApp
import com.example.model.AppContextMenuTarget
import com.example.model.ItemBoundsDp
import com.example.model.LauncherUiState
import com.example.model.WallpaperConfig
import com.example.model.WallpaperSource
import com.example.model.WidgetType
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import java.util.UUID

class LauncherViewModel(application: Application) : AndroidViewModel(application) {

    val appCatalogRepository = AppCatalogRepository(application)
    private val telemetryRepository = DeviceTelemetryRepository(application)
    private val weatherRepository = WeatherRepository(application)
    private val prefsRepository = LauncherPreferencesRepository(application)
    private val deviceWidgetsRepository = DeviceWidgetsRepository(application)

    /** Hosts real third-party AppWidgets placed from the widget picker. */
    val appWidgetHost = AppWidgetHost(application, 1024)

    private val _uiState = MutableStateFlow(LauncherUiState())
    val uiState: StateFlow<LauncherUiState> = _uiState.asStateFlow()

    private val justUnlockedKeys = mutableSetOf<String>()

    private var persistedLaunchCounts = mutableMapOf<String, Int>()
    private var persistedLaunchTimes = mutableMapOf<String, Long>()

    init {
        viewModelScope.launch {
            observeBattery()
        }
        viewModelScope.launch {
            initializeLauncher()
        }
        viewModelScope.launch {
            NowPlayingRefresh.tick.collect { refreshDeviceWidgets() }
        }
        viewModelScope.launch {
            val apps = kotlinx.coroutines.withContext(kotlinx.coroutines.Dispatchers.IO) {
                AppWidgetRepository.loadWidgetApps(getApplication<Application>())
            }
            _uiState.update { it.copy(widgetApps = apps) }
        }
    }

    fun startAppWidgetHost() {
        runCatching { appWidgetHost.startListening() }
    }

    fun stopAppWidgetHost() {
        runCatching { appWidgetHost.stopListening() }
    }

    private suspend fun observeBattery() {
        telemetryRepository.observeBatteryState().collect { battery ->
            _uiState.update { it.copy(battery = battery) }
        }
    }

    private suspend fun initializeLauncher() {
        val saved = prefsRepository.loadState()
        if (saved != null) {
            persistedLaunchCounts = saved.launchCounts.toMutableMap()
            persistedLaunchTimes = saved.lastLaunchTimes.toMutableMap()
        }

        val apps = appCatalogRepository.loadInstalledApps(persistedLaunchCounts, persistedLaunchTimes)
        val appMap = apps.associateBy { it.key }
        val validKeys = appMap.keys

        val widgetManager = AppWidgetManager.getInstance(getApplication<Application>())
        fun pruneStaleAppWidgets(rawPages: List<HomePageModel>): List<HomePageModel> =
            rawPages.map { page ->
                page.copy(items = page.items.filterNot { slot ->
                    slot is HomeSlotItem.AppWidgetItem &&
                        runCatching { widgetManager.getAppWidgetInfo(slot.appWidgetId) }.getOrNull() == null
                })
            }

        val (pages, dockKeys) = if (saved != null && saved.pages.isNotEmpty()) {
            val restoredPages = pruneStaleAppWidgets(
                LauncherPreferencesRepository.fromPersistedPages(saved.pages, validKeys)
            ).ifEmpty { LauncherPreferencesRepository.buildInitialLayout(apps).first }
            val restoredDock = saved.dockAppKeys.filter { validKeys.contains(it) }
                .ifEmpty { LauncherPreferencesRepository.buildInitialLayout(apps).second }
            restoredPages to restoredDock
        } else {
            LauncherPreferencesRepository.buildInitialLayout(apps)
        }

        val iconStyle = saved?.let {
            runCatching { IconStyleMode.valueOf(it.iconStyleMode) }.getOrDefault(IconStyleMode.DEFAULT)
        } ?: IconStyleMode.DEFAULT

        val iconCorner = saved?.let {
            runCatching { IconCornerShape.valueOf(it.iconCornerShape) }.getOrDefault(IconCornerShape.SQUIRCLE)
        } ?: IconCornerShape.SQUIRCLE

        val wallpaper = saved?.let { LauncherPreferencesRepository.toWallpaperConfig(it.wallpaper) }
            ?: WallpaperConfig()

        _uiState.update { state ->
            state.copy(
                allApps = apps,
                appMap = appMap,
                pages = pages,
                dockAppKeys = dockKeys,
                suggestedApps = appCatalogRepository.buildSuggestions(apps),
                appLibraryFolders = appCatalogRepository.buildAppLibraryFolders(apps),
                iconStyleMode = iconStyle,
                iconCornerShape = iconCorner,
                tintColorArgb = saved?.tintColorArgb ?: 0xFF9D4EDD,
                tintIntensity = saved?.tintIntensity ?: 0.92f,
                glassBorderStrength = saved?.glassBorderStrength ?: 0.78f,
                useIosSymbols = saved?.useIosSymbols ?: true,
                lockedAppKeys = saved?.lockedAppKeys?.filter { appMap.containsKey(it) }?.toSet() ?: emptySet(),
                appearanceAuto = saved?.appearanceAuto ?: false,
                iconPackIos = saved?.iconPackIos ?: false,
                iconSizeScale = saved?.iconSizeScale ?: 1f,
                maxGridRows = saved?.maxGridRows?.coerceIn(4, 8) ?: 6,
                boldText = saved?.boldText ?: false,
                isLargeIcons = saved?.isLargeIcons ?: false,
                wallpaper = wallpaper,
                calendar = telemetryRepository.readCalendarState(),
                storage = telemetryRepository.readStorageState(),
                battery = telemetryRepository.readBatteryState(),
                alarm = deviceWidgetsRepository.readNextAlarm(),
                sunTimes = deviceWidgetsRepository.readSunTimes(),
                nowPlaying = deviceWidgetsRepository.readNowPlaying(),
                isDefaultHomeLauncher = appCatalogRepository.isDefaultHomeLauncher()
            )
        }

        if (saved == null) {
            persistCurrentState()
        }

        refreshWeather()
    }

    fun refreshOnResume() {
        viewModelScope.launch {
            val apps = appCatalogRepository.loadInstalledApps(persistedLaunchCounts, persistedLaunchTimes)
            val appMap = apps.associateBy { it.key }
            _uiState.update { state ->
                state.copy(
                    allApps = apps,
                    appMap = appMap,
                    suggestedApps = appCatalogRepository.buildSuggestions(apps),
                    appLibraryFolders = appCatalogRepository.buildAppLibraryFolders(apps),
                    calendar = telemetryRepository.readCalendarState(),
                    storage = telemetryRepository.readStorageState(),
                    battery = telemetryRepository.readBatteryState(),
                    isDefaultHomeLauncher = appCatalogRepository.isDefaultHomeLauncher()
                )
            }
            refreshDeviceWidgets()
        }
    }

    fun refreshDeviceWidgets() {
        viewModelScope.launch {
            val alarm = kotlinx.coroutines.withContext(kotlinx.coroutines.Dispatchers.IO) {
                deviceWidgetsRepository.readNextAlarm()
            }
            val sunTimes = kotlinx.coroutines.withContext(kotlinx.coroutines.Dispatchers.IO) {
                deviceWidgetsRepository.readSunTimes()
            }
            val nowPlaying = kotlinx.coroutines.withContext(kotlinx.coroutines.Dispatchers.IO) {
                deviceWidgetsRepository.readNowPlaying()
            }
            _uiState.update { it.copy(alarm = alarm, sunTimes = sunTimes, nowPlaying = nowPlaying) }
            applyAutomaticAppearance(sunTimes)
        }
    }

    fun setSettingsPage(page: Int) {
        _uiState.update { it.copy(settingsPage = page.coerceIn(0, 3)) }
    }

    fun setAppearanceMode(dark: Boolean) {
        _uiState.update {
            it.copy(
                iconStyleMode = if (dark) IconStyleMode.DARK else IconStyleMode.DEFAULT,
                appearanceAuto = false
            )
        }
        viewModelScope.launch { persistCurrentState() }
    }

    fun setAppearanceAuto(on: Boolean) {
        _uiState.update { it.copy(appearanceAuto = on) }
        viewModelScope.launch { persistCurrentState() }
        if (on) applyAutomaticAppearance(_uiState.value.sunTimes)
    }

    fun setIconPackIos(on: Boolean) {
        _uiState.update { it.copy(iconPackIos = on) }
        viewModelScope.launch { persistCurrentState() }
    }

    fun setIconSizeScale(scale: Float) {
        _uiState.update { it.copy(iconSizeScale = scale.coerceIn(0.8f, 1.3f)) }
        viewModelScope.launch { persistCurrentState() }
    }

    fun setMaxGridRows(rows: Int) {
        _uiState.update { it.copy(maxGridRows = rows.coerceIn(4, 8)) }
        viewModelScope.launch { persistCurrentState() }
    }

    /** Rows needed if [candidate] were placed after [existing] (for the max-rows limit). */
    fun rowsNeededFor(existing: List<HomeSlotItem>, candidate: HomeSlotItem): Int {
        val placed = com.example.ui.screens.placeItemsIntoGrid(listOf(candidate) + existing, columns = 4)
        return placed.maxOfOrNull { it.row + it.spanRows } ?: 0
    }

    fun setBoldText(on: Boolean) {
        _uiState.update { it.copy(boldText = on) }
        viewModelScope.launch { persistCurrentState() }
    }

    fun cycleCornerShape() {
        val entries = IconCornerShape.entries
        val next = entries[(entries.indexOf(_uiState.value.iconCornerShape) + 1) % entries.size]
        setIconCornerShape(next)
    }

    private fun applyAutomaticAppearance(sun: com.example.model.SunTimesState) {
        val state = _uiState.value
        if (!state.appearanceAuto) return
        if (state.iconStyleMode != IconStyleMode.DEFAULT && state.iconStyleMode != IconStyleMode.DARK) return
        val sunrise = sun.sunriseTimeMillis ?: return
        val sunset = sun.sunsetTimeMillis ?: return
        val now = System.currentTimeMillis()
        val target = if (now in sunrise until sunset) IconStyleMode.DEFAULT else IconStyleMode.DARK
        if (target != state.iconStyleMode) setIconStyleMode(target)
    }

    fun onNowPlayingPlayPause() = NowPlayingControl.playPause()
    fun onNowPlayingNext() = NowPlayingControl.skipNext()
    fun onNowPlayingPrevious() = NowPlayingControl.skipPrevious()

    fun refreshCalendar() {
        _uiState.update { it.copy(calendar = telemetryRepository.readCalendarState()) }
    }

    fun refreshWeather() {
        viewModelScope.launch {
            _uiState.update { it.copy(weather = it.weather.copy(isLoading = true)) }
            val result = weatherRepository.fetchWeather()
            _uiState.update { it.copy(weather = result) }
        }
    }

    fun hasCoarseLocationPermission(): Boolean = weatherRepository.hasCoarseLocationPermission()

    fun createDefaultLauncherIntent(): Intent = appCatalogRepository.createDefaultLauncherIntent()

    fun launchApp(app: InstalledApp): Boolean {
        if (app.key in _uiState.value.lockedAppKeys) {
            if (justUnlockedKeys.remove(app.key)) {
                // fall through: single-use unlock granted by MainActivity prompt
            } else {
                _uiState.update { it.copy(pendingUnlockAppKey = app.key) }
                return false
            }
        }
        val launched = appCatalogRepository.launchApp(app)
        if (launched) {
            val now = System.currentTimeMillis()
            val newCount = (persistedLaunchCounts[app.key] ?: 0) + 1
            persistedLaunchCounts[app.key] = newCount
            persistedLaunchTimes[app.key] = now

            _uiState.update { state ->
                val updatedApps = state.allApps.map {
                    if (it.key == app.key) it.copy(launchCount = newCount, lastLaunchMillis = now) else it
                }
                state.copy(
                    allApps = updatedApps,
                    appMap = updatedApps.associateBy { it.key },
                    suggestedApps = appCatalogRepository.buildSuggestions(updatedApps),
                    appLibraryFolders = appCatalogRepository.buildAppLibraryFolders(updatedApps),
                    activeModal = ActiveModalSheet.NONE,
                    expandedFolder = null,
                    spotlightQuery = "",
                    appLibraryQuery = ""
                )
            }
            viewModelScope.launch { persistCurrentState() }
        }
        return launched
    }

    fun setCurrentPage(index: Int) {
        _uiState.update { it.copy(currentPageIndex = index) }
    }

    fun showAppContextMenu(itemId: String, appKey: String, isDock: Boolean, bounds: ItemBoundsDp?) {
        val app = _uiState.value.appMap[appKey] ?: return
        _uiState.update {
            it.copy(
                appContextMenuTarget = AppContextMenuTarget(
                    itemId = itemId,
                    appKey = app.key,
                    packageName = app.packageName,
                    label = app.label,
                    isDock = isDock,
                    bounds = bounds ?: ItemBoundsDp()
                )
            )
        }
    }

    fun dismissAppContextMenu() {
        _uiState.update { it.copy(appContextMenuTarget = null) }
    }

    fun toggleLockApp() {
        val target = _uiState.value.appContextMenuTarget ?: return
        val key = target.appKey
        if (key in _uiState.value.lockedAppKeys) {
            _uiState.update {
                it.copy(lockedAppKeys = it.lockedAppKeys - key, appContextMenuTarget = null)
            }
            viewModelScope.launch { persistCurrentState() }
            return
        }
        val keyguard = getApplication<Application>().getSystemService(KeyguardManager::class.java)
        if (keyguard?.isDeviceSecure != true) {
            Toast.makeText(
                getApplication<Application>(),
                "Set a screen lock (PIN, pattern or password) first",
                Toast.LENGTH_LONG
            ).show()
            dismissAppContextMenu()
            return
        }
        _uiState.update {
            it.copy(lockedAppKeys = it.lockedAppKeys + key, appContextMenuTarget = null)
        }
        viewModelScope.launch { persistCurrentState() }
    }

    fun contextMenuEditScreen() {
        _uiState.update { it.copy(appContextMenuTarget = null) }
        enterEditMode(null)
    }

    fun onUnlockResult(success: Boolean) {
        val key = _uiState.value.pendingUnlockAppKey
        _uiState.update { it.copy(pendingUnlockAppKey = null) }
        if (success && key != null) {
            justUnlockedKeys.add(key)
            _uiState.value.appMap[key]?.let { launchApp(it) }
        }
    }

    /** Called after the system uninstall flow succeeds for [packageName]. */
    fun onAppUninstalled(packageName: String) {
        val keysToRemove = _uiState.value.allApps
            .filter { it.packageName == packageName }
            .map { it.key }
            .toSet()
        if (keysToRemove.isEmpty()) {
            refreshOnResume()
            return
        }
        _uiState.update { state ->
            val isTargetPackage = { k: String -> k in keysToRemove }
            state.copy(
                pages = state.pages.map { page ->
                    page.copy(items = page.items.filterNot { slot ->
                        slot is HomeSlotItem.AppShortcut && isTargetPackage(slot.appKey)
                    })
                },
                dockAppKeys = state.dockAppKeys.filterNot(isTargetPackage),
                lockedAppKeys = state.lockedAppKeys.filterNot(isTargetPackage).toSet(),
                appContextMenuTarget = null
            )
        }
        viewModelScope.launch { persistCurrentState() }
        refreshOnResume()
    }

    private fun appKeyForItemIdInState(state: LauncherUiState, itemId: String): String? =
        if (itemId.startsWith("dock_")) {
            itemId.removePrefix("dock_")
        } else {
            state.pages.asSequence()
                .flatMap { it.items }
                .filterIsInstance<HomeSlotItem.AppShortcut>()
                .firstOrNull { it.id == itemId }?.appKey
        }

    fun enterEditMode(initialSelectedId: String? = null) {
        _uiState.update {
            it.copy(
                isEditMode = true,
                showEditMenu = false,
                selectedHomeItemForMoveId = initialSelectedId
            )
        }
    }

    fun exitEditMode() {
        _uiState.update {
            it.copy(
                isEditMode = false,
                showEditMenu = false,
                selectedHomeItemForMoveId = null
            )
        }
    }

    fun toggleEditMenu(show: Boolean) {
        _uiState.update { it.copy(showEditMenu = show) }
    }

    fun selectOrSwapInEditMode(itemId: String) {
        val snapshot = _uiState.value
        val selectedKey = snapshot.selectedHomeItemForMoveId?.let { appKeyForItemIdInState(snapshot, it) }
        val tappedKey = appKeyForItemIdInState(snapshot, itemId)
        if (selectedKey in snapshot.lockedAppKeys || tappedKey in snapshot.lockedAppKeys) return
        val currentSelected = _uiState.value.selectedHomeItemForMoveId
        if (currentSelected == null) {
            _uiState.update { it.copy(selectedHomeItemForMoveId = itemId, showEditMenu = false) }
            return
        }
        if (currentSelected == itemId) {
            _uiState.update { it.copy(selectedHomeItemForMoveId = null) }
            return
        }

        val state = _uiState.value
        val isFirstDock = currentSelected.startsWith("dock_")
        val isSecondDock = itemId.startsWith("dock_")

        if (isFirstDock && isSecondDock) {
            val k1 = currentSelected.removePrefix("dock_")
            val k2 = itemId.removePrefix("dock_")
            val dock = state.dockAppKeys.toMutableList()
            val idx1 = dock.indexOf(k1)
            val idx2 = dock.indexOf(k2)
            if (idx1 != -1 && idx2 != -1) {
                dock[idx1] = k2
                dock[idx2] = k1
                _uiState.update { it.copy(dockAppKeys = dock, selectedHomeItemForMoveId = null) }
                viewModelScope.launch { persistCurrentState() }
            }
            return
        }

        if (!isFirstDock && !isSecondDock) {
            val pages = state.pages.toMutableList()
            val pIdx = state.currentPageIndex.coerceIn(0, pages.lastIndex)
            val page = pages.getOrNull(pIdx)
            if (page != null) {
                val items = page.items.toMutableList()
                val idx1 = items.indexOfFirst { it.id == currentSelected }
                val idx2 = items.indexOfFirst { it.id == itemId }
                if (idx1 != -1 && idx2 != -1) {
                    val tmp = items[idx1]
                    items[idx1] = items[idx2]
                    items[idx2] = tmp
                    pages[pIdx] = page.copy(items = items)
                    _uiState.update { it.copy(pages = pages, selectedHomeItemForMoveId = null) }
                    viewModelScope.launch { persistCurrentState() }
                    return
                }
            }
        }

        // Cross swap between Dock shortcut and Page shortcut
        if (isFirstDock xor isSecondDock) {
            val dockKey = if (isFirstDock) currentSelected.removePrefix("dock_") else itemId.removePrefix("dock_")
            val slotId = if (isFirstDock) itemId else currentSelected
            val pages = state.pages.toMutableList()
            val pIdx = state.currentPageIndex.coerceIn(0, pages.lastIndex)
            val page = pages.getOrNull(pIdx)
            val slotIdx = page?.items?.indexOfFirst { it.id == slotId } ?: -1
            val dockIdx = state.dockAppKeys.indexOf(dockKey)
            if (page != null && slotIdx != -1 && dockIdx != -1) {
                val targetSlot = page.items[slotIdx]
                if (targetSlot is HomeSlotItem.AppShortcut) {
                    val newDock = state.dockAppKeys.toMutableList()
                    newDock[dockIdx] = targetSlot.appKey
                    val newItems = page.items.toMutableList()
                    newItems[slotIdx] = targetSlot.copy(appKey = dockKey)
                    pages[pIdx] = page.copy(items = newItems)
                    _uiState.update {
                        it.copy(
                            pages = pages,
                            dockAppKeys = newDock,
                            selectedHomeItemForMoveId = null
                        )
                    }
                    viewModelScope.launch { persistCurrentState() }
                    return
                }
            }
        }

        _uiState.update { it.copy(selectedHomeItemForMoveId = itemId) }
    }

    fun removeHomeItem(pageId: String, itemId: String) {
        val slotAppKey = _uiState.value.pages.firstOrNull { it.id == pageId }
            ?.items?.filterIsInstance<HomeSlotItem.AppShortcut>()
            ?.firstOrNull { it.id == itemId }?.appKey
        if (slotAppKey != null && slotAppKey in _uiState.value.lockedAppKeys) return
        val removed = _uiState.value.pages
            .firstOrNull { it.id == pageId }
            ?.items?.filterIsInstance<HomeSlotItem.AppWidgetItem>()
            ?.firstOrNull { it.id == itemId }
        if (removed != null) {
            runCatching { appWidgetHost.deleteAppWidgetId(removed.appWidgetId) }
        }
        _uiState.update { state ->
            val updatedPages = state.pages.map { page ->
                if (page.id == pageId) page.copy(items = page.items.filterNot { it.id == itemId })
                else page
            }
            state.copy(
                pages = updatedPages,
                selectedHomeItemForMoveId = null
            )
        }
        viewModelScope.launch { persistCurrentState() }
    }

    fun removeDockApp(appKey: String) {
        _uiState.update { state ->
            state.copy(
                dockAppKeys = state.dockAppKeys.filterNot { it == appKey },
                selectedHomeItemForMoveId = null
            )
        }
        viewModelScope.launch { persistCurrentState() }
    }

    fun openModal(modal: ActiveModalSheet) {
        _uiState.update {
            it.copy(
                activeModal = modal,
                showEditMenu = false
            )
        }
    }

    fun dismissModal() {
        _uiState.update {
            it.copy(
                activeModal = ActiveModalSheet.NONE,
                spotlightQuery = "",
                appLibraryQuery = "",
                widgetSearchQuery = ""
            )
        }
    }

    fun openFolder(folder: AppLibraryFolder) {
        _uiState.update { it.copy(expandedFolder = folder) }
    }

    fun dismissFolder() {
        _uiState.update { it.copy(expandedFolder = null) }
    }

    fun updateSpotlightQuery(query: String) {
        _uiState.update { it.copy(spotlightQuery = query) }
    }

    fun updateAppLibraryQuery(query: String) {
        _uiState.update { it.copy(appLibraryQuery = query) }
    }

    fun updateWidgetSearchQuery(query: String) {
        _uiState.update { it.copy(widgetSearchQuery = query) }
    }

    fun addWidgetToCurrentPage(type: WidgetType) {
        val newItem = HomeSlotItem.WidgetCard(
            id = "w_${type.name.lowercase()}_${UUID.randomUUID().toString().take(5)}",
            widgetType = type
        )
        val currentPage = _uiState.value.pages.getOrNull(_uiState.value.currentPageIndex) ?: return
        if (rowsNeededFor(currentPage.items, newItem) > _uiState.value.maxGridRows) {
            Toast.makeText(
                getApplication<Application>(),
                "Home screen is full (max ${_uiState.value.maxGridRows} rows)",
                Toast.LENGTH_SHORT
            ).show()
            return
        }
        _uiState.update { state ->
            val pages = state.pages.toMutableList()
            val targetIdx = state.currentPageIndex.coerceIn(0, (pages.size - 1).coerceAtLeast(0))
            if (pages.isNotEmpty()) {
                val page = pages[targetIdx]
                pages[targetIdx] = page.copy(items = listOf(newItem) + page.items)
            }
            state.copy(
                pages = pages,
                activeModal = ActiveModalSheet.NONE,
                widgetSearchQuery = ""
            )
        }
        viewModelScope.launch { persistCurrentState() }
    }

    /**
     * Allocates and binds a third-party AppWidget. When the system bind confirmation
     * is required, the request is parked in uiState and MainActivity launches the
     * ACTION_APPWIDGET_BIND intent, reporting back via [onAppWidgetBindResult].
     */
    fun addAppWidget(provider: AppWidgetProviderInfo) {
        val appWidgetId = appWidgetHost.allocateAppWidgetId()
        val allowed = runCatching {
            AppWidgetManager.getInstance(getApplication<Application>()).bindAppWidgetIdIfAllowed(appWidgetId, provider.provider)
        }.getOrDefault(false)
        if (allowed) {
            insertAppWidget(provider, appWidgetId)
        } else {
            _uiState.update {
                it.copy(
                    pendingBindAppWidgetId = appWidgetId,
                    pendingBindProviderComponent = provider.provider.flattenToShortString()
                )
            }
        }
    }

    fun onAppWidgetBindResult(granted: Boolean) {
        val state = _uiState.value
        val appWidgetId = state.pendingBindAppWidgetId
        _uiState.update { it.copy(pendingBindAppWidgetId = -1, pendingBindProviderComponent = "") }
        if (appWidgetId == -1) return
        if (!granted) {
            runCatching { appWidgetHost.deleteAppWidgetId(appWidgetId) }
            return
        }
        val info = runCatching {
            AppWidgetManager.getInstance(getApplication<Application>()).getAppWidgetInfo(appWidgetId)
        }.getOrNull()
        if (info != null) {
            insertAppWidget(info, appWidgetId)
        } else {
            runCatching { appWidgetHost.deleteAppWidgetId(appWidgetId) }
        }
    }

    private fun insertAppWidget(provider: AppWidgetProviderInfo, appWidgetId: Int) {
        val label = runCatching { provider.loadLabel(getApplication<Application>().packageManager) }
            .getOrDefault(provider.provider.packageName)
        val item = HomeSlotItem.AppWidgetItem(
            id = "aw_$appWidgetId",
            appWidgetId = appWidgetId,
            providerComponent = provider.provider.flattenToShortString(),
            label = label,
            spanColumns = AppWidgetRepository.columnsFor(AppWidgetRepository.effectiveWidthDp(provider)),
            spanRows = AppWidgetRepository.rowsFor(AppWidgetRepository.effectiveHeightDp(provider))
        )
        val targetPage = _uiState.value.pages.getOrNull(_uiState.value.currentPageIndex)
        if (targetPage != null && rowsNeededFor(targetPage.items, item) > _uiState.value.maxGridRows) {
            runCatching { appWidgetHost.deleteAppWidgetId(appWidgetId) }
            Toast.makeText(
                getApplication<Application>(),
                "Home screen is full (max ${_uiState.value.maxGridRows} rows)",
                Toast.LENGTH_SHORT
            ).show()
            return
        }
        _uiState.update { state ->
            val pages = state.pages.toMutableList()
            val targetIdx = state.currentPageIndex.coerceIn(0, (pages.size - 1).coerceAtLeast(0))
            if (pages.isNotEmpty()) {
                val page = pages[targetIdx]
                pages[targetIdx] = page.copy(items = listOf(item) + page.items)
            }
            state.copy(pages = pages, activeModal = ActiveModalSheet.NONE, widgetSearchQuery = "")
        }
        viewModelScope.launch { persistCurrentState() }
    }

    fun addNewPage() {
        _uiState.update { state ->
            val newPage = HomePageModel(
                id = "page_${UUID.randomUUID().toString().take(6)}",
                items = emptyList()
            )
            state.copy(pages = state.pages + newPage)
        }
        viewModelScope.launch { persistCurrentState() }
    }

    fun deletePage(pageId: String) {
        _uiState.value.pages.firstOrNull { it.id == pageId }
            ?.items?.filterIsInstance<HomeSlotItem.AppWidgetItem>()
            ?.forEach { runCatching { appWidgetHost.deleteAppWidgetId(it.appWidgetId) } }
        _uiState.update { state ->
            if (state.pages.size <= 1) return@update state
            val updated = state.pages.filterNot { it.id == pageId }
            state.copy(
                pages = updated,
                currentPageIndex = state.currentPageIndex.coerceIn(0, updated.lastIndex)
            )
        }
        viewModelScope.launch { persistCurrentState() }
    }

    fun setIconStyleMode(mode: IconStyleMode) {
        _uiState.update { it.copy(iconStyleMode = mode) }
        viewModelScope.launch { persistCurrentState() }
    }

    fun setIconCornerShape(shape: IconCornerShape) {
        _uiState.update { it.copy(iconCornerShape = shape) }
        viewModelScope.launch { persistCurrentState() }
    }

    fun setTintColor(argb: Long) {
        _uiState.update { it.copy(tintColorArgb = argb) }
        viewModelScope.launch { persistCurrentState() }
    }

    fun setTintIntensity(value: Float) {
        _uiState.update { it.copy(tintIntensity = value.coerceIn(0.35f, 1f)) }
        viewModelScope.launch { persistCurrentState() }
    }

    fun setGlassBorderStrength(value: Float) {
        _uiState.update { it.copy(glassBorderStrength = value.coerceIn(0.15f, 1f)) }
        viewModelScope.launch { persistCurrentState() }
    }

    fun matchTintToWallpaper() {
        viewModelScope.launch {
            val dominant = IconProcessingEngine.extractWallpaperAccentColor(
                getApplication<Application>(),
                _uiState.value.wallpaper
            )
            _uiState.update { it.copy(tintColorArgb = dominant) }
            persistCurrentState()
        }
    }

    fun toggleIosSymbols() {
        _uiState.update { it.copy(useIosSymbols = !it.useIosSymbols) }
        viewModelScope.launch { persistCurrentState() }
    }

    fun toggleLargeIcons() {
        _uiState.update { it.copy(isLargeIcons = !it.isLargeIcons) }
        viewModelScope.launch { persistCurrentState() }
    }

    fun toggleDimWallpaper() {
        _uiState.update { state ->
            state.copy(wallpaper = state.wallpaper.copy(isDimmed = !state.wallpaper.isDimmed))
        }
        viewModelScope.launch { persistCurrentState() }
    }

    fun setCustomPhotoUri(uriString: String) {
        _uiState.update { state ->
            state.copy(
                wallpaper = state.wallpaper.copy(
                    source = WallpaperSource.CUSTOM_PHOTO,
                    customPhotoUri = uriString
                )
            )
        }
        viewModelScope.launch { persistCurrentState() }
    }

    fun updateWallpaperConfig(config: WallpaperConfig) {
        _uiState.update { it.copy(wallpaper = config) }
    }

    fun applyWallpaperConfig(config: WallpaperConfig) {
        _uiState.update {
            it.copy(
                wallpaper = config,
                activeModal = ActiveModalSheet.NONE
            )
        }
        viewModelScope.launch { persistCurrentState() }
    }

    private suspend fun persistCurrentState() {
        val state = _uiState.value
        val persisted = PersistedLauncherState(
            pages = LauncherPreferencesRepository.toPersistedPages(state.pages),
            dockAppKeys = state.dockAppKeys,
            iconStyleMode = state.iconStyleMode.name,
            iconCornerShape = state.iconCornerShape.name,
            tintColorArgb = state.tintColorArgb,
            tintIntensity = state.tintIntensity,
            glassBorderStrength = state.glassBorderStrength,
            useIosSymbols = state.useIosSymbols,
            isLargeIcons = state.isLargeIcons,
            wallpaper = LauncherPreferencesRepository.toPersistedWallpaper(state.wallpaper),
            lockedAppKeys = state.lockedAppKeys,
            appearanceAuto = state.appearanceAuto,
            iconPackIos = state.iconPackIos,
            iconSizeScale = state.iconSizeScale,
            maxGridRows = state.maxGridRows,
            boldText = state.boldText,
            launchCounts = persistedLaunchCounts.toMap(),
            lastLaunchTimes = persistedLaunchTimes.toMap()
        )
        prefsRepository.saveState(persisted)
    }
}
