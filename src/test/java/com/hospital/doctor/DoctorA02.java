package com.hospital.doctor;

import com.hospital.common.DemoDatabase;
import static com.hospital.common.DemoDatabase.check;

public final class DoctorA02 {
    public static void main(String[] args) throws Exception {
        try (var connection = DemoDatabase.open()) {
            connection.setAutoCommit(false);
            try {
                var service = new DoctorService(connection);
                var doctor = service.add("许一", "内科");
                service.update(doctor.id(), "许二", "外科");
                check(service.getDepartments().contains("外科"), "科室列表缺少外科");
                check(service.findByDepartment("外科").contains(new Doctor(doctor.id(), "许二", "外科")),
                        "医生修改后筛选错误");
                check(service.search("许二").stream().anyMatch(d -> d.id() == doctor.id()), "按姓名查询错误");
                for (String[] input : new String[][]{{"", "内科"}, {"许三", " "}}) {
                    try {
                        service.add(input[0], input[1]);
                        throw new AssertionError("应拒绝空姓名或科室");
                    } catch (IllegalArgumentException expected) {
                        System.out.println(expected.getMessage());
                    }
                }
                System.out.println("A02 基础检查通过");
            } finally {
                connection.rollback();
            }
        }
    }
}
