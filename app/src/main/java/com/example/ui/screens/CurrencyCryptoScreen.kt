package com.example.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import com.example.data.model.CurrencyRatesInfo
import com.example.ui.icons.OretmIcons
import com.example.ui.icons.OretmMenuIcons
import com.example.ui.theme.LocalOretmColors
import java.util.Locale

private data class CurrencyMeta(
    val code: String,
    val nameRu: String,
    val symbol: String,
    val accentHex: Long,
    val isCrypto: Boolean = false
)

private val supportedCurrencies = listOf(
    CurrencyMeta("EUR", "Евро", "€", 0xFF3B82F6),
    CurrencyMeta("USD", "Доллар США", "$", 0xFF10B981),
    CurrencyMeta("RUB", "Российский рубль", "₽", 0xFFEF4444),
    CurrencyMeta("KZT", "Казахстанский тенге", "₸", 0xFF0EA5E9),
    CurrencyMeta("TRY", "Турецкая лира", "₺", 0xFFEC4899),
    CurrencyMeta("CNY", "Китайский юань", "¥", 0xFFF59E0B),
    CurrencyMeta("BTC", "Bitcoin", "₿", 0xFFF97316, isCrypto = true),
    CurrencyMeta("TON", "Toncoin", "TON", 0xFF06B6D4, isCrypto = true)
)

