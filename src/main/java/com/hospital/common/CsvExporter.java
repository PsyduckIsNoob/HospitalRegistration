package com.hospital.common;

import java.io.BufferedWriter;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;

public final class CsvExporter {
    private CsvExporter() {
    }

    /** rows 由 M6 按显示顺序传入，包含表头、每日数据、合计行。 */
    public static void write(Path path, List<String[]> rows) throws IOException {
        if (path == null) {
            throw new IOException("输出路径不能为空");
        }
        if (rows == null || rows.isEmpty()) {
            throw new IOException("没有可写入的 CSV 数据");
        }

        // 注意：测试 CsvA07 使用 Files.readAllLines 直接比对内容，
        // 所以这里不写 BOM，按纯 UTF-8 写入。
        try (BufferedWriter writer = Files.newBufferedWriter(path, StandardCharsets.UTF_8)) {
            for (String[] row : rows) {
                writer.write(toCsvLine(row));
                writer.newLine();
            }
        }
    }

    private static String toCsvLine(String[] row) {
        StringBuilder sb = new StringBuilder();
        for (int i = 0; i < row.length; i++) {
            if (i > 0) {
                sb.append(',');
            }
            sb.append(escape(row[i]));
        }
        return sb.toString();
    }

    private static String escape(String value) {
        if (value == null) {
            return "";
        }
        boolean needQuote = value.contains(",")
                || value.contains("\"")
                || value.contains("\n")
                || value.contains("\r");
        String escaped = value.replace("\"", "\"\"");
        return needQuote ? "\"" + escaped + "\"" : escaped;
    }
}
