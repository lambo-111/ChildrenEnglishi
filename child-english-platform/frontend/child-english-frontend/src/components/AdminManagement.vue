<template>
  <div class="admin-management">
    <div class="admin-header">
      <h2>🔐 系统权限管理</h2>
      <p>RBAC权限管理系统 - 基于角色的访问控制</p>
    </div>

    <div class="admin-tabs">
      <button
        v-for="tab in tabs"
        :key="tab.id"
        :class="['tab-btn', { active: activeTab === tab.id }]"
        @click="activeTab = tab.id"
      >
        {{ tab.name }}
      </button>
    </div>

    <!-- 用户管理 -->
    <div v-if="activeTab === 'users'" class="tab-content">
      <div class="section-header">
        <h3>👥 用户管理</h3>
        <button class="btn-primary" @click="showUserDialog = true">
          + 添加用户
        </button>
      </div>

      <div class="user-grid">
        <div v-for="user in users" :key="user.id" class="user-card">
          <div class="user-avatar">
            {{ user.nickname.charAt(0) }}
          </div>
          <div class="user-info">
            <h4>{{ user.nickname }}</h4>
            <p class="username">@{{ user.username }}</p>
            <div class="user-meta">
              <span class="role-badge" :class="user.role">
                {{ getRoleName(user.role) }}
              </span>
              <span class="status" :class="user.status === '0' ? 'active' : 'inactive'">
                {{ user.status === '0' ? '正常' : '禁用' }}
              </span>
            </div>
          </div>
          <div class="user-actions">
            <button class="btn-sm" @click="editUser(user)">编辑</button>
            <button class="btn-sm btn-danger" @click="deleteUser(user)">删除</button>
          </div>
        </div>
      </div>
    </div>

    <!-- 角色权限管理 -->
    <div v-if="activeTab === 'roles'" class="tab-content">
      <div class="section-header">
        <h3>🎭 角色权限管理</h3>
        <div class="connection-test">
          <button class="btn-test" @click="testConnection">测试连接</button>
          <span class="test-result" v-if="testResult">{{ testResult }}</span>
        </div>
      </div>

      <div class="roles-container">
        <div class="role-sidebar">
          <div
            v-for="role in roles"
            :key="role.id"
            :class="['role-item', { active: selectedRole?.id === role.id }]"
            @click="selectRole(role)"
          >
            <div class="role-icon">🎯</div>
            <div class="role-details">
              <h4>{{ role.name }}</h4>
              <p>{{ role.description }}</p>
              <div class="permission-count">
                已选 {{ getSelectedPermissionCount(role.id) }} 个权限
              </div>
            </div>
          </div>
        </div>

        <div class="permission-panel" v-if="selectedRole">
          <div class="panel-header">
            <h3>{{ selectedRole.name }} - 权限配置</h3>
            <div class="panel-actions">
              <button class="btn-secondary" @click="selectAllPermissions">
                全选
              </button>
              <button class="btn-secondary" @click="clearAllPermissions">
                清空
              </button>
              <button class="btn-primary" @click="saveRolePermissions" :disabled="saving">
                {{ saving ? '保存中...' : '保存权限' }}
              </button>
            </div>
          </div>

          <div class="debug-info" v-if="showDebug">
            <h4>调试信息:</h4>
            <p>角色ID: {{ selectedRole.id }}</p>
            <p>选中权限: {{ selectedPermissions }}</p>
            <p>权限数量: {{ selectedPermissions.length }}</p>
          </div>

          <div class="save-status" v-if="saveStatus" :class="saveStatusClass">
            {{ saveStatus }}
          </div>

          <div class="permission-categories">
            <div v-for="category in permissionCategories" :key="category" class="category">
              <div class="category-header">
                <h4>{{ category }}</h4>
                <label class="category-select-all">
                  <input
                    type="checkbox"
                    :checked="isCategoryAllSelected(category)"
                    @change="toggleCategoryPermissions(category, $event.target.checked)"
                  >
                  <span class="checkmark"></span>
                  全选
                </label>
              </div>
              <div class="permission-list">
                <label
                  v-for="perm in getPermissionsByCategory(category)"
                  :key="perm.code"
                  class="permission-item"
                  :class="{ disabled: isPermissionDisabled(perm.code) }"
                >
                  <input
                    type="checkbox"
                    :value="perm.code"
                    v-model="selectedPermissions"
                    class="perm-checkbox"
                    :disabled="isPermissionDisabled(perm.code)"
                    @change="handlePermissionChange(perm.code, $event.target.checked)"
                  >
                  <span class="checkmark"></span>
                  <span class="perm-name">{{ perm.name }}</span>
                  <span class="perm-code">{{ perm.code }}</span>
                  <span v-if="isPermissionDisabled(perm.code)" class="perm-disabled-tip">
                    (管理员专属)
                  </span>
                </label>
              </div>
            </div>
          </div>
        </div>

        <div v-else class="no-role-selected">
          <div class="empty-state">
            <div class="empty-icon">🎯</div>
            <h3>请选择一个角色</h3>
            <p>选择左侧角色开始配置权限</p>
          </div>
        </div>
      </div>
    </div>

    <!-- 用户角色分配 -->
    <div v-if="activeTab === 'assign'" class="tab-content">
      <div class="section-header">
        <h3>🔗 用户角色分配</h3>
      </div>

      <div class="assignment-grid">
        <div class="user-list">
          <h4>用户列表</h4>
          <div
            v-for="user in users"
            :key="user.id"
            :class="['assignment-user', { active: selectedAssignUser?.id === user.id }]"
            @click="selectAssignUser(user)"
          >
            {{ user.nickname }}
            <span class="current-role">({{ getRoleName(user.role) }})</span>
          </div>
        </div>

        <div class="role-assignment" v-if="selectedAssignUser">
          <h4>为 {{ selectedAssignUser.nickname }} 分配角色</h4>
          <div class="role-options">
            <label
              v-for="role in roles"
              :key="role.id"
              class="role-option"
            >
              <input
                type="radio"
                :value="role.key"
                v-model="selectedUserRole"
                name="userRole"
              >
              <span class="radio-checkmark"></span>
              <div class="role-info">
                <strong>{{ role.name }}</strong>
                <p>{{ role.description }}</p>
              </div>
            </label>
          </div>
          <button class="btn-primary" @click="saveUserRole">
            保存角色分配
          </button>
        </div>

        <div v-else class="no-user-selected">
          <div class="empty-state">
            <div class="empty-icon">👤</div>
            <h3>请选择一个用户</h3>
            <p>选择左侧用户开始分配角色</p>
          </div>
        </div>
      </div>
    </div>

    <!-- 成功提示 -->
    <div v-if="showSuccessMessage" class="success-message" :class="messageType">
      <div class="success-content">
        <span class="success-icon">{{ messageIcon }}</span>
        <span>{{ successMessage }}</span>
        <button class="close-success" @click="showSuccessMessage = false">×</button>
      </div>
    </div>
  </div>
