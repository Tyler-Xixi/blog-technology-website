// src/config/env.ts
// 环境变量配置

interface EnvironmentConfig {
  apiUrl: string;
  appName: string;
  version: string;
  debug: boolean;
}

const getEnvironmentConfig = (): EnvironmentConfig => {
  return {
    apiUrl: import.meta.env.VITE_API_BASE_URL || '',
    appName: import.meta.env.VITE_APP_NAME || 'Blog Platform',
    version: import.meta.env.VITE_APP_VERSION || '1.0.0',
    debug: import.meta.env.DEV || false,
  };
};

export const envConfig = getEnvironmentConfig();

export default envConfig;