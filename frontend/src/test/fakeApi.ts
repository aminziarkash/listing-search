import { vi } from 'vitest'
import type { SearchResult } from '../types'

export function resultWith(address: string, page = 1, totalPages = 1): SearchResult {
    return {
        items: [
            {
                listing: {
                    id: 'A1',
                    source: 'MLS_A',
                    address,
                    city: 'Reston',
                    price: 450000,
                    bedrooms: 2,
                    listedDate: '2026-08-29',
                    status: 'active',
                },
                score: 0.75,
            },
        ],
        page,
        pageSize: 5,
        totalItems: 1,
        totalPages,
    }
}

export const noResults: SearchResult = {
    items: [],
    page: 1,
    pageSize: 5,
    totalItems: 0,
    totalPages: 0,
}

export function reply(body: unknown, status = 200): Response {
    return new Response(JSON.stringify(body), { status })
}

// replaces the browser's fetch, so no backend is needed
export function fakeFetch() {
    const fetchMock = vi.fn<typeof fetch>()
    vi.stubGlobal('fetch', fetchMock)
    return fetchMock
}