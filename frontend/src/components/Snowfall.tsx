import './Snowfall.css'

function Snowfall() {
    const snowflakes = Array.from({ length: 28 }, (_, index) => index)

    return (
        <div className="snowfall" aria-hidden="true">
            {snowflakes.map((flake) => (
                <span
                    className="snowflake"
                    key={flake}
                />
            ))}
        </div>
    )
}

export default Snowfall
