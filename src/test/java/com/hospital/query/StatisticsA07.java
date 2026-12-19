package com.hospital.query;

import com.hospital.common.DemoDatabase;
import java.sql.Connection;
import java.sql.SQLException;
import java.time.LocalDate;
import java.util.List;
import static com.hospital.common.DemoDatabase.check;

public final class StatisticsA07 {
    public static void main(String[] args) throws Exception {
        try (var connection = DemoDatabase.open()) {
            verify(connection);
        }
    }

    static void verify(Connection connection) throws SQLException {
        var service = new RegistrationQueryService(connection);
        var day = DemoDatabase.sampleStart(connection);
        var gap = day.plusDays(1);
        var end = day.plusDays(2);
        var rows = service.statistics(day, end);
        check(rows.equals(List.of(new DailyStatistics(day, 1, 1),
                new DailyStatistics(gap, 0, 0),
                new DailyStatistics(end, 1, 0),
                new DailyStatistics(null, 2, 1))), "A07 日期、补零或合计错误，实际为 " + rows);
        check(rows.stream().map(DailyStatistics::totalCount).toList().equals(List.of(2L, 0L, 1L, 3L)),
                "每日或汇总的总数错误");
        for (var row : rows) {
            System.out.printf("%s  有效 %d  已取消 %d  合计 %d%n",
                    row.visitDate() == null ? "合计" : row.visitDate(),
                    row.activeCount(), row.cancelledCount(), row.totalCount());
        }

        check(service.statistics(day, day).equals(List.of(
                new DailyStatistics(day, 1, 1), new DailyStatistics(null, 1, 1))), "单日统计错误");
        check(service.statistics(gap, gap).equals(List.of(
                new DailyStatistics(gap, 0, 0), new DailyStatistics(null, 0, 0))), "无记录时应补零并合计");
        checkInvalidRange(service, end, day);
        checkInvalidRange(service, null, day);
        checkInvalidRange(service, day, null);
        System.out.println("A07 日报统计通过，已检查单日、无记录、逆序和缺失日期");
    }

    private static void checkInvalidRange(RegistrationQueryService service, LocalDate start, LocalDate end)
            throws SQLException {
        try {
            service.statistics(start, end);
            throw new AssertionError("应拒绝统计区间 " + start + " 至 " + end);
        } catch (IllegalArgumentException expected) {
            // 只接受约定的参数异常，数据库错误继续上抛。
        }
    }
}
