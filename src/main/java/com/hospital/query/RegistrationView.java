package com.hospital.query;

import java.time.LocalDate;

/** Q01 列表一行，id 为挂号 ID。 */
public record RegistrationView(int id, String patientName, String department,
                               String doctorName, LocalDate visitDate, String status) {
}
