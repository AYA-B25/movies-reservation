export function ErrorMessage({ error, onRetry }) {
  if (!error) return null
  return (
    <div className="alert" role="alert">
      <span>{error.message}</span>
      {onRetry && (
        <button type="button" className="btn btn-ghost btn-small" onClick={onRetry}>
          Try again
        </button>
      )}
    </div>
  )
}

export function Loading() {
  return <p className="muted">Loading…</p>
}

export function Empty({ children }) {
  return <p className="empty">{children}</p>
}
