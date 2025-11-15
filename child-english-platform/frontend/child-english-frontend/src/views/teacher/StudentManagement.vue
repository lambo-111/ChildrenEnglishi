<template>
  <div class="student-management">
    <!-- 页面头部 -->
    <div class="page-header">
      <button class="back-btn" @click="goBack">
        ← 返回
      </button>
      <h1>👨‍🎓 学生管理</h1>
    </div>

    <!-- 标签页 -->
    <div class="tabs">
      <button
        :class="['tab-btn', { active: activeTab === 'class' }]"
        @click="activeTab = 'class'"
      >
        📚 分班管理
      </button>
      <button
        :class="['tab-btn', { active: activeTab === 'info' }]"
        @click="activeTab = 'info'"
      >
        👥 学生信息管理
      </button>
    </div>

    <!-- 分班管理 -->
    <div v-if="activeTab === 'class'" class="tab-content">
      <div class="section-header">
        <h2>分班管理</h2>
        <button class="btn-primary" @click="showAddClassDialog = true">
          + 创建班级
        </button>
      </div>

      <div class="class-list">
        <div class="class-card" v-for="classItem in classes" :key="classItem.id">
          <div class="class-header">
            <h3>{{ classItem.name }}</h3>
            <span class="class-info">年龄: {{ classItem.ageRange }} | 学生数: {{ classItem.studentCount }}/{{ classItem.maxStudents }}</span>
          </div>
          <div class="class-actions">
            <button class="btn-secondary" @click="viewClassStudents(classItem)">查看学生</button>
            <button class="btn-secondary" @click="editClass(classItem)">编辑</button>
            <button class="btn-danger" @click="deleteClass(classItem)">删除</button>
          </div>
        </div>
        <div v-if="classes.length === 0" class="empty-state">
          <p>暂无班级，请创建班级</p>
        </div>
      </div>
    </div>

    <!-- 学生信息管理 -->
    <div v-if="activeTab === 'info'" class="tab-content">
      <div class="section-header">
        <h2>学生信息管理</h2>
        <div class="search-bar">
          <input
            v-model="searchKeyword"
            type="text"
            placeholder="搜索学生姓名、用户名..."
            class="search-input"
          />
          <select v-model="selectedClass" class="class-filter">
            <option value="">全部班级</option>
            <option v-for="classItem in classes" :key="classItem.id" :value="classItem.id">
              {{ classItem.name }}
            </option>
          </select>
        </div>
      </div>

      <div class="student-table">
        <table>
          <thead>
            <tr>
              <th>用户名</th>
              <th>昵称</th>
              <th>班级</th>
              <th>年龄</th>
              <th>学习进度</th>
              <th>操作</th>
            </tr>
          </thead>
          <tbody>
            <tr v-for="student in filteredStudents" :key="student.id">
              <td>{{ student.username }}</td>
              <td>{{ student.nickname || '-' }}</td>
              <td>{{ student.className || '未分班' }}</td>
              <td>{{ student.age || '-' }}</td>
              <td>
                <div class="progress-bar">
                  <div class="progress-fill" :style="{ width: student.progress + '%' }"></div>
                  <span class="progress-text">{{ student.progress }}%</span>
                </div>
              </td>
              <td>
                <button class="btn-link" @click="viewStudentDetail(student)">详情</button>
                <button class="btn-link" @click="editStudent(student)">编辑</button>
              </td>
            </tr>
          </tbody>
        </table>
        <div v-if="filteredStudents.length === 0" class="empty-state">
          <p>暂无学生数据</p>
        </div>
      </div>
    </div>
  </div>
</template>

<script>
export default {
  name: 'StudentManagement',
  data() {
    return {
      activeTab: 'class',
      classes: [
        { id: 1, name: '幼儿英语启蒙班', ageRange: '3-4岁', studentCount: 15, maxStudents: 20 },
        { id: 2, name: '少儿英语基础班', ageRange: '5-6岁', studentCount: 18, maxStudents: 25 },
        { id: 3, name: '少儿英语进阶班', ageRange: '7-8岁', studentCount: 12, maxStudents: 25 }
      ],
      students: [
        { id: 1, username: 'child001', nickname: '小明', className: '幼儿英语启蒙班', age: 4, progress: 65 },
        { id: 2, username: 'child002', nickname: '小红', className: '幼儿英语启蒙班', age: 3, progress: 80 },
        { id: 3, username: 'child003', nickname: '小刚', className: '少儿英语基础班', age: 6, progress: 45 }
      ],
      searchKeyword: '',
      selectedClass: '',
      showAddClassDialog: false
    };
  },
  computed: {
    filteredStudents() {
      let result = this.students;
      if (this.searchKeyword) {
        const keyword = this.searchKeyword.toLowerCase();
        result = result.filter(s => 
          s.username.toLowerCase().includes(keyword) ||
          (s.nickname && s.nickname.toLowerCase().includes(keyword))
        );
      }
      if (this.selectedClass) {
        const className = this.classes.find(c => c.id === this.selectedClass)?.name;
        result = result.filter(s => s.className === className);
      }
      return result;
    }
  },
  methods: {
    goBack() {
      this.$router.push('/');
    },
    viewClassStudents(classItem) {
      this.activeTab = 'info';
      this.selectedClass = classItem.id;
    },
    editClass(classItem) {
      alert(`编辑班级: ${classItem.name}`);
    },
    deleteClass(classItem) {
      if (confirm(`确定要删除班级 "${classItem.name}" 吗？`)) {
        alert('删除功能待实现');
      }
    },
    viewStudentDetail(student) {
      alert(`查看学生详情: ${student.nickname || student.username}`);
    },
    editStudent(student) {
      alert(`编辑学生: ${student.nickname || student.username}`);
    }
  }
};
</script>

