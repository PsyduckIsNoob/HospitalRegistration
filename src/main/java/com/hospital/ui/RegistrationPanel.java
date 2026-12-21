package com.hospital.ui;

import com.hospital.common.CsvExporter;
import com.hospital.common.Db;
import com.hospital.doctor.Doctor;
import com.hospital.doctor.DoctorService;
import com.hospital.patient.Patient;
import com.hospital.patient.PatientService;
import com.hospital.query.DailyStatistics;
import com.hospital.query.RegistrationQueryService;
import com.hospital.query.RegistrationView;
import com.hospital.registration.Registration;
import com.hospital.registration.RegistrationService;
import java.awt.BorderLayout;
import java.awt.Dimension;
import java.awt.GridLayout;
import java.io.File;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.sql.Connection;
import java.sql.SQLException;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import javax.swing.DefaultComboBoxModel;
import javax.swing.JButton;
import javax.swing.JComboBox;
import javax.swing.JFileChooser;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTable;
import javax.swing.JTextField;
import javax.swing.event.DocumentEvent;
import javax.swing.event.DocumentListener;
import javax.swing.filechooser.FileNameExtensionFilter;
import javax.swing.table.DefaultTableModel;

/**
 * 挂号页：办理挂号（R01）、取消挂号（R02）、挂号查询（Q01）、按日统计（T01）与 CSV 导出（T02）。
 * 科室取自医生资料，切换科室会清空旧医生选择；统计日期变化后必须重新查询才能导出。
 */
public final class RegistrationPanel extends WorkspacePanel {
    private final JComboBox<Patient> patients = new JComboBox<>();
    private final JComboBox<String> departments = new JComboBox<>();
    private final JComboBox<Doctor> doctors = new JComboBox<>();
    private final JTextField visitDate = new JTextField(LocalDate.now().toString(), 10);
    private final JTextField filterDate = new JTextField(10);
    private final JComboBox<String> statusFilter = new JComboBox<>(new String[]{"全部", "有效", "已取消"});
    private final JTable registrations = table("挂号 ID", "患者姓名", "科室", "医生", "就诊日期", "状态");
    private final JTextField startDate = new JTextField(LocalDate.now().toString(), 10);
    private final JTextField endDate = new JTextField(LocalDate.now().toString(), 10);
    private final JTable statistics = table("就诊日期", "有效", "已取消", "合计");
    private final JButton exportButton = new JButton("导出 CSV");

    /** 批量重填科室下拉框时屏蔽 ActionEvent，避免反复查询医生。 */
    private boolean syncingDepartments;
    /** 最近一次成功查询得到的统计结果（含末行合计），为 null 时禁止导出。 */
    private List<DailyStatistics> lastStatistics;
    private LocalDate lastStart;
    private LocalDate lastEnd;

