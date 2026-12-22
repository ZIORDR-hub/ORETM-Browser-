package com.example.ui.components

import android.app.role.RoleManager
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.net.Uri
import android.os.Build
import android.provider.Settings
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.Language
import androidx.compose.material.icons.rounded.OpenInNew
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import com.example.ui.theme.LocalOretmColors

private const val DEFAULT_BROWSER_PREFS = "oretm_default_browser_prefs"
private const val KEY_USER_MARKED_DEFAULT = "user_marked_default"

fun isOretmSystemDefaultBrowser(context: Context): Boolean {
    return runCatching {
        val intent = Intent(Intent.ACTION_VIEW, Uri.parse("https://example.com"))
        val resolved = context.packageManager.resolveActivity(intent, PackageManager.MATCH_DEFAULT_ONLY)
        resolved?.activityInfo?.packageName == context.packageName
    }.getOrDefault(false)
}

fun getDefaultBrowserMarkedState(context: Context): Boolean {
    val prefs = context.getSharedPreferences(DEFAULT_BROWSER_PREFS, Context.MODE_PRIVATE)
    return isOretmSystemDefaultBrowser(context) || prefs.getBoolean(KEY_USER_MARKED_DEFAULT, false)
}

fun setDefaultBrowserMarkedState(context: Context, marked: Boolean) {
    context.getSharedPreferences(DEFAULT_BROWSER_PREFS, Context.MODE_PRIVATE)
        .edit()
        .putBoolean(KEY_USER_MARKED_DEFAULT, marked)
        .apply()
}

fun launchNativeDefaultBrowserRequest(context: Context): Boolean {
    if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
        val roleManager = context.getSystemService(RoleManager::class.java)
        if (roleManager != null &&
            roleManager.isRoleAvailable(RoleManager.ROLE_BROWSER) &&
            !roleManager.isRoleHeld(RoleManager.ROLE_BROWSER)
        ) {
            val roleIntent = roleManager.createRequestRoleIntent(RoleManager.ROLE_BROWSER)
            roleIntent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
            val launched = runCatching { context.startActivity(roleIntent) }.isSuccess
            if (launched) return true
        }
    }
    val settingsIntent = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.N) {
        Intent(Settings.ACTION_MANAGE_DEFAULT_APPS_SETTINGS)
    } else {
        Intent(Settings.ACTION_APPLICATION_DETAILS_SETTINGS, Uri.parse("package:${context.packageName}"))
    }.apply {
        addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
    }
    if (runCatching { context.startActivity(settingsIntent) }.isSuccess) return true

    val fallbackIntent = Intent(
        Settings.ACTION_APPLICATION_DETAILS_SETTINGS,
        Uri.parse("package:${context.packageName}")
    ).apply { addFlags(Intent.FLAG_ACTIVITY_NEW_TASK) }
    return runCatching { context.startActivity(fallbackIntent) }.isSuccess
}

