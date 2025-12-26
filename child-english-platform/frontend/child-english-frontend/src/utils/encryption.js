/**
 * 前端加密工具类
 * 使用AES-256-ECB加密，与后端DataEncryptionUtils保持一致
 */

import CryptoJS from 'crypto-js';

// 密钥（与后端保持一致，生产环境应通过环境变量配置）
const SECRET_KEY = import.meta.env.VITE_DATA_ENCRYPTION_KEY || '';

/**
 * 生成AES密钥（从字符串密钥派生，使用SHA-256）
 */
function getKey() {
  // 使用SHA-256哈希确保密钥长度为256位，与后端保持一致
  return CryptoJS.SHA256(SECRET_KEY);
}

/**
 * 使用AES-ECB加密数据
 * @param {string} data - 要加密的明文数据
 * @returns {string} Base64编码的加密数据
 */
export function encrypt(data) {
  if (!data || data === '') {
    return data;
  }

  try {
    if (!SECRET_KEY) {
      return data;
    }

    const key = getKey();

    const iv = CryptoJS.lib.WordArray.random(16);
    const encrypted = CryptoJS.AES.encrypt(data, key, {
      iv,
      mode: CryptoJS.mode.CBC,
      padding: CryptoJS.pad.Pkcs7
    });

    const ivBase64 = CryptoJS.enc.Base64.stringify(iv);
    const cipherBase64 = encrypted.ciphertext.toString(CryptoJS.enc.Base64);
    return `cbc:${ivBase64}:${cipherBase64}`;
  } catch (error) {
    console.error('加密失败:', error);
    throw new Error('数据加密失败: ' + error.message);
  }
}

/**
 * 使用AES-ECB解密数据
 * @param {string} encryptedData - Base64编码的加密数据
 * @returns {string} 解密后的明文数据
 */
export function decrypt(encryptedData) {
  if (!encryptedData || encryptedData === '') {
    return encryptedData;
  }

  try {
    if (!SECRET_KEY) {
      return encryptedData;
    }

    const key = getKey();

    if (encryptedData.startsWith('cbc:')) {
      const payload = encryptedData.substring('cbc:'.length);
      const idx = payload.indexOf(':');
      if (idx <= 0 || idx >= payload.length - 1) {
        throw new Error('Invalid CBC ciphertext format');
      }
      const ivBase64 = payload.substring(0, idx);
      const cipherBase64 = payload.substring(idx + 1);

      const iv = CryptoJS.enc.Base64.parse(ivBase64);
      const cipherParams = CryptoJS.lib.CipherParams.create({
        ciphertext: CryptoJS.enc.Base64.parse(cipherBase64)
      });

      const decrypted = CryptoJS.AES.decrypt(cipherParams, key, {
        iv,
        mode: CryptoJS.mode.CBC,
        padding: CryptoJS.pad.Pkcs7
      });

      return decrypted.toString(CryptoJS.enc.Utf8);
    }

    // 兼容旧版 AES-ECB 密文
    const cipherParams = CryptoJS.lib.CipherParams.create({
      ciphertext: CryptoJS.enc.Base64.parse(encryptedData)
    });
    const decrypted = CryptoJS.AES.decrypt(cipherParams, key, {
      mode: CryptoJS.mode.ECB,
      padding: CryptoJS.pad.Pkcs7
    });
    return decrypted.toString(CryptoJS.enc.Utf8);
  } catch (error) {
    console.error('解密失败:', error);
    throw new Error('数据解密失败: ' + error.message);
  }
}

/**
 * 加密密码（用于登录和注册）
 * @param {string} password - 明文密码
 * @returns {string} 加密后的密码
 */
export function encryptPassword(password) {
  return encrypt(password);
}

