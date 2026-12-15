-- M3 / R01、R02。先创建 patient 和 doctor。
CREATE TABLE IF NOT EXISTS registration (
    id INT NOT NULL AUTO_INCREMENT,
    patient_id INT NOT NULL,
    doctor_id INT NOT NULL,
    visit_date DATE NOT NULL,
    status ENUM('ACTIVE', 'CANCELLED') CHARACTER SET ascii COLLATE ascii_bin NOT NULL,
    PRIMARY KEY (id),
    CONSTRAINT uq_registration UNIQUE (patient_id, doctor_id, visit_date),
    CONSTRAINT fk_registration_patient FOREIGN KEY (patient_id) REFERENCES patient(id) ON DELETE RESTRICT,
    CONSTRAINT fk_registration_doctor FOREIGN KEY (doctor_id) REFERENCES doctor(id) ON DELETE RESTRICT,
    CONSTRAINT chk_registration_status CHECK (status IN ('ACTIVE', 'CANCELLED')),
    INDEX idx_registration_visit (visit_date, id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;
