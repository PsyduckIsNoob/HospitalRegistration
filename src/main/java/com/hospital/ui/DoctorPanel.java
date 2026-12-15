package com.hospital.ui;

import java.awt.BorderLayout;
import javax.swing.*;

public final class DoctorPanel extends WorkspacePanel {
    private final JTextField name = new JTextField(12);
    private final JTextField department = new JTextField(12);
    private final JTable doctors = table("医生 ID", "姓名", "科室");

    public DoctorPanel() {
        add(row("医生姓名", name, "科室", department,
                pending("查询", "DoctorService.search"),
                pending("新增", "DoctorService.add"),
                pending("修改", "DoctorService.update")), BorderLayout.NORTH);
        add(new JScrollPane(doctors), BorderLayout.CENTER);
        // TODO M6 选择行回填表单，成功后刷新科室及医生选项。
    }
}
