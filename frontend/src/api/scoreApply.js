import request from '@/utils/request'

export function getApplyPage(params) {
  return request.get('/score-apply/page', { params })
}

export function getApplyById(id) {
  return request.get(`/score-apply/${id}`)
}

export function getApplyByStudentId(studentId) {
  return request.get(`/score-apply/by-student/${studentId}`)
}

export function applyModify(data) {
  return request.post('/score-apply/apply', data)
}

export function approve(id, remark) {
  return request.post(`/score-apply/approve/${id}`, remark)
}

export function reject(id, remark) {
  return request.post(`/score-apply/reject/${id}`, remark)
}

export function getMyApplications() {
  return request.get('/score-apply/my-applications')
}
