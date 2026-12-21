package com.hospital.ui;

import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Component;
import java.awt.FlowLayout;
import java.awt.Font;
import java.sql.SQLException;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.time.format.DateTimeParseException;
import java.util.function.Function;
import javax.swing.BorderFactory;
import javax.swing.DefaultListCellRenderer;
import javax.swing.JComboBox;
import javax.swing.JLabel;
import javax.swing.JList;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JTable;
import javax.swing.ListSelectionModel;
import javax.swing.border.TitledBorder;
import javax.swing.table.DefaultTableModel;

/**
 * 三个业务页面共用的界面基础：表格、状态栏、提示框、下拉显示与日期解析。
 * 子类只负责表单取值、调用 Service 和刷新界面。
 */
abstract class WorkspacePanel extends JPanel {
    static final Color BRAND = new Color(19, 81, 87);

    private static final Color OK = new Color(15, 118, 110);
    private static final Color ERROR = new Color(180, 35, 24);
    private static final Color NEUTRAL = new Color(71, 85, 105);
    private static final Color LINE = new Color(203, 213, 225);
    private static final DateTimeFormatter DATE = DateTimeFormatter.ISO_LOCAL_DATE;

    private final JLabel status = new JLabel("就绪");

    WorkspacePanel() {
        super(new BorderLayout(0, 10));
        setBorder(BorderFactory.createEmptyBorder(12, 16, 10, 16));
        status.setForeground(NEUTRAL);
        status.setBorder(BorderFactory.createEmptyBorder(0, 4, 0, 4));
        add(status, BorderLayout.SOUTH);
    }

    /* ---------------- 状态栏：成功绿色、普通灰色、失败红色 ---------------- */

    final void statusOk(String message) {
        showStatus(message, OK);
    }

    final void statusInfo(String message) {
        showStatus(message, NEUTRAL);
    }

    final void statusError(String message) {
        showStatus("操作未完成：" + text(message), ERROR);
    }

    /** 失败状态（不弹窗、不加前缀）：用于启动加载、后台刷新或“操作成功但列表刷新失败”等场景。 */
    final void statusFailure(String message) {
        showStatus(text(message), ERROR);
    }

    /** 启动或后台刷新失败时只改状态栏，不弹窗打断用户。 */
    final void setLoadFailure(String message) {
        showStatus(text(message), ERROR);
    }

    private void showStatus(String message, Color color) {
        status.setForeground(color);
        status.setText(text(message));
    }

    /* ---------------- 提示框 ---------------- */

    /** 业务或输入错误：弹出原因并保留表单内容，用户修改后可以继续提交。 */
    final void showError(String message) {
        String value = text(message);
        statusError(value);
        JOptionPane.showMessageDialog(this, value, "操作未完成", JOptionPane.WARNING_MESSAGE);
    }

    final void showInfo(String message, String title) {
        JOptionPane.showMessageDialog(this, message, title, JOptionPane.INFORMATION_MESSAGE);
    }

    final boolean confirm(String message, String title) {
        return JOptionPane.showConfirmDialog(this, message, title, JOptionPane.YES_NO_OPTION,
                JOptionPane.WARNING_MESSAGE) == JOptionPane.YES_OPTION;
    }

    /** JDBC 异常：保留原始原因，同时给出可以检查的方向。 */
    final void showSqlError(SQLException ex) {
        showError("数据库操作失败：" + text(ex.getMessage())
                + "\n请检查 MySQL 服务、db.properties 配置和表结构后重试。");
    }

    /** 兜底处理未预期的运行时异常，避免事件线程直接抛出而界面毫无反馈。 */
    final void showUnexpected(RuntimeException ex) {
        String detail = ex.getMessage() == null || ex.getMessage().isBlank()
                ? ex.getClass().getSimpleName() : ex.getMessage();
        showError("操作未完成：" + detail);
    }

    private static String text(String message) {
        return message == null || message.isBlank() ? "未提供详细原因" : message;
    }

    /* ---------------- 布局与表格工具 ---------------- */

    /** 一行控件：字符串生成 JLabel，其余对象按组件添加。 */
    static JPanel row(Object... items) {
        JPanel panel = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 5));
        for (Object item : items) {
            panel.add(item instanceof String text ? new JLabel(text) : (Component) item);
        }
        return panel;
    }

    /** 带标题的分组框，用于区分“办理挂号”“挂号记录”“按日统计”等区域。 */
    static JPanel section(String title, Component content) {
        JPanel panel = new JPanel(new BorderLayout());
        panel.setBorder(BorderFactory.createTitledBorder(
                BorderFactory.createLineBorder(LINE), title,
                TitledBorder.LEFT, TitledBorder.TOP,
                new JLabel().getFont().deriveFont(Font.BOLD, 13f), BRAND));
        panel.add(content, BorderLayout.CENTER);
        return panel;
    }

    /** 只读表格：一次选中一行，不自动排序（保持业务规定的降序或升序）。 */
    static JTable table(String... columns) {
        JTable table = new JTable(new DefaultTableModel(columns, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        });
        table.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        table.setRowHeight(28);
        table.setFillsViewportHeight(true);
        table.getTableHeader().setReorderingAllowed(false);
        table.getTableHeader().setFont(table.getFont().deriveFont(Font.BOLD));
        return table;
    }

    static DefaultTableModel model(JTable table) {
        return (DefaultTableModel) table.getModel();
    }

    static void clear(JTable table) {
        model(table).setRowCount(0);
    }

    /* ---------------- 下拉框与日期 ---------------- */

    /** 下拉框显示“姓名（ID 数字）”，同名记录仍能按 ID 区分；未选择时显示“请选择”。 */
    @SuppressWarnings("unchecked")
    static <T> void setRenderer(JComboBox<T> combo, Function<T, String> label) {
        combo.setRenderer(new DefaultListCellRenderer() {
            @Override
            public Component getListCellRendererComponent(JList<?> list, Object value, int index,
                                                          boolean isSelected, boolean cellHasFocus) {
                super.getListCellRendererComponent(list, value, index, isSelected, cellHasFocus);
                setText(value == null ? "请选择" : label.apply((T) value));
                return this;
            }
        });
    }

    /**
     * 严格按 yyyy-MM-dd 解析日期。optional 为 true 时空文本返回 null。
     * 格式不符、空值或日期不存在（如 2026-02-30）抛出带字段名的 IllegalArgumentException。
     */
    static LocalDate parseDate(String text, String field, boolean optional) {
        String value = text == null ? "" : text.trim();
        if (value.isEmpty()) {
            if (optional) {
                return null;
            }
            throw new IllegalArgumentException(field + "不能为空，请按 yyyy-MM-dd 填写");
        }
        try {
            return LocalDate.parse(value, DATE);
        } catch (DateTimeParseException ex) {
            throw new IllegalArgumentException(field + "格式不正确，请按 yyyy-MM-dd 填写（例如 "
                    + LocalDate.now() + "）");
        }
    }
}
