import { Empty, ErrorMessage, Loading } from '../../components/Feedback'

export function FormPanel({ title, crud, onSubmit, children }) {
  return (
    <form
      className="panel admin-form"
      onSubmit={(event) => {
        event.preventDefault()
        onSubmit()
      }}
    >
      <h2>{title}</h2>
      <div className="form-grid">{children}</div>
      <ErrorMessage error={crud.action.error} />
      <div className="actions">
        <button type="submit" className="btn btn-primary" disabled={crud.action.busy}>
          {crud.editingId ? 'Save changes' : 'Add'}
        </button>
        {crud.editingId && (
          <button type="button" className="btn btn-ghost" onClick={crud.reset}>
            Cancel
          </button>
        )}
      </div>
    </form>
  )
}

// A table filled from a useFetch result.
export function DataTable({ query, rows, columns, emptyText, rowKey = 'id' }) {
  const list = rows ?? query.data
  return (
    <>
      <ErrorMessage error={query.error} onRetry={query.reload} />
      {query.loading && !list && <Loading />}
      {list?.length === 0 && <Empty>{emptyText}</Empty>}
      {list?.length > 0 && (
        <div className="table-wrap">
          <table>
            <thead>
              <tr>
                {columns.map(([heading]) => (
                  <th key={heading}>{heading}</th>
                ))}
              </tr>
            </thead>
            <tbody>
              {list.map((item) => (
                <tr key={item[rowKey]}>
                  {columns.map(([heading, render]) => (
                    <td key={heading}>{render(item)}</td>
                  ))}
                </tr>
              ))}
            </tbody>
          </table>
        </div>
      )}
    </>
  )
}

export function RowActions({ onEdit, onDelete }) {
  return (
    <div className="actions">
      <button type="button" className="btn btn-ghost btn-small" onClick={onEdit}>
        Edit
      </button>
      <button type="button" className="btn btn-danger btn-small" onClick={onDelete}>
        Delete
      </button>
    </div>
  )
}
