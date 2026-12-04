import { useApp } from '../context/AppContext'
import './ClosingSection.css'

function ClosingSection() {
    const { t } = useApp()

    return (
        <section className="closing-section" id="closing">
            <div className="closing-section__content">
                <span className="closing-section__decoration">
                    ✦
                </span>

                <span className="closing-section__eyebrow">
                    {t.closing.eyebrow}
                </span>

                <h2 className="closing-section__title">
                    {t.closing.title}
                </h2>

                <p className="closing-section__description">
                    {t.closing.description}
                </p>

                <button
                    className="closing-section__button"
                    type="button"
                    onClick={() => {
                        document.getElementById('home')?.scrollIntoView({
                            behavior: 'smooth',
                        })
                    }}
                >
                    {t.closing.button}
                    <span aria-hidden="true">↗</span>
                </button>
            </div>

            <div className="closing-section__orbit closing-section__orbit--one" />
            <div className="closing-section__orbit closing-section__orbit--two" />
        </section>
    )
}

export default ClosingSection
