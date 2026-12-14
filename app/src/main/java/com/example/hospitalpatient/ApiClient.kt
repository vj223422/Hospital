package com.example.hospitalpatient

import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import org.json.JSONArray
import org.json.JSONObject
import java.net.HttpURLConnection
import java.net.URL

data class Session(val token: String, val patientName: String)
data class Doctor(val id: Int, val name: String, val specialty: String, val availability: String)
data class Appointment(val id: Int, val doctorName: String, val specialty: String, val startsAt: String, val status: String, val queueNumber: Int?)
data class MedicalRecord(val id: Int, val title: String, val type: String, val details: String, val recordedAt: String)
data class HomeData(val doctors: List<Doctor>, val appointments: List<Appointment>, val records: List<MedicalRecord>)

object ApiClient {
    private val baseUrl: String = BuildConfig.API_BASE_URL.trimEnd('/') + "/"

    private suspend fun request(path: String, method: String = "GET", body: JSONObject? = null, token: String? = null): String =
        withContext(Dispatchers.IO) {
            val connection = (URL(baseUrl + path.trimStart('/')).openConnection() as HttpURLConnection)
            try {
                connection.requestMethod = method
                connection.connectTimeout = 15000
                connection.readTimeout = 15000
                connection.setRequestProperty("Accept", "application/json")
                if (body != null) {
                    connection.doOutput = true
                    connection.setRequestProperty("Content-Type", "application/json; charset=utf-8")
                }
                if (!token.isNullOrBlank()) connection.setRequestProperty("Authorization", "Bearer $token")
                if (body != null) connection.outputStream.use { it.write(body.toString().toByteArray(Charsets.UTF_8)) }
                val code = connection.responseCode
                val stream = if (code in 200..299) connection.inputStream else connection.errorStream
                val response = stream?.bufferedReader()?.use { it.readText() }.orEmpty()
                if (code !in 200..299) {
                    val detail = runCatching { JSONObject(response).optString("detail") }.getOrNull()
                    throw IllegalStateException(detail?.takeIf { it.isNotBlank() } ?: "Server error ($code).")
                }
                response
            } finally {
                connection.disconnect()
            }
        }

    suspend fun requestOtp(mobile: String) {
        request("api/v1/auth/request-otp", "POST", JSONObject().put("mobile", mobile))
    }

    suspend fun verifyOtp(mobile: String, otp: String): Session {
        val response = JSONObject(request("api/v1/auth/verify-otp", "POST", JSONObject().put("mobile", mobile).put("code", otp)))
        return Session(response.getString("access_token"), response.getJSONObject("patient").optString("full_name", "Patient"))
    }

    suspend fun home(token: String): HomeData {
        val doctorJson = JSONArray(request("api/v1/doctors", token = token))
        val appointmentJson = JSONArray(request("api/v1/appointments", token = token))
        val recordJson = JSONArray(request("api/v1/patient/records", token = token))
        val doctors = (0 until doctorJson.length()).map { i ->
            val item = doctorJson.getJSONObject(i)
            Doctor(item.getInt("id"), item.optString("full_name"), item.optString("specialty"), item.optString("availability"))
        }
        val appointments = (0 until appointmentJson.length()).map { i ->
            val item = appointmentJson.getJSONObject(i)
            Appointment(item.getInt("id"), item.optString("doctor_name"), item.optString("specialty"), item.optString("starts_at"), item.optString("status"), if (item.isNull("queue_number")) null else item.optInt("queue_number"))
        }
        val records = (0 until recordJson.length()).map { i ->
            val item = recordJson.getJSONObject(i)
            MedicalRecord(item.getInt("id"), item.optString("title"), item.optString("record_type"), item.optString("details"), item.optString("recorded_at"))
        }
        return HomeData(doctors, appointments, records)
    }
}
