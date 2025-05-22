import request from '../index'

// 分类列表
export function getCategoryList(params: any) {
  return request({
    url: '/Categories/page',
    method: 'get',
    params
  })
}

// 新增分类
export function createCategory(data: any) {
  return request({
    url: '/Categories',
    method: 'post',
    data
  })
}

// 编辑分类
export function updateCategory(data: any) {
  return request({
    url: `/Categories`,
    method: 'put',
    data
  })
}

// 删除分类
export function deleteCategory(id: number) {
  return request({
    url: `/Categories`,
    method: 'delete',
    params: {
      id
    }
  })
}