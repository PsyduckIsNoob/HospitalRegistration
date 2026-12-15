-- M1 / P01。由 M5 在选定业务库后执行，须先于 registration 建表。
CREATE TABLE IF NOT EXISTS patient (
    id INT NOT NULL AUTO_INCREMENT,
    name VARCHAR(30) NOT NULL,
    age INT NOT NULL,
    PRIMARY KEY (id),
    CONSTRAINT chk_patient_name CHECK (CHAR_LENGTH(TRIM(name)) BETWEEN 1 AND 30),
    CONSTRAINT chk_patient_age CHECK (age BETWEEN 0 AND 150)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;
