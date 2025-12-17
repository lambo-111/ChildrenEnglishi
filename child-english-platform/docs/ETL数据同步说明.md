# ETL数据同步说明

## 概述

ETL（Extract, Transform, Load）数据同步系统负责将业务数据库（`child_english`）中的数据同步到统计数据库（`child_english_stat`），用于数据分析和报表生成。系统支持增量同步和全量同步两种模式。

## 架构设计

### 数据库架构

- **业务数据库** (`child_english`): 主数据源，存储业务数据
- **统计数据库** (`child_english_stat`): 数据仓库，存储用于统计分析的数据

### 核心组件

1. **DataSyncService**: 数据同步服务，负责执行同步逻辑
2. **DataSyncConfig**: 同步配置实体，定义同步规则
3. **DataSyncTask**: 同步任务实体，记录每次同步任务的状态
4. **DataSyncRecord**: 同步记录实体，记录每条数据的同步状态

## 数据表结构

### 1. 数据同步配置表 (`data_sync_config`)

存储同步规则配置，包括：

- `config_id`: 配置ID（主键）
- `config_name`: 配置名称
- `source_table`: 源表名（业务库）
- `target_table`: 目标表名（统计库）
- `sync_type`: 同步类型（INCREMENTAL=增量, FULL=全量）
- `sync_field`: 同步字段（用于增量同步的时间字段，如 `update_time`）
- `sync_condition`: 同步条件（SQL WHERE条件，可选）
- `enabled`: 是否启用（0=禁用, 1=启用）
- `cron_expression`: 定时任务表达式（Cron格式）
- `batch_size`: 批量同步大小（默认1000）

### 2. 数据同步任务表 (`data_sync_task`)

记录每次同步任务的执行状态：

- `task_id`: 任务ID（主键）
- `task_name`: 任务名称
- `source_table`: 源表名
- `target_table`: 目标表名
- `sync_type`: 同步类型
- `sync_status`: 同步状态（PENDING=待执行, RUNNING=执行中, SUCCESS=成功, FAILED=失败）
- `start_time`: 开始时间
- `end_time`: 结束时间
- `sync_count`: 同步数据条数
- `error_message`: 错误信息

### 3. 数据同步记录表 (`data_sync_record`)

记录每条数据的同步状态：

- `record_id`: 记录ID（主键）
- `source_table`: 源表名
- `source_id`: 源数据ID（主键）
- `sync_type`: 同步类型
- `sync_status`: 同步状态（PENDING=待同步, SYNCED=已同步, FAILED=同步失败）
- `sync_time`: 同步时间
- `task_id`: 关联的任务ID
- `error_message`: 错误信息

### 4. 业务表同步字段

需要同步的业务表需要添加以下字段：

- `sync_status`: 同步状态（PENDING=待同步, SYNCED=已同步, FAILED=同步失败）
- `sync_time`: 最后同步时间
- `sync_type`: 同步类型（INCREMENTAL=增量, FULL=全量）

## 同步类型

### 增量同步 (INCREMENTAL)

**适用场景**: 日常数据同步，只同步自上次同步后新增或修改的数据

**工作原理**:
1. 从Redis或数据库获取上次同步时间
2. 查询源表中 `sync_field` 字段大于上次同步时间的数据
3. 批量同步数据到目标表（使用 INSERT ... ON DUPLICATE KEY UPDATE）
4. 更新同步状态和最后同步时间

**优点**:
- 性能高，只处理增量数据
- 对业务数据库影响小
- 适合频繁同步

### 全量同步 (FULL)

**适用场景**: 初始化数据或数据修复

**工作原理**:
1. 查询源表所有数据（可配置同步条件）
2. 清空目标表（TRUNCATE）
3. 批量插入所有数据
4. 更新同步状态和最后同步时间

**优点**:
- 数据一致性高
- 适合初始化或修复场景

**缺点**:
- 性能开销大
- 对业务数据库影响较大

## 同步流程

### 增量同步流程

```
1. 创建同步任务 (PENDING)
   ↓
2. 更新任务状态 (RUNNING)
   ↓
3. 获取上次同步时间（从Redis或数据库）
   ↓
4. 查询待同步数据（基于sync_field）
   ↓
5. 批量同步数据（分批处理）
   ├─ 插入或更新目标表
   ├─ 记录同步状态
   └─ 更新业务表同步标记
   ↓
6. 更新任务状态 (SUCCESS)
   ↓
7. 更新最后同步时间（存储到Redis，30天过期）
```

### 全量同步流程

```
1. 创建同步任务 (PENDING)
   ↓
2. 更新任务状态 (RUNNING)
   ↓
3. 查询所有数据（可配置条件）
   ↓
4. 清空目标表 (TRUNCATE)
   ↓
5. 批量同步数据（分批处理）
   ├─ 插入目标表
   ├─ 记录同步状态
   └─ 更新业务表同步标记
   ↓
6. 更新任务状态 (SUCCESS)
   ↓
7. 更新最后同步时间（存储到Redis，30天过期）
```

## 配置示例

### 初始化同步配置

系统预置了以下同步配置：

