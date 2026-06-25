# 创新创业学院学科竞赛管理系统

## 项目简介

本项目是一个面向高校创新创业学院的学科竞赛管理系统，包含 Spring Boot 后端 API 服务和 Vue 3 前端管理界面。系统围绕竞赛目录维护、年度竞赛发布、学生获奖申报、审核教师审批、管理员汇总统计等业务展开，同时支持目录内竞赛申报和系统外获奖申报。

当前项目已实现三类角色：

- 管理员：维护竞赛库、年度竞赛、学院专业、指导教师、数据字典、用户账号，审核系统外奖项，查看获奖汇总、统计图表和操作日志。
- 学生：注册登录、维护个人信息、查看可申报竞赛、新建/编辑/提交/撤回申报，支持个人赛、团队赛和系统外奖项申报。
- 审核教师：查看自己负责的年度竞赛和申报列表，审核通过/驳回学生申报，导出审核数据。

## 技术栈

### 后端

- Java 17
- Spring Boot 3.2.1
- Spring Security + JWT
- MyBatis-Plus 3.5.5
- MySQL 8
- Redis
- EasyExcel 3.3.3
- SpringDoc OpenAPI 2.3.0
- Lombok

### 前端

- Vue 3.4 + TypeScript
- Vite 5.2
- Element Plus 2.6
- Vue Router 4.3
- Pinia 2.1
- Axios 1.6
- ECharts 5.5 + vue-echarts 6.6
- xlsx

## 项目结构

```text
.
├── pom.xml                         # 后端 Maven 配置
├── README.md
├── API_CONTRACT.md                 # 接口契约说明
├── sql/
│   └── competition_award_mgmt.sql  # 推荐使用的完整建表脚本
├── src/
│   └── main/
│       ├── java/com/assf/competition/
│       │   ├── CompetitionAwardApplication.java
│       │   ├── common/             # 统一响应、分页、枚举
│       │   ├── config/             # 安全、跨域、MyBatis、Swagger、团队赛配置
│       │   ├── controller/         # REST 控制器
│       │   ├── domain/             # entity / dto / vo
│       │   ├── exception/          # 全局异常处理
│       │   ├── mapper/             # MyBatis-Plus Mapper
│       │   ├── security/           # JWT 认证与安全工具
│       │   ├── service/            # 业务服务
│       │   └── util/               # 工具类
│       └── resources/
│           ├── application.yml     # 后端配置
│           ├── mapper/             # MyBatis XML
│           └── db/                 # 初始化/演示数据脚本
├── 前端/
│   ├── package.json
│   ├── vite.config.ts
│   ├── index.html
│   └── src/
│       ├── api/                    # 前端接口封装
│       ├── components/             # 公共组件
│       ├── layout/                 # 页面布局
│       ├── router/                 # 路由与菜单
│       ├── stores/                 # Pinia 状态
│       ├── styles/                 # 全局样式
│       ├── types/                  # TypeScript 类型
│       ├── utils/                  # 请求封装
│       └── views/                  # 页面
└── test/
    ├── jmeter/                     # JMeter 测试脚本
    └── postman/                    # Postman 测试集合
```

## 当前主要模块

### 后端控制器

```text
AcademicController                  # 公共学院专业、指导教师查询
AdminAcademicController             # 管理端学院专业、指导教师管理
AdminAuditLogController             # 操作日志查询
AdminAwardController                # 获奖汇总、统计、系统外奖项审核
AdminCompetitionController          # 竞赛库管理
AdminCompetitionYearController      # 年度竞赛管理
AdminDictController                 # 数据字典管理
AdminStudentController              # 学生管理
AdminTeacherController              # 教师管理
AdminUserController                 # 用户账号管理
AuthController                      # 登录、注销、注册、密码重置、当前用户
DictController                      # 公共字典查询
FileController                      # 证书文件上传/访问
NotificationController              # 站内通知
ReviewerController                  # 审核教师端
StudentController                   # 学生端申报与个人信息
```

### 前端页面

