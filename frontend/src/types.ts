export type Role = 'STUDENT' | 'TEACHER'

export interface User {
  id: number
  name: string
  email: string
  role: Role
}

export interface AuthResponse {
  token: string
  user: User
}

export interface Course {
  id: number
  title: string
  description: string | null
  teacherId: number
  teacherName: string
  lessonCount: number
}

export interface LessonShort {
  id: number
  title: string
  position: number
}

export interface CourseDetails {
  id: number
  title: string
  description: string | null
  teacherId: number
  teacherName: string
  lessons: LessonShort[]
}

export interface TaskShort {
  id: number
  title: string
}

export interface Lesson {
  id: number
  courseId: number
  title: string
  content: string | null
  position: number
  tasks: TaskShort[]
}

export interface Task {
  id: number
  lessonId: number
  courseId: number
  title: string
  description: string | null
  starterCode: string | null
  testCount: number
}

export interface TestCase {
  id: number
  input: string
  expectedOutput: string
}

export type SubmissionStatus = 'PASSED' | 'FAILED' | 'ERROR' | 'TIMEOUT'

export interface TestResult {
  number: number
  passed: boolean
  input: string
  expected: string
  actual: string
  error: string | null
}

export interface SubmitResponse {
  id: number
  status: SubmissionStatus
  passedTests: number
  totalTests: number
  results: TestResult[]
}

export interface Submission {
  id: number
  status: SubmissionStatus
  passedTests: number
  totalTests: number
  code: string
  createdAt: string
}

export interface Progress {
  courseId: number
  totalTasks: number
  solvedTasks: number
  solvedTaskIds: number[]
}

export interface StudentResult {
  userId: number
  name: string
  email: string
  solvedTasks: number
  totalTasks: number
}
