import { useCallback } from 'react'
import { Link, useParams, useSearchParams } from 'react-router-dom'
import { api } from '../api'
import { Empty, ErrorMessage, Loading } from '../components/Feedback'
import Poster from '../components/Poster'
import { dayOf, formatDuration, formatPrice, formatTime, today } from '../format'
import { useFetch } from '../hooks/useFetch'

// Groups the showtimes (already sorted by the backend) by day.
function groupByDay(showtimes) {
  const days = new Map()
  showtimes.forEach((showtime) => {
    const day = dayOf(showtime.startTime)
    days.set(day, [...(days.get(day) ?? []), showtime])
  })
  return [...days]
}

export default function MovieDetails() {
  const { id } = useParams()
  const [searchParams, setSearchParams] = useSearchParams()
  const date = searchParams.get('date') ?? ''

  const movie = useFetch(useCallback(() => api.movie(id), [id]))
  const showtimes = useFetch(useCallback(() => api.showtimes(id, date), [id, date]))

  if (movie.error) {
    return (
      <section className="section">
        <ErrorMessage error={movie.error} onRetry={movie.reload} />
        <Link to="/">Back to movies</Link>
      </section>
    )
  }
  if (!movie.data) {
    return (
      <section className="section">
        <Loading />
      </section>
    )
  }

  return (
    <>
      <section className="hero">
        <div className="hero-text">
          <p className="eyebrow">{movie.data.genres.join(' · ').toUpperCase()}</p>
          <h1>{movie.data.title}</h1>
          <p className="muted">{formatDuration(movie.data.durationMinutes)}</p>
          <p className="muted description">{movie.data.description}</p>
        </div>
        <Poster movie={movie.data} className="hero-poster" />
      </section>

      <section className="section">
        <div className="section-head">
          <h2>Showtimes</h2>
          <div className="filters">
            <label className="field">
              Date
              <input
                type="date"
                value={date}
                min={today()}
                onChange={(event) =>
                  setSearchParams(event.target.value ? { date: event.target.value } : {}, {
                    replace: true,
                  })
                }
              />
            </label>
            {date && (
              <button
                type="button"
                className="btn btn-ghost"
                onClick={() => setSearchParams({}, { replace: true })}
              >
                All dates
              </button>
            )}
          </div>
        </div>

        <ErrorMessage error={showtimes.error} onRetry={showtimes.reload} />
        {showtimes.loading && <Loading />}
        {!showtimes.loading && showtimes.data?.length === 0 && (
          <Empty>No upcoming showtimes{date ? ' on this date' : ''}.</Empty>
        )}

        {!showtimes.loading &&
          groupByDay(showtimes.data ?? []).map(([day, list]) => (
            <div key={day} className="day">
              <h3>{day}</h3>
              <div className="showtime-grid">
                {list.map((showtime) => (
                  <Link
                    key={showtime.id}
                    to={`/showtimes/${showtime.id}/seats`}
                    state={{ movieId: id }}
                    className="showtime"
                  >
                    <span className="showtime-time">{formatTime(showtime.startTime)}</span>
                    <span className="muted">{showtime.theaterName}</span>
                    <span className="gold">{formatPrice(showtime.price)}</span>
                  </Link>
                ))}
              </div>
            </div>
          ))}
      </section>
    </>
  )
}
