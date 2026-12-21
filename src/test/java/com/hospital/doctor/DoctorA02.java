package com.hospital.doctor;

import com.hospital.common.DemoDatabase;
import java.sql.SQLException;
import java.util.Collections;
import java.util.List;

import static com.hospital.common.DemoDatabase.check;

/** 仅在联调测试库运行。所有新增和修改均在同一事务中回滚。 */
public final class DoctorA02 {
    public static void main(String[] args) throws Exception {
        try (var connection = DemoDatabase.open()) {
            connection.setAutoCommit(false);
            var service = new DoctorService(connection);
            List<Doctor> before = service.search(null);
            try {
                check(service.search("　 ").equals(before), "空白查询应返回全部医生");
                Doctor first = service.add("　许一 ", " A02B科 ");
                Doctor other = service.add("许一", "A02B科");
                check(first.id() > 0 && first.id() < other.id(), "未返回不同的自增 ID");
                check(first.equals(new Doctor(first.id(), "许一", "A02B科")), "首尾空白未去除");
                var matches = service.search(" 一 ");
                check(matches.contains(first) && matches.indexOf(first) < matches.indexOf(other),
                        "姓名子串匹配或同名医生排序错误");
                System.out.println("同科同名新增与查询通过：" + first + "，" + other);

                service.update(first.id(), " 许二 ", "　A02A科 ");
                service.update(first.id(), "许二", "A02A科");
                var changed = new Doctor(first.id(), "许二", "A02A科");
                var departments = service.getDepartments();
                check(Collections.frequency(departments, "A02B科") == 1
                        && Collections.frequency(departments, "A02A科") == 1
                        && departments.indexOf("A02A科") < departments.indexOf("A02B科"), "科室去重或排序错误");
                var doctors = service.findByDepartment(" A02B科 ");
                check(doctors.contains(other) && !doctors.contains(first)
                        && doctors.stream().allMatch(d -> d.department().equals("A02B科")),
                        "修改影响同名医生或筛选混入其他科室");
                check(service.findByDepartment("A02A科").contains(changed)
                        && !service.findByDepartment("A02").contains(changed), "未按新科室精确匹配");
                check(service.search("许二").contains(changed) && service.search("空".repeat(31)).isEmpty(),
                        "修改后的姓名查询或空结果处理错误");
                System.out.println("按 ID 修改、同值保存与科室查询通过：" + changed + "，科室=" + departments);

                Doctor special = service.add("许%_三", "A02B科");
                for (String key : List.of("%", "_")) {
                    var result = service.search(key);
                    check(result.contains(special) && result.stream().allMatch(d -> d.name().contains(key)),
                            "姓名中的特殊字符应按字面匹配");
                }
                var sameDept = service.findByDepartment("A02B科");
                check(sameDept.indexOf(other) >= 0 && sameDept.indexOf(other) < sameDept.indexOf(special),
                        "同科医生未按 ID 升序");
                check(Collections.frequency(service.getDepartments(), "A02B科") == 1, "同科多位医生时科室重复");
                String limit = "𠮷".repeat(30);
                Doctor boundary = service.add(limit, limit);
                check(service.findByDepartment(limit).contains(boundary), "30 字符边界保存失败");
                System.out.println("字面搜索、同科排序和 30 个 Unicode 字符回查通过");

                var snapshot = service.search(null);
                for (String bad : new String[]{null, "", "　 \t", limit + "字"}) {
                    expectInvalid(() -> service.add(bad, "内科"));
                    expectInvalid(() -> service.add("许三", bad));
                    expectInvalid(() -> service.update(first.id(), bad, "内科"));
                    expectInvalid(() -> service.update(first.id(), "许三", bad));
                }
                expectInvalid(() -> service.update(0, "许三", "内科"));
                // 新增后回滚到保存点，取得一个确定不存在的正 ID。
                var point = connection.setSavepoint();
                int missingId = service.add("临时医生", "临时科").id();
                connection.rollback(point);
                expectInvalid(() -> service.update(missingId, "许三", "内科"));
                check(snapshot.equals(service.search(null)), "非法输入改变了医生表");
                System.out.println("16 组非法姓名或科室、无效 ID 和不存在的 ID 均被拒绝，回查无变化");
            } finally {
                connection.rollback();
            }
            check(before.equals(service.search(null)), "回滚后医生资料与初始数据不一致");
            System.out.println("A02 通过，回滚后医生记录与初始 " + before.size() + " 条一致");
        }
    }

    @FunctionalInterface
    private interface SqlAction {
        void run() throws SQLException;
    }

    private static void expectInvalid(SqlAction action) throws SQLException {
        try {
            action.run();
            throw new AssertionError("应拒绝非法输入");
        } catch (IllegalArgumentException expected) {
            check(expected.getMessage() != null && !expected.getMessage().isBlank(), "缺少错误提示");
        }
    }
}
