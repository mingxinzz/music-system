import request from '../index'

export interface ReviewQuery {
  title?: string
  type?: string
  status?: string
}

export interface ReviewItem {
  id: number
  type: '音乐' | '专辑'
  title: string
  uploader: string
  createTime: string
  status: string
  content?: string
  reason?: string
}

// 获取审核列表
export function getReviewList(params: ReviewQuery) {
  return request.get('/Audit/page', { params })
}

// 审核通过
export function approveReview(id: number,resourceType: string) {
  return request({
    url:'/Audit/approve', 
    method:'put',
    data:{ id , resourceType}
  })
}

// 审核拒绝
export function rejectReview(id: number, resourceType: string,rejectionReason: string) {
  return request.put('/Audit/reject', { id,resourceType,rejectionReason })
}

// 获取专辑详情
export function getAlbumDetail(id: number) {
  return request.get(`Audit/album/${id}`)
}

// 获取歌曲详情
export function getMusicDetail(id: number) {
  return request.get(`Audit/music/${id}`)
}