package com.example.hospitalpatient

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

private val DetailNavy = Color(0xFF102B40)
private val DetailTeal = Color(0xFF079D91)
private val DetailSlate = Color(0xFF657386)
private val DetailAqua = Color(0xFFE6F6F4)
private val DetailSoftAqua = Color(0xFFEFF9F8)
private val DetailBorder = Color(0xFFE1E8EB)
private val DetailGreen = Color(0xFF079B70)

@Composable
fun DoctorDetailsScreen(doctor: Doctor, onBack: () -> Unit) {
    BoxWithConstraints(
        Modifier.fillMaxSize().background(Color(0xFFF7FBFC))
            .statusBarsPadding().navigationBarsPadding(),
        contentAlignment = Alignment.TopCenter
    ) {
        val compact = maxWidth < 360.dp
        val profileAvatarSize = if (maxWidth < 400.dp) 112.dp else 136.dp
        val pageInset = when {
            maxWidth < 360.dp -> 16.dp
            maxWidth < 400.dp -> 20.dp
            maxWidth < 600.dp -> 24.dp
            else -> 28.dp
        }
        Column(Modifier.fillMaxSize().widthIn(max = 560.dp)) {
            Row(
                Modifier.fillMaxWidth().padding(start = pageInset, end = pageInset, top = 8.dp, bottom = 18.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Box(
                    Modifier.size(50.dp).clip(RoundedCornerShape(17.dp)).background(DetailAqua)
                        .clickable(onClick = onBack)
                        .semantics { contentDescription = "Back to doctors" },
                    contentAlignment = Alignment.Center
                ) {
                    Text("‹", color = DetailTeal, fontSize = 34.sp, fontWeight = FontWeight.Medium)
                }
                Spacer(Modifier.width(14.dp))
                Text(
                    "Doctor Details",
                    color = DetailNavy,
                    fontSize = if (compact) 21.sp else 23.sp,
                    fontWeight = FontWeight.Bold
                )
            }

            Column(
                Modifier.fillMaxSize().weight(1f, fill = true)
                    .verticalScroll(rememberScrollState())
                    .padding(horizontal = pageInset)
                    .padding(bottom = 24.dp),
                verticalArrangement = Arrangement.spacedBy(20.dp)
            ) {
                Card(
                    Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(26.dp),
                    colors = CardDefaults.cardColors(containerColor = Color.White),
                    border = androidx.compose.foundation.BorderStroke(1.dp, Color(0xFFE7F0F0)),
                    elevation = CardDefaults.cardElevation(defaultElevation = 3.dp)
                ) {
                    if (compact) {
                        Column(
                            Modifier.fillMaxWidth().padding(18.dp),
                            horizontalAlignment = Alignment.CenterHorizontally
                        ) {
                            DetailDoctorAvatar(doctor.name, 108.dp)
                            Spacer(Modifier.height(16.dp))
                            DoctorIdentity(doctor, compact, centered = true)
                        }
                    } else {
                        Row(
                            Modifier.fillMaxWidth().padding(18.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            DetailDoctorAvatar(doctor.name, profileAvatarSize)
                            Spacer(Modifier.width(18.dp))
                            DoctorIdentity(doctor, compact, centered = false, modifier = Modifier.weight(1f))
                        }
                    }
                }

                // No biography, consultation pricing, verified metrics, real slots, or booking
                // action exists in the current local doctor model. Those sections are omitted.
            }
        }
    }
}

@Composable
private fun DoctorIdentity(
    doctor: Doctor,
    compact: Boolean,
    centered: Boolean,
    modifier: Modifier = Modifier
) {
    Column(
        modifier,
        horizontalAlignment = if (centered) Alignment.CenterHorizontally else Alignment.Start,
        verticalArrangement = Arrangement.spacedBy(7.dp)
    ) {
        Text(
            doctor.name,
            color = DetailNavy,
            fontSize = if (compact) 22.sp else 25.sp,
            lineHeight = if (compact) 28.sp else 31.sp,
            fontWeight = FontWeight.Bold,
            textAlign = if (centered) androidx.compose.ui.text.style.TextAlign.Center else androidx.compose.ui.text.style.TextAlign.Start
        )
        Text(
            doctor.specialty,
            color = DetailSlate,
            fontSize = if (compact) 16.sp else 18.sp,
            lineHeight = 23.sp,
            fontWeight = FontWeight.Medium,
            textAlign = if (centered) androidx.compose.ui.text.style.TextAlign.Center else androidx.compose.ui.text.style.TextAlign.Start
        )
        if (doctor.availability.isNotBlank()) {
            Row(
                Modifier.clip(RoundedCornerShape(18.dp)).background(Color(0xFFEAF8F1))
                    .padding(horizontal = 12.dp, vertical = 9.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(7.dp)
            ) {
                Box(Modifier.size(8.dp).background(DetailGreen, CircleShape))
                Text(
                    doctor.availability,
                    color = DetailGreen,
                    fontSize = 13.sp,
                    lineHeight = 17.sp,
                    fontWeight = FontWeight.SemiBold
                )
            }
        }
    }
}

@Composable
private fun DetailDoctorAvatar(name: String, size: androidx.compose.ui.unit.Dp) {
    val initials = name.split(" ").filterNot { it.equals("Dr.", ignoreCase = true) }.take(2).joinToString("") { it.firstOrNull()?.uppercase() ?: "" }
    Box(
        Modifier.size(size).clip(RoundedCornerShape(21.dp)).background(DetailSoftAqua)
            .border(1.dp, Color(0xFFD8EFEC), RoundedCornerShape(21.dp)),
        contentAlignment = Alignment.Center
    ) {
        Text(initials, color = DetailTeal, fontSize = (size.value * 0.24f).sp, fontWeight = FontWeight.Bold)
    }
}

