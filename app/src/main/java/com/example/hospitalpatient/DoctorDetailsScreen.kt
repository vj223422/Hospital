package com.example.hospitalpatient

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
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
import androidx.compose.runtime.*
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
    var selectedDate by remember(doctor.id) { mutableStateOf(doctor.availableDates.firstOrNull().orEmpty()) }
    var selectedTime by remember(doctor.id) { mutableStateOf<String?>(null) }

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
                Spacer(Modifier.weight(1f))
                Text(
                    "DEMO",
                    Modifier.clip(RoundedCornerShape(20.dp)).background(DetailAqua)
                        .padding(horizontal = 11.dp, vertical = 7.dp),
                    color = DetailTeal,
                    fontSize = 11.sp,
                    fontWeight = FontWeight.Bold
                )
            }

            Column(
                Modifier.weight(1f).fillMaxWidth()
                    .verticalScroll(rememberScrollState())
                    .padding(horizontal = pageInset)
                    .padding(bottom = 24.dp),
                verticalArrangement = Arrangement.spacedBy(18.dp)
            ) {
                DoctorProfileCard(doctor = doctor, compact = compact, avatarSize = avatarSize)
                if (doctor.patientsTreated != null || doctor.experienceYears != null ||
                    doctor.rating != null || doctor.reviewCount != null
                ) {
                    DoctorMetrics(doctor)
                }
                if (doctor.biography.isNotBlank()) AboutDoctorCard(doctor.biography)
                if (doctor.consultationFee != null || doctor.consultationDuration != null) {
                    ConsultationCard(doctor)
                }
                if (doctor.availableDates.isNotEmpty() && doctor.availableTimes.isNotEmpty()) {
                    AvailableSlotsCard(
                        dates = doctor.availableDates,
                        times = doctor.availableTimes,
                        selectedDate = selectedDate,
                        selectedTime = selectedTime,
                        onDateSelected = {
                            selectedDate = it
                            selectedTime = null
                        },
                        onTimeSelected = { selectedTime = it }
                    )
                }
                Text(
                    "Demo content only • Profile details, fees and slots are sample data.",
                    Modifier.fillMaxWidth().padding(bottom = 8.dp),
                    color = DetailMuted,
                    fontSize = 11.sp,
                    lineHeight = 16.sp,
                    textAlign = TextAlign.Center
                )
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
private fun DoctorIdentity(doctor: Doctor, compact: Boolean, centered: Boolean, modifier: Modifier = Modifier) {
    Column(
        modifier,
        horizontalAlignment = if (centered) Alignment.CenterHorizontally else Alignment.Start,
        verticalArrangement = Arrangement.spacedBy(7.dp)
    ) {
        Text(
            doctor.name, color = DetailNavy,
            fontSize = if (compact) 22.sp else 25.sp,
            lineHeight = if (compact) 28.sp else 31.sp,
            fontWeight = FontWeight.Bold,
            textAlign = if (centered) TextAlign.Center else TextAlign.Start
        )
        Text(
            doctor.specialty, color = DetailSlate,
            fontSize = if (compact) 16.sp else 18.sp,
            lineHeight = 23.sp, fontWeight = FontWeight.Medium,
            textAlign = if (centered) TextAlign.Center else TextAlign.Start
        )
        if (doctor.qualifications.isNotBlank()) {
            Text(
                doctor.qualifications, color = DetailMuted, fontSize = 13.sp,
                lineHeight = 19.sp,
                textAlign = if (centered) TextAlign.Center else TextAlign.Start
            )
        }
        if (doctor.experienceYears != null) {
            Text(
                "${doctor.experienceYears}+ years experience",
                color = DetailSlate, fontSize = 13.sp, fontWeight = FontWeight.Medium
            )
        }
        Row(
            Modifier.clip(RoundedCornerShape(30.dp)).background(Color(0xFFEAF8F1))
                .padding(horizontal = 11.dp, vertical = 7.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Box(Modifier.size(7.dp).background(Color(0xFF079B70), CircleShape))
            Spacer(Modifier.width(7.dp))
            Text(
                doctor.availability.ifBlank { "Availability not confirmed" },
                color = Color(0xFF087B5A), fontSize = 12.sp, fontWeight = FontWeight.SemiBold
            )
        }
    }
}

@Composable
private fun DoctorMetrics(doctor: Doctor) {
    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
            doctor.patientsTreated?.let {
                MetricTile("Patients treated", "%,d".format(it), "♧", Modifier.weight(1f))
            }
            doctor.experienceYears?.let {
                MetricTile("Experience", "$it+ years", "✚", Modifier.weight(1f))
            }
        }
        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
            doctor.rating?.let {
                MetricTile("Rating", "%.1f / 5".format(it), "★", Modifier.weight(1f))
            }
            doctor.reviewCount?.let {
                MetricTile("Patient reviews", "%,d".format(it), "▤", Modifier.weight(1f))
            }
        }
    }
}