    public RegistrationPanel() {
        patients.setPreferredSize(new Dimension(165, 26));
        departments.setPreferredSize(new Dimension(110, 26));
        doctors.setPreferredSize(new Dimension(165, 26));
        setRenderer(patients, patient -> patient.name() + "（ID " + patient.id() + "）");
        setRenderer(doctors, doctor -> doctor.name() + "（ID " + doctor.id() + "）");
        patients.setToolTipText("显示“姓名（ID）”，同名患者按 ID 区分");
        visitDate.setToolTipText("格式 yyyy-MM-dd，须为今天或之后");
        filterDate.setToolTipText("可留空表示不限；格式 yyyy-MM-dd");
        startDate.setToolTipText("格式 yyyy-MM-dd，包含起日");
        endDate.setToolTipText("格式 yyyy-MM-dd，包含止日");

        JButton registerButton = new JButton("办理挂号");
        JPanel registerBox = section("办理挂号",
                row("患者", patients, "科室", departments, "医生", doctors, "就诊日期", visitDate, registerButton));

        JButton searchButton = new JButton("查询挂号");
        JButton cancelButton = new JButton("取消挂号");
        JPanel listBox = new JPanel(new BorderLayout());
        listBox.add(row("就诊日期", filterDate, "状态", statusFilter, searchButton, cancelButton), BorderLayout.NORTH);
        listBox.add(new JScrollPane(registrations), BorderLayout.CENTER);

        JButton statisticsButton = new JButton("查询统计");
        JPanel reportBox = new JPanel(new BorderLayout());
        reportBox.add(row("统计起日", startDate, "止日", endDate, statisticsButton, exportButton), BorderLayout.NORTH);
        reportBox.add(new JScrollPane(statistics), BorderLayout.CENTER);

        JPanel body = new JPanel(new GridLayout(2, 1, 0, 10));
        body.add(section("挂号记录", listBox));
        body.add(section("按日统计与导出", reportBox));

        add(registerBox, BorderLayout.NORTH);
        add(body, BorderLayout.CENTER);

        exportButton.setEnabled(false);
        exportButton.setToolTipText("请先点击“查询统计”");

        registerButton.addActionListener(e -> registerPatient());
        searchButton.addActionListener(e -> searchRegistrations(true));
        cancelButton.addActionListener(e -> cancelSelected());
        statisticsButton.addActionListener(e -> queryStatistics());
        exportButton.addActionListener(e -> exportCsv());
        // 科室下拉框变化时，只显示该科室的医生，并清除之前选中的医生。
        departments.addActionListener(e -> {
            if (!syncingDepartments) {
                loadDoctorsForSelectedDepartment();
            }
        });

        // 统计起止日期一旦被修改，旧统计结果和导出资格立即失效，必须重新查询。
        DocumentListener dateChanged = new DocumentListener() {
            @Override
            public void insertUpdate(DocumentEvent e) {
                invalidateStatistics();
            }

            @Override
            public void removeUpdate(DocumentEvent e) {
                invalidateStatistics();
            }

            @Override
            public void changedUpdate(DocumentEvent e) {
                invalidateStatistics();
            }
        };
        startDate.getDocument().addDocumentListener(dateChanged);
        endDate.getDocument().addDocumentListener(dateChanged);
    }

    /* ---------------- 启动加载与跨页面刷新 ---------------- */

    /** 启动时调用：患者、科室/医生下拉数据，以及全部挂号记录。 */
    void reloadAll() {
        refreshPatients();
        refreshReferenceData();
        searchRegistrations(false);
    }

    /** 患者档案发生变化后由主窗口回调：刷新患者下拉框并尽量保留原选择。 */
    void refreshPatients() {
        List<Patient> list;
        try (Connection connection = Db.open()) {
            list = new PatientService(connection).search("");
        } catch (SQLException ex) {
            statusFailure("加载患者下拉列表失败：" + ex.getMessage());
            return;
        } catch (RuntimeException ex) {
            statusFailure("加载患者下拉列表失败：" + ex.getMessage());
            return;
        }
        int previousId = -1;
        if (patients.getSelectedItem() instanceof Patient previous) {
            previousId = previous.id();
        }
        DefaultComboBoxModel<Patient> model = new DefaultComboBoxModel<>();
        for (Patient patient : list) {
            model.addElement(patient);
        }
        patients.setModel(model);
        patients.setSelectedIndex(-1);
        if (previousId != -1) {
            for (int i = 0; i < model.getSize(); i++) {
                if (model.getElementAt(i).id() == previousId) {
                    patients.setSelectedIndex(i);
                    break;
                }
            }
        }
    }

    /** 医生资料发生变化后由主窗口回调：刷新科室，并按科室重新加载医生。 */
    void refreshReferenceData() {
        List<String> list;
        try (Connection connection = Db.open()) {
            list = new DoctorService(connection).getDepartments();
        } catch (SQLException ex) {
            statusFailure("加载科室列表失败：" + ex.getMessage());
            return;
        } catch (RuntimeException ex) {
            statusFailure("加载科室列表失败：" + ex.getMessage());
            return;
        }
        Object previous = departments.getSelectedItem();
        syncingDepartments = true;
        try {
            departments.removeAllItems();
            for (String department : list) {
                departments.addItem(department);
            }
            if (previous instanceof String text && list.contains(text)) {
                departments.setSelectedItem(text);
            } else if (!list.isEmpty()) {
                departments.setSelectedIndex(0);
            } else {
                departments.setSelectedIndex(-1);
            }
        } finally {
            syncingDepartments = false;
        }
        loadDoctorsForSelectedDepartment();
    }

