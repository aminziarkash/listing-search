import '@testing-library/jest-dom/vitest'
import { cleanup } from '@testing-library/react'
import { afterEach, vi } from 'vitest'

afterEach(() => {
    cleanup() // remove the rendered page
    vi.unstubAllGlobals() // restore the real fetch
})