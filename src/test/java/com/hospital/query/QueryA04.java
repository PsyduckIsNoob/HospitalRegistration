package com.hospital.query;

import com.hospital.common.DemoDatabase;
import com.hospital.registration.Registration;
import java.sql.Connection;
import java.sql.SQLException;
import java.util.List;
import static com.hospital.common.DemoDatabase.check;

public final class QueryA04 {
    public static void main(String[] args) throws Exception {
        try (var connection = DemoDatabase.open()) {
            verify(connection);
        }
    }

    static void verify(Connection connection) throws SQLException {
        var service = new RegistrationQueryService(connection);
        var day = DemoDatabase.sampleStart(connection);
        var first = new RegistrationView(1, "林小禾", "内科", "沈知行", day, Registration.ACTIVE);
        var second = new RegistrationView(2, "林小禾", "内科", "沈知行", day, Registration.CANCELLED);
        var third = new RegistrationView(3, "林小禾", "外科", "苏晴", day.plusDays(2), Registration.ACTIVE);

        checkRows("全部", service.search(null, null), third, second, first);
        checkRows("空白状态", service.search(null, "  "), third, second, first);
        checkRows("仅日期 " + day, service.search(day, null), second, first);
        checkRows("仅有效", service.search(null, Registration.ACTIVE), third, first);
        checkRows("当日已取消", service.search(day, Registration.CANCELLED), second);
        checkRows("次日", service.search(day.plusDays(1), null));

        try {
            service.search(null, "UNKNOWN");
            throw new AssertionError("应拒绝未知挂号状态");
        } catch (IllegalArgumentException expected) {
            System.out.println("A04 查询通过，已拒绝未知状态");
        }
    }

    private static void checkRows(String label, List<RegistrationView> actual, RegistrationView... expected) {
        check(actual.equals(List.of(expected)), label + "的关联字段或顺序错误，实际为 " + actual);
        System.out.println(label + "，挂号 ID " + actual.stream().map(RegistrationView::id).toList());
    }
}
