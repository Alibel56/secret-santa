const eventDate = new Intl.DateTimeFormat('ru-KZ', { dateStyle: 'long', timeZone: 'UTC' })
const dateTime = new Intl.DateTimeFormat('ru-KZ', { dateStyle: 'medium', timeStyle: 'short' })
const budgetFormat = new Intl.NumberFormat('ru-KZ')

export function formatEventDate(value: string) {
    return eventDate.format(new Date(value))
}

export function formatTime(value: string) {
    return dateTime.format(new Date(value))
}

export function formatBudget(value: number) {
    return budgetFormat.format(value)
}
