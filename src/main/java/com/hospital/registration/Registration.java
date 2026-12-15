package com.hospital.registration;

import java.time.LocalDate;

/** 跨模块共享的状态值与 MySQL 一致。 */
public record Registration(int id, int patientId, int doctorId, LocalDate visitDate, String status) {
    public static final String ACTIVE = "ACTIVE";
    public static final String CANCELLED = "CANCELLED";
}
