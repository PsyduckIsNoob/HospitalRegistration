# 医院门诊挂号管理系统 · 六人协作模板

JDK 17 · Maven 3.9.9 · Swing · MySQL 8 · JDBC

M1 的患者业务和 A01 已完成。M2–M5 保留可编译的接口和 TODO，数据库提供三张表及虚构样例。M6 可以直接预览三个页面，按钮在底部提示需要接入的接口，当前不会保存数据。

## 第一次运行

解压后进入有 pom.xml 的目录。安装 JDK 17，设置 JAVA_HOME，首次运行须联网下载 Maven 和依赖。Windows PowerShell 使用以下命令。

```powershell
.\mvnw.cmd -v
.\mvnw.cmd clean verify
.\mvnw.cmd compile exec:java
```

第二条编译主代码、自测代码，并在无窗口环境创建和切换三个页面，无须 MySQL。第三条打开 Swing 主窗口。macOS 或 Linux 装好 unzip 后将 `.\mvnw.cmd` 换为 `sh ./mvnw`。已安装 Maven 的同学也可使用 mvn。

在 Eclipse 中选择 File → Import → Maven → Existing Maven Projects，选中工程根目录，使用 JDK 17 和 UTF-8。运行 `com.hospital.ui.MainFrame` 的 main。运行各成员自测时同样使用工程根目录作为工作目录。

## 领取模块

先读 [接口约定](docs/API.md)、[数据库字段与脚本](docs/DATABASE.md) 和 [Git 协作教程](CONTRIBUTING.md)。在 src/main/java/com/hospital 中找自己的包，测试代码在 src/test/java/com/hospital 下的同名包。

| 成员 | 目录与任务 | 自测入口 | 验收记录模板 |
|---|---|---|---|
| M1 | [patient](src/main/java/com/hospital/patient) 患者、工程集成 | PatientA01 | [A01](docs/acceptance/A01-M1.md) |
| M2 | [doctor](src/main/java/com/hospital/doctor) 医生与科室 | DoctorA02 | [A02](docs/acceptance/A02-M2.md) |
| M3 | [registration](src/main/java/com/hospital/registration) 办理、取消、恢复 | RegistrationA03 | [A03](docs/acceptance/A03-M3.md) |
| M4 | [query](src/main/java/com/hospital/query) 列表与统计 | QueryA04、StatisticsA07 | [A04](docs/acceptance/A04-M4.md)、[A07 统计](docs/acceptance/A07-M4.md) |
| M5 | [common](src/main/java/com/hospital/common) 连接与 CSV | DatabaseA05、CsvA07 | [A05](docs/acceptance/A05-M5.md)、[A07 写入](docs/acceptance/A07-M5.md) |
| M6 | [ui](src/main/java/com/hospital/ui) 三个页面与联调 | UiA06、MainFrame | [A06](docs/acceptance/A06-M6.md)、[A07 界面](docs/acceptance/A07-M6.md) |

**建议先由 M5 完成 Db.open()**，再让 M2–M4 运行依赖连接的测试。各成员可以同时编写各自的实现。M6 先完成布局、字段解析和事件绑定，待对应 Service 完成后逐项联调。自测中的断言是起点，人工操作及剩余场景见验收模板。

## 运行自测

**M1 独立验证** 使用固定的 hospital_m1_a01 测试库。账号需有该库的建表及读写权限，若未预建空库还需建库权限。PowerShell 7 可用以下命令。M1 自测不依赖 M5。

```powershell
$env:M1_DB_USER = 'root'
$env:M1_DB_PORT = '3306'
$env:M1_DB_PASSWORD = Read-Host 'MySQL 密码' -MaskInput
try {
    .\mvnw.cmd verify -Pa01
} finally {
    Remove-Item Env:M1_DB_PASSWORD
}
```

保留了 [M1 实测记录](docs/A01.md) 和 [答辩说明](docs/M1.md)。测试用的简化挂号表只在独立库使用。

**M2–M6 联调** 按 [数据库规范](docs/DATABASE.md) 准备 hospital_registration_test。把 db.properties.example 复制为 db.properties 后填写本机信息。以下以 M2 为例，将类名替换为对应入口即可。

```powershell
.\mvnw.cmd test-compile exec:java "-Dexec.mainClass=com.hospital.doctor.DoctorA02"
```

调用尚未实现的接口会抛出带 TODO 的 UnsupportedOperationException。默认 verify 只验证编译和页面结构，A02–A07 必须在相应模块完成后逐项记录结果。