</template>

<script>
import { childEnglishApi } from '@/api/childEnglishApi';

export default {
  name: 'AdminManagement',
  data() {
    return {
      activeTab: 'roles',
      tabs: [
        { id: 'users', name: '用户管理' },
        { id: 'roles', name: '角色权限' },
        { id: 'assign', name: '角色分配' }
      ],
      users: [],
      roles: [],
      permissions: [],
      selectedRole: null,
      selectedPermissions: [],
      selectedAssignUser: null,
      selectedUserRole: '',
      showUserDialog: false,
      saving: false,
      saveStatus: '',
      showSuccessMessage: false,
      successMessage: '',
      messageType: 'success',
      testResult: '',
      rolePermissions: {},
      showDebug: true
    };
  },
  computed: {
    permissionCategories() {
      const categories = new Set();
      this.permissions.forEach(perm => {
        categories.add(perm.category);
      });
      return Array.from(categories);
    },
    saveStatusClass() {
      return this.saveStatus.includes('成功') ? 'success' : 'error';
    },
    messageIcon() {
      return this.messageType === 'success' ? '✅' : '❌';
    }
  },
  async mounted() {
    await this.loadAdminData();
  },
  methods: {
    async loadAdminData() {
      try {
        console.log('开始加载管理数据...');
        const response = await childEnglishApi.getAdminData();
        console.log('管理数据响应:', response);

        if (response.code === 200) {
          this.users = response.data.users || [];
          this.roles = response.data.roles || [];
          this.permissions = response.data.permissions || [];
          this.rolePermissions = response.data.rolePermissions || {};

          console.log('加载的管理数据:', {
            users: this.users,
            roles: this.roles,
            permissions: this.permissions,
            rolePermissions: this.rolePermissions
          });
        } else {
          console.error('获取管理数据失败:', response.message);
          this.loadMockData();
        }
      } catch (error) {
        console.error('加载管理数据失败:', error);
        this.loadMockData();
      }
    },

    loadMockData() {
      this.users = [
        { id: 1, username: 'admin', nickname: '管理员', role: 'admin', status: '0' },
        { id: 2, username: 'parent_zhang', nickname: '张爸爸', role: 'parent', status: '0' },
        { id: 3, username: 'child_xiaoming', nickname: '小明', role: 'child', status: '0' },
        { id: 4, username: 'teacher_li', nickname: '李老师', role: 'teacher', status: '0' }
      ];

      this.roles = [
        { id: 1, name: '超级管理员', key: 'admin', description: '拥有所有权限' },
        { id: 2, name: '家长', key: 'parent', description: '查看孩子学习进度' },
        { id: 3, name: '幼儿', key: 'child', description: '学习功能权限' },
        { id: 4, name: '教师', key: 'teacher', description: '教学管理权限' }
      ];

      this.permissions = [
        { code: 'system:user:view', name: '查看用户', category: '系统管理' },
        { code: 'system:user:edit', name: '编辑用户', category: '系统管理' },
        { code: 'system:user:delete', name: '删除用户', category: '系统管理' },
        { code: 'system:role:view', name: '查看角色', category: '系统管理' },
        { code: 'system:role:edit', name: '编辑角色', category: '系统管理' },
        { code: 'system:role:delete', name: '删除角色', category: '系统管理' },
        { code: 'system:permission:view', name: '查看权限', category: '系统管理' },
        { code: 'system:permission:edit', name: '编辑权限', category: '系统管理' },
        { code: 'learning:listening:view', name: '听力学习', category: '学习功能' },
        { code: 'learning:reading:view', name: '绘本阅读', category: '学习功能' },
        { code: 'learning:game:view', name: '游戏学习', category: '学习功能' },
        { code: 'parent:child:view', name: '查看孩子', category: '家长功能' },
        { code: 'parent:progress:view', name: '查看进度', category: '家长功能' },
        { code: 'parent:plan:edit', name: '编辑计划', category: '家长功能' },
        { code: 'teaching:class:view', name: '查看班级', category: '教师功能' },
        { code: 'teaching:content:edit', name: '编辑内容', category: '教师功能' },
        { code: 'teaching:report:view', name: '查看报告', category: '教师功能' }
      ];

      // 模拟角色权限数据
      this.rolePermissions = {
        1: ['system:user:view', 'system:user:edit', 'system:user:delete', 'system:role:view', 'system:role:edit', 'system:role:delete', 'system:permission:view', 'system:permission:edit'],
        2: ['parent:child:view', 'parent:progress:view', 'parent:plan:edit'],
        3: ['learning:listening:view', 'learning:reading:view', 'learning:game:view'],
        4: ['teaching:class:view', 'teaching:content:edit', 'teaching:report:view']
      };
    },

    getRoleName(roleKey) {
      const roleMap = {
        'admin': '管理员',
        'parent': '家长',
        'child': '幼儿',
        'teacher': '教师'
      };
      return roleMap[roleKey] || roleKey;
    },

    async selectRole(role) {
      console.log('选择角色:', role);
      this.selectedRole = role;
      this.saveStatus = '';

      try {
        // 从服务器获取该角色的权限
        const response = await childEnglishApi.getRolePermissions(role.id);
        console.log('获取角色权限响应:', response);

        if (response.code === 200) {
          this.selectedPermissions = response.data.permissions || [];
          console.log(`设置选中权限:`, this.selectedPermissions);
        } else {
          // 如果获取失败，使用本地数据
          this.selectedPermissions = this.rolePermissions[role.id] || [];
          console.log(`使用本地权限:`, this.selectedPermissions);
        }
      } catch (error) {
        console.error('获取角色权限失败:', error);
        // 使用本地数据作为后备
        this.selectedPermissions = this.rolePermissions[role.id] || [];
        console.log(`使用后备权限:`, this.selectedPermissions);
      }

      console.log(`最终选中角色: ${role.name}, 权限:`, this.selectedPermissions);
    },

    getPermissionsByCategory(category) {
      return this.permissions.filter(perm => perm.category === category);
    },

    selectAssignUser(user) {
      this.selectedAssignUser = user;
      this.selectedUserRole = user.role;
    },

    async saveRolePermissions() {
      if (!this.selectedRole) {
        this.showSuccess('请先选择角色', 'error');
        return;
      }

      this.saving = true;
      this.saveStatus = '保存中...';

      try {
        const requestData = {
          roleId: this.selectedRole.id,
          permissions: this.selectedPermissions
        };

        console.log('开始保存权限请求:', JSON.stringify(requestData, null, 2));

        const response = await childEnglishApi.updateRolePermissions(requestData);
        console.log('保存权限响应:', response);

        if (response.code === 200) {
          this.saveStatus = '保存成功！';
          this.showSuccess('权限更新成功！');

          // 更新本地存储的权限
          this.rolePermissions[this.selectedRole.id] = [...this.selectedPermissions];
          console.log(`角色 ${this.selectedRole.name} 权限已更新:`, this.selectedPermissions);
        } else {
          this.saveStatus = '保存失败: ' + (response.message || '未知错误');
          this.showSuccess('权限更新失败: ' + (response.message || '未知错误'), 'error');
        }
      } catch (error) {
        console.error('保存权限失败:', error);
        this.saveStatus = '保存失败';

        // 更详细的错误信息
        let errorMessage = '权限更新失败: ';
        if (error.message) {
          errorMessage += error.message;
        } else if (error.response) {
          errorMessage += `HTTP ${error.response.status}: ${error.response.data?.message || '服务器错误'}`;
        } else if (error.request) {
          errorMessage += '网络错误，请检查后端服务是否启动';
        } else {
          errorMessage += '未知错误';
        }

        this.showSuccess(errorMessage, 'error');
      } finally {
        this.saving = false;
        // 5秒后清除状态
        setTimeout(() => {
          this.saveStatus = '';
        }, 5000);
      }
    },

    async saveUserRole() {
      if (!this.selectedAssignUser) return;

      try {
        const targetRole = this.roles.find(r => r.key === this.selectedUserRole);
        if (!targetRole) {
          this.showSuccess('请选择有效的角色', 'error');
          return;
        }

        const response = await childEnglishApi.updateUserRole({
          userId: this.selectedAssignUser.id,
          roleId: targetRole.id
        });

        if (response.code === 200) {
          this.showSuccess('角色分配成功！');
          // 更新本地数据
          this.selectedAssignUser.role = this.selectedUserRole;
        } else {
          this.showSuccess('角色分配失败: ' + response.message, 'error');
        }
      } catch (error) {
        console.error('角色分配失败:', error);
        this.showSuccess('角色分配失败: ' + error.message, 'error');
      }
    },

    editUser(user) {
      alert(`编辑用户: ${user.nickname}`);
    },

    deleteUser(user) {
      if (confirm(`确定要删除用户 ${user.nickname} 吗？`)) {
        alert(`用户 ${user.nickname} 已删除`);
      }
    },

    // 新增方法：获取角色已选权限数量
    getSelectedPermissionCount(roleId) {
      const permissions = this.rolePermissions[roleId] || [];
      return permissions.length;
    },

    // 新增方法：全选权限
    selectAllPermissions() {
      this.selectedPermissions = this.permissions.map(perm => perm.code);
    },

    // 新增方法：清空权限
    clearAllPermissions() {
      this.selectedPermissions = [];
    },

    // 新增方法：检查分类是否全选
    isCategoryAllSelected(category) {
      const categoryPermissions = this.getPermissionsByCategory(category);
      return categoryPermissions.every(perm =>
        this.selectedPermissions.includes(perm.code)
      );
    },

    // 新增方法：切换分类所有权限
    toggleCategoryPermissions(category, checked) {
      const categoryPermissions = this.getPermissionsByCategory(category);
      const permissionCodes = categoryPermissions.map(perm => perm.code);

      if (checked) {
        // 添加分类下所有权限（去重）
        permissionCodes.forEach(code => {
          if (!this.selectedPermissions.includes(code)) {
            this.selectedPermissions.push(code);
          }
        });
      } else {
        // 移除分类下所有权限
        this.selectedPermissions = this.selectedPermissions.filter(
          code => !permissionCodes.includes(code)
        );
      }
    },

    // 新增方法：检查权限是否应该禁用（管理员专属权限）
    isPermissionDisabled(permissionCode) {
      // 系统管理权限只允许管理员角色选择
      const systemPermissions = [
        'system:user:view', 'system:user:edit', 'system:user:delete',
        'system:role:view', 'system:role:edit', 'system:role:delete',
        'system:permission:view', 'system:permission:edit'
      ];

      if (systemPermissions.includes(permissionCode)) {
        return this.selectedRole?.key !== 'admin';
      }
      return false;
    },

    // 新增方法：显示成功消息
    showSuccess(message, type = 'success') {
      this.successMessage = message;
      this.messageType = type;
      this.showSuccessMessage = true;

      setTimeout(() => {
        this.showSuccessMessage = false;
      }, 5000);
    },

    // 新增方法：测试连接
    async testConnection() {
      this.testResult = '测试中...';
      try {
        const response = await childEnglishApi.testAdmin();
        if (response.code === 200) {
          this.testResult = '✅ 连接成功';
          this.showSuccess('后端连接正常！');
        } else {
          this.testResult = '❌ 连接异常';
          this.showSuccess('后端返回异常: ' + response.message, 'error');
        }
      } catch (error) {
        console.error('连接测试失败:', error);
        this.testResult = '❌ 连接失败';
        this.showSuccess('后端连接失败: ' + error.message, 'error');
      }

      setTimeout(() => {
        this.testResult = '';
      }, 3000);
    },

    // 新增方法：处理权限变更
    handlePermissionChange(permissionCode, checked) {
      console.log(`权限变更: ${permissionCode} -> ${checked}`);
      console.log('当前选中权限:', this.selectedPermissions);
    }
  }
};
</script>

