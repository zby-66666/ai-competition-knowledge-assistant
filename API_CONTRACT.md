# API 接口契约文档

## 1. 统一响应体 Result\<T\>

所有接口统一返回 `Result<T>` 结构：

```json
{
  "code": 200,
  "message": "success",
  "data": { ... }
}
```

### 字段说明

| 字段 | 类型 | 必填 | 说明 |
|------|------|------|------|
| code | int | 是 | 状态码 |
| message | string | 是 | 响应消息 |
| data | T | 否 | 响应数据，可为任意类型或 null |

### 状态码定义

| code | 含义 | 说明 |
|------|------|------|
| 200 | 成功 | 请求处理成功 |
| 400 | 业务异常 | 参数校验失败、业务规则校验失败 |
| 401 | 未认证 | 未登录或 Token 已过期 |
| 403 | 无权限 | 已登录但无权访问该资源 |
| 500 | 系统错误 | 服务器内部错误 |

### 响应示例

**成功响应（带数据）：**
```json
{
  "code": 200,
  "message": "success",
  "data": {
    "token": "eyJhbGciOiJIUzI1NiJ9...",
    "role": "ADMIN",
    "userId": 1
  }
}
```

**成功响应（无数据）：**
```json
{
  "code": 200,
  "message": "success",
  "data": null
}
```

**业务异常：**
```json
{
  "code": 400,
  "message": "用户名或密码错误",
  "data": null
}
```

**认证失败：**
```json
{
  "code": 401,
  "message": "未登录或token已过期",
  "data": null
}
```

**权限不足：**
```json
{
  "code": 403,
  "message": "无权访问该资源",
  "data": null
}
```

---

## 2. 分页结构 PageResult\<T\>

分页查询接口返回 `Result<PageResult<T>>` 结构：

```json
{
  "code": 200,
  "message": "success",
  "data": {
    "current": 1,
    "size": 10,
    "total": 100,
    "pages": 10,
    "records": [ ... ]
  }
}
```

### 字段说明

| 字段 | 类型 | 说明 |
|------|------|------|
| current | long | 当前页码（从 1 开始） |
| size | long | 每页大小 |
| total | long | 总记录数 |
| pages | long | 总页数 |
| records | T[] | 当前页数据列表 |

### 请求参数

分页接口统一使用以下查询参数：

| 参数 | 类型 | 默认值 | 说明 |
|------|------|--------|------|
| current | int | 1 | 当前页码 |
| size | int | 10 | 每页大小（最大 500） |

### 示例

**请求：**
```
GET /api/admin/students?current=1&size=10&college=计算机
```

**响应：**
```json
{
  "code": 200,
  "message": "success",
  "data": {
    "current": 1,
    "size": 10,
    "total": 56,
    "pages": 6,
    "records": [
      {
        "id": 1,
        "userId": 3,
        "username": "student001",
        "studentNo": "2021001001",
        "name": "李明",
        "college": "计算机学院",
        "major": "软件工程"
      }
    ]
  }
}
```

---

## 3. 状态枚举定义

### 3.1 申报状态 submission.status

| 值 | 常量名 | 中文描述 | 说明 |
|----|--------|----------|------|
| 0 | DRAFT | 草稿 | 初始状态，可编辑 |
| 1 | SUBMITTED | 已提交 | 等待审核，不可编辑 |
| 2 | APPROVED | 已通过 | 审核通过，不可再改 |
| 3 | REJECTED | 已驳回 | 审核驳回，可编辑后重新提交 |

**状态流转图：**
```
                    ┌──────────────┐
                    │              │
                    ▼              │
┌────────┐     ┌────────┐     ┌────────┐
│  草稿  │────▶│ 已提交 │────▶│ 已通过 │
│  (0)   │     │  (1)   │     │  (2)   │
└────────┘     └────┬───┘     └────────┘
     ▲              │
     │              │
     │         ┌────▼───┐
     └─────────│ 已驳回 │
      (可编辑)  │  (3)   │
               └────────┘
```

