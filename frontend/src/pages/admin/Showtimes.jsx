import { useCallback, useState } from 'react'
import { adminApi } from '../../api'
import { formatDateTime, formatPrice, formatTime } from '../../format'
import { useFetch } from '../../hooks/useFetch'
import { DataTable, FormPanel, RowActions } from './AdminParts'
import { useCrud } from './useCrud'

const EMPTY = { movieId: '', theaterId: '', startTime: '', price: '' }

export default function Showtimes() {
  const [date, setDate] = useState('')
  const showtimes = useFetch(useCallback(() => adminApi.showtimes.list({ date }), [date]))
  const movies = useFetch(adminApi.movies.list)
  const theaters = useFetch(adminApi.theaters.list)
  const crud = useCrud(adminApi.showtimes, EMPTY, showtimes.reload)

  function submit() {
    const { movieId, theaterId, startTime, price } = crud.form
    crud.save({
      movieId: Number(movieId),
      theaterId: Number(theaterId),
      startTime,
      price: Number(price),
    })
  }

  function edit(showtime) {
    crud.edit(showtime.id, {
      movieId: showtime.movieId,
      theaterId: showtime.theaterId,
      startTime: showtime.startTime.slice(0, 16),
      price: showtime.price,
    })
  }

  return (
    <>
      <FormPanel
        title={crud.editingId ? 'Edit showtime' : 'New showtime'}
        crud={crud}
        onSubmit={submit}
      >
        <label className="field">
          Movie
          <select required {...crud.bind('movieId')}>
            <option value="">Choose a movie</option>
            {movies.data?.map((movie) => (
              <option key={movie.id} value={movie.id}>
                {movie.title}
              </option>
            ))}
          </select>
        </label>
        <label className="field">
          Theater
          <select required {...crud.bind('theaterId')}>
            <option value="">Choose a theater</option>
            {theaters.data?.map((theater) => (
              <option key={theater.id} value={theater.id}>
                {theater.name}
              </option>
            ))}
          </select>
        </label>
        <label className="field">
          Start
          <input required type="datetime-local" {...crud.bind('startTime')} />
        </label>
        <label className="field">
          Price per seat
          <input required type="number" min={0.01} step={0.01} {...crud.bind('price')} />
        </label>
      </FormPanel>

      <div className="filters">
        <label className="field">
          Show one date
          <input type="date" value={date} onChange={(event) => setDate(event.target.value)} />
        </label>
        {date && (
          <button type="button" className="btn btn-ghost" onClick={() => setDate('')}>
            All dates
          </button>
        )}
      </div>

      <DataTable
        query={showtimes}
        emptyText="No showtimes found."
        columns={[
          ['Movie', (s) => s.movieTitle],
          ['Theater', (s) => s.theaterName],
          ['Start', (s) => formatDateTime(s.startTime)],
          ['End', (s) => formatTime(s.endTime)],
          ['Price', (s) => <span className="gold">{formatPrice(s.price)}</span>],
          [
            'Actions',
            (s) => (
              <RowActions
                onEdit={() => edit(s)}
                onDelete={() =>
                  crud.remove(s.id, `${s.movieTitle}, ${formatDateTime(s.startTime)}`)
                }
              />
            ),
          ],
        ]}
      />
    </>
  )
}
