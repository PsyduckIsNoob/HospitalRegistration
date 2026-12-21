# 医院门诊挂号管理系统

JDK 17 · Maven 3.9.9 · Swing · MySQL 8 · JDBC

系统面向门诊窗口。患者页维护姓名和年龄，医生页维护姓名和科室，挂号页按患者、医生和就诊日期办理、取消和查询挂号，并按日统计和导出 CSV。系统使用 Swing 客户端直连 MySQL，所有演示数据均为虚构。

六个模块已集成。查看运行截图可打开[患者档案](docs/screenshots/M6-patient.png)、[医生资料](docs/screenshots/M6-doctor.png)和[挂号管理](docs/screenshots/M6-registration.png)。

[组长联调和交付清单](docs/INTEGRATION.md) · [小组答辩与演示](docs/DEFENSE.md) · [GitHub 操作手册](docs/GITHUB.md)

## 工程结构

- `src/main/java/com/hospital` 下的 ui 负责表单、确认和刷新。patient、doctor、registration、query 按业务分包。Service 校验规则，DAO 使用 PreparedStatement 执行 SQL，record 封装结果。common 提供数据库连接和 CSV 写入。
- [sql](sql) 下的 patient 和 doctor 分别以 ID 标识患者和医生。registration 引用两个 ID，同一患者、医生、就诊日期只有一条记录。取消后保留历史，状态取 ACTIVE 或 CANCELLED。
- `src/test/java/com/hospital` 提供 Java main 自测。各成员按下表运行并保留实际结果。

## 第一次运行

进入有 pom.xml 的目录。安装 JDK 17，设置 JAVA_HOME，首次运行须联网下载 Maven 和依赖。在 Windows PowerShell 中检查环境并构建工程。此步只编译和检查页面结构，无需数据库。

```powershell
.\mvnw.cmd -v
.\mvnw.cmd clean verify
```

启动本机 MySQL 8.0.16 或更高版本。按[数据库初始化说明](docs/DATABASE.md)在 MySQL 客户端运行 `SOURCE sql/init.sql`，仅在新建的空联调库导入一次 `SOURCE sql/sample.sql`。首次配置时将 db.properties.example 复制为 db.properties，填写本机地址、用户名和密码。请勿提交 db.properties。

需要复现自动化验收时，先运行下方的组长联调命令，再操作界面。下列命令打开 Swing 主窗口。

```powershell
.\mvnw.cmd compile exec:java
```

macOS 或 Linux 装好 unzip 后将 `.\mvnw.cmd` 换为 `sh ./mvnw`。已安装 Maven 的同学也可使用 mvn。

在 Eclipse 中选择 File → Import → Maven → Existing Maven Projects，选中工程根目录，使用 JDK 17 和 UTF-8。运行 `com.hospital.ui.MainFrame` 的 main。运行各成员自测时同样使用工程根目录作为工作目录。

## 分工与验收

先读 [接口约定](docs/API.md)、[数据库字段与脚本](docs/DATABASE.md) 和 [Git 协作教程](CONTRIBUTING.md)。在 src/main/java/com/hospital 中找自己的包，测试代码在 src/test/java/com/hospital 下的同名包。

| 成员 | 目录与任务 | 自测入口 | 验收记录 |
|---|---|---|---|
| M1 | [patient](src/main/java/com/hospital/patient) 患者、工程集成 | PatientA01 | [A01](docs/acceptance/A01-M1.md) |
| M2 | [doctor](src/main/java/com/hospital/doctor) 医生与科室 | DoctorA02 | [A02](docs/acceptance/A02-M2.md) |
| M3 | [registration](src/main/java/com/hospital/registration) 办理、取消、恢复 | RegistrationA03 | [A03](docs/acceptance/A03-M3.md) |
| M4 | [query](src/main/java/com/hospital/query) 列表与统计 | QueryA04、StatisticsA07 | [A04](docs/acceptance/A04-M4.md)、[A07 统计](docs/acceptance/A07-M4.md) |
| M5 | [common](src/main/java/com/hospital/common) 连接与 CSV | DatabaseA05、CsvA07 | [A05](docs/acceptance/A05-M5.md)、[A07 写入](docs/acceptance/A07-M5.md) |
| M6 | [ui](src/main/java/com/hospital/ui) 三个页面与联调 | UiA06、MainFrame | [A06](docs/acceptance/A06-M6.md)、[A07 界面](docs/acceptance/A07-M6.md) |

组长复测的命令、输出和数据库回查见[联调记录](docs/INTEGRATION.md)。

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

**组长联调**　使用未改动的联调样例运行 `.\mvnw.cmd clean verify -Pteam`。该命令检查 A02、A03、A04、A05、A07 统计与文件，以及同名患者改名、完整外键和 CSV 内容。结果保存在 `target/team-a07.csv`。同时运行独立 A01 时设置上面的环境变量并使用 `"-Pa01,team"`。

完整的界面交互需要单独验收。按 [A06](docs/acceptance/A06-M6.md) 和 [A07](docs/acceptance/A07-M6.md) 核对确认框、列表刷新、重启后数据和文件覆盖提示。
