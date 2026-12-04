import type { ScoredListing } from '../types'

interface Props {
    items: ScoredListing[]
}

const money = new Intl.NumberFormat('en-US', {
    style: 'currency',
    currency: 'USD',
    maximumFractionDigits: 0,
})

export function ResultsTable({ items }: Props) {
    return (
        <table>
            <thead>
            <tr>
                <th>Address</th>
                <th>City</th>
                <th>Price</th>
                <th>Bedrooms</th>
                <th>Relevance</th>
            </tr>
            </thead>
            <tbody>
            {items.map(({ listing, score }) => (
                <tr key={`${listing.source}:${listing.id}`}>
                    <td>{listing.address}</td>
                    <td>{listing.city}</td>
                    <td>{money.format(listing.price)}</td>
                    <td>{listing.bedrooms}</td>
                    <td>{score.toFixed(3)}</td>
                </tr>
            ))}
            </tbody>
        </table>
    )
}