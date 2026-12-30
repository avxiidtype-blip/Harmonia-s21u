package com.avxiid.harmonia

import android.app.ActivityManager
import android.content.Context
import android.os.Build
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Bolt
import androidx.compose.material.icons.rounded.Memory
import androidx.compose.material.icons.rounded.Speed
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

enum class DeviceTier(
    val labelRu: String,
    val labelUk: String,
    val labelEn: String,
    val badge: String,
    val recBlurDp: Float,
    val recGrain: Float,
    val recBlurMode: BlurMode,
    val recBeatGradient: Boolean,
    val recMotionExtreme: Boolean,
    val summaryRu: String,
    val summaryUk: String,
    val summaryEn: String
) {
    FLAGSHIP(
        "Flagship • Максимум",
        "Flagship • Максимум",
        "Flagship • Max",
        "PRO",
        recBlurDp = 28f,
        recGrain = 0.58f,
        recBlurMode = BlurMode.SOFT,
        recBeatGradient = true,
        recMotionExtreme = false,
        summaryRu = "Полный блюр, AGSL-волна лайка, живые градиенты и 120 Гц",
        summaryUk = "Повний блюр, AGSL-хвиля лайку, живі градієнти та 120 Гц",
        summaryEn = "Full blur, AGSL heart wave, live gradients & 120 Hz"
    ),
    BALANCED(
        "Balanced • Оптимально",
        "Balanced • Оптимально",
        "Balanced • Optimal",
        "STD",
        recBlurDp = 16f,
        recGrain = 0.34f,
        recBlurMode = BlurMode.CRISP,
        recBeatGradient = true,
        recMotionExtreme = false,
        summaryRu = "Мягкое стекло, лёгкое зерно, плавные 60–120 Гц без перегрева",
        summaryUk = "М’яке скло, легке зерно, плавні 60–120 Гц без перегріву",
        summaryEn = "Crisp glass, light grain, smooth 60–120 Hz balance"
    ),
    LITE(
        "Lite • Эко-режим",
        "Lite • Еко-режим",
        "Lite • Eco Mode",
        "ECO",
        recBlurDp = 0f,
        recGrain = 0.12f,
        recBlurMode = BlurMode.CRISP,
        recBeatGradient = false,
        recMotionExtreme = false,
        summaryRu = "Без тяжёлого блюра и градиентов — стабильные 60 fps на слабом железе",
        summaryUk = "Без важкого блюру й градієнтів — стабільні 60 fps на слабкому залізі",
        summaryEn = "No heavy blur or gradients — steady 60 fps on older hardware"
    )
}

data class DeviceHardwareSnapshot(
    val modelName: String,
    val androidVersion: Int,
    val ramGb: Float,
    val isLowRam: Boolean,
    val cores: Int,
    val tier: DeviceTier
)

object DeviceOptimizer {
    fun analyze(context: Context): DeviceHardwareSnapshot {
        val am = context.getSystemService(Context.ACTIVITY_SERVICE) as? ActivityManager
        val memInfo = ActivityManager.MemoryInfo()
        am?.getMemoryInfo(memInfo)
        val ramGb = if (memInfo.totalMem > 0L) memInfo.totalMem / (1024f * 1024f * 1024f) else 4f
        val isLowRam = am?.isLowRamDevice == true
        val sdk = Build.VERSION.SDK_INT
        val cores = Runtime.getRuntime().availableProcessors().coerceAtLeast(1)
        val friendly = resolveFriendlyDeviceName(Build.MODEL)

        val tier = when {
            isLowRam || ramGb < 4.5f || sdk <= 30 -> DeviceTier.LITE
            ramGb >= 7.2f && sdk >= 33 && cores >= 8 -> DeviceTier.FLAGSHIP
            else -> DeviceTier.BALANCED
        }

        return DeviceHardwareSnapshot(
            modelName = friendly,
            androidVersion = sdk,
            ramGb = ramGb,
            isLowRam = isLowRam,
            cores = cores,
            tier = tier
        )
    }
}

@Composable
fun DeviceProfilePreviewCard(
    context: Context,
    lang: AppLang,
    accent: Color,
    onApplyProfile: (DeviceTier) -> Unit
) {
    val snap = remember { DeviceOptimizer.analyze(context) }
    val tier = snap.tier
    val tierIcon = when (tier) {
        DeviceTier.FLAGSHIP -> Icons.Rounded.Bolt
        DeviceTier.BALANCED -> Icons.Rounded.Speed
        DeviceTier.LITE -> Icons.Rounded.Memory
    }

    ExpressiveSectionCard(
        tr(lang, "Умный профиль устройства", "Розумний профіль пристрою", "Smart Device Profile")
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Box(
                modifier = Modifier
                    .size(44.dp)
                    .clip(RoundedCornerShape(14.dp))
                    .background(accent.copy(alpha = 0.14f)),
                contentAlignment = Alignment.Center
            ) {
                Icon(tierIcon, null, tint = accent, modifier = Modifier.size(24.dp))
            }
            Spacer(Modifier.width(12.dp))
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = snap.modelName,
                    style = MaterialTheme.typography.titleSmall,
                    fontWeight = FontWeight.Bold
                )
                Text(
                    text = "Android API ${snap.androidVersion} • ${"%.1f".format(snap.ramGb)} GB RAM • ${snap.cores} cores",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
            Surface(
                shape = RoundedCornerShape(10.dp),
                color = accent.copy(alpha = 0.16f)
            ) {
                Text(
                    text = tier.badge,
                    color = accent,
                    fontSize = 11.sp,
                    fontWeight = FontWeight.Bold,
                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                )
            }
        }

        Spacer(Modifier.height(10.dp))

        Surface(
            shape = RoundedCornerShape(16.dp),
            color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.52f),
            modifier = Modifier
                .fillMaxWidth()
                .border(1.dp, accent.copy(alpha = 0.22f), RoundedCornerShape(16.dp))
        ) {
            Column(modifier = Modifier.padding(12.dp)) {
                Text(
                    text = tr(lang, tier.labelRu, tier.labelUk, tier.labelEn),
                    style = MaterialTheme.typography.titleSmall,
                    color = accent,
                    fontWeight = FontWeight.SemiBold
                )
                Spacer(Modifier.height(4.dp))
                Text(
                    text = tr(lang, tier.summaryRu, tier.summaryUk, tier.summaryEn),
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }

        Spacer(Modifier.height(10.dp))

        Button(
            onClick = { onApplyProfile(tier) },
            shape = RoundedCornerShape(18.dp),
            colors = ButtonDefaults.buttonColors(
                containerColor = accent,
                contentColor = MaterialTheme.colorScheme.onPrimary
            ),
            modifier = Modifier.fillMaxWidth()
        ) {
            Text(
                text = tr(lang, "Применить рекомендованный профиль", "Застосувати рекомендований профіль", "Apply recommended profile"),
                fontWeight = FontWeight.SemiBold
            )
        }
    }
}
