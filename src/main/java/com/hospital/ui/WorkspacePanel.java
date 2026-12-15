package com.hospital.ui;

import java.awt.*;
import javax.swing.*;
import javax.swing.table.DefaultTableModel;

/** 三页共用的预览布局。M6 接入业务时，将各按钮替换为实际监听器。 */
abstract class WorkspacePanel extends JPanel {
    private final JLabel hint = new JLabel("界面预览 · 尚未连接业务模块，操作不会写入数据");

    WorkspacePanel() {
        super(new BorderLayout(0, 12));
        setBorder(BorderFactory.createEmptyBorder(14, 18, 14, 18));
        hint.setForeground(new Color(21, 92, 99));
        add(hint, BorderLayout.SOUTH);
    }

    JButton pending(String label, String target) {
        JButton button = new JButton(label);
        button.addActionListener(event -> hint.setText("待接入  ·  " + label + "  →  " + target));
        return button;
    }

    static JPanel row(Object... items) {
        JPanel panel = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 5));
        for (Object item : items) {
            panel.add(item instanceof String text ? new JLabel(text) : (Component) item);
        }
        return panel;
    }

    static JTable table(String... columns) {
        JTable table = new JTable(new DefaultTableModel(columns, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        });
        table.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        table.setRowHeight(28);
        table.getTableHeader().setReorderingAllowed(false);
        table.setFillsViewportHeight(true);
        return table;
    }
}
