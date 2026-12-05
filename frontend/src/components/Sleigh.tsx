
import './Sleigh.css'

type ReindeerProps = {
    x: number
    y: number
    scale: number
    className?: string
}

function Reindeer({ x, y, scale, className = '' }: ReindeerProps) {
    return (
        <g transform={`translate(${x} ${y}) scale(${scale})`}>
            <g className={`sleigh-reindeer ${className}`}>
                {/* Хвост */}
                <path
                    d="M17 84 Q5 76 3 83"
                    stroke="currentColor"
                    strokeWidth="4"
                    strokeLinecap="round"
                />

                {/* Туловище */}
                <path
                    d="M18 78 Q35 62 68 65
                       Q92 66 108 79
                       Q111 91 96 101
                       Q65 111 31 98
                       Q15 92 18 78Z"
                    fill="url(#reindeerBody)"
                />

                {/* Шея */}
                <path
                    d="M91 77 Q104 62 110 43
                       Q115 32 126 35
                       L141 47 Q133 64 121 84
                       L105 94Z"
                    fill="url(#reindeerBody)"
                />

                {/* Голова */}
                <path
                    d="M115 42 Q121 25 141 27
                       Q157 28 163 41
                       Q164 49 151 53
                       L133 52 Q119 54 115 42Z"
                    fill="url(#reindeerBody)"
                />

                {/* Морда */}
                <path
                    d="M156 39 Q170 37 176 44
                       Q173 52 158 50 L151 46Z"
                    fill="url(#reindeerBody)"
                />

                {/* Глаз и нос */}
                <circle cx="143" cy="36" r="2.4" fill="#493449" />
                <circle cx="173" cy="45" r="2.3" fill="#493449" />

                {/* Рога */}
                <path
                    d="M128 29 Q122 16 114 8
                       M120 18 L105 14
                       M118 14 L124 3
                       M143 28 Q146 14 155 6
                       M149 17 L164 12
                       M153 12 L149 1"
                    stroke="currentColor"
                    strokeWidth="4"
                    strokeLinecap="round"
                    strokeLinejoin="round"
                />

                {/* Передние ноги */}
                <path
                    d="M103 91 L115 111 L112 137
                       M116 91 L131 109 L133 134"
                    stroke="currentColor"
                    strokeWidth="5"
                    strokeLinecap="round"
                    strokeLinejoin="round"
                />

                {/* Задние ноги */}
                <path
                    d="M34 99 L27 119 L17 136
                       M55 103 L62 121 L58 139"
                    stroke="currentColor"
                    strokeWidth="5"
                    strokeLinecap="round"
                    strokeLinejoin="round"
                />

                {/* Копыта */}
                <path
                    d="M107 137 L117 137
                       M128 134 L138 134
                       M12 136 L22 139
                       M53 139 L63 142"
                    stroke="currentColor"
                    strokeWidth="4"
                    strokeLinecap="round"
                />

                {/* Нагрудный ремень */}
                <path
                    d="M91 78 Q103 84 116 78"
                    stroke="#A8794F"
                    strokeWidth="2.5"
                    strokeLinecap="round"
                />

                {/* Боковой ремень */}
                <path
                    d="M34 91 Q56 100 79 96"
                    stroke="#A8794F"
                    strokeWidth="2"
                    strokeLinecap="round"
                />

                {/* Крепление на спине */}
                <path
                    d="M91 75 L99 86"
                    stroke="#A8794F"
                    strokeWidth="2.5"
                    strokeLinecap="round"
                />

                <circle cx="101" cy="83" r="2.3" fill="#E9D6AE" />
            </g>
        </g>
    )
}

