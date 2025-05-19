import request from '../index'

// 获取专辑列表
export function getAlbumList(params?: any) {
  return request({
    url: '/albums',
    method: 'get',
    params
  })
}

// 获取专辑详情
export function getAlbumDetail(id: number) {
  return request({
    url: `/albums/${id}`,
    method: 'get'
  })
}

// 新增专辑
export function createAlbum(data: any) {
  return request({
    url: '/albums',
    method: 'post',
    data
  })
}

// 更新专辑
export function updateAlbum(id: number, data: any) {
  return request({
    url: `/albums/${id}`,
    method: 'put',
    data
  })
}

// 删除专辑
export function deleteAlbum(id: number) {
  return request({
    url: `/albums/${id}`,
    method: 'delete'
  })
}