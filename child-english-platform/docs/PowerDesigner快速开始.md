# PowerDesigner 快速开始指南

## 🚀 快速安装步骤（5分钟）

### 第一步：下载 PowerDesigner

**方法 1：从 SAP 官网下载**

1. **访问 SAP 官网**
   - 主页面：https://www.sap.com/
   - 搜索 "PowerDesigner" 或访问产品页面
   - 如果链接失效，尝试：https://www.sap.com/products/technology-platform/powerdesigner-data-modeling-tools.html

2. **注册账号**
   - 点击"免费试用"或"下载"
   - 注册 SAP 账号（免费）
   - 登录后下载安装程序

**方法 2：使用替代工具（推荐，免费）**

如果 PowerDesigner 下载困难，推荐使用 **MySQL Workbench**（免费，官方工具）：

1. **下载 MySQL Workbench**
   - 访问：https://dev.mysql.com/downloads/workbench/
   - 选择 Windows 版本
   - 下载并安装（无需注册）

2. **使用 MySQL Workbench 导入数据库**
   - 打开 MySQL Workbench
   - 创建新连接（localhost:3307）
   - Database → Reverse Engineer... 生成 ER 图
   - 功能类似 PowerDesigner，且完全免费

**注意**：如果继续使用 PowerDesigner，请确保下载的是官方版本

### 第二步：安装 PowerDesigner

1. 运行下载的安装程序
2. 按照向导完成安装（保持默认选项即可）
3. 安装完成后启动 PowerDesigner

### 第三步：下载 MySQL ODBC 驱动

1. **访问**：https://dev.mysql.com/downloads/connector/odbc/
2. **重要**：选择 **32-bit (x86)** 版本（不是 64-bit）
3. 下载并安装 `.msi` 文件

### 第四步：配置 ODBC 数据源

**方法 A：使用脚本（推荐）**

1. 右键点击 `scripts/配置PowerDesigner连接.bat`
2. 选择"以管理员身份运行"
3. 按照提示配置连接

**方法 B：手动配置**

1. 按 `Win + R`，输入 `odbcad32.exe`，回车
2. 切换到"系统 DSN"选项卡
3. 点击"添加"
4. 选择 "MySQL ODBC 8.0 Unicode Driver"
5. 填写连接信息：
   ```
   Data Source Name: child_english_pd
   TCP/IP Server: localhost
   Port: 3307
   User: root
   Password: [你的MySQL密码]
   Database: child_english
   ```
6. 点击"Test"测试连接
7. 点击"OK"保存

### 第五步：在 PowerDesigner 中导入表

1. **创建模型**
   - File → New Model
   - 选择 Physical Data Model
   - 选择 MySQL 8.0
   - 点击 OK

2. **配置连接**
   - Database → Configure Connections...
   - Add Data Source → ODBC machine data source
   - 选择 `child_english_pd`
   - 输入用户名和密码
   - Test Connection 测试

3. **导入表**
   - Database → Update Model from Database...
   - 选择 `child_english_pd` 连接
   - 点击 Connect
   - 在 Selection 选项卡中选择所有表
   - 在 Options 选项卡中勾选所有选项
   - 点击 OK 开始导入

## ✅ 验证安装

导入完成后，你应该能看到：
- ✅ 14+ 个数据库表
- ✅ 表之间的外键关系（连线）
- ✅ 中文注释正确显示
- ✅ 主键和索引正确

## 📚 详细文档

- **完整安装指南**：`docs/PowerDesigner安装和配置指南.md`
- **导入方法说明**：`docs/PowerDesigner导入数据库表指南.md`
- **替代工具推荐**：`docs/数据库建模工具推荐.md` ⭐ 如果 PowerDesigner 下载困难，推荐使用 MySQL Workbench

## ❓ 遇到问题？

### 常见问题快速解决

1. **PowerDesigner 下载链接失效**
   - 尝试在 SAP 官网搜索 "PowerDesigner"
   - 或者使用替代工具：**MySQL Workbench**（免费，推荐）
   - 查看：`docs/数据库建模工具推荐.md`

2. **许可证错误**
   - 需要重新安装 PowerDesigner
   - 或者使用免费的 MySQL Workbench（无需许可证）

3. **找不到 32 位 ODBC**
   - 直接运行：`C:\Windows\SysWOW64\odbcad32.exe`
   - 或者使用 MySQL Workbench（不需要 ODBC）

4. **连接失败**
   - 检查 MySQL 服务是否运行
   - 确认端口是 3307（不是 3306）
   - 确认数据库 `child_english` 已创建

5. **中文乱码**
   - PowerDesigner: Model → Model Options → Default charset → UTF-8
   - MySQL Workbench: 默认支持 UTF-8，无需配置

6. **表关系未显示**
   - 确保在导入时勾选了 "Foreign keys"
   - 检查数据库中的外键约束

## 🎯 下一步

导入成功后，你可以：
- 📸 导出为图片（File → Export → Image）
- 📄 导出为 PDF（File → Export → PDF）
- 📝 生成数据库文档（Report → Generate Report）

## 💡 提示

- PowerDesigner 是 32 位应用，必须使用 32 位 ODBC 驱动
- 保存模型文件为 `.pdm` 格式，方便后续使用
- 定期更新模型，保持与数据库同步

