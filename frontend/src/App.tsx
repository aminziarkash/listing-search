import { useEffect, useState } from 'react'
import { searchListings } from './api'
import { SearchForm } from './components/SearchForm'
import { emptyFilters, type SearchFilters } from './types'

function App() {
    const [filters, setFilters] = useState<SearchFilters>(emptyFilters)
    const [message, setMessage] = useState('Loading...')

    useEffect(() => {
        const controller = new AbortController()

        searchListings(filters, 1, controller.signal)
            .then((result) => setMessage(`Found ${result.totalItems} listings`))
            .catch((error: Error) => {
                if (!controller.signal.aborted) setMessage(error.message)
            })

        return () => controller.abort()
    }, [filters])

    return (
        <main>
            <h1>Listing Search</h1>
            <SearchForm onSearch={setFilters} />
            <p>{message}</p>
        </main>
    )
}

export default App