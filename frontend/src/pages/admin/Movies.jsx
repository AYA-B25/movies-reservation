import { adminApi } from '../../api'
import Poster from '../../components/Poster'
import { formatDuration } from '../../format'
import { useFetch } from '../../hooks/useFetch'
import { DataTable, FormPanel, RowActions } from './AdminParts'
import { useCrud } from './useCrud'

const EMPTY = {
  title: '',
  description: '',
  posterImageUrl: '',
  durationMinutes: '',
  genreIds: [],
}

export default function Movies() {
  const movies = useFetch(adminApi.movies.list)
  const genres = useFetch(adminApi.genres.list)
  const crud = useCrud(adminApi.movies, EMPTY, movies.reload)

  function submit() {
    if (!crud.form.genreIds.length) {
      window.alert('Choose at least one genre.')
      return
    }
    crud.save({ ...crud.form, durationMinutes: Number(crud.form.durationMinutes) })
  }

  // The list has no description, so the full movie is loaded before editing.
  async function edit(id) {
    let movie
    const loaded = await crud.action.run(async () => {
      movie = await adminApi.movies.get(id)
    })
    if (!loaded) return
    crud.edit(id, {
      title: movie.title,
      description: movie.description,
      posterImageUrl: movie.posterImageUrl,
      durationMinutes: movie.durationMinutes,
      genreIds: (genres.data ?? []).filter((g) => movie.genres.includes(g.name)).map((g) => g.id),
    })
  }

  function toggleGenre(id) {
    crud.setForm((form) => ({
      ...form,
      genreIds: form.genreIds.includes(id)
        ? form.genreIds.filter((other) => other !== id)
        : [...form.genreIds, id],
    }))
  }

  return (
    <>
      <FormPanel title={crud.editingId ? 'Edit movie' : 'New movie'} crud={crud} onSubmit={submit}>
        <label className="field">
          Title
          <input required maxLength={255} {...crud.bind('title')} />
        </label>
        <label className="field">
          Duration (minutes)
          <input required type="number" min={1} {...crud.bind('durationMinutes')} />
        </label>
        <label className="field wide">
          Poster image URL
          <input required type="url" maxLength={2048} {...crud.bind('posterImageUrl')} />
        </label>
        <label className="field wide">
          Description
          <textarea required maxLength={2000} rows={4} {...crud.bind('description')} />
        </label>
        <fieldset className="wide">
          <legend>Genres</legend>
          <div className="pills">
            {genres.data?.map((genre) => (
              <button
                key={genre.id}
                type="button"
                className="pill"
                aria-pressed={crud.form.genreIds.includes(genre.id)}
                onClick={() => toggleGenre(genre.id)}
              >
                {genre.name}
              </button>
            ))}
          </div>
          {genres.data?.length === 0 && <p className="muted small">Create a genre first.</p>}
        </fieldset>
      </FormPanel>

      <DataTable
        query={movies}
        emptyText="No movies yet."
        columns={[
          ['Poster', (movie) => <Poster movie={movie} className="thumb" />],
          ['Title', (movie) => movie.title],
          ['Genres', (movie) => movie.genres.join(', ')],
          ['Duration', (movie) => formatDuration(movie.durationMinutes)],
          [
            'Actions',
            (movie) => (
              <RowActions
                onEdit={() => edit(movie.id)}
                onDelete={() => crud.remove(movie.id, movie.title)}
              />
            ),
          ],
        ]}
      />
    </>
  )
}
