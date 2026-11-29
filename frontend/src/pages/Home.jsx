import { useCallback, useState } from 'react'
import { Link } from 'react-router-dom'
import { api } from '../api'
import { Empty, ErrorMessage, Loading } from '../components/Feedback'
import Poster from '../components/Poster'
import { formatDuration, today } from '../format'
import { useFetch } from '../hooks/useFetch'

// The featured movie is the one with the next showtime. Its description needs a second call.
async function loadFeatured() {
  const movies = await api.movies()
  return movies.length ? api.movie(movies[0].id) : null
}

function Hero() {
  const { data: movie } = useFetch(loadFeatured)
  if (!movie) return null

  return (
    <section className="hero">
      <div className="hero-text">
        <p className="eyebrow">NOW SHOWING</p>
        <h1>{movie.title}</h1>
        <p className="muted">
          {[...movie.genres, formatDuration(movie.durationMinutes)].join(' · ')}
        </p>
        <p className="hero-synopsis">{movie.description}</p>
        <div>
          <Link to={`/movies/${movie.id}`} className="btn btn-primary btn-large">
            Book now
          </Link>
        </div>
      </div>
      <Poster movie={movie} className="hero-poster" />
    </section>
  )
}

export default function Home() {
  const [title, setTitle] = useState('')
  const [genre, setGenre] = useState('')
  const [date, setDate] = useState('')

  const genres = useFetch(api.genres)
  const movies = useFetch(
    useCallback(() => api.movies({ title, genre, date }), [title, genre, date]),
  )

  return (
    <>
      <Hero />
      <section className="section">
        <div className="section-head">
          <h2>Now showing</h2>
          <div className="pills" role="group" aria-label="Filter by genre">
            {[{ name: '' }, ...(genres.data ?? [])].map((item) => (
              <button
                key={item.name}
                type="button"
                className="pill"
                aria-pressed={genre === item.name}
                onClick={() => setGenre(item.name)}
              >
                {item.name || 'All'}
              </button>
            ))}
          </div>
        </div>

        <div className="filters">
          <label className="field grow">
            Search
            <input
              type="search"
              value={title}
              placeholder="Movie title"
              onChange={(event) => setTitle(event.target.value)}
            />
          </label>
          <label className="field">
            Date
            <input
              type="date"
              value={date}
              min={today()}
              onChange={(event) => setDate(event.target.value)}
            />
          </label>
        </div>

        <ErrorMessage error={movies.error} onRetry={movies.reload} />
        {movies.loading && !movies.data && <Loading />}
        {movies.data?.length === 0 && <Empty>No movies match your search.</Empty>}

        <div className="movie-grid">
          {movies.data?.map((movie) => (
            <Link
              key={movie.id}
              to={`/movies/${movie.id}${date ? `?date=${date}` : ''}`}
              className="movie-card"
            >
              <Poster movie={movie} />
              <span className="movie-title">{movie.title}</span>
              <span className="movie-meta">
                <span>{movie.genres.join(', ')}</span>
                <span className="gold">{formatDuration(movie.durationMinutes)}</span>
              </span>
            </Link>
          ))}
        </div>
      </section>
    </>
  )
}
