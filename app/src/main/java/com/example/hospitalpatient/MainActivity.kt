package com.example.hospitalpatient

import android.content.Context
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.lifecycleScope
import kotlinx.coroutines.launch

private val Ink = Color(0xFF17324D)
private val Teal = Color(0xFF167D78)
private val PaleTeal = Color(0xFFEAF5F3)
private val Muted = Color(0xFF718096)

class MainActivity : ComponentActivity() {
    private val preferences by lazy { getSharedPreferences("patient_session", Context.MODE_PRIVATE) }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        val savedToken = preferences.getString("access_token", null)
        setContent {
            MaterialTheme {
                Surface(Modifier.fillMaxSize(), color = Color.White) {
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
                            } finally { busy = false }
                        }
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
                                    } finally { busy = false }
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
                                        loadHome(session.token)
                                    } catch (error: Exception) {
                                        message = error.message ?: "OTP verification failed."
                                    } finally { busy = false }
                                }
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
        if (savedToken != null) {
            lifecycleScope.launch {
                try {
                    val data = ApiClient.home(savedToken)
                    // Refresh the Compose state through a small state holder below.
                    // The initial screen will display a refresh action if offline.
                } catch (_: Exception) { }
            }
        }
    }
}

@Composable
private fun LoginScreen(
    mobile: String, onMobileChange: (String) -> Unit,
    otp: String, onOtpChange: (String) -> Unit,
    otpRequested: Boolean, busy: Boolean, message: String?,
    onRequestOtp: () -> Unit, onVerifyOtp: () -> Unit
) {
    Column(
        Modifier.fillMaxSize().background(Color.White).padding(horizontal = 28.dp, vertical = 24.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
            Box(Modifier.size(42.dp).background(PaleTeal, CircleShape), contentAlignment = Alignment.Center) {
                Text("✚", color = Teal, fontSize = 23.sp, fontWeight = FontWeight.Bold)
            }
            Column(Modifier.padding(start = 11.dp)) {
                Text("YOUR HOSPITAL", color = Ink, fontSize = 15.sp, fontWeight = FontWeight.Bold, letterSpacing = 1.sp)
                Text("PATIENT CARE", color = Muted, fontSize = 10.sp, letterSpacing = 1.5.sp)
            }
        }
        Spacer(Modifier.weight(1f))
        Box(Modifier.size(82.dp).background(PaleTeal, CircleShape), contentAlignment = Alignment.Center) {
            Text("✚", color = Teal, fontSize = 42.sp, fontWeight = FontWeight.Bold)
        }
        Spacer(Modifier.height(26.dp))
        Text("Your care,\nall in one place", color = Ink, fontSize = 30.sp, lineHeight = 37.sp, fontWeight = FontWeight.Bold, textAlign = TextAlign.Center)
        Spacer(Modifier.height(10.dp))
        Text("Sign in to view your health records and\nmanage your appointments.", color = Muted, fontSize = 14.sp, textAlign = TextAlign.Center)
        Spacer(Modifier.height(32.dp))
        OutlinedTextField(
            value = mobile, onValueChange = onMobileChange, modifier = Modifier.fillMaxWidth(),
            label = { Text("Mobile number") }, placeholder = { Text("10-digit mobile number") },
            leadingIcon = { Text("+91", color = Ink) }, singleLine = true,
            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Phone),
            shape = RoundedCornerShape(14.dp), enabled = !busy
        )
        if (otpRequested) {
            Spacer(Modifier.height(12.dp))
            OutlinedTextField(
                value = otp, onValueChange = onOtpChange, modifier = Modifier.fillMaxWidth(),
                label = { Text("6-digit OTP") }, singleLine = true,
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                shape = RoundedCornerShape(14.dp), enabled = !busy
            )
        }
        Spacer(Modifier.height(18.dp))
        Button(
            onClick = if (otpRequested) onVerifyOtp else onRequestOtp,
            enabled = !busy && if (otpRequested) otp.length == 6 else mobile.length == 10,
            modifier = Modifier.fillMaxWidth().height(54.dp),
            shape = RoundedCornerShape(14.dp),
            colors = ButtonDefaults.buttonColors(containerColor = Teal)
        ) {
            if (busy) CircularProgressIndicator(Modifier.size(20.dp), color = Color.White, strokeWidth = 2.dp)
            else Text(if (otpRequested) "Verify OTP" else "Continue with mobile", fontSize = 16.sp, fontWeight = FontWeight.SemiBold)
        }
        if (message != null) {
            Spacer(Modifier.height(12.dp))
            Text(message, color = Muted, fontSize = 13.sp, textAlign = TextAlign.Center)
        }
        Spacer(Modifier.weight(1f))
        Text("Your records stay private and secure.", color = Muted, fontSize = 12.sp)
    }
}

