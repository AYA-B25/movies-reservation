import { BrowserRouter, Route, Routes } from 'react-router-dom'
import AuthProvider from './auth/AuthProvider'
import Layout from './components/Layout'
import RequireAuth from './components/RequireAuth'
import AdminLayout from './pages/admin/AdminLayout'
import AdminGenres from './pages/admin/Genres'
import AdminMovies from './pages/admin/Movies'
import AdminReports from './pages/admin/Reports'
import AdminReservations from './pages/admin/Reservations'
import AdminShowtimes from './pages/admin/Showtimes'
import AdminTheaters from './pages/admin/Theaters'
import AuthPage from './pages/AuthPage'
import Home from './pages/Home'
import MovieDetails from './pages/MovieDetails'
import MyReservations from './pages/MyReservations'
import NotFound from './pages/NotFound'
import Seats from './pages/Seats'

export default function App() {
  return (
    <AuthProvider>
      <BrowserRouter>
        <Routes>
          {/* the seat page has its own header with the booking steps */}
          <Route path="showtimes/:id/seats" element={<Seats />} />

          <Route element={<Layout />}>
            <Route index element={<Home />} />
            <Route path="movies/:id" element={<MovieDetails />} />
            <Route path="login" element={<AuthPage key="login" mode="login" />} />
            <Route path="register" element={<AuthPage key="register" mode="register" />} />

            <Route element={<RequireAuth />}>
              <Route path="reservations" element={<MyReservations />} />
            </Route>

            <Route element={<RequireAuth role="ADMIN" />}>
              <Route path="admin" element={<AdminLayout />}>
                <Route index element={<AdminReports />} />
                <Route path="movies" element={<AdminMovies />} />
                <Route path="genres" element={<AdminGenres />} />
                <Route path="theaters" element={<AdminTheaters />} />
                <Route path="showtimes" element={<AdminShowtimes />} />
                <Route path="reservations" element={<AdminReservations />} />
              </Route>
            </Route>

            <Route path="*" element={<NotFound />} />
          </Route>
        </Routes>
      </BrowserRouter>
    </AuthProvider>
  )
}