```text
views/Login.vue                     # 登录
views/Register.vue                  # 注册
views/Forgot.vue                    # 找回密码
views/Notifications.vue             # 消息通知

views/admin/Competitions.vue        # 竞赛管理
views/admin/CompetitionYears.vue    # 年度竞赛管理
views/admin/Awards.vue              # 获奖汇总
views/admin/ExternalAudits.vue      # 系统外奖项审核
views/admin/Stats.vue               # 数据统计
views/admin/Academics.vue           # 学院专业管理
views/admin/GuidanceTeachers.vue    # 指导教师管理
views/admin/Dicts.vue               # 字典管理
views/admin/Users.vue               # 用户管理
views/admin/AuditLogs.vue           # 操作日志

views/student/Competitions.vue      # 可申报竞赛
views/student/Submissions.vue       # 我的申报
views/student/SubmissionEdit.vue    # 新建/编辑申报
views/student/Profile.vue           # 学生个人信息

views/reviewer/CompetitionYears.vue # 我负责的竞赛
views/reviewer/Submissions.vue      # 审核列表
views/reviewer/Profile.vue          # 审核教师个人信息
```

## 数据库说明

推荐初始化方式是使用 `sql/competition_award_mgmt.sql` 建完整表结构，再执行 `src/main/resources/db/init_data.sql` 写入初始账号、字典、学院专业、指导教师和示例竞赛。

当前完整表结构包含：

| 表名 | 说明 |
|------|------|
| `sys_user` | 用户账号 |
| `student_profile` | 学生档案 |
| `teacher_profile` | 教师档案 |
| `password_reset_token` | 密码重置验证码 |
| `sys_college` | 学院主数据 |
| `sys_major` | 专业主数据 |
| `sys_guidance_teacher` | 指导教师基础数据 |
| `sys_dict_type` | 字典类型 |
| `sys_dict_item` | 字典项 |
| `competition` | 竞赛基础库 |
| `competition_year` | 年度竞赛发布 |
| `award_submission` | 获奖申报 |
| `award_member` | 团队成员/获奖成员 |
| `review_record` | 审核记录 |
| `sys_file` | 上传文件记录 |
| `sys_notification` | 站内通知 |
| `sys_audit_log` | 操作审计日志 |

`src/main/resources/db/schema.sql`、`init_data.sql`、`init-demo-data.sql`、`demo-team-data.sql` 是开发和演示辅助脚本。完整部署时以 `sql/competition_award_mgmt.sql` 为准。

## 快速开始

### 1. 环境要求

- JDK 17+
- Maven 3.6+
- MySQL 8.0+
- Redis 6.0+
- Node.js 18+

### 2. 初始化数据库

```sql
CREATE DATABASE competition_award_mgmt DEFAULT CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci;
USE competition_award_mgmt;

-- 完整建表
SOURCE sql/competition_award_mgmt.sql;

-- 初始账号、字典、学院专业、指导教师和示例竞赛
SOURCE src/main/resources/db/init_data.sql;
```

可选演示数据：

```sql
-- 会清空部分业务表并写入演示账号和申报数据，演示环境使用
SOURCE src/main/resources/db/init-demo-data.sql;

-- 需在 init-demo-data.sql 后执行
SOURCE src/main/resources/db/demo-team-data.sql;
```

### 3. 修改后端配置

编辑 `src/main/resources/application.yml`，根据本机环境修改 MySQL、Redis 和文件上传路径。

当前项目配置示例：

```yaml
server:
  port: 8080

spring:
  datasource:
    url: jdbc:mysql://localhost:3307/competition_award_mgmt?useUnicode=true&characterEncoding=utf-8&serverTimezone=Asia/Shanghai&useSSL=false&allowPublicKeyRetrieval=true
    username: root
    password: 123456
  data:
    redis:
      host: localhost
      port: 6379

file:
  upload:
    path: D:/在一个毕设/Save uploaded file
```

如果你的 MySQL 是默认端口，请把 `3307` 改为 `3306`。

### 4. 启动后端

```bash
mvn spring-boot:run
```

或打包后运行：

```bash
mvn clean package -DskipTests
java -jar target/competition-award-mgmt-1.0.0.jar
```

### 5. 启动前端

```bash
cd 前端
npm install
npm run dev
```

前端开发环境接口地址配置在 `前端/.env.development`：

```text
VITE_API_BASE_URL=http://localhost:8080/api
```

### 6. 访问地址

| 服务 | 地址 |
|------|------|
| 前端页面 | `http://localhost:5173` |
| 后端 API | `http://localhost:8080/api` |
| Swagger UI | `http://localhost:8080/swagger-ui.html` |
| OpenAPI JSON | `http://localhost:8080/api-docs` |

## 初始账号

执行 `src/main/resources/db/init_data.sql` 后可使用：

| 角色 | 用户名 | 密码 | 说明 |
|------|--------|------|------|
| 管理员 | `admin` | `123456` | 系统管理员 |
| 审核教师 | `teacher001` | `123456` | 张教授 |
| 学生 | `student001` | `123456` | 李明 |

