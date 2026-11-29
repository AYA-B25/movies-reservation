import { CURRENCY } from './config'

// The backend sends local date-times without a time zone, e.g. 2026-12-01T20:00:00.
// Fractions of a second are removed because not every browser can read them.
function toDate(value) {
  return new Date(value.split('.')[0])
}

export function formatDateTime(value) {
  if (!value) return '—'
  const date = toDate(value)
  return `${formatDay(date)} · ${formatTime(value)}`
}

export function formatDay(date) {
  return date.toLocaleDateString('en-GB', {
    weekday: 'short',
    day: 'numeric',
    month: 'short',
    year: 'numeric',
  })
}

export function formatTime(value) {
  return toDate(value).toLocaleTimeString('en-GB', { hour: '2-digit', minute: '2-digit' })
}

export function dayOf(value) {
  return formatDay(toDate(value))
}

export function isUpcoming(value) {
  return toDate(value) > new Date()
}

export function formatPrice(amount) {
  const text = Number(amount ?? 0).toFixed(2)
  return CURRENCY ? `${text} ${CURRENCY}` : text
}

export function formatDuration(minutes) {
  const hours = Math.floor(minutes / 60)
  const rest = minutes % 60
  if (!hours) return `${rest} min`
  return rest ? `${hours}h ${rest}min` : `${hours}h`
}

// Today in the yyyy-mm-dd format used by date inputs.
export function today() {
  const now = new Date()
  const month = String(now.getMonth() + 1).padStart(2, '0')
  const day = String(now.getDate()).padStart(2, '0')
  return `${now.getFullYear()}-${month}-${day}`
}
