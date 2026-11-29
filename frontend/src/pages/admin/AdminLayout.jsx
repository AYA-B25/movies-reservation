import { NavLink, Outlet } from 'react-router-dom'

const TABS = [
  ['', 'Reports'],
  ['movies', 'Movies'],
  ['genres', 'Genres'],
  ['theaters', 'Theaters'],
  ['showtimes', 'Showtimes'],
  ['reservations', 'Reservations'],
]

export default function AdminLayout() {
  return (
    <section className="section">
      <nav className="pills" aria-label="Admin sections">
        {TABS.map(([path, name]) => (
          <NavLink key={name} to={`/admin/${path}`} end className="pill">
            {name}
          </NavLink>
        ))}
      </nav>
      <Outlet />
    </section>
  )
}
