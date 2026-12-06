import { createContext, useContext } from 'react'
import type { translations } from '../i18n/translations'

export type Language = 'ru' | 'kz' | 'en'

export type AppContextType = {
    language: Language
    setLanguage: (language: Language) => void
    t: typeof translations.ru
}

export const AppContext = createContext<AppContextType | undefined>(undefined)

export function useApp() {
    const context = useContext(AppContext)

    if (!context) {
        throw new Error('useApp must be used inside AppProvider')
    }

    return context
}
