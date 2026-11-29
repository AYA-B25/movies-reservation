import { API_URL } from '../config'

let token = null
let onUnauthorized = () => {}

export function setToken(value) {
  token = value
}

// Called when the server rejects the token (expired or invalid).
export function setUnauthorizedHandler(handler) {
  onUnauthorized = handler
}

export class ApiError extends Error {
  constructor(message, status) {
    super(message)
    this.status = status
  }
}

function toQuery(params = {}) {
  const query = new URLSearchParams()
  Object.entries(params).forEach(([key, value]) => {
    if (value !== undefined && value !== null && value !== '') query.set(key, value)
  })
  const text = query.toString()
  return text ? `?${text}` : ''
}

export async function request(path, { method = 'GET', body, params } = {}) {
  const sentToken = token
  const headers = {}
  if (body !== undefined) headers['Content-Type'] = 'application/json'
  if (sentToken) headers.Authorization = `Bearer ${sentToken}`

  let response
  try {
    response = await fetch(API_URL + path + toQuery(params), {
      method,
      headers,
      body: body === undefined ? undefined : JSON.stringify(body),
    })
  } catch {
    throw new ApiError('Cannot reach the server. Check that the backend is running.', 0)
  }

  const data = response.status === 204 ? null : await response.json().catch(() => null)

  if (!response.ok) {
    if (response.status === 401 && sentToken && sentToken === token) onUnauthorized()
    throw new ApiError(data?.message || `Request failed (${response.status})`, response.status)
  }
  return data
}
