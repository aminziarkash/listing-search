import { useEffect, useState } from 'react'
import { searchListings } from './api'
import { Pagination } from './components/Pagination'
import { ResultsTable } from './components/ResultsTable'
import { SearchForm } from './components/SearchForm'
import { emptyFilters, type SearchFilters, type SearchResult } from './types'

function App() {
  const [query, setQuery] = useState({ filters: emptyFilters, page: 1 })
  const [result, setResult] = useState<SearchResult | null>(null)
  const [error, setError] = useState('')

  useEffect(() => {
    const controller = new AbortController()

    searchListings(query.filters, query.page, controller.signal)
      .then((data) => {
        setResult(data)
        setError('')
      })
      .catch((failure: Error) => {
        if (!controller.signal.aborted) {
          setResult(null)
          setError(failure.message)
        }
      })

    return () => controller.abort()
  }, [query])

  function handleSearch(filters: SearchFilters) {
    setQuery({ filters, page: 1 }) // a new search starts on page 1
  }

  function handlePageChange(page: number) {
    setQuery({ ...query, page }) // same filters, another page
  }

  return (
    <main>
      <h1>Listing Search</h1>
      <SearchForm onSearch={handleSearch} />

      {error && <p role="alert">{error}</p>}

      {result && (
        <>
          <p>Found {result.totalItems} listings</p>
          <ResultsTable items={result.items} />
          <Pagination
            page={result.page}
            totalPages={result.totalPages}
            onPageChange={handlePageChange}
          />
        </>
      )}
    </main>
  )
}

export default App