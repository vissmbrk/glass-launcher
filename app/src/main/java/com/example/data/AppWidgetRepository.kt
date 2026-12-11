package com.example.data

import android.appwidget.AppWidgetManager
import android.appwidget.AppWidgetProviderInfo
import android.content.Context
import com.example.model.WidgetApp
import kotlin.math.roundToInt

object AppWidgetRepository {

    /** All installed apps that offer at least one AppWidget provider, A–Z by label. */
    fun loadWidgetApps(context: Context): List<WidgetApp> {
        val manager = AppWidgetManager.getInstance(context) ?: return emptyList()
        val providers = try {
            manager.installedProviders
        } catch (e: Exception) {
            emptyList()
        }
        val pm = context.packageManager
        return providers
            .groupBy { it.provider.packageName }
            .map { (pkg, infos) ->
                val label = try {
                    val appInfo = pm.getApplicationInfo(pkg, 0)
                    pm.getApplicationLabel(appInfo).toString()
                } catch (e: Exception) {
                    pkg.substringAfterLast('.')
                }
                WidgetApp(packageName = pkg, label = label, providers = infos)
            }
            .sortedBy { it.label.lowercase() }
    }

    fun effectiveWidthDp(info: AppWidgetProviderInfo): Int =
        info.targetCellWidth.takeIf { it > 0 } ?: info.minWidth.takeIf { it > 0 } ?: 250

    fun effectiveHeightDp(info: AppWidgetProviderInfo): Int =
        info.targetCellHeight.takeIf { it > 0 } ?: info.minHeight.takeIf { it > 0 } ?: 110

    /** Approx launcher grid cells (≈82dp per cell incl. gap) for spans and the "3 × 1" caption. */
    fun columnsFor(widthDp: Int): Int = (widthDp / 82f).roundToInt().coerceIn(1, 4)

    fun rowsFor(heightDp: Int): Int = (heightDp / 82f).roundToInt().coerceIn(1, 6)

    fun sizeLabel(info: AppWidgetProviderInfo): String =
        "${columnsFor(effectiveWidthDp(info))} × ${rowsFor(effectiveHeightDp(info))}"
}