@Composable
fun CurrencyCryptoScreen(
    ratesInfo: CurrencyRatesInfo,
    onRefresh: () -> Unit,
    onBack: () -> Unit
) {
    BackHandler(onBack = onBack)
    val ext = LocalOretmColors.current

    var amountText by remember { mutableStateOf("100") }
    var fromCode by remember { mutableStateOf("EUR") }
    var toCode by remember { mutableStateOf("USD") }

    val amount = amountText.replace(',', '.').toDoubleOrNull() ?: 0.0
    val fromRate = ratesInfo.rates[fromCode] ?: 1.0
    val toRate = ratesInfo.rates[toCode] ?: 1.0
    val converted = if (fromRate > 0.0) (amount / fromRate) * toRate else 0.0
    val toMeta = supportedCurrencies.firstOrNull { it.code == toCode }

    Surface(
        modifier = Modifier
            .fillMaxSize()
            .testTag("currency_converter_screen"),
        color = MaterialTheme.colorScheme.background
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .statusBarsPadding()
                .navigationBarsPadding()
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 8.dp, vertical = 8.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                IconButton(
                    onClick = onBack,
                    modifier = Modifier.testTag("currency_converter_back")
                ) {
                    OretmIcons.ArrowBack(size = 22.dp, tint = MaterialTheme.colorScheme.onBackground)
                }
                Spacer(modifier = Modifier.width(4.dp))
                OretmMenuIcons.ExchangeIcon(size = 22.dp, tint = Color(0xFF10B981))
                Spacer(modifier = Modifier.width(8.dp))
                Text(
                    text = "Курсы и крипта",
                    style = MaterialTheme.typography.headlineSmall.copy(fontWeight = FontWeight.Bold),
                    color = MaterialTheme.colorScheme.onBackground,
                    modifier = Modifier.weight(1f)
                )
                IconButton(
                    onClick = onRefresh,
                    modifier = Modifier.testTag("currency_converter_refresh")
                ) {
                    if (ratesInfo.isLoading) {
                        CircularProgressIndicator(
                            modifier = Modifier.size(18.dp),
                            strokeWidth = 2.dp,
                            color = MaterialTheme.colorScheme.primary
                        )
                    } else {
                        OretmIcons.Refresh(size = 20.dp, tint = MaterialTheme.colorScheme.primary)
                    }
                }
            }

            LazyColumn(
                modifier = Modifier
                    .fillMaxSize()
                    .weight(1f),
                contentPadding = PaddingValues(horizontal = 16.dp, vertical = 10.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                // Interactive Two-Way Converter Card
                item {
                    Box(
                        modifier = Modifier
                            .widthIn(max = 600.dp)
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(26.dp))
                            .background(
                                Brush.linearGradient(
                                    listOf(
                                        Color(0xFF064E3B),
                                        Color(0xFF0F172A)
                                    )
                                )
                            )
                            .padding(18.dp)
                    ) {
                        Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                            Text(
                                text = ratesInfo.statusLabel,
                                style = MaterialTheme.typography.labelMedium,
                                color = Color(0xFF6EE7B7)
                            )

                            OutlinedTextField(
                                value = amountText,
                                onValueChange = { next ->
                                    if (next.length <= 14) amountText = next
                                },
                                label = { Text("Сумма ($fromCode)") },
                                singleLine = true,
                                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .testTag("currency_amount_input")
                            )

                            Text(
                                text = "Из валюты",
                                style = MaterialTheme.typography.labelSmall,
                                color = Color.White.copy(alpha = 0.72f)
                            )
                            Row(
                                modifier = Modifier.horizontalScroll(rememberScrollState()),
                                horizontalArrangement = Arrangement.spacedBy(6.dp)
                            ) {
                                supportedCurrencies.forEach { meta ->
                                    CurrencyChip(
                                        code = meta.code,
                                        accent = Color(meta.accentHex),
                                        selected = fromCode == meta.code,
                                        onClick = { fromCode = meta.code }
                                    )
                                }
                            }

                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text(
                                    text = "В валюту",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = Color.White.copy(alpha = 0.72f)
                                )
                                Surface(
                                    shape = CircleShape,
                                    color = Color(0xFF10B981).copy(alpha = 0.25f),
                                    modifier = Modifier
                                        .size(48.dp)
                                        .clip(CircleShape)
                                        .clickable {
                                            val tmp = fromCode
                                            fromCode = toCode
                                            toCode = tmp
                                        }
                                        .testTag("currency_swap_button")
                                ) {
                                    Box(contentAlignment = Alignment.Center) {
                                        OretmMenuIcons.ExchangeIcon(size = 20.dp, tint = Color(0xFF6EE7B7))
                                    }
                                }
                            }

                            Row(
                                modifier = Modifier.horizontalScroll(rememberScrollState()),
                                horizontalArrangement = Arrangement.spacedBy(6.dp)
                            ) {
                                supportedCurrencies.forEach { meta ->
                                    CurrencyChip(
                                        code = meta.code,
                                        accent = Color(meta.accentHex),
                                        selected = toCode == meta.code,
                                        onClick = { toCode = meta.code }
                                    )
                                }
                            }

                            Surface(
                                modifier = Modifier.fillMaxWidth(),
                                shape = RoundedCornerShape(18.dp),
                                color = Color.White.copy(alpha = 0.10f),
                                border = BorderStroke(1.dp, Color(0xFF34D399).copy(alpha = 0.45f))
                            ) {
                                Column(modifier = Modifier.padding(14.dp)) {
                                    Text(
                                        text = "Результат",
                                        style = MaterialTheme.typography.labelSmall,
                                        color = Color(0xFF6EE7B7)
                                    )
                                    Spacer(modifier = Modifier.height(4.dp))
                                    Text(
                                        text = "${formatCurrencyValue(converted, toMeta?.isCrypto == true)} $toCode",
                                        style = MaterialTheme.typography.headlineMedium.copy(fontWeight = FontWeight.ExtraBold),
                                        color = Color.White,
                                        modifier = Modifier.testTag("currency_converted_value")
                                    )
                                }
                            }
                        }
                    }
                }

                item {
                    Text(
                        text = "Курс относительно 1 EUR",
                        style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                        color = MaterialTheme.colorScheme.onBackground,
                        modifier = Modifier
                            .widthIn(max = 600.dp)
                            .fillMaxWidth()
                            .padding(top = 6.dp)
                    )
                }

                items(supportedCurrencies, key = { it.code }) { meta ->
                    val ratePerEur = ratesInfo.rates[meta.code] ?: 0.0
                    val accent = Color(meta.accentHex)
                    val euroPriceOfOne = if (ratePerEur > 0.0) 1.0 / ratePerEur else 0.0

                    Surface(
                        modifier = Modifier
                            .widthIn(max = 600.dp)
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(18.dp))
                            .clickable { toCode = meta.code },
                        shape = RoundedCornerShape(18.dp),
                        color = MaterialTheme.colorScheme.surface,
                        border = BorderStroke(0.8.dp, ext.glassBorder)
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .heightIn(min = 60.dp)
                                .padding(horizontal = 14.dp, vertical = 10.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(40.dp)
                                    .clip(CircleShape)
                                    .background(accent.copy(alpha = 0.20f)),
                                contentAlignment = Alignment.Center
                            ) {
                                Text(
                                    text = if (meta.symbol.length > 2) meta.code.take(1) else meta.symbol,
                                    style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                                    color = accent
                                )
                            }
                            Spacer(modifier = Modifier.width(12.dp))
                            Column(modifier = Modifier.weight(1f)) {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                                ) {
                                    Text(
                                        text = meta.code,
                                        style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                                        color = MaterialTheme.colorScheme.onSurface
                                    )
                                    if (meta.isCrypto) {
                                        Surface(
                                            shape = RoundedCornerShape(6.dp),
                                            color = accent.copy(alpha = 0.18f)
                                        ) {
                                            Text(
                                                text = "CRYPTO",
                                                style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                                                color = accent,
                                                modifier = Modifier.padding(horizontal = 5.dp, vertical = 1.dp)
                                            )
                                        }
                                    }
                                }
                                Text(
                                    text = meta.nameRu,
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                            Column(horizontalAlignment = Alignment.End) {
                                Text(
                                    text = if (meta.isCrypto) {
                                        "${formatCurrencyValue(euroPriceOfOne, false)} €"
                                    } else {
                                        formatCurrencyValue(ratePerEur, false)
                                    },
                                    style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                                    color = MaterialTheme.colorScheme.onSurface
                                )
                                Text(
                                    text = if (meta.isCrypto) "за 1 ${meta.code}" else "за 1 EUR",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                        }
                    }
                }

                item { Spacer(modifier = Modifier.height(24.dp)) }
            }
        }
    }
}

@Composable
private fun CurrencyChip(
    code: String,
    accent: Color,
    selected: Boolean,
    onClick: () -> Unit
) {
    Surface(
        shape = RoundedCornerShape(14.dp),
        color = if (selected) accent else Color.White.copy(alpha = 0.10f),
        border = BorderStroke(
            width = 1.dp,
            color = if (selected) Color.White.copy(alpha = 0.65f) else Color.White.copy(alpha = 0.18f)
        ),
        modifier = Modifier
            .heightIn(min = 48.dp)
            .clip(RoundedCornerShape(14.dp))
            .clickable(onClick = onClick)
    ) {
        Box(
            modifier = Modifier.padding(horizontal = 14.dp),
            contentAlignment = Alignment.Center
        ) {
            Text(
                text = code,
                style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold),
                color = Color.White
            )
        }
    }
}

private fun formatCurrencyValue(value: Double, isCrypto: Boolean): String = when {
    isCrypto && value < 1.0 -> String.format(Locale.US, "%.6f", value)
    isCrypto -> String.format(Locale.US, "%.4f", value)
    value >= 1000.0 -> String.format(Locale.US, "%,.2f", value)
    else -> String.format(Locale.US, "%.2f", value)
}
