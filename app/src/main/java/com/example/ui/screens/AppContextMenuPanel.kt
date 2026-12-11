package com.example.ui.screens

import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.model.AppContextMenuTarget
import com.example.ui.glass.GlassTone
import com.example.ui.glass.LiquidGlassSurface
import com.example.ui.icons.SfSymbolImage
import com.example.ui.theme.CalendarTextPrimary

/**
 * iOS-style long-press action panel for an app icon:
 * Lock app / Edit screen / App info / Delete (uninstall).
 * Anchored next to the pressed icon, clamped to the screen.
 */
@Composable
fun AppContextMenuPanel(
    target: AppContextMenuTarget,
    isLocked: Boolean,
    onDismiss: () -> Unit,
    onLockToggle: () -> Unit,
    onEditScreen: () -> Unit,
    onAppInfo: (String) -> Unit,
    onDelete: (String) -> Unit,
    modifier: Modifier = Modifier
) {
    val configuration = LocalConfiguration.current
    val screenWidth = configuration.screenWidthDp.dp
    val screenHeight = configuration.screenHeightDp.dp

    val panelWidth = 248.dp
    val rowHeight = 52.dp
    val panelHeight = rowHeight * 4

    val bounds = target.bounds
    val preferredX = (bounds.left + bounds.width / 2f - panelWidth.value / 2f).dp
    val x = preferredX.coerceIn(12.dp, (screenWidth - panelWidth - 12.dp).coerceAtLeast(12.dp))
    val aboveY = bounds.top.dp - panelHeight - 10.dp
    val y = if (aboveY >= 12.dp) {
        aboveY
    } else {
        (bounds.top.dp + bounds.height.dp + 10.dp)
            .coerceIn(12.dp, (screenHeight - panelHeight - 12.dp).coerceAtLeast(12.dp))
    }

    Box(
        modifier = modifier
            .fillMaxSize()
            .clickable(
                interactionSource = remember { MutableInteractionSource() },
                indication = null,
                onClick = onDismiss
            )
            .testTag("app_context_menu_scrim")
    ) {
        LiquidGlassSurface(
            shape = RoundedCornerShape(26.dp),
            cornerRadiusHint = 26.dp,
            tone = GlassTone.MENU_POPOVER,
            elevation = 18.dp,
            modifier = Modifier
                .offset(x = x, y = y)
                .width(panelWidth)
                .clickable(
                    interactionSource = remember { MutableInteractionSource() },
                    indication = null,
                    onClick = {}
                )
                .testTag("app_context_menu")
        ) {
            Column(modifier = Modifier.fillMaxWidth()) {
                ContextMenuRow(
                    iconRes = R.drawable.sf_lock_fill,
                    label = if (isLocked) "Unlock app" else "Lock app",
                    testTag = "ctx_lock_app",
                    onClick = onLockToggle
                )
                HorizontalDivider(color = Color.Black.copy(alpha = 0.08f))
                ContextMenuRow(
                    iconRes = R.drawable.sf_pencil,
                    label = "Edit screen",
                    testTag = "ctx_edit_screen",
                    onClick = onEditScreen
                )
                HorizontalDivider(color = Color.Black.copy(alpha = 0.08f))
                ContextMenuRow(
                    iconRes = R.drawable.sf_info_circle,
                    label = "App info",
                    testTag = "ctx_app_info",
                    onClick = { onAppInfo(target.packageName) }
                )
                HorizontalDivider(color = Color.Black.copy(alpha = 0.08f))
                ContextMenuRow(
                    iconRes = R.drawable.sf_trash_fill,
                    label = "Delete",
                    destructive = true,
                    testTag = "ctx_delete",
                    onClick = { onDelete(target.packageName) }
                )
            }
        }
    }
}

@Composable
private fun ContextMenuRow(
    iconRes: Int,
    label: String,
    testTag: String,
    destructive: Boolean = false,
    onClick: () -> Unit
) {
    val tint = if (destructive) Color(0xFFFF3B30) else CalendarTextPrimary.copy(alpha = 0.9f)
    Row(
        verticalAlignment = Alignment.CenterVertically,
        modifier = Modifier
            .fillMaxWidth()
            .height(52.dp)
            .clickable(role = Role.Button, onClick = onClick)
            .padding(horizontal = 18.dp)
            .testTag(testTag)
    ) {
        SfSymbolImage(
            resId = iconRes,
            contentDescription = null,
            tint = tint,
            modifier = Modifier.size(20.dp)
        )
        Spacer(modifier = Modifier.width(14.dp))
        Text(
            text = label,
            style = MaterialTheme.typography.titleMedium.copy(
                fontSize = 16.sp,
                fontWeight = FontWeight.Normal
            ),
            color = if (destructive) Color(0xFFFF3B30) else CalendarTextPrimary
        )
    }
}