<style scoped>
.debug-info {
  background: #f8f9fa;
  border: 1px solid #dee2e6;
  border-radius: 5px;
  padding: 10px;
  margin-bottom: 15px;
  font-size: 12px;
}

.debug-info h4 {
  margin: 0 0 8px 0;
  color: #6c757d;
}

.debug-info p {
  margin: 2px 0;
  color: #495057;
}

.connection-test {
  display: flex;
  align-items: center;
  gap: 10px;
}

.btn-test {
  padding: 8px 16px;
  background: #3498db;
  color: white;
  border: none;
  border-radius: 6px;
  cursor: pointer;
  font-size: 14px;
}

.btn-test:hover {
  background: #2980b9;
}

.test-result {
  font-weight: bold;
  font-size: 14px;
  color: #2c3e50;
}

.save-status {
  margin: 10px 0;
  padding: 10px;
  border-radius: 6px;
  font-weight: bold;
  text-align: center;
}

.save-status.success {
  background: #d4edda;
  color: #155724;
  border: 1px solid #c3e6cb;
}

.save-status.error {
  background: #f8d7da;
  color: #721c24;
  border: 1px solid #f5c6cb;
}

.success-message {
  position: fixed;
  top: 20px;
  right: 20px;
  padding: 15px 20px;
  border-radius: 8px;
  box-shadow: 0 4px 12px rgba(0,0,0,0.1);
  z-index: 1000;
  animation: slideIn 0.3s ease;
}

