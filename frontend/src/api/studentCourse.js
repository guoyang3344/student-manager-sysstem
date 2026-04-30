import request from '@/utils/request'

export function getStudentCoursePage(params) {
  return request.get('/student-course/page', { params })
}

export function getStudentCourseById(id) {
  return request.get(`/student-course/${id}`)
}

export function getStudentCoursesByStudentId(studentId) {
  return request.get(`/student-course/by-student/${studentId}`)
}

export function getStudentCoursesByCourseId(courseId) {
  return request.get(`/student-course/by-course/${courseId}`)
}

export function selectCourse(courseId) {
  return request.post('/student-course/select', null, { params: { courseId } })
}

export function cancelCourse(courseId) {
  return request.post('/student-course/cancel', null, { params: { courseId } })
}

export function getCurrentStudentSelectedCourses() {
  return request.get('/student-course/current/selected')
}

export function batchSelectCourses(courseIds) {
  return request.post('/student-course/batch-select', courseIds)
}
