package com.hospital.query;

import com.hospital.common.DemoDatabase;
import java.util.List;
import static com.hospital.common.DemoDatabase.check;

public final class StatisticsA07 {
    public static void main(String[] args) throws Exception {
        try (var connection = DemoDatabase.open()) {
            var day = DemoDatabase.sampleStart(connection);
            var rows = new RegistrationQueryService(connection).statistics(day, day.plusDays(2));
            check(rows.equals(List.of(new DailyStatistics(day, 1, 1),
                    new DailyStatistics(day.plusDays(1), 0, 0),
                    new DailyStatistics(day.plusDays(2), 1, 0),
                    new DailyStatistics(null, 2, 1))), "A07 日期、补零或合计不正确");
            System.out.println("A07 统计检查通过，CSV 和界面需单独验证");
        }
    }
}
