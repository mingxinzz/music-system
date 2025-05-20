import request from '../index'

// 获取歌手列表
export function getArtistList(params?: any) {
  return request({
    url: '/artists',
    method: 'get',
    params
  })
}

// 获取歌手详情
export function getArtistDetail(id: number) {
  return request({
    url: `/artists/${id}`,
    method: 'get'
  })
}

// 新增歌手
export function createArtist(data: any) {
  return request({
    url: '/artists',
    method: 'post',
    data
  })
}

// 更新歌手
export function updateArtist(id: number, data: any) {
  return request({
    url: `/artists/${id}`,
    method: 'put',
    data
  })
}

// 删除歌手
export function deleteArtist(id: number) {
  return request({
    url: `/artists/${id}`,
    method: 'delete'
  })
}