@Composable
fun DefaultBrowserDialog(
    hapticsEnabled: Boolean = true,
    onDismiss: () -> Unit,
    onStatusChanged: (Boolean) -> Unit = {},
    onShowMessage: (String) -> Unit = {}
) {
    val context = LocalContext.current
    val ext = LocalOretmColors.current
    val systemDefault = remember { isOretmSystemDefaultBrowser(context) }
    var isMarkedDefault by remember { mutableStateOf(getDefaultBrowserMarkedState(context)) }

    val statusColor by animateColorAsState(
        targetValue = if (isMarkedDefault) Color(0xFF10B981) else MaterialTheme.colorScheme.primary,
        animationSpec = tween(220),
        label = "default_browser_status_color"
    )

    Dialog(
        onDismissRequest = onDismiss,
        properties = DialogProperties(usePlatformDefaultWidth = false)
    ) {
        Surface(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 20.dp)
                .testTag("default_browser_dialog"),
            shape = RoundedCornerShape(28.dp),
            color = ext.bgElevated,
            border = BorderStroke(1.dp, ext.glassBorder),
            tonalElevation = 8.dp
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .verticalScroll(rememberScrollState())
                    .padding(horizontal = 20.dp, vertical = 22.dp)
            ) {
                // Header
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Box(
                        modifier = Modifier
                            .size(48.dp)
                            .clip(RoundedCornerShape(16.dp))
                            .background(statusColor.copy(alpha = 0.16f)),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = if (isMarkedDefault) Icons.Rounded.CheckCircle else Icons.Rounded.Language,
                            contentDescription = null,
                            tint = statusColor,
                            modifier = Modifier.size(26.dp)
                        )
                    }
                    Spacer(modifier = Modifier.width(14.dp))
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = "Браузер по умолчанию",
                            style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                            color = MaterialTheme.colorScheme.onSurface
                        )
                        Spacer(modifier = Modifier.height(4.dp))
                        Surface(
                            shape = RoundedCornerShape(999.dp),
                            color = statusColor.copy(alpha = 0.14f),
                            border = BorderStroke(0.75.dp, statusColor.copy(alpha = 0.35f))
                        ) {
                            Text(
                                text = if (isMarkedDefault) "Установлен по умолчанию" else "Не выбран основным",
                                style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.SemiBold),
                                color = statusColor,
                                modifier = Modifier
                                    .padding(horizontal = 10.dp, vertical = 4.dp)
                                    .testTag("default_browser_status_badge")
                            )
                        }
                    }
                }

                Spacer(modifier = Modifier.height(18.dp))

                Text(
                    text = "Открывайте все ссылки из мессенджеров и почты прямо в быстром ORETM Browser.",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )

                Spacer(modifier = Modifier.height(16.dp))

                // 3-step visual guide
                Surface(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(20.dp),
                    color = ext.bgCard.copy(alpha = if (ext.isDark) 0.72f else 0.90f),
                    border = BorderStroke(0.75.dp, ext.glassBorder)
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(14.dp),
                        verticalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        DefaultBrowserStepRow(number = "1", text = "Настройки телефона")
                        DefaultBrowserStepRow(number = "2", text = "Приложения по умолчанию")
                        DefaultBrowserStepRow(number = "3", text = "Выбрать ORETM Browser")
                    }
                }

                Spacer(modifier = Modifier.height(14.dp))

                // Expressive manual status switch
                Surface(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(18.dp),
                    color = ext.bgCard.copy(alpha = if (ext.isDark) 0.65f else 0.88f),
                    border = BorderStroke(0.75.dp, ext.glassBorder)
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 14.dp, vertical = 10.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = "Отметить как основной браузер",
                                style = MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.Medium),
                                color = MaterialTheme.colorScheme.onSurface
                            )
                            Text(
                                text = if (systemDefault) {
                                    "Подтверждено системой Android"
                                } else {
                                    "Обновляет статус внутри ORETM Browser"
                                },
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                        Spacer(modifier = Modifier.width(8.dp))
                        OretmExpressiveSwitch(
                            checked = isMarkedDefault,
                            onCheckedChange = { checked ->
                                isMarkedDefault = checked
                                setDefaultBrowserMarkedState(context, checked)
                                onStatusChanged(checked)
                                onShowMessage(
                                    if (checked) "ORETM отмечен как браузер по умолчанию"
                                    else "Статус основного браузера снят"
                                )
                            },
                            hapticsEnabled = hapticsEnabled,
                            activeColor = Color(0xFF10B981),
                            modifier = Modifier.testTag("default_browser_toggle_switch")
                        )
                    }
                }

                Spacer(modifier = Modifier.height(18.dp))

                // Primary system action button
                Button(
                    onClick = {
                        val launched = launchNativeDefaultBrowserRequest(context)
                        if (!launched) {
                            onShowMessage("Не удалось открыть системное окно. Выберите ORETM вручную.")
                        } else {
                            onShowMessage("Выберите ORETM Browser в списке приложений")
                        }
                    },
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(50.dp)
                        .testTag("default_browser_launch_intent_button"),
                    shape = RoundedCornerShape(16.dp),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = MaterialTheme.colorScheme.primary
                    )
                ) {
                    Icon(
                        imageVector = Icons.Rounded.OpenInNew,
                        contentDescription = null,
                        modifier = Modifier.size(18.dp)
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                        text = "Открыть системный выбор",
                        style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.SemiBold)
                    )
                }

                Spacer(modifier = Modifier.height(6.dp))

                TextButton(
                    onClick = onDismiss,
                    modifier = Modifier
                        .align(Alignment.End)
                        .height(48.dp)
                        .testTag("default_browser_dismiss_button")
                ) {
                    Text("Закрыть")
                }
            }
        }
    }
}

@Composable
private fun DefaultBrowserStepRow(number: String, text: String) {
    Row(verticalAlignment = Alignment.CenterVertically) {
        Box(
            modifier = Modifier
                .size(26.dp)
                .clip(CircleShape)
                .background(MaterialTheme.colorScheme.primary.copy(alpha = 0.16f)),
            contentAlignment = Alignment.Center
        ) {
            Text(
                text = number,
                style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold),
                color = MaterialTheme.colorScheme.primary
            )
        }
        Spacer(modifier = Modifier.width(12.dp))
        Text(
            text = text,
            style = MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.Medium),
            color = MaterialTheme.colorScheme.onSurface
        )
    }
}
