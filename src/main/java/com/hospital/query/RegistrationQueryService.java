package com.hospital.query;

import com.hospital.registration.Registration;
import java.sql.Connection;
import java.sql.SQLException;
import java.time.LocalDate;
import java.time.temporal.ChronoUnit;
import java.util.ArrayList;
import java.util.List;

/** M4 / Q01、T01。 */
public final class RegistrationQueryService {
    private final RegistrationQueryDao dao;

    public RegistrationQueryService(Connection connection) {
        dao = new RegistrationQueryDao(connection);
    }

    public List<RegistrationView> search(LocalDate visitDate, String status) throws SQLException {
        if (status == null || status.isBlank()) {
            return dao.search(visitDate, null);
        }
        String value = status.strip();
        if (!Registration.ACTIVE.equals(value) && !Registration.CANCELLED.equals(value)) {
            throw new IllegalArgumentException("挂号状态只能是有效、已取消或不限制");
        }
        return dao.search(visitDate, value);
    }

    public List<DailyStatistics> statistics(LocalDate startDate, LocalDate endDate) throws SQLException {
        if (startDate == null || endDate == null) {
            throw new IllegalArgumentException("请填写统计起日和止日");
        }
        if (startDate.isAfter(endDate)) {
            throw new IllegalArgumentException("统计起日不能晚于止日");
        }

        // SQL 只返回有记录的日期。按日期顺序走一遍，空缺的日期补零。
        List<DailyStatistics> grouped = dao.groupByDate(startDate, endDate);
        List<DailyStatistics> report = new ArrayList<>();
        int next = 0;
        long active = 0;
        long cancelled = 0;
        long days = ChronoUnit.DAYS.between(startDate, endDate) + 1;
        for (long offset = 0; offset < days; offset++) {
            LocalDate day = startDate.plusDays(offset);
            if (next < grouped.size() && day.equals(grouped.get(next).visitDate())) {
                DailyStatistics row = grouped.get(next++);
                report.add(row);
                active += row.activeCount();
                cancelled += row.cancelledCount();
            } else {
                report.add(new DailyStatistics(day, 0, 0));
            }
        }
        report.add(new DailyStatistics(null, active, cancelled));
        return report;
    }
}
