import { useState } from 'react'
import { useApp } from '../context/AppContext'
import { translations } from '../i18n/translations'
import './SecretLetter.css'

function SecretLetter() {
    const [isOpen, setIsOpen] = useState(false)

    const { language } = useApp()
    const content = translations[language].letter

    const toggleLetter = () => {
        setIsOpen((previous) => !previous)
    }

    return (
        <div className={`secret-letter ${isOpen ? 'is-open' : ''}`}>
            <p className="secret-letter__hint">
                {isOpen ? content.close : content.hint}
            </p>

            <button
                className="secret-letter__button"
                type="button"
                onClick={toggleLetter}
                aria-label={isOpen ? content.close : content.open}
                aria-expanded={isOpen}
            >
                <div className="secret-letter__envelope">
                    <div className="secret-letter__paper">
                        <div className="secret-letter__paper-content">
                            <span className="secret-letter__greeting">
                                SECRET NICK
                            </span>

                            <h3>{content.title}</h3>

                            <p>{content.text}</p>

                            <span className="secret-letter__signature">
                                {content.signature} ✦
                            </span>
                        </div>
                    </div>

                    <div className="secret-letter__back" />

                    <div className="secret-letter__front">
                        <div className="secret-letter__fold secret-letter__fold-left" />
                        <div className="secret-letter__fold secret-letter__fold-right" />
                        <div className="secret-letter__fold secret-letter__fold-bottom" />
                    </div>

                    <div className="secret-letter__flap" />

                    <div className="secret-letter__seal">
                        <span>N</span>
                        <i />
                    </div>
                </div>
            </button>
        </div>
    )
}

export default SecretLetter
