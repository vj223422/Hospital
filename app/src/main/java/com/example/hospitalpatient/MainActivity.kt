package com.example.hospitalpatient

import android.content.Context
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.BackHandler
import androidx.activity.compose.setContent
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.lifecycleScope
import kotlinx.coroutines.launch

private val HospitalNavy = Color(0xFF102B40)
private val HospitalTeal = Color(0xFF079D91)
private val HospitalTealStart = Color(0xFF08B4A4)
private val HospitalTealEnd = Color(0xFF007F78)
private val HospitalPage = Color(0xFFF7FBFC)
private val HospitalAqua = Color(0xFFE6F6F4)
private val HospitalAquaSoft = Color(0xFFEFF9F8)
private val HospitalSlate = Color(0xFF657386)
private val HospitalMuted = Color(0xFF7B8795)
private val HospitalBorder = Color(0xFFE1E8EB)
private val HospitalGreen = Color(0xFF079B70)

class MainActivity : ComponentActivity() {
    private val preferences by lazy { getSharedPreferences("patient_session", Context.MODE_PRIVATE) }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        ApiClient.initialize(applicationContext)
        val savedToken = preferences.getString("access_token", null)
        setContent {
            MaterialTheme {
                Surface(Modifier.fillMaxSize(), color = HospitalPage) {
                    var token by remember { mutableStateOf(savedToken) }
                    var patientName by remember { mutableStateOf(preferences.getString("patient_name", "") ?: "") }
                    var screen by remember { mutableStateOf(if (savedToken == null) "login" else "home") }
                    var mobile by remember { mutableStateOf("") }
                    var otp by remember { mutableStateOf("") }
                    var otpRequested by remember { mutableStateOf(false) }
                    var busy by remember { mutableStateOf(false) }
                    var message by remember { mutableStateOf<String?>(null) }
                    var selectedTab by remember { mutableStateOf("Doctors") }
                    var doctors by remember { mutableStateOf(emptyList<Doctor>()) }
                    var appointments by remember { mutableStateOf(emptyList<Appointment>()) }
                    var records by remember { mutableStateOf(emptyList<MedicalRecord>()) }
                    var darkMode by remember { mutableStateOf(preferences.getBoolean("dark_mode", false)) }

                    fun loadHome(auth: String) {
                        lifecycleScope.launch {
                            busy = true
                            try {
                                val result = ApiClient.home(auth)
                                doctors = result.doctors
                                appointments = result.appointments
                                records = result.records
                                screen = "home"
                                message = null
                            } catch (error: Exception) {
                                message = error.message ?: "Unable to load hospital information."
                            } finally {
                                busy = false
                            }
                        }
                    }

                    LaunchedEffect(token) {
                        token?.let { loadHome(it) }
                    }

                    if (screen == "login") {
                        LoginScreen(
                            mobile = mobile,
                            onMobileChange = { mobile = it.filter(Char::isDigit).take(10); message = null },
                            otp = otp,
                            onOtpChange = { otp = it.filter(Char::isDigit).take(6); message = null },
                            otpRequested = otpRequested,
                            busy = busy,
                            message = message,
                            onRequestOtp = {
                                lifecycleScope.launch {
                                    busy = true
                                    try {
                                        ApiClient.requestOtp(mobile)
                                        otpRequested = true
                                        message = "Development OTP: 123456"
                                    } catch (error: Exception) {
                                        message = error.message ?: "Unable to request OTP."
                                    } finally {
                                        busy = false
                                    }
                                }
                            },
                            onVerifyOtp = {
                                lifecycleScope.launch {
                                    busy = true
                                    try {
                                        val session = ApiClient.verifyOtp(mobile, otp)
                                        token = session.token
                                        patientName = session.patientName
                                        preferences.edit().putString("access_token", session.token)
                                            .putString("patient_name", session.patientName).apply()
                                    } catch (error: Exception) {
                                        message = error.message ?: "OTP verification failed."
                                    } finally {
                                        busy = false
                                    }
                                }
                            },
                            darkMode = darkMode,
                            onToggleTheme = {
                                darkMode = !darkMode
                                preferences.edit().putBoolean("dark_mode", darkMode).apply()
                            }
                        )
                    } else {
                        HomeScreen(
                            patientName = patientName,
                            selectedTab = selectedTab,
                            onTabChange = { selectedTab = it },
                            doctors = doctors,
                            appointments = appointments,
                            records = records,
                            busy = busy,
                            message = message,
                            onRefresh = { token?.let(::loadHome) },
                            onLogout = {
                                ApiClient.logout(token)
                                preferences.edit().clear().apply()
                                token = null
                                patientName = ""
                                mobile = ""
                                otp = ""
                                otpRequested = false
                                doctors = emptyList()
                                appointments = emptyList()
                                records = emptyList()
                                message = null
                                screen = "login"
                            }
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun HomeScreen(
    patientName: String,
    selectedTab: String,
    onTabChange: (String) -> Unit,
    doctors: List<Doctor>,
    appointments: List<Appointment>,
    records: List<MedicalRecord>,
    busy: Boolean,
    message: String?,
    onRefresh: () -> Unit,
    onLogout: () -> Unit
) {
    var selectedDoctor by remember { mutableStateOf<Doctor?>(null) }
    var searchText by remember { mutableStateOf("") }
    val doctorListState = rememberLazyListState()
    BackHandler(enabled = selectedDoctor != null) { selectedDoctor = null }

    if (selectedDoctor != null) {
        DoctorDetailsScreen(doctor = selectedDoctor!!, onBack = { selectedDoctor = null })
        return
    }

    BoxWithConstraints(
        Modifier.fillMaxSize().background(HospitalPage)
            .statusBarsPadding().navigationBarsPadding(),
        contentAlignment = Alignment.TopCenter
    ) {
        val compact = maxWidth < 360.dp
        val pageInset = when {
            maxWidth < 360.dp -> 16.dp
            maxWidth < 400.dp -> 20.dp
            maxWidth < 600.dp -> 24.dp
            else -> 28.dp
        }
        val filteredDoctors = remember(doctors, searchText) {
            val query = searchText.trim()
            if (query.isEmpty()) doctors else doctors.filter {
                it.name.contains(query, ignoreCase = true) ||
                    it.specialty.contains(query, ignoreCase = true)
            }
        }

        LazyColumn(
            state = doctorListState,
            modifier = Modifier.widthIn(max = 560.dp).fillMaxSize(),
            contentPadding = PaddingValues(horizontal = pageInset, vertical = 14.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            item(key = "patient_header") {
                PatientHeader(patientName = patientName, compact = compact, onLogout = onLogout)
            }
            item(key = "main_tabs") {
                Row(
                    Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(if (compact) 6.dp else 8.dp)
                ) {
                    listOf("Doctors", "Appointments", "Records").forEach { tab ->
                        HospitalTab(
                            label = tab,
                            selected = selectedTab == tab,
                            compact = compact,
                            modifier = Modifier.weight(1f),
                            onClick = { onTabChange(tab) }
                        )
                    }
                }
            }

            if (message != null) {
                item(key = "home_message") {
                    Text(message, color = Color(0xFFB54747), fontSize = 13.sp)
                }
            }

            when (selectedTab) {
                "Doctors" -> {
                    item(key = "doctors_intro") {
                        Column {
                            Spacer(Modifier.height(if (compact) 4.dp else 10.dp))
                            Text(
                                "Find your doctor",
                                color = HospitalNavy,
                                fontSize = if (compact) 22.sp else 25.sp,
                                lineHeight = if (compact) 28.sp else 32.sp,
                                fontWeight = FontWeight.Bold
                            )
                            Spacer(Modifier.height(6.dp))
                            Text(
                                "Book an appointment with our specialist doctors",
                                color = HospitalSlate,
                                fontSize = if (compact) 14.sp else 16.sp,
                                lineHeight = 22.sp
                            )
                        }
                    }
                    item(key = "doctor_search") {
                        DoctorSearchField(
                            value = searchText,
                            compact = compact,
                            onValueChange = { searchText = it }
                        )
                    }
                    if (busy && doctors.isEmpty()) {
                        items(2, key = { "doctor_skeleton_$it" }) {
                            DoctorSkeletonCard(compact = compact)
                        }
                    } else if (filteredDoctors.isEmpty()) {
                        item(key = "empty_doctors") {
                            EmptyState(
                                title = if (searchText.isBlank()) "No doctors found" else "No matching doctors",
                                description = if (searchText.isBlank()) {
                                    "There are no doctor profiles to display right now."
                                } else {
                                    "Try another name or specialty, or clear your search."
                                },
                                actionLabel = if (searchText.isNotBlank()) "Clear search" else null,
                                onAction = { searchText = "" }
                            )
                        }
                    } else {
                        items(filteredDoctors, key = { it.id }) { doctor ->
                            DoctorListCard(
                                doctor = doctor,
                                compact = compact,
                                onClick = { selectedDoctor = doctor }
                            )
                        }
                    }
                    item(key = "refresh_doctors") {
                        RefreshButton(busy = busy, onClick = onRefresh)
                    }
                }
                "Appointments" -> {
                    item(key = "appointments_title") {
                        SectionTitle("Your appointments", compact)
                    }
                    if (appointments.isEmpty()) {
                        item(key = "empty_appointments") {
                            EmptyState("No appointments yet", "Your booked appointments will appear here.")
                        }
                    } else {
                        items(appointments, key = { it.id }) { appointment ->
                            Card(
                                modifier = Modifier.fillMaxWidth(),
                                shape = RoundedCornerShape(22.dp),
                                colors = CardDefaults.cardColors(containerColor = Color.White),
                                border = androidx.compose.foundation.BorderStroke(1.dp, HospitalBorder),
                                elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
                            ) {
                                Column(Modifier.fillMaxWidth().padding(18.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                                    Text(appointment.doctorName, color = HospitalNavy, fontSize = 18.sp, fontWeight = FontWeight.Bold)
                                    Text(appointment.specialty, color = HospitalSlate, fontSize = 15.sp)
                                    Text(appointment.startsAt, color = HospitalMuted, fontSize = 14.sp)
                                    Text("Status: " + appointment.status, color = HospitalTeal, fontSize = 14.sp, fontWeight = FontWeight.SemiBold)
                                    appointment.queueNumber?.let {
                                        Text("Queue number: " + it, color = HospitalNavy, fontWeight = FontWeight.SemiBold)
                                    }
                                }
                            }
                        }
                    }
                    item(key = "refresh_appointments") { RefreshButton(busy = busy, onClick = onRefresh) }
                }
                else -> {
                    item(key = "records_title") {
                        SectionTitle("Medical records", compact)
                    }
                    if (records.isEmpty()) {
                        item(key = "empty_records") {
                            EmptyState("No records found", "Your available medical records will appear here.")
                        }
                    } else {
                        items(records, key = { it.id }) { record ->
                            Card(
                                modifier = Modifier.fillMaxWidth(),
                                shape = RoundedCornerShape(22.dp),
                                colors = CardDefaults.cardColors(containerColor = Color.White),
                                border = androidx.compose.foundation.BorderStroke(1.dp, HospitalBorder),
                                elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
                            ) {
                                Column(Modifier.fillMaxWidth().padding(18.dp), verticalArrangement = Arrangement.spacedBy(7.dp)) {
                                    Text(record.title, color = HospitalNavy, fontSize = 18.sp, fontWeight = FontWeight.Bold)
                                    Text(record.type, color = HospitalTeal, fontSize = 14.sp, fontWeight = FontWeight.SemiBold)
                                    Text(record.details, color = HospitalSlate, fontSize = 14.sp, lineHeight = 20.sp)
                                    Text(record.recordedAt, color = HospitalMuted, fontSize = 12.sp)
                                }
                            }
                        }
                    }
                    item(key = "refresh_records") { RefreshButton(busy = busy, onClick = onRefresh) }
                }
            }
        }
    }
}

@Composable
private fun PatientHeader(patientName: String, compact: Boolean, onLogout: () -> Unit) {
    Row(
        Modifier.fillMaxWidth().heightIn(min = 60.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        androidx.compose.foundation.Image(
            painter = painterResource(R.drawable.ic_hospital_cross),
            contentDescription = "Your Hospital logo",
            modifier = Modifier.size(if (compact) 48.dp else 54.dp)
                .shadow(5.dp, RoundedCornerShape(16.dp))
                .clip(RoundedCornerShape(16.dp))
                .background(Color.White)
                .padding(7.dp)
        )
        Spacer(Modifier.width(if (compact) 10.dp else 14.dp))
        Column(Modifier.weight(1f).padding(end = 4.dp)) {
            Text("Good to see you", color = HospitalSlate, fontSize = if (compact) 14.sp else 16.sp)
            Text(
                patientName.ifBlank { "Patient" },
                color = HospitalNavy,
                fontSize = if (compact) 22.sp else 27.sp,
                lineHeight = if (compact) 27.sp else 32.sp,
                fontWeight = FontWeight.Bold,
                maxLines = 2,
                overflow = TextOverflow.Ellipsis
            )
        }
        Box(
            Modifier.heightIn(min = 48.dp).defaultMinSize(minWidth = 48.dp)
                .clip(RoundedCornerShape(14.dp))
                .clickable(onClick = onLogout)
                .padding(horizontal = 5.dp),
            contentAlignment = Alignment.Center
        ) {
            Text("Logout", color = HospitalTeal, fontSize = if (compact) 14.sp else 16.sp, fontWeight = FontWeight.SemiBold)
        }
    }
}

@Composable
private fun HospitalTab(
    label: String,
    selected: Boolean,
    compact: Boolean,
    modifier: Modifier = Modifier,
    onClick: () -> Unit
) {
    val icon = when (label) {
        "Doctors" -> "✚"
        "Appointments" -> "▣"
        else -> "▤"
    }
    Column(
        modifier.heightIn(min = 50.dp)
            .clip(RoundedCornerShape(16.dp))
            .background(if (selected) HospitalTeal else Color.White)
            .then(if (selected) Modifier else Modifier.border(1.dp, Color(0xFFC9D5DB), RoundedCornerShape(16.dp)))
            .clickable(onClick = onClick)
            .padding(horizontal = if (compact) 4.dp else 7.dp, vertical = 8.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        Text(icon, color = if (selected) Color.White else HospitalNavy, fontSize = if (compact) 14.sp else 17.sp)
        Text(
            label,
            color = if (selected) Color.White else HospitalNavy,
            fontSize = if (compact) 10.sp else 12.sp,
            fontWeight = FontWeight.SemiBold,
            maxLines = 1,
            softWrap = false
        )
    }
}

@Composable
private fun SectionTitle(title: String, compact: Boolean) {
    Text(title, color = HospitalNavy, fontSize = if (compact) 22.sp else 25.sp, fontWeight = FontWeight.Bold)
}

@Composable
private fun DoctorSearchField(value: String, compact: Boolean, onValueChange: (String) -> Unit) {
    Row(
        Modifier.fillMaxWidth().height(if (compact) 56.dp else 60.dp)
            .shadow(2.dp, RoundedCornerShape(21.dp))
            .clip(RoundedCornerShape(21.dp))
            .background(Color.White)
            .border(1.dp, Color(0xFFC9D5DB), RoundedCornerShape(21.dp))
            .padding(horizontal = 16.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text("⌕", color = HospitalTeal, fontSize = 27.sp)
        Spacer(Modifier.width(12.dp))
        BasicTextField(
            value = value,
            onValueChange = onValueChange,
            modifier = Modifier.weight(1f).fillMaxHeight(),
            singleLine = true,
            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Text),
            textStyle = androidx.compose.ui.text.TextStyle(
                color = HospitalNavy,
                fontSize = if (compact) 14.sp else 16.sp
            ),
            decorationBox = { inner ->
                Box(Modifier.fillMaxSize(), contentAlignment = Alignment.CenterStart) {
                    if (value.isEmpty()) {
                        Text("Search doctor, specialty...", color = HospitalSlate, fontSize = if (compact) 14.sp else 16.sp, maxLines = 1)
                    }
                    inner()
                }
            }
        )
        if (value.isNotEmpty()) {
            Text(
                "×",
                Modifier.clip(CircleShape).clickable { onValueChange("") }.padding(7.dp),
                color = HospitalSlate,
                fontSize = 22.sp
            )
        }
    }
}

@Composable
private fun DoctorListCard(doctor: Doctor, compact: Boolean, onClick: () -> Unit) {
    Card(
        modifier = Modifier.fillMaxWidth().defaultMinSize(minHeight = if (compact) 140.dp else 152.dp)
            .clickable(onClick = onClick),
        shape = RoundedCornerShape(24.dp),
        colors = CardDefaults.cardColors(containerColor = Color.White),
        border = androidx.compose.foundation.BorderStroke(1.dp, Color(0xFFE7F0F0)),
        elevation = CardDefaults.cardElevation(defaultElevation = 3.dp)
    ) {
        Row(
            Modifier.fillMaxWidth().padding(if (compact) 14.dp else 18.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            DoctorAvatar(
                name = doctor.name,
                size = if (compact) 88.dp else 104.dp
            )
            Spacer(Modifier.width(if (compact) 12.dp else 16.dp))
            Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                Text(
                    doctor.name,
                    color = HospitalNavy,
                    fontSize = if (compact) 18.sp else 21.sp,
                    lineHeight = if (compact) 23.sp else 27.sp,
                    fontWeight = FontWeight.Bold
                )
                Text(
                    doctor.specialty,
                    color = HospitalSlate,
                    fontSize = if (compact) 14.sp else 16.sp,
                    lineHeight = 21.sp
                )
                if (doctor.availability.isNotBlank()) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Box(Modifier.size(8.dp).background(HospitalGreen, CircleShape))
                        Spacer(Modifier.width(7.dp))
                        Text(
                            doctor.availability,
                            color = HospitalGreen,
                            fontSize = if (compact) 12.sp else 13.sp,
                            lineHeight = 17.sp,
                            fontWeight = FontWeight.SemiBold
                        )
                    }
                }
            }
            if (!compact) {
                Spacer(Modifier.width(6.dp))
                Box(
                    Modifier.size(40.dp).clip(CircleShape).background(HospitalAqua),
                    contentAlignment = Alignment.Center
                ) {
                    Text("›", color = HospitalTeal, fontSize = 29.sp)
                }
            }
        }
    }
}

@Composable
private fun DoctorAvatar(name: String, size: androidx.compose.ui.unit.Dp) {
    val initials = name.split(" ").filterNot { it.equals("Dr.", ignoreCase = true) }.take(2).joinToString("") { it.firstOrNull()?.uppercase() ?: "" }
    Box(
        Modifier.size(size).clip(RoundedCornerShape(20.dp)).background(HospitalAquaSoft)
            .border(1.dp, Color(0xFFD8EFEC), RoundedCornerShape(20.dp)),
        contentAlignment = Alignment.Center
    ) {
        Text(initials, color = HospitalTeal, fontSize = (size.value * 0.25f).sp, fontWeight = FontWeight.Bold)
    }
}

@Composable
private fun DoctorSkeletonCard(compact: Boolean) {
    Card(
        Modifier.fillMaxWidth().height(if (compact) 140.dp else 152.dp),
        shape = RoundedCornerShape(24.dp),
        colors = CardDefaults.cardColors(containerColor = Color.White)
    ) {
        Row(Modifier.fillMaxSize().padding(16.dp), verticalAlignment = Alignment.CenterVertically) {
            Box(Modifier.size(if (compact) 88.dp else 104.dp).clip(RoundedCornerShape(20.dp)).background(HospitalAquaSoft))
            Spacer(Modifier.width(16.dp))
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Box(Modifier.fillMaxWidth(0.72f).height(15.dp).clip(CircleShape).background(HospitalBorder))
                Box(Modifier.fillMaxWidth(0.52f).height(12.dp).clip(CircleShape).background(HospitalBorder))
                Box(Modifier.fillMaxWidth(0.65f).height(10.dp).clip(CircleShape).background(HospitalAqua))
            }
        }
    }
}

@Composable
private fun EmptyState(
    title: String,
    description: String,
    actionLabel: String? = null,
    onAction: (() -> Unit)? = null
) {
    Card(
        Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(22.dp),
        colors = CardDefaults.cardColors(containerColor = Color.White),
        border = androidx.compose.foundation.BorderStroke(1.dp, HospitalBorder)
    ) {
        Column(
            Modifier.fillMaxWidth().padding(22.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(9.dp)
        ) {
            Box(Modifier.size(52.dp).clip(CircleShape).background(HospitalAqua), contentAlignment = Alignment.Center) {
                Text("✚", color = HospitalTeal, fontSize = 22.sp)
            }
            Text(title, color = HospitalNavy, fontSize = 18.sp, fontWeight = FontWeight.Bold)
            Text(description, color = HospitalSlate, fontSize = 14.sp, lineHeight = 20.sp)
            if (actionLabel != null && onAction != null) {
                TextButton(onClick = onAction) { Text(actionLabel, color = HospitalTeal, fontWeight = FontWeight.SemiBold) }
            }
        }
    }
}

@Composable
private fun RefreshButton(busy: Boolean, onClick: () -> Unit) {
    OutlinedButton(
        onClick = onClick,
        enabled = !busy,
        modifier = Modifier.fillMaxWidth().heightIn(min = 56.dp),
        shape = RoundedCornerShape(28.dp),
        border = androidx.compose.foundation.BorderStroke(1.5.dp, HospitalTeal),
        colors = ButtonDefaults.outlinedButtonColors(contentColor = HospitalTeal)
    ) {
        if (busy) {
            CircularProgressIndicator(Modifier.size(20.dp), color = HospitalTeal, strokeWidth = 2.dp)
            Spacer(Modifier.width(10.dp))
            Text("Refreshing", fontSize = 16.sp, fontWeight = FontWeight.SemiBold)
        } else {
            Text("↻", fontSize = 22.sp)
            Spacer(Modifier.width(10.dp))
            Text("Refresh", fontSize = 17.sp, fontWeight = FontWeight.SemiBold)
        }
    }
}
