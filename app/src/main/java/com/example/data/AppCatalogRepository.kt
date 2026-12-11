package com.example.data

import android.app.role.RoleManager
import android.content.ComponentName
import android.content.Context
import android.content.Intent
import android.content.pm.ApplicationInfo
import android.content.pm.PackageManager
import android.content.pm.ResolveInfo
import android.os.Build
import android.provider.Settings
import com.example.model.AppCategory
import com.example.model.AppLibraryFolder
import com.example.model.InstalledApp
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.util.concurrent.ConcurrentHashMap

class AppCatalogRepository(private val context: Context) {

    private val packageManager: PackageManager = context.packageManager
    private val processedIconCache = ConcurrentHashMap<String, ProcessedAppIcons>()

    suspend fun loadInstalledApps(
        launchCounts: Map<String, Int> = emptyMap(),
        lastLaunchTimes: Map<String, Long> = emptyMap()
    ): List<InstalledApp> = withContext(Dispatchers.IO) {
        val intent = Intent(Intent.ACTION_MAIN).apply {
            addCategory(Intent.CATEGORY_LAUNCHER)
        }
        val resolveInfos: List<ResolveInfo> = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            packageManager.queryIntentActivities(
                intent,
                PackageManager.ResolveInfoFlags.of(PackageManager.MATCH_ALL.toLong())
            )
        } else {
            @Suppress("DEPRECATION")
            packageManager.queryIntentActivities(intent, 0)
        }

        val selfPackage = context.packageName
        val seenKeys = HashSet<String>()

        resolveInfos.mapNotNull { info ->
            val activityInfo = info.activityInfo ?: return@mapNotNull null
            val pkg = activityInfo.packageName
            if (pkg == selfPackage) return@mapNotNull null
            val act = activityInfo.name
            val key = "$pkg/$act"
            if (!seenKeys.add(key)) return@mapNotNull null

            val label = info.loadLabel(packageManager)?.toString()?.trim().orEmpty()
                .ifEmpty { pkg.substringAfterLast('.') }

            val installTime = runCatching {
                if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
                    packageManager.getPackageInfo(pkg, PackageManager.PackageInfoFlags.of(0)).firstInstallTime
                } else {
                    @Suppress("DEPRECATION")
                    packageManager.getPackageInfo(pkg, 0).firstInstallTime
                }
            }.getOrDefault(0L)

            val category = classifyApp(activityInfo.applicationInfo, pkg, label)

