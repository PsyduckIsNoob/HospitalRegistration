package com.hospital.ui;

import com.hospital.common.Db;
import com.hospital.doctor.Doctor;
import com.hospital.doctor.DoctorService;
import java.awt.BorderLayout;
import java.sql.Connection;
import java.sql.SQLException;
import java.util.List;
import javax.swing.JButton;
import javax.swing.JScrollPane;
import javax.swing.JTable;
import javax.swing.JTextField;
import javax.swing.table.DefaultTableModel;

/** D01 医生资料：按姓名查询，新增、修改医生姓名和科室；科室由医生资料去重得到。 */
public final class DoctorPanel extends WorkspacePanel {
    private final JTextField name = new JTextField(12);
    private final JTextField department = new JTextField(12);
    private final JTable doctors = table("医生 ID", "姓名", "科室");
    /** 医生数据变化后通知挂号页刷新科室与医生下拉框。 */
    private Runnable onDoctorsChanged = () -> { };

    public DoctorPanel() {
        JButton search = new JButton("查询");
        JButton add = new JButton("新增");
        JButton update = new JButton("修改");

        add(section("医生信息", row("医生姓名", name, "科室", department, search, add, update)), BorderLayout.NORTH);
        add(new JScrollPane(doctors), BorderLayout.CENTER);

        search.addActionListener(e -> searchDoctors());
        add.addActionListener(e -> addDoctor());
        update.addActionListener(e -> updateDoctor());
        doctors.getSelectionModel().addListSelectionListener(e -> {
            if (!e.getValueIsAdjusting()) {
                fillFormFromSelection();
            }
        });
    }

    void setOnDoctorsChanged(Runnable onDoctorsChanged) {
        this.onDoctorsChanged = onDoctorsChanged == null ? () -> { } : onDoctorsChanged;
    }

    /** 启动时调用：清空条件并显示全部医生。 */
    void reload() {
        name.setText("");
        department.setText("");
        try (Connection connection = Db.open()) {
            List<Doctor> list = new DoctorService(connection).search("");
            showDoctors(list);
            if (list.isEmpty()) {
                statusInfo("暂无医生资料，请填写医生姓名和科室后点击“新增”");
            } else {
                statusInfo("已加载全部医生，共 " + list.size() + " 条");
            }
        } catch (SQLException ex) {
            setLoadFailure("医生资料加载失败：" + ex.getMessage());
        } catch (RuntimeException ex) {
            setLoadFailure("医生资料尚未就绪：" + ex.getMessage());
        }
    }

    private void searchDoctors() {
        try (Connection connection = Db.open()) {
            List<Doctor> list = new DoctorService(connection).search(name.getText());
            showDoctors(list);
            if (list.isEmpty()) {
                statusInfo("未找到符合条件的医生，可将姓名留空后重新查询全部");
            } else {
                statusOk("查询到 " + list.size() + " 名医生");
            }
        } catch (IllegalArgumentException | IllegalStateException ex) {
            showError(ex.getMessage());
        } catch (SQLException ex) {
            showSqlError(ex);
        } catch (RuntimeException ex) {
            showUnexpected(ex);
        }
    }

    private void addDoctor() {
        Doctor saved;
        try (Connection connection = Db.open()) {
            saved = new DoctorService(connection).add(name.getText(), department.getText());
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
        name.setText("");
        department.setText("");
        refreshList("", "新增成功，医生 ID：" + saved.id());
        onDoctorsChanged.run();
        showInfo("新增成功！\n医生 ID：" + saved.id() + "\n姓名：" + saved.name() + "，科室：" + saved.department(),
                "新增医生");
    }

    private void updateDoctor() {
        int row = doctors.getSelectedRow();
        if (row < 0) {
            showError("请先在表格中选择要修改的医生");
            return;
        }
        int id = ((Number) model(doctors).getValueAt(row, 0)).intValue();
        try (Connection connection = Db.open()) {
            new DoctorService(connection).update(id, name.getText(), department.getText());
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
        refreshList(name.getText(), "修改成功，医生 ID：" + id);
        onDoctorsChanged.run();
        showInfo("修改成功！\n医生 ID：" + id, "修改医生");
    }

    /** 写操作成功后的列表刷新：刷新失败只标记红色状态，不弹出“操作失败”误导用户。 */
    private void refreshList(String keyword, String successMessage) {
        try (Connection connection = Db.open()) {
            List<Doctor> list = new DoctorService(connection).search(keyword);
            showDoctors(list);
            statusOk(successMessage + "；当前列表共 " + list.size() + " 条");
        } catch (SQLException ex) {
            statusFailure(successMessage + "，但刷新列表失败：" + ex.getMessage());
        } catch (RuntimeException ex) {
            statusFailure(successMessage + "，但刷新列表失败：" + ex.getMessage());
        }
    }

    private void showDoctors(List<Doctor> list) {
        DefaultTableModel table = model(doctors);
        table.setRowCount(0);
        for (Doctor doctor : list) {
            table.addRow(new Object[]{doctor.id(), doctor.name(), doctor.department()});
        }
    }

    private void fillFormFromSelection() {
        int row = doctors.getSelectedRow();
        if (row < 0) {
            return;
        }
        DefaultTableModel table = model(doctors);
        name.setText(String.valueOf(table.getValueAt(row, 1)));
        department.setText(String.valueOf(table.getValueAt(row, 2)));
    }
}
