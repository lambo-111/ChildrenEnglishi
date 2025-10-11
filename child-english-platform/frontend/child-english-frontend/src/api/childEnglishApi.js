import axios from 'axios';

const API_BASE_URL = 'http://localhost:8080';

const api = axios.create({
  baseURL: API_BASE_URL,
  timeout: 15000, // 增加超时时间
  withCredentials: true,
  headers: {
    'Content-Type': 'application/json'
  }
});

// 请求拦截器
api.interceptors.request.use(
  config => {
    const token = localStorage.getItem('token');
    if (token) {
      config.headers.Authorization = `Bearer ${token}`;
    }
    console.log('发送请求:', config.method, config.url, config.data);
    return config;
  },
  error => {
    console.error('请求错误:', error);
    return Promise.reject(error);
  }
);

// 响应拦截器
api.interceptors.response.use(
  response => {
    console.log('响应成功:', response.config.url, response.data);
    return response.data;
  },
  error => {
    console.error('响应错误:', error);
    if (error.response?.status === 401) {
      localStorage.removeItem('token');
      localStorage.removeItem('user');
      window.location.href = '/';
    }
    return Promise.reject(error);
  }
);

// API 方法
export const childEnglishApi = {
  // 获取应用信息
  async getAppInfo() {
    const response = await api.get('/');
    return response;
  },

  // 用户登录
  async login(credentials) {
    const response = await api.post('/login', credentials);
    return response;
  },

  // 获取用户信息
  async getUserInfo() {
    const response = await api.get('/user/info');
    return response;
  },

  // 获取用户权限列表
  async getUserPermissions(userId = null) {
    try {
      let url = '/user/permissions';
      if (userId) {
        url += `?userId=${userId}`;
      }
      const response = await api.get(url);
      return response;
    } catch (error) {
      console.error('获取用户权限失败:', error);
      // 如果接口不存在或出错，返回一个模拟响应
      return {
        code: 200,
        data: {
          permissions: []
        }
      };
    }
  },

  // 获取听力学习数据
  async getListeningData() {
    const response = await api.get('/learning/listening');
    return response;
  },

  // 获取游戏关卡
  async getGameLevels() {
    const response = await api.get('/learning/game/levels');
    return response;
  },

  // 获取孩子学习进度
  async getChildLearningProgress() {
    const response = await api.get('/parent/child/learning');
    return response;
  },

  // 健康检查
  async healthCheck() {
    const response = await api.get('/health');
    return response;
  },

  // 管理员接口
  async getAdminData() {
    const response = await api.get('/admin/users');
    return response;
  },

  // 更新角色权限
  async updateRolePermissions(data) {
    console.log('发送权限更新请求:', JSON.stringify(data, null, 2));
    try {
        const response = await api.post('/admin/role/permissions', data);
        console.log('权限更新响应:', response);
        return response;
    } catch (error) {
        console.error('权限更新请求失败:', error);
        console.error('错误详情:', {
            message: error.message,
            response: error.response?.data,
            status: error.response?.status
        });
        throw error;
    }
  },

  async updateUserRole(data) {
    const response = await api.post('/admin/user/role', data);
    return response;
  },

  // 获取角色权限
  async getRolePermissions(roleId) {
    console.log('获取角色权限:', roleId);
    try {
        const response = await api.get(`/admin/role/${roleId}/permissions`);
        console.log('角色权限响应:', response);
        return response;
    } catch (error) {
        console.error('获取角色权限失败:', error);
        // 如果获取失败，返回空权限列表
        return {
            code: 200,
            data: {
                roleId: roleId,
                permissions: []
            }
        };
    }
  },

  // 测试接口
  async testAdmin() {
    const response = await api.get('/admin/test');
    return response;
  },

  async testAdminPost(data) {
    const response = await api.post('/admin/test-post', data);
    return response;
  }
};

export default api;
