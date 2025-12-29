# PowerDesigner 安装和配置完整指南

## 一、下载 PowerDesigner

### 方式 1：官方下载（推荐）

1. **访问 SAP PowerDesigner 官网**
   - 网址：https://www.sap.com/products/technology-platform/powerdesigner.html
   - 或者直接搜索 "SAP PowerDesigner download"

2. **下载选项**
   - 需要注册 SAP 账号（免费）
   - 选择适合 Windows 的版本
   - 注意：PowerDesigner 通常是 32 位应用程序

3. **试用版**
   - SAP 提供 30 天免费试用
   - 功能完整，适合学习和测试

### 方式 2：教育版/学生版

- 如果是在校学生，可以申请教育版
- 访问 SAP 教育版页面申请

### 方式 3：企业版

- 如果公司有 SAP 授权，联系 IT 部门获取安装包

## 二、安装 PowerDesigner

### 安装步骤

1. **运行安装程序**
   - 双击下载的安装文件（通常是 `.exe` 或 `.msi`）
   - 如果提示需要管理员权限，右键选择"以管理员身份运行"

2. **安装向导**
   - 选择安装语言（建议选择中文或英文）
   - 接受许可协议
   - 选择安装路径（默认即可）
   - 选择组件（保持默认选择）
   - 点击"安装"开始安装

3. **完成安装**
   - 等待安装完成（可能需要几分钟）
   - 安装完成后，可以选择立即启动 PowerDesigner

### 注意事项

- PowerDesigner 是 32 位应用程序
- 需要安装 32 位的 MySQL ODBC 驱动（即使系统是 64 位）
- 确保有足够的磁盘空间（至少 500MB）

## 三、下载并安装 MySQL ODBC 驱动

### 步骤 1：下载 MySQL ODBC 驱动

1. **访问 MySQL 官网**
   - 网址：https://dev.mysql.com/downloads/connector/odbc/
   - 或者直接搜索 "MySQL Connector/ODBC download"

2. **选择版本**
   - **重要**：选择 **32-bit (x86)** 版本（因为 PowerDesigner 是 32 位）
   - **如何找到 32-bit 版本**：
     - 在下载页面，点击 "Select Operating System" 下拉菜单
     - 选择 "Microsoft Windows (x86, 32-bit)" 或 "Windows (x86, 32-bit)"
     - 如果当前页面只显示 64-bit，尝试以下方法：
       - 方法 A：在版本选择下拉菜单中选择较旧版本（如 8.0.33 或 5.3.14），这些版本通常同时提供 32-bit 和 64-bit
       - 方法 B：直接访问旧版本页面：https://dev.mysql.com/downloads/connector/odbc/8.0.html
       - 方法 C：如果确实找不到 32-bit，可以尝试安装 64-bit 版本，然后在 ODBC 配置时使用 64-bit 数据源管理器（但 PowerDesigner 可能无法识别）
   - 推荐版本：MySQL Connector/ODBC 8.0（32-bit）
   - 下载 `.msi` 安装文件（如 `mysql-connector-odbc-8.0.xx-winx32.msi`）

### 步骤 2：安装 MySQL ODBC 驱动

1. **运行安装程序**
   - 双击下载的 `.msi` 文件
   - 如果提示需要管理员权限，右键选择"以管理员身份运行"

2. **安装向导**
   - 选择"Typical"（典型安装）
   - 点击"Install"开始安装
   - 等待安装完成

3. **验证安装**
   - 打开"控制面板" → "管理工具" → "ODBC 数据源 (32 位)"
   - 在"驱动程序"选项卡中，应该能看到 "MySQL ODBC 8.0 Unicode Driver" 或类似名称

## 四、配置 ODBC 数据源

### 步骤 1：打开 ODBC 数据源管理器

1. **Windows 10/11**
   - 按 `Win + R` 打开运行对话框
   - 输入：`odbcad32.exe`（32 位版本）
   - 或者：控制面板 → 管理工具 → ODBC 数据源 (32 位)

2. **重要提示**
   - 必须使用 **32 位** 的 ODBC 数据源管理器
   - 64 位系统的路径通常是：`C:\Windows\SysWOW64\odbcad32.exe`

### 步骤 2：创建系统 DSN

1. **切换到"系统 DSN"选项卡**
   - 点击"系统 DSN"选项卡（不是"用户 DSN"）

2. **添加数据源**
   - 点击"添加"按钮
   - 选择 "MySQL ODBC 8.0 Unicode Driver"（或你安装的版本）
   - 点击"完成"

