import { useSyncExternalStore } from 'react'

const prefix = '#/'
const subscribe = (update: () => void) => {
    window.addEventListener('hashchange', update)
    return () => window.removeEventListener('hashchange', update)
}
const read = () => location.hash

export function useRoute() {
    const hash = useSyncExternalStore(subscribe, read)
    if (!hash.startsWith(prefix)) return null
    const queryIndex = hash.indexOf('?')
    return {
        path: hash.slice(1, queryIndex < 0 ? undefined : queryIndex),
        query: new URLSearchParams(queryIndex < 0 ? '' : hash.slice(queryIndex + 1)),
    }
}

export function navigate(path: string) {
    location.hash = path
}
