package com.example.ui.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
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
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.data.model.AccountProvider
import com.example.data.model.BrowserSettings
import com.example.ui.icons.OretmMenuIcons

@Composable
fun AccountSignInDialog(
    settings: BrowserSettings,
    onDismiss: () -> Unit,
    onSignIn: (AccountProvider, String, String) -> Unit,
    onSignOutToGuest: () -> Unit
) {
    var selectedProvider by remember(settings.accountProvider) {
        mutableStateOf(
            if (settings.accountProvider == AccountProvider.GUEST) AccountProvider.GOOGLE
            else settings.accountProvider
        )
    }
    var nameDraft by remember(settings.accountName, settings.isSignedIn) {
        mutableStateOf(if (settings.isSignedIn) settings.accountName else "Пользователь ORETM")
    }
    var emailDraft by remember(settings.accountEmail, settings.isSignedIn) {
        mutableStateOf(if (settings.isSignedIn) settings.accountEmail else "user@gmail.com")
    }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = {
            Row(verticalAlignment = Alignment.CenterVertically) {
                OretmMenuIcons.UserProfile(size = 24.dp, tint = MaterialTheme.colorScheme.primary)
                Spacer(modifier = Modifier.width(10.dp))
                Text("Аккаунт ORETM")
            }
        },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Text(
                    text = "Войдите через удобный сервис для сохранения профиля и персональных настроек, или работайте без входа.",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )

                listOf(
                    AccountProvider.GOOGLE to "Быстрая синхронизация профиля и закладок",
                    AccountProvider.GITHUB to "Профиль разработчика и тем оформления",
                    AccountProvider.ZIORDR_ID to "Единый аккаунт экосистемы ZIORDR Studio"
                ).forEach { (provider, desc) ->
                    val chosen = selectedProvider == provider
                    Surface(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(16.dp))
                            .clickable {
                                selectedProvider = provider
                                val defaultDomain = when (provider) {
                                    AccountProvider.GOOGLE -> "gmail.com"
                                    AccountProvider.GITHUB -> "github.com"
                                    AccountProvider.ZIORDR_ID -> "ziordr.studio"
                                    AccountProvider.GUEST -> "oretm.browser"
                                }
                                if (emailDraft.contains("gmail.com") || emailDraft.contains("github.com") || emailDraft.contains("ziordr.studio")) {
                                    val prefix = emailDraft.substringBefore("@").ifBlank { "user" }
                                    emailDraft = "$prefix@$defaultDomain"
                                }
                            }
                            .testTag("signin_provider_${provider.name}"),
                        shape = RoundedCornerShape(16.dp),
                        color = if (chosen) MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.55f)
                        else MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.45f),
                        border = BorderStroke(
                            width = if (chosen) 1.5.dp else 0.75.dp,
                            color = if (chosen) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.outlineVariant
                        )
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .heightIn(min = 52.dp)
                                .padding(horizontal = 12.dp, vertical = 8.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(32.dp)
                                    .clip(CircleShape)
                                    .background(Color(provider.accentHex)),
                                contentAlignment = Alignment.Center
                            ) {
                                Text(
                                    text = provider.badgeCode,
                                    style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold),
                                    color = Color.White
                                )
                            }
                            Spacer(modifier = Modifier.width(10.dp))
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = "Войти через ${provider.displayName}",
                                    style = MaterialTheme.typography.titleSmall
                                )
                                Text(
                                    text = desc,
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                            if (chosen) {
                                OretmMenuIcons.CheckCircle(size = 20.dp, tint = MaterialTheme.colorScheme.primary)
                            }
                        }
                    }
                }

                OutlinedTextField(
                    value = nameDraft,
                    onValueChange = { nameDraft = it },
                    label = { Text("Отображаемое имя") },
                    singleLine = true,
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("signin_name_input")
                )

                OutlinedTextField(
                    value = emailDraft,
                    onValueChange = { emailDraft = it },
                    label = { Text("Email или ID") },
                    singleLine = true,
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("signin_email_input")
                )

                if (settings.isSignedIn) {
                    OutlinedButton(
                        onClick = {
                            onSignOutToGuest()
                            onDismiss()
                        },
                        shape = RoundedCornerShape(14.dp),
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("signin_switch_guest_button")
                    ) {
                        Text("Продолжить без входа (Гость)")
                    }
                }
            }
        },
        confirmButton = {
            Button(
                onClick = { onSignIn(selectedProvider, nameDraft, emailDraft) },
                modifier = Modifier.testTag("signin_confirm_button")
            ) {
                Text("Войти")
            }
        },
        dismissButton = {
            TextButton(
                onClick = {
                    if (!settings.isSignedIn) {
                        onSignIn(AccountProvider.GUEST, "Гость", "Локальный режим ORETM")
                    } else {
                        onDismiss()
                    }
                },
                modifier = Modifier.testTag("signin_guest_button")
            ) {
                Text(if (settings.isSignedIn) "Закрыть" else "Без входа")
            }
        }
    )
}
