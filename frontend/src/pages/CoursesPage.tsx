import { Link } from 'react-router-dom'
import { useFetch } from '../api'
import { useAuth } from '../auth'
import type { Course } from '../types'

export default function CoursesPage() {
  const { user } = useAuth()
  const { data: courses, error } = useFetch<Course[]>('/courses')

  if (error) return <p className="error">{error}</p>
  if (!courses) return <p className="muted">Загрузка...</p>

  return (
    <>
      <div className="page-title">
        <h1>Курсы</h1>
        {user?.role === 'TEACHER' && <Link className="btn" to="/teacher/courses/new">Создать курс</Link>}
      </div>

      {courses.length === 0 && <p className="muted">Пока нет ни одного курса.</p>}

      <div className="grid">
        {courses.map((c) => (
          <Link key={c.id} to={`/courses/${c.id}`} className="card course-card">
            <h2>{c.title}</h2>
            {c.description && <p>{c.description}</p>}
            <p className="muted">
              {c.teacherName} · уроков: {c.lessonCount}
            </p>
          </Link>
        ))}
      </div>
    </>
  )
}
