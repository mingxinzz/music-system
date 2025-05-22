import request from '../index'

// 获取仪表盘统计数据
export function getDashboardStats() {
  return request({
    url: '/Board/viewNum',
    method: 'get'
  })
}

// 获取热门歌手排行榜
export function getHotArtistsRanking() {
  return request({
    url: '/Board/viewTop',
    method: 'get'
  })
}