@Composable
private fun MetricTile(label: String, value: String, icon: String, modifier: Modifier = Modifier) {
    Column(
        modifier.clip(RoundedCornerShape(19.dp)).background(DetailSoftAqua).padding(13.dp),
        verticalArrangement = Arrangement.spacedBy(5.dp)
    ) {
        Text(icon, color = DetailTeal, fontSize = 21.sp, fontWeight = FontWeight.Bold)
        Text(value, color = DetailNavy, fontSize = 17.sp, fontWeight = FontWeight.Bold)
        Text(label, color = DetailSlate, fontSize = 12.sp, lineHeight = 16.sp)
    }
}

@Composable
private fun AboutDoctorCard(biography: String) {
    DetailCard {
        Text("About the Doctor", color = DetailNavy, fontSize = 20.sp, fontWeight = FontWeight.Bold)
        Text(biography, color = DetailSlate, fontSize = 14.sp, lineHeight = 21.sp)
    }
}

@Composable
private fun ConsultationCard(doctor: Doctor) {
    DetailCard {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Text("✚", color = DetailTeal, fontSize = 23.sp)
            Spacer(Modifier.width(10.dp))
            Text("Consultation Details", color = DetailNavy, fontSize = 20.sp, fontWeight = FontWeight.Bold)
        }
        Row(
            Modifier.fillMaxWidth().clip(RoundedCornerShape(17.dp)).background(DetailSoftAqua)
                .padding(14.dp),
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            doctor.consultationFee?.let {
                Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(5.dp)) {
                    Text("Consultation Fee", color = DetailSlate, fontSize = 12.sp)
                    Text("₹%,d".format(it), color = DetailNavy, fontSize = 19.sp, fontWeight = FontWeight.Bold)
                }
            }
            if (doctor.consultationFee != null && doctor.consultationDuration != null) {
                Box(Modifier.width(1.dp).height(42.dp).background(DetailBorder))
            }
            doctor.consultationDuration?.let {
                Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(5.dp)) {
                    Text("Consultation Time", color = DetailSlate, fontSize = 12.sp)
                    Text("$it minutes", color = DetailNavy, fontSize = 19.sp, fontWeight = FontWeight.Bold)
                }
            }
        }
    }
}

