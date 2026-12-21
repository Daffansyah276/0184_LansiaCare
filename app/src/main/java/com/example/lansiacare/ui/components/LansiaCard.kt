package com.example.lansiacare.ui.components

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
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Bloodtype
import androidx.compose.material.icons.rounded.ChevronRight
import androidx.compose.material.icons.rounded.Elderly
import androidx.compose.material.icons.rounded.ElderlyWoman
import androidx.compose.material.icons.rounded.Favorite
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.lansiacare.data.model.Lansia
import com.example.lansiacare.ui.theme.CareBlue
import com.example.lansiacare.ui.theme.CareBlueSoft
import com.example.lansiacare.ui.theme.CareBorder
import com.example.lansiacare.ui.theme.StatusHigh
import com.example.lansiacare.ui.theme.StatusHighBg
import com.example.lansiacare.ui.theme.StatusNormal
import com.example.lansiacare.ui.theme.StatusNormalBg
import com.example.lansiacare.ui.theme.StatusUnchecked
import com.example.lansiacare.ui.theme.StatusUncheckedBg
import com.example.lansiacare.ui.theme.StatusWarning
import com.example.lansiacare.ui.theme.StatusWarningBg
import com.example.lansiacare.ui.theme.SurfaceWhite
import com.example.lansiacare.ui.theme.TextPrimary
import com.example.lansiacare.ui.theme.TextSecondary
import com.example.lansiacare.utils.DateUtils
import com.example.lansiacare.utils.HealthStatusUtils
import com.example.lansiacare.utils.VitalLevel

@Composable
fun LansiaCard(
    lansia: Lansia,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val age = DateUtils.calculateAge(lansia.tanggalLahir)
    val bpIndicator = HealthStatusUtils.classifyBloodPressure(lansia.tensiSistolik, lansia.tensiDiastolik)
    val sugarIndicator = HealthStatusUtils.classifyBloodSugar(lansia.gulaDarah)
    val isFemale = lansia.jenisKelamin.equals("Perempuan", ignoreCase = true)

    Surface(
        modifier = modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(18.dp))
            .clickable(onClick = onClick),
        shape = RoundedCornerShape(18.dp),
        color = SurfaceWhite,
        border = BorderStroke(1.dp, CareBorder),
        shadowElevation = 1.dp
    ) {
        Column(
            modifier = Modifier.padding(14.dp)
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically
            ) {
                Box(
                    modifier = Modifier
                        .size(48.dp)
                        .clip(CircleShape)
                        .background(CareBlueSoft),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = if (isFemale) Icons.Rounded.ElderlyWoman else Icons.Rounded.Elderly,
                        contentDescription = lansia.jenisKelamin,
                        tint = CareBlue,
                        modifier = Modifier.size(28.dp)
                    )
                }

                Spacer(modifier = Modifier.width(12.dp))

                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = lansia.namaLengkap,
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold,
                        color = TextPrimary,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                    Spacer(modifier = Modifier.height(2.dp))
                    val ageLabel = if (age != null) "$age tahun" else "-"
                    Text(
                        text = "NIK: ${lansia.nik}  •  $ageLabel",
                        style = MaterialTheme.typography.bodyMedium,
                        color = TextSecondary,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }

                Icon(
                    imageVector = Icons.Rounded.ChevronRight,
                    contentDescription = "Lihat detail",
                    tint = CareBlue
                )
            }

            Spacer(modifier = Modifier.height(12.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                val bpText = if (lansia.tensiSistolik != null && lansia.tensiDiastolik != null) {
                    "${lansia.tensiSistolik}/${lansia.tensiDiastolik} mmHg"
                } else {
                    "Belum diperiksa"
                }
                val sugarText = if (lansia.gulaDarah != null) {
                    "${lansia.gulaDarah} mg/dL"
                } else {
                    "Belum diperiksa"
                }

                CompactVitalChip(
                    icon = Icons.Rounded.Favorite,
                    label = "Tensi",
                    value = bpText,
                    level = bpIndicator.level,
                    modifier = Modifier.weight(1f)
                )

                CompactVitalChip(
                    icon = Icons.Rounded.Bloodtype,
                    label = "Gula",
                    value = sugarText,
                    level = sugarIndicator.level,
                    modifier = Modifier.weight(1f)
                )
            }
        }
    }
}

@Composable
private fun CompactVitalChip(
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    label: String,
    value: String,
    level: VitalLevel,
    modifier: Modifier = Modifier
) {
    val (bg, fg) = when (level) {
        VitalLevel.NORMAL -> StatusNormalBg to StatusNormal
        VitalLevel.WARNING -> StatusWarningBg to StatusWarning
        VitalLevel.HIGH -> StatusHighBg to StatusHigh
        VitalLevel.UNCHECKED -> StatusUncheckedBg to StatusUnchecked
    }

    Surface(
        modifier = modifier,
        shape = RoundedCornerShape(12.dp),
        color = bg
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 10.dp, vertical = 8.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            Icon(
                imageVector = icon,
                contentDescription = label,
                tint = fg,
                modifier = Modifier.size(16.dp)
            )
            Column {
                Text(
                    text = label,
                    style = MaterialTheme.typography.labelSmall,
                    color = fg.copy(alpha = 0.85f)
                )
                Text(
                    text = value,
                    style = MaterialTheme.typography.labelMedium,
                    fontWeight = FontWeight.Bold,
                    color = fg,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }
        }
    }
}
