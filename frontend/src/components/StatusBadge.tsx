import type { SubmissionStatus } from '../types'

const LABELS: Record<SubmissionStatus, string> = {
  PASSED: 'Решено',
  FAILED: 'Неверный ответ',
  ERROR: 'Ошибка выполнения',
  TIMEOUT: 'Превышено время',
}

export default function StatusBadge({ status }: { status: SubmissionStatus }) {
  return <span className={`badge badge-${status.toLowerCase()}`}>{LABELS[status]}</span>
}
