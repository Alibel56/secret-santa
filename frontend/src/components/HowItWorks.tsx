import { useApp } from '../context/AppContext'
import './HowItWorks.css'

function HowItWorks() {
    const { t } = useApp()
    const content = t.route

    return (
        <section className="how-it-works" id="how-it-works">
            <div className="how-it-works__container">
                <div className="how-it-works__heading">
                    <span className="how-it-works__eyebrow">
                        <span />
                        {content.eyebrow}
                        <span />
                    </span>

                    <h2 className="how-it-works__title">
                        {content.title}
                    </h2>

                    <p className="how-it-works__description">
                        {content.description}
                    </p>
                </div>

                <div className="how-it-works__steps">
                    {content.steps.map((step, index) => (
                        <article
                            className="route-card"
                            key={step.number}
                        >
                            <div className="route-card__top">
                                <span className="route-card__number">
                                    {step.number}
                                </span>

                                <span className="route-card__stamp">
                                    {step.stamp}
                                </span>
                            </div>

                            <div className="route-card__icon">
                                {index === 0 && (
                                    <svg viewBox="0 0 48 48" fill="none">
                                        <circle cx="18" cy="16" r="7" />
                                        <circle cx="33" cy="19" r="5" />
                                        <path d="M5 39C5 30 10 25 18 25C26 25 31 30 31 39" />
                                        <path d="M29 29C36 27 43 31 43 39" />
                                    </svg>
                                )}

                                {index === 1 && (
                                    <svg viewBox="0 0 48 48" fill="none">
                                        <rect x="7" y="11" width="34" height="26" rx="3" />
                                        <path d="M7 14L24 27L41 14" />
                                        <path d="M19 31L24 35L29 31" />
                                    </svg>
                                )}

                                {index === 2 && (
                                    <svg viewBox="0 0 48 48" fill="none">
                                        <path d="M8 19L24 8L40 19V39H8V19Z" />
                                        <path d="M18 39V25H30V39" />
                                        <path d="M24 8V2M20 5L24 2L28 5" />
                                        <path d="M5 15L24 3L43 15" />
                                    </svg>
                                )}
                            </div>

                            <h3 className="route-card__title">
                                {step.title}
                            </h3>

                            <p className="route-card__description">
                                {step.description}
                            </p>

                            <div className="route-card__bottom">
                                <span className="route-card__bottom-line" />
                                <span>{step.stamp}</span>
                            </div>
                        </article>
                    ))}
                </div>

                <div className="how-it-works__footnote">
                    <span className="how-it-works__star">✦</span>
                    <span>
                        SECRETNIK · THE SECRET POST OFFICE
                    </span>
                    <span className="how-it-works__star">✦</span>
                </div>
            </div>
        </section>
    )
}

export default HowItWorks
