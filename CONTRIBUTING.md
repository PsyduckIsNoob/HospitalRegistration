# 六人 Git 协作教程

## 1. M1 建立公共仓库

由组长创建一个空的 GitHub 或 Gitee 私有仓库，邀请五位成员。远程仓库不要预建 README。仅 M1 在模板根目录初始化一次。将命令中的占位地址改为自己仓库的实际地址。

```powershell
git init -b main
git add .
git update-index --chmod=+x mvnw
git status --short
git diff --cached --check
git commit -m "初始化六人协作工程与公共接口"
git remote add origin <远程仓库地址>
git push -u origin main
```

首次提交前核对没有 db.properties、IDE 缓存和 target。Git 若提示身份未配置，在当前仓库设置 `git config user.name "自己的姓名"` 和 `git config user.email "自己的邮箱"`。建议在托管平台设置 main 通过合并请求更新，由 M1 审核。

## 2. 各成员克隆同一份历史

其他成员从远程克隆，避免各自解压后分别初始化 Git。以下以 M2 为例。

```powershell
git clone <远程仓库地址> HospitalRegistration
cd HospitalRegistration
git switch -c feature/m2-doctor
.\mvnw.cmd clean verify
```

| 成员 | 分支 | 主要维护内容 |
|---|---|---|
| M1 | feature/m1-patient | patient、patient.sql、pom.xml、公共文档与集成 |
| M2 | feature/m2-doctor | doctor、doctor.sql |
| M3 | feature/m3-registration | registration、registration.sql |
| M4 | feature/m4-query | query、统计部分 A07 |
| M5 | feature/m5-common | common、db.properties.example、init.sql、sample.sql、CSV 部分 A07 |
| M6 | feature/m6-ui | ui、界面截图、界面部分 A07 |

每人维护同名 test 包和自己的验收记录。调整共享字段、接口、状态值或依赖前，先与 M1 及调用方确认。不要把其他模块代码复制到自己的包里。

## 3. 本地检查并提交

完成一个可验证的小功能就提交一次。修改过 SQL 时在本机测试库验证。M2 示例使用下面的命令。

```powershell
git status
git diff
.\mvnw.cmd clean verify
.\mvnw.cmd test-compile exec:java "-Dexec.mainClass=com.hospital.doctor.DoctorA02"
git add src/main/java/com/hospital/doctor src/test/java/com/hospital/doctor
git add sql/doctor.sql docs/acceptance/A02-M2.md
git diff --cached --check
git diff --cached
git commit -m "M2 完成医生资料维护和科室筛选"
git push -u origin feature/m2-doctor
```

如果 Db.open() 尚未实现，写明未执行的数据库测试和原因。公共模板已忽略 db.properties。运行 `git check-ignore db.properties` 可核对规则。

## 4. 同步进度与解决冲突

确认本地修改已提交，再在自己的分支执行以下命令。

```powershell
git fetch origin
git merge origin/main
```

出现冲突时用 git status 找到文件，对照两边改动，和负责人确认保留的内容，移除冲突标记。对解决后的文件逐个执行 `git add 文件路径`，再运行 `git merge --continue`。若需要回到合并前重新核对，在合并进行中用 `git merge --abort`。重新运行 verify 和本模块入口，然后 git push。不要强推 main。

## 5. 申请合并和集成

在远程仓库创建 Pull Request，源分支选自己的 feature 分支，目标选 main。填写以下内容。

- 对应的功能编号、修改的类与 SQL。
- 变更的接口、受影响的成员及迁移方式。
- 实际运行的命令、控制台结果、数据库回查和截图。
- 未完成的工作与联调依赖。

M1 审核后合并。优先合并 Db.open()，随后接入业务模块和 Swing。每次合并后在本地 main 运行 `git pull --ff-only origin main` 和 `.\mvnw.cmd clean verify`，再按需运行数据库用例。最终在空联调库检查 A01–A07 记录、三页截图、CSV 样例、项目说明与每人的答辩材料。
