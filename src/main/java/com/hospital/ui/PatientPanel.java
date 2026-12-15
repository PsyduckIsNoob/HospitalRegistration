package com.hospital.ui;

import java.awt.BorderLayout;
import javax.swing.*;

public final class PatientPanel extends WorkspacePanel {
    private final JTextField name = new JTextField(12);
    private final JTextField age = new JTextField(5);
    private final JTable patients = table("患者 ID", "姓名", "年龄");

    public PatientPanel() {
        add(row("姓名", name, "年龄", age,
                pending("查询", "PatientService.search"),
                pending("新增", "PatientService.add"),
                pending("修改", "PatientService.update"),
                pending("删除", "确认后调用 PatientService.delete")), BorderLayout.NORTH);
        add(new JScrollPane(patients), BorderLayout.CENTER);
        // TODO M6 选择行回填表单，按患者 ID 操作，成功后刷新挂号页患者选项。
    }
}
