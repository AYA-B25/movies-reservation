import { request } from './client'

// One function per backend endpoint.
export const api = {
  login: (body) => request('/api/auth/login', { method: 'POST', body }),
  register: (body) => request('/api/auth/register', { method: 'POST', body }),

  genres: () => request('/api/genres'),
  movies: (params) => request('/api/movies', { params }),
  movie: (id) => request(`/api/movies/${id}`),
  showtimes: (movieId, date) => request(`/api/movies/${movieId}/showtimes`, { params: { date } }),
  seats: (showtimeId) => request(`/api/showtimes/${showtimeId}/seats`),

  reserve: (showtimeId, seatIds) =>
    request('/api/reservations', { method: 'POST', body: { showtimeId, seatIds } }),
  myReservations: () => request('/api/reservations/me'),
  cancelReservation: (id) => request(`/api/reservations/${id}/cancel`, { method: 'POST' }),
}

// Create, update and delete work the same way for every admin resource.
function resource(name) {
  const base = `/api/admin/${name}`
  return {
    list: (params) => request(base, { params }),
    get: (id) => request(`${base}/${id}`),
    save: (id, body) =>
      id
        ? request(`${base}/${id}`, { method: 'PUT', body })
        : request(base, { method: 'POST', body }),
    remove: (id) => request(`${base}/${id}`, { method: 'DELETE' }),
  }
}

export const adminApi = {
  movies: resource('movies'),
  genres: resource('genres'),
  theaters: resource('theaters'),
  showtimes: resource('showtimes'),
  reservations: (params) => request('/api/admin/reservations', { params }),
  summary: () => request('/api/admin/reports/summary'),
  revenueByMovie: () => request('/api/admin/reports/movies'),
  occupancy: (params) => request('/api/admin/reports/occupancy', { params }),
}
