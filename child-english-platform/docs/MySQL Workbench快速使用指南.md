# MySQL Workbench 快速使用指南

## 🎯 为什么选择 MySQL Workbench？

- ✅ **完全免费**：MySQL 官方工具，无需注册或许可证
- ✅ **功能强大**：支持数据库设计、SQL 开发、服务器管理
- ✅ **反向工程**：可以从现有数据库自动生成 ER 图
- ✅ **易于使用**：界面友好，学习曲线低
- ✅ **跨平台**：支持 Windows、Mac、Linux

## 📥 下载和安装

### 步骤 1：下载

1. **访问官网**
   - 网址：https://dev.mysql.com/downloads/workbench/
   - 或者搜索 "MySQL Workbench download"

2. **选择版本**
   - 选择适合你系统的版本（Windows/Mac/Linux）
   - 推荐下载最新稳定版
   - 文件大小约 30-50 MB

3. **下载安装程序**
   - Windows: `.msi` 文件
   - Mac: `.dmg` 文件
   - Linux: `.deb` 或 `.rpm` 文件

### 步骤 2：安装

1. **运行安装程序**
   - Windows: 双击 `.msi` 文件
   - Mac: 打开 `.dmg` 并拖拽到应用程序文件夹
   - Linux: 使用包管理器安装

2. **完成安装**
   - 按照向导完成安装（通常只需几分钟）
   - 安装完成后启动 MySQL Workbench

## 🔌 连接数据库

### 步骤 1：创建新连接

1. **打开 MySQL Workbench**
   - 启动后，在主界面可以看到 "MySQL Connections" 区域

2. **创建连接**
   - 点击 "+" 按钮（或 "Add a new connection"）
   - 弹出连接配置窗口

### 步骤 2：配置连接信息

根据项目配置（`application.yml`），填写以下信息：

```
Connection Name: child_english
Connection Method: Standard (TCP/IP)
Hostname: localhost
Port: 3307
Username: root
Password: [你的MySQL密码]
Default Schema: child_english
```

**详细说明**：
- **Connection Name**: 任意名称，用于标识这个连接
- **Hostname**: `localhost`（数据库在本地）
- **Port**: `3307`（根据项目配置，不是默认的 3306）
- **Username**: `root`（或你的 MySQL 用户名）
- **Password**: 点击 "Store in Keychain" 可以保存密码
- **Default Schema**: `child_english`（数据库名）

### 步骤 3：测试连接

1. **测试连接**
   - 点击 "Test Connection" 按钮
   - 如果看到 "Successfully made the MySQL connection"，说明配置正确

2. **保存连接**
   - 点击 "OK" 保存连接配置
   - 连接会出现在主界面的连接列表中

### 步骤 4：连接到数据库

1. **双击连接**
   - 在主界面双击刚才创建的 `child_english` 连接
   - 输入密码（如果之前没有保存）

2. **连接成功**
   - 连接成功后，会打开 SQL 编辑器窗口
   - 左侧可以看到数据库对象浏览器

## 📊 生成 ER 图（反向工程）

### 步骤 1：启动反向工程

1. **打开菜单**
   - 菜单栏：`Database` → `Reverse Engineer...`
   - 或者使用快捷键（如果有）

2. **启动向导**
   - 会弹出 "Reverse Engineer Database" 向导窗口

### 步骤 2：选择连接

1. **选择连接**
   - 在 "Stored Connection" 下拉菜单中选择 `child_english`
   - 或者点击 "Manage Stored Connections" 管理连接

2. **输入密码**
   - 如果之前没有保存密码，需要输入密码
   - 点击 "Next"

### 步骤 3：选择数据库

1. **选择数据库**
   - 在数据库列表中选择 `child_english`
   - 点击 "Next"

### 步骤 4：选择要导入的对象

1. **选择对象类型**
   - **Tables**: 勾选（导入表）
   - **Views**: 可选（导入视图）
   - **Routines**: 可选（导入存储过程和函数）
   - **Routine Groups**: 可选

2. **选择具体的表**
   - 在表列表中，可以选择要导入的表：
     - 点击 "Select All" 选择所有表
     - 或者手动勾选需要的表
   - 推荐选择所有表，以便看到完整的数据库结构

3. **继续**
   - 点击 "Next"

### 步骤 5：确认并执行

1. **查看摘要**
   - 向导会显示将要导入的对象摘要
   - 检查是否正确

2. **执行反向工程**
   - 点击 "Execute" 开始生成 ER 图
   - 等待处理完成（可能需要几秒钟到几分钟，取决于表的数量）

3. **完成**
   - 处理完成后，点击 "Next" → "Finish"
   - ER 图会自动显示在主窗口中

## 🎨 查看和编辑 ER 图

### 查看表结构

1. **查看表信息**
   - 双击表可以查看详细信息
   - 或者右键点击表 → "Edit Table"

2. **查看字段**
   - 表中显示所有字段
   - 主键字段会有钥匙图标 🔑
   - 外键关系用连线表示

### 调整布局

1. **移动表**
   - 点击并拖拽表到合适的位置

2. **自动布局**
   - 右键点击空白处 → "Arrange" → "Auto Layout"
   - 或者使用菜单：`Model` → `Diagram` → `Auto Layout`

