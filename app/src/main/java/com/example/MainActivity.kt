package com.example

import android.Manifest
import android.app.KeyguardManager
import android.appwidget.AppWidgetManager
import android.net.Uri
import android.provider.Settings
import android.content.ComponentName
import android.content.Intent
import android.provider.AlarmClock
import android.graphics.Color
import android.os.Bundle
import android.speech.RecognizerIntent
import android.widget.Toast
import androidx.activity.ComponentActivity
import androidx.activity.SystemBarStyle
import androidx.activity.compose.BackHandler
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.activity.viewModels
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateDpAsState
import androidx.compose.animation.core.spring
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleIn
import androidx.compose.animation.scaleOut
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.pager.rememberPagerState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.Alignment
import androidx.compose.ui.graphics.RectangleShape
import androidx.compose.ui.graphics.Color as ComposeColor
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.unit.dp
import androidx.compose.ui.draw.BlurredEdgeTreatment
import androidx.compose.ui.draw.blur
import androidx.compose.ui.unit.dp
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import androidx.lifecycle.compose.LocalLifecycleOwner
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.model.ActiveModalSheet
import com.example.ui.LauncherViewModel
import com.example.ui.glass.IconVisualConfig
import com.example.ui.glass.LocalIconVisualConfig
import com.example.ui.glass.LocalGlassBackdrop
import com.example.ui.glass.WallpaperBackdrop
import com.kyant.backdrop.backdrops.layerBackdrop
import com.kyant.backdrop.backdrops.rememberLayerBackdrop
import com.kyant.backdrop.drawBackdrop
import com.kyant.backdrop.effects.blur as backdropBlur
import com.example.ui.glass.LauncherAppIconTile
import com.example.ui.screens.AddWidgetsSheet
import com.example.ui.screens.SettingsScreen
import com.example.ui.screens.AppContextMenuPanel
import com.example.ui.screens.AppLibraryAlphabeticalOverlay
import com.example.ui.screens.CustomizeIconsSheet
import com.example.ui.screens.EditPagesOverlay
import com.example.ui.screens.ExpandedFolderDialog
import com.example.ui.screens.HomePagerWorkspace
import com.example.ui.screens.SpotlightSearchOverlay
import com.example.ui.screens.WallpaperEditorScreen
import com.example.ui.theme.GlassLauncherTheme
import kotlinx.coroutines.launch

class MainActivity : ComponentActivity() {

    private val viewModel: LauncherViewModel by viewModels()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge(
            statusBarStyle = SystemBarStyle.dark(Color.TRANSPARENT),
            navigationBarStyle = SystemBarStyle.dark(Color.TRANSPARENT)
        )

        setContent {
            GlassLauncherTheme {
                GlassLauncherRoot(viewModel = viewModel)
            }
        }
    }

    override fun onNewIntent(intent: Intent) {
        super.onNewIntent(intent)
        // Pressing Home returns to first home page cleanly
        if (intent.action == Intent.ACTION_MAIN && intent.hasCategory(Intent.CATEGORY_HOME)) {
            viewModel.dismissFolder()
            viewModel.dismissModal()
            viewModel.exitEditMode()
            viewModel.setCurrentPage(0)
        }
    }
}

