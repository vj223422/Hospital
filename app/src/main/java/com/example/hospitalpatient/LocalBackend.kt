package com.example.hospitalpatient

import android.content.Context
import android.database.sqlite.SQLiteDatabase
import android.database.sqlite.SQLiteOpenHelper
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.util.UUID

private const val DEMO_MOBILE = "9876543210"
private const val DEMO_OTP = "123456"

data class Session(val token: String, val patientName: String)
data class Doctor(val id: Int, val name: String, val specialty: String, val availability: String)
data class Appointment(val id: Int, val doctorName: String, val specialty: String, val startsAt: String, val status: String, val queueNumber: Int?)
data class MedicalRecord(val id: Int, val title: String, val type: String, val details: String, val recordedAt: String)
data class HomeData(val doctors: List<Doctor>, val appointments: List<Appointment>, val records: List<MedicalRecord>)

/**
 * Device-local backend. This replaces network calls with an Android SQLite database.
 * It intentionally keeps data on this device; it does not synchronize with other devices.
 */
object ApiClient {
    private lateinit var database: HospitalDatabase
    private var pendingMobile: String? = null
    private val sessions = mutableSetOf<String>()

    fun initialize(context: Context) {
        if (!::database.isInitialized) database = HospitalDatabase(context.applicationContext)
    }

    suspend fun requestOtp(mobile: String) = withContext(Dispatchers.IO) {
        require(mobile == DEMO_MOBILE) { "This demo build is enabled for mobile number $DEMO_MOBILE." }
        pendingMobile = mobile
    }

    suspend fun verifyOtp(mobile: String, otp: String): Session = withContext(Dispatchers.IO) {
        require(mobile == DEMO_MOBILE && pendingMobile == mobile) { "Please request an OTP first." }
        require(otp == DEMO_OTP) { "Invalid OTP. Use the demo OTP 123456." }
        pendingMobile = null
        val token = UUID.randomUUID().toString()
        sessions.add(token)
        Session(token, "Demo Patient")
    }

    suspend fun home(token: String): HomeData = withContext(Dispatchers.IO) {
        require(runCatching { UUID.fromString(token) }.isSuccess) { "Local session expired. Please sign in again." }
        val db = database.readableDatabase
        val doctors = mutableListOf<Doctor>()
        db.rawQuery("SELECT id, full_name, specialty FROM doctors ORDER BY full_name", null).use { c ->
            while (c.moveToNext()) doctors += Doctor(c.getInt(0), c.getString(1), c.getString(2), "Available for appointments")
        }
        val appointments = mutableListOf<Appointment>()
        db.rawQuery(
            """SELECT a.id, d.full_name, d.specialty, a.starts_at, a.status, a.queue_number
               FROM appointments a JOIN doctors d ON d.id = a.doctor_id
               WHERE a.patient_id = 1 ORDER BY a.starts_at""", null
        ).use { c ->
            while (c.moveToNext()) appointments += Appointment(
                c.getInt(0), c.getString(1), c.getString(2), c.getString(3), c.getString(4),
                if (c.isNull(5)) null else c.getInt(5)
            )
        }
        val records = mutableListOf<MedicalRecord>()
        db.rawQuery(
            "SELECT id, title, record_type, details, recorded_at FROM medical_records WHERE patient_id = 1 ORDER BY recorded_at DESC",
            null
        ).use { c ->
            while (c.moveToNext()) records += MedicalRecord(c.getInt(0), c.getString(1), c.getString(2), c.getString(3), c.getString(4))
        }
        HomeData(doctors, appointments, records)
    }

    fun logout(token: String?) {
        if (token != null) sessions.remove(token)
    }
}

private class HospitalDatabase(context: Context) :
    SQLiteOpenHelper(context, "hospital_local.db", null, 1) {

    override fun onCreate(db: SQLiteDatabase) {
        db.execSQL("""CREATE TABLE patients (
            id INTEGER PRIMARY KEY, mobile TEXT NOT NULL UNIQUE, full_name TEXT NOT NULL
        )""")
        db.execSQL("""CREATE TABLE doctors (
            id INTEGER PRIMARY KEY, full_name TEXT NOT NULL, specialty TEXT NOT NULL
        )""")
        db.execSQL("""CREATE TABLE appointments (
            id INTEGER PRIMARY KEY AUTOINCREMENT, patient_id INTEGER NOT NULL,
            doctor_id INTEGER NOT NULL, starts_at TEXT NOT NULL, status TEXT NOT NULL DEFAULT 'booked',
            queue_number INTEGER, reason TEXT NOT NULL DEFAULT ''
        )""")
        db.execSQL("""CREATE TABLE medical_records (
            id INTEGER PRIMARY KEY AUTOINCREMENT, patient_id INTEGER NOT NULL,
            record_type TEXT NOT NULL, title TEXT NOT NULL, details TEXT NOT NULL DEFAULT '',
            recorded_at TEXT NOT NULL
        )""")
        db.execSQL("INSERT INTO patients(id, mobile, full_name) VALUES (1, '$DEMO_MOBILE', 'Demo Patient')")
        db.execSQL("INSERT INTO doctors(id, full_name, specialty) VALUES (1, 'Dr. Ananya Rao', 'General Medicine')")
        db.execSQL("INSERT INTO doctors(id, full_name, specialty) VALUES (2, 'Dr. Arjun Kumar', 'Cardiology')")
        db.execSQL("""INSERT INTO medical_records(patient_id, record_type, title, details, recorded_at)
            VALUES (1, 'visit', 'Welcome to your patient records', 'This is sample data stored locally on this device.', datetime('now'))""")
    }

    override fun onUpgrade(db: SQLiteDatabase, oldVersion: Int, newVersion: Int) {
        // Future schema migrations will be added here. Existing user data is preserved.
    }
}
