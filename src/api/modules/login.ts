import request from '../index'; // 从父目录的 index.ts 导入 request 实例

// 登录 API 函数
export const loginApi = (data: any) => {
  return request({
    url: '/employees/login', // 根据您提供的 index.ts 中的路径
    method: 'post',
    data
  });
};