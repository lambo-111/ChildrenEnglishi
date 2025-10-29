import axios from 'axios';

// 支持多个后端地址的负载均衡
const API_BASE_URLS = [
  'http://localhost:8080',
  'http://localhost:8081',
  'http://localhost:8082'
];

// 当前使用的 API 地址
let currentApiBaseUrl = API_BASE_URLS[0];

// 创建基础 axios 实例
const createApiInstance = (baseURL) => {
  return axios.create({
    baseURL: baseURL,
    timeout: 15000,
    withCredentials: true, // 重要：允许跨域携带 cookie
    headers: {
      'Content-Type': 'application/json'
    }
  });
};

// 主 API 实例
const api = createApiInstance(currentApiBaseUrl);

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

// 响应拦截器 - 添加故障转移
api.interceptors.response.use(
  response => {
    console.log('响应成功:', response.config.url, response.data);
    return response.data;
  },
  error => {
    console.error('响应错误:', error.config.url, error.message);

    // 如果是网络错误或超时，尝试故障转移
    if (!error.response || error.code === 'ECONNABORTED') {
      return handleFailover(error.config);
    }

    if (error.response?.status === 401) {
      localStorage.removeItem('token');
      localStorage.removeItem('user');
      window.location.href = '/';
    }
    return Promise.reject(error);
  }
);

// 故障转移处理
let currentServerIndex = 0;
const handleFailover = async (originalConfig) => {
  // 切换到下一个服务器
  currentServerIndex = (currentServerIndex + 1) % API_BASE_URLS.length;
  currentApiBaseUrl = API_BASE_URLS[currentServerIndex];

  console.log(`🔄 故障转移到服务器: ${currentApiBaseUrl}`);

  try {
    // 创建新的 axios 实例
    const newApiInstance = createApiInstance(currentApiBaseUrl);

    // 复制原始配置
    const newConfig = {
      ...originalConfig,
      baseURL: currentApiBaseUrl
    };

    // 重新发送请求
    const response = await newApiInstance.request(newConfig);
    return response.data;
  } catch (retryError) {
    console.error('故障转移失败:', retryError);
    throw retryError;
  }
};

// 集群健康检查
const checkClusterHealth = async () => {
  const healthChecks = await Promise.allSettled(
    API_BASE_URLS.map(url =>
      axios.get(`${url}/cluster/health`, { timeout: 5000 })
    )
  );

  const healthStatus = healthChecks.map((result, index) => ({
    url: API_BASE_URLS[index],
    status: result.status === 'fulfilled' ? 'UP' : 'DOWN',
    data: result.status === 'fulfilled' ? result.value.data : null
  }));

  return healthStatus;
};

// API 方法
export const childEnglishApi = {
  // 集群相关
  checkClusterHealth,

  // 获取当前使用的服务器
  getCurrentServer() {
    return currentApiBaseUrl;
  },

  // 切换到指定服务器
  switchServer(index) {
    if (index >= 0 && index < API_BASE_URLS.length) {
      currentServerIndex = index;
      currentApiBaseUrl = API_BASE_URLS[index];
      console.log(`🔀 切换到服务器: ${currentApiBaseUrl}`);
    }
  },

  // 注册相关方法
  // 用户注册
  async register(userData) {
    const response = await api.post('/api/register', userData);
    return response;
  },

  // 儿童注册
  async registerChild(childData) {
    const response = await api.post('/api/register-child', childData);
    return response;
  },

  // 检查用户名是否可用
  async checkUsername(username) {
    const response = await api.get(`/api/check-username?username=${username}`);
    return response;
  },

  // 验证密码强度
  async validatePassword(password) {
    const response = await api.post('/api/validate-password', { password });
    return response;
  },

  // 验证邮箱格式
  async validateEmail(email) {
    const response = await api.post('/api/validate-email', { email });
    return response;
  },

  // 验证手机号格式
  async validatePhone(phone) {
    const response = await api.post('/api/validate-phone', { phone });
    return response;
  },

  // 获取班级列表
  async getClasses() {
    const response = await api.get('/api/classes');
    return response;
  },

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

  // 集群健康检查
  async clusterHealth() {
    const response = await api.get('/cluster/health');
    return response;
  },

  // 会话测试
  async sessionTest() {
    const response = await api.get('/cluster/session/test');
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
  },

  // 测试所有组件
  async testAllComponents() {
    try {
      // 先测试基础健康检查
      const response = await this.healthCheck();
      return response;
    } catch (error) {
      console.error('组件测试失败:', error);
      throw error;
    }
  },

  // 文件上传（使用现有的文件上传接口）
  async uploadFile(formData) {
    try {
      const response = await api.post('/file/upload', formData, {
        headers: {
          'Content-Type': 'multipart/form-data'
        }
      });
      return response;
    } catch (error) {
      console.error('文件上传失败:', error);
      throw error;
    }
  },

  // 测试单个组件
  async testComponent(endpoint) {
    try {
      const response = await api.get(endpoint);
      return response;
    } catch (error) {
      console.error('组件测试失败:', error);
      throw error;
    }
  }
};

export default api;