function Sleigh() {
    return (
        <div className="sleigh-scene" aria-hidden="true">
            <div className="sleigh-trail" />

            <svg
                className="sleigh"
                viewBox="0 0 560 180"
                xmlns="http://www.w3.org/2000/svg"
                fill="none"
            >
                <defs>
                    <linearGradient id="sleighBody" x1="0" y1="0" x2="0" y2="1">
                        <stop offset="0%" stopColor="#A95A70" />
                        <stop offset="100%" stopColor="#713B55" />
                    </linearGradient>

                    <linearGradient id="reindeerBody" x1="0" y1="0" x2="0" y2="1">
                        <stop offset="0%" stopColor="#D9B47D" />
                        <stop offset="100%" stopColor="#C49A68" />
                    </linearGradient>
                </defs>

                {/* =================================
                    САНИ
                ================================= */}

                <g className="sleigh-carriage">
                    <path
                        d="M22 78 L174 78 L163 108
                           Q153 124 126 128 L68 128
                           Q40 124 29 102Z"
                        fill="url(#sleighBody)"
                        stroke="#D9B47D"
                        strokeWidth="3"
                        strokeLinejoin="round"
                    />

                    <path
                        d="M20 78 L176 78"
                        stroke="#E5C58D"
                        strokeWidth="5"
                        strokeLinecap="round"
                    />

                    {/* Спинка */}
                    <path
                        d="M48 77 L65 45
                           Q69 39 77 39
                           L133 39 Q141 39 145 46
                           L162 77"
                        fill="#713B55"
                        stroke="#D9B47D"
                        strokeWidth="3"
                        strokeLinejoin="round"
                    />

                    <path
                        d="M72 48 L137 48"
                        stroke="#E5C58D"
                        strokeWidth="2"
                    />

                    {/* Мешок с подарками */}
                    <path
                        d="M82 39 Q77 23 95 17
                           Q116 11 132 25 L138 39Z"
                        fill="#C49A68"
                        stroke="#E5C58D"
                        strokeWidth="2"
                    />

                    <path
                        d="M92 20 Q109 29 127 21"
                        stroke="#713B55"
                        strokeWidth="3"
                        strokeLinecap="round"
                    />

                    <circle cx="70" cy="65" r="4" fill="#E9D6AE" />
                    <circle cx="137" cy="65" r="4" fill="#E9D6AE" />

                    {/* Полозья */}
                    <path
                        d="M29 105 Q38 140 88 145
                           L137 145 Q177 143 188 112"
                        stroke="#D9B47D"
                        strokeWidth="6"
                        strokeLinecap="round"
                    />

                    <path
                        d="M29 105 Q12 100 11 113
                           Q10 126 31 131"
                        stroke="#D9B47D"
                        strokeWidth="5"
                        strokeLinecap="round"
                    />

                    <path
                        d="M57 119 L57 137 M145 114 L145 135"
                        stroke="#D9B47D"
                        strokeWidth="3"
                    />

                    <path
                        d="M42 94 Q96 104 158 94"
                        stroke="#D9B47D"
                        strokeWidth="1.5"
                        opacity="0.6"
                    />
                </g>

                {/* =================================
                    УПРЯЖКА
                    Рисуется позади оленей
                ================================= */}

                <g
                    stroke="#C49A68"
                    strokeWidth="2"
                    strokeLinecap="round"
                    strokeLinejoin="round"
                >
                    {/* Две линии от саней */}
                    <path d="M174 76 C193 71 207 74 224 81" />
                    <path d="M174 90 C193 93 207 88 224 81" />

                    {/* Основная тяговая линия к заднему оленю */}
                    <path d="M224 81 C236 79 245 78 253 78" />

                    {/* Одна плавная связка между оленями */}
                    <path d="M260 78 C289 65 317 67 352 72" />
                </g>

                {/* Небольшие крепления */}
                <g fill="#D9B47D">
                    <circle cx="224" cy="81" r="2.5" />
                    <circle cx="253" cy="78" r="2" />
                    <circle cx="352" cy="72" r="2" />
                </g>

                {/* =================================
                    ЗАДНИЙ ОЛЕНЬ
                ================================= */}

                <Reindeer
                    x={190}
                    y={23}
                    scale={0.62}
                    className="second-reindeer"
                />

                {/* =================================
                    ПЕРЕДНИЙ ОЛЕНЬ
                ================================= */}

                <Reindeer
                    x={290}
                    y={7}
                    scale={0.64}
                />

                {/* =================================
                    ИСКРЫ
                ================================= */}

                <g fill="#D9B47D">
                    <circle cx="12" cy="48" r="2.5" />
                    <circle cx="214" cy="48" r="2" />
                    <circle cx="240" cy="126" r="2.5" />
                    <circle cx="500" cy="35" r="3" />
                    <circle cx="530" cy="113" r="2" />
                </g>
            </svg>
        </div>
    )
}

export default Sleigh
