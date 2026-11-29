import { adminApi } from '../../api'
import { useFetch } from '../../hooks/useFetch'
import { DataTable, FormPanel, RowActions } from './AdminParts'
import { useCrud } from './useCrud'

const EMPTY = { name: '', rows: '', seatsPerRow: '' }

export default function Theaters() {
  const theaters = useFetch(adminApi.theaters.list)
  const crud = useCrud(adminApi.theaters, EMPTY, theaters.reload)

  // Rows and seats are chosen at creation only; afterwards only the name can change.
  function submit() {
    const { name, rows, seatsPerRow } = crud.form
    crud.save(
      crud.editingId ? { name } : { name, rows: Number(rows), seatsPerRow: Number(seatsPerRow) },
    )
  }

  return (
    <>
      <FormPanel
        title={crud.editingId ? 'Rename theater' : 'New theater'}
        crud={crud}
        onSubmit={submit}
      >
        <label className="field">
          Name
          <input required maxLength={100} {...crud.bind('name')} />
        </label>
        {!crud.editingId && (
          <>
            <label className="field">
              Rows (1–26)
              <input required type="number" min={1} max={26} {...crud.bind('rows')} />
            </label>
            <label className="field">
              Seats per row (1–50)
              <input required type="number" min={1} max={50} {...crud.bind('seatsPerRow')} />
            </label>
          </>
        )}
      </FormPanel>

      <DataTable
        query={theaters}
        emptyText="No theaters yet."
        columns={[
          ['Name', (theater) => theater.name],
          ['Capacity', (theater) => `${theater.capacity} seats`],
          [
            'Actions',
            (theater) => (
              <RowActions
                onEdit={() => crud.edit(theater.id, { ...EMPTY, name: theater.name })}
                onDelete={() => crud.remove(theater.id, theater.name)}
              />
            ),
          ],
        ]}
      />
    </>
  )
}
