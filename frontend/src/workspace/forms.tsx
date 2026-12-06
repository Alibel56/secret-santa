import { useId, useRef, useState } from 'react'
import type { ComponentProps, FormEvent, ReactNode } from 'react'
import { errorMessage } from './formState'

export function Button({ tone = 'secondary', children, ...props }: ComponentProps<'button'> & {
    tone?: 'primary' | 'secondary'
}) {
    return <button type="button" {...props} className={`hero__button hero__button--${tone}`}>{children}</button>
}

export function Panel({ title, children }: { title: string; children: ReactNode }) {
    return <section className="workspace__panel"><h2>{title}</h2>{children}</section>
}

export function Field({ label, ...props }: ComponentProps<'input'> & { label: string }) {
    return <label className="workspace__field"><span>{label}</span><input {...props} /></label>
}

export function Select({ label, children, ...props }: ComponentProps<'select'> & { label: string }) {
    const labelId = useId()
    return <label className="workspace__field">
        <span id={labelId}>{label}</span>
        <select {...props} aria-labelledby={labelId}>{children}</select>
    </label>
}

export function Form({ children, label, onSubmit, success = 'Готово.', reset = false, tone = 'primary' }: {
    children?: ReactNode
    label: string
    onSubmit: (data: FormData) => Promise<void | false>
    success?: string
    reset?: boolean
    tone?: 'primary' | 'secondary'
}) {
    const inFlight = useRef(false)
    const [state, setState] = useState<{ pending: boolean; message?: string; error?: string }>({ pending: false })

    async function submit(event: FormEvent<HTMLFormElement>) {
        event.preventDefault()
        if (inFlight.current) return
        inFlight.current = true
        const form = event.currentTarget
        const data = new FormData(form)
        setState({ pending: true })
        try {
            const result = await onSubmit(data)
            if (reset && result !== false) form.reset()
            setState({ pending: false, message: result === false ? undefined : success })
        } catch (error) {
            setState({ pending: false, error: errorMessage(error) })
        } finally {
            inFlight.current = false
        }
    }

    return (
        <form className="workspace__form" onSubmit={submit} aria-busy={state.pending}>
            <fieldset disabled={state.pending}>
                {children}
                <Button type="submit" tone={tone}>{state.pending ? 'Подождите…' : label}</Button>
            </fieldset>
            {state.error && <p role="alert">{state.error}</p>}
            {state.message && <p role="status">{state.message}</p>}
        </form>
    )
}

export function ResourceState({ resource }: {
    resource: { pending: boolean; error?: unknown; reload: () => void }
}) {
    if (resource.pending) return <p role="status">Загрузка…</p>
    if (resource.error) {
        return <div className="workspace__stack"><p role="alert">{errorMessage(resource.error)}</p>
            <Button onClick={resource.reload}>Повторить</Button></div>
    }
    return null
}