```sql
-- 用户数据同步（每天凌晨2点）
INSERT INTO `data_sync_config` VALUES
('用户数据同步', 'sys_user', 'stat_user', 'INCREMENTAL', 'update_time', 1, '0 0 2 * * ?', 1000);

-- 班级数据同步（每天凌晨2点）
INSERT INTO `data_sync_config` VALUES
('班级数据同步', 'sys_class', 'stat_class', 'INCREMENTAL', 'update_time', 1, '0 0 2 * * ?', 1000);

-- 学习计划同步（每天凌晨3点）
INSERT INTO `data_sync_config` VALUES
('学习计划同步', 'study_plan', 'stat_study_plan', 'INCREMENTAL', 'update_time', 1, '0 0 3 * * ?', 1000);

-- 消息数据同步（每30分钟）
INSERT INTO `data_sync_config` VALUES
('消息数据同步', 'message', 'stat_message', 'INCREMENTAL', 'create_time', 1, '0 */30 * * * ?', 500);
```

### Cron表达式说明

- `0 0 2 * * ?`: 每天凌晨2点执行
- `0 0 3 * * ?`: 每天凌晨3点执行
- `0 */30 * * * ?`: 每30分钟执行一次

## 使用方式

### 1. 手动触发同步

通过 `DataSyncController` API接口手动触发同步：

```java
// 增量同步
POST /api/sync/incremental
{
  "sourceTable": "sys_user",
  "targetTable": "stat_user",
  "syncField": "update_time",
  "batchSize": 1000
}

// 全量同步
POST /api/sync/full
{
  "sourceTable": "sys_user",
  "targetTable": "stat_user",
  "batchSize": 1000
}
```

### 2. 定时任务同步

系统会根据 `data_sync_config` 表中的 `cron_expression` 自动执行定时同步任务。

### 3. 查询同步状态

```java
// 查询任务状态
GET /api/sync/task/{taskId}

// 查询数据同步状态
GET /api/sync/record?sourceTable=sys_user&sourceId=123

// 查询待同步数据数量
GET /api/sync/pending-count?sourceTable=sys_user
```

## 性能优化

### 批量处理

- 默认批量大小：1000条
- 可根据数据量调整 `batch_size` 配置
- 大批量数据建议使用更大的批次（如5000-10000）

### Redis缓存

- 最后同步时间存储在Redis中，key格式：`sync:last_time:{sourceTable}`
- 过期时间：30天
- 减少数据库查询，提高性能

### 索引优化

业务表需要添加以下索引：

```sql
-- 同步状态索引
CREATE INDEX idx_sync_status ON {table_name}(sync_status);

-- 同步时间索引
CREATE INDEX idx_sync_time ON {table_name}(sync_time);

-- 同步字段索引（用于增量同步）
CREATE INDEX idx_{sync_field} ON {table_name}({sync_field});
```

## 错误处理

### 同步失败处理

1. **任务级别失败**: 整个同步任务失败，记录错误信息到 `data_sync_task.error_message`
2. **数据级别失败**: 单条数据同步失败，记录到 `data_sync_record.error_message`，不影响其他数据
3. **重试机制**: 失败的数据可以通过重新执行同步任务进行重试

### 监控和告警

- 监控同步任务执行时间
- 监控同步失败率
- 监控待同步数据积压量
- 建议设置告警：连续3次同步失败或待同步数据超过10万条

## 注意事项

1. **数据一致性**: 增量同步依赖时间字段，确保业务表的时间字段准确更新
2. **主键映射**: 系统根据表名自动识别主键字段，需要在 `DataSyncService.getPrimaryKey()` 中配置
3. **表结构一致性**: 目标表结构应与源表保持一致，或配置字段映射规则
4. **并发控制**: 同一表的同步任务不应并发执行，建议通过分布式锁控制
5. **数据量控制**: 全量同步会清空目标表，谨慎使用
6. **事务管理**: 同步过程使用事务，确保数据一致性

## 扩展开发

### 添加新的同步配置

1. 在 `data_sync_config` 表中添加配置
2. 确保业务表已添加同步字段（`sync_status`, `sync_time`, `sync_type`）
3. 在 `DataSyncService.getPrimaryKey()` 中添加主键映射
4. 确保目标表结构正确

### 自定义同步逻辑

如需自定义同步逻辑，可以：

1. 继承 `DataSyncService` 并重写相关方法
2. 在 `DataSyncConfig` 中添加自定义字段
3. 在 `syncBatch()` 方法中实现自定义转换逻辑

## 常见问题

### Q1: 增量同步遗漏数据怎么办？

**A**: 检查以下内容：
- `sync_field` 字段是否正确更新
- 上次同步时间是否正确
- 是否有数据的时间字段为NULL
- 建议执行一次全量同步修复

### Q2: 同步性能慢怎么办？

**A**: 优化建议：
- 增加 `batch_size`（注意内存占用）
- 添加必要的索引
- 在业务低峰期执行同步
- 考虑分表或分区

### Q3: 如何修复同步失败的数据？

**A**: 
- 查询 `data_sync_record` 表中 `sync_status='FAILED'` 的记录
- 分析错误原因
- 修复数据后重新执行同步任务

### Q4: 目标表数据可以手动修改吗？

**A**: 不建议手动修改，因为下次同步可能会覆盖。如需修改，建议：
- 修改源表数据，等待下次同步
- 或暂停自动同步，手动维护

## 相关文件

- 服务类: `src/main/java/com/childenglish/service/DataSyncService.java`
- 实体类: `src/main/java/com/childenglish/entity/DataSyncConfig.java`
- 控制器: `src/main/java/com/childenglish/controller/DataSyncController.java`
- 表结构: `src/main/resources/schema_sync.sql`
