# 学科竞赛获奖管理系统 - 前端

基于 Vue3 + Vite + TypeScript + Element Plus + Pinia + Vue Router + Axios + ECharts 构建。

## 快速开始

```bash
# 安装依赖
npm install

# 启动开发服务器
npm run dev

# 构建生产版本
npm run build
```

## 配置说明

### API 地址配置

修改 `.env.development` 文件：

```env
VITE_API_BASE_URL=http://localhost:8080/api
```

生产环境修改 `.env.production`。

## 测试账号

| 角色 | 用户名 | 密码 | 首页 |
|------|--------|------|------|
| 管理员 | admin | 123456 | /admin/competitions |
| 学生 | student01 | 123456 | /student/competitions |
| 审核教师 | reviewer01 | 123456 | /reviewer/submissions |

## 功能模块

### 管理员 (ADMIN)
- `/admin/competitions` - 竞赛库管理（CRUD）
- `/admin/competition-years` - 年度竞赛管理（CRUD、开关申报、绑定审核教师）
- `/admin/awards` - 获奖汇总表（筛选、分页、详情、导出Excel）
- `/admin/stats` - 数据统计（4张图表：按学院、按年度、按等级、按奖金）

### 学生 (STUDENT)
- `/student/competitions` - 可申报竞赛列表（卡片展示、申报入口）
- `/student/submissions` - 我的申报列表（状态Tag、详情抽屉）
- `/student/submissions/new` - 新建申报
- `/student/submissions/:id/edit` - 编辑申报（仅草稿/驳回状态可编辑）

### 审核教师 (REVIEWER)
- `/reviewer/submissions` - 待审核列表（筛选、详情、通过/驳回）

## 状态码映射

| 状态码 | 名称 | 颜色 |
|--------|------|------|
| 0 | 草稿 | info (灰色) |
| 1 | 已提交 | primary (蓝色) |
| 2 | 已通过 | success (绿色) |
| 3 | 已驳回 | danger (红色) |

## 接口约定

所有接口以 `/api` 为前缀：

- `POST /api/auth/login` - 登录
- `GET /api/me` - 获取当前用户信息
- `GET/POST/PUT/DELETE /api/admin/competitions` - 竞赛管理
- `GET/POST/PUT/DELETE /api/admin/competition-years` - 年度竞赛管理
- `GET /api/admin/reviewers` - 审核教师列表
- `GET /api/admin/awards` - 获奖汇总
- `GET /api/admin/awards/export` - 导出Excel
- `GET /api/admin/stats/*` - 统计接口
- `GET /api/student/competition-years` - 可申报竞赛
- `GET/POST/PUT /api/student/submissions` - 申报管理
- `POST /api/student/submissions/{id}/submit` - 提交申报
- `GET /api/reviewer/submissions` - 待审列表
- `POST /api/reviewer/submissions/{id}/approve` - 通过
- `POST /api/reviewer/submissions/{id}/reject` - 驳回
- `POST /api/files/certificates` - 上传证书

## 项目结构

```
src/
├── api/          # API 接口封装
├── layout/       # 布局组件
├── router/       # 路由配置（含动态路由）
├── stores/       # Pinia 状态管理
├── styles/       # 全局样式
├── types/        # TypeScript 类型定义
├── utils/        # 工具函数（Axios封装）
└── views/        # 页面组件
    ├── admin/    # 管理员页面
    ├── student/  # 学生页面
    └── reviewer/ # 审核教师页面
```

## 常见问题

### CORS 跨域
后端需配置允许 `http://localhost:3000` 跨域访问。

### 401 未授权
- Token 过期或无效，系统会自动跳转登录页
- 检查后端是否正常运行

### 403 无权限
- 当前用户角色无权访问该接口
- 检查用户角色与访问的功能是否匹配

### reviewers 接口 500
- 检查后端数据库是否有 REVIEWER 角色的用户
- 检查 teacher_profile 表是否有对应记录
