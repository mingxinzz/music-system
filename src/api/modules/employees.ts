import request from '../index'

// 获取员工列表
export function getEmployeeList(params?: any) {
  return request({
    url: '/employees/page',
    method: 'get',
    params
  })
}

// 新增员工
export function createEmployee(data: any) {
  return request({
    url: '/employees',
    method: 'post',
    data
  })
}

// 编辑员工
export function updateEmployee(data: any) {
  return request({
    url: `/employees`,
    method: 'put',
    data
  })
}

// 获取员工详情
export function getEmployeeDetail(id: number) {
  return request({
    url: `/employees/${id}`,
    method: 'get'
  })
}

// 删除员工
export function deleteEmployee(id: number) {
  return request({
    url: `/employees/${id}`,
    method: 'delete'
  })
}

// 启用/禁用员工
export function toggleEmployeeStatus(id: number, status: number) {
  return request({
    url: `/employees/status/${status}`,
    method: 'post',
    params: { id }
  })
}