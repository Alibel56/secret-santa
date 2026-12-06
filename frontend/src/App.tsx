import './App.css'

import Snowfall from './components/Snowfall'
import Header from './components/Header'
import Hero from './components/Hero'
import HowItWorks from './components/HowItWorks'
import Features from './components/Features'
import ClosingSection from './components/ClosingSection'
import Footer from './components/Footer'
import Workspace from './workspace/Workspace'
import { useRoute } from './workspace/route'

function App() {
    const route = useRoute()
    if (route) {
        return <div className="app-shell">
            <Snowfall />
            <Workspace path={route.path} query={route.query} />
            <Footer />
        </div>
    }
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