    /** 按当前科室精确加载医生（ID 升序）；不保留旧医生选择。 */
    private void loadDoctorsForSelectedDepartment() {
        DefaultComboBoxModel<Doctor> model = new DefaultComboBoxModel<>();
        String department = departments.getSelectedItem() instanceof String text ? text : null;
        if (department != null && !department.isBlank()) {
            try (Connection connection = Db.open()) {
                for (Doctor doctor : new DoctorService(connection).findByDepartment(department)) {
                    model.addElement(doctor);
                }
            } catch (SQLException ex) {
                statusFailure("加载医生列表失败：" + ex.getMessage());
            } catch (RuntimeException ex) {
                statusFailure("加载医生列表失败：" + ex.getMessage());
            }
        }
        doctors.setModel(model);
        doctors.setSelectedIndex(-1);
    }

    /* ---------------- R01 办理挂号 ---------------- */

    private void registerPatient() {
        if (!(patients.getSelectedItem() instanceof Patient patient)) {
            showError("请先选择患者；若下拉框为空，请到“患者档案”页新增患者");
            return;
        }
        if (!(doctors.getSelectedItem() instanceof Doctor doctor)) {
            showError("请先选择科室和医生");
            return;
        }
        LocalDate date;
        try {
            date = parseDate(visitDate.getText(), "就诊日期", false);
        } catch (IllegalArgumentException ex) {
            showError(ex.getMessage());
            return;
        }
        Registration saved;
        try (Connection connection = Db.open()) {
            saved = new RegistrationService(connection).register(patient.id(), doctor.id(), date);
        } catch (IllegalArgumentException | IllegalStateException ex) {
            showError(ex.getMessage());
            return;
        } catch (SQLException ex) {
            showSqlError(ex);
            return;
        } catch (RuntimeException ex) {
            showUnexpected(ex);
            return;
        }
        refreshAfterDataChange("挂号成功，挂号 ID：" + saved.id());
        showInfo("挂号成功！\n挂号 ID：" + saved.id()
                + "\n患者：" + patient.name() + "（ID " + patient.id() + "）"
                + "\n医生：" + doctor.name() + "（ID " + doctor.id() + "，" + doctor.department() + "）"
                + "\n就诊日期：" + saved.visitDate(), "办理挂号");
    }

    /* ---------------- R02 取消挂号 ---------------- */

    private void cancelSelected() {
        int row = registrations.getSelectedRow();
        if (row < 0) {
            showError("请先在挂号列表中选择要取消的记录");
            return;
        }
        DefaultTableModel table = model(registrations);
        int id = ((Number) table.getValueAt(row, 0)).intValue();
        String patientName = String.valueOf(table.getValueAt(row, 1));
        String department = String.valueOf(table.getValueAt(row, 2));
        String doctorName = String.valueOf(table.getValueAt(row, 3));
        String visitDay = String.valueOf(table.getValueAt(row, 4));
        String currentStatus = String.valueOf(table.getValueAt(row, 5));
        boolean confirmed = confirm("确定取消以下挂号吗？\n"
                + "挂号 ID：" + id + "\n患者：" + patientName
                + "\n科室 / 医生：" + department + " / " + doctorName
                + "\n就诊日期：" + visitDay + "\n当前状态：" + currentStatus
                + "\n\n取消后记录保留，状态变为“已取消”。", "确认取消挂号");
        if (!confirmed) {
            statusInfo("已取消操作");
            return;
        }
        try (Connection connection = Db.open()) {
            new RegistrationService(connection).cancel(id);
        } catch (IllegalArgumentException | IllegalStateException ex) {
            showError(ex.getMessage());
            // 例如记录已被取消或日期已过：顺带刷新列表，显示数据库中的最新状态。
            refreshRegistrationsSilently();
            return;
        } catch (SQLException ex) {
            showSqlError(ex);
            return;
        } catch (RuntimeException ex) {
            showUnexpected(ex);
            return;
        }
        refreshAfterDataChange("挂号已取消，挂号 ID：" + id);
        showInfo("挂号已取消，挂号 ID：" + id, "取消挂号");
    }

    /* ---------------- Q01 挂号查询 ---------------- */

    private List<RegistrationView> fetchRegistrations() throws SQLException {
        LocalDate date = parseDate(filterDate.getText(), "筛选就诊日期", true);
        String statusValue = statusConstant(statusFilter.getSelectedItem());
        try (Connection connection = Db.open()) {
            return new RegistrationQueryService(connection).search(date, statusValue);
        }
    }

