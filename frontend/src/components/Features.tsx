import { useApp } from '../context/AppContext'
import './Features.css'

const featureIcons = [
    <svg viewBox="0 0 48 48" fill="none">
        <path d="M7 10H41V34H24L14 41V34H7V10Z" />
        <path d="M15 19H33" />
        <path d="M15 26H28" />
    </svg>,
    <svg viewBox="0 0 48 48" fill="none">
        <path d="M24 5L29.5 17L43 18.5L33 28L35.5 42L24 35L12.5 42L15 28L5 18.5L18.5 17L24 5Z" />
    </svg>,
    <svg viewBox="0 0 48 48" fill="none">
        <circle cx="24" cy="24" r="17" />
        <path d="M17 24L22 29L32 18" />
    </svg>,
    <svg viewBox="0 0 48 48" fill="none">
        <path d="M7 8H41V40H7V8Z" />
        <path d="M15 17H33" />
        <path d="M15 24H33" />
        <path d="M15 31H26" />
        <path d="M32 31L35 34L41 27" />
    </svg>,
]

function Features() {
    const { t } = useApp()
    const content = t.features

    return (
        <section className="features" id="features">
            <div className="features__container">
                <div className="features__heading">
                    <div className="features__heading-main">
                        <span className="features__eyebrow">
                            <span />
                            {content.eyebrow}
                        </span>

                        <h2 className="features__title">
                            {content.title}
                        </h2>
                    </div>

                    <p className="features__description">
                        {content.description}
                    </p>
                </div>

                <div className="features__grid">
                    {content.items.map((item, index) => (
                        <article
                            className="feature-card"
                            key={item.number}
                        >
                            <div className="feature-card__top">
                                <span className="feature-card__number">
                                    {item.number}
                                </span>

                                <span className="feature-card__tag">
                                    {item.tag}
                                </span>
                            </div>

                            <div className="feature-card__icon">
                                {featureIcons[index]}
                            </div>

                            <h3 className="feature-card__title">
                                {item.title}
                            </h3>

                            <p className="feature-card__description">
                                {item.description}
                            </p>

                            <span className="feature-card__decoration">
                                ✦
                            </span>
                        </article>
                    ))}
                </div>

                <div className="features__footer">
                    <span />
                    <p>DESIGNED TO KEEP THE MAGIC ALIVE</p>
                    <span />
                </div>
            </div>
        </section>
    )
}

export default Features
