from app import connect_db, initialize_database, normalize_mobile


def main() -> None:
    mobile = normalize_mobile(input("Demo patient mobile number: "))
    name = input("Demo patient full name: ").strip() or "Demo Patient"
    initialize_database()
    with connect_db() as db:
        db.execute(
            "INSERT INTO patients(mobile, full_name) VALUES (?, ?) "
            "ON CONFLICT(mobile) DO UPDATE SET full_name=excluded.full_name",
            (mobile, name),
        )
        db.execute(
            "INSERT INTO doctors(full_name, specialty) "
            "SELECT ?, ? WHERE NOT EXISTS (SELECT 1 FROM doctors WHERE full_name = ?)",
            ("Dr. Ananya Rao", "General Medicine", "Dr. Ananya Rao"),
        )
        patient = db.execute("SELECT id FROM patients WHERE mobile = ?", (mobile,)).fetchone()
        if not db.execute("SELECT 1 FROM medical_records WHERE patient_id = ?", (patient["id"],)).fetchone():
            db.execute(
                "INSERT INTO medical_records(patient_id, record_type, title, details, recorded_at) "
                "VALUES (?, ?, ?, ?, datetime('now'))",
                (patient["id"], "visit", "Demo consultation", "Sample record for development only."),
            )
    print("Demo patient, doctor, and sample record are ready.")


if __name__ == "__main__":
    main()
