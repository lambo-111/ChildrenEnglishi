# Excel 导出功能使用说明

## 📦 安装 xlsx 库

由于遇到权限问题，请按照以下方式之一安装：

### 方法 1: 以管理员身份运行（推荐）

1. 右键点击 PowerShell 或命令提示符
2. 选择"以管理员身份运行"
3. 切换到项目目录：
   ```bash
   cd "C:\Users\阮绿莎\Desktop\talkaboutyourmood\talk-about-your-mood\child-english-platform\frontend\child-english-frontend"
   ```
4. 运行安装命令：
   ```bash
   npm install xlsx
   ```

### 方法 2: 使用国内镜像源

```bash
npm install xlsx --registry=https://registry.npmmirror.com
```

### 方法 3: 使用 yarn（如果已安装）

```bash
yarn add xlsx
```

### 方法 4: 使用本地缓存目录

如果上述方法都不行，可以尝试配置 npm 使用用户目录作为缓存：

```bash
npm config set cache "C:\Users\阮绿莎\AppData\Roaming\npm-cache" --global
npm install xlsx
```

## 📚 使用方法

### 基本导出

```javascript
import { exportToExcel } from '@/utils/excelExport';

// 准备数据
const data = [
  { id: 1, name: '张三', age: 20, email: 'zhangsan@example.com' },
  { id: 2, name: '李四', age: 25, email: 'lisi@example.com' }
];

// 导出
exportToExcel(data, '用户列表');
```

### 自定义表头

```javascript
import { exportToExcel } from '@/utils/excelExport';

const data = [
  { id: 1, name: '张三', age: 20 },
  { id: 2, name: '李四', age: 25 }
];

exportToExcel(data, '用户列表', '用户数据', {
  headers: [
    { key: 'id', label: '编号' },
    { key: 'name', label: '姓名' },
    { key: 'age', label: '年龄' }
  ]
});
```

### 导出多个工作表

```javascript
import { exportMultipleSheets } from '@/utils/excelExport';

const userData = [
  { id: 1, name: '张三', role: '管理员' },
  { id: 2, name: '李四', role: '用户' }
];

const orderData = [
  { id: 1, userId: 1, amount: 100 },
  { id: 2, userId: 2, amount: 200 }
];

exportMultipleSheets({
  '用户列表': userData,
  '订单列表': orderData
}, '综合报表');
```

### 在 Vue 组件中使用

```vue
<template>
  <div>
    <button @click="exportData">导出数据</button>
  </div>
</template>

<script>
import { exportToExcel } from '@/utils/excelExport';

export default {
  data() {
    return {
      tableData: [
        { id: 1, name: '张三', age: 20 },
        { id: 2, name: '李四', age: 25 }
      ]
    };
  },
  methods: {
    exportData() {
      exportToExcel(this.tableData, '数据导出', '数据表', {
        headers: [
          { key: 'id', label: '编号' },
          { key: 'name', label: '姓名' },
          { key: 'age', label: '年龄' }
        ]
      });
    }
  }
};
</script>
```

### Excel 导入功能

```vue
<template>
  <div>
    <input type="file" @change="handleFileImport" accept=".xlsx,.xls" />
  </div>
</template>

<script>
import { importFromExcel } from '@/utils/excelExport';

export default {
  methods: {
    async handleFileImport(event) {
      const file = event.target.files[0];
      if (!file) return;
      
      try {
        const data = await importFromExcel(file);
        console.log('导入的数据:', data);
        // 处理导入的数据
        this.tableData = data;
      } catch (error) {
        console.error('导入失败:', error);
        alert('导入失败: ' + error.message);
      }
    }
  }
};
</script>
```

## 🎯 功能特性

- ✅ 支持基本数据导出
- ✅ 支持自定义表头
- ✅ 支持多工作表导出
- ✅ 自动调整列宽
- ✅ 支持 Excel 文件导入
- ✅ 自动处理日期格式
- ✅ 支持嵌套对象和数组

## 📝 API 文档

### exportToExcel(data, filename, sheetName, options)

导出数据到 Excel 文件

**参数：**
- `data` (Array): 要导出的数据数组
- `filename` (String): 文件名（不包含扩展名），默认 'export'
- `sheetName` (String): 工作表名称，默认 'Sheet1'
- `options` (Object): 可选配置
  - `headers` (Array): 自定义表头，格式：`[{key: 'id', label: 'ID'}]`
  - `columns` (Array): 要导出的列，如果不指定则导出所有列

### exportMultipleSheets(sheets, filename)

导出多个工作表到同一个 Excel 文件

**参数：**
- `sheets` (Object): 工作表对象，格式：`{ 'Sheet1': data1, 'Sheet2': data2 }`
- `filename` (String): 文件名

### importFromExcel(file, options)

从 Excel 文件读取数据

**参数：**
- `file` (File): 文件对象
- `options` (Object): 可选配置
  - `sheetIndex` (Number): 工作表索引，默认为 0
  - `sheetName` (String): 工作表名称

**返回：** Promise<Array>

## ⚠️ 注意事项

1. 确保已安装 xlsx 库：`npm install xlsx`
2. 如果遇到权限问题，请以管理员身份运行终端
3. 导出的文件名会自动添加日期后缀
4. 大文件导出可能需要一些时间，请耐心等待

## 🔗 相关文件

- 工具函数：`src/utils/excelExport.js`
- 使用示例：`src/utils/excelExport.example.js`
- 已有使用示例：`src/views/parent/ChildProgress.vue` (第569行开始)












