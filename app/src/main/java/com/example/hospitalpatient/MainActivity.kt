package com.example.hospitalpatient

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

private val Ink = Color(0xFF17324D)
private val Teal = Color(0xFF167D78)
private val PaleTeal = Color(0xFFEAF5F3)
private val Muted = Color(0xFF718096)

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent {
            MaterialTheme {
                Surface(modifier = Modifier.fillMaxSize(), color = Color.White) {
                    LoginScreen()
                }
            }
        }
    }
}

@Composable
private fun LoginScreen() {
    var mobile by remember { mutableStateOf("") }
    var feedback by remember { mutableStateOf<String?>(null) }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(Color.White)
            .padding(horizontal = 28.dp, vertical = 24.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Box(
                modifier = Modifier
                    .size(42.dp)
                    .background(PaleTeal, CircleShape),
                contentAlignment = Alignment.Center
            ) {
                Text("✚", color = Teal, fontSize = 23.sp, fontWeight = FontWeight.Bold)
            }
            Column(modifier = Modifier.padding(start = 11.dp)) {
                Text("YOUR HOSPITAL", color = Ink, fontSize = 15.sp, fontWeight = FontWeight.Bold, letterSpacing = 1.sp)
                Text("PATIENT CARE", color = Muted, fontSize = 10.sp, letterSpacing = 1.5.sp)
            }
        }

        Spacer(Modifier.weight(1f))

        Box(
            modifier = Modifier
                .size(88.dp)
                .background(PaleTeal, CircleShape),
            contentAlignment = Alignment.Center
        ) {
            Text("✚", color = Teal, fontSize = 44.sp, fontWeight = FontWeight.Bold)
        }
        Spacer(Modifier.height(30.dp))
        Text("Your care,\nall in one place", color = Ink, fontSize = 31.sp, lineHeight = 38.sp, fontWeight = FontWeight.Bold, textAlign = TextAlign.Center)
        Spacer(Modifier.height(12.dp))
        Text(
            "Sign in to view your health records and\nmanage your appointments.",
            color = Muted,
            fontSize = 15.sp,
            lineHeight = 23.sp,
            textAlign = TextAlign.Center
        )
        Spacer(Modifier.height(38.dp))

        Text("Mobile number", modifier = Modifier.fillMaxWidth(), color = Ink, fontSize = 14.sp, fontWeight = FontWeight.SemiBold)
        Spacer(Modifier.height(9.dp))
        OutlinedTextField(
            value = mobile,
            onValueChange = { input -> mobile = input.filter(Char::isDigit).take(10); feedback = null },
            modifier = Modifier.fillMaxWidth(),
            placeholder = { Text("Enter your 10-digit number", color = Muted) },
            leadingIcon = { Text("+91", color = Ink, fontWeight = FontWeight.Medium) },
            singleLine = true,
            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Phone),
            shape = RoundedCornerShape(14.dp)
        )
        Spacer(Modifier.height(18.dp))
        Button(
            onClick = {
                feedback = if (mobile.length != 10) {
                    "Enter a valid 10-digit mobile number."
                } else {
                    "Mobile sign-in will be available when hospital verification is connected."
                }
            },
            modifier = Modifier.fillMaxWidth().height(54.dp),
            shape = RoundedCornerShape(14.dp),
            colors = ButtonDefaults.buttonColors(containerColor = Teal)
        ) {
            Text("Continue with mobile", fontSize = 16.sp, fontWeight = FontWeight.SemiBold)
        }
        if (feedback != null) {
            Spacer(Modifier.height(12.dp))
            Text(feedback.orEmpty(), color = if (mobile.length == 10) Muted else Color(0xFFB54747), fontSize = 13.sp, textAlign = TextAlign.Center)
        }

        Spacer(Modifier.height(24.dp))
        Text("Your records stay private and secure.", color = Muted, fontSize = 12.sp, textAlign = TextAlign.Center)
        Spacer(Modifier.weight(1f))

        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.Center) {
            Text("Need help?", color = Muted, fontSize = 13.sp)
            TextButton(onClick = { feedback = "Please contact your hospital for sign-in support." }) {
                Text("Contact hospital", color = Teal, fontSize = 13.sp, fontWeight = FontWeight.SemiBold)
            }
        }
    }
}
