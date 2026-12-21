package com.hospital.ui;

import com.hospital.common.Db;
import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Dimension;
import java.awt.Font;
import java.sql.Connection;
import java.sql.SQLException;
import javax.swing.BorderFactory;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JTabbedPane;
import javax.swing.SwingUtilities;
import javax.swing.UIManager;

/** 主窗口：一个 JFrame，三个 JPanel 业务页面。 */
public final class MainFrame extends JFrame {
    private final PatientPanel patientPanel = new PatientPanel();
    private final DoctorPanel doctorPanel = new DoctorPanel();
    private final RegistrationPanel registrationPanel = new RegistrationPanel();

    public MainFrame() {
        super("医院门诊挂号管理系统");
        setDefaultCloseOperation(DISPOSE_ON_CLOSE);

        JLabel title = new JLabel("门诊挂号管理系统    /    窗口工作台");
        title.setOpaque(true);
        title.setBackground(new Color(19, 81, 87));
        title.setForeground(Color.WHITE);
        title.setFont(title.getFont().deriveFont(Font.BOLD, 19f));
        title.setBorder(BorderFactory.createEmptyBorder(16, 22, 16, 22));
        add(title, BorderLayout.NORTH);

        // 跨页面刷新：患者或医生资料变化后，挂号页的下拉框跟着更新。
        patientPanel.setOnPatientsChanged(registrationPanel::refreshPatients);
        doctorPanel.setOnDoctorsChanged(registrationPanel::refreshReferenceData);

        JTabbedPane tabs = new JTabbedPane();
        addPages(tabs, patientPanel, doctorPanel, registrationPanel);
        add(tabs, BorderLayout.CENTER);

        setMinimumSize(new Dimension(1000, 680));
        setSize(1180, 800);
        setLocationRelativeTo(null);
    }

    /** 供无界面检查（UiA06 --check）使用：只构建三个页面，不访问数据库。 */
    static JTabbedPane createTabs() {
        JTabbedPane tabs = new JTabbedPane();
        addPages(tabs, new PatientPanel(), new DoctorPanel(), new RegistrationPanel());
        return tabs;
    }

    private static void addPages(JTabbedPane tabs, PatientPanel patientPanel, DoctorPanel doctorPanel,
                                 RegistrationPanel registrationPanel) {
        tabs.addTab("患者档案", patientPanel);
        tabs.addTab("医生资料", doctorPanel);
        tabs.addTab("挂号管理", registrationPanel);
    }

    /**
     * 窗口显示后加载数据。先检查连接：失败时三个页面显示红色提示并弹出一次说明，
     * 窗口仍可继续查看；修正 db.properties 后重启程序即可。
     */
    void loadInitialData() {
        try (Connection ignored = Db.open()) {
            // 连接可用。各页面每次操作各自打开、关闭连接，Service 不关闭传入的连接。
        } catch (SQLException ex) {
            failStartup("数据库连接失败，请检查项目根目录的 db.properties 与本地 MySQL 服务。\n"
                    + ex.getMessage());
            return;
        } catch (RuntimeException ex) {
            failStartup("数据库模块尚未就绪：" + ex.getMessage());
            return;
        }
        patientPanel.reload();
        doctorPanel.reload();
        registrationPanel.reloadAll();
    }

    private void failStartup(String message) {
        patientPanel.setLoadFailure(message);
        doctorPanel.setLoadFailure(message);
        registrationPanel.setLoadFailure(message);
        JOptionPane.showMessageDialog(this, message, "无法连接数据库", JOptionPane.ERROR_MESSAGE);
    }

    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> {
            applyLookAndFeel();
            MainFrame frame = new MainFrame();
            frame.setVisible(true);
            // 等窗口先绘制出来，再读取数据库，避免启动时短暂空白。
            SwingUtilities.invokeLater(frame::loadInitialData);
        });
    }

    private static void applyLookAndFeel() {
        try {
            UIManager.setLookAndFeel(UIManager.getSystemLookAndFeelClassName());
        } catch (Exception ignored) {
            // 无法切换外观时继续使用 Swing 默认外观，不影响功能。
        }
    }
}