3. **配置连接参数**

   在弹出的配置窗口中，填写以下信息：

   ```
   Data Source Name: child_english_pd
   Description: PowerDesigner MySQL Connection
   TCP/IP Server: localhost
   Port: 3307
   User: root
   Password: [你的MySQL密码]
   Database: child_english
   ```

   **详细说明**：
   - **Data Source Name**: 任意名称，用于标识这个连接（如 `child_english_pd`）
   - **TCP/IP Server**: `localhost`（如果数据库在本地）
   - **Port**: `3307`（根据你的项目配置）
   - **User**: `root`（或你的 MySQL 用户名）
   - **Password**: 你的 MySQL 密码
   - **Database**: `child_english`（数据库名）

4. **测试连接**
   - 点击"Test"按钮
   - 如果看到 "Connection successful" 或"连接成功"，说明配置正确
   - 如果失败，检查：
     - MySQL 服务是否运行
     - 端口号是否正确（3307）
     - 用户名和密码是否正确
     - 数据库名是否存在

5. **保存配置**
   - 点击"OK"保存配置
   - 在系统 DSN 列表中应该能看到新创建的数据源

## 五、在 PowerDesigner 中配置连接

### 步骤 1：创建新的物理数据模型

1. **启动 PowerDesigner**
   - 双击桌面图标或从开始菜单启动

2. **创建新模型**
   - 点击菜单：`File` → `New Model`
   - 或者使用快捷键 `Ctrl + N`

3. **选择模型类型**
   - 在左侧选择 `Physical Data Model`
   - 在右侧选择 `MySQL 8.0`（或 `MySQL 5.0`，根据你的 MySQL 版本）
   - 点击 `OK`

### 步骤 2：配置数据库连接

1. **打开连接配置**
   - 点击菜单：`Database` → `Configure Connections...`
   - 或者使用快捷键

2. **添加数据源**
   - 点击 `Add Data Source...` 按钮
   - 选择 `ODBC machine data source`
   - 点击 `OK`

3. **选择 ODBC 数据源**
   - 在数据源列表中，选择刚才创建的 `child_english_pd`
   - 或者点击右侧的 `...` 按钮浏览数据源

4. **输入认证信息**
   - **User name**: `root`（或你的 MySQL 用户名）
   - **Password**: 你的 MySQL 密码
   - 勾选 `Save password`（可选，方便下次使用）

5. **测试连接**
   - 点击 `Test Connection` 按钮
   - 如果看到 "Connection successful"，说明配置成功
   - 点击 `OK` 保存

### 步骤 3：从数据库导入表结构

1. **打开更新模型对话框**
   - 点击菜单：`Database` → `Update Model from Database...`
   - 或者使用快捷键

2. **选择数据源**
   - 在连接列表中选择刚才配置的 `child_english_pd`
   - 点击 `Connect` 按钮

3. **选择要导入的对象**
   - 切换到 `Selection` 选项卡
   - 在左侧树形结构中，展开 `Tables`
   - 选择要导入的表：
     - 点击 `Select All` 选择所有表
     - 或者手动勾选需要的表

4. **配置导入选项**
   - 切换到 `Options` 选项卡
   - 确保勾选了以下选项：
     - ✅ `Tables`（表）
     - ✅ `Primary keys`（主键）
     - ✅ `Foreign keys`（外键）
     - ✅ `Indexes`（索引）
     - ✅ `Check constraints`（检查约束）
     - ✅ `Comments`（注释）
     - ✅ `Table comments`（表注释）

5. **开始导入**
   - 点击 `OK` 开始导入
   - 等待导入完成（可能需要几秒钟到几分钟，取决于表的数量）

6. **查看结果**
   - 导入完成后，表结构将显示在模型画布上
   - 可以拖拽调整表的位置
   - 双击表可以查看和编辑详细信息

## 六、验证导入结果

### 检查要点

1. **表数量**
   - 确认所有表都已导入（应该有 14+ 个表）

2. **字段完整性**
   - 双击表，检查字段是否完整
   - 检查字段类型是否正确

3. **主键和外键**
   - 检查主键是否正确设置
   - 检查外键关系是否正确显示（表之间的连线）

4. **注释**
   - 检查中文注释是否正确显示
   - 如果出现乱码，参考"常见问题"部分

## 七、常见问题解决

### 问题 1：找不到 32 位 ODBC 数据源管理器

**解决方案**：
- 直接运行：`C:\Windows\SysWOW64\odbcad32.exe`
- 或者在开始菜单搜索 "ODBC"，选择 32 位版本

### 问题 1.5：找不到 32-bit MySQL ODBC 驱动下载

**问题**：下载页面只显示 64-bit 版本，找不到 32-bit 版本

**解决方案**：

1. **尝试选择旧版本**
   - 在版本下拉菜单中选择 8.0.33 或更早版本
   - 旧版本通常同时提供 32-bit 和 64-bit

