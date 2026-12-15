package com.hospital.common;

import static com.hospital.common.DemoDatabase.check;

public final class DatabaseA05 {
    public static void main(String[] args) throws Exception {
        try (var connection = DemoDatabase.open()) {
            check(connection.isValid(3), "连接不可用");
            DemoDatabase.sampleStart(connection);
        }
        try (var reopened = DemoDatabase.open()) {
            DemoDatabase.sampleStart(reopened);
        }
        System.out.println("A05 样例重连检查通过。尚需验证业务写入持久化和错误配置。");
        // TODO M5 在专用库用 PatientService 新增、关闭重连后回查并清理，再用错误配置重试。
    }
}