.success-message.success {
  background: #d4edda;
  border: 1px solid #c3e6cb;
  color: #155724;
}

.success-message.error {
  background: #f8d7da;
  border: 1px solid #f5c6cb;
  color: #721c24;
}

.success-content {
  display: flex;
  align-items: center;
  gap: 10px;
}

.success-icon {
  font-size: 18px;
}

.close-success {
  background: none;
  border: none;
  font-size: 18px;
  cursor: pointer;
  margin-left: auto;
}

@keyframes slideIn {
  from {
    transform: translateX(100%);
    opacity: 0;
  }
  to {
    transform: translateX(0);
    opacity: 1;
  }
}

/* 其他原有样式保持不变 */
.admin-management {
  padding: 20px;
  max-width: 1200px;
  margin: 0 auto;
}

.admin-header {
  text-align: center;
  margin-bottom: 30px;
  background: white;
  padding: 30px;
  border-radius: 15px;
  box-shadow: 0 5px 15px rgba(0,0,0,0.1);
}

.admin-header h2 {
  color: #2c3e50;
  margin-bottom: 10px;
  font-size: 2em;
}

.admin-header p {
  color: #7f8c8d;
  font-size: 1.1em;
}

.admin-tabs {
  display: flex;
  background: white;
  border-radius: 10px;
  padding: 5px;
  margin-bottom: 20px;
  box-shadow: 0 2px 10px rgba(0,0,0,0.1);
}

