import { Link, useParams } from 'react-router-dom'
import { useFetch } from '../api'
import { useAuth } from '../auth'
import type { CourseDetails, Progress } from '../types'

export default function CoursePage() {
  const { id } = useParams()
  const { user } = useAuth()
  const { data: course, error } = useFetch<CourseDetails>(`/courses/${id}`)
  const { data: progress } = useFetch<Progress>(user ? `/courses/${id}/progress` : null)

  if (error) return <p className="error">{error}</p>
  if (!course) return <p className="muted">Загрузка...</p>

  const isOwner = user?.id === course.teacherId
  const percent = progress && progress.totalTasks > 0
    ? Math.round((progress.solvedTasks / progress.totalTasks) * 100)
    : 0

  return (
    <>
      <div className="page-title">
        <h1>{course.title}</h1>
        {isOwner && (
          <div className="actions">
            <Link className="btn btn-secondary" to={`/teacher/courses/${course.id}/results`}>Результаты студентов</Link>
            <Link className="btn" to={`/teacher/courses/${course.id}`}>Редактировать</Link>
          </div>
        )}
      </div>
      <p className="muted">Преподаватель: {course.teacherName}</p>
      {course.description && <p>{course.description}</p>}

      {progress && progress.totalTasks > 0 && (
        <div className="card progress-card">
          <div>
            Решено заданий: <b>{progress.solvedTasks}</b> из {progress.totalTasks}
          </div>
          <div className="progress">
            <div className="progress-bar" style={{ width: `${percent}%` }} />
          </div>
        </div>
      )}

      <h2>Уроки</h2>
      {course.lessons.length === 0 && <p className="muted">В курсе пока нет уроков.</p>}
      {!user && course.lessons.length > 0 && (
        <p className="muted">
          <Link to="/login" state={{ from: `/courses/${course.id}` }}>Войдите</Link>, чтобы открыть уроки.
        </p>
      )}
      <ol className="list">
        {course.lessons.map((l) => (
          <li key={l.id}>
            {user ? <Link to={`/lessons/${l.id}`}>{l.title}</Link> : l.title}
          </li>
        ))}
      </ol>
    </>
  )
}
