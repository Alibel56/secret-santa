import type { Tokens } from './models'

const baseUrl = (import.meta.env.VITE_API_BASE_URL || '').replace(/\/+$/, '')
const storageKey = 'secretnik-refresh'
let refreshToken = sessionStorage.getItem(storageKey)
let accessToken: string | null = null
let generation = 0
let refreshInFlight: Promise<void> | undefined
const listeners = new Set<() => void>()

export const session = {
    active: () => refreshToken !== null,
    subscribe(listener: () => void) {
        listeners.add(listener)
        return () => { listeners.delete(listener) }
    },
    start(tokens: Tokens) {
        generation += 1
        refreshInFlight = undefined
        applyTokens(tokens)
        listeners.forEach((listener) => listener())
    },
    end() {
        generation += 1
        refreshInFlight = undefined
        refreshToken = null
        accessToken = null
        sessionStorage.removeItem(storageKey)
        listeners.forEach((listener) => listener())
    },
}

function applyTokens(tokens: Tokens) {
    accessToken = tokens.token
    refreshToken = tokens.refreshToken
    sessionStorage.setItem(storageKey, tokens.refreshToken)
}

export class ApiError extends Error {
    status: number
    code?: string
    detail?: string

    constructor(status: number, code?: string, detail?: string) {
        super(`HTTP ${status}`)
        this.status = status
        this.code = code
        this.detail = detail
    }
}

type Options = {
    method?: 'POST' | 'PUT' | 'PATCH' | 'DELETE'
    body?: object
    public?: boolean
}

async function send<T>(path: string, options: Options, token?: string | null): Promise<T> {
    const response = await fetch(`${baseUrl}${path}`, {
        method: options.method || 'GET',
        body: options.body === undefined ? undefined : JSON.stringify(options.body),
        headers: {
            Accept: 'application/json, text/plain',
            ...(options.body && { 'Content-Type': 'application/json' }),
            ...(token && { Authorization: `Bearer ${token}` }),
        },
        cache: 'no-store',
        redirect: 'error',
        signal: AbortSignal.timeout(30_000),
    })
    const body = await response.text()
    const isJson = response.headers.get('content-type')?.includes('application/json')
    let data
    if (body && isJson) {
        try {
            data = JSON.parse(body)
        } catch {
            if (response.ok) throw new ApiError(502)
        }
    }
    if (!response.ok) {
        throw new ApiError(response.status, data?.error, data?.message || body)
    }
    if (body && !isJson) throw new ApiError(502)
    return data as T
}

async function refresh() {
    if (refreshInFlight) return refreshInFlight
    if (!refreshToken) throw new ApiError(401)
    const current = generation
    refreshInFlight = send<Tokens>('/auth/refresh', { method: 'POST', body: { refreshToken } })
        .then((tokens) => {
            if (current !== generation) throw new ApiError(401)
            applyTokens(tokens)
        })
        .catch((error: unknown) => {
            if (current === generation && error instanceof ApiError && [400, 401, 403].includes(error.status)) {
                session.end()
            }
            throw error
        })
        .finally(() => {
            if (current === generation) refreshInFlight = undefined
        })
    return refreshInFlight
}

export async function request<T>(path: string, options: Options = {}): Promise<T> {
    if (options.public) return send<T>(path, options)
    const current = generation
    if (!accessToken) await refresh()
    const sentToken = accessToken
    try {
        if (current !== generation) throw new ApiError(401)
        const result = await send<T>(path, options, sentToken)
        if (current !== generation) throw new ApiError(401)
        return result
    } catch (error) {
        if (!(error instanceof ApiError) || error.status !== 401 || current !== generation) throw error
        if (sentToken === accessToken) await refresh()
        if (current !== generation) throw new ApiError(401)
        try {
            const result = await send<T>(path, options, accessToken)
            if (current !== generation) throw new ApiError(401)
            return result
        } catch (retryError) {
            if (current === generation && retryError instanceof ApiError && retryError.status === 401) session.end()
            throw retryError
        }
    }
}
