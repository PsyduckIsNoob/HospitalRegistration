package com.hospital.common;

import java.io.IOException;
import java.nio.file.Path;
import java.util.List;

public final class CsvExporter {
    private CsvExporter() {
    }

    /** rows 由 M6 按显示顺序传入，包含表头、每日数据、合计行。 */
    public static void write(Path path, List<String[]> rows) throws IOException {
        throw new UnsupportedOperationException("TODO M5 写入 UTF-8 CSV 并处理字段转义");
    }
}
