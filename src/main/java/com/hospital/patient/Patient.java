package com.hospital.patient;

/** 数据库中的患者档案。同名患者以 id 区分。 */
public record Patient(int id, String name, int age) {
}
