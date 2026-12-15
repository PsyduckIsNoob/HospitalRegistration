package com.hospital.ui;

import com.hospital.doctor.Doctor;
import com.hospital.patient.Patient;
import java.awt.*;
import java.time.LocalDate;
import javax.swing.*;

public final class RegistrationPanel extends WorkspacePanel {
    private final JComboBox<Patient> patients = new JComboBox<>();
    private final JComboBox<String> departments = new JComboBox<>();
    private final JComboBox<Doctor> doctors = new JComboBox<>();
    private final JTextField visitDate = new JTextField(LocalDate.now().toString(), 10);
    private final JTextField filterDate = new JTextField(10);
    private final JComboBox<String> status = new JComboBox<>(new String[]{"全部", "有效", "已取消"});
    private final JTable registrations = table("挂号 ID", "患者姓名", "科室", "医生", "就诊日期", "状态");
    private final JTextField startDate = new JTextField(10);
    private final JTextField endDate = new JTextField(10);
    private final JTable statistics = table("就诊日期", "有效", "已取消", "合计");

    public RegistrationPanel() {
        patients.setPreferredSize(new Dimension(135, 26));
        departments.setPreferredSize(new Dimension(105, 26));
        doctors.setPreferredSize(new Dimension(135, 26));
        add(row("患者", patients, "科室", departments, "医生", doctors, "就诊日期", visitDate,
                pending("办理挂号", "RegistrationService.register")), BorderLayout.NORTH);

        JPanel list = new JPanel(new BorderLayout());
        list.add(row("就诊日期", filterDate, "状态", status,
                pending("查询挂号", "RegistrationQueryService.search"),
                pending("取消挂号", "确认后调用 RegistrationService.cancel")), BorderLayout.NORTH);
        list.add(new JScrollPane(registrations), BorderLayout.CENTER);

        JPanel report = new JPanel(new BorderLayout());
        report.add(row("统计起日", startDate, "止日", endDate,
                pending("查询统计", "RegistrationQueryService.statistics"),
                pending("导出 CSV", "选择路径并调用 CsvExporter.write")), BorderLayout.NORTH);
        report.add(new JScrollPane(statistics), BorderLayout.CENTER);

        JPanel body = new JPanel(new GridLayout(2, 1, 0, 12));
        body.add(list);
        body.add(report);
        add(body, BorderLayout.CENTER);
        // TODO M6 科室联动，姓名和 ID 同时显示。日期修改后禁用导出，须重新查询。
    }
}
