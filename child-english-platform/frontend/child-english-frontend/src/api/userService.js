// 用户服务 - 管理用户状态
export const userService = {
  // 获取当前用户
  getCurrentUser() {
    const userData = localStorage.getItem('user');
    return userData ? JSON.parse(userData) : null;
  },

  // 保存用户信息
  setUser(user) {
    localStorage.setItem('user', JSON.stringify(user));
  },

  // 清除用户信息
  clearUser() {
    localStorage.removeItem('user');
    localStorage.removeItem('token');
  },

  // 检查是否登录
  isLoggedIn() {
    return !!localStorage.getItem('user');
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
