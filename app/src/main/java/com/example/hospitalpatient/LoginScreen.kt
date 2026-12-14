package com.example.hospitalpatient

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.TransformOrigin
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.focus.onFocusChanged
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

private val HospitalNavy = Color(0xFF102B40)
private val HospitalTeal = Color(0xFF079D91)
private val HospitalSlate = Color(0xFF657386)
private val HospitalBorder = Color(0xFFE1E8EB)
private val HospitalAqua = Color(0xFFE6F6F4)

@Composable
fun LoginScreen(
    mobile: String, onMobileChange: (String) -> Unit,
    otp: String, onOtpChange: (String) -> Unit,
    otpRequested: Boolean, busy: Boolean, message: String?,
    onRequestOtp: () -> Unit, onVerifyOtp: () -> Unit,
    darkMode: Boolean, onToggleTheme: () -> Unit
) {
    val dark = darkMode
    val background = if (dark) Color(0xFF101D28) else Color.White
    val cardSurface = if (dark) Color(0xFF182B38) else Color.White
    val primaryText = if (dark) Color(0xFFF1F7FA) else HospitalNavy
    val secondaryText = if (dark) Color(0xFFB2C2CC) else HospitalSlate
    val fieldSurface = if (dark) Color(0xFF12232F) else Color.White
    val valid = mobile.length == 10 && mobile.all(Char::isDigit)

    Box(Modifier.fillMaxSize().background(background)) {
        androidx.compose.foundation.Canvas(Modifier.fillMaxSize()) {
            val w = size.width
            val h = size.height
            drawCircle(
                color = if (dark) Color(0xFF123B3B).copy(alpha = .18f) else Color(0xFFDDF5F2).copy(alpha = .38f),
                radius = w * .72f,
                center = androidx.compose.ui.geometry.Offset(w * .5f, -h * .08f)
            )
            val wave = if (dark) Color(0xFF0D7770).copy(alpha = .10f) else Color(0xFFC8EFEB).copy(alpha = .38f)
            val path = androidx.compose.ui.graphics.Path().apply {
                moveTo(0f, h * .94f)
                cubicTo(w * .22f, h * .89f, w * .35f, h * .98f, w * .58f, h * .94f)
                cubicTo(w * .78f, h * .91f, w * .88f, h * .86f, w, h * .91f)
                lineTo(w, h)
                lineTo(0f, h)
                close()
            }
            drawPath(path, wave)
        }

        BoxWithConstraints(Modifier.fillMaxSize()) {
            // Fit the complete login composition into the available device height.
            // The scale is vertical-only so the form keeps its intended full width.
            val verticalScale = (maxHeight / 850.dp).coerceIn(0.78f, 1f)
            Column(
                modifier = Modifier.fillMaxWidth()
                    .height(maxHeight / verticalScale)
                    .graphicsLayer {
                        scaleY = verticalScale
                        transformOrigin = TransformOrigin(0.5f, 0f)
                    }
                    .padding(horizontal = 24.dp, vertical = 12.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
            Row(
                modifier = Modifier.fillMaxWidth().heightIn(min = 64.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Image(
                    painter = painterResource(R.drawable.ic_hospital_cross),
                    contentDescription = "Your Hospital medical cross logo",
                    modifier = Modifier.size(52.dp).shadow(8.dp, CircleShape).clip(CircleShape)
                        .background(Color.White)
                )
                Column(Modifier.weight(1f).padding(start = 10.dp)) {
                    Text(
                        "Your Hospital", color = primaryText, fontSize = 22.sp,
                        fontWeight = FontWeight.Bold, fontFamily = FontFamily.SansSerif,
                        maxLines = 1
                    )
                    Text(
                        "Patient Care", color = secondaryText, fontSize = 14.sp,
                        fontWeight = FontWeight.Medium, letterSpacing = .3.sp
                    )
                }
                Box(
                    Modifier.size(44.dp).shadow(5.dp, RoundedCornerShape(16.dp))
                        .clip(RoundedCornerShape(16.dp)).background(cardSurface)
                        .clickable(onClick = onToggleTheme)
                        .semantics { contentDescription = if (dark) "Switch to light theme" else "Switch to dark theme" },
                    contentAlignment = Alignment.Center
                ) {
                    Image(
                        painter = painterResource(if (dark) R.drawable.ic_sun else R.drawable.ic_moon),
                        contentDescription = null, modifier = Modifier.size(21.dp)
                    )
                }
            }

            Spacer(Modifier.height(12.dp))
            Image(
                painter = painterResource(R.drawable.ill_hospital_login),
                contentDescription = "Illustration of a modern hospital building with a medical cross and landscaped trees",
                modifier = Modifier.fillMaxWidth().heightIn(max = 174.dp).aspectRatio(560f / 300f)
            )
            Spacer(Modifier.height(10.dp))

            Text(
                text = "Your care,",
                color = primaryText, fontSize = 32.sp, lineHeight = 37.sp,
                fontWeight = FontWeight.ExtraBold, textAlign = TextAlign.Center,
                fontFamily = FontFamily.SansSerif
            )
            Row(horizontalArrangement = Arrangement.Center) {
                Text("all in ", color = HospitalTeal, fontSize = 32.sp, lineHeight = 37.sp, fontWeight = FontWeight.ExtraBold)
                Text("one place", color = primaryText, fontSize = 32.sp, lineHeight = 37.sp, fontWeight = FontWeight.ExtraBold)
            }
            Spacer(Modifier.height(12.dp))
            Text(
                "Sign in to view your health records and\nmanage your appointments.",
                color = secondaryText, fontSize = 15.sp, lineHeight = 22.sp,
                textAlign = TextAlign.Center, fontWeight = FontWeight.Normal
            )
            Spacer(Modifier.height(22.dp))

            Card(
                modifier = Modifier.fillMaxWidth().shadow(10.dp, RoundedCornerShape(28.dp)),
                shape = RoundedCornerShape(28.dp),
                colors = CardDefaults.cardColors(containerColor = cardSurface),
                border = androidx.compose.foundation.BorderStroke(1.dp, if (dark) Color(0xFF294452) else Color(0xFFF0F4F5))
            ) {
                Column(Modifier.fillMaxWidth().padding(horizontal = 22.dp, vertical = 24.dp)) {
                    Text(
                        if (otpRequested) "Enter verification code" else "Mobile number",
                        color = primaryText, fontSize = 18.sp, fontWeight = FontWeight.SemiBold
                    )
                    Spacer(Modifier.height(14.dp))
                    var focused by remember { mutableStateOf(false) }
                    Row(
                        modifier = Modifier.fillMaxWidth().height(64.dp)
                            .clip(RoundedCornerShape(20.dp))
                            .background(fieldSurface)
                            .border(
                                width = if (focused) 2.dp else 1.5.dp,
                                brush = Brush.horizontalGradient(
                                    listOf(if (focused) HospitalTeal else Color(0xFFB9E3DE), if (focused) Color(0xFF007F78) else Color(0xFFD8EFEC))
                                ),
                                shape = RoundedCornerShape(20.dp)
                            ) .padding(horizontal = 12.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        if (!otpRequested) {
                            Image(painterResource(R.drawable.ic_phone), contentDescription = "Phone", Modifier.size(22.dp))
                            Spacer(Modifier.width(8.dp))
                            Text("+91", color = primaryText, fontSize = 18.sp, fontWeight = FontWeight.SemiBold)
                            Spacer(Modifier.width(10.dp))
                            Box(Modifier.width(1.dp).height(32.dp).background(Color(0xFFAAB8C3)))
                            Spacer(Modifier.width(10.dp))
                        }
                        BasicTextField(
                            value = if (otpRequested) otp else mobile,
                            onValueChange = if (otpRequested) onOtpChange else onMobileChange,
                            modifier = Modifier.weight(1f).fillMaxHeight()
                                .onFocusChanged { focused = it.isFocused }
                                .semantics { contentDescription = if (otpRequested) "Six digit one-time password" else "Ten digit Indian mobile number" },
                            singleLine = true,
                            keyboardOptions = KeyboardOptions(keyboardType = if (otpRequested) KeyboardType.Number else KeyboardType.Phone),
                            textStyle = androidx.compose.ui.text.TextStyle(color = primaryText, fontSize = 16.sp, fontFamily = FontFamily.SansSerif),
                            cursorBrush = SolidColor(HospitalTeal),
                            decorationBox = { inner ->
                                Box(Modifier.fillMaxSize(), contentAlignment = Alignment.CenterStart) {
                                    if ((if (otpRequested) otp else mobile).isEmpty()) {
                                        Text(if (otpRequested) "Enter 6-digit OTP" else "Enter mobile number", color = secondaryText, fontSize = 14.sp, maxLines = 1, softWrap = false)
                                    }
                                    inner()
                                }
                            },
                            enabled = !busy
                        )
                    }
                    if (message != null) {
                        Spacer(Modifier.height(8.dp))
                        Text(message, color = if (message.contains("123456")) secondaryText else Color(0xFFD45D5D), fontSize = 12.sp)
                    }
                    Spacer(Modifier.height(16.dp))
                    val enabled = !busy && if (otpRequested) otp.length == 6 else valid
                    Box(
                        Modifier.fillMaxWidth().height(60.dp)
                            .clip(RoundedCornerShape(20.dp))
                            .background(
                                if (enabled) Brush.horizontalGradient(listOf(Color(0xFF08B4A4), Color(0xFF007F78)))
                                else Brush.horizontalGradient(listOf(Color(0xFFE3E3E3), Color(0xFFE3E3E3)))
                            )
                            .then(if (enabled) Modifier.clickable { if (otpRequested) onVerifyOtp() else onRequestOtp() } else Modifier)
                            .semantics { contentDescription = if (otpRequested) "Verify OTP" else "Continue with mobile" },
                        contentAlignment = Alignment.Center
                    ) {
                        if (busy) CircularProgressIndicator(Modifier.size(22.dp), color = if (enabled) Color.White else HospitalSlate, strokeWidth = 2.dp)
                        else Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.Center) {
                            Text(
                                if (otpRequested) "Verify OTP" else "Continue with mobile",
                                color = if (enabled) Color.White else Color(0xFF9A9A9A),
                                fontSize = 17.sp, fontWeight = FontWeight.Bold
                            )
                            Spacer(Modifier.width(14.dp))
                            Text("→", color = if (enabled) Color.White else Color(0xFF9A9A9A), fontSize = 25.sp, fontWeight = FontWeight.Medium)
                        }
                    }

                    Spacer(Modifier.height(30.dp))
                    Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
                        Box(Modifier.weight(1f).height(1.dp).background(HospitalBorder))
                        Text("  Quick & secure access  ", color = secondaryText, fontSize = 13.sp, fontWeight = FontWeight.SemiBold)
                        Box(Modifier.weight(1f).height(1.dp).background(HospitalBorder))
                    }
                    Spacer(Modifier.height(22.dp))
                    Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                        BenefitItem(R.drawable.ic_calendar_check, "Book", "Appointments", primaryText)
                        BenefitItem(R.drawable.ic_medical_folder, "View", "Records", primaryText)
                        BenefitItem(R.drawable.ic_shield_lock, "Your Data", "is Secure", primaryText)
                    }
                }
            }

            Spacer(Modifier.height(18.dp))
            Row(
                modifier = Modifier.fillMaxWidth().padding(bottom = 12.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.Center
            ) {
                Image(painterResource(R.drawable.ic_shield_check), contentDescription = null, Modifier.size(18.dp))
                Spacer(Modifier.width(9.dp))
                Text("Your records stay private and secure.", color = secondaryText, fontSize = 12.sp, fontWeight = FontWeight.Medium)
            }
            }
        }
    }
}

@Composable
private fun BenefitItem(icon: Int, first: String, second: String, textColor: Color) {
    Column(
        modifier = Modifier.width(92.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Box(
            Modifier.size(62.dp).clip(RoundedCornerShape(20.dp)).background(HospitalAqua),
            contentAlignment = Alignment.Center
        ) {
            Image(painterResource(icon), contentDescription = null, Modifier.size(30.dp))
        }
        Spacer(Modifier.height(8.dp))
        Text(first, color = textColor, fontSize = 13.sp, fontWeight = FontWeight.Medium, textAlign = TextAlign.Center, maxLines = 1)
        Text(second, color = textColor, fontSize = 12.sp, fontWeight = FontWeight.Medium, textAlign = TextAlign.Center, maxLines = 1)
    }
}
