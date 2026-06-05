/**
 * Excel 导出功能使用示例
 * 
 * 使用前请确保已安装 xlsx 库：
 * npm install xlsx
 * 
 * 如果遇到权限问题，可以尝试：
 * 1. 以管理员身份运行终端
 * 2. 或者使用 yarn: yarn add xlsx
 * 3. 或者使用国内镜像: npm install xlsx --registry=https://registry.npmmirror.com
 */

import { exportToExcel, exportMultipleSheets, importFromExcel } from './excelExport';

// ========== 示例 1: 基本导出 ==========
export function example1_BasicExport() {
  const data = [
    { id: 1, name: '张三', age: 20, email: 'zhangsan@example.com' },
    { id: 2, name: '李四', age: 25, email: 'lisi@example.com' },
    { id: 3, name: '王五', age: 30, email: 'wangwu@example.com' }
  ];

  exportToExcel(data, '用户列表');
}

// ========== 示例 2: 自定义表头 ==========
export function example2_CustomHeaders() {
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
}

// ========== 示例 3: 导出多个工作表 ==========
export function example3_MultipleSheets() {
  const userData = [
    { id: 1, name: '张三', role: '管理员' },
    { id: 2, name: '李四', role: '用户' }
  ];

  const orderData = [
    { id: 1, userId: 1, amount: 100, date: '2024-01-01' },
    { id: 2, userId: 2, amount: 200, date: '2024-01-02' }
  ];

  exportMultipleSheets({
    '用户列表': userData,
    '订单列表': orderData
  }, '综合报表');
}

// ========== 示例 4: 在 Vue 组件中使用 ==========
/*
<template>
  <div>
    <button @click="exportUsers">导出用户列表</button>
    <button @click="exportOrders">导出订单列表</button>
    <input type="file" @change="handleFileImport" accept=".xlsx,.xls" />
  </div>
</template>

<script>
import { exportToExcel, importFromExcel } from '@/utils/excelExport';

export default {
  data() {
    return {
      users: [
        { id: 1, name: '张三', age: 20 },
        { id: 2, name: '李四', age: 25 }
      ]
    };
  },
  methods: {
    exportUsers() {
      exportToExcel(this.users, '用户列表', '用户数据', {
        headers: [
          { key: 'id', label: '编号' },
          { key: 'name', label: '姓名' },
          { key: 'age', label: '年龄' }
        ]
      });
    },
    
    async handleFileImport(event) {
      const file = event.target.files[0];
      if (!file) return;
      
      try {
        const data = await importFromExcel(file);
        console.log('导入的数据:', data);
        // 处理导入的数据
        this.users = data;
      } catch (error) {
        console.error('导入失败:', error);
        alert('导入失败: ' + error.message);
      }
    }
  }
};
</script>
*/

// ========== 示例 5: 导出学习进度数据 ==========
export function example5_LearningProgress() {
  const progressData = [
    {
      studentName: '小明',
      module: '磨耳朵听力',
      completed: 15,
      total: 20,
      progress: 75,
      studyTime: '2.5小时'
    },
    {
      studentName: '小红',
      module: '绘本阅读',
      completed: 12,
      total: 15,
      progress: 80,
      studyTime: '3小时'
    }
  ];

  exportToExcel(progressData, '学习进度报告', '进度数据', {
    headers: [
      { key: 'studentName', label: '学生姓名' },
      { key: 'module', label: '学习模块' },
      { key: 'completed', label: '已完成' },
      { key: 'total', label: '总数' },
      { key: 'progress', label: '进度(%)' },
      { key: 'studyTime', label: '学习时长' }
    ]
  });
}

// ========== 示例 6: 导出带格式的数据 ==========
export function example6_FormattedData() {
  const data = [
    {
      date: '2024-01-15',
      studentName: '小明',
      module: '磨耳朵听力',
      content: '基础单词学习',
      duration: 30,
      stars: 5,
      score: 95
    },
    {
      date: '2024-01-16',
      studentName: '小红',
      module: '绘本阅读',
      content: '绘本故事',
      duration: 45,
      stars: 3,
      score: 88
    }
  ];

  exportToExcel(data, '学习记录', '详细记录', {
    headers: [
      { key: 'date', label: '日期' },
      { key: 'studentName', label: '学生姓名' },
      { key: 'module', label: '模块' },
      { key: 'content', label: '学习内容' },
      { key: 'duration', label: '时长(分钟)' },
      { key: 'stars', label: '获得星星' },
      { key: 'score', label: '得分' }
    ]
  });
}












