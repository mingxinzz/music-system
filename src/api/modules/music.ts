import request from '../index'

// 获取音乐列表
export function getMusicList(params: any) {
  return request({
    url: '/music/page',
    method: 'get',
    params
  })
}

// 新增音乐
export function createMusic(data: any) {
  return request({
    url: '/music',
    method: 'post',
    data
  })
}

// 编辑音乐
export function updateMusic(data: any) {
  return request({
    url: '/music',
    method: 'put',
    data
  })
}

// 删除音乐
export function deleteMusic(ids: number) {
  return request({
    url: `/music`,
    method: 'delete',
    params: {
      ids
    }
  })
}