// Downloads well-known movies from TMDB into the file used by the demo data seeder.
// Run from the project root:  node backend/scripts/fetch-movies.mjs
// It needs TMDB_TOKEN in the root .env file (or as an environment variable).
import { mkdir, readFile, writeFile } from 'node:fs/promises'

const COUNT = 20
const root = new URL('../../', import.meta.url)
const output = new URL('backend/src/main/resources/seed/movies.json', root)

async function readToken() {
  if (process.env.TMDB_TOKEN) return process.env.TMDB_TOKEN.trim()
  const env = await readFile(new URL('.env', root), 'utf8')
  // accepts "TMDB_TOKEN : value" and "TMDB_TOKEN=value"
  const match = env.match(/^\s*TMDB_TOKEN\s*[:=]\s*["']?([^\s"']+)/m)
  if (!match) throw new Error('TMDB_TOKEN is missing from .env')
  return match[1]
}

const token = await readToken()

async function tmdb(path, params = {}) {
  const url = new URL(`https://api.themoviedb.org/3${path}`)
  Object.entries({ language: 'en-US', ...params }).forEach(([k, v]) => url.searchParams.set(k, v))
  const headers = { Accept: 'application/json' }
  // a long "read access token" goes in the header, a short "API key" in the address
  if (token.length > 40) headers.Authorization = `Bearer ${token}`
  else url.searchParams.set('api_key', token)

  const response = await fetch(url, { headers })
  if (!response.ok) throw new Error(`TMDB answered ${response.status} for ${path}`)
  return response.json()
}

const movies = []
for (let page = 1; movies.length < COUNT && page <= 5; page++) {
  const { results } = await tmdb('/discover/movie', {
    sort_by: 'popularity.desc',
    include_adult: 'false',
    'vote_count.gte': '2000',
    'vote_average.gte': '6.5',
    page: String(page),
  })

  for (const { id } of results) {
    if (movies.length === COUNT) break
    const movie = await tmdb(`/movie/${id}`)
    if (!movie.poster_path || !movie.overview || !movie.runtime || !movie.genres.length) continue
    movies.push({
      title: movie.title,
      description: movie.overview.slice(0, 2000),
      posterImageUrl: `https://image.tmdb.org/t/p/w500${movie.poster_path}`,
      durationMinutes: movie.runtime,
      genres: movie.genres.map((genre) => genre.name),
    })
  }
}

await mkdir(new URL('./', output), { recursive: true })
await writeFile(output, JSON.stringify(movies, null, 2) + '\n')
console.log(`Saved ${movies.length} movies:`)
movies.forEach((m) => console.log(`- ${m.title} (${m.durationMinutes} min) ${m.genres.join(', ')}`))
