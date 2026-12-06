import {
    useEffect,
    useState,
} from 'react'

import { translations } from '../i18n/translations'
import { AppContext } from './useApp'
import type { AppContextType, Language } from './useApp'

export function AppProvider({ children }: { children: React.ReactNode }) {
    const [language, setLanguage] = useState<Language>(() => {
        const saved = localStorage.getItem('secretnik-language')

        return saved === 'ru' || saved === 'kz' || saved === 'en'
            ? saved
            : 'ru'
    })

    useEffect(() => {
        localStorage.setItem('secretnik-language', language)
    }, [language])

    const value: AppContextType = {
        language,
        setLanguage,
        t: translations[language],
    }

    return (
        <AppContext.Provider value={value}>
            {children}
        </AppContext.Provider>
    )
}
