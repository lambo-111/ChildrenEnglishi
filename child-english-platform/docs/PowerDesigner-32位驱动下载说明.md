# PowerDesigner 32位 MySQL ODBC 驱动下载说明

## ⚠️ 重要提示

PowerDesigner 是 **32 位应用程序**，必须使用 **32 位 (x86)** 的 MySQL ODBC 驱动，即使你的 Windows 系统是 64 位的。

## 🔍 如何找到 32-bit 版本

### 方法 1：在下载页面选择操作系统

1. 访问：https://dev.mysql.com/downloads/connector/odbc/
2. 找到 "Select Operating System" 下拉菜单
3. 选择 **"Microsoft Windows (x86, 32-bit)"** 或 **"Windows (x86, 32-bit)"**
4. 页面会刷新，显示 32-bit 版本的下载选项

### 方法 2：使用旧版本（推荐）

较新的 MySQL Connector/ODBC 版本（如 9.x）可能不再提供单独的 32-bit 安装包。建议使用 **MySQL Connector/ODBC 8.0**，它仍然提供 32-bit 版本。

**直接访问链接**：
- **MySQL Connector/ODBC 8.0**: https://dev.mysql.com/downloads/connector/odbc/8.0.html
- **MySQL Connector/ODBC 5.3**: https://dev.mysql.com/downloads/connector/odbc/5.3.html

在这些页面中：
1. 在 "Select Operating System" 中选择 **"Windows (x86, 32-bit)"**
2. 下载 MSI Installer（如 `mysql-connector-odbc-8.0.33-winx32.msi`）

### 方法 3：使用通用安装包

某些 MySQL ODBC 安装包同时包含 32-bit 和 64-bit 驱动：
- 安装时会自动安装两个版本
- 可以在安装时选择安装哪些组件

## 📥 推荐下载版本

### MySQL Connector/ODBC 8.0.33（稳定推荐）

**下载链接**：https://dev.mysql.com/downloads/connector/odbc/8.0.html

**文件信息**：
- 文件名：`mysql-connector-odbc-8.0.33-winx32.msi`
- 大小：约 15-20 MB
- 版本：8.0.33
- 平台：Windows (x86, 32-bit)

### MySQL Connector/ODBC 5.3.14（备选）

如果 8.0 版本有问题，可以使用 5.3 版本：
- 下载链接：https://dev.mysql.com/downloads/connector/odbc/5.3.html
- 选择 Windows (x86, 32-bit)

## ✅ 验证安装

安装完成后，验证 32-bit 驱动是否已安装：

1. **打开 32 位 ODBC 数据源管理器**
   - 按 `Win + R`
   - 输入：`C:\Windows\SysWOW64\odbcad32.exe`
   - 回车

2. **检查驱动程序**
   - 切换到 "驱动程序" 选项卡
   - 查找 "MySQL ODBC 8.0 Unicode Driver" 或 "MySQL ODBC 5.3 Unicode Driver"
   - 如果能看到，说明安装成功

3. **注意区分**
   - 32 位 ODBC 管理器路径：`C:\Windows\SysWOW64\odbcad32.exe`
   - 64 位 ODBC 管理器路径：`C:\Windows\System32\odbcad32.exe`
   - **必须使用 32 位版本**！

## 🔄 如果确实找不到 32-bit 版本

### 替代方案 1：使用 JDBC 连接（推荐）

如果无法找到 32-bit ODBC 驱动，可以使用 JDBC 连接方式：

1. **下载 MySQL JDBC 驱动**
   - 访问：https://dev.mysql.com/downloads/connector/j/
   - 下载 `mysql-connector-java-8.0.xx.jar`（任何版本都可以）

2. **在 PowerDesigner 中配置 JDBC 连接**
   - Database → Configure Connections...
   - Add Data Source → Connection Profile
   - Connection Type: JDBC
   - DBMS Type: MySQL
   - JDBC driver class: `com.mysql.cj.jdbc.Driver`
   - JDBC connection URL: `jdbc:mysql://localhost:3307/child_english?useSSL=false&serverTimezone=Asia/Shanghai&characterEncoding=utf8&allowPublicKeyRetrieval=true`
   - JDBC driver jar files: 选择下载的 jar 文件
   - User name: root
   - Password: 你的密码

3. **测试连接并导入表**

### 替代方案 2：使用旧版本 PowerDesigner

某些旧版本的 PowerDesigner 可能对驱动版本要求不那么严格，但这不是推荐方案。

## 📋 安装步骤总结

1. ✅ 访问 MySQL Connector/ODBC 8.0 下载页面
2. ✅ 选择 "Windows (x86, 32-bit)" 操作系统
3. ✅ 下载 MSI Installer
4. ✅ 运行安装程序（以管理员身份）
5. ✅ 验证安装（打开 32 位 ODBC 管理器检查）
6. ✅ 配置 ODBC 数据源
7. ✅ 在 PowerDesigner 中连接并导入表

## ❓ 常见问题

### Q: 为什么必须用 32-bit？

A: PowerDesigner 是 32 位应用程序，只能使用 32 位的 ODBC 驱动。即使你的系统是 64 位的，也必须安装 32 位驱动。

### Q: 64-bit 驱动能用吗？

A: 理论上不行。但如果你尝试后能正常工作，也可以使用。不过建议还是使用 32-bit 驱动以确保兼容性。

### Q: 安装后找不到驱动？

A: 
- 确保安装的是 32-bit 版本
- 使用 32 位 ODBC 管理器检查（`C:\Windows\SysWOW64\odbcad32.exe`）
- 不要使用 64 位 ODBC 管理器

### Q: 可以同时安装 32-bit 和 64-bit 吗？

A: 可以。两个版本可以共存，互不影响。只需要确保在 PowerDesigner 中使用 32-bit 版本。

## 🔗 相关链接

- MySQL Connector/ODBC 8.0: https://dev.mysql.com/downloads/connector/odbc/8.0.html
- MySQL Connector/ODBC 5.3: https://dev.mysql.com/downloads/connector/odbc/5.3.html
- MySQL Connector/J (JDBC): https://dev.mysql.com/downloads/connector/j/
- PowerDesigner 官方文档: https://help.sap.com/docs/powerdesigner

