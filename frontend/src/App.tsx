import { useEffect, useState } from 'react'
import { searchListings } from './api'
import { SearchForm } from './components/SearchForm'
import { SearchResults } from './components/SearchResults'
import { emptyFilters, type SearchFilters, type SearchResult } from './types'

interface Query {
    filters: SearchFilters
    page: number
}

interface Response {
    query: Query // which query this answer belongs to
    result: SearchResult | null
    error: string
}

function App() {
    const [query, setQuery] = useState<Query>({ filters: emptyFilters, page: 1 })
    const [response, setResponse] = useState<Response | null>(null)

    // loading means: we have no answer yet for the current query
    const isLoading = response?.query !== query

    useEffect(() => {
        const controller = new AbortController()

        searchListings(query.filters, query.page, controller.signal)
            .then((result) => setResponse({ query, result, error: '' }))
            .catch((failure: Error) => {
                if (!controller.signal.aborted) {
                    setResponse({ query, result: null, error: failure.message })
                }
            })

        return () => controller.abort()
    }, [query])

    function handleSearch(filters: SearchFilters) {
        setQuery({ filters, page: 1 })
    }

    function handlePageChange(page: number) {
        setQuery({ ...query, page })
    }

    function handleRetry() {
        setQuery({ ...query }) // a new object reruns the effect
    }

    return (
        <main>
            <h1>Listing Search</h1>
            <SearchForm onSearch={handleSearch} />
            <SearchResults
                isLoading={isLoading}
                error={response?.error ?? ''}
                result={response?.result ?? null}
                city={query.filters.city.trim()}
                onPageChange={handlePageChange}
                onRetry={handleRetry}
            />
        </main>
    )
}

export default App