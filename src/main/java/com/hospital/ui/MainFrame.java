package com.hospital.ui;

import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Dimension;
import java.awt.Font;
import javax.swing.*;

public final class MainFrame extends JFrame {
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
        add(createTabs(), BorderLayout.CENTER);
        setMinimumSize(new Dimension(960, 640));
        setSize(1100, 760);
        setLocationRelativeTo(null);
    }

    static JTabbedPane createTabs() {
        JTabbedPane tabs = new JTabbedPane();
        tabs.addTab("患者档案", new PatientPanel());
        tabs.addTab("医生资料", new DoctorPanel());
        tabs.addTab("挂号管理", new RegistrationPanel());
        return tabs;
    }

    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> new MainFrame().setVisible(true));
    }
}
