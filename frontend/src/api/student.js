import request from '@/utils/request'

export function getStudentPage(params) {
  return request.get('/student/page', { params })
}

export function getStudentById(id) {
  return request.get(`/student/${id}`)
}

export function addStudent(data) {
  return request.post('/student', data)
}

export function updateStudent(data) {
  return request.put('/student', data)
}

export function deleteStudent(id) {
  return request.delete(`/student/${id}`)
}

export function generateStudentNo(prefix) {
  return request.get('/student/generate-no', { params: { prefix } })
}

export function getCurrentStudent() {
  return request.get('/student/current')
}

export function getCurrentStudentScores() {
  return request.get('/student/current/scores')
}

export function getCurrentStudentGPA() {
  return request.get('/student/current/gpa')
}

export function updateStudentStatus(id, status) {
  return request.put(`/student/update-status/${id}`, null, { params: { status } })
}