@Composable
private fun AvailableSlotsCard(
    dates: List<String>,
    times: List<String>,
    selectedDate: String,
    selectedTime: String?,
    onDateSelected: (String) -> Unit,
    onTimeSelected: (String) -> Unit
) {
    DetailCard {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Text("▦", color = DetailTeal, fontSize = 24.sp)
            Spacer(Modifier.width(10.dp))
            Text("Available Slots", color = DetailNavy, fontSize = 20.sp, fontWeight = FontWeight.Bold)
        }
        Row(
            Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()),
            horizontalArrangement = Arrangement.spacedBy(9.dp)
        ) {
            dates.forEach { date ->
                val selected = date == selectedDate
                Column(
                    Modifier.widthIn(min = 82.dp).clip(RoundedCornerShape(16.dp))
                        .background(if (selected) DetailTeal else DetailSoftAqua)
                        .clickable { onDateSelected(date) }
                        .semantics { contentDescription = "Select $date" }
                        .padding(horizontal = 13.dp, vertical = 12.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Text(date.substringBefore(","), color = if (selected) Color.White else DetailSlate, fontSize = 12.sp)
                    Text(date.substringAfter(",", date), color = if (selected) Color.White else DetailNavy, fontSize = 14.sp, fontWeight = FontWeight.Bold)
                }
            }
        }
        Text("Select a time", color = DetailSlate, fontSize = 13.sp, fontWeight = FontWeight.SemiBold)
        val columns = 2
        times.chunked(columns).forEach { rowTimes ->
            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(9.dp)) {
                rowTimes.forEach { time ->
                    val selected = selectedTime == time
                    Box(
                        Modifier.weight(1f).heightIn(min = 48.dp)
                            .clip(RoundedCornerShape(15.dp))
                            .background(if (selected) DetailAqua else Color.White)
                            .border(1.dp, if (selected) DetailTeal else DetailBorder, RoundedCornerShape(15.dp))
                            .clickable { onTimeSelected(time) }
                            .padding(horizontal = 8.dp, vertical = 12.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(time, color = if (selected) DetailTeal else DetailNavy, fontSize = 13.sp, fontWeight = FontWeight.SemiBold)
                    }
                }
                if (rowTimes.size < columns) Spacer(Modifier.weight(1f))
            }
        }
    }
}

@Composable
private fun DetailCard(content: @Composable ColumnScope.() -> Unit) {
    Card(
        Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(23.dp),
        colors = CardDefaults.cardColors(containerColor = Color.White),
        border = androidx.compose.foundation.BorderStroke(1.dp, DetailBorder),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
    ) {
        Column(
            Modifier.fillMaxWidth().padding(18.dp),
            verticalArrangement = Arrangement.spacedBy(13.dp),
            content = content
        )
    }
}

@Composable
private fun BookingActionBar() {
    Column(
        Modifier.fillMaxWidth().background(Color.White)
            .shadow(elevation = 8.dp, shape = RoundedCornerShape(topStart = 18.dp, topEnd = 18.dp))
            .border(1.dp, DetailBorder, RoundedCornerShape(topStart = 18.dp, topEnd = 18.dp))
            .padding(horizontal = 20.dp, vertical = 14.dp),
        verticalArrangement = Arrangement.spacedBy(7.dp)
    ) {
        Button(
            onClick = {},
            enabled = false,
            modifier = Modifier.fillMaxWidth().heightIn(min = 60.dp)
                .semantics { contentDescription = "Book Appointment unavailable in demo" },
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
            "Demo availability only • Booking is not connected yet.",
            Modifier.fillMaxWidth(), color = DetailMuted, fontSize = 12.sp,
            lineHeight = 17.sp, textAlign = TextAlign.Center
        )
    }
}

@Composable
private fun DetailDoctorAvatar(name: String, size: androidx.compose.ui.unit.Dp) {
    val initials = name.split(" ").filterNot { it.equals("Dr.", ignoreCase = true) }
        .take(2).joinToString("") { it.firstOrNull()?.uppercase() ?: "" }
    Box(
        Modifier.size(size).clip(RoundedCornerShape(21.dp)).background(DetailSoftAqua)
            .border(1.dp, Color(0xFFD8EFEC), RoundedCornerShape(21.dp)),
        contentAlignment = Alignment.Center
    ) {
        Text(initials, color = DetailTeal, fontSize = (size.value * 0.24f).sp, fontWeight = FontWeight.Bold)
    }
}
