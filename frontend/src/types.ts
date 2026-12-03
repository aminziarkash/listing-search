export interface Listing {
  id: string
  source: string
  address: string
  city: string
  price: number
  bedrooms: number
  listedDate: string
  status: 'active' | 'pending' | 'sold'
}

export interface ScoredListing {
  listing: Listing
  score: number
}

export interface SearchResult {
  items: ScoredListing[]
  page: number
  pageSize: number
  totalItems: number
  totalPages: number
}

// what the form holds: inputs give us text
export interface SearchFilters {
  minPrice: string
  maxPrice: string
  minBedrooms: string
  city: string
  keyword: string
  targetBudget: string
  pageSize: string
}

export const emptyFilters: SearchFilters = {
  minPrice: '',
  maxPrice: '',
  minBedrooms: '',
  city: '',
  keyword: '',
  targetBudget: '',
  pageSize: '5',
}