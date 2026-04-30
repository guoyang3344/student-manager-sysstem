import { createRouter, createWebHistory } from 'vue-router'
import StudentList from '../views/StudentList.vue'
import ClassList from '../views/ClassList.vue'
import CourseList from '../views/CourseList.vue'
import ScoreInput from '../views/ScoreInput.vue'
import ScoreModify from '../views/ScoreModify.vue'
import ScoreQuery from '../views/ScoreQuery.vue'
import Statistics from '../views/Statistics.vue'

const routes = [
  {
    path: '/',
    redirect: '/students'
  },
  {
    path: '/students',
    name: 'StudentList',
    component: StudentList
  },
  {
    path: '/classes',
    name: 'ClassList',
    component: ClassList
  },
  {
    path: '/courses',
    name: 'CourseList',
    component: CourseList
  },
  {
    path: '/score-input',
    name: 'ScoreInput',
    component: ScoreInput
  },
  {
    path: '/score-modify',
    name: 'ScoreModify',
    component: ScoreModify
  },
  {
    path: '/score-query',
    name: 'ScoreQuery',
    component: ScoreQuery
  },
  {
    path: '/statistics',
    name: 'Statistics',
    component: Statistics
  }
]

const router = createRouter({
  history: createWebHistory(),
  routes
})

export default router
