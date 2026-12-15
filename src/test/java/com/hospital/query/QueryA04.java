package com.hospital.query;

import com.hospital.common.DemoDatabase;
import com.hospital.registration.Registration;
import java.util.List;
import static com.hospital.common.DemoDatabase.check;

public final class QueryA04 {
    public static void main(String[] args) throws Exception {
        try (var connection = DemoDatabase.open()) {
            var service = new RegistrationQueryService(connection);
            var day = DemoDatabase.sampleStart(connection);
            check(service.search(null, null).stream().map(RegistrationView::id).toList()
                    .equals(List.of(3, 2, 1)), "默认排序错误");
            check(service.search(day, null).size() == 2, "日期筛选错误");
            check(service.search(null, Registration.ACTIVE).size() == 2, "状态筛选错误");
            var expected = new RegistrationView(2, "林小禾", "内科", "沈知行", day, Registration.CANCELLED);
            check(service.search(day, Registration.CANCELLED).equals(List.of(expected)), "组合筛选或关联信息错误");
            check(service.search(day.plusDays(1), null).isEmpty(), "无记录应返回空列表");
            System.out.println("A04 基础检查通过");
        }
    }
}
