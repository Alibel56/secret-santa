import { useEffect, useState } from 'react'
import { ApiError } from '../api/client'

const errorMessages: Record<number, string> = {
    400: 'Проверьте введённые данные или доступность операции.',
    401: 'Проверьте почту и пароль или войдите снова.',
    403: 'У вас нет прав для этого действия.',
    404: 'Запрошенные данные не найдены или недоступны.',
    409: 'Действие недоступно в текущем состоянии.',
    429: 'Слишком много запросов. Попробуйте позже.',
    502: 'Сервис временно недоступен.',
    503: 'Сервис временно недоступен.',
}

const details = new Map([
    ['Email verification required', 'Сначала подтвердите электронную почту.'],
    ['Email already exists', 'Аккаунт с этой почтой уже существует.'],
    ['Invalid or expired verification token', 'Проверьте пароль и код. Если срок кода истёк, запросите новый.'],
    ['You are already a member', 'Вы уже в этой группе.'],
    ['Invalid invite link input', 'Вставьте ссылку целиком или скопируйте из неё токен приглашения.'],
    ['Invite link expired', 'Срок приглашения истёк. Запросите новое приглашение.'],
    ['Invite link usage limit reached', 'Лимит приглашения исчерпан. Запросите новое приглашение.'],
    ['Gift must be purchased before it can be received', 'Дождитесь, пока Санта отметит покупку подарка.'],
    ['Gift cannot be marked as purchased from current status', 'В этом состоянии подарок нельзя отметить купленным.'],
    ['User already has a wishlist in this group', 'У вас уже есть список желаний для этой группы.'],
    ['Invalid Kaspi product URL', 'Вставьте полную ссылку на страницу товара Kaspi.'],
    ['Unsupported marketplace URL', 'Этот маркетплейс не поддерживается. Используйте ссылку на товар Kaspi.'],
    ['At least two participants are required', 'Для жеребьёвки нужны хотя бы два участника.'],
    ['No valid draw exists with the selected exclusions', 'С этими исключениями распределить подарки невозможно. Уберите одно или несколько исключений и попробуйте снова.'],
    ['Choose a new draw exclusion', 'Выберите двух разных участников и добавьте пока не запрещённое направление.'],
    ['Draw exclusions must reference group participants', 'Состав группы изменился. Обновите страницу и проверьте исключения.'],
    ['Recipient is no longer in this group', 'Получатель больше не состоит в этой группе.'],
    ['Pending invitation already exists', 'Для этого участника уже есть действующее приглашение.'],
    ['Assignment not found for current user', 'У вас нет назначения в этой жеребьёвке.'],
])

export function errorMessage(error: unknown) {
    if (!(error instanceof ApiError)) {
        return 'Не удалось связаться с сервером. Попробуйте ещё раз.'
    }
    return details.get(error.detail?.trim() || '') ?? errorMessages[error.status]
        ?? 'Сервер не смог выполнить запрос. Попробуйте позже.'
}

export function text(data: FormData, name: string) {
    return String(data.get(name) ?? '').trim()
}

export function asPassword(data: FormData) {
    return String(data.get('password') ?? '')
}

export function confirmAction(prompt: string, callback: () => Promise<void>) {
    return async () => {
        if (!window.confirm(prompt)) return false as const
        await callback()
    }
}

export function useResource<T>(load: () => Promise<T>) {
    const [version, setVersion] = useState(0)
    const [result, setResult] = useState<{ load: typeof load; version: number; value?: T; error?: unknown }>()
    useEffect(() => {
        let active = true
        void load().then(
            (value) => { if (active) setResult({ load, version, value }) },
            (error: unknown) => { if (active) setResult({ load, version, error }) },
        )
        return () => { active = false }
    }, [load, version])
    const current = result?.load === load ? result : undefined
    return {
        value: current?.value,
        error: current?.version === version ? current.error : undefined,
        pending: current?.version !== version,
        reload: () => setVersion((value) => value + 1),
    }
}

