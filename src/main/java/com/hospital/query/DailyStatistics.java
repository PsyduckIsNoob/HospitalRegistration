package com.hospital.query;

import java.time.LocalDate;

/** 统计末行的 visitDate 为 null，显示为“合计”。 */
public record DailyStatistics(LocalDate visitDate, long activeCount, long cancelledCount) {
    public long totalCount() {
        return activeCount + cancelledCount;
    }
}
