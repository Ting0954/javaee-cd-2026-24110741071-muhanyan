# AI_LOG —— AI 辅助开发日志

| 项目 | 内容 |
|---|---|
| 项目名称 | 班级学生成绩管理系统（Grade Management System） |
| 课程 | Java EE 课程设计 |
| 日期区间 | 2026-10-29 |
| AI 工具 | 豆包（Doubao）AI 助手（对话式代码生成与排障） |
| 记录人 | 母函嫣（2024级软件工程2班，学号 24110741071） |

---

## 一、AI 使用声明

1. 本项目在开发过程中使用了对话式 AI 助手辅助，主要用途为：**框架选型建议、代码骨架生成、报错原因分析、文档初稿整理**。
2. AI 产出的代码**全部在本机真实环境（IntelliJ IDEA 2025.2.5 + JDK 1.8 + MySQL 5.6）中编译、启动、并通过浏览器访问验证**后才保留，未经过验证的代码未进入仓库。
3. 涉及业务规则（总评权重、及格线、排名规则、统计口径）的判断由本人确认，AI 仅按确认结果实现。
4. 所有环境问题（依赖下载、JDK 版本、数据库连接、外键报错）均由本人实际操作复现并解决，AI 提供排查方向。
5. 本文档记录真实发生的过程，包括 AI 给出但**未被采用**或**返工**的方案，不做美化。

---

## 二、开发阶段记录

### 阶段 0：技术栈与框架确认

| 项 | 内容 |
|---|---|
| 我的诉求 | 用 IDEA 做课程要求的成绩管理系统，本机只有 JDK 1.8，需要能跑起来 |
| AI 提供 | 给出 Spring Boot 2.7.18 + MyBatis + MySQL + Thymeleaf 方案，说明 Spring Boot 3.x 需 JDK 17 故不可用；给出 15 步开发路线图 |
| 我的处理 | 确认技术栈；约定"每步给可直接运行的完整代码，不让我自己拼" |
| 结果 | 形成《框架设计方案》，后续按路线图推进 |

### 阶段 1：创建 Spring Boot 项目

| 项 | 内容 |
|---|---|
| 任务 | 建 Maven 工程，写 `pom.xml`、启动类、`application.yml`、`HelloController`、`.gitignore` |
| AI 提供 | 完整文件内容 |
| 遇到的问题 | ① Maven 依赖下载失败；② 启动报"找不到或无法加载主类 `com.grade.GradeManagementApplication`" |
| 排查与解决 | ① AI 建议配置阿里云镜像，本人在 `C:\Users\Ting\.m2\settings.xml` 添加 mirror；个别依赖仍失败时，按 AI 给的坐标从阿里云仓库手动下载 jar + pom 放入本地仓库。② AI 分析为 `src/main/java` 未被标记为 Source Root 且项目 SDK 用错；本人右键标记源码根目录、删除 `.idea` 与 `*.iml` 重置项目后解决 |
| 验证 | 浏览器访问 `http://localhost:8080/` 显示"成绩管理系统已启动成功！Spring Boot 2.7 运行正常。" |
| 结果 | 通过 |

### 阶段 2：数据库建库建表

| 项 | 内容 |
|---|---|
| 任务 | 设计 8 张表并写 `sql/init.sql`（含初始数据） |
| AI 提供 | 建库建表语句、外键、唯一索引、初始数据 |
| 我的处理 | 在 MySQL Workbench 执行 |
| 遇到的问题 | ① root/root 连接被拒；② 重复执行报 `ERROR 1217`（外键约束冲突） |
| 排查与解决 | ① AI 提示本机 MySQL 实际密码为 `123456`，改用后连通；② AI 指出需先 `DROP DATABASE IF EXISTS grade_management` 再执行，本人补上后成功 |
| 验证 | Workbench 显示 8 张表创建成功，初始数据可查询 |
| 结果 | 通过 |

### 阶段 3：实体类与持久层

| 项 | 内容 |
|---|---|
| 任务 | 8 个实体类、8 个 Mapper 接口与 XML、数据库自检接口 `/db/check` |
| AI 提供 | 实体与 Mapper 代码、`map-underscore-to-camel-case` 配置 |
| 遇到的问题 | Lombok 编译崩溃，报 `TypeTag::UNKNOWN` |
| 排查与解决 | AI 判断为 IDEA 使用了 JDK 25 导致 Lombok 注解处理器不兼容；本人把项目 SDK 切到 `D:\jdk1.8.0`（Temurin 1.8.0_504）后恢复正常 |
| 验证 | 访问 `/db/check` 返回各表记录数 |
| 结果 | 通过 |

### 阶段 4：登录与角色权限

