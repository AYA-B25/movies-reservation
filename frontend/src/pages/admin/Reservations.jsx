import { useCallback, useState } from 'react'
import { adminApi } from '../../api'
import { formatDateTime, formatPrice } from '../../format'
import { useFetch } from '../../hooks/useFetch'
import { DataTable } from './AdminParts'

const SORTS = [
  ['createdAt,desc', 'Newest first'],
  ['createdAt,asc', 'Oldest first'],
  ['totalPrice,desc', 'Highest total'],
  ['totalPrice,asc', 'Lowest total'],
]

export default function Reservations() {
  const [filters, setFilters] = useState({ status: '', sort: SORTS[0][0], page: 0 })
  const reservations = useFetch(
    useCallback(() => adminApi.reservations({ ...filters, size: 20 }), [filters]),
  )
  const page = reservations.data

  // A new filter or sort order starts again at the first page.
  const change = (name) => (event) =>
    setFilters({ ...filters, [name]: event.target.value, page: 0 })

  return (
    <>
      <div className="section-head">
        <h2>All reservations</h2>
        <div className="filters">
          <label className="field">
            Status
            <select value={filters.status} onChange={change('status')}>
              <option value="">All</option>
              <option value="CONFIRMED">Confirmed</option>
              <option value="CANCELLED">Cancelled</option>
            </select>
          </label>
          <label className="field">
            Sort
            <select value={filters.sort} onChange={change('sort')}>
              {SORTS.map(([value, name]) => (
                <option key={value} value={value}>
                  {name}
                </option>
              ))}
            </select>
          </label>
        </div>
      </div>

      <DataTable
        query={reservations}
        rows={page?.content}
        emptyText="No reservations found."
        columns={[
          ['#', (r) => r.id],
          ['User', (r) => r.userEmail],
          ['Movie', (r) => r.movieTitle],
          ['Showtime', (r) => formatDateTime(r.startTime)],
          ['Seats', (r) => r.seatCount],
          ['Total', (r) => <span className="gold">{formatPrice(r.totalPrice)}</span>],
          [
            'Status',
            (r) => (
              <span className={`badge ${r.status === 'CANCELLED' ? 'off' : 'on'}`}>
                {r.status === 'CANCELLED' ? 'Cancelled' : 'Confirmed'}
              </span>
            ),
          ],
          ['Booked on', (r) => formatDateTime(r.createdAt)],
        ]}
      />

      {page?.totalPages > 1 && (
        <div className="pagination">
          <button
            type="button"
            className="btn btn-ghost btn-small"
            disabled={page.page === 0 || reservations.loading}
            onClick={() => setFilters({ ...filters, page: page.page - 1 })}
          >
            Previous
          </button>
          <span className="muted">
            Page {page.page + 1} of {page.totalPages}
          </span>
          <button
            type="button"
            className="btn btn-ghost btn-small"
            disabled={page.page + 1 >= page.totalPages || reservations.loading}
            onClick={() => setFilters({ ...filters, page: page.page + 1 })}
          >
            Next
          </button>
        </div>
      )}
    </>
  )
}
