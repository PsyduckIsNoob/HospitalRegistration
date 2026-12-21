# 组长联调与交付清单

## 2026-12-21 正式合并

六个模块在 main 完成集成。合并提交 fd9111f 保留各组员的提交历史和 A05 端口修复。883a448 将 A03 加入 TeamCheck。使用该版本的 Git 归档解压复测，构建和数据库自测均通过。

| 模块 | 合入版本 | 复核结果 |
|---|---|---|
| M1 患者与工程 | b7465d5、745393f | [A01](acceptance/A01-M1.md) 和跨模块检查通过，患者改名不影响同名患者，已取消挂号仍保护档案 |
| M2 医生 | 38be717 | [A02](acceptance/A02-M2.md) 验证同科同名、科室去重、筛选和输入校验 |
| M3 挂号 | 4d6f40b，PR #3 | [A03](acceptance/A03-M3.md) 验证办理、取消、恢复及过去日期拒绝 |
| M4 查询统计 | 6232ce6 | [A04](acceptance/A04-M4.md)、[A07 统计](acceptance/A07-M4.md) 已通过公共连接复测 |
| M5 连接与导出 | b989020、ee46264 | [A05](acceptance/A05-M5.md)、[A07 文件](acceptance/A07-M5.md) 通过。错误配置测试使用实际测试实例地址 |
| M6 界面 | 5678487，PR #2 | 本轮检查页面构建和切换。实际交互见 M6 的 [A06](acceptance/A06-M6.md)、[A07 界面](acceptance/A07-M6.md)及[三页截图](screenshots) |

## 复测方法

1. 使用 JDK 17，按[数据库说明](DATABASE.md)初始化空的 hospital_registration_test 并导入一次 sample.sql。在 db.properties 填写本机测试库连接。先执行自动化测试，再做界面增删改。
2. 运行第一条命令。若已按 [README](../README.md) 设置独立 A01 环境变量，可直接运行第二条。首次运行需要联网下载依赖。

```powershell
.\mvnw.cmd clean verify -Pteam
.\mvnw.cmd clean verify "-Pa01,team"
```

[TeamCheck](../src/test/java/com/hospital/integration/TeamCheck.java) 运行 A04、A07 统计、A02、A03、A05 和 A07 文件检查，再核对患者改名、外键、状态统计和 CSV。A05 单独提交一条虚构患者记录，重连后回查并删除。其他临时修改随事务回滚。自增 ID 可能跳号。CSV 写入 target/team-a07.csv，下一次 clean 会清理该目录。

## 复测证据

在 Windows 11、JDK 17.0.21.1、Maven 3.9.9、Connector/J 8.4.0 和全新 MySQL 8.0.46 实例上执行。详见[本轮控制台输出和 SQL 回查](evidence/main-verification.txt)。[早期联调](evidence/verification.txt)保留作对照。

| 检查 | 实际结果 |
|---|---|
| A01、A02 | 独立库两张表回滚后均为 0 行。联调库医生 ID 4 改为许二、A02A科，ID 5 保留在 A02B科，回滚后医生为 3 人 |
| A03 | 生成挂号 4，取消后恢复为同一 ID。重复挂号、重复取消、过去日期及无效关联均被拒绝 |
| A04 | 挂号顺序 3、2、1。12 月 22 日为 2、1，筛选已取消仅 2，23 日无记录 |
| A05 | 新增患者 4，重连后查回并清理。错误账号产生连接失败提示，未显示密码 |
| 跨模块 | 只修改患者 1，挂号 2 仍显示林小禾。事务内把挂号 1 改为已取消，22 日变为 0 有效、2 已取消，删除患者仍被拒绝 |
| A07 | 22 至 24 日每日合计分别为 2、0、1，共 2 有效、1 已取消。[CSV 样例](evidence/team-a07.csv)五行匹配，向目录写文件抛出 IOException |
| 测试后回查 | 联调库三张表各 3 条。挂号 1、2、3 依次为 ACTIVE、CANCELLED、ACTIVE |

## 交付前复核

- [x] 执行初始化、样例脚本和 A01 至 A05、A07 统计与文件检查。
- [x] 收到 M6 的界面验收记录、三页截图和接入正式 M3 后的复测记录。
- [ ] 收齐 M2、M5 个人答辩材料，核对其余成员说明。
- [ ] 在演示机按[演示顺序](DEFENSE.md)完整排练，检查重启、日期改动后禁用导出及覆盖确认。按课程要求准备视频或现场演示。
- [ ] 确认工作区干净、所有材料已纳入版本控制，再用以下命令打包。解压到新目录，从建表到启动复跑一遍。不要打包真实连接配置。

```powershell
git status --short
git ls-files db.properties
git archive --format=zip --prefix=HospitalRegistration/ -o ../HospitalRegistration-final.zip HEAD
```

前两条命令应无输出。若截图或报告放在仓库外，需另行纳入最终交付目录。
