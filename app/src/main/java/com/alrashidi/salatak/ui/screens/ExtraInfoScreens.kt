package com.alrashidi.salatak.ui.screens

import android.content.Intent
import android.net.Uri
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.*
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.alrashidi.salatak.SalatakUiState
import com.alrashidi.salatak.model.PrayerType
import com.alrashidi.salatak.ui.components.SectionHeader
import com.alrashidi.salatak.ui.components.WarmCard

@Composable
fun WidgetPreviewScreen(state: SalatakUiState, onBack: () -> Unit) {
    val map = state.prayerTimes.associateBy { it.type }
    Column(modifier = Modifier.fillMaxSize()) {
        Row(
            modifier = Modifier.fillMaxWidth().background(MaterialTheme.colorScheme.surface).padding(horizontal = 12.dp, vertical = 10.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            IconButton(onClick = onBack) { Icon(Icons.Rounded.ArrowForward, contentDescription = "رجوع") }
            Text("معاينة ودجت الشاشة الرئيسية", style = MaterialTheme.typography.titleLarge, color = MaterialTheme.colorScheme.primary)
        }
        LazyColumn(
            modifier = Modifier.fillMaxSize(),
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            item {
                WarmCard {
                    SectionHeader("الودجت الأول: البطاقة المختصرة", icon = Icons.Rounded.Widgets)
                    Spacer(Modifier.height(6.dp))
                    Text("${state.settings.cityName} • ${state.hijriDate}", style = MaterialTheme.typography.labelLarge, color = MaterialTheme.colorScheme.secondary)
                    Spacer(Modifier.height(6.dp))
                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                        Text("القادمة: ${state.nextPrayer?.type?.arabicName ?: "—"}", style = MaterialTheme.typography.titleLarge, color = MaterialTheme.colorScheme.primary)
                        Text(state.nextPrayer?.format12Hour() ?: "--:--", style = MaterialTheme.typography.titleLarge, color = MaterialTheme.colorScheme.secondary)
                    }
                }
            }
            item {
                WarmCard {
                    SectionHeader("الودجت الثاني: شريط الصلوات الخمس", icon = Icons.Rounded.ViewWeek)
                    Spacer(Modifier.height(8.dp))
                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                        PrayerType.obligatoryList.forEach { pt ->
                            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                Text(pt.arabicName, style = MaterialTheme.typography.labelMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
                                Text(map[pt]?.format12Hour()?.replace(" ص", "")?.replace(" م", "") ?: "--:--", style = MaterialTheme.typography.labelLarge, fontWeight = FontWeight.Bold)
                            }
                        }
                    }
                }
            }
            item {
                WarmCard {
                    Text("طريقة الإضافة إلى شاشة هاتفك:", style = MaterialTheme.typography.titleMedium, color = MaterialTheme.colorScheme.primary)
                    Spacer(Modifier.height(6.dp))
                    Text("1. اضغط مطولاً على مساحة فارغة في الشاشة الرئيسية.", style = MaterialTheme.typography.bodyMedium)
                    Text("2. اختر «الأدوات / Widgets».", style = MaterialTheme.typography.bodyMedium)
                    Text("3. ابحث عن «صلاتك بوقتها» واسحب التصميم الذي يعجبك.", style = MaterialTheme.typography.bodyMedium)
                }
            }
        }
    }
}

@Composable
fun DeveloperAboutScreen(onBack: () -> Unit) {
    val context = LocalContext.current
    Column(modifier = Modifier.fillMaxSize()) {
        Row(
            modifier = Modifier.fillMaxWidth().background(MaterialTheme.colorScheme.surface).padding(horizontal = 12.dp, vertical = 10.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            IconButton(onClick = onBack) { Icon(Icons.Rounded.ArrowForward, contentDescription = "رجوع") }
            Text("عن المطور والتطبيق", style = MaterialTheme.typography.titleLarge, color = MaterialTheme.colorScheme.primary)
        }
        LazyColumn(
            modifier = Modifier.fillMaxSize(),
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            item {
                WarmCard {
                    Text("صلاتك بوقتها — نظّم يومك وحسّن حياتك", style = MaterialTheme.typography.headlineMedium, color = MaterialTheme.colorScheme.primary)
                    Spacer(Modifier.height(4.dp))
                    Text("الإصدار 2.0.0 — نسخة كاملة أوفلاين بدون إعلانات", style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.secondary)
                    Spacer(Modifier.height(10.dp))
                    Text("تطبيق إسلامي يومي شامل صُمّم ليكون رفيقك الهادئ في المحافظة على الصلوات الخمس وتنظيم مهامك وأذكارك وتذكيرك بالصلاة على النبي ﷺ.", style = MaterialTheme.typography.bodyLarge)
                }
            }
            item {
                WarmCard {
                    SectionHeader("المطور", icon = Icons.Rounded.Person)
                    Spacer(Modifier.height(6.dp))
                    Text("تطوير عبدالرحمن الراشدي", style = MaterialTheme.typography.titleLarge, color = MaterialTheme.colorScheme.primary)
                    Text("هاتف وواتساب: 774891768", style = MaterialTheme.typography.bodyLarge)
                    Spacer(Modifier.height(12.dp))
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.fillMaxWidth()) {
                        Button(
                            onClick = {
                                runCatching { context.startActivity(Intent(Intent.ACTION_VIEW, Uri.parse("https://wa.me/967774891768"))) }
                            },
                            modifier = Modifier.weight(1f),
                            shape = RoundedCornerShape(14.dp)
                        ) {
                            Icon(Icons.Rounded.Chat, contentDescription = null)
                            Spacer(Modifier.width(6.dp))
                            Text("واتساب")
                        }
                        OutlinedButton(
                            onClick = {
                                runCatching { context.startActivity(Intent(Intent.ACTION_DIAL, Uri.parse("tel:774891768"))) }
                            },
                            modifier = Modifier.weight(1f),
                            shape = RoundedCornerShape(14.dp)
                        ) {
                            Icon(Icons.Rounded.Call, contentDescription = null)
                            Spacer(Modifier.width(6.dp))
                            Text("اتصال")
                        }
                    }
                }
            }
            item {
                WarmCard {
                    SectionHeader("الخصوصية والأمان", icon = Icons.Rounded.VerifiedUser)
                    Spacer(Modifier.height(6.dp))
                    Text("• جميع بياناتك ومهامك وأذكارك محفوظة على جهازك فقط.", style = MaterialTheme.typography.bodyMedium)
                    Text("• لا يتطلب التطبيق إنشاء حساب أو رفع أي بيانات شخصية.", style = MaterialTheme.typography.bodyMedium)
                    Text("• خالٍ تماماً من الإعلانات المزعجة.", style = MaterialTheme.typography.bodyMedium)
                }
            }
        }
    }
}
