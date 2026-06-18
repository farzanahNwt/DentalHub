INSERT INTO patients (full_name, email, phone_number, password)
VALUES ('Aina Balqis', 'aina@gmail.com', '0123335631', '12345');

INSERT INTO patients (full_name, email, phone_number, password)
VALUES ('Farah Inara Mustakim', 'farah.inara@gmail.com', '0123456789', 'farah123');

INSERT INTO patients (full_name, email, phone_number, password)
VALUES ('Sofeya Shera Ahmad', 'sofeya.shera@gmail.com', '0112345678', 'sofeya123');

INSERT INTO patients (full_name, email, phone_number, password)
VALUES ('Aina Balqis Rahman', 'aina.balqis@gmail.com', '0134567890', 'aina123');

INSERT INTO patients (full_name, email, phone_number, password)
VALUES ('Muhammad Danish Hakim', 'danish.hakim@gmail.com', '0145678901', 'danish123');

INSERT INTO patients (full_name, email, phone_number, password)
VALUES ('Tan Wei Jian', 'weijian.tan@gmail.com', '0156789012', 'wei123');

INSERT INTO patients (full_name, email, phone_number, password)
VALUES ('Lim Jia Hui', 'jiahui.lim@gmail.com', '0167890123', 'jia123');

INSERT INTO patients (full_name, email, phone_number, password)
VALUES ('Lee Wen Xi', 'wenxi.lee@gmail.com', '0178901234', 'wen123');

INSERT INTO patients (full_name, email, phone_number, password)
VALUES ('Arjun Kumar', 'arjun.kumar@gmail.com', '0189012345', 'arjun1123');

INSERT INTO patients (full_name, email, phone_number, password)
VALUES ('Priya Nair', 'priya.nair@gmail.com', '0190123456', 'priya123');

INSERT INTO patients (full_name, email, phone_number, password)
VALUES ('Suresh Raj', 'suresh.raj@gmail.com', '0101234567', 'suresh123');


INSERT INTO dentists (
    first_name, last_name, email, password, phone,
    specialization, working_hours
) VALUES (
             'John', 'Smith', 'john.smith@dentalhub.com',
             'password123', '0123456789',
             'Orthodontics', 'Mon-Fri 09:00-17:00'
         );

INSERT INTO dentists (
    first_name, last_name, email, password, phone,
    specialization, working_hours) VALUES (
                                              'Sarah', 'Lee', 'sarah.lee@dentalhub.com',
                                              'password123', '0134567890',
                                              'Pediatric Dentistry', 'Mon-Fri 08:00-16:00'
                                          );

INSERT INTO dentists (
    first_name, last_name, email, password, phone,
    specialization, working_hours
) VALUES (
             'Michael', 'Tan', 'michael.tan@dentalhub.com',
             'password123', '0145678901',
             'Endodontics', 'Mon-Sat 10:00-18:00'
         );

INSERT INTO dentists (
    first_name, last_name, email, password, phone,
    specialization, working_hours
) VALUES (
             'Emily', 'Wong', 'emily.wong@dentalhub.com',
             'password123', '0156789012',
             'Oral Surgery', 'Tue-Sat 09:00-17:00'
         );

INSERT INTO dentists (
    first_name, last_name, email, password, phone,
    specialization, working_hours
) VALUES (
             'David', 'Lim', 'david.lim@dentalhub.com',
             'password123', '0167890123',
             'General Dentistry', 'Mon-Fri 09:00-18:00'
         );


INSERT INTO admins (
    first_name, last_name, email, password,
    phone, role
) VALUES (
             'Farzanah', 'Rizal', 'farzanah.admin@dentalhub.com',
             'admin123', '0171111111',
             'SUPER_ADMIN'
         );

INSERT INTO admins (
    first_name, last_name, email, password,
    phone, role
) VALUES (
             'Aisyah', 'Hassan', 'aisyah.admin@dentalhub.com',
             'admin123', '0172222222',
             'ADMIN'
         );

INSERT INTO admins (
    first_name, last_name, email, password,
    phone, role
) VALUES (
             'Ahmad', 'Faiz', 'faiz.admin@dentalhub.com',
             'admin123', '0173333333',
             'ADMIN'
         );

INSERT INTO admins (
    first_name, last_name, email, password,
    phone, role
) VALUES (
             'Nurul', 'Syafiqah', 'nurul.admin@dentalhub.com',
             'admin123', '0174444444',
             'RECEPTIONIST'
         );

INSERT INTO admins (
    first_name, last_name, email, password,
    phone, role
) VALUES (
             'Daniel', 'Khoo', 'daniel.admin@dentalhub.com',
             'admin123', '0175555555',
             'RECEPTIONIST'
         );


INSERT INTO appointments (patient_id, dentist_id, appointment_date, appointment_time, treatment_type, status, notes)
VALUES (1, 1, TO_DATE('2026-06-15', 'YYYY-MM-DD'), '10:00 AM', 'SCALING', 'PENDING', 'Routine cleaning');

INSERT INTO appointments (patient_id, dentist_id, appointment_date, appointment_time, treatment_type, status, notes)
VALUES (1, 1, TO_DATE('2026-05-10', 'YYYY-MM-DD'), '02:00 PM', 'CHECKUP', 'COMPLETED', 'No issues found');

SELECT * FROM appointments;