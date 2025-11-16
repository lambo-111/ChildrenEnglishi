// 用户服务 - 管理用户状态
export const userService = {
  // 获取当前用户（优先从sessionStorage读取，避免标签页间相互覆盖）
  getCurrentUser() {
    // 优先从sessionStorage读取（当前标签页的用户信息）
    let userData = sessionStorage.getItem('user');
    if (userData) {
      return JSON.parse(userData);
    }
    // 如果sessionStorage没有，从localStorage读取（兼容旧版本）
    userData = localStorage.getItem('user');
    if (userData) {
      const user = JSON.parse(userData);
      // 同步到sessionStorage
      sessionStorage.setItem('user', userData);
      return user;
    }
    return null;
  },

  // 保存用户信息（同时保存到sessionStorage和localStorage）
  setUser(user) {
    const userData = JSON.stringify(user);
    sessionStorage.setItem('user', userData); // 当前标签页专用
    localStorage.setItem('user', userData);    // 全局备份
  },

  // 清除用户信息
  clearUser() {
    sessionStorage.removeItem('user');
    sessionStorage.removeItem('token');
    localStorage.removeItem('user');
    localStorage.removeItem('token');
  },

  // 检查是否登录（优先检查sessionStorage）
  isLoggedIn() {
    return !!(sessionStorage.getItem('user') || localStorage.getItem('user'));
  },

  // 获取用户角色
  getUserRole() {
    const user = this.getCurrentUser();
    return user ? user.role : null;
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
