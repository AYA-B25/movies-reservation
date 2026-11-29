import { Link, NavLink, Outlet, useLocation } from 'react-router-dom'
import { useAuth } from '../auth/AuthContext'
import Brand from './Brand'

export default function Layout() {
  const { user, logout } = useAuth()
  const location = useLocation()
  // on the login and register pages, keep the page the user originally came from
  const onAuthPage = ['/login', '/register'].includes(location.pathname)

  function signOut() {
    logout()
    window.location.assign('/') // a fresh start: nothing from this account stays on screen
  }

  return (
    <>
      <header className="header">
        <Brand />
        <nav className="nav">
          <NavLink to="/" end>
            Movies
          </NavLink>
          <NavLink to="/reservations">My reservations</NavLink>
          {user?.role === 'ADMIN' && <NavLink to="/admin">Admin</NavLink>}
        </nav>
        {user ? (
          <div className="header-user">
            <span className="muted">{user.firstName}</span>
            <button type="button" className="btn btn-ghost" onClick={signOut}>
              Sign out
            </button>
          </div>
        ) : (
          <Link
            to="/login"
            state={onAuthPage ? location.state : { from: location }}
            className="btn btn-primary"
          >
            Sign in
          </Link>
        )}
      </header>
      <main>
        <Outlet />
      </main>
      {/* attribution required by TMDB, the source of the demo movies and posters */}
      <footer className="footer">
        This product uses the <a href="https://www.themoviedb.org/">TMDB</a> API but is not
        endorsed or certified by TMDB.
      </footer>
    </>
  )
}
