import { Link, useParams } from 'react-router-dom'
import { useFetch } from '../api'
import Markdown from '../components/Markdown'
import type { Lesson, Progress } from '../types'

export default function LessonPage() {
  const { id } = useParams()
  const { data: lesson, error } = useFetch<Lesson>(`/lessons/${id}`)
  const { data: progress } = useFetch<Progress>(lesson ? `/courses/${lesson.courseId}/progress` : null)

  if (error) return <p className="error">{error}</p>
  if (!lesson) return <p className="muted">Загрузка...</p>

  const solved = new Set(progress?.solvedTaskIds ?? [])

  return (
    <>
      <Link to={`/courses/${lesson.courseId}`} className="back">← К курсу</Link>
      <h1>{lesson.title}</h1>

      <div className="card">
        {lesson.content ? <Markdown text={lesson.content} /> : <p className="muted">Теория пока не добавлена.</p>}
      </div>

      <h2>Задания</h2>
      {lesson.tasks.length === 0 && <p className="muted">К этому уроку нет заданий.</p>}
      <ul className="list">
        {lesson.tasks.map((t) => (
          <li key={t.id}>
            <Link to={`/tasks/${t.id}`}>{t.title}</Link>
            {solved.has(t.id) && <span className="badge badge-passed">Решено</span>}
          </li>
        ))}
      </ul>
    </>
  )
}
