# PowerDesigner 导入数据库表指南

## 概述

PowerDesigner 是一个强大的数据库建模工具，可以将数据库表结构导入到模型中。本项目使用 MySQL 数据库（数据库名：`child_english`，端口：3307）。

## 方法一：从现有数据库反向工程（推荐）

这是最直接的方法，直接从运行中的数据库导入表结构。

### 步骤 1：创建新的物理数据模型

1. 打开 PowerDesigner
2. 点击菜单：`File` → `New Model`
3. 选择 `Physical Data Model`
4. 选择数据库类型：`MySQL 5.0` 或 `MySQL 8.0`
5. 点击 `OK`

### 步骤 2：配置数据库连接

1. 点击菜单：`Database` → `Configure Connections...`
2. 点击 `Add Data Source...`
3. 选择数据源类型：
   - 如果已安装 MySQL ODBC 驱动，选择 `ODBC machine data source`
   - 或者选择 `Connection Profile`（需要配置 JDBC）

#### 方式 A：使用 ODBC 连接（Windows）

1. 选择 `ODBC machine data source`
2. 点击 `Configure...`
3. 在 ODBC 数据源管理器中：
   - 点击 `添加`
   - 选择 `MySQL ODBC 8.0 Unicode Driver`（或你安装的版本）
   - 配置连接参数：
     - **Data Source Name**: `child_english`（任意名称）
     - **TCP/IP Server**: `localhost`
     - **Port**: `3307`
     - **User**: `root`
     - **Password**: 你的数据库密码
     - **Database**: `child_english`
   - 点击 `Test` 测试连接
   - 点击 `OK` 保存

#### 方式 B：使用 JDBC 连接（推荐）

1. 选择 `Connection Profile`
2. 点击 `Add...`
3. 配置连接信息：
   - **Connection Profile Name**: `child_english`
   - **Connection Type**: `JDBC`
   - **DBMS Type**: `MySQL`
   - **User name**: `root`
   - **JDBC driver class**: `com.mysql.cj.jdbc.Driver`
   - **JDBC connection URL**: `jdbc:mysql://localhost:3307/child_english?useSSL=false&serverTimezone=Asia/Shanghai&characterEncoding=utf8&allowPublicKeyRetrieval=true`
   - **JDBC driver jar files**: 选择 MySQL JDBC 驱动 jar 文件（如 `mysql-connector-java-8.0.xx.jar`）
   - **Password**: 你的数据库密码
4. 点击 `Test Connection` 测试连接
5. 点击 `OK` 保存

### 步骤 3：从数据库导入表结构

1. 点击菜单：`Database` → `Update Model from Database...`
2. 选择刚才配置的数据源连接
3. 点击 `Connect`
4. 在 `Selection` 选项卡中：
   - 选择要导入的对象类型（Tables、Views、Procedures 等）
   - 在 `Table` 列表中，选择要导入的表：
     - 可以点击 `Select All` 选择所有表
     - 或者手动选择需要的表
5. 在 `Options` 选项卡中：
   - 勾选 `Tables`
   - 勾选 `Primary keys`
   - 勾选 `Foreign keys`
   - 勾选 `Indexes`
   - 勾选 `Check constraints`
   - 勾选 `Comments`（导入注释）
6. 点击 `OK` 开始导入
7. 等待导入完成，表结构将显示在模型中

## 方法二：从 SQL 脚本导入

如果你的数据库还没有运行，或者想从 SQL 脚本导入，可以使用这个方法。

### 步骤 1：创建新的物理数据模型

1. 打开 PowerDesigner
2. 点击菜单：`File` → `New Model`
3. 选择 `Physical Data Model`
4. 选择数据库类型：`MySQL 5.0` 或 `MySQL 8.0`
5. 点击 `OK`

### 步骤 2：从 SQL 脚本导入

1. 点击菜单：`Database` → `Execute SQL...`
2. 或者点击菜单：`Database` → `Reverse Engineer Database...`
3. 选择 `Using script files`
4. 点击 `Add Files...`
5. 选择项目的 SQL 脚本文件：
   - `src/main/resources/schema.sql`
6. 点击 `OK` 开始导入

**注意**：如果使用 `Execute SQL...`，PowerDesigner 会执行 SQL 脚本。如果使用 `Reverse Engineer Database...`，它会解析 SQL 脚本并生成模型。

### 步骤 3：调整导入结果

导入后可能需要：
- 检查表之间的关系是否正确
- 验证字段类型和约束
- 添加或修改注释
- 调整表的布局

