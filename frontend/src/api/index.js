import axios from 'axios'

const api = axios.create({
  baseURL: '/api',
  timeout: 10000,
  headers: {
    'Content-Type': 'application/json'
  }
})

// 请求拦截器
api.interceptors.request.use(
  config => {
    return config
  },
  error => {
    return Promise.reject(error)
  }
)

// 响应拦截器
api.interceptors.response.use(
  response => {
    return response.data
  },
  error => {
    return Promise.reject(error)
  }
)

export default api

// 班级管理API
export const classApi = {
  // 分页查询班级列表
  getList: (params) => api.get('/class/list', { params }),
  // 获取所有班级
  getAll: () => api.get('/class/all'),
  // 根据ID获取班级
  getById: (id) => api.get(`/class/${id}`),
  // 新增班级
  add: (data) => api.post('/class/add', data),
  // 更新班级
  update: (data) => api.put('/class/update', data),
  // 删除班级
  delete: (id) => api.delete(`/class/delete/${id}`),
  // 批量删除班级
  deleteBatch: (ids) => api.delete('/class/deleteBatch', { data: ids })
}

// 学生管理API
export const studentApi = {
  // 分页查询学生列表
  getList: (params) => api.get('/student/list', { params }),
  // 根据ID获取学生
  getById: (id) => api.get(`/student/${id}`),
  // 根据学号获取学生
  getByNo: (studentNo) => api.get(`/student/getByNo/${studentNo}`),
  // 新增学生
  add: (data) => api.post('/student/add', data),
  // 更新学生
  update: (data) => api.put('/student/update', data),
  // 删除学生
  delete: (id) => api.delete(`/student/delete/${id}`),
  // 批量删除学生
  deleteBatch: (ids) => api.delete('/student/deleteBatch', { data: ids }),
  // 根据班级ID获取学生列表
  getByClass: (classId) => api.get(`/student/getByClass/${classId}`),
  // 生成学号
  generateNo: (classId) => api.get('/student/generateNo', { params: { classId } })
}

// 课程管理API
export const courseApi = {
  // 分页查询课程列表
  getList: (params) => api.get('/course/list', { params }),
  // 获取所有课程
  getAll: () => api.get('/course/all'),
  // 根据ID获取课程
  getById: (id) => api.get(`/course/${id}`),
  // 根据课程编号获取课程
  getByNo: (courseNo) => api.get(`/course/getByNo/${courseNo}`),
  // 新增课程
  add: (data) => api.post('/course/add', data),
  // 更新课程
  update: (data) => api.put('/course/update', data),
  // 删除课程
  delete: (id) => api.delete(`/course/delete/${id}`),
  // 批量删除课程
  deleteBatch: (ids) => api.delete('/course/deleteBatch', { data: ids }),
  // 根据学期获取课程列表
  getBySemester: (semester) => api.get(`/course/getBySemester/${semester}`),
  // 获取所有学期
  getSemesters: () => api.get('/course/semesters')
}

// 成绩管理API
export const scoreApi = {
  // 分页查询成绩列表
  getList: (params) => api.get('/score/list', { params }),
  // 根据ID获取成绩
  getById: (id) => api.get(`/score/${id}`),
  // 新增成绩
  add: (data) => api.post('/score/add', data),
  // 更新成绩
  update: (data) => api.put('/score/update', data),
  // 删除成绩
  delete: (id) => api.delete(`/score/delete/${id}`),
  // 批量删除成绩
  deleteBatch: (ids) => api.delete('/score/deleteBatch', { data: ids }),
  // 根据学生ID获取成绩列表
  getByStudent: (studentId) => api.get(`/score/getByStudent/${studentId}`),
  // 根据学号获取成绩列表
  getByStudentNo: (studentNo) => api.get(`/score/getByStudentNo/${studentNo}`),
  // 根据课程ID获取成绩列表
  getByCourse: (courseId) => api.get(`/score/getByCourse/${courseId}`),
  // 批量录入成绩
  batchAdd: (data) => api.post('/score/batchAdd', data),
  // 计算GPA
  calculateGPA: (studentId) => api.get(`/score/calculateGPA/${studentId}`),
  // 计算排名
  calculateRank: (studentId) => api.get(`/score/calculateRank/${studentId}`),
  // 获取学生成绩详情
  getStudentDetail: (studentId) => api.get(`/score/getStudentDetail/${studentId}`),
  // 创建成绩记录
  createRecord: (studentId, courseId) => api.post('/score/createRecord', null, { params: { studentId, courseId } })
}

// 成绩修改申请API
export const applyApi = {
  // 分页查询申请列表
  getList: (params) => api.get('/apply/list', { params }),
  // 根据ID获取申请
  getById: (id) => api.get(`/apply/${id}`),
  // 提交申请
  submit: (data) => api.post('/apply/submit', data),
  // 审批申请
  approve: (applyId, status, comment) => api.post('/apply/approve', null, { params: { applyId, status, comment } }),
  // 删除申请
  delete: (id) => api.delete(`/apply/delete/${id}`),
  // 批量删除申请
  deleteBatch: (ids) => api.delete('/apply/deleteBatch', { data: ids }),
  // 根据学生ID获取申请列表
  getByStudent: (studentId) => api.get(`/apply/getByStudent/${studentId}`),
  // 根据成绩ID获取申请列表
  getByScore: (scoreId) => api.get(`/apply/getByScore/${scoreId}`),
  // 获取待审批数量
  getPendingCount: () => api.get('/apply/pendingCount')
}