| 项 | 内容 |
|---|---|
| 任务 | BCrypt 密码、登录拦截器、角色拦截器、三套角色首页 |
| AI 提供 | `UserService`、`LoginInterceptor`、`RoleInterceptor`、`WebConfig`、`DataInitializer`（启动时把初始明文密码迁移为 BCrypt）、`login.html` 与三个 home 页面 |
| 我的处理 | 依次用 admin / t001 / s001 登录，确认跳转与权限拦截 |
| 验证 | 三角色均能登录并按角色进入对应首页；未登录访问受保护路径被重定向到登录页 |
| 结果 | 通过 |

### 阶段 5：教师成绩录入

| 项 | 内容 |
|---|---|
| 任务 | 选择课程/班级/学期 → 载入学生 → 录入三项成绩 → 保存 |
| AI 提供 | `ScoreEntryItem`、`ScoreService`、`TeacherScoreController`、`scoreSelect.html`、`scoreList.html` |
| 我的处理 | 用 t001 登录，选择"数据结构 / 软件工程2班 / 2026-2027-1"录入并保存 |
| 验证 | 成绩入库，重新进入页面能回显已录分数 |
| 结果 | 通过 |

### 阶段 6：学生成绩查询

| 项 | 内容 |
|---|---|
| 任务 | 学生只能查看本人成绩 |
| AI 提供 | `ScoreViewItem`、`StudentScoreController`、`student/scoreList.html` |
| 我的处理 | 用 s001 登录查看 |
| 安全设计 | 学生 ID 取自 Session，**不接受 URL 传参**，从代码层面防止越权查询 |
| 结果 | 通过 |

### 阶段 7：平均分与及格率统计

| 项 | 内容 |
|---|---|
| 任务 | 按课程+班级+学期统计平均分、及格率 |
| AI 提供 | `StatsResult`、`StatsService.compute`、`TeacherStatsController`、统计选择页与结果页 |
| 我的处理 | 录入部分成绩后查看统计，核对人数、平均分、及格率是否与手算一致 |
| 结果 | 通过（本人确认 "OK"） |

### 阶段 8：班级/课程/学期管理

| 项 | 内容 |
|---|---|
| 任务 | 管理员对三类基础数据增删改查 |
| AI 提供 | `AdminBaseService`、`AdminBaseDataController`、三个管理页面 |
| 我的处理 | 用 admin 登录，分别进入班级、课程、学期三个管理页，执行新增、修改、删除操作并刷新确认数据变化 |
| 结果 | 已验证通过 |

### 阶段 9：权重折算与排名

| 项 | 内容 |
|---|---|
| 任务 | 按 `sys_config` 权重算总评，算班级排名并入库 |
| AI 提供 | `StatsService.refreshRankAndPass`，由 `ScoreService.saveScores` 保存后自动调用；`ScoreViewItem` 增加总评/排名/及格字段；学生页增加三列 |
| 我的处理 | 核对总评 = 平时×0.3 + 期中×0.3 + 期末×0.4，排名按总评降序且并列不跳号 |
| 验证 | 手工计算比对页面结果一致 |
| 结果 | 通过 |

### 阶段 10：批量导入导出

| 项 | 内容 |
|---|---|
| 任务 | 成绩批量导入与导出 |
| AI 提供 | 初版方案使用 Apache POI 操作 xlsx |
| 我的决策 | **未采用 POI**：项目已能运行，新增 POI 会引入多个依赖，本机此前已多次出现依赖下载失败。改为 CSV 方案，Excel 可直接打开，零新增依赖 |
| 最终实现 | `ScoreService.importScores`（按学号匹配，存在则更新、不存在则插入）、`/export`（UTF-8 BOM 防 Excel 中文乱码）、`scoreImport.html` |
| 验证 | 导出文件用 Excel 打开中文正常；修改后重新导入，成绩被正确更新 |
| 结果 | 通过 |

### 阶段 11：ECharts 可视化

| 项 | 内容 |
|---|---|
| 任务 | 统计页加图表 |
| AI 提供 | `statsView.html` 增加分数段柱状图与及格情况饼图，CDN 引入 ECharts 5 |
| 我的处理 | 浏览器查看渲染效果，确认数据与统计表一致 |
| 结果 | 通过 |

### 阶段 12：成绩预警与补考管理

| 项 | 内容 |
|---|---|
| 任务 | 自动列出总评不及格学生，登记补考状态 |
| AI 提供 | `MakeupItem`、`ScoreService.getMakeupList` / `updateMakeupStatus`、`TeacherMakeupController`、两个页面 |
| 我的处理 | 造一个不及格成绩，确认出现在预警名单，修改补考状态后保存生效 |
| 结果 | 通过 |

### 阶段 13：界面美化（经历一次返工）

