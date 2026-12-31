# 🐾 宠物领养管理系统

一只猫被领养后，谁来确认它适应了新家？这个系统把**宠物档案、领养审核和后续回访**串在一起。领养人可以查找宠物、提交申请，救助团队可以核对材料、安排回访，并在发现异常时跟进处理。

**团队项目** · Vue 3 · Element Plus · Spring Boot 3 · MyBatis-Plus · MySQL

[界面预览](#界面预览) · [回访流程](#回访流程) · [本地运行](#本地运行) · [代码导读](#代码导读)

![领养中心，展示团子、奶糖、橘子和雪糕的照片、年龄、疫苗情况和领养状态](docs/images/library.png)

## 界面预览

下面以领养「团子」为例。截图来自本项目前端，使用模拟接口和虚构的业务数据。初始化脚本只提供表结构、角色和菜单，首次运行时需要自行添加宠物。

### 01　提交申请

领养人按类别或品种筛选宠物，查看年龄、疫苗情况和救助地点。点击「申请领养它」后，表单会带入宠物名称。提交后，宠物进入审核中状态，申请人可以在「我的申请看板」查看进度。

<details>
<summary>查看「团子」的领养申请表</summary>

![领养申请表，包含居住环境、养宠经验和证明材料等字段](docs/images/application.png)

</details>

### 02　核对材料，决定是否通过

管理员可以按申请人或状态筛选，结合居住环境、养宠经验和证明材料作出决定。若申请被驳回，团子会重新开放申请。若申请通过，系统将团子标记为已领养，并生成第一条回访任务。

![管理端的领养审核列表，展示申请人、目标宠物、申请信息、材料和审核操作](docs/images/review.png)

### 03　记录回访，跟进异常

管理员在同一张表里查看回访阶段、预计时间和任务内容。常规任务可以登记回访结果，紧急干预任务需要单独确认处理。

![回访工作台，展示七天、百日、年度回访和紧急干预任务](docs/images/visits.png)

## 回访流程

```mermaid
flowchart LR
    A[审核通过] --> B[7 天回访]
    B -->|正常| C[百日回访]
    C -->|正常| D[年度回访]
    D -->|正常| E[完成]
    B -->|异常| F[紧急干预]
    C -->|异常| F
    D -->|异常| F
    F -->|确认已回收| G[重新开放领养]
```

- **回访日期如何计算？** 审核通过时安排 7 天后的首次回访。首次和第二次回访正常完成后，分别从本次登记时间起再加 100 天和 365 天。年度回访正常完成后停止排期。
- **出现异常会怎样？** 系统停用关联的领养账号，将宠物标记为「紧急回收中」，并创建预计在 24 小时后处理的干预任务。管理员确认回收后，宠物恢复待领养状态。

## 本地运行

准备 **JDK 21、Maven 3.9、MySQL 8、Node.js 20.19+ 或 22.12+**。以下命令从仓库根目录开始执行，终端示例使用 PowerShell。

> [!IMPORTANT]
> 此版本用于本地学习和演示。上传目录中的文件可以通过静态资源地址访问。请只用虚构资料和示例图片，不要上传真实证件、住址或家庭照片。正式部署前需单独保护申请材料，并检查各管理接口的角色权限。

### 1. 初始化空数据库

先在项目根目录运行 `mysql --default-character-set=utf8mb4 -u root -p`，登录后执行以下语句。**请使用全新的空库**，脚本会删除并重建同名业务表。若建库提示已存在，请先更换库名，再同步设置 `DB_NAME`。

```sql
CREATE DATABASE pet_adoption CHARACTER SET utf8mb4;
USE pet_adoption;
SOURCE init.sql;
```

### 2. 启动后端

在第一个终端中执行以下命令。每次重新生成签名密钥，旧的登录令牌都会失效。

```powershell
cd backend
$env:DB_USER = "root"
$env:DB_PASSWORD = [System.Net.NetworkCredential]::new("", (Read-Host "MySQL password" -AsSecureString)).Password
$env:JWT_SECRET = node -p "require('node:crypto').randomBytes(32).toString('hex')"
mvn spring-boot:run
```

后端默认地址为 `http://localhost:8080/api`。可以通过 `DB_HOST`、`DB_PORT` 和 `DB_NAME` 调整默认连接 `localhost:3306/pet_adoption`。上传文件默认保存到后端工作目录的 `uploads/`，也可通过 `UPLOAD_DIR` 指定绝对路径。

### 3. 启动前端

另开终端，从仓库根目录执行以下命令。

```powershell
cd frontend
npm ci
npm run dev
```

打开 [登录页](http://localhost:3000/login)。Vite 会将 `/api` 请求转发到本机的 8080 端口。

### 4. 体验两个角色

1. 在前台注册两个本地测试账号，例如 `demo_admin` 和 `demo_user`。新账号默认拥有普通用户角色。
2. 在刚初始化的数据库里执行下面的 SQL，将第一个账号调整为管理员。此仓库不包含通用管理员密码。

```sql
UPDATE sys_user_role AS ur
JOIN sys_user AS u ON u.user_id = ur.user_id
SET ur.role_id = 2
WHERE u.username = 'demo_admin' AND ur.role_id = 3;
```

3. 用 `demo_admin` 重新登录，打开 [管理后台](http://localhost:3000/admin/pet)，在「业务管理 → 宠物档案」添加一只待领养宠物。
4. 用浏览器的隐私窗口登录 `demo_user`，在 [领养中心](http://localhost:3000/front/library) 选择宠物并提交测试申请。两个账号请使用不同的浏览器会话。
5. 回到管理端的「领养审核」通过申请，再查看「回访记录」。应能看到这只宠物的首条 7 天回访任务。

## 代码导读

| 想了解的行为 | 入口 |
| --- | --- |
| 宠物筛选、图片展示与申请表单 | [PetLibrary.vue](frontend/src/views/front/PetLibrary.vue) |
| 审核时如何同步申请单、宠物状态和回访任务 | [AdoptApplyServiceImpl.java](backend/src/main/java/com/pet/adopt/service/impl/AdoptApplyServiceImpl.java) |
| 回访排期、异常干预与回收确认 | [VisitController.java](backend/src/main/java/com/pet/adopt/controller/VisitController.java) |
| 前端如何处理超过 JavaScript 安全整数范围的 ID | [request.js](frontend/src/utils/request.js) |
| 角色、菜单和业务表结构 | [init.sql](init.sql) |

本仓库是团队项目的公开展示版本，保留当前源码，省略原开发仓库的提交历史、本地配置和运行中上传的文件。
