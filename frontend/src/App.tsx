import type { ReactNode } from 'react'
import { Link, Navigate, Route, Routes, useLocation } from 'react-router-dom'
import { useAuth } from './auth'
import CoursePage from './pages/CoursePage'
import CoursesPage from './pages/CoursesPage'
import LessonPage from './pages/LessonPage'
import LoginPage from './pages/LoginPage'
import RegisterPage from './pages/RegisterPage'
import TaskPage from './pages/TaskPage'
import CourseEditPage from './pages/teacher/CourseEditPage'
import LessonEditPage from './pages/teacher/LessonEditPage'
import ResultsPage from './pages/teacher/ResultsPage'
import TaskEditPage from './pages/teacher/TaskEditPage'

function RequireAuth({ children, teacher }: { children: ReactNode; teacher?: boolean }) {
  const { user, loading } = useAuth()
  const location = useLocation()

  if (loading) return null
  if (!user) return <Navigate to="/login" state={{ from: location.pathname }} replace />
  if (teacher && user.role !== 'TEACHER') return <Navigate to="/" replace />
  return children
}

export default function App() {
  const { user, logout } = useAuth()

  return (
    <>
      <header className="header">
        <div className="container header-inner">
          <Link to="/" className="logo">CodeLearn</Link>
          <nav className="nav">
            <Link to="/">Курсы</Link>
            {user?.role === 'TEACHER' && <Link to="/teacher/courses/new">Создать курс</Link>}
          </nav>
          <div className="user">
            {user ? (
              <>
                <span className="muted">
                  {user.name} · {user.role === 'TEACHER' ? 'преподаватель' : 'студент'}
                </span>
                <button className="btn-link" onClick={logout}>Выйти</button>
              </>
            ) : (
              <>
                <Link to="/login">Вход</Link>
                <Link to="/register">Регистрация</Link>
              </>
            )}
          </div>
        </div>
      </header>

      <main className="container main">
        <Routes>
          <Route path="/" element={<CoursesPage />} />
          <Route path="/login" element={<LoginPage />} />
          <Route path="/register" element={<RegisterPage />} />
          <Route path="/courses/:id" element={<CoursePage />} />
          <Route path="/lessons/:id" element={<RequireAuth><LessonPage /></RequireAuth>} />
          <Route path="/tasks/:id" element={<RequireAuth><TaskPage /></RequireAuth>} />

          <Route path="/teacher/courses/new" element={<RequireAuth teacher><CourseEditPage /></RequireAuth>} />
          <Route path="/teacher/courses/:id" element={<RequireAuth teacher><CourseEditPage /></RequireAuth>} />
          <Route path="/teacher/courses/:id/results" element={<RequireAuth teacher><ResultsPage /></RequireAuth>} />
          <Route path="/teacher/lessons/:id" element={<RequireAuth teacher><LessonEditPage /></RequireAuth>} />
          <Route path="/teacher/tasks/:id" element={<RequireAuth teacher><TaskEditPage /></RequireAuth>} />

          <Route path="*" element={<p>Страница не найдена</p>} />
        </Routes>
      </main>
    </>
  )
}
