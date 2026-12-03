import type { SearchFilters, SearchResult } from './types'

export async function searchListings(
    filters: SearchFilters,
    page: number,
    signal?: AbortSignal,
): Promise<SearchResult> {
    const params = new URLSearchParams({ page: String(page) })

    // send only the fields the user filled in
    for (const [name, value] of Object.entries(filters)) {
        if (value.trim() !== '') {
            params.set(name, value.trim())
        }
    }

    const response = await fetch(`/api/v1/listings?${params}`, { signal })

    if (!response.ok) {
        // our API sends ProblemDetail; if the server is down there may be no JSON
        const problem = await response.json().catch(() => null)
        throw new Error(problem?.detail ?? 'The search service is unavailable')
    }

    return response.json()
}