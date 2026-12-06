import { navigate } from '../workspace/route'

import { useState } from 'react'
import { useApp } from '../context/useApp'

import logo from '../assets/secretnik-logo.png'

import './Header.css'

function Header() {
    const { language, setLanguage, t } = useApp()
    const [menuOpen, setMenuOpen] = useState(false)

    const closeMenu = () => {
        setMenuOpen(false)
    }

    return (
        <header className="header">
            <div className="header__container">
                <a
                    href="#home"
                    className="header__logo"
                    aria-label="SECRETNIK — home"
                    onClick={closeMenu}
                >
                    <img src={logo} alt="SECRETNIK" />
                </a>

                <nav
                    className={`header__navigation ${menuOpen ? 'is-open' : ''}`}
                >
                    <a href="#how-it-works" onClick={closeMenu}>
                        {t.navigation.howItWorks}
                    </a>

                    <a href="#features" onClick={closeMenu}>
                        {t.navigation.features}
                    </a>

                    <div className="header__mobile-actions">
                        <button
                            className="header__login"
                            type="button"
                            onClick={() => { closeMenu(); navigate('/login') }}
                        >
                            {t.navigation.login}
                        </button>

                        <a
                            className="header__start"
                            href="#/account/groups"
                            onClick={closeMenu}
                        >
                            {t.navigation.start}
                            <span aria-hidden="true">↗</span>
                        </a>
                    </div>
                </nav>

                <div className="header__actions">
                    <div className="header__languages" aria-label="Language">
                        {(['ru', 'kz', 'en'] as const).map((lang) => (
                            <button
                                key={lang}
                                className={language === lang ? 'is-active' : ''}
                                type="button"
                                onClick={() => setLanguage(lang)}
                                aria-pressed={language === lang}
                            >
                                {lang.toUpperCase()}
                            </button>
                        ))}
                    </div>

                    <button
                        className="header__login"
                        type="button"
                        onClick={() => navigate('/login')}
                    >
                        {t.navigation.login}
                    </button>

                    <a
                        className="header__start"
                        href="#/account/groups"
                    >
                        {t.navigation.start}
                        <span aria-hidden="true">↗</span>
                    </a>

                    <button
                        className={`header__menu-toggle ${menuOpen ? 'is-open' : ''}`}
                        type="button"
                        onClick={() => setMenuOpen((previous) => !previous)}
                        aria-label={menuOpen ? 'Close menu' : 'Open menu'}
                        aria-expanded={menuOpen}
                    >
                        <span />
                        <span />
                    </button>
                </div>
            </div>
        </header>
    )
}

export default Header
