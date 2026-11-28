import { useState, type FormEvent } from 'react'
import { Link, useNavigate } from 'react-router-dom'
import { useFetch } from '../api'
import { useAuth } from '../auth'
import type { Role } from '../types'

export default function RegisterPage() {
  const { register } = useAuth()
  const navigate = useNavigate()
  const [name, setName] = useState('')
  const [email, setEmail] = useState('')
  const [password, setPassword] = useState('')
  const [role, setRole] = useState<Role>('STUDENT')
  const [error, setError] = useState('')
  const { data: settings } = useFetch<{ allowTeacherRegistration: boolean }>('/auth/settings')

  async function handleSubmit(e: FormEvent) {
    e.preventDefault()
    setError('')
    try {
      await register(name, email, password, role)
      navigate('/')
    } catch (err) {
      setError((err as Error).message)
    }
  }

  return (
    <form className="card form auth-form" onSubmit={handleSubmit}>
      <h1>Регистрация</h1>
      <label>
        Имя
        <input value={name} onChange={(e) => setName(e.target.value)} required maxLength={100} />
      </label>
      <label>
        Email
        <input type="email" value={email} onChange={(e) => setEmail(e.target.value)} required />
      </label>
      <label>
        Пароль
        <input type="password" value={password} onChange={(e) => setPassword(e.target.value)} required minLength={6} />
        <span className="hint">Не меньше 6 символов</span>
      </label>
      {settings?.allowTeacherRegistration && (
        <label>
          Я
          <select value={role} onChange={(e) => setRole(e.target.value as Role)}>
            <option value="STUDENT">Студент</option>
            <option value="TEACHER">Преподаватель</option>
          </select>
        </label>
      )}
      {error && <p className="error">{error}</p>}
      <button className="btn">Зарегистрироваться</button>
      <p className="muted">
        Уже есть аккаунт? <Link to="/login">Войти</Link>
      </p>
    </form>
  )
}