执行 `src/main/resources/db/init-demo-data.sql` 后演示账号为：

| 角色 | 用户名 | 密码 |
|------|--------|------|
| 管理员 | `admin` | `123456` |
| 审核教师 | `reviewer01` | `123456` |
| 学生 | `student01` | `123456` |

## 常用接口

### 认证与用户

| 方法 | 地址 | 说明 |
|------|------|------|
| `POST` | `/api/auth/login` | 登录 |
| `POST` | `/api/auth/logout` | 注销，Token 加入 Redis 黑名单 |
| `POST` | `/api/auth/register` | 学生注册 |
| `POST` | `/api/auth/password/reset/request` | 请求密码重置验证码 |
| `POST` | `/api/auth/password/reset/confirm` | 确认重置密码 |
| `GET` | `/api/me` | 获取当前登录用户 |

### 公共数据

| 方法 | 地址 | 说明 |
|------|------|------|
| `GET` | `/api/dict/{typeCode}` | 查询字典项 |
| `GET` | `/api/academics/tree` | 查询启用的学院专业树 |
| `GET` | `/api/academics/guidance-teachers` | 查询启用的指导教师 |

### 学生端

| 方法 | 地址 | 说明 |
|------|------|------|
| `GET` | `/api/student/profile` | 我的个人信息 |
| `PUT` | `/api/student/profile` | 修改个人信息 |
| `GET` | `/api/student/competition-years` | 可申报竞赛 |
| `GET` | `/api/student/member/lookup?studentNo=...` | 团队成员学号校验 |
| `GET` | `/api/student/submissions` | 我的申报 |
| `POST` | `/api/student/submissions` | 新建申报草稿 |
| `PUT` | `/api/student/submissions/{id}` | 编辑申报草稿 |
| `POST` | `/api/student/submissions/{id}/submit` | 提交申报 |
| `POST` | `/api/student/submissions/{id}/withdraw` | 撤回申报 |
| `DELETE` | `/api/student/submissions/{id}` | 删除草稿 |

### 审核教师端

| 方法 | 地址 | 说明 |
|------|------|------|
| `GET` | `/api/reviewer/profile` | 审核教师个人信息 |
| `PUT` | `/api/reviewer/profile` | 修改个人信息 |
| `GET` | `/api/reviewer/competition-years` | 我负责的竞赛 |
| `GET` | `/api/reviewer/submissions` | 审核列表 |
| `POST` | `/api/reviewer/submissions/{id}/approve` | 审核通过 |
| `POST` | `/api/reviewer/submissions/{id}/reject` | 审核驳回 |
| `GET` | `/api/reviewer/submissions/export` | 导出审核数据 |

### 管理端

| 方法 | 地址 | 说明 |
|------|------|------|
| `GET/POST/PUT/DELETE` | `/api/admin/competitions` | 竞赛库管理 |
| `GET/POST/PUT/DELETE` | `/api/admin/competition-years` | 年度竞赛管理 |
| `GET` | `/api/admin/awards` | 获奖汇总查询 |
| `GET` | `/api/admin/awards/export` | 导出获奖汇总 |
| `GET` | `/api/admin/external-submissions` | 系统外奖项审核列表 |
| `POST` | `/api/admin/external-submissions/{id}/approve` | 系统外奖项审核通过 |
| `POST` | `/api/admin/external-submissions/{id}/reject` | 系统外奖项审核驳回 |
| `GET` | `/api/admin/academics/tree` | 管理端学院专业树 |
| `POST/PUT/DELETE` | `/api/admin/academics/colleges` | 学院管理 |
| `POST/PUT/DELETE` | `/api/admin/academics/majors` | 专业管理 |
| `GET/POST/PUT/DELETE` | `/api/admin/academics/guidance-teachers` | 指导教师管理 |
| `GET/POST/PUT/DELETE` | `/api/admin/dict/types` | 字典类型管理 |
| `GET/POST/PUT/DELETE` | `/api/admin/dict/items` | 字典项管理 |
| `GET/POST/PUT/DELETE` | `/api/admin/users` | 用户账号管理 |
| `GET/POST/PUT/DELETE` | `/api/admin/students` | 学生管理 |
| `GET/POST/PUT/DELETE` | `/api/admin/teachers` | 教师管理 |
| `GET` | `/api/admin/audit-logs` | 操作日志 |

### 统计接口

