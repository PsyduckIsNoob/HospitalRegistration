package com.hospital.query;

import java.sql.Connection;
import java.sql.SQLException;
import java.time.LocalDate;
import java.util.List;

/** M4 / Q01、T01。 */
public final class RegistrationQueryService {
    private final RegistrationQueryDao dao;

    public RegistrationQueryService(Connection connection) {
        dao = new RegistrationQueryDao(connection);
    }

    public List<RegistrationView> search(LocalDate visitDate, String status) throws SQLException {
        // TODO M4 校验状态；空筛选条件代表全部。
        return dao.search(visitDate, status);
    }

    public List<DailyStatistics> statistics(LocalDate startDate, LocalDate endDate) throws SQLException {
        // TODO M4 校验闭区间，调用 dao.groupByDate，逐日补零并追加合计。
        throw new UnsupportedOperationException("TODO M4 按日统计和合计");
    }
}