@Composable
private fun GlassLauncherRoot(viewModel: LauncherViewModel) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    val context = androidx.compose.ui.platform.LocalContext.current
    val lifecycleOwner = LocalLifecycleOwner.current
    val coroutineScope = rememberCoroutineScope()

    val pageCount = (uiState.pages.size + 1).coerceAtLeast(1)
    val pagerState = rememberPagerState(
        initialPage = 0,
        pageCount = { pageCount }
    )

    // Keep ViewModel synced with horizontal pager index
    LaunchedEffect(pagerState.currentPage, uiState.pages.size) {
        if (pagerState.currentPage < uiState.pages.size) {
            viewModel.setCurrentPage(pagerState.currentPage)
        }
    }

    // Refresh installed apps, battery, storage, calendar & launcher role on resume
    DisposableEffect(lifecycleOwner) {
        val observer = LifecycleEventObserver { _, event ->
            when (event) {
                Lifecycle.Event.ON_START -> viewModel.startAppWidgetHost()
                Lifecycle.Event.ON_RESUME -> viewModel.refreshOnResume()
                Lifecycle.Event.ON_STOP -> viewModel.stopAppWidgetHost()
                else -> Unit
            }
        }
        lifecycleOwner.lifecycle.addObserver(observer)
        onDispose { lifecycleOwner.lifecycle.removeObserver(observer) }
    }

    // Runtime permission launchers (Calendar & Coarse Location for Weather)
    val calendarPermissionLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestPermission()
    ) { _ ->
        viewModel.refreshCalendar()
    }

    val locationPermissionLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestPermission()
    ) { _ ->
        viewModel.refreshWeather()
    }

    // Zero-permission Android Photo Picker for Wallpaper -> Photo (PDF Page 10)
    val photoPickerLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.PickVisualMedia()
    ) { uri ->
        if (uri != null) {
            runCatching {
                context.contentResolver.takePersistableUriPermission(
                    uri,
                    Intent.FLAG_GRANT_READ_URI_PERMISSION
                )
            }
            viewModel.setCustomPhotoUri(uri.toString())
        }
    }

    // Third-party AppWidget bind confirmation (ACTION_APPWIDGET_BIND)
    val appWidgetBindLauncher = rememberLauncherForActivityResult(
        ActivityResultContracts.StartActivityForResult()
    ) { result ->
        viewModel.onAppWidgetBindResult(result.resultCode == android.app.Activity.RESULT_OK)
    }

    LaunchedEffect(uiState.pendingBindAppWidgetId, uiState.pendingBindProviderComponent) {
        val bindId = uiState.pendingBindAppWidgetId
        val compStr = uiState.pendingBindProviderComponent
        if (bindId != -1 && compStr.isNotEmpty()) {
            val component = ComponentName.unflattenFromString(compStr)
            if (component == null) {
                viewModel.onAppWidgetBindResult(false)
            } else {
                val bindIntent = Intent(AppWidgetManager.ACTION_APPWIDGET_BIND).apply {
                    putExtra(AppWidgetManager.EXTRA_APPWIDGET_ID, bindId)
                    putExtra(AppWidgetManager.EXTRA_APPWIDGET_PROVIDER, component)
                }
                runCatching { appWidgetBindLauncher.launch(bindIntent) }
                    .onFailure { viewModel.onAppWidgetBindResult(false) }
            }
        }
    }

    // When the wallpaper editor was opened from Settings > Wallpaper, return there.
    var returnToSettingsWallpaper by remember { mutableStateOf(false) }

    // App-lock unlock prompt (system device credential: PIN/password/biometric)
    val unlockLauncher = rememberLauncherForActivityResult(
        ActivityResultContracts.StartActivityForResult()
    ) { result ->
        viewModel.onUnlockResult(result.resultCode == android.app.Activity.RESULT_OK)
    }

    LaunchedEffect(uiState.pendingUnlockAppKey) {
        val key = uiState.pendingUnlockAppKey
        if (key != null) {
            val label = uiState.appMap[key]?.label ?: "this app"
            val keyguard = context.getSystemService(KeyguardManager::class.java)
            val intent = keyguard?.createConfirmDeviceCredentialIntent(
                "Unlock $label",
                "Confirm your screen lock to open $label"
            )
            if (intent == null) {
                viewModel.onUnlockResult(false)
                Toast.makeText(context, "No screen lock set on this device", Toast.LENGTH_SHORT).show()
            } else {
                runCatching { unlockLauncher.launch(intent) }
                    .onFailure { viewModel.onUnlockResult(false) }
            }
        }
    }

    // Uninstall flow (system confirmation dialog)
    var pendingDeletePackage by remember { mutableStateOf<String?>(null) }
    val deleteLauncher = rememberLauncherForActivityResult(
        ActivityResultContracts.StartActivityForResult()
    ) { result ->
        val pkg = pendingDeletePackage
        pendingDeletePackage = null
        if (result.resultCode == android.app.Activity.RESULT_OK && pkg != null) {
            viewModel.onAppUninstalled(pkg)
        }
    }

    // Default Launcher Role / Home Settings launcher
    val homeRoleLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.StartActivityForResult()
    ) {
        viewModel.refreshOnResume()
    }

    // Speech Recognizer launcher for Spotlight Mic button (PDF Page 2)
    val voiceSearchLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.StartActivityForResult()
    ) { result ->
        val spoken = result.data
            ?.getStringArrayListExtra(RecognizerIntent.EXTRA_RESULTS)
            ?.firstOrNull()
        if (!spoken.isNullOrBlank()) {
            viewModel.updateSpotlightQuery(spoken)
        }
    }

    // Back button handling across all launcher states & overlays
    BackHandler(
        enabled = uiState.expandedFolder != null ||
            uiState.activeModal != ActiveModalSheet.NONE ||
            uiState.showEditMenu ||
            uiState.isEditMode ||
            pagerState.currentPage != 0
    ) {
        when {
            uiState.expandedFolder != null -> viewModel.dismissFolder()
            uiState.activeModal != ActiveModalSheet.NONE -> viewModel.dismissModal()
            uiState.showEditMenu -> viewModel.toggleEditMenu(false)
            uiState.isEditMode -> viewModel.exitEditMode()
            pagerState.currentPage != 0 -> coroutineScope.launch {
                pagerState.animateScrollToPage(0)
            }
        }
    }

    val isOnAppLibrary = pagerState.currentPage >= uiState.pages.size

    // Wallpaper-only blur now applies just to the App Library page itself;
    // covering menus blur the WHOLE home screen behind them (below), like iOS.
    val extraBlur = if (isOnAppLibrary) 16.dp else 0.dp

    val backgroundBlurTarget = when {
        uiState.activeModal == ActiveModalSheet.SPOTLIGHT -> 28.dp
        uiState.activeModal == ActiveModalSheet.APP_LIBRARY_SEARCH -> 28.dp
        uiState.expandedFolder != null -> 24.dp
        uiState.activeModal == ActiveModalSheet.EDIT_PAGES -> 22.dp
        uiState.activeModal == ActiveModalSheet.ADD_WIDGETS -> 18.dp
        else -> 0.dp // Customize/Wallpaper keep a sharp live preview; edit mode stays lively.
    }
    val backgroundBlur by animateDpAsState(
        targetValue = backgroundBlurTarget,
        animationSpec = spring(dampingRatio = Spring.DampingRatioNoBouncy, stiffness = Spring.StiffnessMedium),
        label = "home_background_blur"
    )

    val parallax = (pagerState.currentPage + pagerState.currentPageOffsetFraction) /
        pageCount.toFloat().coerceAtLeast(1f)

    val glassBackdrop = rememberLayerBackdrop()
    val homeBackdrop = rememberLayerBackdrop()

    CompositionLocalProvider(
        LocalGlassBackdrop provides glassBackdrop,
        LocalIconVisualConfig provides IconVisualConfig(
            cornerShape = uiState.iconCornerShape,
            tintIntensity = uiState.tintIntensity,
            glassBorderStrength = uiState.glassBorderStrength,
            useIosSymbols = uiState.useIosSymbols,
            boldText = uiState.boldText,
            iconPackIos = uiState.iconPackIos,
            iconSizeScale = uiState.iconSizeScale
        )
    ) {
    Box(modifier = Modifier.fillMaxSize()) {
        // Home (wallpaper + pager) sits in its own layer so covering menus can
        // frost the entire page behind them instead of leaving it sharp/dark.
        Box(
            modifier = Modifier
                .fillMaxSize()
                .layerBackdrop(homeBackdrop)
                .then(
                    if (backgroundBlur > 0.5.dp) {
                        Modifier.blur(radius = backgroundBlur, edgeTreatment = BlurredEdgeTreatment.Rectangle)
                    } else {
                        Modifier
                    }
                )
        ) {
        // Live wallpaper captured as the shared backdrop layer for true liquid glass.
        Box(modifier = Modifier.fillMaxSize().layerBackdrop(glassBackdrop)) {
            WallpaperBackdrop(
                config = uiState.wallpaper,
                extraBlur = extraBlur,
                parallaxProgress = parallax
            )
        }

        HomePagerWorkspace(
            uiState = uiState,
            pagerState = pagerState,
            appCatalogRepository = viewModel.appCatalogRepository,
            onAppClick = { app -> viewModel.launchApp(app) },
            onItemLongPress = { itemId ->
                if (!uiState.isEditMode) {
                    viewModel.enterEditMode(itemId)
                } else if (uiState.showEditMenu) {
                    viewModel.toggleEditMenu(false)
                }
            },
            onSelectItemInEditMode = { itemId -> viewModel.selectOrSwapInEditMode(itemId) },
            onRemoveHomeItem = { pageId, itemId -> viewModel.removeHomeItem(pageId, itemId) },
            onRemoveDockApp = { appKey -> viewModel.removeDockApp(appKey) },
            onDockAppClick = { app -> viewModel.launchApp(app) },
            onToggleEditMenu = { show -> viewModel.toggleEditMenu(show) },
            onExitEditMode = { viewModel.exitEditMode() },
            onOpenSpotlight = { viewModel.openModal(ActiveModalSheet.SPOTLIGHT) },
            onOpenAppLibraryPage = {
                coroutineScope.launch {
                    pagerState.animateScrollToPage(uiState.pages.size)
                }
            },
            onOpenAppLibrarySearch = { viewModel.openModal(ActiveModalSheet.APP_LIBRARY_SEARCH) },
            onOpenAddWidgets = { viewModel.openModal(ActiveModalSheet.ADD_WIDGETS) },
            onOpenEditPages = { viewModel.openModal(ActiveModalSheet.EDIT_PAGES) },
            onOpenCustomize = { viewModel.openModal(ActiveModalSheet.CUSTOMIZE_ICONS) },
            onOpenWallpaper = { viewModel.openModal(ActiveModalSheet.WALLPAPER_EDITOR) },
            onOpenSettings = {
                viewModel.setSettingsPage(0)
                viewModel.openModal(ActiveModalSheet.SETTINGS)
            },
            onSetDefaultLauncher = {
                viewModel.toggleEditMenu(false)
                runCatching {
                    homeRoleLauncher.launch(viewModel.createDefaultLauncherIntent())
                }
            },
            onRequestCalendarPermission = {
                calendarPermissionLauncher.launch(Manifest.permission.READ_CALENDAR)
            },
            onRefreshWeather = {
                if (!viewModel.hasCoarseLocationPermission()) {
                    locationPermissionLauncher.launch(Manifest.permission.ACCESS_COARSE_LOCATION)
                } else {
                    viewModel.refreshWeather()
                }
            },
            onOpenFolder = { folder -> viewModel.openFolder(folder) },
            onAppLongPress = { itemId, appKey, isDock, bounds ->
                viewModel.showAppContextMenu(itemId, appKey, isDock, bounds)
            },
            appWidgetHost = viewModel.appWidgetHost,
            onNowPlayingPlayPause = { viewModel.onNowPlayingPlayPause() },
            onNowPlayingNext = { viewModel.onNowPlayingNext() },
            onNowPlayingPrevious = { viewModel.onNowPlayingPrevious() },
            onOpenAlarms = {
                runCatching {
                    context.startActivity(
                        Intent(AlarmClock.ACTION_SHOW_ALARMS)
                            .addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
                    )
                }.onFailure {
                    Toast.makeText(context, "No alarm app found", Toast.LENGTH_SHORT).show()
                }
            },
            onJumpToPage = { idx ->
                coroutineScope.launch {
                    pagerState.animateScrollToPage(idx)
                }
            }
        )
        } // end blurred home layer

        // Selective blur for the long-press action panel: everything blurs except
        // the pressed app, which is redrawn sharp (lifted) on top of the frost.
        AnimatedVisibility(
            visible = uiState.appContextMenuTarget != null,
            enter = fadeIn(),
            exit = fadeOut()
        ) {
            val ctxTarget = uiState.appContextMenuTarget
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .drawBackdrop(
                        backdrop = homeBackdrop,
                        shape = { RectangleShape },
                        effects = { backdropBlur(20.dp.toPx()) },
                        onDrawSurface = { drawRect(ComposeColor.Black.copy(alpha = 0.20f)) }
                    )
            ) {
                val app = ctxTarget?.let { uiState.appMap[it.appKey] }
                if (app != null && ctxTarget.bounds.width > 0f && ctxTarget.bounds.height > 0f) {
                    Box(
                        contentAlignment = Alignment.Center,
                        modifier = Modifier
                            .offset(x = ctxTarget.bounds.left.dp, y = ctxTarget.bounds.top.dp)
                            .size(width = ctxTarget.bounds.width.dp, height = ctxTarget.bounds.height.dp)
                    ) {
                        Box(
                            modifier = Modifier.graphicsLayer {
                                scaleX = 1.12f
                                scaleY = 1.12f
                            }
                        ) {
                            LauncherAppIconTile(
                                app = app,
                                appCatalogRepository = viewModel.appCatalogRepository,
                                iconStyleMode = uiState.iconStyleMode,
                                tintColor = androidx.compose.ui.graphics.Color(uiState.tintColorArgb),
                                isLargeIcons = uiState.isLargeIcons,
                                isLocked = ctxTarget.appKey in uiState.lockedAppKeys,
                                iconSize = minOf(60.dp, (ctxTarget.bounds.width * 0.74f).dp),
                                tileWidth = ctxTarget.bounds.width.dp,
                                onClick = {}
                            )
                        }
                    }
                }
            }
        }

        // Long-press app action panel (Lock / Edit screen / App info / Delete)
        AnimatedVisibility(
            visible = uiState.appContextMenuTarget != null,
            enter = fadeIn() + scaleIn(
                initialScale = 0.92f,
                animationSpec = spring(dampingRatio = Spring.DampingRatioMediumBouncy)
            ),
            exit = fadeOut() + scaleOut(targetScale = 0.95f)
        ) {
            uiState.appContextMenuTarget?.let { target ->
                AppContextMenuPanel(
                    target = target,
                    isLocked = target.appKey in uiState.lockedAppKeys,
                    onDismiss = { viewModel.dismissAppContextMenu() },
                    onLockToggle = { viewModel.toggleLockApp() },
                    onEditScreen = { viewModel.contextMenuEditScreen() },
                    onAppInfo = { pkg ->
                        viewModel.dismissAppContextMenu()
                        runCatching {
                            context.startActivity(
                                Intent(Settings.ACTION_APPLICATION_DETAILS_SETTINGS, Uri.parse("package:$pkg"))
                                    .addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
                            )
                        }.onFailure {
                            Toast.makeText(context, "Couldn't open App info", Toast.LENGTH_SHORT).show()
                        }
                    },
                    onDelete = { pkg ->
                        pendingDeletePackage = pkg
                        viewModel.dismissAppContextMenu()
                        runCatching {
                            deleteLauncher.launch(
                                Intent(Intent.ACTION_DELETE, Uri.parse("package:$pkg"))
                            )
                        }.onFailure {
                            pendingDeletePackage = null
                            Toast.makeText(context, "Couldn't uninstall $pkg", Toast.LENGTH_SHORT).show()
                        }
                    }
                )
            }
        }

        // Expanded App Library Folder Modal (PDF Page 3)
        AnimatedVisibility(
            visible = uiState.expandedFolder != null,
            enter = fadeIn() + scaleIn(
                initialScale = 0.88f,
                animationSpec = spring(dampingRatio = Spring.DampingRatioMediumBouncy)
            ),
            exit = fadeOut() + scaleOut(targetScale = 0.9f)
        ) {
            uiState.expandedFolder?.let { folder ->
                ExpandedFolderDialog(
                    folder = folder,
                    appCatalogRepository = viewModel.appCatalogRepository,
                    iconStyleMode = uiState.iconStyleMode,
                    tintColor = androidx.compose.ui.graphics.Color(uiState.tintColorArgb),
                    onAppClick = { app -> viewModel.launchApp(app) },
                    onDismiss = { viewModel.dismissFolder() }
                )
            }
        }

        // Spotlight Search Overlay (PDF Page 2)
        AnimatedVisibility(
            visible = uiState.activeModal == ActiveModalSheet.SPOTLIGHT,
            enter = fadeIn(spring(stiffness = Spring.StiffnessMedium)) + slideInVertically { -it / 6 },
            exit = fadeOut() + slideOutVertically { -it / 6 }
        ) {
            SpotlightSearchOverlay(
                uiState = uiState,
                appCatalogRepository = viewModel.appCatalogRepository,
                onQueryChange = { viewModel.updateSpotlightQuery(it) },
                onAppClick = { app -> viewModel.launchApp(app) },
                onVoiceSearchClick = {
                    val speechIntent = Intent(RecognizerIntent.ACTION_RECOGNIZE_SPEECH).apply {
                        putExtra(
                            RecognizerIntent.EXTRA_LANGUAGE_MODEL,
                            RecognizerIntent.LANGUAGE_MODEL_FREE_FORM
                        )
                        putExtra(RecognizerIntent.EXTRA_PROMPT, "Search apps")
                    }
                    runCatching { voiceSearchLauncher.launch(speechIntent) }
                        .onFailure {
                            Toast.makeText(
                                context,
                                "Voice search is not available on this device",
                                Toast.LENGTH_SHORT
                            ).show()
                        }
                },
                onDismiss = { viewModel.dismissModal() }
            )
        }

        // App Library Alphabetical A-Z Search Overlay (PDF Page 4)
        AnimatedVisibility(
            visible = uiState.activeModal == ActiveModalSheet.APP_LIBRARY_SEARCH,
            enter = fadeIn() + slideInVertically { it / 10 },
            exit = fadeOut() + slideOutVertically { it / 10 }
        ) {
            AppLibraryAlphabeticalOverlay(
                uiState = uiState,
                appCatalogRepository = viewModel.appCatalogRepository,
                onQueryChange = { viewModel.updateAppLibraryQuery(it) },
                onAppClick = { app -> viewModel.launchApp(app) },
                onDismiss = { viewModel.dismissModal() }
            )
        }

        // Add Widgets Sheet (PDF Page 7)
        AnimatedVisibility(
            visible = uiState.activeModal == ActiveModalSheet.ADD_WIDGETS,
            enter = fadeIn() + slideInVertically(spring(dampingRatio = Spring.DampingRatioLowBouncy)) { it },
            exit = fadeOut() + slideOutVertically { it }
        ) {
            AddWidgetsSheet(
                uiState = uiState,
                appCatalogRepository = viewModel.appCatalogRepository,
                onSearchChange = { viewModel.updateWidgetSearchQuery(it) },
                onAddWidget = { type -> viewModel.addWidgetToCurrentPage(type) },
                onAddAppWidget = { info -> viewModel.addAppWidget(info) },
                onRequestCalendarPermission = {
                    calendarPermissionLauncher.launch(Manifest.permission.READ_CALENDAR)
                },
                onDismiss = { viewModel.dismissModal() }
            )
        }

        // Edit Pages Overview (PDF Page 8)
        AnimatedVisibility(
            visible = uiState.activeModal == ActiveModalSheet.EDIT_PAGES,
            enter = fadeIn() + scaleIn(initialScale = 0.94f),
            exit = fadeOut() + scaleOut(targetScale = 0.94f)
        ) {
            EditPagesOverlay(
                uiState = uiState,
                appCatalogRepository = viewModel.appCatalogRepository,
                onSelectPage = { idx ->
                    viewModel.dismissModal()
                    coroutineScope.launch { pagerState.animateScrollToPage(idx) }
                },
                onDeletePage = { pageId -> viewModel.deletePage(pageId) },
                onAddPage = { viewModel.addNewPage() },
                onDone = { viewModel.dismissModal() }
            )
        }

        // Customize Icons Sheet (PDF Page 9)
        AnimatedVisibility(
            visible = uiState.activeModal == ActiveModalSheet.CUSTOMIZE_ICONS,
            enter = fadeIn() + slideInVertically(spring(dampingRatio = Spring.DampingRatioLowBouncy)) { it },
            exit = fadeOut() + slideOutVertically { it }
        ) {
            CustomizeIconsSheet(
                uiState = uiState,
                appCatalogRepository = viewModel.appCatalogRepository,
                onToggleDimWallpaper = { viewModel.toggleDimWallpaper() },
                onToggleLargeIcons = { viewModel.toggleLargeIcons() },
                onSelectStyle = { mode -> viewModel.setIconStyleMode(mode) },
                onSelectCornerShape = { shape -> viewModel.setIconCornerShape(shape) },
                onSelectTintColor = { argb -> viewModel.setTintColor(argb) },
                onTintIntensityChange = { value -> viewModel.setTintIntensity(value) },
                onGlassBorderStrengthChange = { value -> viewModel.setGlassBorderStrength(value) },
                onToggleIosSymbols = { viewModel.toggleIosSymbols() },
                onMatchWallpaperColor = { viewModel.matchTintToWallpaper() },
                onDismiss = { viewModel.dismissModal() }
            )
        }

        // Settings (main list / Appearance / Wallpaper)
        AnimatedVisibility(
            visible = uiState.activeModal == ActiveModalSheet.SETTINGS,
            enter = fadeIn() + slideInVertically(spring(dampingRatio = Spring.DampingRatioLowBouncy)) { it },
            exit = fadeOut() + slideOutVertically { it }
        ) {
            SettingsScreen(
                uiState = uiState,
                onClose = { viewModel.dismissModal() },
                onPageChange = { page -> viewModel.setSettingsPage(page) },
                onSetDefaultLauncher = {
                    runCatching {
                        homeRoleLauncher.launch(viewModel.createDefaultLauncherIntent())
                    }.onFailure {
                        Toast.makeText(context, "Couldn't open launcher settings", Toast.LENGTH_SHORT).show()
                    }
                },
                onOpenWallpaperEditor = {
                    returnToSettingsWallpaper = true
                    viewModel.openModal(ActiveModalSheet.WALLPAPER_EDITOR)
                },
                onOpenCustomize = { viewModel.openModal(ActiveModalSheet.CUSTOMIZE_ICONS) },
                onSelectAppearanceDark = { dark -> viewModel.setAppearanceMode(dark) },
                onToggleAutoAppearance = { on -> viewModel.setAppearanceAuto(on) },
                onToggleBoldText = { on -> viewModel.setBoldText(on) },
                onTextSizeTap = { viewModel.toggleLargeIcons() },
                onDisplayZoomTap = { viewModel.cycleCornerShape() },
                appCatalogRepository = viewModel.appCatalogRepository,
                onSelectIconPackIos = { on -> viewModel.setIconPackIos(on) },
                onIconSizeScaleChange = { scale -> viewModel.setIconSizeScale(scale) },
                onSelectIconStyle = { mode -> viewModel.setIconStyleMode(mode) },
                onCycleMaxRows = {
                    val next = if (uiState.maxGridRows >= 8) 4 else uiState.maxGridRows + 1
                    viewModel.setMaxGridRows(next)
                }
            )
        }

        // Wallpaper Picker & Editor Screen (PDF Page 10)
        AnimatedVisibility(
            visible = uiState.activeModal == ActiveModalSheet.WALLPAPER_EDITOR,
            enter = fadeIn() + slideInVertically { it / 6 },
            exit = fadeOut() + slideOutVertically { it / 6 }
        ) {
            WallpaperEditorScreen(
                uiState = uiState,
                appCatalogRepository = viewModel.appCatalogRepository,
                onPickPhoto = {
                    photoPickerLauncher.launch(
                        PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly)
                    )
                },
                onUpdateDraft = { config -> viewModel.updateWallpaperConfig(config) },
                onApply = { config ->
                    viewModel.applyWallpaperConfig(config)
                    if (returnToSettingsWallpaper) {
                        returnToSettingsWallpaper = false
                        viewModel.openModal(ActiveModalSheet.SETTINGS)
                    }
                },
                onCancel = {
                    if (returnToSettingsWallpaper) {
                        returnToSettingsWallpaper = false
                        viewModel.openModal(ActiveModalSheet.SETTINGS)
                    } else {
                        viewModel.dismissModal()
                    }
                }
            )
        }
    }
    }
}
