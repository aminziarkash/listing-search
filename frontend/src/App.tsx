import { useEffect, useState } from 'react'
import { searchListings } from './api'
import { emptyFilters } from './types'

function App() {
  const [message, setMessage] = useState('Loading...')

  useEffect(() => {
    const controller = new AbortController()

    searchListings(emptyFilters, 1, controller.signal)
        .then((result) => setMessage(`Found ${result.totalItems} listings`))
        .catch((error: Error) => {
          if (!controller.signal.aborted) setMessage(error.message)
        })

    return () => controller.abort()
  }, [])

  return <h1>{message}</h1>
}

export default App