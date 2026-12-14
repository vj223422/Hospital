package com.example.hospitalpatient

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

private val DetailNavy = Color(0xFF102B40)
private val DetailTeal = Color(0xFF079D91)
private val DetailSlate = Color(0xFF657386)
private val DetailMuted = Color(0xFF7B8795)
private val DetailAqua = Color(0xFFE6F6F4)
private val DetailSoftAqua = Color(0xFFEFF9F8)
private val DetailBorder = Color(0xFFE1E8EB)
private val DetailDisabled = Color(0xFFE3E9E9)
private val DetailDisabledText = Color(0xFF899596)

@Composable
fun DoctorDetailsScreen(doctor: Doctor, onBack: () -> Unit) {
    BoxWithConstraints(
        Modifier.fillMaxSize().background(Color(0xFFF7FBFC))
            .statusBarsPadding().navigationBarsPadding(),
        contentAlignment = Alignment.TopCenter
    ) {
        val compact = maxWidth < 360.dp
        val pageInset = if (maxWidth < 400.dp) 20.dp else if (maxWidth < 600.dp) 24.dp else 28.dp
        val avatarSize = when {
            maxWidth < 360.dp -> 96.dp
            maxWidth < 400.dp -> 112.dp
            else -> 136.dp
        }

        Column(Modifier.widthIn(max = 560.dp).fillMaxSize()) {
            Row(
                Modifier.fillMaxWidth().padding(
                    start = pageInset, end = pageInset, top = 8.dp, bottom = 20.dp
                ),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Box(
                    Modifier.size(50.dp).clip(RoundedCornerShape(17.dp))
                        .background(DetailAqua)
                        .clickable(onClick = onBack)
                        .semantics { contentDescription = "Back to doctors" },
                    contentAlignment = Alignment.Center
                ) {
                    Text("‹", color = DetailTeal, fontSize = 34.sp, fontWeight = FontWeight.Medium)
                }
                Spacer(Modifier.width(15.dp))
                Text(
                    "Doctor Details",
                    color = DetailNavy,
                    fontSize = if (compact) 21.sp else 23.sp,
                    lineHeight = 29.sp,
                    fontWeight = FontWeight.Bold
                )
            }

            Column(
                Modifier.weight(1f).fillMaxWidth()
                    .verticalScroll(rememberScrollState())
                    .padding(horizontal = pageInset)
                    .padding(bottom = 24.dp),
                verticalArrangement = Arrangement.spacedBy(20.dp)
            ) {
                DoctorProfileCard(doctor = doctor, compact = compact, avatarSize = avatarSize)
                AvailabilityUnavailableCard()
                Spacer(Modifier.height(2.dp))
            }

            BookingActionBar()
        }
    }
}

@Composable
private fun DoctorProfileCard(
    doctor: Doctor,
    compact: Boolean,
    avatarSize: androidx.compose.ui.unit.Dp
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
                DetailDoctorAvatar(doctor.name, avatarSize)
                Spacer(Modifier.height(16.dp))
                DoctorIdentity(doctor, compact, centered = true)
            }
        } else {
            Row(
                Modifier.fillMaxWidth().padding(18.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                DetailDoctorAvatar(doctor.name, avatarSize)
                Spacer(Modifier.width(18.dp))
                DoctorIdentity(
                    doctor = doctor,
                    compact = false,
                    centered = false,
                    modifier = Modifier.weight(1f)
                )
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
            textAlign = if (centered) TextAlign.Center else TextAlign.Start
        )
        Text(
            doctor.specialty,
            color = DetailSlate,
            fontSize = if (compact) 16.sp else 18.sp,
            lineHeight = 23.sp,
            fontWeight = FontWeight.Medium,
            textAlign = if (centered) TextAlign.Center else TextAlign.Start
        )
    }
}

@Composable
private fun AvailabilityUnavailableCard() {
    Card(
        Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(24.dp),
        colors = CardDefaults.cardColors(containerColor = Color.White),
        border = androidx.compose.foundation.BorderStroke(1.dp, DetailBorder),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
    ) {
        Column(
            Modifier.fillMaxWidth().padding(18.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Box(
                    Modifier.size(42.dp).clip(RoundedCornerShape(14.dp)).background(DetailAqua),
                    contentAlignment = Alignment.Center
                ) {
                    Text("▦", color = DetailTeal, fontSize = 23.sp)
                }
                Spacer(Modifier.width(12.dp))
                Text(
                    "Available Slots",
                    color = DetailNavy,
                    fontSize = 20.sp,
                    lineHeight = 26.sp,
                    fontWeight = FontWeight.Bold
                )
            }
            Row(
                Modifier.fillMaxWidth().clip(RoundedCornerShape(17.dp))
                    .background(DetailSoftAqua).padding(14.dp),
                verticalAlignment = Alignment.Top
            ) {
                Box(
                    Modifier.padding(top = 5.dp).size(8.dp).background(DetailMuted, CircleShape)
                )
                Spacer(Modifier.width(10.dp))
                Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                    Text(
                        "Schedule not available",
                        color = DetailNavy,
                        fontSize = 15.sp,
                        fontWeight = FontWeight.SemiBold
                    )
                    Text(
                        "Appointment dates and time slots have not been configured by the hospital yet.",
                        color = DetailSlate,
                        fontSize = 14.sp,
                        lineHeight = 20.sp
                    )
                }
            }
        }
    }
}

@Composable
private fun BookingActionBar() {
    Column(
        Modifier.fillMaxWidth().background(Color.White)
            .shadow(elevation = 8.dp, shape = RoundedCornerShape(topStart = 18.dp, topEnd = 18.dp))
            .border(
                width = 1.dp,
                color = DetailBorder,
                shape = RoundedCornerShape(topStart = 18.dp, topEnd = 18.dp)
            )
            .padding(horizontal = 20.dp, vertical = 14.dp),
        verticalArrangement = Arrangement.spacedBy(7.dp)
    ) {
        Button(
            onClick = {},
            enabled = false,
            modifier = Modifier.fillMaxWidth().heightIn(min = 60.dp)
                .semantics { contentDescription = "Book Appointment unavailable" },
            shape = RoundedCornerShape(29.dp),
            colors = ButtonDefaults.buttonColors(
                disabledContainerColor = DetailDisabled,
                disabledContentColor = DetailDisabledText
            )
        ) {
            Text("▦", fontSize = 21.sp)
            Spacer(Modifier.width(12.dp))
            Text("Book Appointment", fontSize = 17.sp, fontWeight = FontWeight.Bold)
        }
        Text(
            "Online appointment booking is not configured yet.",
            Modifier.fillMaxWidth(),
            color = DetailMuted,
            fontSize = 12.sp,
            lineHeight = 17.sp,
            textAlign = TextAlign.Center
        )
    }
}

@Composable
private fun DetailDoctorAvatar(name: String, size: androidx.compose.ui.unit.Dp) {
    val initials = name.split(" ")
        .filterNot { it.equals("Dr.", ignoreCase = true) }
        .take(2)
        .joinToString("") { it.firstOrNull()?.uppercase() ?: "" }
    Box(
        Modifier.size(size).clip(RoundedCornerShape(21.dp))
            .background(DetailSoftAqua)
            .border(1.dp, Color(0xFFD8EFEC), RoundedCornerShape(21.dp)),
        contentAlignment = Alignment.Center
    ) {
        Text(initials, color = DetailTeal, fontSize = (size.value * 0.24f).sp, fontWeight = FontWeight.Bold)
    }
}