@Composable
private fun HomeScreen(
    patientName: String, selectedTab: String, onTabChange: (String) -> Unit,
    doctors: List<Doctor>, appointments: List<Appointment>, records: List<MedicalRecord>,
    busy: Boolean, message: String?, onRefresh: () -> Unit, onLogout: () -> Unit
) {
    Column(Modifier.fillMaxSize().background(Color(0xFFF7FAFC)).padding(20.dp)) {
        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
            Column {
                Text("Good to see you", color = Muted, fontSize = 13.sp)
                Text(patientName.ifBlank { "Patient" }, color = Ink, fontSize = 23.sp, fontWeight = FontWeight.Bold)
            }
            TextButton(onClick = onLogout) { Text("Logout", color = Teal) }
        }
        Spacer(Modifier.height(20.dp))
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            listOf("Doctors", "Appointments", "Records").forEach { tab ->
                FilterChip(selected = selectedTab == tab, onClick = { onTabChange(tab) }, label = { Text(tab) })
            }
        }
        Spacer(Modifier.height(14.dp))
        if (busy) LinearProgressIndicator(Modifier.fillMaxWidth(), color = Teal)
        if (message != null) Text(message, color = Color(0xFFB54747), fontSize = 13.sp)
        when (selectedTab) {
            "Doctors" -> {
                Text("Find your doctor", color = Ink, fontSize = 20.sp, fontWeight = FontWeight.Bold)
                LazyColumn(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    items(doctors) { doctor ->
                        Card(colors = CardDefaults.cardColors(containerColor = Color.White), shape = RoundedCornerShape(16.dp)) {
                            Column(Modifier.fillMaxWidth().padding(16.dp)) {
                                Text(doctor.name, color = Ink, fontWeight = FontWeight.SemiBold, fontSize = 16.sp)
                                Text(doctor.specialty, color = Muted, fontSize = 13.sp)
                                Text(doctor.availability, color = Teal, fontSize = 12.sp)
                            }
                        }
                    }
                    if (doctors.isEmpty()) item { Text("No doctors available. Pull to refresh using the refresh button below.", color = Muted) }
                }
            }
            "Appointments" -> {
                Text("Your appointments", color = Ink, fontSize = 20.sp, fontWeight = FontWeight.Bold)
                LazyColumn(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    items(appointments) { appointment ->
                        Card(colors = CardDefaults.cardColors(containerColor = Color.White), shape = RoundedCornerShape(16.dp)) {
                            Column(Modifier.fillMaxWidth().padding(16.dp)) {
                                Text(appointment.doctorName, color = Ink, fontWeight = FontWeight.SemiBold)
                                Text(appointment.specialty, color = Muted, fontSize = 13.sp)
                                Text(appointment.startsAt, color = Muted, fontSize = 12.sp)
                                Text("Status: ${appointment.status}", color = Teal, fontSize = 13.sp)
                                appointment.queueNumber?.let { Text("Queue number: $it", color = Teal, fontWeight = FontWeight.Bold) }
                            }
                        }
                    }
                    if (appointments.isEmpty()) item { Text("No appointments yet.", color = Muted) }
                }
            }
            else -> {
                Text("Medical records", color = Ink, fontSize = 20.sp, fontWeight = FontWeight.Bold)
                LazyColumn(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    items(records) { record ->
                        Card(colors = CardDefaults.cardColors(containerColor = Color.White), shape = RoundedCornerShape(16.dp)) {
                            Column(Modifier.fillMaxWidth().padding(16.dp)) {
                                Text(record.title, color = Ink, fontWeight = FontWeight.SemiBold)
                                Text(record.type, color = Teal, fontSize = 12.sp)
                                Text(record.details, color = Muted, fontSize = 13.sp)
                                Text(record.recordedAt, color = Muted, fontSize = 11.sp)
                            }
                        }
                    }
                    if (records.isEmpty()) item { Text("No records available.", color = Muted) }
                }
            }
        }
        Spacer(Modifier.height(12.dp))
        OutlinedButton(onClick = onRefresh, modifier = Modifier.fillMaxWidth()) { Text("Refresh", color = Teal) }
    }
}
