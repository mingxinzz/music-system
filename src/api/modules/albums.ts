import request from '../index'

// 获取专辑列表
export function getAlbumList(params: any) {
  return request({
    url: '/albums/page',
    method: 'get',
    params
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

// 编辑专辑
export function updateAlbum(data: any) {
  return request({
    url: '/albums',
    method: 'put',
    data
  })
}

// 删除专辑
export function deleteAlbum(ids: number) {
  return request({
    url: '/albums',
    method: 'delete',
    params: {
      ids
    }
  })
}