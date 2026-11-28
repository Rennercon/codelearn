import { useEffect, useState } from 'react'
import { Link, useParams } from 'react-router-dom'
import { api, useFetch } from '../api'
import CodeEditor from '../components/CodeEditor'
import Markdown from '../components/Markdown'
import StatusBadge from '../components/StatusBadge'
import type { Submission, SubmitResponse, Task } from '../types'

export default function TaskPage() {
  const { id } = useParams()
  const { data: task, error } = useFetch<Task>(`/tasks/${id}`)
  const { data: history, reload: reloadHistory } = useFetch<Submission[]>(`/tasks/${id}/submissions`)
  const [code, setCode] = useState('')
  const [result, setResult] = useState<SubmitResponse | null>(null)
  const [checking, setChecking] = useState(false)
  const [submitError, setSubmitError] = useState('')
  const [codeLoaded, setCodeLoaded] = useState(false)

  // в редактор кладём последнюю попытку, если её нет - заготовку из задания
  useEffect(() => {
    if (codeLoaded || !task || !history) return
    setCode(history.length > 0 ? history[0].code : task.starterCode ?? '')
    setCodeLoaded(true)
  }, [task, history, codeLoaded])

  async function handleSubmit() {
    setChecking(true)
    setSubmitError('')
    setResult(null)
    try {
      const res = await api<SubmitResponse>(`/tasks/${id}/submissions`, 'POST', { code })
      setResult(res)
      reloadHistory()
    } catch (err) {
      setSubmitError((err as Error).message)
    } finally {
      setChecking(false)
    }
  }

  if (error) return <p className="error">{error}</p>
  if (!task) return <p className="muted">Загрузка...</p>

  return (
    <>
      <Link to={`/lessons/${task.lessonId}`} className="back">← К уроку</Link>
      <h1>{task.title}</h1>

      <div className="task-layout">
        <div>
          <div className="card">
            {task.description ? <Markdown text={task.description} /> : <p className="muted">Без описания</p>}
          </div>

          {result && (
            <div className="card">
              <div className="result-head">
                <StatusBadge status={result.status} />
                <span>Пройдено тестов: {result.passedTests} из {result.totalTests}</span>
              </div>
              {result.results.map((r) => (
                <details key={r.number} className={`test ${r.passed ? 'test-ok' : 'test-fail'}`} open={!r.passed && r.number === result.results.find((x) => !x.passed)?.number}>
                  <summary>Тест {r.number}: {r.passed ? 'пройден' : 'не пройден'}</summary>
                  <div className="test-body">
                    <div><span className="muted">Входные данные</span><pre>{r.input || '(пусто)'}</pre></div>
                    <div><span className="muted">Ожидалось</span><pre>{r.expected}</pre></div>
                    <div><span className="muted">Ваш вывод</span><pre>{r.actual || '(пусто)'}</pre></div>
                    {r.error && <div><span className="muted">Ошибка</span><pre className="error-text">{r.error}</pre></div>}
                  </div>
                </details>
              ))}
            </div>
          )}

          {history && history.length > 0 && (
            <div className="card">
              <h3>Мои попытки</h3>
              <table className="table">
                <tbody>
                  {history.slice(0, 10).map((s) => (
                    <tr key={s.id}>
                      <td>{new Date(s.createdAt).toLocaleString('ru-RU')}</td>
                      <td><StatusBadge status={s.status} /></td>
                      <td>{s.passedTests}/{s.totalTests}</td>
                      <td><button className="btn-link" onClick={() => setCode(s.code)}>Загрузить код</button></td>
                    </tr>
                  ))}
                </tbody>
              </table>
            </div>
          )}
        </div>

        <div>
          <CodeEditor value={code} onChange={setCode} />
          {submitError && <p className="error">{submitError}</p>}
          <button className="btn submit-btn" onClick={handleSubmit} disabled={checking || !code.trim()}>
            {checking ? 'Проверка...' : 'Отправить на проверку'}
          </button>
        </div>
      </div>
    </>
  )
}
