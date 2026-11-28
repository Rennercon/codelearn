import { useEffect, useState, type FormEvent } from 'react'
import { Link, useNavigate, useParams } from 'react-router-dom'
import { api, useFetch } from '../../api'
import Markdown from '../../components/Markdown'
import type { Lesson, Task } from '../../types'

export default function LessonEditPage() {
  const { id } = useParams()
  const navigate = useNavigate()
  const { data: lesson, error, reload } = useFetch<Lesson>(`/lessons/${id}`)

  const [title, setTitle] = useState('')
  const [content, setContent] = useState('')
  const [position, setPosition] = useState(1)
  const [preview, setPreview] = useState(false)
  const [taskTitle, setTaskTitle] = useState('')
  const [message, setMessage] = useState('')
  const [formError, setFormError] = useState('')

  useEffect(() => {
    if (lesson) {
      setTitle(lesson.title)
      setContent(lesson.content ?? '')
      setPosition(lesson.position)
    }
  }, [lesson])

  async function handleSave(e: FormEvent) {
    e.preventDefault()
    setFormError('')
    setMessage('')
    try {
      await api(`/lessons/${id}`, 'PUT', { title, content, position })
      setMessage('Сохранено')
      reload()
    } catch (err) {
      setFormError((err as Error).message)
    }
  }

  async function handleDelete() {
    if (!lesson || !confirm('Удалить урок вместе с заданиями?')) return
    try {
      await api(`/lessons/${id}`, 'DELETE')
      navigate(`/teacher/courses/${lesson.courseId}`)
    } catch (err) {
      setFormError((err as Error).message)
    }
  }

  async function handleAddTask(e: FormEvent) {
    e.preventDefault()
    try {
      const task = await api<Task>(`/lessons/${id}/tasks`, 'POST', { title: taskTitle, description: '', starterCode: '' })
      navigate(`/teacher/tasks/${task.id}`)
    } catch (err) {
      setFormError((err as Error).message)
    }
  }

  if (error) return <p className="error">{error}</p>
  if (!lesson) return <p className="muted">Загрузка...</p>

  return (
    <>
      <Link to={`/teacher/courses/${lesson.courseId}`} className="back">← К курсу</Link>
      <h1>Редактирование урока</h1>

      <form className="card form" onSubmit={handleSave}>
        <div className="row">
          <label className="grow">
            Название
            <input value={title} onChange={(e) => setTitle(e.target.value)} required maxLength={200} />
          </label>
          <label>
            Порядок
            <input type="number" min={0} value={position} onChange={(e) => setPosition(Number(e.target.value))} className="small-input" />
          </label>
        </div>

        <div className="tabs">
          <button type="button" className={!preview ? 'tab active' : 'tab'} onClick={() => setPreview(false)}>Текст</button>
          <button type="button" className={preview ? 'tab active' : 'tab'} onClick={() => setPreview(true)}>Просмотр</button>
          <span className="hint">Поддерживается Markdown: # заголовок, **жирный**, `код`, блоки ```</span>
        </div>
        {preview ? (
          <div className="preview"><Markdown text={content} /></div>
        ) : (
          <textarea value={content} onChange={(e) => setContent(e.target.value)} rows={16} className="mono" />
        )}

        {formError && <p className="error">{formError}</p>}
        {message && <p className="success">{message}</p>}
        <div className="actions">
          <button className="btn">Сохранить</button>
          <Link className="btn btn-secondary" to={`/lessons/${id}`}>Как видит студент</Link>
          <button type="button" className="btn btn-danger" onClick={handleDelete}>Удалить урок</button>
        </div>
      </form>

      <h2>Задания</h2>
      {lesson.tasks.length === 0 && <p className="muted">Заданий пока нет.</p>}
      <ul className="list">
        {lesson.tasks.map((t) => (
          <li key={t.id}>
            <Link to={`/teacher/tasks/${t.id}`}>{t.title}</Link>
          </li>
        ))}
      </ul>

      <form className="inline-form" onSubmit={handleAddTask}>
        <input placeholder="Название нового задания" value={taskTitle}
               onChange={(e) => setTaskTitle(e.target.value)} required maxLength={200} />
        <button className="btn">Добавить задание</button>
      </form>
    </>
  )
}