## 方法三：手动创建表（适用于学习）

如果你想学习 PowerDesigner 的使用，也可以手动创建表：

### 步骤 1：创建表

1. 在工具栏中选择 `Table` 工具
2. 在模型画布上点击创建表
3. 双击表，打开属性窗口
4. 设置表名（如 `sys_user`）

### 步骤 2：添加字段

1. 在表的属性窗口中，切换到 `Columns` 选项卡
2. 点击 `Add a Row` 添加字段
3. 设置字段属性：
   - **Name**: 字段名（如 `user_id`）
   - **Code**: 代码（通常与 Name 相同）
   - **Data Type**: 数据类型（如 `bigint`）
   - **Length**: 长度（如需要）
   - **Precision**: 精度（如需要）
   - **Mandatory**: 是否必填（勾选表示 NOT NULL）
   - **Comment**: 注释

### 步骤 3：设置主键

1. 在 `Columns` 选项卡中，找到主键字段
2. 勾选该字段的 `P`（Primary Key）列

### 步骤 4：创建外键关系

1. 在工具栏中选择 `Reference` 工具
2. 从子表拖拽到父表
3. 双击关系线，设置外键属性

## 项目数据库表列表

根据 `schema.sql`，本项目包含以下主要表：

### 基础表
- `sys_user` - 用户信息表
- `sys_role` - 角色信息表
- `sys_user_role` - 用户角色关联表
- `sys_menu` - 菜单权限表
- `sys_role_menu` - 角色菜单关联表
- `sys_role_permission` - 角色权限表
- `parent_child_relation` - 家长幼儿关系表

### 班级相关表
- `sys_class` - 班级表
- `sys_student_class` - 学生班级关联表

### 文件和信息表
- `file_info` - 文件信息表
- `notification` - 通知/消息表
- `message` - 消息表（家长和老师之间的聊天消息）
- `carousel_slide` - 轮播图表

### 学习资源表
- `audio_library` - 音频库表
- `picture_book` - 绘本库表
- `student_reading_progress` - 学生阅读进度表

## 数据库连接信息

根据 `application.yml` 配置：

- **数据库类型**: MySQL
- **主机**: `localhost`
- **端口**: `3307`
- **数据库名**: `child_english`
- **用户名**: `root`
- **密码**: 需要从环境变量或配置中获取（已加密）

## 常见问题

### 1. 连接失败

**问题**：无法连接到数据库

**解决方案**：
- 确保 MySQL 服务正在运行
- 检查端口号是否正确（3307）
- 确认用户名和密码正确
- 检查防火墙设置
- 如果使用 JDBC，确保已下载 MySQL JDBC 驱动

### 2. 中文乱码

**问题**：导入后中文注释显示为乱码

**解决方案**：
- 在连接 URL 中添加 `characterEncoding=utf8`
- 在 PowerDesigner 中设置模型编码为 UTF-8：
  - `Model` → `Model Options...` → `Default charset` → 选择 `UTF-8`

### 3. 表关系未导入

**问题**：导入后表之间的外键关系没有显示

**解决方案**：
- 确保在导入时勾选了 `Foreign keys` 选项
- 检查数据库中的外键约束是否正确创建
- 可以手动创建关系：使用 `Reference` 工具连接表

### 4. 字段类型不匹配

**问题**：导入的字段类型与预期不符

**解决方案**：
- 检查 PowerDesigner 的数据库类型设置是否正确（MySQL 5.0 vs MySQL 8.0）
- 手动调整字段类型
- 检查数据库中的实际字段类型

## 导出模型

导入完成后，你可以：

1. **导出为图片**：
   - `File` → `Export` → `Image...`
   - 选择格式（PNG、JPG、PDF 等）

2. **导出为 PDF**：
   - `File` → `Export` → `PDF...`

3. **导出为 SQL 脚本**：
   - `Database` → `Generate Database...`
   - 选择要导出的对象
   - 生成 SQL 脚本

4. **导出为报告**：
   - `Report` → `Generate Report...`
   - 选择模板或自定义

## 最佳实践

1. **定期备份模型**：保存 `.pdm` 文件
2. **版本控制**：将模型文件纳入版本控制系统
3. **文档化**：为表和字段添加清晰的注释
4. **规范化**：遵循数据库设计规范
5. **同步更新**：数据库结构变更后，及时更新模型

## 相关资源

- PowerDesigner 官方文档
- MySQL 官方文档
- 项目 SQL 脚本：`src/main/resources/schema.sql`
- 数据库配置：`src/main/resources/application.yml`

