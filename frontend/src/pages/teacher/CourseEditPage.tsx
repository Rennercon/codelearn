import { useEffect, useState, type FormEvent } from 'react'
import { Link, useNavigate, useParams } from 'react-router-dom'
import { api, useFetch } from '../../api'
import type { Course, CourseDetails, Lesson } from '../../types'

export default function CourseEditPage() {
  const { id } = useParams()
  const navigate = useNavigate()
  const isNew = !id
  const { data: course, error, reload } = useFetch<CourseDetails>(isNew ? null : `/courses/${id}`)

  const [title, setTitle] = useState('')
  const [description, setDescription] = useState('')
  const [lessonTitle, setLessonTitle] = useState('')
  const [message, setMessage] = useState('')
  const [formError, setFormError] = useState('')

  useEffect(() => {
    if (course) {
      setTitle(course.title)
      setDescription(course.description ?? '')
    }
  }, [course])

  async function handleSave(e: FormEvent) {
    e.preventDefault()
    setFormError('')
    setMessage('')
    try {
      if (isNew) {
        const created = await api<Course>('/courses', 'POST', { title, description })
        navigate(`/teacher/courses/${created.id}`, { replace: true })
      } else {
        await api(`/courses/${id}`, 'PUT', { title, description })
        setMessage('Сохранено')
        reload()
      }
    } catch (err) {
      setFormError((err as Error).message)
    }
  }

  async function handleDelete() {
    if (!confirm('Удалить курс вместе со всеми уроками и заданиями?')) return
    try {
      await api(`/courses/${id}`, 'DELETE')
      navigate('/')
    } catch (err) {
      setFormError((err as Error).message)
    }
  }

  async function handleAddLesson(e: FormEvent) {
    e.preventDefault()
    if (!course) return
    try {
      const lesson = await api<Lesson>(`/courses/${id}/lessons`, 'POST', {
        title: lessonTitle,
        content: '',
        position: course.lessons.length + 1,
      })
      navigate(`/teacher/lessons/${lesson.id}`)
    } catch (err) {
      setFormError((err as Error).message)
    }
  }

  if (error) return <p className="error">{error}</p>
  if (!isNew && !course) return <p className="muted">Загрузка...</p>

  return (
    <>
      {!isNew && <Link to={`/courses/${id}`} className="back">← К курсу</Link>}
      <h1>{isNew ? 'Новый курс' : 'Редактирование курса'}</h1>

      <form className="card form" onSubmit={handleSave}>
        <label>
          Название
          <input value={title} onChange={(e) => setTitle(e.target.value)} required maxLength={200} />
        </label>
        <label>
          Описание
          <textarea value={description} onChange={(e) => setDescription(e.target.value)} rows={3} />
        </label>
        {formError && <p className="error">{formError}</p>}
        {message && <p className="success">{message}</p>}
        <div className="actions">
          <button className="btn">{isNew ? 'Создать' : 'Сохранить'}</button>
          {!isNew && <button type="button" className="btn btn-danger" onClick={handleDelete}>Удалить курс</button>}
        </div>
      </form>

      {course && (
        <>
          <h2>Уроки</h2>
          {course.lessons.length === 0 && <p className="muted">Уроков пока нет.</p>}
          <ol className="list">
            {course.lessons.map((l) => (
              <li key={l.id}>
                <Link to={`/teacher/lessons/${l.id}`}>{l.title}</Link>
              </li>
            ))}
          </ol>

          <form className="inline-form" onSubmit={handleAddLesson}>
            <input placeholder="Название нового урока" value={lessonTitle}
                   onChange={(e) => setLessonTitle(e.target.value)} required maxLength={200} />
            <button className="btn">Добавить урок</button>
          </form>
        </>
      )}
    </>
  )
}
