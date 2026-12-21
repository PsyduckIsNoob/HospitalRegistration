package com.hospital.ui;

import com.hospital.common.Db;
import com.hospital.patient.Patient;
import com.hospital.patient.PatientService;
import java.awt.BorderLayout;
import java.sql.Connection;
import java.sql.SQLException;
import java.util.List;
import javax.swing.JButton;
import javax.swing.JScrollPane;
import javax.swing.JTable;
import javax.swing.JTextField;
import javax.swing.table.DefaultTableModel;

/** P01 患者档案：按姓名查询，新增、修改、删除均以患者 ID 定位。 */
public final class PatientPanel extends WorkspacePanel {
    private final JTextField name = new JTextField(12);
    private final JTextField age = new JTextField(5);
    private final JTable patients = table("患者 ID", "姓名", "年龄");
    /** 患者数据变化后通知挂号页刷新患者下拉框。 */
    private Runnable onPatientsChanged = () -> { };

    public PatientPanel() {
        JButton search = new JButton("查询");
        JButton add = new JButton("新增");
        JButton update = new JButton("修改");
        JButton delete = new JButton("删除");

        add(section("患者信息", row("姓名", name, "年龄", age, search, add, update, delete)), BorderLayout.NORTH);
        add(new JScrollPane(patients), BorderLayout.CENTER);

        search.addActionListener(e -> searchPatients());
        add.addActionListener(e -> addPatient());
        update.addActionListener(e -> updatePatient());
        delete.addActionListener(e -> deletePatient());
        // 选中一行时把姓名、年龄回填到表单，后续“修改/删除”按该行 ID 操作。
        patients.getSelectionModel().addListSelectionListener(e -> {
            if (!e.getValueIsAdjusting()) {
                fillFormFromSelection();
            }
        });
    }

    void setOnPatientsChanged(Runnable onPatientsChanged) {
        this.onPatientsChanged = onPatientsChanged == null ? () -> { } : onPatientsChanged;
    }

    /** 启动时调用：清空条件并显示全部患者。 */
    void reload() {
        name.setText("");
        age.setText("");
        try (Connection connection = Db.open()) {
            List<Patient> list = new PatientService(connection).search("");
            showPatients(list);
            if (list.isEmpty()) {
                statusInfo("暂无患者档案，请填写姓名和年龄后点击“新增”");
            } else {
                statusInfo("已加载全部患者，共 " + list.size() + " 条");
            }
        } catch (SQLException ex) {
            setLoadFailure("患者档案加载失败：" + ex.getMessage());
        } catch (RuntimeException ex) {
            setLoadFailure("患者档案尚未就绪：" + ex.getMessage());
        }
    }

    private void searchPatients() {
        try (Connection connection = Db.open()) {
            List<Patient> list = new PatientService(connection).search(name.getText());
            showPatients(list);
            if (list.isEmpty()) {
                statusInfo("未找到符合条件的患者，可将姓名留空后重新查询全部");
            } else {
                statusOk("查询到 " + list.size() + " 名患者");
            }
        } catch (IllegalArgumentException | IllegalStateException ex) {
            showError(ex.getMessage());
        } catch (SQLException ex) {
            showSqlError(ex);
        } catch (RuntimeException ex) {
            showUnexpected(ex);
        }
    }

    private void addPatient() {
        Patient saved;
        try (Connection connection = Db.open()) {
            saved = new PatientService(connection).add(name.getText(), age.getText());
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
        // 新增已成功：清空表单并刷新列表；即使随后刷新失败，也不能否定新增结果。
        name.setText("");
        age.setText("");
        refreshList("", "新增成功，患者 ID：" + saved.id());
        onPatientsChanged.run();
        showInfo("新增成功！\n患者 ID：" + saved.id() + "\n姓名：" + saved.name() + "，年龄：" + saved.age(),
                "新增患者");
    }

    private void updatePatient() {
        int row = patients.getSelectedRow();
        if (row < 0) {
            showError("请先在表格中选择要修改的患者");
            return;
        }
        int id = ((Number) model(patients).getValueAt(row, 0)).intValue();
        try (Connection connection = Db.open()) {
            new PatientService(connection).update(id, name.getText(), age.getText());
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
        refreshList(name.getText(), "修改成功，患者 ID：" + id);
        onPatientsChanged.run();
        showInfo("修改成功！\n患者 ID：" + id, "修改患者");
    }

    private void deletePatient() {
        int row = patients.getSelectedRow();
        if (row < 0) {
            showError("请先在表格中选择要删除的患者");
            return;
        }
        DefaultTableModel table = model(patients);
        int id = ((Number) table.getValueAt(row, 0)).intValue();
        String patientName = String.valueOf(table.getValueAt(row, 1));
        boolean confirmed = confirm("确定删除患者“" + patientName + "”（ID：" + id + "）吗？\n"
                + "删除后不可恢复；有挂号历史的患者不能删除。", "确认删除");
        if (!confirmed) {
            statusInfo("已取消删除");
            return;
        }
        try (Connection connection = Db.open()) {
            boolean deleted = new PatientService(connection).delete(id, true);
            if (!deleted) {
                statusInfo("已取消删除");
                return;
            }
        } catch (IllegalArgumentException | IllegalStateException ex) {
            // 例如患者有挂号历史：保留输入和表格，提示不能删除的原因。
            showError(ex.getMessage());
            return;
        } catch (SQLException ex) {
            showSqlError(ex);
            return;
        } catch (RuntimeException ex) {
            showUnexpected(ex);
            return;
        }
        name.setText("");
        age.setText("");
        refreshList("", "删除成功，患者 ID：" + id);
        onPatientsChanged.run();
        showInfo("删除成功！\n已删除患者“" + patientName + "”（ID：" + id + "）", "删除患者");
    }

    /** 写操作成功后的列表刷新：刷新失败只标记红色状态，不弹出“操作失败”误导用户。 */
    private void refreshList(String keyword, String successMessage) {
        try (Connection connection = Db.open()) {
            List<Patient> list = new PatientService(connection).search(keyword);
            showPatients(list);
            statusOk(successMessage + "；当前列表共 " + list.size() + " 条");
        } catch (SQLException ex) {
            statusFailure(successMessage + "，但刷新列表失败：" + ex.getMessage());
        } catch (RuntimeException ex) {
            statusFailure(successMessage + "，但刷新列表失败：" + ex.getMessage());
        }
    }

    private void showPatients(List<Patient> list) {
        DefaultTableModel table = model(patients);
        table.setRowCount(0);
        for (Patient patient : list) {
            table.addRow(new Object[]{patient.id(), patient.name(), patient.age()});
        }
    }

    /** 选中行变化时回填表单；清空表格导致无选中行时不动用户正在编辑的内容。 */
    private void fillFormFromSelection() {
        int row = patients.getSelectedRow();
        if (row < 0) {
            return;
        }
        DefaultTableModel table = model(patients);
        name.setText(String.valueOf(table.getValueAt(row, 1)));
        age.setText(String.valueOf(table.getValueAt(row, 2)));
    }
}
