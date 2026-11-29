import { Link } from 'react-router-dom'
import { api } from '../api'
import { Empty, ErrorMessage, Loading } from '../components/Feedback'
import { formatDateTime, formatPrice, isUpcoming } from '../format'
import { useAction } from '../hooks/useAction'
import { useFetch } from '../hooks/useFetch'

export default function MyReservations() {
  const reservations = useFetch(api.myReservations)
  const action = useAction()

  async function cancel(reservation) {
    const seats = reservation.seats.join(', ')
    if (!window.confirm(`Cancel your reservation for ${reservation.movieTitle} (${seats})?`)) return
    await action.run(() => api.cancelReservation(reservation.id))
    reservations.reload()
  }

  return (
    <section className="section narrow">
      <h2>My reservations</h2>
      <ErrorMessage error={reservations.error} onRetry={reservations.reload} />
      <ErrorMessage error={action.error} />
      {reservations.loading && !reservations.data && <Loading />}
      {reservations.data?.length === 0 && (
        <Empty>
          You have no reservations yet. <Link to="/">Find a movie</Link>
        </Empty>
      )}

      {reservations.data?.map((reservation) => {
        const cancelled = reservation.status === 'CANCELLED'
        const upcoming = isUpcoming(reservation.startTime)
        return (
          <article key={reservation.id} className={`ticket ${cancelled ? 'cancelled' : ''}`}>
            <div className="ticket-info">
              <h3>{reservation.movieTitle}</h3>
              <p className="muted">{formatDateTime(reservation.startTime)}</p>
              <p>Seats {reservation.seats.join(', ')}</p>
              {cancelled && (
                <p className="muted small">
                  Cancelled on {formatDateTime(reservation.cancelledAt)}
                </p>
              )}
            </div>
            <div className="ticket-side">
              <span className={`badge ${cancelled ? 'off' : upcoming ? 'on' : ''}`}>
                {cancelled ? 'Cancelled' : upcoming ? 'Upcoming' : 'Past'}
              </span>
              <strong className="gold">{formatPrice(reservation.totalPrice)}</strong>
              {!cancelled && upcoming && (
                <button
                  type="button"
                  className="btn btn-ghost btn-small"
                  disabled={action.busy}
                  onClick={() => cancel(reservation)}
                >
                  Cancel
                </button>
              )}
            </div>
          </article>
        )
      })}
    </section>
  )
}
