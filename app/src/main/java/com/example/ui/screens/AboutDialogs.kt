package com.example.ui.screens

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.CardGiftcard
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.Gavel
import androidx.compose.material.icons.rounded.Quiz
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.Dialog
import com.example.ui.components.Beveled3DCard
import kotlinx.coroutines.launch

@Composable
fun TermsPrivacyDialog(onDismiss: () -> Unit) {
    Dialog(onDismissRequest = onDismiss) {
        Beveled3DCard(modifier = Modifier.fillMaxWidth(), contentPadding = PaddingValues(18.dp)) { palette ->
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(Icons.Rounded.Gavel, contentDescription = null, tint = palette.accentColor)
                    Spacer(modifier = Modifier.width(8.dp))
                    Text("قوانین، حریم خصوصی و امنیت", style = MaterialTheme.typography.titleMedium, color = palette.contentColor)
                }
                IconButton(onClick = onDismiss) { Icon(Icons.Rounded.Close, contentDescription = "بستن", tint = palette.contentColor) }
            }
            Spacer(modifier = Modifier.height(8.dp))
            Text(
                text = "• برنامه «لیست اهداف» بدون اجبار به ساخت حساب کاربری اجرا می‌شود و اطلاعات شما در حالت مهمان به صورت محلی با Room و DataStore روی گوشی نگهداری می‌شود.\n" +
                    "• در صورت ورود اختیاری با گوگل در بخش پروفایل، داده‌ها با رمزنگاری استاندارد در پایگاه ابری اختصاصی شما ذخیره می‌شوند و هیچ کاربر دیگری به آن‌ها دسترسی ندارد.\n" +
                    "• برنامه فاقد هرگونه SDK تبلیغاتی است و هیچ مجوز حساسی (مانند پیامک، تماس یا حافظه عمومی) دریافت نمی‌کند.",
                style = MaterialTheme.typography.bodySmall,
                color = palette.secondaryContentColor
            )
        }
    }
}

@Composable
fun PromoCodeDialog(
    onRedeemCode: suspend (String) -> Pair<Boolean, String>,
    onDismiss: () -> Unit
) {
    val scope = rememberCoroutineScope()
    var codeInput by remember { mutableStateOf("") }
    var feedback by remember { mutableStateOf("") }
    var isSuccess by remember { mutableStateOf(false) }

    Dialog(onDismissRequest = onDismiss) {
        Beveled3DCard(modifier = Modifier.fillMaxWidth(), contentPadding = PaddingValues(18.dp)) { palette ->
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(Icons.Rounded.CardGiftcard, contentDescription = null, tint = Color(0xFFFBBF24))
                    Spacer(modifier = Modifier.width(8.dp))
                    Text("کد جایزه و هدیه ویژه", style = MaterialTheme.typography.titleMedium, color = palette.contentColor)
                }
                IconButton(onClick = onDismiss) { Icon(Icons.Rounded.Close, contentDescription = "بستن", tint = palette.contentColor) }
            }
            Spacer(modifier = Modifier.height(6.dp))
            Text(
                text = "کدهایی مانند new، hadaf یا coffee را وارد کنید تا سکه، قلب، قهوه و XP هدیه بگیرید.",
                style = MaterialTheme.typography.bodySmall,
                color = palette.secondaryContentColor
            )
            Spacer(modifier = Modifier.height(10.dp))
            OutlinedTextField(
                value = codeInput,
                onValueChange = { codeInput = it },
                placeholder = { Text("مثلاً: new") },
                singleLine = true,
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("promo_code_input")
            )
            if (feedback.isNotBlank()) {
                Spacer(modifier = Modifier.height(8.dp))
                Text(
                    text = feedback,
                    style = MaterialTheme.typography.labelMedium,
                    color = if (isSuccess) Color(0xFF34D399) else Color(0xFFFCA5A5)
                )
            }
            Spacer(modifier = Modifier.height(10.dp))
            Button(
                onClick = {
                    scope.launch {
                        val (ok, msg) = onRedeemCode(codeInput)
                        isSuccess = ok
                        feedback = msg
                        if (ok) codeInput = ""
                    }
                },
                enabled = codeInput.isNotBlank(),
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("redeem_promo_button"),
                colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF10B981))
            ) {
                Text("اعمال کد جایزه")
            }
        }
    }
}

@Composable
fun FaqDialog(onDismiss: () -> Unit) {
    val faqs = remember {
        listOf(
            "آیا بدون ورود به گوگل اهداف من ذخیره می‌شوند؟" to "بله! تمامی اهداف شما به صورت آفلاین با دیتابیس Room ذخیره می‌شوند و بعداً با ورود در بخش پروفایل (از منوی اصلی) خودکار به ابر منتقل می‌شوند.",
            "نوار سکه، قلب و قهوه در بالای صفحه چه کاربردی دارد؟" to "با تکمیل اهداف و زیرمراحل سکه و XP می‌گیرید، قهوه برای جلسات تمرکز توربو ۶۰ث و بوست استفاده می‌شود و با سکه می‌توانید بسته قلب یا انرژی بخرید.",
            "آیا اطلاعات لیست اهداف با برنامه اسم فامیل تداخل دارد؟" to "خیر؛ شناسه و دیتابیس هر دو برنامه کاملاً جداگانه است و فقط از نظر ظاهر مدرن و آپشن‌ها هم‌خوان هستند.",
            "چگونه فونت دلخواه یا رنگ سفارشی بسازم؟" to "از منوی اصلی وارد «تنظیمات و ظاهر» ← بخش «ظاهر، رنگ‌بندی و فونت» شوید تا از بین ۱۱ پالت یا رنگ دلخواه زنده و همچنین وارد کردن فایل فونت .ttf/.otf استفاده کنید."
        )
    }

    Dialog(onDismissRequest = onDismiss) {
        Beveled3DCard(modifier = Modifier.fillMaxWidth(), contentPadding = PaddingValues(18.dp)) { palette ->
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(Icons.Rounded.Quiz, contentDescription = null, tint = palette.accentColor)
                    Spacer(modifier = Modifier.width(8.dp))
                    Text("سوالات متداول (FAQ)", style = MaterialTheme.typography.titleMedium, color = palette.contentColor)
                }
                IconButton(onClick = onDismiss) { Icon(Icons.Rounded.Close, contentDescription = "بستن", tint = palette.contentColor) }
            }
            Spacer(modifier = Modifier.height(8.dp))
            LazyColumn(modifier = Modifier.heightIn(max = 340.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                items(faqs) { (q, a) ->
                    Surface(color = Color.Black.copy(alpha = 0.24f), shape = RoundedCornerShape(10.dp), modifier = Modifier.fillMaxWidth()) {
                        Column(modifier = Modifier.padding(10.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                            Text(q, style = MaterialTheme.typography.labelLarge, color = palette.accentColor)
                            Text(a, style = MaterialTheme.typography.bodySmall, color = palette.secondaryContentColor)
                        }
                    }
                }
            }
        }
    }
}
