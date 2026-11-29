import { Link } from 'react-router-dom'

export default function NotFound() {
  return (
    <section className="section narrow">
      <h2>Page not found</h2>
      <p className="muted">This page does not exist.</p>
      <div>
        <Link to="/" className="btn btn-primary">
          Back to movies
        </Link>
      </div>
    </section>
  )
}
