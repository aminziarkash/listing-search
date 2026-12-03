import { useState, type ChangeEvent, type SubmitEvent } from 'react'
import { emptyFilters, type SearchFilters } from '../types'

interface Props {
    onSearch: (filters: SearchFilters) => void
}

const fields = [
    { name: 'minPrice', label: 'Min price', type: 'number' },
    { name: 'maxPrice', label: 'Max price', type: 'number' },
    { name: 'minBedrooms', label: 'Min bedrooms', type: 'number' },
    { name: 'city', label: 'City', type: 'text' },
    { name: 'keyword', label: 'Keyword', type: 'text' },
    { name: 'targetBudget', label: 'Target budget', type: 'number' },
] as const

function validate(filters: SearchFilters): string {
    const { minPrice, maxPrice } = filters
    if (minPrice && maxPrice && Number(minPrice) > Number(maxPrice)) {
        return 'Min price must not be greater than max price'
    }
    return ''
}

export function SearchForm({ onSearch }: Props) {
    const [filters, setFilters] = useState<SearchFilters>(emptyFilters)
    const [error, setError] = useState('')

    function handleChange(event: ChangeEvent<HTMLInputElement | HTMLSelectElement>) {
        const { name, value } = event.target
        setFilters({ ...filters, [name]: value })
    }

    function handleSubmit(event: SubmitEvent<HTMLFormElement>) {
        event.preventDefault()
        const message = validate(filters)
        setError(message)
        if (!message) {
            onSearch(filters)
        }
    }

    function handleReset() {
        setFilters(emptyFilters)
        setError('')
        onSearch(emptyFilters)
    }
    return (
        <form onSubmit={handleSubmit}>
            {fields.map((field) => (
                <label key={field.name}>
                    {field.label}
                    <input
                        name={field.name}
                        type={field.type}
                        min={field.type === 'number' ? 0 : undefined}
                        maxLength={100}
                        value={filters[field.name]}
                        onChange={handleChange}
                    />
                </label>
            ))}

            <label>
                Page size
                <select name="pageSize" value={filters.pageSize} onChange={handleChange}>
                    <option value="5">5</option>
                    <option value="10">10</option>
                    <option value="20">20</option>
                </select>
            </label>

            <button type="submit">Search</button>
            <button type="button" onClick={handleReset}>Reset</button>

            {error && <p role="alert">{error}</p>}
        </form>
    )
}