    private void searchRegistrations(boolean manual) {
        try {
            List<RegistrationView> list = fetchRegistrations();
            showRegistrations(list);
            if (list.isEmpty()) {
                statusInfo("未查询到符合条件的挂号记录");
                if (manual) {
                    showInfo("未查询到符合条件的挂号记录，请调整就诊日期或状态后重试。", "查询挂号");
                }
            } else {
                statusOk("查询到 " + list.size() + " 条挂号记录");
            }
        } catch (IllegalArgumentException | IllegalStateException ex) {
            showError(ex.getMessage());
        } catch (SQLException ex) {
            showSqlError(ex);
        } catch (RuntimeException ex) {
            showUnexpected(ex);
        }
    }

    private void showRegistrations(List<RegistrationView> list) {
        DefaultTableModel table = model(registrations);
        table.setRowCount(0);
        for (RegistrationView view : list) {
            table.addRow(new Object[]{view.id(), view.patientName(), view.department(), view.doctorName(),
                    view.visitDate().toString(), statusLabel(view.status())});
        }
    }

    /** 写操作成功后静默刷新当前筛选条件下的列表；失败时保留原列表和已有提示。 */
    private void refreshRegistrationsSilently() {
        try {
            showRegistrations(fetchRegistrations());
        } catch (SQLException | RuntimeException ex) {
            // 不覆盖当前成功或错误提示，用户仍可手动点击“查询挂号”。
        }
    }

    /**
     * 办理/取消成功后：刷新当前列表；若统计结果正在显示，则按上次查询的日期重算，
     * 避免取消或新增后页面统计与数据库状态不一致；最后恢复操作结果提示。
     */
    private void refreshAfterDataChange(String successMessage) {
        refreshRegistrationsSilently();
        if (lastStatistics != null && lastStart != null && lastEnd != null) {
            LocalDate start = lastStart;
            LocalDate end = lastEnd;
            try {
                showStatistics(fetchStatistics(start, end), start, end);
            } catch (SQLException | RuntimeException ex) {
                clearStatistics();
            }
        }
        statusOk(successMessage);
    }

    /* ---------------- T01 按日统计 ---------------- */

    private List<DailyStatistics> fetchStatistics(LocalDate start, LocalDate end) throws SQLException {
        try (Connection connection = Db.open()) {
            return new RegistrationQueryService(connection).statistics(start, end);
        }
    }

    private void queryStatistics() {
        LocalDate start;
        LocalDate end;
        try {
            start = parseDate(startDate.getText(), "统计起日", false);
            end = parseDate(endDate.getText(), "统计止日", false);
        } catch (IllegalArgumentException ex) {
            clearStatistics();
            showError(ex.getMessage());
            return;
        }
        try {
            List<DailyStatistics> list = fetchStatistics(start, end);
            showStatistics(list, start, end);
            if (list.isEmpty()) {
                statusInfo("未查询到统计数据");
                return;
            }
            // 约定：最后一行是合计行（visitDate 为 null），其余每行是闭区间内的一天。
            DailyStatistics total = list.get(list.size() - 1);
            int days = list.size() - 1;
            statusOk("统计完成：" + days + " 天，有效 " + total.activeCount() + " 条，已取消 "
                    + total.cancelledCount() + " 条，合计 " + total.totalCount() + " 条");
        } catch (IllegalArgumentException | IllegalStateException ex) {
            clearStatistics();
            showError(ex.getMessage());
        } catch (SQLException ex) {
            clearStatistics();
            showSqlError(ex);
        } catch (RuntimeException ex) {
            clearStatistics();
            showUnexpected(ex);
        }
    }

    /** 将统计结果填入表格并记录为“可导出”状态；空结果不允许导出。 */
    private void showStatistics(List<DailyStatistics> list, LocalDate start, LocalDate end) {
        DefaultTableModel table = model(statistics);
        table.setRowCount(0);
        for (DailyStatistics row : list) {
            String day = row.visitDate() == null ? "合计" : row.visitDate().toString();
            table.addRow(new Object[]{day, row.activeCount(), row.cancelledCount(), row.totalCount()});
        }
        if (list.isEmpty()) {
            lastStatistics = null;
            lastStart = null;
            lastEnd = null;
            exportButton.setEnabled(false);
            exportButton.setToolTipText("请先点击“查询统计”");
        } else {
            lastStatistics = List.copyOf(list);
            lastStart = start;
            lastEnd = end;
            exportButton.setEnabled(true);
            exportButton.setToolTipText("将当前统计结果导出为 UTF-8 CSV");
        }
    }

