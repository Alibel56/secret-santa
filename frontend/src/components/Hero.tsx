import { navigate } from '../workspace/route'
import { useApp } from '../context/useApp'
import { translations } from '../i18n/translations'
import Sleigh from './Sleigh'
import SecretLetter from './SecretLetter'
import './Hero.css'

function Hero() {
    const { language } = useApp()
    const content = translations[language].hero

    const scrollToSection = (sectionId: string) => {
        document.getElementById(sectionId)?.scrollIntoView({
            behavior: 'smooth',
        })
    }

    return (
        <section className="hero" id="home">
            <div className="hero__sky">
                <Sleigh />
            </div>

            <div className="hero__container">
                <div className="hero__content">
                    <span className="hero__eyebrow">
                        <span className="hero__eyebrow-line" />
                        {content.eyebrow}
                        <span className="hero__eyebrow-line" />
                    </span>

                    <h1 className="hero__title">
                        {content.title}
                        <span>{content.subtitle}</span>
                    </h1>

                    <p className="hero__description">
                        {content.description}
                    </p>

                    <div className="hero__actions">
                        <button
                            className="hero__button hero__button--primary"
                            type="button"
                            onClick={() => navigate('/account/groups/create')}
                        >
                            {content.create}
                            <span aria-hidden="true">↗</span>
                        </button>

                        <button
                            className="hero__button hero__button--secondary"
                            type="button"
                            onClick={() => navigate('/account/groups/join')}
                        >
                            {content.join}
                        </button>
                    </div>
                </div>

                <div className="hero__letter">
                    <span className="hero__letter-label">
                        {content.note}
                    </span>

                    <SecretLetter />
                </div>
            </div>

            <button
                className="hero__scroll"
                type="button"
                onClick={() => scrollToSection('how-it-works')}
            >
                <span>
                    {language === 'ru'
                        ? 'ЛИСТАЙ ВНИЗ'
                        : language === 'kz'
                            ? 'ТӨМЕН ЖЫЛЖЫ'
                            : 'SCROLL TO EXPLORE'}
                </span>
                <span className="hero__scroll-line" />
            </button>

            <div className="hero__decoration hero__decoration--one" />
            <div className="hero__decoration hero__decoration--two" />
        </section>
    )
}

export default Hero
