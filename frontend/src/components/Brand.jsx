import { Link } from 'react-router-dom'
import { APP_NAME, NAME_END, NAME_START } from '../config'

export default function Brand() {
  return (
    <Link to="/" className="brand" aria-label={`${APP_NAME} home`}>
      {NAME_START}
      <span>{NAME_END}</span>
    </Link>
  )
}
