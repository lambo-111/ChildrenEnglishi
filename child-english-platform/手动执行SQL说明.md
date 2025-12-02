# 手动执行SQL脚本说明

## 问题
上传音频时出现错误：`Unknown column 'lyrics_status' in 'field list'`

## 原因
数据库表 `audio_library` 缺少 `lyrics` 和 `lyrics_status` 字段。

## 解决方法

### 方法一：使用MySQL命令行（推荐）

1. **打开命令提示符**

2. **进入项目目录**
   ```cmd
   cd D:\lambo-vice\child-english-platform
   ```

3. **执行SQL脚本**
   ```cmd
   mysql -h localhost -P 3307 -u root -p child_english < src\main\resources\add_lyrics_columns.sql
   ```
   
   然后输入数据库密码（如果设置了密码）

### 方法二：使用MySQL客户端工具

#### 使用Navicat

1. 打开Navicat，连接到数据库
2. 选择 `child_english` 数据库
3. 点击"查询" → "新建查询"
4. 打开文件：`src\main\resources\add_lyrics_columns.sql`
5. 执行查询（F5）

#### 使用MySQL Workbench

1. 打开MySQL Workbench，连接到数据库
2. 选择 `child_english` 数据库
3. File → Open SQL Script
4. 选择：`src\main\resources\add_lyrics_columns.sql`
5. 点击执行按钮（⚡）

#### 使用phpMyAdmin

1. 打开phpMyAdmin
2. 选择 `child_english` 数据库
3. 点击"SQL"标签
4. 复制 `add_lyrics_columns.sql` 文件内容
5. 粘贴到SQL输入框
6. 点击"执行"

### 方法三：直接执行SQL语句

打开任何MySQL客户端，连接到数据库后执行：

```sql
-- 为audio_library表添加歌词相关字段
ALTER TABLE `audio_library` 
ADD COLUMN `lyrics` text COMMENT '歌词内容（JSON格式，包含时间轴）' AFTER `status`,
ADD COLUMN `lyrics_status` int DEFAULT 0 COMMENT '歌词状态：0=未识别, 1=识别中, 2=已识别, 3=识别失败' AFTER `lyrics`;
```

## 验证

执行完成后，验证字段是否添加成功：

```sql
DESCRIBE audio_library;
```

应该能看到 `lyrics` 和 `lyrics_status` 两个字段。

## 执行完成后

1. 重启Spring Boot应用
2. 重新尝试上传音频
3. 应该可以正常上传了

## 如果还是失败

检查：
1. 数据库连接信息是否正确（查看 `application.yml`）
2. 是否有执行SQL的权限
3. 表名是否正确（`audio_library`）

