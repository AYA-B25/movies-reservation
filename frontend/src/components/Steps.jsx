const STEPS = ['Showtime', 'Seats', 'Confirm']

export default function Steps({ current }) {
  return (
    <ol className="steps">
      {STEPS.map((label, index) => (
        <li
          key={label}
          className={index + 1 === current ? 'current' : ''}
          aria-current={index + 1 === current ? 'step' : undefined}
        >
          <span>{index + 1}</span>
          {label}
        </li>
      ))}
    </ol>
  )
}
