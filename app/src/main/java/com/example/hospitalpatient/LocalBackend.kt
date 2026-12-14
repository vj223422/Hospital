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
data class Doctor(
    val id: Int,
    val name: String,
    val specialty: String,
    val availability: String,
    val qualifications: String = "",
    val experienceYears: Int? = null,
    val biography: String = "",
    val patientsTreated: Int? = null,
    val rating: Double? = null,
    val reviewCount: Int? = null,
    val consultationFee: Int? = null,
    val consultationDuration: Int? = null,
    val availableDates: List<String> = emptyList(),
    val availableTimes: List<String> = emptyList()
)
data class Appointment(val id: Int, val doctorName: String, val specialty: String, val startsAt: String, val status: String, val queueNumber: Int?)
data class MedicalRecord(val id: Int, val title: String, val type: String, val details: String, val recordedAt: String)
data class HomeData(val doctors: List<Doctor>, val appointments: List<Appointment>, val records: List<MedicalRecord>)

/**
 * Device-local demo backend. All seeded doctor profile and schedule values are illustrative
 * sample data and must be replaced by verified hospital data before production use.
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
        db.rawQuery(
            """SELECT id, full_name, specialty, availability, qualifications, experience_years,
               biography, patients_treated, rating, review_count, consultation_fee,
               consultation_duration, available_dates, available_times
               FROM doctors ORDER BY full_name""", null
        ).use { c ->
            while (c.moveToNext()) doctors += Doctor(
                id = c.getInt(0),
                name = c.getString(1),
                specialty = c.getString(2),
                availability = c.getString(3) ?: "",
                qualifications = c.getString(4) ?: "",
                experienceYears = if (c.isNull(5)) null else c.getInt(5),
                biography = c.getString(6) ?: "",
                patientsTreated = if (c.isNull(7)) null else c.getInt(7),
                rating = if (c.isNull(8)) null else c.getDouble(8),
                reviewCount = if (c.isNull(9)) null else c.getInt(9),
                consultationFee = if (c.isNull(10)) null else c.getInt(10),
                consultationDuration = if (c.isNull(11)) null else c.getInt(11),
                availableDates = (c.getString(12) ?: "").split("|").filter(String::isNotBlank),
                availableTimes = (c.getString(13) ?: "").split("|").filter(String::isNotBlank)
            )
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
    SQLiteOpenHelper(context, "hospital_local.db", null, 2) {

    override fun onCreate(db: SQLiteDatabase) {
        db.execSQL("""CREATE TABLE patients (
            id INTEGER PRIMARY KEY, mobile TEXT NOT NULL UNIQUE, full_name TEXT NOT NULL
        )""")
        db.execSQL("""CREATE TABLE doctors (
            id INTEGER PRIMARY KEY,
            full_name TEXT NOT NULL,
            specialty TEXT NOT NULL,
            availability TEXT NOT NULL DEFAULT 'Available for appointments',
            qualifications TEXT NOT NULL DEFAULT '',
            experience_years INTEGER,
            biography TEXT NOT NULL DEFAULT '',
            patients_treated INTEGER,
            rating REAL,
            review_count INTEGER,
            consultation_fee INTEGER,
            consultation_duration INTEGER,
            available_dates TEXT NOT NULL DEFAULT '',
            available_times TEXT NOT NULL DEFAULT ''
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
        insertDemoDoctors(db)
        db.execSQL("""INSERT INTO medical_records(patient_id, record_type, title, details, recorded_at)
            VALUES (1, 'visit', 'Welcome to your patient records', 'This is sample data stored locally on this device.', datetime('now'))""")
    }

    private fun insertDemoDoctors(db: SQLiteDatabase) {
        db.execSQL("""INSERT INTO doctors(
            id, full_name, specialty, availability, qualifications, experience_years,
            biography, patients_treated, rating, review_count, consultation_fee,
            consultation_duration, available_dates, available_times
        ) VALUES (
            1, 'Dr. Ananya Rao', 'General Medicine', 'Available for appointments',
            'MBBS, MD (General Medicine)', 8,
            'Dr. Ananya Rao focuses on preventive care, diagnosis and long-term management of common medical conditions. She takes a patient-first approach and explains treatment plans clearly.',
            2500, 4.8, 320, 600, 30,
            'Tue, 15 Dec|Wed, 16 Dec|Thu, 17 Dec',
            '09:00 AM|09:30 AM|10:30 AM|11:00 AM|02:00 PM|03:30 PM'
        )""")
        db.execSQL("""INSERT INTO doctors(
            id, full_name, specialty, availability, qualifications, experience_years,
            biography, patients_treated, rating, review_count, consultation_fee,
            consultation_duration, available_dates, available_times
        ) VALUES (
            2, 'Dr. Arjun Kumar', 'Cardiology', 'Available for appointments',
            'MBBS, MD, DM (Cardiology)', 12,
            'Dr. Arjun Kumar specializes in cardiovascular assessment and ongoing heart-health care. His clinical interests include preventive cardiology, blood-pressure management and patient education.',
            4100, 4.9, 286, 900, 40,
            'Tue, 15 Dec|Thu, 17 Dec|Fri, 18 Dec',
            '10:00 AM|10:40 AM|11:20 AM|01:30 PM|02:10 PM|04:00 PM'
        )""")
    }

    override fun onUpgrade(db: SQLiteDatabase, oldVersion: Int, newVersion: Int) {
        if (oldVersion < 2) {
            db.execSQL("ALTER TABLE doctors ADD COLUMN availability TEXT NOT NULL DEFAULT 'Available for appointments'")
            db.execSQL("ALTER TABLE doctors ADD COLUMN qualifications TEXT NOT NULL DEFAULT ''")
            db.execSQL("ALTER TABLE doctors ADD COLUMN experience_years INTEGER")
            db.execSQL("ALTER TABLE doctors ADD COLUMN biography TEXT NOT NULL DEFAULT ''")
            db.execSQL("ALTER TABLE doctors ADD COLUMN patients_treated INTEGER")
            db.execSQL("ALTER TABLE doctors ADD COLUMN rating REAL")
            db.execSQL("ALTER TABLE doctors ADD COLUMN review_count INTEGER")
            db.execSQL("ALTER TABLE doctors ADD COLUMN consultation_fee INTEGER")
            db.execSQL("ALTER TABLE doctors ADD COLUMN consultation_duration INTEGER")
            db.execSQL("ALTER TABLE doctors ADD COLUMN available_dates TEXT NOT NULL DEFAULT ''")
            db.execSQL("ALTER TABLE doctors ADD COLUMN available_times TEXT NOT NULL DEFAULT ''")
            insertDemoDoctorsProfilesForUpgrade(db)
        }
    }

    private fun insertDemoDoctorsProfilesForUpgrade(db: SQLiteDatabase) {
        db.execSQL("""UPDATE doctors SET
            availability='Available for appointments',
            qualifications='MBBS, MD (General Medicine)', experience_years=8,
            biography='Dr. Ananya Rao focuses on preventive care, diagnosis and long-term management of common medical conditions. She takes a patient-first approach and explains treatment plans clearly.',
            patients_treated=2500, rating=4.8, review_count=320, consultation_fee=600,
            consultation_duration=30,
            available_dates='Tue, 15 Dec|Wed, 16 Dec|Thu, 17 Dec',
            available_times='09:00 AM|09:30 AM|10:30 AM|11:00 AM|02:00 PM|03:30 PM'
            WHERE id=1""")
        db.execSQL("""UPDATE doctors SET
            availability='Available for appointments',
            qualifications='MBBS, MD, DM (Cardiology)', experience_years=12,
            biography='Dr. Arjun Kumar specializes in cardiovascular assessment and ongoing heart-health care. His clinical interests include preventive cardiology, blood-pressure management and patient education.',
            patients_treated=4100, rating=4.9, review_count=286, consultation_fee=900,
            consultation_duration=40,
            available_dates='Tue, 15 Dec|Thu, 17 Dec|Fri, 18 Dec',
            available_times='10:00 AM|10:40 AM|11:20 AM|01:30 PM|02:10 PM|04:00 PM'
            WHERE id=2""")
    }
}