3. **缩放**
   - 使用鼠标滚轮缩放
   - 或者使用工具栏的缩放工具

### 查看关系

1. **外键关系**
   - 表之间的连线表示外键关系
   - 连线的一端指向主键表
   - 另一端指向外键表

2. **关系详情**
   - 双击连线可以查看关系的详细信息
   - 包括关联的字段

## 💾 导出 ER 图

### 导出为图片

1. **选择导出格式**
   - 菜单：`File` → `Export` → `Export as PNG`
   - 或者：`File` → `Export` → `Export as SVG`
   - 或者：`File` → `Export` → `Export as PDF`

2. **选择保存位置**
   - 选择保存路径
   - 输入文件名
   - 点击 "Save"

### 导出为 SQL

1. **生成 SQL 脚本**
   - 菜单：`Database` → `Forward Engineer...`
   - 选择要导出的对象
   - 生成 SQL 脚本

## 🔧 常用功能

### 1. SQL 查询

- 在 SQL 编辑器中编写和执行 SQL 查询
- 查看查询结果
- 导出查询结果为 CSV、JSON 等格式

### 2. 表数据管理

- 右键点击表 → "Select Rows - Limit 1000"
- 查看、编辑、插入、删除数据
- 支持批量操作

### 3. 数据库管理

- 创建、修改、删除数据库
- 管理用户和权限
- 查看服务器状态

### 4. 数据导入/导出

- 导入 SQL 脚本
- 导出表结构和数据
- 支持多种格式（CSV、JSON、SQL 等）

## 📋 项目数据库快速导入

针对本项目（`child_english`），快速导入步骤：

```bash
# 1. 下载并安装 MySQL Workbench
访问：https://dev.mysql.com/downloads/workbench/

# 2. 创建连接
Connection Name: child_english
Hostname: localhost
Port: 3307
Username: root
Password: [你的密码]
Default Schema: child_english

# 3. 连接数据库
双击连接，输入密码

# 4. 生成 ER 图
Database → Reverse Engineer...
→ 选择 child_english 数据库
→ 选择所有表
→ Execute → Finish

# 5. 导出图片（可选）
File → Export → Export as PNG/PDF
```

## ✅ 验证导入结果

导入完成后，你应该能看到：

- ✅ 所有数据库表（14+ 个表）
- ✅ 表之间的外键关系（连线）
- ✅ 主键标识（钥匙图标）
- ✅ 字段类型和约束
- ✅ 中文注释（如果数据库中有）

## 🆚 与 PowerDesigner 对比

| 功能 | MySQL Workbench | PowerDesigner |
|------|----------------|---------------|
| **价格** | 免费 ✅ | 商业软件 💰 |
| **许可证** | 无需许可证 ✅ | 需要许可证 ❌ |
| **MySQL 支持** | 完美支持 ✅ | 良好支持 ✅ |
| **反向工程** | 支持 ✅ | 支持 ✅ |
| **ER 图** | 支持 ✅ | 支持 ✅ |
| **SQL 开发** | 支持 ✅ | 有限支持 |
| **跨平台** | 支持 ✅ | 仅 Windows |
| **学习曲线** | 低 ✅ | 中等 |

## 💡 提示和技巧

1. **保存模型**
   - ER 图可以保存为 `.mwb` 文件
   - File → Save 保存模型

2. **快捷键**
   - `Ctrl + R`: 执行 SQL
   - `Ctrl + Shift + R`: 格式化 SQL
   - `F5`: 刷新对象浏览器

3. **自定义视图**
   - 可以创建多个 ER 图视图
   - 每个视图可以显示不同的表组合

4. **同步数据库**
   - 数据库结构变更后，可以重新执行反向工程
   - 或者手动更新模型

## 🔗 相关资源

- **官方下载**：https://dev.mysql.com/downloads/workbench/
- **官方文档**：https://dev.mysql.com/doc/workbench/en/
- **用户指南**：https://dev.mysql.com/doc/workbench/en/wb-getting-started.html
- **视频教程**：在 YouTube 搜索 "MySQL Workbench tutorial"

## ❓ 常见问题

### Q: 连接失败怎么办？

A: 
- 检查 MySQL 服务是否运行
- 确认端口是 3307（不是 3306）
- 确认用户名和密码正确
- 检查防火墙设置

### Q: ER 图显示不完整？

A:
- 确保选择了所有表
- 使用 Auto Layout 自动布局
- 调整缩放比例查看完整视图

### Q: 中文显示乱码？

A:
- MySQL Workbench 默认支持 UTF-8
- 如果仍有问题，检查数据库字符集设置

### Q: 可以编辑表结构吗？

A:
- 可以！双击表打开编辑窗口
- 可以添加、修改、删除字段
- 可以修改字段类型和约束

## 🎉 总结

MySQL Workbench 是一个功能强大且完全免费的数据库建模工具，特别适合 MySQL 数据库。对于本项目，强烈推荐使用 MySQL Workbench 替代 PowerDesigner，因为它：

- ✅ 完全免费，无需担心许可证问题
- ✅ 与 MySQL 完美集成
- ✅ 功能强大，易于使用
- ✅ 支持反向工程，可以快速生成 ER 图

开始使用吧！🚀

