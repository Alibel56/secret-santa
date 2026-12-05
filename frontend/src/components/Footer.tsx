import { useApp } from '../context/AppContext'
import lightLogo from '../assets/secretnik-logo.png'
import './Footer.css'

function Footer() {
    const { t } = useApp()

    return (
        <footer className="footer">
            <div className="footer__container">
                <a
                    href="#home"
                    className="footer__brand"
                    aria-label="SECRETNIK — home"
                >
                    <img src={lightLogo} alt="SECRETNIK" />
                </a>

                <p className="footer__note">
                    {t.footer.note}
                </p>

                <div className="footer__right">
                    <span>{t.footer.privacy}</span>
                    <span>{t.footer.rights}</span>
                </div>
            </div>
        </footer>
    )
}

export default Footer
