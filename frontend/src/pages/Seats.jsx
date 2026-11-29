import { Fragment, useCallback, useState } from 'react'
import { Link, useLocation, useNavigate, useParams } from 'react-router-dom'
import { api } from '../api'
import { useAuth } from '../auth/AuthContext'
import Brand from '../components/Brand'
import { ErrorMessage, Loading } from '../components/Feedback'
import Steps from '../components/Steps'
import { formatDateTime, formatPrice } from '../format'
import { useAction } from '../hooks/useAction'
import { useFetch } from '../hooks/useFetch'

// The selection is saved so that it survives the trip to the login page.
function readSelection(key) {
  try {
    return JSON.parse(sessionStorage.getItem(key)) ?? []
  } catch {
    return []
  }
}

function saveSelection(key, ids) {
  try {
    sessionStorage.setItem(key, JSON.stringify(ids))
  } catch {
    // without storage the selection is only kept on this page
  }
}

function groupByRow(seats) {
  const rows = new Map()
  seats.forEach((seat) => {
    rows.set(seat.rowLabel, [...(rows.get(seat.rowLabel) ?? []), seat])
  })
  return [...rows]
}

const label = (seat) => `${seat.rowLabel}${seat.number}`

function SeatMap({ seats, selectedIds, onToggle, disabled }) {
  const rows = groupByRow(seats)
  const columns = Math.max(...rows.map(([, list]) => list.length))

  return (
    <div className="seat-scroll">
      <div className="seat-grid" style={{ gridTemplateColumns: `24px repeat(${columns}, 44px)` }}>
        {rows.map(([row, list]) => (
          <Fragment key={row}>
            <div className="row-label">{row}</div>
            {list.map((seat) => {
              const selected = selectedIds.includes(seat.id)
              const status = !seat.available ? 'taken' : selected ? 'selected' : ''
              return (
                <button
                  key={seat.id}
                  type="button"
                  className={`seat ${status}`}
                  style={{ gridColumn: seat.number + 1 }}
                  aria-label={`Seat ${label(seat)}${seat.available ? '' : ', taken'}`}
                  aria-pressed={selected}
                  disabled={!seat.available || disabled}
                  onClick={() => onToggle(seat.id)}
                >
                  {!seat.available ? '' : selected ? '✓' : seat.number}
                </button>
              )
            })}
          </Fragment>
        ))}
      </div>
    </div>
  )
}

function Confirmation({ reservation }) {
  return (
    <div className="panel confirmation">
      <p className="eyebrow">RESERVATION CONFIRMED</p>
      <h2>{reservation.movieTitle}</h2>
      <dl className="summary">
        <div>
          <dt>Reservation</dt>
          <dd>#{reservation.id}</dd>
        </div>
        <div>
          <dt>Showtime</dt>
          <dd>{formatDateTime(reservation.startTime)}</dd>
        </div>
        <div>
          <dt>Seats</dt>
          <dd>{reservation.seats.join(', ')}</dd>
        </div>
      </dl>
      <div className="total">
        <span>Total</span>
        <strong>{formatPrice(reservation.totalPrice)}</strong>
      </div>
      <Link to="/reservations" className="btn btn-primary btn-large">
        My reservations
      </Link>
      <Link to="/" className="btn btn-ghost btn-large">
        Back to movies
      </Link>
    </div>
  )
}

function Booking({ showtimeId }) {
  const storageKey = `reelseat.seats.${showtimeId}`
  const { user } = useAuth()
  const location = useLocation()
  const navigate = useNavigate()
  const seats = useFetch(useCallback(() => api.seats(showtimeId), [showtimeId]))
  const [picked, setPicked] = useState(() => readSelection(storageKey))
  const [reservation, setReservation] = useState(null)
  const action = useAction()

  const movieId = location.state?.movieId
  const backTo = movieId ? `/movies/${movieId}` : '/'

  // Seats that were taken in the meantime drop out of the selection.
  const selected = seats.data?.seats.filter((s) => s.available && picked.includes(s.id)) ?? []
  const selectedIds = selected.map((seat) => seat.id)

  function toggle(seatId) {
    const next = selectedIds.includes(seatId)
      ? selectedIds.filter((id) => id !== seatId)
      : [...selectedIds, seatId]
    action.clearError()
    setPicked(next)
    saveSelection(storageKey, next)
  }

  function goToLogin() {
    saveSelection(storageKey, selectedIds)
    navigate('/login', {
      state: { from: location, notice: 'Sign in to confirm your reservation.' },
    })
  }

  async function confirm() {
    if (!user) {
      goToLogin()
      return
    }
    await action.run(async () => {
      try {
        const created = await api.reserve(Number(showtimeId), selectedIds)
        saveSelection(storageKey, [])
        setReservation(created)
      } catch (error) {
        if (error.status === 401) goToLogin()
        if (error.status === 409) seats.reload() // someone else took a seat
        throw error
      }
    })
  }

  return (
    <div className="booking">
      <header className="booking-head">
        <Brand />
        <Steps current={reservation ? 3 : 2} />
      </header>

      {reservation ? (
        <Confirmation reservation={reservation} />
      ) : (
        <>
          <Link to={backTo} className="back">
            ← Change showtime
          </Link>
          <ErrorMessage error={seats.error} onRetry={seats.reload} />
          {!seats.data && seats.loading && <Loading />}

          {seats.data && (
            <div className="booking-body">
              <div className="panel seat-panel">
                <div className="screen">SCREEN</div>
                <SeatMap
                  seats={seats.data.seats}
                  selectedIds={selectedIds}
                  onToggle={toggle}
                  disabled={action.busy}
                />
                <div className="legend">
                  <span>
                    <i className="seat" /> Available
                  </span>
                  <span>
                    <i className="seat selected">✓</i> Selected
                  </span>
                  <span>
                    <i className="seat taken" /> Taken
                  </span>
                </div>
              </div>

              <aside className="panel summary-panel">
                <h2>{seats.data.movieTitle}</h2>
                <dl className="summary">
                  <div>
                    <dt>Theater</dt>
                    <dd>{seats.data.theaterName}</dd>
                  </div>
                  <div>
                    <dt>Showtime</dt>
                    <dd>{formatDateTime(seats.data.startTime)}</dd>
                  </div>
                  <div>
                    <dt>Seats left</dt>
                    <dd>
                      {seats.data.availableSeats} of {seats.data.totalSeats}
                    </dd>
                  </div>
                  <div>
                    <dt>Price per seat</dt>
                    <dd>{formatPrice(seats.data.price)}</dd>
                  </div>
                  <div>
                    <dt>Seats</dt>
                    <dd>{selected.map(label).join(', ') || '—'}</dd>
                  </div>
                </dl>
                <div className="total">
                  <span>Total</span>
                  <strong>{formatPrice(seats.data.price * selected.length)}</strong>
                </div>
                <ErrorMessage error={action.error} />
                <button
                  type="button"
                  className="btn btn-primary btn-large"
                  disabled={!selected.length || action.busy}
                  onClick={confirm}
                >
                  {action.busy ? 'Confirming…' : 'Confirm reservation'}
                </button>
                {!user && <p className="muted small">You need to sign in to confirm.</p>}
              </aside>
            </div>
          )}
        </>
      )}
    </div>
  )
}

export default function Seats() {
  const { id } = useParams()
  // the key resets the page state when the showtime changes
  return <Booking key={id} showtimeId={id} />
}
