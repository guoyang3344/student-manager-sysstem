import request from '@/utils/request'

export function getScorePage(params) {
  return request.get('/score/page', { params })
}

export function getScoreById(id) {
  return request.get(`/score/${id}`)
}

export function getScoresByCourseId(courseId) {
  return request.get(`/score/by-course/${courseId}`)
}

export function getScoresByStudentId(studentId) {
  return request.get(`/score/by-student/${studentId}`)
}

export function addScore(data) {
  return request.post('/score', data)
}

export function updateScore(data) {
  return request.put('/score', data)
}

export function deleteScore(id) {
  return request.delete(`/score/${id}`)
}

export function inputScore(data) {
  return request.post('/score/input', data)
}

export function batchAddScores(courseId, studentIds) {
  return request.post('/score/batch-add', studentIds, { params: { courseId } })
}
