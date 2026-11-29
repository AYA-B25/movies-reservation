import { useCallback, useState } from 'react'
import { adminApi } from '../../api'
import { ErrorMessage, Loading } from '../../components/Feedback'
import { formatDateTime, formatPrice } from '../../format'
import { useFetch } from '../../hooks/useFetch'
import { DataTable } from './AdminParts'

export default function Reports() {
  const [from, setFrom] = useState('')
  const [to, setTo] = useState('')
  const summary = useFetch(adminApi.summary)
  const revenue = useFetch(adminApi.revenueByMovie)
  const occupancy = useFetch(
    useCallback(() => adminApi.occupancy({ from, to }), [from, to]),
  )

  const stats = summary.data && [
    ['Total revenue', formatPrice(summary.data.totalRevenue)],
    ['Seats sold', summary.data.seatsSold],
    ['Confirmed reservations', summary.data.confirmedReservations],
    ['Cancelled reservations', summary.data.cancelledReservations],
  ]

  return (
    <>
      <ErrorMessage error={summary.error} onRetry={summary.reload} />
      {summary.loading && !stats && <Loading />}
      {stats && (
        <div className="stats">
          {stats.map(([name, value]) => (
            <div key={name} className="panel stat">
              <span className="muted">{name}</span>
              <strong>{value}</strong>
            </div>
          ))}
        </div>
      )}

      <h2>Revenue by movie</h2>
      <DataTable
        query={revenue}
        rowKey="movieId"
        emptyText="No sales yet."
        columns={[
          ['Movie', (row) => row.title],
          ['Reservations', (row) => row.reservationCount],
          ['Seats sold', (row) => row.seatsSold],
          ['Revenue', (row) => <span className="gold">{formatPrice(row.revenue)}</span>],
        ]}
      />

      <div className="section-head">
        <h2>Occupancy</h2>
        <div className="filters">
          <label className="field">
            From
            <input type="date" value={from} onChange={(e) => setFrom(e.target.value)} />
          </label>
          <label className="field">
            To
            <input type="date" value={to} min={from} onChange={(e) => setTo(e.target.value)} />
          </label>
        </div>
      </div>
      <p className="muted small">Without dates, the next 30 days are shown.</p>
      <DataTable
        query={occupancy}
        rowKey="showtimeId"
        emptyText="No showtimes in this period."
        columns={[
          ['Movie', (row) => row.movieTitle],
          ['Theater', (row) => row.theaterName],
          ['Showtime', (row) => formatDateTime(row.startTime)],
          ['Seats', (row) => `${row.reservedSeats} / ${row.capacity}`],
          [
            'Occupancy',
            (row) => (
              <div className="meter">
                <span>
                  <i style={{ width: `${Math.min(row.occupancyRate, 100)}%` }} />
                </span>
                {row.occupancyRate}%
              </div>
            ),
          ],
        ]}
      />
    </>
  )
}
