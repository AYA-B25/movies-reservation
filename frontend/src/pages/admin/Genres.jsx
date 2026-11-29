import { adminApi } from '../../api'
import { useFetch } from '../../hooks/useFetch'
import { DataTable, FormPanel, RowActions } from './AdminParts'
import { useCrud } from './useCrud'

const EMPTY = { name: '' }

export default function Genres() {
  const genres = useFetch(adminApi.genres.list)
  const crud = useCrud(adminApi.genres, EMPTY, genres.reload)

  return (
    <>
      <FormPanel
        title={crud.editingId ? 'Edit genre' : 'New genre'}
        crud={crud}
        onSubmit={() => crud.save(crud.form)}
      >
        <label className="field">
          Name
          <input required maxLength={100} {...crud.bind('name')} />
        </label>
      </FormPanel>

      <DataTable
        query={genres}
        emptyText="No genres yet."
        columns={[
          ['Name', (genre) => genre.name],
          [
            'Actions',
            (genre) => (
              <RowActions
                onEdit={() => crud.edit(genre.id, { name: genre.name })}
                onDelete={() => crud.remove(genre.id, genre.name)}
              />
            ),
          ],
        ]}
      />
    </>
  )
}
