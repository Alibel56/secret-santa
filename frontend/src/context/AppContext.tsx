import {
    createContext,
    useContext,
    useEffect,
    useState,
} from 'react'

import { translations } from '../i18n/translations'

export type Language = 'ru' | 'kz' | 'en'

type AppContextType = {
    language: Language
    setLanguage: (language: Language) => void
    t: typeof translations.ru
}

const AppContext = createContext<AppContextType | undefined>(undefined)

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

export function useApp() {
    const context = useContext(AppContext)

    if (!context) {
        throw new Error('useApp must be used inside AppProvider')
    }

    return context
}