<style scoped>
.student-management {
  min-height: 100vh;
  background: linear-gradient(135deg, #667eea 0%, #764ba2 100%);
  padding: 20px;
}

.page-header {
  display: flex;
  align-items: center;
  gap: 20px;
  margin-bottom: 30px;
  background: white;
  padding: 20px;
  border-radius: 12px;
  box-shadow: 0 4px 15px rgba(0, 0, 0, 0.1);
}

.back-btn {
  padding: 10px 20px;
  background: #3498db;
  color: white;
  border: none;
  border-radius: 8px;
  cursor: pointer;
  font-size: 16px;
  transition: all 0.3s;
}

.back-btn:hover {
  background: #2980b9;
  transform: translateX(-3px);
}

.page-header h1 {
  margin: 0;
  color: #2c3e50;
  font-size: 2em;
}

.tabs {
  display: flex;
  gap: 10px;
  margin-bottom: 20px;
  background: white;
  padding: 10px;
  border-radius: 12px;
  box-shadow: 0 4px 15px rgba(0, 0, 0, 0.1);
}

.tab-btn {
  flex: 1;
  padding: 15px 20px;
  background: #f8f9fa;
  border: 2px solid transparent;
  border-radius: 8px;
  cursor: pointer;
  font-size: 16px;
  font-weight: bold;
  color: #5d6d7e;
  transition: all 0.3s;
}

.tab-btn:hover {
  background: #e9ecef;
}

.tab-btn.active {
  background: #667eea;
  color: white;
  border-color: #667eea;
}

.tab-content {
  background: white;
  padding: 30px;
  border-radius: 12px;
  box-shadow: 0 4px 15px rgba(0, 0, 0, 0.1);
  min-height: 500px;
}

.section-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
  margin-bottom: 25px;
  flex-wrap: wrap;
  gap: 15px;
}

.section-header h2 {
  margin: 0;
  color: #2c3e50;
}

.search-bar {
  display: flex;
  gap: 10px;
}

.search-input {
  padding: 10px 15px;
  border: 2px solid #e0e0e0;
  border-radius: 8px;
  font-size: 14px;
  min-width: 250px;
}

.class-filter {
  padding: 10px 15px;
  border: 2px solid #e0e0e0;
  border-radius: 8px;
  font-size: 14px;
}

.btn-primary {
  padding: 12px 24px;
  background: #3498db;
  color: white;
  border: none;
  border-radius: 8px;
  cursor: pointer;
  font-size: 16px;
  font-weight: bold;
  transition: all 0.3s;
}

.btn-primary:hover {
  background: #2980b9;
  transform: translateY(-2px);
  box-shadow: 0 4px 12px rgba(52, 152, 219, 0.4);
}

.class-list {
  display: grid;
  grid-template-columns: repeat(auto-fill, minmax(300px, 1fr));
  gap: 20px;
}

.class-card {
  border: 2px solid #e0e0e0;
  border-radius: 12px;
  padding: 20px;
  transition: all 0.3s;
}

.class-card:hover {
  border-color: #667eea;
  box-shadow: 0 4px 15px rgba(102, 126, 234, 0.2);
}

.class-header {
  margin-bottom: 15px;
}

.class-header h3 {
  margin: 0 0 10px 0;
  color: #2c3e50;
}

.class-info {
  color: #7f8c8d;
  font-size: 14px;
}

.class-actions {
  display: flex;
  gap: 10px;
  flex-wrap: wrap;
}

.btn-secondary {
  padding: 8px 16px;
  background: #95a5a6;
  color: white;
  border: none;
  border-radius: 6px;
  cursor: pointer;
  font-size: 14px;
  transition: all 0.3s;
}

.btn-secondary:hover {
  background: #7f8c8d;
}

.btn-danger {
  padding: 8px 16px;
  background: #e74c3c;
  color: white;
  border: none;
  border-radius: 6px;
  cursor: pointer;
  font-size: 14px;
  transition: all 0.3s;
}

.btn-danger:hover {
  background: #c0392b;
}

.student-table {
  overflow-x: auto;
}

table {
  width: 100%;
  border-collapse: collapse;
}

thead {
  background: #f8f9fa;
}

th, td {
  padding: 15px;
  text-align: left;
  border-bottom: 1px solid #e0e0e0;
}

th {
  font-weight: bold;
  color: #2c3e50;
}

.progress-bar {
  position: relative;
  width: 100px;
  height: 20px;
  background: #ecf0f1;
  border-radius: 10px;
  overflow: hidden;
}

.progress-fill {
  position: absolute;
  top: 0;
  left: 0;
  height: 100%;
  background: linear-gradient(90deg, #3498db, #2ecc71);
  transition: width 0.3s;
}

.progress-text {
  position: absolute;
  top: 50%;
  left: 50%;
  transform: translate(-50%, -50%);
  font-size: 12px;
  font-weight: bold;
  color: #2c3e50;
  z-index: 1;
}

.btn-link {
  background: none;
  border: none;
  color: #3498db;
  cursor: pointer;
  padding: 5px 10px;
  margin: 0 5px;
  text-decoration: underline;
}

.btn-link:hover {
  color: #2980b9;
}

.empty-state {
  text-align: center;
  padding: 60px 20px;
  color: #7f8c8d;
}

.empty-state p {
  font-size: 18px;
}
</style>

