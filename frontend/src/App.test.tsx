import { render, screen } from '@testing-library/react'
import userEvent from '@testing-library/user-event'
import { describe, expect, it } from 'vitest'
import App from './App'
import { fakeFetch, noResults, reply, resultWith } from './test/fakeApi'

describe('App', () => {
    it('shows loading and then the results', async () => {
        const fetchMock = fakeFetch()
        fetchMock.mockResolvedValue(reply(resultWith('123 Main St')))

        render(<App />)

        expect(screen.getByText('Loading...')).toBeInTheDocument()
        expect(await screen.findByText('123 Main St')).toBeInTheDocument()
        expect(screen.getByText('$450,000')).toBeInTheDocument()
        expect(screen.getByText('0.750')).toBeInTheDocument()
    })

    it('names the city when nothing matches', async () => {
        const fetchMock = fakeFetch()
        fetchMock.mockImplementation(async () => reply(noResults))
        const user = userEvent.setup()
        render(<App />)

        await user.type(screen.getByLabelText('City'), 'Atlantis')
        await user.click(screen.getByRole('button', { name: 'Search' }))

        expect(await screen.findByText('No listings match your search in "Atlantis".')).toBeInTheDocument()
        expect(fetchMock.mock.lastCall?.[0]).toContain('city=Atlantis')
    })

    it('shows the error and recovers on retry', async () => {
        const fetchMock = fakeFetch()
        fetchMock
            .mockResolvedValueOnce(reply({ detail: 'Something went wrong' }, 500))
            .mockResolvedValueOnce(reply(resultWith('123 Main St')))
        const user = userEvent.setup()
        render(<App />)

        expect(await screen.findByRole('alert')).toHaveTextContent('Something went wrong')
        await user.click(screen.getByRole('button', { name: 'Try again' }))

        expect(await screen.findByText('123 Main St')).toBeInTheDocument()
    })

    it('requests the next page', async () => {
        const fetchMock = fakeFetch()
        fetchMock
            .mockResolvedValueOnce(reply(resultWith('First page home', 1, 2)))
            .mockResolvedValueOnce(reply(resultWith('Second page home', 2, 2)))
        const user = userEvent.setup()
        render(<App />)

        await user.click(await screen.findByRole('button', { name: 'Next' }))

        expect(await screen.findByText('Second page home')).toBeInTheDocument()
        expect(fetchMock.mock.lastCall?.[0]).toContain('page=2')
    })

    it('does not search when min price is above max price', async () => {
        const fetchMock = fakeFetch()
        fetchMock.mockResolvedValue(reply(resultWith('123 Main St')))
        const user = userEvent.setup()
        render(<App />)
        await screen.findByText('123 Main St')

        await user.type(screen.getByLabelText('Min price'), '500000')
        await user.type(screen.getByLabelText('Max price'), '100000')
        await user.click(screen.getByRole('button', { name: 'Search' }))

        expect(screen.getByRole('alert')).toHaveTextContent('Min price must not be greater than max price')
        expect(fetchMock).toHaveBeenCalledTimes(1)
    })
})