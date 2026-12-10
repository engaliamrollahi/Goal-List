package com.example.ui.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Bolt
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.Coffee
import androidx.compose.material.icons.rounded.Favorite
import androidx.compose.material.icons.rounded.MonetizationOn
import androidx.compose.material.icons.rounded.PlayCircle
import androidx.compose.material.icons.rounded.Schedule
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.Dialog
import com.example.model.EconomyState
import com.example.ui.theme.LocalAppPreferences
import com.example.util.LocalizationHelper
import kotlinx.coroutines.delay

@Composable
fun DailyCoinPacksDialog(
    economy: EconomyState,
    onClaimPack: (packId: String, rewardCoins: Int) -> Unit,
    onWatchFocusRewardVideo: () -> Unit,
    onDismiss: () -> Unit
) {
    val prefs = LocalAppPreferences.current
    val usePersian = prefs.usePersianDigits
    val today = LocalizationHelper.todayKey()
    val claimedToday = if (economy.lastDailyClaimDate == today) economy.claimedDailyPacks else emptySet()

    var countdownSeconds by remember { mutableLongStateOf(LocalizationHelper.secondsUntilMidnight()) }
    var focusVideoSecondsLeft by remember { mutableIntStateOf(0) }
    var videoPlaying by remember { mutableStateOf(false) }

    LaunchedEffect(Unit) {
        while (true) {
            countdownSeconds = LocalizationHelper.secondsUntilMidnight()
            delay(1000L)
        }
    }

    LaunchedEffect(videoPlaying) {
        if (videoPlaying) {
            focusVideoSecondsLeft = 5
            while (focusVideoSecondsLeft > 0) {
                delay(1000L)
                focusVideoSecondsLeft--
            }
            videoPlaying = false
            onWatchFocusRewardVideo()
        }
    }

    Dialog(onDismissRequest = onDismiss) {
        Beveled3DCard(
            modifier = Modifier.fillMaxWidth(),
            contentPadding = PaddingValues(18.dp)
        ) { palette ->
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(
                        imageVector = Icons.Rounded.MonetizationOn,
                        contentDescription = null,
                        tint = Color(0xFFFBBF24)
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                        text = "بسته‌های روزانه سکه طلا",
                        style = MaterialTheme.typography.titleLarge,
                        color = palette.contentColor
                    )
                }
                IconButton(onClick = onDismiss) {
                    Icon(
                        imageVector = Icons.Rounded.Close,
                        contentDescription = "بستن",
                        tint = palette.contentColor
                    )
                }
            }

            Spacer(modifier = Modifier.height(6.dp))
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(
                    imageVector = Icons.Rounded.Schedule,
                    contentDescription = null,
                    tint = palette.accentColor,
                    modifier = Modifier.size(16.dp)
                )
                Spacer(modifier = Modifier.width(6.dp))
                Text(
                    text = "ریست نیمه‌شب تا: ${LocalizationHelper.formatCountdown(countdownSeconds, usePersian)}",
                    style = MaterialTheme.typography.labelMedium,
                    color = palette.secondaryContentColor
                )
            }

            Spacer(modifier = Modifier.height(12.dp))

            val packs = listOf(
                Triple("bronze", "بسته برنزی روزانه", 15),
                Triple("silver", "بسته نقره‌ای روزانه", 50),
                Triple("gold", "بسته طلایی روزانه", 100)
            )

            packs.forEach { (id, title, coins) ->
                val isClaimed = id in claimedToday
                Surface(
                    color = Color.Black.copy(alpha = 0.22f),
                    shape = RoundedCornerShape(14.dp),
                    border = BorderStroke(1.dp, Color.White.copy(alpha = 0.18f)),
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(vertical = 4.dp)
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Column {
                            Text(
                                text = title,
                                style = MaterialTheme.typography.titleSmall,
                                color = palette.contentColor
                            )
                            Text(
                                text = "+${LocalizationHelper.formatNumber(coins, usePersian)} سکه طلا",
                                style = MaterialTheme.typography.labelMedium,
                                color = Color(0xFFFBBF24)
                            )
                        }
                        Button(
                            onClick = { onClaimPack(id, coins) },
                            enabled = !isClaimed,
                            colors = ButtonDefaults.buttonColors(
                                containerColor = if (isClaimed) Color(0xFF475569) else Color(0xFF10B981)
                            ),
                            modifier = Modifier.testTag("claim_pack_$id")
                        ) {
                            Icon(
                                imageVector = if (isClaimed) Icons.Rounded.CheckCircle else Icons.Rounded.MonetizationOn,
                                contentDescription = null,
                                modifier = Modifier.size(16.dp)
                            )
                            Spacer(modifier = Modifier.width(4.dp))
                            Text(if (isClaimed) "دریافت شد" else "دریافت")
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(10.dp))
            Surface(
                color = Color(0x33F59E0B),
                shape = RoundedCornerShape(14.dp),
                border = BorderStroke(1.dp, Color(0x88FCD34D)),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(
                    modifier = Modifier.padding(12.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Text(
                        text = "نمایشگر انگیزشی ۵ ثانیه‌ای (+۳۰ سکه هدیه)",
                        style = MaterialTheme.typography.titleSmall,
                        color = palette.contentColor
                    )
                    if (videoPlaying) {
                        LinearProgressIndicator(
                            progress = { (5 - focusVideoSecondsLeft) / 5f },
                            modifier = Modifier.fillMaxWidth(),
                            color = Color(0xFFFBBF24)
                        )
                        Text(
                            text = "نکته طلایی: پیشرفت روزانه ۱٪ در سال برابر با ۳۷ برابر رشد است! (${LocalizationHelper.formatNumber(focusVideoSecondsLeft, usePersian)} ثانیه)",
                            style = MaterialTheme.typography.bodySmall,
                            color = palette.secondaryContentColor
                        )
                    } else {
                        Button(
                            onClick = { videoPlaying = true },
                            modifier = Modifier
                                .fillMaxWidth()
                                .testTag("watch_focus_boost_button"),
                            colors = ButtonDefaults.buttonColors(containerColor = Color(0xFFD97706))
                        ) {
                            Icon(imageVector = Icons.Rounded.PlayCircle, contentDescription = null)
                            Spacer(modifier = Modifier.width(6.dp))
                            Text("پخش کارت انگیزشی (+۳۰ سکه)")
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun HeartShopDialog(
    economy: EconomyState,
    onBuyHearts: (heartsAmount: Int, coinCost: Int) -> Unit,
    onDismiss: () -> Unit
) {
    val usePersian = LocalAppPreferences.current.usePersianDigits
    Dialog(onDismissRequest = onDismiss) {
        Beveled3DCard(
            modifier = Modifier.fillMaxWidth(),
            contentPadding = PaddingValues(18.dp)
        ) { palette ->
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(
                        imageVector = Icons.Rounded.Favorite,
                        contentDescription = null,
                        tint = Color(0xFFFB7185)
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                        text = "فروشگاه قلب انگیزه",
                        style = MaterialTheme.typography.titleLarge,
                        color = palette.contentColor
                    )
                }
                IconButton(onClick = onDismiss) {
                    Icon(imageVector = Icons.Rounded.Close, contentDescription = "بستن", tint = palette.contentColor)
                }
            }

            Text(
                text = "سکه فعلی شما: ${LocalizationHelper.formatNumber(economy.coins, usePersian)} • قلب فعلی: ${LocalizationHelper.formatNumber(economy.hearts, usePersian)}",
                style = MaterialTheme.typography.bodySmall,
                color = palette.secondaryContentColor
            )
            Spacer(modifier = Modifier.height(12.dp))

            val offers = listOf(5 to 30, 15 to 75)
            offers.forEach { (hearts, cost) ->
                val canAfford = economy.coins >= cost
                Surface(
                    color = Color.Black.copy(alpha = 0.22f),
                    shape = RoundedCornerShape(14.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(vertical = 4.dp)
                ) {
                    Row(
                        modifier = Modifier.padding(12.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Column {
                            Text(
                                text = "+${LocalizationHelper.formatNumber(hearts, usePersian)} قلب قرمز",
                                style = MaterialTheme.typography.titleSmall,
                                color = palette.contentColor
                            )
                            Text(
                                text = "هزینه: ${LocalizationHelper.formatNumber(cost, usePersian)} سکه",
                                style = MaterialTheme.typography.labelMedium,
                                color = Color(0xFFFBBF24)
                            )
                        }
                        Button(
                            onClick = { onBuyHearts(hearts, cost) },
                            enabled = canAfford,
                            colors = ButtonDefaults.buttonColors(containerColor = Color(0xFFE11D48)),
                            modifier = Modifier.testTag("buy_hearts_$hearts")
                        ) {
                            Text(if (canAfford) "خرید" else "سکه کم است")
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun CoffeeEnergyDialog(
    economy: EconomyState,
    onBuyCoffee: (coffeeAmount: Int, coinCost: Int) -> Unit,
    onDismiss: () -> Unit
) {
    val usePersian = LocalAppPreferences.current.usePersianDigits
    Dialog(onDismissRequest = onDismiss) {
        Beveled3DCard(
            modifier = Modifier.fillMaxWidth(),
            contentPadding = PaddingValues(18.dp)
        ) { palette ->
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(
                        imageVector = Icons.Rounded.Coffee,
                        contentDescription = null,
                        tint = Color(0xFFFDE68A)
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                        text = "فروشگاه هوشمند انرژی قهوه",
                        style = MaterialTheme.typography.titleLarge,
                        color = palette.contentColor
                    )
                }
                IconButton(onClick = onDismiss) {
                    Icon(imageVector = Icons.Rounded.Close, contentDescription = "بستن", tint = palette.contentColor)
                }
            }

            Spacer(modifier = Modifier.height(6.dp))
            // Condition 1: Auto recovery / Full / Level-Up rule
            Surface(
                color = Color.Black.copy(alpha = 0.22f),
                shape = RoundedCornerShape(12.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(modifier = Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                    Text(
                        text = "وضعیت فعلی: ${LocalizationHelper.formatNumber(economy.coffee, usePersian)} از ۱۰ واحد",
                        style = MaterialTheme.typography.titleSmall,
                        fontWeight = FontWeight.Bold,
                        color = palette.accentColor
                    )
                    Text(
                        text = when {
                            economy.coffee > 10 -> "حالت نوشابه انرژی‌زا فعال است (نوار نارنجی)."
                            economy.coffee == 10 -> "انرژی قهوه کامل است! با ارتقای سطح نیز خودکار پر می‌شود."
                            else -> "بازیابی خودکار واحد بعدی: ${LocalizationHelper.formatNumber(economy.coffeeRecoveryMinutesForNextUnit, usePersian)} دقیقه (زمان افزایشی ۱ تا ۱۹ دقیقه)."
                        },
                        style = MaterialTheme.typography.bodySmall,
                        color = palette.secondaryContentColor
                    )
                }
            }

            Spacer(modifier = Modifier.height(10.dp))

            // Condition 2: Buy +1 Coffee (10 coins)
            val canSingle = economy.coins >= 10 && economy.coffee < 25
            Button(
                onClick = { onBuyCoffee(1, 10) },
                enabled = canSingle,
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("buy_coffee_single"),
                colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF0284C7))
            ) {
                Icon(imageVector = Icons.Rounded.Coffee, contentDescription = null)
                Spacer(modifier = Modifier.width(8.dp))
                Text("خرید +۱ قهوه فوری (۱۰ سکه)")
            }

            Spacer(modifier = Modifier.height(8.dp))

            // Condition 3: Buy +15 Energy Drink with Orange Bar (100 coins)
            val canEnergyDrink = economy.coins >= 100 && economy.coffee < 25
            Button(
                onClick = { onBuyCoffee(15, 100) },
                enabled = canEnergyDrink,
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("buy_energy_drink"),
                colors = ButtonDefaults.buttonColors(containerColor = Color(0xFFEA580C))
            ) {
                Icon(imageVector = Icons.Rounded.Bolt, contentDescription = null)
                Spacer(modifier = Modifier.width(8.dp))
                Text("خرید نوشابه انرژی‌زا +۱۵ با نوار نارنجی (۱۰۰ سکه)")
            }
        }
    }
}