2. **直接访问旧版本页面**
   - MySQL Connector/ODBC 8.0: https://dev.mysql.com/downloads/connector/odbc/8.0.html
   - MySQL Connector/ODBC 5.3: https://dev.mysql.com/downloads/connector/odbc/5.3.html
   - 在这些页面中选择 "Windows (x86, 32-bit)"

3. **使用通用安装包**
   - 某些版本的安装包同时包含 32-bit 和 64-bit 驱动
   - 安装时会自动安装两个版本

4. **替代方案：使用 JDBC 连接**
   - 如果确实无法找到 32-bit ODBC 驱动，可以在 PowerDesigner 中使用 JDBC 连接
   - 参考文档中的"方式 B：使用 JDBC 连接"部分

### 问题 2：连接测试失败

**可能原因和解决方案**：

1. **MySQL 服务未运行**
   - 打开"服务"（services.msc）
   - 找到 MySQL 服务，确保状态为"正在运行"

2. **端口号错误**
   - 确认端口是 `3307`（不是默认的 3306）
   - 可以在 MySQL 配置文件中查看端口设置

3. **用户名或密码错误**
   - 确认用户名是 `root`
   - 确认密码正确（注意大小写）

4. **数据库不存在**
   - 确认数据库 `child_english` 已创建
   - 可以在 MySQL 命令行或客户端中执行：`SHOW DATABASES;`

5. **防火墙阻止**
   - 检查 Windows 防火墙设置
   - 确保允许 MySQL 端口（3307）的通信

### 问题 3：中文注释乱码

**解决方案**：

1. **在 PowerDesigner 中设置编码**
   - 点击菜单：`Model` → `Model Options...`
   - 找到 `Default charset`
   - 选择 `UTF-8`
   - 点击 `OK`

2. **重新导入**
   - 删除当前模型中的表
   - 重新执行导入操作

### 问题 4：表关系未显示

**解决方案**：

1. **检查数据库中的外键**
   - 在 MySQL 中执行：`SHOW CREATE TABLE 表名;`
   - 确认外键约束已创建

2. **手动创建关系**
   - 在 PowerDesigner 工具栏中选择 `Reference` 工具
   - 从子表拖拽到父表
   - 双击关系线，设置外键字段

### 问题 5：PowerDesigner 无法启动

**解决方案**：

1. **检查系统要求**
   - Windows 7 或更高版本
   - 至少 2GB RAM
   - 至少 500MB 磁盘空间

2. **以管理员身份运行**
   - 右键点击 PowerDesigner 图标
   - 选择"以管理员身份运行"

3. **检查兼容性**
   - 右键点击 PowerDesigner 图标 → 属性 → 兼容性
   - 尝试以兼容模式运行

## 八、快速配置脚本

为了方便配置，你可以使用以下 PowerShell 脚本来快速配置 ODBC 数据源（需要管理员权限）：

```powershell
# 注意：这个脚本需要管理员权限运行
# 右键 PowerShell，选择"以管理员身份运行"

# 配置 ODBC 数据源的注册表项
$dsnName = "child_english_pd"
$server = "localhost"
$port = "3307"
$database = "child_english"
$user = "root"
# 注意：密码需要手动输入，不要硬编码在脚本中

Write-Host "请手动在 ODBC 数据源管理器中配置连接，因为密码需要安全输入"
Write-Host "数据源名称: $dsnName"
Write-Host "服务器: $server"
Write-Host "端口: $port"
Write-Host "数据库: $database"
Write-Host "用户名: $user"
Write-Host ""
Write-Host "打开 ODBC 数据源管理器..."
Start-Process "C:\Windows\SysWOW64\odbcad32.exe"
```

## 九、下一步操作

配置完成后，你可以：

1. **保存模型**
   - `File` → `Save` 保存为 `.pdm` 文件

2. **导出为图片**
   - `File` → `Export` → `Image...`
   - 选择 PNG 或 JPG 格式

3. **导出为 PDF**
   - `File` → `Export` → `PDF...`

4. **生成文档**
   - `Report` → `Generate Report...`
   - 选择模板生成数据库文档

## 十、获取帮助

如果遇到问题：

1. **查看 PowerDesigner 帮助**
   - 按 `F1` 打开帮助文档

2. **查看项目文档**
   - `docs/PowerDesigner导入数据库表指南.md`

3. **检查数据库配置**
   - `src/main/resources/application.yml`

4. **查看 SQL 脚本**
   - `src/main/resources/schema.sql`

## 附录：项目数据库信息

根据项目配置，数据库连接信息如下：

- **数据库类型**: MySQL
- **主机**: localhost
- **端口**: 3307
- **数据库名**: child_english
- **用户名**: root
- **密码**: 需要从环境变量或配置中获取

**主要表列表**：
- sys_user（用户表）
- sys_role（角色表）
- sys_class（班级表）
- file_info（文件信息表）
- audio_library（音频库表）
- picture_book（绘本库表）
- 等等...

