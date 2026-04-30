import request from '@/utils/request'

export function getClassPage(params) {
  return request.get('/class/page', { params })
}

export function getClassList() {
  return request.get('/class/list')
}

export function getClassById(id) {
  return request.get(`/class/${id}`)
}

export function addClass(data) {
  return request.post('/class', data)
}

export function updateClass(data) {
  return request.put('/class', data)
}

export function deleteClass(id) {
  return request.delete(`/class/${id}`)
}
