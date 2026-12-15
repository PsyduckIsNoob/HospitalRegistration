# 医院门诊挂号管理系统 · GitHub 六人协作手册

**第一次加入小组**　登录被邀请的 GitHub 账号 → [打开本项目邀请页](https://github.com/PsyduckIsNoob/HospitalRegistration/invitations) → 确认仓库名 → 点击 **Accept invitation** → [查看代码](https://github.com/PsyduckIsNoob/HospitalRegistration)。

**已有本地工程**　先在工程根目录运行 `git status -sb`，确认分支和未提交的修改。已经克隆过的工程无需再次克隆。

[仓库首页](https://github.com/PsyduckIsNoob/HospitalRegistration) · [分支列表](https://github.com/PsyduckIsNoob/HospitalRegistration/branches) · [合并请求](https://github.com/PsyduckIsNoob/HospitalRegistration/pulls) · [GitHub 通知](https://github.com/notifications)

## 按任务查询

| 我想做什么 | 从这里开始 |
|---|---|
| 收到邀请、找不到邮件、页面显示 404 | [1 组员接受邀请](#1-组员接受邀请) |
| 邀请组员、确认谁已加入 | [2 组长管理成员](#2-组长管理成员) |
| 下载工程、登录 Git、导入 Eclipse | [3 首次克隆与运行](#3-首次克隆与运行) |
| 查自己的分支、目录和验收记录 | [4 分工与分支](#4-分工与分支) |
| 拉取最新代码、完成一次提交 | [5 日常开发](#5-日常开发) |
| 把修改交给组长、按意见修改 | [6 创建合并请求](#6-创建合并请求) |
| 审查代码、合并并同步 | [7 组长审核与合并](#7-组长审核与合并) |
| 处理冲突、撤销误暂存、排查推送失败 | [8 常见问题](#8-常见问题) |
| 查 Git 命令、在网页上寻找文件和历史 | [9 查询速查表](#9-查询速查表) |

在浏览器或编辑器中按 **Ctrl + F** 搜索错误原文、成员编号或命令。下文使用 Windows PowerShell。每次执行一条命令，遇到错误先停下排查。代码块中的 M2 是贯穿全文的示例，其他成员请使用自己的分支和路径。

## 1 组员接受邀请

### 从邮件加入

1. 登录 [GitHub](https://github.com/login)，点击右上角头像，核对用户名与发给组长的账号一致。
2. 在与该账号关联的邮箱中搜索 `HospitalRegistration`，打开 GitHub 发来的仓库邀请邮件。检查垃圾邮件和分类收件箱。
3. 点击邮件中的 **View invitation**，确认浏览器地址属于 `github.com`，仓库全名是 `PsyduckIsNoob/HospitalRegistration`。
4. 点击 **Accept invitation** 接受邀请。若页面要求登录，先登录正确账号，再重新打开邀请链接。
5. 打开[仓库首页](https://github.com/PsyduckIsNoob/HospitalRegistration)，点 **Code**，选 `main`。应能看到 `src`、`sql`、`docs` 和 `pom.xml`。再完成第 3 节的克隆。

### 没收到邮件或点开后显示 404

按顺序检查，避免重复注册或反复克隆。

| 看到的情况 | 下一步 |
|---|---|
| 没收到邮件 | 登录后试试[本项目邀请页](https://github.com/PsyduckIsNoob/HospitalRegistration/invitations)，也可以在[通知收件箱](https://github.com/notifications)中查找仓库名 |
| 浏览器里有多个账号 | 切换到组长邀请的用户名。也可以开隐私窗口，只登录该账号 |
| 邀请页无按钮，仓库首页能打开 | 可能已接受。请组长按第 2 节核对成员状态 |
| 仍是 404、邀请失效或误点拒绝 | 把 GitHub 个人主页地址发给组长核对，必要时请组长重新邀请。收到新邀请后使用最新邮件 |
| 网页能打开，克隆时提示找不到仓库 | 检查终端登录的 GitHub 账号，参见第 8 节 |

接受邀请在网页端完成。无需先安装 Git、创建同名仓库或点击 Fork。给组长发 GitHub 用户名即可，不要发送密码、验证码或访问令牌。

## 2 组长管理成员

本组已有仓库，地址为 `PsyduckIsNoob/HospitalRegistration`。组长在原工程里继续维护，无需重新执行 `git init` 或 `git remote add origin`。

1. 在仓库页进入 **Settings → Collaborators**，也可以直接打开[成员管理页](https://github.com/PsyduckIsNoob/HospitalRegistration/settings/access)。此入口需要管理权限。
2. 点击 **Add people**，输入组员的 GitHub 用户名，核对头像和个人主页，选中用户后确认发送邀请。
3. 让组员按第 1 节加入。若仍显示 **Pending**，说明邀请尚待对方处理。若目标账号有误，撤销对应邀请，再邀请正确账号。
4. 组员接受后，确认其账号已列为协作者，并请对方克隆工程。邀请页链接本身不会给未受邀用户授权。

**组内约定**　六人共用一个仓库。各自推送功能分支，由 M1 审核合并到 `main`。若当前套餐不支持私有仓库分支保护，此约定由成员共同遵守。[GitHub 分支保护说明](https://docs.github.com/en/repositories/configuring-branches-and-merges-in-your-repository/managing-protected-branches/about-protected-branches)

## 3 首次克隆与运行

### 准备环境

安装 [Git for Windows](https://git-scm.com/download/win) 和 JDK 17。重新打开 PowerShell，确认以下命令能输出版本号。

```powershell
git --version
java -version
javac -version
```

### 克隆到本地

在资源管理器里打开准备存放项目的**上一级文件夹**，右键选择“在终端中打开”。也可以在仓库首页点击绿色 **Code → HTTPS** 复制地址。

```powershell
git clone https://github.com/PsyduckIsNoob/HospitalRegistration.git
Set-Location .\HospitalRegistration
git remote -v
git status -sb
```

首次通过 HTTPS 访问时，如果 Git Credential Manager 拉起浏览器，请用受邀账号完成授权。正常情况下，`origin` 指向本组仓库，首行显示 `## main...origin/main`。若已下载 ZIP，可保留其内容，在旁边新建目录克隆仓库，再将自己改过的源码复制到个人分支。

### 设置提交署名

首次在本仓库提交前，将下方两个示例值替换成自己的信息。邮箱使用 GitHub 账号已验证的邮箱，或从 [GitHub 邮箱设置](https://github.com/settings/emails) 复制个人隐私邮箱地址。署名设置只影响当前仓库，不会切换登录账号。

```powershell
git config user.name "你的姓名或用户名"
git config user.email "你的提交邮箱"
git config --get user.name
git config --get user.email
```

### 验证工程

在包含 `pom.xml` 的目录执行。首次运行需要联网下载 Maven 和依赖。

```powershell
.\mvnw.cmd -v
.\mvnw.cmd clean verify
```

确认 Maven 使用 Java 17，末尾出现 `BUILD SUCCESS`。模板默认验证编译及三个 Swing 页面的构建和切换。各模块业务验收需另跑对应入口。

- 打开界面可执行 `.\mvnw.cmd compile exec:java`，关闭窗口后返回终端。
- Eclipse 中依次选择 **File → Import → Maven → Existing Maven Projects**，选中含 `pom.xml` 的工程根目录，再点 **Finish**。主入口为 `com.hospital.ui.MainFrame`。
- 数据库联调请读 [DATABASE.md](DATABASE.md)。只把示例配置 `db.properties.example` 放进 Git，本地 `db.properties` 自行填写。只用虚构患者数据。

## 4 分工与分支

| 成员 | 建议首个分支 | 主包及自测入口 | 记录模板 |
|---|---|---|---|
| M1 患者与集成 | `feature/m1-patient` | `patient` · PatientA01 | [A01](acceptance/A01-M1.md) |
| M2 医生资料 | `feature/m2-doctor` | `doctor` · DoctorA02 | [A02](acceptance/A02-M2.md) |
| M3 办理与取消 | `feature/m3-registration` | `registration` · RegistrationA03 | [A03](acceptance/A03-M3.md) |
| M4 查询统计 | `feature/m4-query` | `query` · QueryA04、StatisticsA07 | [A04](acceptance/A04-M4.md) · [A07](acceptance/A07-M4.md) |
| M5 连接与导出 | `feature/m5-common` | `common` · DatabaseA05、CsvA07 | [A05](acceptance/A05-M5.md) · [A07](acceptance/A07-M5.md) |
| M6 界面 | `feature/m6-ui` | `ui` · UiA06、MainFrame | [A06](acceptance/A06-M6.md) · [A07](acceptance/A07-M6.md) |

主代码在 `src/main/java/com/hospital/`，自测在 `src/test/java/com/hospital/`。改动公共方法前先对照 [API.md](API.md)，与调用方确认参数、返回值和异常处理。

**首次创建分支**　以下三种情况只选一种。切换前用 `git status` 检查是否有未提交的修改。

- 本地和远程都没有这个分支，从最新 `main` 创建。

```powershell
git switch main
git pull --ff-only origin main
git switch -c feature/m2-doctor
```

- 本地已有，直接运行 `git switch feature/m2-doctor`。
- 远程已有、本地没有，先运行 `git fetch origin`，再运行 `git switch --track origin/feature/m2-doctor`。

用 `git branch --show-current` 确认输出为个人分支，然后开始写代码。

## 5 日常开发

### 开工前同步主分支

先保存代码并检查工作区。若有未提交修改，先在自己的分支提交，或按第 8 节临时保存。以下命令假设当前分支已存在。

```powershell
git status -sb
git switch feature/m2-doctor
git fetch origin
git merge origin/main
```

`fetch` 更新本地记录的远程进度，`merge` 把主分支的新改动合入**当前个人分支**。如果出现冲突，转到第 8 节。提示 `Already up to date.` 表示已同步。

### 写完后自测

先检查编译，再运行对应业务入口。以下以 M2 为例，业务自测需要 M5 的数据库连接、测试库和 M2 实现均已就绪。

```powershell
.\mvnw.cmd clean verify
.\mvnw.cmd test-compile exec:java "-Dexec.mainClass=com.hospital.doctor.DoctorA02"
```

在本人的验收模板里记录实际输出。遇到尚未实现的 TODO 方法，写明阻塞原因和未执行的用例。M1 独立自测环境变量和其他运行方式见 [README](../README.md)。

### 只提交本次改动

```powershell
git status -sb
git diff
git add src/main/java/com/hospital/doctor src/test/java/com/hospital/doctor
git add sql/doctor.sql docs/acceptance/A02-M2.md
git diff --cached --stat
git diff --cached --check
git diff --cached
```

`git diff` 查看尚未暂存的修改。新文件要先 `git add`，再用 `git diff --cached` 查看将进入本次提交的内容。长输出按 **Q** 退出。确认没有无关文件、个人配置、密码或真实患者资料后继续。

```powershell
git commit -m "M2 实现医生姓名查询与科室筛选"
git push -u origin feature/m2-doctor
```

第一次推送用 `-u` 关联远程同名分支。同一分支再次提交后只需 `git push`。推送后可在[分支列表](https://github.com/PsyduckIsNoob/HospitalRegistration/branches)核对分支和最后一条提交。

## 6 创建合并请求

Pull Request（PR）用于请组长审查个人分支，并决定是否合入主分支。

1. 推送后打开仓库首页，点击 **Compare & pull request**。若没有横幅，打开 [Pull requests → New pull request](https://github.com/PsyduckIsNoob/HospitalRegistration/compare)。
2. 选择 **base = main** 和 **compare = feature/m2-doctor**。左侧是接收改动的分支，右侧是交出改动的分支。
3. 向下检查文件列表，确认只包含本次任务。标题可写 `[M2][D01] 实现医生查询与科室筛选`。
4. 按下面的模板填写说明。可以在 **Reviewers** 中选择组长。仍在开发时可建草稿，完成后点击 **Ready for review**。
5. 点击 **Create pull request**，复制 PR 网址给组长。只有状态变成 **Merged** 后，代码才进入目标分支。

```markdown
## 修改范围
- 需求编号和功能
- 变更的文件、接口或数据库脚本

## 验证情况
- 执行过的命令和实际输出
- 自测记录路径或截图
- 未执行的用例和原因

## 需要配合
- 受影响的成员
- 合并前后需要执行的 SQL 或配置变更
```

组长要求修改时，继续在同一分支更改、暂存、提交、推送。新提交会进入现有 PR，回复对应评论并申请复查即可。

## 7 组长审核与合并

### 网页审查

打开[待审核的 PR](https://github.com/PsyduckIsNoob/HospitalRegistration/pulls)，核对源分支及目标分支。

- **Conversation** 查看范围、验收记录及待协调事项。
- **Commits** 查看提交历史，确认修改目的清楚。
- **Files changed** 对照 [API](API.md) 和 [数据库规范](DATABASE.md)，检查接口签名、SQL 参数绑定、外键、异常处理、密码和无关改动。点击行号旁的加号可以逐行评论。
- **Checks** 仅在配置了自动检查时才有对应结果。无结果时仍需核对本地构建和业务自测。

### 本地复验

在自己的工作区干净时执行。下面以 M2 为例。临时切换到远程提交，只运行检查，不在该状态下编写和提交新代码。

```powershell
git status -sb
git fetch origin
git switch --detach origin/feature/m2-doctor
.\mvnw.cmd clean verify
```

按 PR 说明运行相应场景，记录结果。复验后用 `git switch main` 返回。若组员又推送了新提交，重新检查最新版本。

### 给出结论

1. 在 **Files changed → Review changes** 中选 **Comment** 留言、**Request changes** 要求修改或 **Approve** 表示同意。
2. 确认检查完成、无冲突后，在 PR 页面点 **Merge pull request → Confirm merge**。若仓库启用了其他合并方式，按页面显示确认。
3. 确认 PR 显示 **Merged**，然后同步本地主分支并再次编译。

```powershell
git switch main
git pull --ff-only origin main
.\mvnw.cmd clean verify
```

通知仍在开发的成员按第 5 节同步。已合并的任务若有新需求，从更新后的 `main` 建新分支，例如 `feature/m2-doctor-validation`。

## 8 常见问题

### 合并冲突怎么办

若在个人分支执行 `git merge origin/main` 后提示 `CONFLICT`，先运行 `git status` 查看冲突文件。例如下面的 `pom.xml` 两边修改了同一行。左侧行号只用来说明位置，实际文件中没有这些编号。

```text
1  <<<<<<< HEAD
2  当前个人分支的内容
3  =======
4  来自 origin/main 的内容
5  >>>>>>> origin/main
```

与相关负责人确认最终内容，编辑文件并删除三行标记。解决所有文件后，逐项暂存并检查。示例仅适用于 `pom.xml` 存在冲突的情况。

```powershell
git add pom.xml
git status
git diff --cached --check
.\mvnw.cmd clean verify
git merge --continue
git push
```

若需要放弃这次尚未完成的合并，在确认原有修改已妥善保存后运行 `git merge --abort`。若正在执行其他 Git 操作，先根据 `git status` 的提示判断当前状态。

### 改错分支或暂存错文件

| 情况 | 操作 |
|---|---|
| 在 main 写了代码，尚未提交，目标分支还不存在 | 运行 `git switch -c feature/m2-doctor`，再用 `git status` 确认改动跟随到了新分支 |
| 改动尚未完成，需要暂时切换分支 | `git stash push -u -m "临时保存医生模块"`。回到原分支后先用 `git stash list` 核对，再用 `git stash apply` 恢复最近一份 |
| 不小心暂存了 pom.xml | `git restore --staged pom.xml` 取消暂存，保留工作区修改 |
| main 已有误提交，尚未推送 | 先执行 `git branch backup/local-work` 给当前提交保留引用，暂停推送，和组长核对 `git log --oneline origin/main..HEAD` |
| 密码或令牌已推送 | 立即撤销或更换凭据，并告知组长处理历史记录。仅删除最新文件不能清除历史中的秘密 |

### 按错误原文定位

| 提示或现象 | 排查方法 |
|---|---|
| `Repository not found` 或 404 | 核对登录账号、邀请状态和仓库名。先确认网页能打开，再用 `git remote -v` 检查地址 |
| `Permission denied` 或 403 | 确认有写权限，检查 Git 使用的账号。HTTPS 登录时用受邀账号完成浏览器授权 |
| `not a git repository` | 进入克隆所得、含 .git 的目录。普通 ZIP 解压目录没有 Git 历史 |
| `remote origin already exists` | 运行 `git remote -v`。地址正确时跳过添加远程仓库的步骤 |
| `a branch named ... already exists` | 去掉 `-c`，用 `git switch 分支名` 切换已有分支 |
| `non-fast-forward` 或推送被拒 | 在个人分支先执行 `git fetch origin`，核对 `git log --oneline --left-right HEAD...origin/feature/m2-doctor`。确认是同一任务后合入远程个人分支，再测试并推送。不要强推 |
| `Your local changes ... would be overwritten` | 先提交或临时保存修改，再切换或更新 |
| `There isn’t anything to compare` | 确认 base 和 compare 不同，核对是否已经提交并推送、该改动是否已合入 main |
| `JAVA_HOME`、找不到 java 或 mvnw.cmd | 检查 JDK 17，重新打开终端，确认当前目录中存在 pom.xml 和 mvnw.cmd |
| `UnsupportedOperationException: TODO` | 查看消息中的成员编号与待实现方法。记录未完成的联调依赖 |

## 9 查询速查表

| 想知道什么 | 命令或网页入口 |
|---|---|
| 我在哪个分支，改了哪些文件 | `git status -sb` |
| 远程仓库地址是什么 | `git remote -v` |
| 本地和远程有哪些分支 | `git branch -a` |
| 最近有哪些提交 | `git log --oneline --graph --decorate -15` |
| 本次分支相对主分支修改了什么 | 先 `git fetch origin`，再 `git diff --stat origin/main...HEAD` |
| 哪些提交还没有进入主分支 | `git log --oneline origin/main..HEAD` |
| 某个文件由谁改过 | 在 GitHub 打开文件，点 **History** 看提交，点 **Blame** 看各行最近修改 |
| 如何查找仓库文件 | 从 **Code** 页点 **Go to file**，输入文件名，例如 `PatientService.java` |
| 如何查已合并的 PR | [查看已合并请求](https://github.com/PsyduckIsNoob/HospitalRegistration/pulls?q=is%3Apr+is%3Amerged) |
| 如何确认本地密码文件已忽略 | `git check-ignore db.properties` 应打印路径，同时 `git ls-files db.properties` 应无输出 |

### 进一步查询

- 邀请成员与权限可查 [GitHub 个人仓库协作者管理](https://docs.github.com/zh/repositories/managing-your-repositorys-settings-and-features/repository-access-and-collaboration)。
- Windows 登录与授权可查 [GitHub 凭据管理](https://docs.github.com/zh/get-started/git-basics/caching-your-github-credentials-in-git)。
- 审核流程可查 GitHub 的[创建拉取请求](https://docs.github.com/zh/pull-requests/how-tos/create-pull-requests/creating-a-pull-request)和[合并拉取请求](https://docs.github.com/zh/pull-requests/how-tos/merge-and-close-pull-requests/merging-a-pull-request)。
- 如需为另一组新建空仓库并上传已有工程，参考[组内协作约定](../CONTRIBUTING.md)和[首次上传本地代码](https://docs.github.com/zh/migrations/importing-source-code/using-the-command-line-to-import-source-code/adding-locally-hosted-code-to-github)。
