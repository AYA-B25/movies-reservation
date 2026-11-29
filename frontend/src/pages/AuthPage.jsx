import { useState } from 'react'
import { Link, Navigate, useLocation } from 'react-router-dom'
import { useAuth } from '../auth/AuthContext'
import { ErrorMessage } from '../components/Feedback'
import { useAction } from '../hooks/useAction'

const EMPTY = { firstName: '', lastName: '', email: '', password: '' }

// Login and registration share the same page; "mode" chooses between them.
export default function AuthPage({ mode }) {
  const isRegister = mode === 'register'
  const { user, login, register } = useAuth()
  const location = useLocation()
  const [form, setForm] = useState(EMPTY)
  const action = useAction()

  // Once signed in, go back to the page the user came from.
  if (user) {
    const from = location.state?.from
    return <Navigate to={from ?? '/'} state={from?.state} replace />
  }

  function submit(event) {
    event.preventDefault()
    action.run(() =>
      isRegister ? register(form) : login({ email: form.email, password: form.password }),
    )
  }

  function field(name, text, props) {
    return (
      <label className="field">
        {text}
        <input
          required
          value={form[name]}
          onChange={(event) => setForm({ ...form, [name]: event.target.value })}
          {...props}
        />
      </label>
    )
  }

  return (
    <section className="section">
      <form className="panel auth" onSubmit={submit}>
        <h1>{isRegister ? 'Create account' : 'Sign in'}</h1>
        {location.state?.notice && <p className="gold">{location.state.notice}</p>}

        {isRegister && (
          <>
            {field('firstName', 'First name', {
              minLength: 2,
              maxLength: 100,
              autoComplete: 'given-name',
            })}
            {field('lastName', 'Last name', {
              minLength: 2,
              maxLength: 100,
              autoComplete: 'family-name',
            })}
          </>
        )}
        {field('email', 'Email', { type: 'email', maxLength: 100, autoComplete: 'email' })}
        {field('password', 'Password', {
          type: 'password',
          maxLength: 72,
          minLength: isRegister ? 8 : undefined,
          autoComplete: isRegister ? 'new-password' : 'current-password',
        })}
        {isRegister && (
          <p className="muted small">At least 8 characters, with one letter and one number.</p>
        )}

        <ErrorMessage error={action.error} />
        <button type="submit" className="btn btn-primary btn-large" disabled={action.busy}>
          {isRegister ? 'Create account' : 'Sign in'}
        </button>

        <p className="muted small">
          {isRegister ? 'Already have an account? ' : 'New here? '}
          <Link to={isRegister ? '/login' : '/register'} state={location.state} replace>
            {isRegister ? 'Sign in' : 'Create an account'}
          </Link>
        </p>
      </form>
    </section>
  )
}
