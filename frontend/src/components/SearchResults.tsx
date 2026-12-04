import type { SearchResult } from '../types'
import { Pagination } from './Pagination'
import { ResultsTable } from './ResultsTable'

interface Props {
    isLoading: boolean
    error: string
    result: SearchResult | null
    city: string
    onPageChange: (page: number) => void
    onRetry: () => void
}

export function SearchResults({ isLoading, error, result, city, onPageChange, onRetry }: Props) {
    if (isLoading) {
        return <p role="status">Loading...</p>
    }

    if (error) {
        return (
            <div role="alert">
                <p>{error}</p>
                <button type="button" onClick={onRetry}>Try again</button>
            </div>
        )
    }

    if (!result || result.totalItems === 0) {
        return (
            <p role="status">
                {city ? `No listings match your search in "${city}".` : 'No listings match your search.'}
            </p>
        )
    }

    return (
        <>
            <p>Found {result.totalItems} listings</p>
            <ResultsTable items={result.items} />
            <Pagination page={result.page} totalPages={result.totalPages} onPageChange={onPageChange} />
        </>
    )
}