| 方法 | 地址 | 说明 |
|------|------|------|
| `GET` | `/api/admin/stats/byCollege` | 按学院统计 |
| `GET` | `/api/admin/stats/byYear` | 按年度统计 |
| `GET` | `/api/admin/stats/byLevel` | 按获奖等级统计 |
| `GET` | `/api/admin/stats/amountByCollege` | 各学院奖金统计 |
| `GET` | `/api/admin/stats/byMajor` | 按专业统计 |
| `GET` | `/api/admin/stats/levelTrend` | 历年等级趋势 |
| `GET` | `/api/admin/stats/collegeCompetitionOverview` | 学院竞赛全景统计 |
| `GET` | `/api/admin/stats/studentRanking` | 学生获奖排名 |
| `GET` | `/api/admin/stats/studentAwardDetails` | 学生获奖明细 |
| `GET` | `/api/admin/stats/studentAwardDetails/export` | 导出学生获奖明细 |

### 文件与通知

| 方法 | 地址 | 说明 |
|------|------|------|
| `POST` | `/api/files/certificates` | 上传证书文件 |
| `GET` | `/api/files/{id}` | 访问上传文件 |
| `GET` | `/api/notifications` | 通知列表 |
| `GET` | `/api/notifications/unread-count` | 未读通知数 |
| `POST` | `/api/notifications/{id}/read` | 标记单条已读 |
| `POST` | `/api/notifications/read-all` | 全部标记已读 |

## 申报数据示例

目录内竞赛申报：

```json
{
  "sourceType": "CATALOG",
  "competitionYearId": 1,
  "workName": "智能交通系统",
  "awardTime": "2025-06-01",
  "awardCategory": "省级",
  "awardLevel": "一等奖",
  "awardAmount": 1000,
  "guidanceTeacherName": "张教授",
  "guidanceTeacherCollege": "人工智能学院（大数据产业学院）",
  "members": [
    {
      "studentNo": "2021001001",
      "name": "李明",
      "college": "人工智能学院（大数据产业学院）",
      "major": "计算机科学与技术",
      "isLeader": true
    }
  ]
}
```

系统外竞赛申报：

```json
{
  "sourceType": "EXTERNAL",
  "externalCompetitionName": "某系统外创新创业竞赛",
  "externalCompetitionDescription": "目录中尚未维护的竞赛项目",
  "externalCompetitionYear": 2025,
  "externalFormType": 2,
  "workName": "智能分析平台",
  "awardCategory": "省级",
  "awardLevel": "二等奖",
  "submissionNote": "补充说明赛事来源、获奖证明和真实性依据"
}
```

## 核心业务规则

1. 学生申报状态：草稿 `0`、已提交 `1`、已通过 `2`、已驳回 `3`。
2. 草稿和驳回后的申报可编辑；已通过申报不可再修改。
3. 目录内申报绑定 `competition_year`；系统外申报填写外部竞赛信息，并由管理员单独审核。
4. 团队赛成员数量由 `team.min-members` 和 `team.max-members` 控制，当前默认 2 到 10 人。
5. 团队成员通过学号查询学生档案，避免无效成员信息。
6. 审核教师只能审核自己负责的年度竞赛申报。
7. 管理员可维护学院、专业、指导教师和字典项，前端下拉数据来自这些主数据。
8. 用户注销后 JWT 的 JTI 会写入 Redis 黑名单，在剩余有效期内不可继续使用。
9. 找回密码通过手机号或邮箱校验，验证码会以 BCrypt Hash 存入 `password_reset_token` 表；当前开发环境会在后端日志输出验证码。
10. 审核结果会生成通知，学生可在通知中心查看。

## 常用命令

后端：

```bash
mvn spring-boot:run
mvn clean package -DskipTests
```

前端：

```bash
cd 前端
npm install
npm run dev
npm run build
```

测试资源：

```text
test/postman/security-test-cases.postman_collection.json
test/jmeter/competition-system-test.jmx
```

## 提交与打包说明

仓库已通过 `.gitignore` 排除以下本地生成内容：

```text
target/
前端/node_modules/
前端/dist/
docs/
tmp/
review_work/
final_review/
extracted_images/
Save uploaded file/
```

提交系统源代码时，重点保留：

```text
pom.xml
src/
前端/
sql/
test/
README.md
API_CONTRACT.md
```

## 安全说明

`application.yml` 中的数据库账号、密码、JWT secret 和上传目录是本地演示配置。正式部署时应改为真实环境配置，并避免把生产密钥写入仓库。

## License

MIT
