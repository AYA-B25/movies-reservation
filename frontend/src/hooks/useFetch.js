import { useCallback, useEffect, useState } from 'react'

// Loads data from the API. "load" must keep the same identity between renders
// (an api function, or a function wrapped in useCallback).
export function useFetch(load) {
  const [version, setVersion] = useState(0)
  const [result, setResult] = useState({ data: null, error: null, load: null, version: 0 })

  useEffect(() => {
    let active = true // ignore answers that arrive after a newer request
    load().then(
      (data) => active && setResult({ data, error: null, load, version }),
      (error) => active && setResult({ data: null, error, load, version }),
    )
    return () => {
      active = false
    }
  }, [load, version])

  const loading = result.load !== load || result.version !== version
  const reload = useCallback(() => setVersion((current) => current + 1), [])

  // While reloading, the previous data stays visible.
  return { data: result.data, error: loading ? null : result.error, loading, reload }
}
