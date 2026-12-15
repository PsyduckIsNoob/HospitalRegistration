package com.hospital.common;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.util.List;
import static com.hospital.common.DemoDatabase.check;

public final class CsvA07 {
    public static void main(String[] args) throws Exception {
        var rows = List.of(new String[]{"就诊日期", "有效", "已取消", "合计"},
                new String[]{"2030-01-01", "1", "1", "2"}, new String[]{"合计", "1", "1", "2"});
        var folder = Files.createTempDirectory("hospital-a07-");
        var path = folder.resolve("report.csv");
        try {
            CsvExporter.write(path, rows);
            check(Files.readAllLines(path, StandardCharsets.UTF_8)
                    .equals(rows.stream().map(row -> String.join(",", row)).toList()), "CSV 内容与表格不一致");
            try {
                CsvExporter.write(folder, rows);
                throw new AssertionError("目录不能作为输出文件");
            } catch (IOException expected) {
                System.out.println("A07 CSV 正常写入与失败检查通过");
            }
        } finally {
            Files.deleteIfExists(path);
            Files.deleteIfExists(folder);
        }
    }
}