    private void clearStatistics() {
        lastStatistics = null;
        lastStart = null;
        lastEnd = null;
        exportButton.setEnabled(false);
        exportButton.setToolTipText("请先点击“查询统计”");
        clear(statistics);
    }

    /** 统计起止日期被修改：旧结果作废，导出按钮禁用，必须重新查询。 */
    private void invalidateStatistics() {
        boolean hadResult = lastStatistics != null || statistics.getRowCount() > 0;
        lastStatistics = null;
        lastStart = null;
        lastEnd = null;
        exportButton.setEnabled(false);
        exportButton.setToolTipText("统计日期已修改，请重新查询");
        if (statistics.getRowCount() > 0) {
            clear(statistics);
        }
        if (hadResult) {
            statusInfo("统计日期已修改，请重新点击“查询统计”；查询成功后才能导出 CSV");
        }
    }

    /* ---------------- T02 导出 CSV ---------------- */

    private void exportCsv() {
        if (lastStatistics == null || lastStart == null || lastEnd == null) {
            showError("请先查询统计，确认结果后再导出 CSV");
            return;
        }
        List<String[]> rows = new ArrayList<>();
        rows.add(new String[]{"就诊日期", "有效", "已取消", "合计"});
        for (DailyStatistics row : lastStatistics) {
            rows.add(new String[]{
                    row.visitDate() == null ? "合计" : row.visitDate().toString(),
                    String.valueOf(row.activeCount()),
                    String.valueOf(row.cancelledCount()),
                    String.valueOf(row.totalCount())
            });
        }

        JFileChooser chooser = new JFileChooser();
        chooser.setDialogTitle("导出挂号统计");
        chooser.setFileFilter(new FileNameExtensionFilter("CSV 文件 (*.csv)", "csv"));
        chooser.setSelectedFile(new File("挂号统计_" + lastStart + "_" + lastEnd + ".csv"));
        if (chooser.showSaveDialog(this) != JFileChooser.APPROVE_OPTION) {
            statusInfo("已取消导出");
            return;
        }
        File selected = chooser.getSelectedFile();
        Path path = selected.toPath();
        if (!selected.getName().toLowerCase(Locale.ROOT).endsWith(".csv")) {
            path = selected.toPath().resolveSibling(selected.getName() + ".csv");
        }
        if (Files.exists(path)) {
            boolean overwrite = confirm("目标文件已存在：\n" + path.toAbsolutePath() + "\n是否覆盖原文件？", "确认覆盖");
            if (!overwrite) {
                statusInfo("已取消导出，原文件未修改");
                return;
            }
        }
        try {
            CsvExporter.write(path, rows);
        } catch (IOException ex) {
            // 写入失败时保留当前查询结果与统计表格，用户可更换路径后重试。
            showError("CSV 写入失败：" + ex.getMessage()
                    + "\n请检查目标目录是否存在、是否有写入权限，以及文件是否被占用。");
            return;
        } catch (RuntimeException ex) {
            showUnexpected(ex);
            return;
        }
        statusOk("统计结果已导出：" + path.toAbsolutePath());
        showInfo("CSV 导出成功！\n" + path.toAbsolutePath(), "导出统计");
    }

    /* ---------------- 状态值转换 ---------------- */

    /** 界面中文状态 → 业务常量；null 表示不限。 */
    private static String statusConstant(Object selected) {
        if ("有效".equals(selected)) {
            return Registration.ACTIVE;
        }
        if ("已取消".equals(selected)) {
            return Registration.CANCELLED;
        }
        return null;
    }

    /** 业务常量 → 界面中文状态。 */
    private static String statusLabel(String status) {
        if (Registration.ACTIVE.equals(status)) {
            return "有效";
        }
        if (Registration.CANCELLED.equals(status)) {
            return "已取消";
        }
        return status == null ? "" : status;
    }
}