**状态转换规则：**
- 草稿(0) → 已提交(1)：学生点击提交
- 已提交(1) → 已通过(2)：审核教师通过
- 已提交(1) → 已驳回(3)：审核教师驳回
- 已驳回(3) → 已提交(1)：学生修改后重新提交
- 已通过(2)：终态，不可变更

### 3.2 审核动作 review_record.action

| 值 | 常量名 | 中文描述 |
|----|--------|----------|
| 1 | APPROVE | 通过 |
| 2 | REJECT | 驳回 |

### 3.3 参赛形式 competition_year.form_type

| 值 | 常量名 | 中文描述 |
|----|--------|----------|
| 1 | INDIVIDUAL | 个人 |
| 2 | TEAM | 团队 |

### 3.4 用户角色 sys_user.role

| 值 | 中文描述 | 权限范围 |
|----|----------|----------|
| STUDENT | 学生 | /api/student/*, /api/files/*, /api/me |
| REVIEWER | 审核教师 | /api/reviewer/*, /api/files/*, /api/me |
| ADMIN | 管理员 | /api/admin/*, /api/files/*, /api/me |

---

## 4. 认证方式

### 4.1 认证流程

```
┌────────┐         ┌────────┐         ┌────────┐
│  前端  │         │  后端  │         │  数据库 │
└───┬────┘         └───┬────┘         └───┬────┘
    │                  │                  │
    │  POST /api/auth/login              │
    │  {username, password}              │
    │─────────────────▶│                  │
    │                  │  验证用户        │
    │                  │─────────────────▶│
    │                  │◀─────────────────│
    │                  │                  │
    │  {token, role, userId}             │
    │◀─────────────────│                  │
    │                  │                  │
    │  GET /api/xxx                      │
    │  Authorization: Bearer <token>     │
    │─────────────────▶│                  │
    │                  │  验证Token       │
    │                  │  解析用户信息    │
    │  {code:200, data:...}              │
    │◀─────────────────│                  │
```

### 4.2 登录接口

**请求：**
```http
POST /api/auth/login
Content-Type: application/json

{
  "username": "admin",
  "password": "123456"
}
```

**成功响应：**
```json
{
  "code": 200,
  "message": "success",
  "data": {
    "token": "eyJhbGciOiJIUzI1NiJ9.eyJzdWIiOiIxIiwidXNlcm5hbWUiOiJhZG1pbiIsInJvbGUiOiJBRE1JTiIsImlhdCI6MTcwNDk2MDAwMCwiZXhwIjoxNzA1MDQ2NDAwfQ.xxxxx",
    "role": "ADMIN",
    "userId": 1
  }
}
```

### 4.3 Token 使用

所有需要认证的接口，请求头必须携带 Token：

```http
GET /api/me
Authorization: Bearer eyJhbGciOiJIUzI1NiJ9.xxxxx
```

### 4.4 Token 结构（JWT）

**Header：**
```json
{
  "alg": "HS256"
}
```

**Payload：**
```json
{
  "sub": "1",           // 用户ID
  "username": "admin",  // 用户名
  "role": "ADMIN",      // 角色
  "iat": 1704960000,    // 签发时间
  "exp": 1705046400     // 过期时间
}
```

### 4.5 Token 有效期

- 默认有效期：24 小时（86400000 毫秒）
- 可在 `application.yml` 中配置：
  ```yaml
  jwt:
    expiration: 86400000
  ```

### 4.6 错误处理与前端跳转

#### 401 未认证

**触发场景：**
- 未携带 Token
- Token 格式错误
- Token 已过期
- Token 签名无效

**响应：**
```json
{
  "code": 401,
  "message": "未登录或token已过期",
  "data": null
}
```

**前端处理：**
```javascript
// axios 响应拦截器示例
axios.interceptors.response.use(
  response => response,
  error => {
    if (error.response?.status === 401 || error.response?.data?.code === 401) {
      // 清除本地存储的 token
      localStorage.removeItem('token');
      localStorage.removeItem('userInfo');
      
      // 跳转到登录页
      window.location.href = '/login';
      
      // 可选：提示用户
      // message.error('登录已过期，请重新登录');
    }
    return Promise.reject(error);
  }
);
```

#### 403 无权限

**触发场景：**
- 学生访问管理员接口
- 审核教师访问非自己负责的竞赛
- 学生访问他人的申报

**响应：**
```json
{
  "code": 403,
  "message": "无权访问该资源",
  "data": null
}
```

**前端处理：**
```javascript
axios.interceptors.response.use(
  response => response,
  error => {
    if (error.response?.status === 403 || error.response?.data?.code === 403) {
      // 跳转到 403 页面或首页
      window.location.href = '/403';
      
      // 或提示用户
      // message.error('您没有权限访问该资源');
    }
    return Promise.reject(error);
  }
);
```

### 4.7 前端完整拦截器示例

```javascript
import axios from 'axios';
import { message } from 'antd'; // 或其他 UI 库

const request = axios.create({
  baseURL: 'http://localhost:8080',
  timeout: 10000
});

// 请求拦截器：自动添加 Token
request.interceptors.request.use(
  config => {
    const token = localStorage.getItem('token');
    if (token) {
      config.headers['Authorization'] = `Bearer ${token}`;
    }
    return config;
  },
  error => Promise.reject(error)
);

// 响应拦截器：统一处理错误
request.interceptors.response.use(
  response => {
    const res = response.data;
    
    // 业务层面的错误
    if (res.code !== 200) {
      message.error(res.message || '请求失败');
      
      // 401: Token 过期
      if (res.code === 401) {
        localStorage.removeItem('token');
        localStorage.removeItem('userInfo');
        window.location.href = '/login';
      }
      
      // 403: 无权限
      if (res.code === 403) {
        window.location.href = '/403';
      }
      
      return Promise.reject(new Error(res.message));
    }
    
    return res;
  },
  error => {
    // HTTP 层面的错误
    const status = error.response?.status;
    
    switch (status) {
      case 401:
        message.error('登录已过期，请重新登录');
        localStorage.removeItem('token');
        localStorage.removeItem('userInfo');
        window.location.href = '/login';
        break;
      case 403:
        message.error('您没有权限访问该资源');
        window.location.href = '/403';
        break;
      case 500:
        message.error('服务器内部错误');
        break;
      default:
        message.error(error.message || '网络错误');
    }
    
    return Promise.reject(error);
  }
);

export default request;
```

### 4.8 接口权限对照表

| 接口路径 | 允许角色 | 说明 |
|----------|----------|------|
| POST /api/auth/login | 所有人 | 登录（无需 Token） |
| GET /api/me | STUDENT, REVIEWER, ADMIN | 获取当前用户信息 |
| /api/admin/** | ADMIN | 管理端所有接口 |
| /api/student/** | STUDENT | 学生端所有接口 |
| /api/reviewer/** | REVIEWER | 审核端所有接口 |
| POST /api/files/** | STUDENT, REVIEWER, ADMIN | 文件上传 |

---

## 附录：TypeScript 类型定义

```typescript
// 统一响应体
interface Result<T> {
  code: number;
  message: string;
  data: T | null;
}

// 分页结果
interface PageResult<T> {
  current: number;
  size: number;
  total: number;
  pages: number;
  records: T[];
}

// 申报状态枚举
enum SubmissionStatus {
  DRAFT = 0,      // 草稿
  SUBMITTED = 1,  // 已提交
  APPROVED = 2,   // 已通过
  REJECTED = 3    // 已驳回
}

// 审核动作枚举
enum ReviewAction {
  APPROVE = 1,  // 通过
  REJECT = 2    // 驳回
}

// 参赛形式枚举
enum FormType {
  INDIVIDUAL = 1,  // 个人
  TEAM = 2         // 团队
}

// 用户角色
type Role = 'STUDENT' | 'REVIEWER' | 'ADMIN';

// 登录响应
interface LoginVO {
  token: string;
  role: Role;
  userId: number;
}
```
