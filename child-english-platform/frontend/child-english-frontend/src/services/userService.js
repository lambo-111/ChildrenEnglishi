// 用户服务 - 管理用户状态
export const userService = {
  // 获取当前用户（只从sessionStorage读取，确保每个标签页独立会话）
  getCurrentUser() {
    const userData = sessionStorage.getItem('user');
    return userData ? JSON.parse(userData) : null;
  },

  // 获取权限列表（只从sessionStorage读取）
  getPermissions() {
    const data = sessionStorage.getItem('permissions');
    try {
      return data ? JSON.parse(data) : [];
    } catch (e) {
      return [];
    }
  },

  // 保存用户信息（只保存到sessionStorage，确保每个标签页独立会话）
  setUser(user) {
    const userData = JSON.stringify(user);
    sessionStorage.setItem('user', userData);
  },

  // 保存权限列表（只保存到sessionStorage，确保每个标签页独立会话）
  setPermissions(permissions) {
    const list = Array.isArray(permissions) ? permissions : [];
    sessionStorage.setItem('permissions', JSON.stringify(list));
  },

  // 清除用户信息
  clearUser() {
    sessionStorage.removeItem('user');
    sessionStorage.removeItem('token');
    sessionStorage.removeItem('permissions');
  },

  // 检查是否登录（只检查sessionStorage）
  isLoggedIn() {
    return !!sessionStorage.getItem('user');
  },

  // 获取用户角色
  getUserRole() {
    const user = this.getCurrentUser();
    return user ? user.role : null;
  },

  // 检查是否有指定权限码
  hasPermission(permissionCode) {
    if (!permissionCode) {
      return true;
    }
    const permissions = this.getPermissions();
    return permissions.includes(permissionCode);
  },

  // 获取角色中文名称
  getRoleName(role) {
    const roleMap = {
      'admin': '管理员',
      'parent': '家长',
      'child': '幼儿',
      'teacher': '教师'
    };
    return roleMap[role] || '用户';
  }
};
