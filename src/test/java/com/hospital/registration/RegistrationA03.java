package com.hospital.registration;

import com.hospital.common.DemoDatabase;
import java.time.LocalDate;
import static com.hospital.common.DemoDatabase.check;

public final class RegistrationA03 {
    public static void main(String[] args) throws Exception {
        try (var connection = DemoDatabase.open()) {
            connection.setAutoCommit(false);
            try {
                var service = new RegistrationService(connection);
                LocalDate today = LocalDate.now();
                var first = service.register(3, 1, today);
                check(Registration.ACTIVE.equals(first.status()), "首次挂号应有效");
                try {
                    service.register(3, 1, today);
                    throw new AssertionError("应拒绝重复挂号");
                } catch (IllegalStateException expected) {
                    System.out.println(expected.getMessage());
                }
                service.cancel(first.id());
                try {
                    service.cancel(first.id());
                    throw new AssertionError("应拒绝重复取消");
                } catch (IllegalStateException expected) {
                    System.out.println(expected.getMessage());
                }
                var restored = service.register(3, 1, today);
                check(first.equals(restored), "恢复后应保留原 ID 及有效状态");
                try {
                    service.register(3, 1, today.minusDays(1));
                    throw new AssertionError("应拒绝过去日期");
                } catch (IllegalArgumentException expected) {
                    System.out.println(expected.getMessage());
                }
                System.out.println("A03 基础检查通过");
            } finally {
                connection.rollback();
            }
        }
    }
}
