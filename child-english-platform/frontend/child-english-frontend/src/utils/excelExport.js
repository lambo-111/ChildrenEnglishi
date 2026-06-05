/**
 * Excel 导出工具类
 * 使用 xlsx 库实现 Excel 文件的导出功能
 */

import * as XLSX from 'xlsx';

/**
 * 导出数据到 Excel 文件
 * @param {Array} data - 要导出的数据数组，每个元素是一个对象
 * @param {string} filename - 文件名（不包含扩展名）
 * @param {string} sheetName - 工作表名称，默认为 'Sheet1'
 * @param {Object} options - 可选配置
 * @param {Array} options.headers - 自定义表头，格式：[{key: 'id', label: 'ID'}, {key: 'name', label: '姓名'}]
 * @param {Array} options.columns - 要导出的列，如果不指定则导出所有列
 * @example
 * // 基本用法
 * exportToExcel([
 *   { id: 1, name: '张三', age: 20 },
 *   { id: 2, name: '李四', age: 25 }
 * ], '用户列表');
 * 
 * // 自定义表头
 * exportToExcel(data, '用户列表', '用户数据', {
 *   headers: [
 *     { key: 'id', label: '编号' },
 *     { key: 'name', label: '姓名' },
 *     { key: 'age', label: '年龄' }
 *   ]
 * });
 */
export function exportToExcel(data, filename = 'export', sheetName = 'Sheet1', options = {}) {
  if (!data || !Array.isArray(data) || data.length === 0) {
    console.warn('导出数据为空');
    return;
  }

  try {
    let exportData = [];

    // 如果有自定义表头，使用自定义表头
    if (options.headers && options.headers.length > 0) {
      // 使用自定义表头
      const headerRow = options.headers.map(h => h.label);
      exportData.push(headerRow);

      // 处理数据行
      data.forEach(item => {
        const row = options.headers.map(header => {
          const value = item[header.key];
          // 处理嵌套对象，支持 'user.name' 这样的路径
          if (header.key.includes('.')) {
            const keys = header.key.split('.');
            let result = item;
            for (const key of keys) {
              result = result?.[key];
            }
            return result ?? '';
          }
          return value ?? '';
        });
        exportData.push(row);
      });
    } else {
      // 自动生成表头（使用第一个对象的键）
      const firstItem = data[0];
      const keys = options.columns || Object.keys(firstItem);
      const headerRow = keys.map(key => {
        // 将驼峰命名转换为中文（简单处理）
        return formatHeaderName(key);
      });
      exportData.push(headerRow);

      // 处理数据行
      data.forEach(item => {
        const row = keys.map(key => {
          const value = item[key];
          // 处理对象和数组
          if (value === null || value === undefined) {
            return '';
          }
          if (typeof value === 'object') {
            return JSON.stringify(value);
          }
          return value;
        });
        exportData.push(row);
      });
    }

    // 创建工作簿
    const wb = XLSX.utils.book_new();
    
    // 创建工作表
    const ws = XLSX.utils.aoa_to_sheet(exportData);

    // 设置列宽（自动调整）
    const colWidths = exportData[0].map((_, colIndex) => {
      const maxLength = Math.max(
        ...exportData.map(row => {
          const cellValue = row[colIndex];
          return cellValue ? String(cellValue).length : 10;
        })
      );
      return { wch: Math.min(Math.max(maxLength, 10), 50) };
    });
    ws['!cols'] = colWidths;

    // 添加工作表到工作簿
    XLSX.utils.book_append_sheet(wb, ws, sheetName);

    // 导出文件
    const fileName = `${filename}_${new Date().toISOString().split('T')[0]}.xlsx`;
    XLSX.writeFile(wb, fileName);

    console.log(`Excel 文件已导出: ${fileName}`);
  } catch (error) {
    console.error('导出 Excel 失败:', error);
    throw new Error('导出 Excel 失败: ' + error.message);
  }
}

/**
 * 格式化表头名称（将驼峰命名转换为中文）
 * @param {string} key - 键名
 * @returns {string} 格式化后的名称
 */
