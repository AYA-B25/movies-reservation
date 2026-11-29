import { useState } from 'react'

// Same placeholder colors as the design, used when an image cannot be loaded.
const TINTS = ['#1F2433', '#2A1F2D', '#1E2A2E', '#2B2A1E', '#231F33']

export default function Poster({ movie, className = '' }) {
  const [brokenUrl, setBrokenUrl] = useState(null)
  const broken = brokenUrl === movie.posterImageUrl

  return (
    <div className={`poster ${className}`} style={{ background: TINTS[movie.id % TINTS.length] }}>
      {broken ? (
        <span>{movie.title}</span>
      ) : (
        <img
          src={movie.posterImageUrl}
          alt={`Poster of ${movie.title}`}
          loading="lazy"
          onError={() => setBrokenUrl(movie.posterImageUrl)}
        />
      )}
    </div>
  )
}
