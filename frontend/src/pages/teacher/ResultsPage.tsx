import { Link, useParams } from 'react-router-dom'
import { useFetch } from '../../api'
import type { CourseDetails, StudentResult } from '../../types'

export default function ResultsPage() {
  const { id } = useParams()
  const { data: course } = useFetch<CourseDetails>(`/courses/${id}`)
  const { data: results, error } = useFetch<StudentResult[]>(`/courses/${id}/results`)

  if (error) return <p className="error">{error}</p>
  if (!results || !course) return <p className="muted">Загрузка...</p>

  return (
    <>
      <Link to={`/courses/${id}`} className="back">← К курсу</Link>
      <h1>Результаты: {course.title}</h1>

      {results.length === 0 ? (
        <p className="muted">Студенты ещё не отправляли решения.</p>
      ) : (
        <table className="table">
          <thead>
            <tr><th>Студент</th><th>Email</th><th>Решено заданий</th></tr>
          </thead>
          <tbody>
            {results.map((r) => (
              <tr key={r.userId}>
                <td>{r.name}</td>
                <td>{r.email}</td>
                <td>{r.solvedTasks} из {r.totalTasks}</td>
              </tr>
            ))}
          </tbody>
        </table>
      )}
    </>
  )
}