.tab-btn {
  flex: 1;
  padding: 15px;
  border: none;
  background: none;
  cursor: pointer;
  border-radius: 8px;
  font-size: 16px;
  font-weight: bold;
  transition: all 0.3s ease;
}

.tab-btn.active {
  background: linear-gradient(135deg, #667eea 0%, #764ba2 100%);
  color: white;
  transform: translateY(-2px);
  box-shadow: 0 5px 15px rgba(102, 126, 234, 0.4);
}

.tab-content {
  background: white;
  border-radius: 15px;
  padding: 30px;
  box-shadow: 0 5px 20px rgba(0,0,0,0.1);
  min-height: 500px;
}

.section-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
  margin-bottom: 30px;
  padding-bottom: 15px;
  border-bottom: 2px solid #ecf0f1;
}

.section-header h3 {
  color: #2c3e50;
  margin: 0;
}

.btn-primary {
  background: linear-gradient(135deg, #667eea 0%, #764ba2 100%);
  color: white;
  border: none;
  padding: 10px 20px;
  border-radius: 8px;
  cursor: pointer;
  font-weight: bold;
  transition: all 0.3s ease;
}

.btn-primary:hover:not(:disabled) {
  transform: translateY(-2px);
  box-shadow: 0 5px 15px rgba(102, 126, 234, 0.4);
}

.btn-primary:disabled {
  background: #bdc3c7;
  cursor: not-allowed;
  transform: none;
  box-shadow: none;
}

.btn-secondary {
  background: #95a5a6;
  color: white;
  border: none;
  padding: 8px 16px;
  border-radius: 6px;
  cursor: pointer;
  margin-right: 10px;
  transition: all 0.3s ease;
}

.btn-secondary:hover {
  background: #7f8c8d;
  transform: translateY(-1px);
}

/* 用户网格样式 */
.user-grid {
  display: grid;
  grid-template-columns: repeat(auto-fill, minmax(300px, 1fr));
  gap: 20px;
}

.user-card {
  display: flex;
  align-items: center;
  padding: 20px;
  background: #f8f9fa;
  border-radius: 10px;
  border-left: 4px solid #667eea;
  transition: all 0.3s ease;
}

.user-card:hover {
  transform: translateY(-5px);
  box-shadow: 0 10px 25px rgba(0,0,0,0.1);
}

.user-avatar {
  width: 50px;
  height: 50px;
  border-radius: 50%;
  background: linear-gradient(135deg, #667eea 0%, #764ba2 100%);
  display: flex;
  align-items: center;
  justify-content: center;
  color: white;
  font-weight: bold;
  font-size: 18px;
  margin-right: 15px;
}

.user-info h4 {
  margin: 0 0 5px 0;
  color: #2c3e50;
}

.username {
  color: #7f8c8d;
  margin: 0 0 10px 0;
  font-size: 14px;
}

.user-meta {
  display: flex;
  gap: 10px;
}

.role-badge {
  padding: 4px 8px;
  border-radius: 12px;
  font-size: 12px;
  font-weight: bold;
}

.role-badge.admin { background: #e74c3c; color: white; }
.role-badge.parent { background: #3498db; color: white; }
.role-badge.child { background: #9b59b6; color: white; }
.role-badge.teacher { background: #2ecc71; color: white; }

.status {
  padding: 4px 8px;
  border-radius: 12px;
  font-size: 12px;
  font-weight: bold;
}

.status.active { background: #d4edda; color: #155724; }
.status.inactive { background: #f8d7da; color: #721c24; }

.user-actions {
  margin-left: auto;
  display: flex;
  gap: 10px;
}

.btn-sm {
  padding: 6px 12px;
  border: 1px solid #ddd;
  border-radius: 6px;
  background: white;
  cursor: pointer;
  font-size: 12px;
  transition: all 0.3s ease;
}

.btn-sm:hover {
  background: #f8f9fa;
}

.btn-danger {
  border-color: #e74c3c;
  color: #e74c3c;
}

.btn-danger:hover {
  background: #e74c3c;
  color: white;
}

/* 角色权限样式 */
.roles-container {
  display: grid;
  grid-template-columns: 300px 1fr;
  gap: 30px;
  min-height: 600px;
}

.role-sidebar {
  background: #f8f9fa;
  border-radius: 10px;
  padding: 20px;
}

.role-item {
  display: flex;
  align-items: center;
  padding: 15px;
  margin-bottom: 10px;
  border-radius: 8px;
  cursor: pointer;
  transition: all 0.3s ease;
  border: 2px solid transparent;
}

.role-item:hover {
  background: white;
  border-color: #667eea;
}

.role-item.active {
  background: white;
  border-color: #667eea;
  box-shadow: 0 5px 15px rgba(102, 126, 234, 0.2);
}

.role-icon {
  font-size: 24px;
  margin-right: 15px;
}

.role-details h4 {
  margin: 0 0 5px 0;
  color: #2c3e50;
}

.role-details p {
  margin: 0;
  color: #7f8c8d;
  font-size: 12px;
}

.permission-count {
  margin-top: 5px;
  font-size: 11px;
  color: #3498db;
  font-weight: bold;
}

.permission-panel {
  background: #f8f9fa;
  border-radius: 10px;
  padding: 20px;
}

.panel-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
  margin-bottom: 20px;
  padding-bottom: 15px;
  border-bottom: 1px solid #ddd;
}

.panel-actions {
  display: flex;
  gap: 10px;
}

.permission-categories {
  display: flex;
  flex-direction: column;
  gap: 20px;
}

.category {
  background: white;
  padding: 20px;
  border-radius: 8px;
  box-shadow: 0 2px 5px rgba(0,0,0,0.1);
}

.category-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
  margin-bottom: 15px;
  padding-bottom: 10px;
  border-bottom: 1px solid #ecf0f1;
}

.category-header h4 {
  margin: 0;
  color: #2c3e50;
}

.category-select-all {
  display: flex;
  align-items: center;
  cursor: pointer;
  font-size: 14px;
  color: #3498db;
}

.permission-list {
  display: grid;
  grid-template-columns: repeat(auto-fill, minmax(280px, 1fr));
  gap: 10px;
}

.permission-item {
  display: flex;
  align-items: center;
  padding: 12px;
  background: #f8f9fa;
  border-radius: 6px;
  cursor: pointer;
  transition: all 0.3s ease;
  position: relative;
  border: 1px solid transparent;
}

.permission-item:hover:not(.disabled) {
  background: #e9ecef;
  border-color: #667eea;
}

.permission-item.disabled {
  background: #f5f5f5;
  cursor: not-allowed;
  opacity: 0.6;
}

.perm-checkbox {
  margin-right: 10px;
}

.perm-name {
  font-weight: bold;
  color: #2c3e50;
  margin-right: 10px;
  flex: 1;
}

.perm-code {
  font-size: 11px;
  color: #7f8c8d;
  background: #ecf0f1;
  padding: 2px 6px;
  border-radius: 4px;
  font-family: monospace;
}

.perm-disabled-tip {
  font-size: 10px;
  color: #e74c3c;
  margin-left: 5px;
}

/* 空状态样式 */
.no-role-selected, .no-user-selected {
  display: flex;
  align-items: center;
  justify-content: center;
  background: #f8f9fa;
  border-radius: 10px;
  padding: 40px;
}

.empty-state {
  text-align: center;
  color: #7f8c8d;
}

.empty-icon {
  font-size: 48px;
  margin-bottom: 15px;
}

.empty-state h3 {
  margin: 0 0 10px 0;
  color: #2c3e50;
}

.empty-state p {
  margin: 0;
}

/* 角色分配样式 */
.assignment-grid {
  display: grid;
  grid-template-columns: 300px 1fr;
  gap: 30px;
  min-height: 500px;
}

.user-list, .role-assignment {
  background: #f8f9fa;
  border-radius: 10px;
  padding: 20px;
}

.assignment-user {
  padding: 15px;
  margin-bottom: 10px;
  background: white;
  border-radius: 8px;
  cursor: pointer;
  transition: all 0.3s ease;
  border: 2px solid transparent;
}

.assignment-user:hover {
  border-color: #667eea;
}

.assignment-user.active {
  border-color: #667eea;
  background: #e3f2fd;
}

.current-role {
  color: #7f8c8d;
  font-size: 12px;
}

.role-options {
  display: flex;
  flex-direction: column;
  gap: 15px;
  margin: 20px 0;
}

.role-option {
  display: flex;
  align-items: center;
  padding: 15px;
  background: white;
  border-radius: 8px;
  cursor: pointer;
  transition: all 0.3s ease;
  border: 2px solid transparent;
}

.role-option:hover {
  border-color: #667eea;
}

.role-option input[type="radio"] {
  margin-right: 15px;
}

.role-info {
  flex: 1;
}

.role-info strong {
  color: #2c3e50;
  display: block;
  margin-bottom: 5px;
}

.role-info p {
  margin: 0;
  color: #7f8c8d;
  font-size: 14px;
}

/* 复选框样式 */
.perm-checkbox, .category-select-all input {
  margin-right: 8px;
}

.checkmark {
  position: relative;
  display: inline-block;
  width: 18px;
  height: 18px;
  background: #fff;
  border: 2px solid #ddd;
  border-radius: 3px;
  margin-right: 8px;
}

.perm-checkbox:checked + .checkmark {
  background: #3498db;
  border-color: #3498db;
}

.perm-checkbox:checked + .checkmark:after {
  content: '';
  position: absolute;
  left: 5px;
  top: 2px;
  width: 4px;
  height: 8px;
  border: solid white;
  border-width: 0 2px 2px 0;
  transform: rotate(45deg);
}

/* 响应式设计 */
@media (max-width: 768px) {
  .roles-container,
  .assignment-grid {
    grid-template-columns: 1fr;
  }

  .user-grid {
    grid-template-columns: 1fr;
  }

  .admin-tabs {
    flex-direction: column;
  }

  .panel-header {
    flex-direction: column;
    gap: 15px;
    align-items: flex-start;
  }

  .panel-actions {
    width: 100%;
    justify-content: flex-end;
  }

  .permission-list {
    grid-template-columns: 1fr;
  }
}
</style>
