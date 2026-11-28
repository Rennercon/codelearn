import { useEffect, useState, type FormEvent } from 'react'
import { Link, useNavigate, useParams } from 'react-router-dom'
import { api, useFetch } from '../../api'
import CodeEditor from '../../components/CodeEditor'
import type { Task, TestCase } from '../../types'

export default function TaskEditPage() {
  const { id } = useParams()
  const navigate = useNavigate()
  const { data: task, error, reload } = useFetch<Task>(`/tasks/${id}`)
  const { data: tests, reload: reloadTests } = useFetch<TestCase[]>(`/tasks/${id}/tests`)

  const [title, setTitle] = useState('')
  const [description, setDescription] = useState('')
  const [starterCode, setStarterCode] = useState('')
  const [input, setInput] = useState('')
  const [expected, setExpected] = useState('')
  const [message, setMessage] = useState('')
  const [formError, setFormError] = useState('')

  useEffect(() => {
    if (task) {
      setTitle(task.title)
      setDescription(task.description ?? '')
      setStarterCode(task.starterCode ?? '')
    }
  }, [task])

  async function handleSave(e: FormEvent) {
    e.preventDefault()
    setFormError('')
    setMessage('')
    try {
      await api(`/tasks/${id}`, 'PUT', { title, description, starterCode })
      setMessage('Сохранено')
      reload()
    } catch (err) {
      setFormError((err as Error).message)
    }
  }

  async function handleDelete() {
    if (!task || !confirm('Удалить задание?')) return
    try {
      await api(`/tasks/${id}`, 'DELETE')
      navigate(`/teacher/lessons/${task.lessonId}`)
    } catch (err) {
      setFormError((err as Error).message)
    }
  }

  async function handleAddTest(e: FormEvent) {
    e.preventDefault()
    try {
      await api(`/tasks/${id}/tests`, 'POST', { input, expectedOutput: expected })
      setInput('')
      setExpected('')
      reloadTests()
    } catch (err) {
      setFormError((err as Error).message)
    }
  }

  async function handleDeleteTest(testId: number) {
    if (!confirm('Удалить тест?')) return
    await api(`/tests/${testId}`, 'DELETE')
    reloadTests()
  }

  if (error) return <p className="error">{error}</p>
  if (!task) return <p className="muted">Загрузка...</p>

  return (
    <>
      <Link to={`/teacher/lessons/${task.lessonId}`} className="back">← К уроку</Link>
      <h1>Редактирование задания</h1>

      <form className="card form" onSubmit={handleSave}>
        <label>
          Название
          <input value={title} onChange={(e) => setTitle(e.target.value)} required maxLength={200} />
        </label>
        <label>
          Условие (Markdown)
          <textarea value={description} onChange={(e) => setDescription(e.target.value)} rows={6} />
        </label>
        <div>
          <span className="label">Заготовка кода для студента</span>
          <CodeEditor value={starterCode} onChange={setStarterCode} height="180px" />
        </div>
        {formError && <p className="error">{formError}</p>}
        {message && <p className="success">{message}</p>}
        <div className="actions">
          <button className="btn">Сохранить</button>
          <Link className="btn btn-secondary" to={`/tasks/${id}`}>Попробовать решить</Link>
          <button type="button" className="btn btn-danger" onClick={handleDelete}>Удалить задание</button>
        </div>
      </form>

      <h2>Тесты</h2>
      <p className="muted">
        Программа получает входные данные через input(), её вывод сравнивается с ожидаемым
        (пробелы в конце строк не учитываются).
      </p>

      {tests && tests.length === 0 && <p className="muted">Тестов пока нет — без них задание нельзя проверить.</p>}
      {tests && tests.length > 0 && (
        <table className="table">
          <thead>
            <tr><th>#</th><th>Входные данные</th><th>Ожидаемый вывод</th><th /></tr>
          </thead>
          <tbody>
            {tests.map((t, i) => (
              <tr key={t.id}>
                <td>{i + 1}</td>
                <td><pre>{t.input || '(пусто)'}</pre></td>
                <td><pre>{t.expectedOutput}</pre></td>
                <td><button className="btn-link danger" onClick={() => handleDeleteTest(t.id)}>Удалить</button></td>
              </tr>
            ))}
          </tbody>
        </table>
      )}

      <form className="card form" onSubmit={handleAddTest}>
        <h3>Новый тест</h3>
        <div className="row">
          <label className="grow">
            Входные данные
            <textarea value={input} onChange={(e) => setInput(e.target.value)} rows={4} className="mono" />
          </label>
          <label className="grow">
            Ожидаемый вывод
            <textarea value={expected} onChange={(e) => setExpected(e.target.value)} rows={4} className="mono" required />
          </label>
        </div>
        <div className="actions">
          <button className="btn">Добавить тест</button>
        </div>
      </form>
    </>
  )
}