            InstalledApp(
                packageName = pkg,
                activityName = act,
                label = label,
                category = category,
                installTimeMillis = installTime,
                launchCount = launchCounts[key] ?: 0,
                lastLaunchMillis = lastLaunchTimes[key] ?: 0L
            )
        }.sortedBy { it.label.lowercase() }
    }

    suspend fun getProcessedAppIcons(packageName: String, activityName: String): ProcessedAppIcons? {
        val key = "$packageName/$activityName"
        processedIconCache[key]?.let { return it }

        return withContext(Dispatchers.IO) {
            runCatching {
                val component = ComponentName(packageName, activityName)
                val drawable = packageManager.getActivityIcon(component)
                IconProcessingEngine.processDrawable(drawable).also { processed ->
                    processedIconCache[key] = processed
                }
            }.getOrNull()
        }
    }

    fun launchApp(app: InstalledApp): Boolean {
        return runCatching {
            val intent = Intent(Intent.ACTION_MAIN).apply {
                addCategory(Intent.CATEGORY_LAUNCHER)
                component = ComponentName(app.packageName, app.activityName)
                flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_RESET_TASK_IF_NEEDED
            }
            context.startActivity(intent)
            true
        }.getOrElse {
            runCatching {
                val fallback = packageManager.getLaunchIntentForPackage(app.packageName)?.apply {
                    addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
                } ?: return false
                context.startActivity(fallback)
                true
            }.getOrDefault(false)
        }
    }

    fun isDefaultHomeLauncher(): Boolean {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
            val roleManager = context.getSystemService(RoleManager::class.java)
            if (roleManager != null && roleManager.isRoleAvailable(RoleManager.ROLE_HOME)) {
                return roleManager.isRoleHeld(RoleManager.ROLE_HOME)
            }
        }
        val homeIntent = Intent(Intent.ACTION_MAIN).apply {
            addCategory(Intent.CATEGORY_HOME)
        }
        val resolved = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            packageManager.resolveActivity(
                homeIntent,
                PackageManager.ResolveInfoFlags.of(PackageManager.MATCH_DEFAULT_ONLY.toLong())
            )
        } else {
            @Suppress("DEPRECATION")
            packageManager.resolveActivity(homeIntent, PackageManager.MATCH_DEFAULT_ONLY)
        }
        return resolved?.activityInfo?.packageName == context.packageName
    }

    fun createDefaultLauncherIntent(): Intent {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
            val roleManager = context.getSystemService(RoleManager::class.java)
            if (roleManager != null && roleManager.isRoleAvailable(RoleManager.ROLE_HOME) && !roleManager.isRoleHeld(RoleManager.ROLE_HOME)) {
                return roleManager.createRequestRoleIntent(RoleManager.ROLE_HOME)
            }
        }
        return Intent(Settings.ACTION_HOME_SETTINGS)
    }

    fun buildSuggestions(apps: List<InstalledApp>, limit: Int = 7): List<InstalledApp> {
        if (apps.isEmpty()) return emptyList()
        val sorted = apps.sortedWith(
            compareByDescending<InstalledApp> { it.launchCount }
                .thenByDescending { it.lastLaunchMillis }
                .thenBy { priorityScore(it) }
                .thenBy { it.label.lowercase() }
        )
        return sorted.take(limit)
    }

    fun buildAppLibraryFolders(apps: List<InstalledApp>): List<AppLibraryFolder> {
        if (apps.isEmpty()) return emptyList()

        val folders = mutableListOf<AppLibraryFolder>()
        folders += AppLibraryFolder(
            category = AppCategory.SUGGESTIONS,
            apps = buildSuggestions(apps, limit = 16)
        )
        folders += AppLibraryFolder(
            category = AppCategory.RECENTLY_ADDED,
            apps = apps.sortedByDescending { it.installTimeMillis }.take(16)
        )

        val orderedCategories = listOf(
            AppCategory.MUSIC_AUDIO,
            AppCategory.PHOTO_VIDEO,
            AppCategory.SOCIAL,
            AppCategory.PRODUCTIVITY,
            AppCategory.UTILITIES,
            AppCategory.GAMES
        )
        for (category in orderedCategories) {
            val inCat = apps.filter { it.category == category }
            if (inCat.isNotEmpty()) {
                folders += AppLibraryFolder(category = category, apps = inCat)
            }
        }
        return folders
    }

    private fun priorityScore(app: InstalledApp): Int {
        val text = "${app.packageName} ${app.label}".lowercase()
        return when {
            text.contains("whatsapp") || text.contains("messaging") || text.contains("messages") -> 0
            text.contains("chrome") || text.contains("browser") || text.contains("safari") -> 1
            text.contains("chatgpt") || text.contains("gemini") || text.contains("assistant") -> 2
            text.contains("camera") -> 3
            text.contains("photo") || text.contains("gallery") -> 4
            text.contains("instagram") || text.contains("youtube") -> 5
            text.contains("settings") -> 6
            else -> 20
        }
    }

    private fun classifyApp(appInfo: ApplicationInfo, pkg: String, label: String): AppCategory {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            when (appInfo.category) {
                ApplicationInfo.CATEGORY_GAME -> return AppCategory.GAMES
                ApplicationInfo.CATEGORY_AUDIO -> return AppCategory.MUSIC_AUDIO
                ApplicationInfo.CATEGORY_VIDEO, ApplicationInfo.CATEGORY_IMAGE -> return AppCategory.PHOTO_VIDEO
                ApplicationInfo.CATEGORY_SOCIAL -> return AppCategory.SOCIAL
                ApplicationInfo.CATEGORY_PRODUCTIVITY -> return AppCategory.PRODUCTIVITY
                else -> Unit
            }
        }
        val combined = "$pkg $label".lowercase()
        return when {
            listOf("music", "spotify", "audio", "sound", "podcast", "radio", "recorder").any { combined.contains(it) } ->
                AppCategory.MUSIC_AUDIO
            listOf("camera", "photo", "gallery", "video", "youtube", "netflix", "snapseed", "editor", "tiktok").any { combined.contains(it) } ->
                AppCategory.PHOTO_VIDEO
            listOf("whatsapp", "telegram", "instagram", "facebook", "twitter", "discord", "messenger", "chat", "sms", "mms", "dialer", "phone", "contacts", "mail", "gmail").any { combined.contains(it) } ->
                AppCategory.SOCIAL
            listOf("game", "playgames", "chess", "puzzle", "arcade", "roblox", "minecraft").any { combined.contains(it) } ->
                AppCategory.GAMES
            listOf("docs", "sheets", "slides", "notes", "keep", "calendar", "drive", "notion", "code", "ide", "studio", "claude", "openai", "chatgpt", "browser", "chrome").any { combined.contains(it) } ->
                AppCategory.PRODUCTIVITY
            else -> AppCategory.UTILITIES
        }
    }
}
