import { useCallback, useEffect, useState } from 'react'

const TOKEN_KEY = 'token'

export function getToken() {
  return localStorage.getItem(TOKEN_KEY)
}

export function setToken(token: string | null) {
  if (token) {
    localStorage.setItem(TOKEN_KEY, token)
  } else {
    localStorage.removeItem(TOKEN_KEY)
  }
}

export async function api<T>(path: string, method = 'GET', body?: unknown): Promise<T> {
  const headers: Record<string, string> = {}
  const token = getToken()
  if (token) {
    headers['Authorization'] = `Bearer ${token}`
  }
  if (body !== undefined) {
    headers['Content-Type'] = 'application/json'
  }

  const res = await fetch('/api' + path, {
    method,
    headers,
    body: body !== undefined ? JSON.stringify(body) : undefined,
  })

  if (!res.ok) {
    let message = `Ошибка ${res.status}`
    if (res.status === 401) message = 'Нужно войти в систему'
    if (res.status === 403) message = 'Нет доступа'
    try {
      const data = await res.json()
      if (data.message && !data.message.startsWith('Validation failed')) {
        message = data.message
      }
    } catch {
      // тело ответа пустое
    }
    throw new Error(message)
  }

  if (res.status === 204) {
    return undefined as T
  }
  return res.json()
}

// загрузка данных для страницы: data, ошибка и функция для повторной загрузки
export function useFetch<T>(path: string | null) {
  const [data, setData] = useState<T | null>(null)
  const [error, setError] = useState<string | null>(null)

  const load = useCallback(() => {
    if (!path) return
    api<T>(path)
      .then((d) => {
        setData(d)
        setError(null)
      })
      .catch((e: Error) => setError(e.message))
  }, [path])

  useEffect(() => {
    load()
  }, [load])

  return { data, error, reload: load }
}