function formatHeaderName(key) {
  // 常见字段的中文映射
  const nameMap = {
    id: 'ID',
    name: '姓名',
    username: '用户名',
    email: '邮箱',
    phone: '电话',
    age: '年龄',
    gender: '性别',
    createTime: '创建时间',
    updateTime: '更新时间',
    status: '状态',
    role: '角色',
    description: '描述',
    title: '标题',
    content: '内容',
    amount: '金额',
    price: '价格',
    count: '数量',
    total: '总计',
    date: '日期',
    time: '时间',
    type: '类型',
    category: '分类',
    level: '等级',
    score: '分数',
    progress: '进度'
  };

  if (nameMap[key]) {
    return nameMap[key];
  }

  // 将驼峰命名转换为中文（简单处理）
  return key
    .replace(/([A-Z])/g, ' $1')
    .replace(/^./, str => str.toUpperCase())
    .trim();
}

/**
 * 导出多个工作表到同一个 Excel 文件
 * @param {Object} sheets - 工作表对象，格式：{ 'Sheet1': data1, 'Sheet2': data2 }
 * @param {string} filename - 文件名
 * @example
 * exportMultipleSheets({
 *   '用户列表': userData,
 *   '订单列表': orderData
 * }, '综合报表');
 */
export function exportMultipleSheets(sheets, filename = 'export') {
  try {
    const wb = XLSX.utils.book_new();

    Object.keys(sheets).forEach(sheetName => {
      const data = sheets[sheetName];
      if (!data || !Array.isArray(data) || data.length === 0) {
        console.warn(`工作表 "${sheetName}" 数据为空，跳过`);
        return;
      }

      // 生成表头
      const firstItem = data[0];
      const keys = Object.keys(firstItem);
      const headerRow = keys.map(key => formatHeaderName(key));
      const exportData = [headerRow];

      // 处理数据行
      data.forEach(item => {
        const row = keys.map(key => {
          const value = item[key];
          if (value === null || value === undefined) {
            return '';
          }
          if (typeof value === 'object') {
            return JSON.stringify(value);
          }
          return value;
        });
        exportData.push(row);
      });

      // 创建工作表
      const ws = XLSX.utils.aoa_to_sheet(exportData);

      // 设置列宽
      const colWidths = exportData[0].map((_, colIndex) => {
        const maxLength = Math.max(
          ...exportData.map(row => {
            const cellValue = row[colIndex];
            return cellValue ? String(cellValue).length : 10;
          })
        );
        return { wch: Math.min(Math.max(maxLength, 10), 50) };
      });
      ws['!cols'] = colWidths;

      // 添加工作表
      XLSX.utils.book_append_sheet(wb, ws, sheetName);
    });

    // 导出文件
    const fileName = `${filename}_${new Date().toISOString().split('T')[0]}.xlsx`;
    XLSX.writeFile(wb, fileName);

    console.log(`Excel 文件已导出: ${fileName}`);
  } catch (error) {
    console.error('导出 Excel 失败:', error);
    throw new Error('导出 Excel 失败: ' + error.message);
  }
}

/**
 * 从 Excel 文件读取数据（导入功能）
 * @param {File} file - 文件对象
 * @param {Object} options - 可选配置
 * @param {number} options.sheetIndex - 工作表索引，默认为 0
 * @param {string} options.sheetName - 工作表名称
 * @returns {Promise<Array>} 解析后的数据数组
 * @example
 * const fileInput = document.querySelector('input[type="file"]');
 * fileInput.addEventListener('change', async (e) => {
 *   const file = e.target.files[0];
 *   const data = await importFromExcel(file);
 *   console.log(data);
 * });
 */
export function importFromExcel(file, options = {}) {
  return new Promise((resolve, reject) => {
    if (!file) {
      reject(new Error('文件不能为空'));
      return;
    }

    const reader = new FileReader();
    reader.onload = (e) => {
      try {
        const data = new Uint8Array(e.target.result);
        const workbook = XLSX.read(data, { type: 'array' });

        // 获取工作表
        let worksheet;
        if (options.sheetName) {
          worksheet = workbook.Sheets[options.sheetName];
        } else {
          const sheetIndex = options.sheetIndex || 0;
          const sheetNames = workbook.SheetNames;
          worksheet = workbook.Sheets[sheetNames[sheetIndex]];
        }

        if (!worksheet) {
          reject(new Error('工作表不存在'));
          return;
        }

        // 转换为 JSON
        const jsonData = XLSX.utils.sheet_to_json(worksheet, {
          defval: '', // 空单元格的默认值
          raw: false // 返回格式化的值
        });

        resolve(jsonData);
      } catch (error) {
        reject(new Error('读取 Excel 文件失败: ' + error.message));
      }
    };

    reader.onerror = () => {
      reject(new Error('读取文件失败'));
    };

    reader.readAsArrayBuffer(file);
  });
}