| 项 | 内容 |
|---|---|
| 任务 | 统一各页面视觉风格 |
| 第一次产出 | AI 给了一版基础 CSS |
| 我的反馈 | "还是很丑" |
| 第二次产出 | AI 重写 `static/css/style.css`：渐变吸顶导航、hero 横幅、图标化菜单卡片网格、圆角卡片、状态徽章、数据卡、图表卡、渐变按钮，并引入 Font Awesome 6.5.1 |
| 我的处理 | 逐页查看效果 |
| 结果 | 通过（本次为真实返工，如实记录） |

### 阶段 14：代码上传 GitHub

| 项 | 内容 |
|---|---|
| 任务 | 按课程要求把代码推到老师指定的仓库 |
| 遇到的问题 | ① 本机未安装 Git；② `github.com` 直连超时；③ 未认证调用 GitHub API 返回 403 限流 |
| 我的决策 | 不安装 Git，改用 GitHub 网页"上传文件"完成首轮上传 |
| 进一步需求 | 课程仓库要求提交到指定地址 `Ting0954/javaee-cd-2026-24110741071-muhanyan` |
| 最终方案 | 使用 GitHub REST API（Git Data API：blobs → trees → commits → 更新 ref）批量上传，避免逐文件点选 |
| 上传范围 | 66 个文件，排除 `target/`、`.idea/`、`*.iml`；一次提交完成 |
| 验证 | 调用 API 递归读取仓库树，确认 66 个 blob 全部存在；抽查 `pom.xml`、`sql/init.sql`、`README.md`、启动类、`application.yml` 内容正确；仓库页面返回 HTTP 200 |
| 结果 | 通过 |

### 阶段 15：与同学互相验证可运行性

| 项 | 内容 |
|---|---|
| 任务 | 老师要求"找一个人，把她的仓库配置到我的环境里要能跑"，用于互相验证可移植性 |
| 对方项目 | `grade-system/grade-system`（Servlet 4.0 + JSP + JSTL + JDBC + Jetty） |
| 我的操作 | 下载 ZIP → 解压 → 读 `pom.xml` 与 `db.properties` → 执行对方 `sql/init.sql` → IDEA 打开并运行 `mvn jetty:run` |
| 遇到的问题 | 用 `source` 加 Windows 路径执行 SQL 报 `Unknown command '\U'` |
| 解决 | 改为命令行重定向方式 `mysql ... < file.sql` 执行成功，建出 5 张表与 12 个账号 |
| 验证 | 控制台出现 `Started Jetty Server`，浏览器访问 `http://localhost:8081/grade-system/` 可正常打开登录页 |
| 结果 | 通过（我这边跑通对方项目） |

---

## 三、AI 给出但未采用 / 被调整的方案

| 方案 | 决策 | 原因 |
|---|---|---|
| Spring Boot 3.x | 不采用 | 本机 JDK 1.8，3.x 要求 JDK 17 |
| Apache POI 操作 Excel | 改为 CSV | 依赖体积大、下载易失败；CSV 同样能被 Excel 直接打开 |
| 安装 Git 后用命令行推送 | 改为网页 / API 上传 | 本机未装 Git，且 GitHub 直连不稳定 |
| 使用 Gitee 作为托管 | 最终仍用 GitHub | 老师指定提交到 GitHub 课程仓库 |
| 安装虚拟机并部署 | 未采用 | 老师实际要求是"能在别人环境跑通"，同学互跑即可验证；虚拟机在"稍后安装操作系统"步骤停止，未继续 |
| 部署到 Railway 生成公网地址 | 暂缓 | 老师后续要求改为互评验证，部署需求优先级下调 |

---

## 四、人工核对清单（AI 产出后本人实际执行）

- [x] 每一步代码在本机 IDEA 编译通过、无报错
- [x] 应用能在 8080 端口正常启动
- [x] 三角色账号分别登录并验证权限隔离
- [x] 成绩录入 → 总评 → 排名 → 统计全链路手算比对
- [x] 导出 CSV 用 Excel 打开确认中文不乱码
- [x] 导入 CSV 确认更新已有记录
- [x] 预警名单与补考状态保存
- [x] 管理员端班级/课程/学期增删改查
- [x] 数据库 8 张表结构与文档一一核对
- [x] 仓库 66 个文件完整性抽查
- [x] 同学项目在本机跑通（互评要求）

---

## 五、结论

AI 在本项目中承担的是**编码助理与排障顾问**的角色：提供代码骨架、定位报错原因、整理文档初稿。技术选型受本机真实环境（JDK 1.8、MySQL 5.6）约束，最终方案是**在多次失败后逐步收敛**的结果（如放弃 POI、放弃 Git 命令行、返工一次 UI）。所有交付代码均在本人机器上真实验证过。
