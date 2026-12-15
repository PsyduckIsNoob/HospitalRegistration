package com.hospital.ui;

import javax.swing.SwingUtilities;
import java.util.List;

/** --check 仅检查页面构建。完整 A06 需人工操作。 */
public final class UiA06 {
    public static void main(String[] args) throws Exception {
        SwingUtilities.invokeAndWait(() -> {
            var tabs = MainFrame.createTabs();
            var classes = List.of(PatientPanel.class, DoctorPanel.class, RegistrationPanel.class);
            if (tabs.getTabCount() != classes.size()) {
                throw new AssertionError("应包含三个页面");
            }
            for (int i = 0; i < classes.size(); i++) {
                tabs.setSelectedIndex(i);
                if (!classes.get(i).isInstance(tabs.getSelectedComponent())) {
                    throw new AssertionError("页面顺序或类型不正确");
                }
            }
        });
        System.out.println("三个页面构建和切换检查通过。A06 业务联调待人工验收。");
        if (!List.of(args).contains("--check")) {
            MainFrame.main(args);
        }
    }
}
