# employee-attendance

基于 **Maven 多模块 + DDD（领域驱动设计）** 的员工考勤与加班审批系统（不使用传统 MVC 架构，业务逻辑主要在 `domain/app`）。

## 1. 环境准备

- JDK：**17**
- MySQL：**8.0**
- Redis：可选（用于 JWT 黑名单）

> 说明：当前系统只有 Java 8 运行时（没有 `javac`），因此本环境无法完成 `mvn package` 的真实编译校验。你需要在本机安装 JDK 17
> 后再运行 Maven。

## 2. 初始化数据库

执行建表脚本：

`employee-start/src/main/resources/sql/employee_attendance_schema.sql`

数据库名：`employee_attendance`

## 3. 配置应用参数

修改 `employee-start/src/main/resources/application.yml`：

- `spring.datasource.url / username / password`
- `employee.jwt.secret`（建议改成更长的随机字符串）

## 4. 启动项目

在工程根目录执行：

```bash
mvn -pl employee-start spring-boot:run
```

启动后，如果表为空，会自动写入默认数据（用于立即登录）：

- `admin / admin123`（管理员）
- `manager / manager123`（部门经理）
- `employee / employee123`（员工）

## 5. Swagger/Knife4j 接口文档

- `http://localhost:8080/doc.html`

## 6. 主要接口（示例）

- 登录：`POST /api/auth/login`
- 登出：`POST /api/auth/logout`（传 `Authorization: Bearer <token>`）
- 考勤打卡：
    - `POST /api/attendance/checkin`
    - `POST /api/attendance/checkout`
- 月度统计：`GET /api/attendance/stats?monthKey=yyyy-MM&userId=可选`
- 加班：
    - 申请：`POST /api/overtime/applications`
    - 我自己的列表：`GET /api/overtime/my?monthKey=yyyy-MM`
    - 部门列表：`GET /api/overtime/department?monthKey=yyyy-MM`
    - 审批/驳回/撤销：`POST /api/overtime/{id}/approve|reject|revoke`
    - 审批留痕：`GET /api/overtime/{id}/approvals`

