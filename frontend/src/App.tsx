import './App.css'

import Snowfall from './components/Snowfall'
import Header from './components/Header'
import Hero from './components/Hero'
import HowItWorks from './components/HowItWorks'
import Features from './components/Features'
import ClosingSection from './components/ClosingSection'
import Footer from './components/Footer'

function App() {
    return (
        <div className="app-shell">
            <Snowfall />

            <Header />

            <main>
                <Hero />
                <HowItWorks />
                <Features />
                <ClosingSection />
            </main>

            <Footer />
        </div>
    )
}

export default App
